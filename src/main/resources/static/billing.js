const day=s=>new Date(s+'T23:59:59');
const left=s=>{const ms=day(s)-Date.now();if(ms<0)return `Overdue by ${Math.ceil(-ms/864e5)} day(s)`;return `${Math.floor(ms/864e5)}d ${Math.floor(ms/36e5)%24}h ${Math.floor(ms/6e4)%60}m left`};
let subs=[],month=new Date(new Date().getFullYear(),new Date().getMonth(),1);
function calendar(){const box=$('#calendar');box.textContent='';const y=month.getFullYear(),m=month.getMonth(),move=d=>{month=new Date(y,m+d,1);calendar()};
const head=el('div','','d-flex justify-content-between align-items-center mb-2');head.append(btn('‹','btn btn-sm btn-outline-dark',()=>move(-1)),el('b',month.toLocaleDateString('en',{month:'long',year:'numeric'})),btn('›','btn btn-sm btn-outline-dark',()=>move(1)));
const grid=el('div','','cal');for(const d of ['Sun','Mon','Tue','Wed','Thu','Fri','Sat'])grid.append(el('b',d));for(let i=0;i<month.getDay();i++)grid.append(el('span'));
for(let d=1;d<=new Date(y,m+1,0).getDate();d++){const iso=`${y}-${String(m+1).padStart(2,'0')}-${String(d).padStart(2,'0')}`,cell=el('div',d);for(const s of subs.filter(s=>s.nextPayment===iso))cell.append(el('small',s.hotelName));grid.append(cell)}box.append(head,grid)}
function clocks(){document.querySelectorAll('[data-due]').forEach(e=>e.textContent=left(e.dataset.due))}
const clock=s=>{const e=el('b',left(s.nextPayment));e.dataset.due=s.nextPayment;return e};
async function billing(){const get=u=>api(u,{headers:authed()});const [all,due]=await Promise.all([get('/api/platform/subscriptions'),get('/api/platform/reminders')]);subs=all;calendar();
$('#alerts').textContent='';for(const s of due)$('#alerts').append(el('div',`Payment reminder: ${s.hotelName} (${s.plan}, TZS ${s.price.toLocaleString()}) is due ${s.nextPayment}`,'alert alert-warning'));
$('#subs').textContent='';for(const s of [...all].sort((a,b)=>a.nextPayment.localeCompare(b.nextPayment))){const row=el('div','','dish mb-2'),info=el('div'),form=el('div','','d-flex gap-2'),plan=el('select','','form-select'),n=el('input','','form-control mt-0');
info.append(medal(s.plan),el('b',s.hotelName),el('div',`${s.plan}, due ${s.nextPayment}`,'small'),clock(s));for(const p of ['BASIC','SILVER','GOLD'])plan.append(new Option(p,p,false,p===s.plan));n.type='number';n.min=1;n.max=12;n.value=1;n.style.width='5rem';n.ariaLabel='Months paid';
form.append(plan,n,btn('Record payment','btn btn-main text-nowrap',async()=>{if(!confirm(`Record ${n.value} month(s) of ${plan.value} for ${s.hotelName}?`))return;try{await send(`/api/platform/hotels/${s.hotelId}/payments`,'POST',{plan:plan.value,months:+n.value},authed());done('Payment recorded');await billing()}catch(e){$('#msg').textContent=e.message}}));row.append(info,form);$('#subs').append(row)}await insights()}
let announced=false;
async function myPlan(){const s=await api('/api/admin/subscription',{headers:authed()});$('#title').querySelector('.medal')?.remove();$('#title').prepend(medal(s.plan));
const info=()=>[el('div',`${s.plan} plan, next payment ${s.nextPayment}`),clock(s)];
const urgent=day(s.nextPayment)-Date.now()<3*864e5;$('#plan').hidden=!urgent;$('#plan').textContent='';if(urgent)$('#plan').append(...info());
if(!announced&&!urgent){announced=true;const t=el('div','','pop');t.role='status';t.append(...info());document.body.append(t);setTimeout(()=>t.classList.add('gone'),3000);setTimeout(()=>t.remove(),3800)}}
setInterval(clocks,60000);
async function planEditor(){const list=await api('/api/public/plans',{cache:'no-store'}),box=$('#planForms');box.textContent='';
for(const p of list){const col=el('div','','col-md-4'),f=el('form','','dish block');f.append(el('h3',p.name,'h5'));
for(const [key,label] of [['price','TZS per month'],['dishes','Dishes'],['tables','Tables'],['staff','Kitchen accounts']]){const l=el('label',label,'form-label w-100'),i=el('input','','form-control');i.name=key;i.type='number';i.min=0;i.value=p[key]??'';if(key==='price')i.required=true;else i.placeholder='Unlimited';l.append(i);f.append(l)}
const l=el('label','','form-check mb-3'),c=el('input','','form-check-input');c.type='checkbox';c.name='sales';c.checked=p.sales;l.append(c,el('span','Show sales totals','form-check-label'));f.append(l,el('button','Save '+p.name,'btn btn-main w-100'));
f.onsubmit=async e=>{e.preventDefault();const n=k=>f.elements[k].value===''?null:+f.elements[k].value;$('#msg').textContent='';
try{await send('/api/platform/plans/'+p.name,'PUT',{price:n('price'),dishes:n('dishes'),tables:n('tables'),staff:n('staff'),sales:c.checked},authed());done(p.name+' plan saved');await planEditor();await billing()}catch(x){$('#msg').textContent=x.message}};
col.append(f);box.append(col)}}
const charts={};
const COLORS={gold:'#c6a15b',teal:'#0f9d8a',blue:'#3b6fe0',coral:'#e8604c',violet:'#8b5cf6',green:'#22a06b',amber:'#f5a524'};
function chart(id,config){charts[id]?.destroy();charts[id]=new Chart($('#'+id),config)}
async function insights(){const get=u=>api(u,{headers:authed()});const [hotels,clients,paid]=await Promise.all(['hotels','subscriptions','payments'].map(x=>get('/api/platform/'+x)));
const days=s=>Math.ceil((day(s)-Date.now())/864e5),state=c=>day(c.nextPayment)<Date.now()?['Overdue',COLORS.coral]:days(c.nextPayment)<=7?['Due soon',COLORS.amber]:['Up to date',COLORS.green];
const months=[...Array(12)].map((_,i)=>new Date(new Date().getFullYear(),new Date().getMonth()-11+i,1)),same=(a,m)=>a.getFullYear()===m.getFullYear()&&a.getMonth()===m.getMonth();
const revenue=months.map(m=>paid.filter(p=>same(new Date(p.createdAt),m)).reduce((a,p)=>a+p.amount,0));
$('#kpis').textContent='';for(const [label,value,color] of [['Clients',hotels.length,COLORS.blue],['Active',hotels.filter(h=>h.active).length,COLORS.green],['Collected this month',money(revenue[11]),COLORS.gold],['Orders served to date',hotels.reduce((a,h)=>a+h.orders,0).toLocaleString(),COLORS.violet],['Overdue',clients.filter(c=>state(c)[0]==='Overdue').length,COLORS.coral]]){const col=el('div','','col-6 col-xl'),card=el('div','','kpi');card.style.setProperty('--c',color);card.append(el('small',label),el('b',value));col.append(card);$('#kpis').append(col)}
$('#kpis').children[3].querySelector('small').textContent='Orders placed';
const trials=await get('/api/platform/trials');$('#trials').textContent='';for(const t of trials){const tr=el('tr');tr.append(el('td',t.email),el('td',new Date(t.createdAt).toLocaleDateString('en-GB')));$('#trials').append(tr)}
if(!window.Chart)return;const opts={maintainAspectRatio:false,plugins:{legend:{position:'bottom',labels:{usePointStyle:true}}}};
chart('revenue',{type:'line',data:{labels:months.map(m=>m.toLocaleDateString('en',{month:'short'})),datasets:[{label:'Collected (TZS)',data:revenue,borderColor:COLORS.teal,backgroundColor:'#0f9d8a22',fill:true,tension:.35}]},options:{...opts,scales:{y:{beginAtZero:true},x:{grid:{display:false}}}}});
const donut=(id,labels,data,colors)=>chart(id,{type:'doughnut',data:{labels,datasets:[{data,backgroundColor:colors,borderWidth:0}]},options:{...opts,cutout:'72%'}});
donut('byPlan',['Basic','Silver','Gold'],['BASIC','SILVER','GOLD'].map(p=>clients.filter(c=>c.plan===p).length),[COLORS.blue,COLORS.violet,COLORS.gold]);
donut('byStatus',['Up to date','Due soon','Overdue'],['Up to date','Due soon','Overdue'].map(s=>clients.filter(c=>state(c)[0]===s).length),[COLORS.green,COLORS.amber,COLORS.coral]);
$('#clients').textContent='';for(const h of hotels){const c=clients.find(x=>x.hotelId===h.id);if(!c)continue;const [label,color]=state(c),col=el('div','','col-md-6 col-xl-4'),card=el('div','','kpi');card.style.setProperty('--c',color);
const name=el('h3','','h6 mb-1');name.append(medal(c.plan),h.name);const badge=el('span',h.active?label:'Suspended','badge');badge.style.background=h.active?color:'#777';
card.append(name,badge,el('div',`${c.plan} plan, ${left(c.nextPayment)}`,'small mt-2'),el('div',`${h.orders} orders, ${h.dishes} dishes, ${h.tables} tables`,'small text-secondary'),el('div','Paid to date: '+money(paid.filter(p=>p.tenantId===h.id).reduce((a,p)=>a+p.amount,0)),'small text-secondary'));col.append(card);$('#clients').append(col)}}
