# Mezani
Run: `JWT_SECRET=$(openssl rand -hex 32) docker compose up --build`

1. POST /api/auth/register {"hotelName":"Demo","slug":"demo","email":"a@demo.com","password":"password123"}
2. With `Authorization: Bearer <token>`:
   - POST /api/admin/menu {"category":"Mains","name":"Pilau","price":8000,"available":true}
   - POST /api/admin/tables {"number":"1"}  (returns id and table URL)
   - GET /api/admin/tables/{id}/qr
   - POST /api/admin/staff {"email":"k@demo.com","password":"password123"}
3. Open the table URL to order, and /kitchen.html to cook.

To scan from a phone, set BASE_URL to your computer's LAN address.
