# DCelup Admin Web

Admin panel React + TypeScript untuk aplikasi `com.example.dcelup` dengan backend Firebase.

## Fitur awal
- Login admin via Firebase Authentication (email/password)
- CRUD data user di Firestore collection `users`
- Sinkron realtime ke dashboard admin

## Setup
1. Copy env:
   - `cp .env.example .env` (Windows PowerShell: `Copy-Item .env.example .env`)
2. Isi value Firebase Web App dari Firebase Console.
3. Install dependency:
   - `npm install`
4. Jalankan:
   - `npm run dev`

## Struktur data Firestore (`users`)
Contoh dokumen:
```json
{
  "name": "Nama User",
  "email": "user@email.com",
  "phone": "0812xxxx",
  "role": "user",
  "status": "active",
  "createdAt": "server timestamp"
}
```

## Menyambungkan dengan Android app `com.example.dcelup`
1. Pastikan Android app dan Web app memakai **project Firebase yang sama**.
2. Android pakai `google-services.json` dari project yang sama.
3. Gunakan collection yang sama (`users`) pada sisi Android.
4. Jika Android membuat data user, data otomatis muncul di admin web.

## Catatan keamanan penting
- Aktifkan Firebase Authentication untuk akun admin.
- Batasi Firestore Rules agar hanya admin yang bisa write dari web.
- Jangan commit file `.env`.