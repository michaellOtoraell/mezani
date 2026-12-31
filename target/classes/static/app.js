const $=s=>document.querySelector(s);
const el=(tag,text,cls)=>{const e=document.createElement(tag);e.textContent=text??'';e.className=cls??'';return e};
const btn=(text,cls,fn)=>{const b=el('button',text,cls);b.type='button';b.onclick=fn;return b};
const money=n=>'TZS '+Number(n).toLocaleString();
const api=async(url,o={})=>{const r=await fetch(url,o),b=await r.json().catch(()=>({}));if(!r.ok)throw Object.assign(new Error(b.message||b.detail||'Request failed. Try again.'),{status:r.status});return b.data};
const send=(url,method,body,headers={})=>api(url,{method,headers:{'Content-Type':'application/json',...headers},body:JSON.stringify(body)});
const live=(topic,fn,headers,ready,down)=>{const c=new StompJs.Client({brokerURL:location.origin.replace('http','ws')+'/ws',connectHeaders:headers});c.onConnect=()=>{c.subscribe(topic,m=>fn(JSON.parse(m.body)));ready?.()};c.onWebSocketClose=()=>down?.();c.activate()};
const save=t=>{sessionStorage.setItem('token',t)};
const authed=()=>({Authorization:'Bearer '+sessionStorage.getItem('token')});
const claims=()=>{try{return JSON.parse(atob(sessionStorage.getItem('token').split('.')[1].replace(/-/g,'+').replace(/_/g,'/')))}catch{return {}}};
const logout=to=>{sessionStorage.removeItem('token');location.href=to};
const values=form=>Object.fromEntries(new FormData(form));
const onSubmit=(sel,fn)=>$(sel).onsubmit=async e=>{e.preventDefault();$('#msg').textContent='';try{await fn(values(e.target),e.target)}catch(x){$('#msg').textContent=x.message}};
const medal=plan=>{const m=el('span','','medal '+plan.toLowerCase());m.role='img';m.ariaLabel=plan.toLowerCase()+' medal';return m};
let audio;const unlock=()=>{try{audio??=new AudioContext();audio.resume()}catch{}};addEventListener('pointerdown',unlock);
function tone(freq,at,len,type='sine',vol=.3){if(!audio)return;const o=audio.createOscillator(),g=audio.createGain(),t=audio.currentTime+at;o.type=type;o.frequency.value=freq;g.gain.setValueAtTime(vol,t);g.gain.exponentialRampToValueAtTime(.001,t+len);o.connect(g).connect(audio.destination);o.start(t);o.stop(t+len)}
function done(text){tone(880,0,.6);tone(659,.35,.9);const d=el('div','','tick');d.role='status';d.append(el('span','✓'),el('b',text));document.body.append(d);setTimeout(()=>d.remove(),1800)}
function ring(table){for(let i=0;i<8;i++)tone(i%2?784:1047,i*.18,.17,'square',.5);if(table&&window.speechSynthesis)setTimeout(()=>speechSynthesis.speak(new SpeechSynthesisUtterance('New order, table '+table)),1500)}
