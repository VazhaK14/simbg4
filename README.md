Nama: Vazha Khayri

Kelas: APAP A

NPM: 2406495911

# SIMBG 4 Backend

Backend modul pengadaan dan persediaan bahan baku untuk **Sistem Informasi Makan Bergizi Gratis (SIMBG)**.

## 1. Penjelasan Singkat Project

Project ini menyediakan REST API untuk siklus pengadaan bahan baku pada dapur SPPG, mulai dari pengelolaan pemasok, pembuatan pesanan pembelian, penerimaan barang, pembentukan batch persediaan, sampai pencatatan mutasi stok dan pemantauan masa simpan.

Alur bisnis utamanya adalah:

1. Dapur membuat pesanan pembelian kepada pemasok.
2. Barang diterima secara penuh atau bertahap berdasarkan detail pesanan.
3. Setiap bahan yang diterima menghasilkan batch persediaan dan mutasi stok masuk.
4. Stok dapat disesuaikan melalui mutasi masuk atau keluar yang tercatat sebagai audit trail.
5. Batch diprioritaskan berdasarkan tanggal kedaluwarsa menggunakan prinsip FEFO (_First Expired, First Out_).

Teknologi utama yang digunakan:

- Java 25
- Spring Boot 4.1.1
- Spring Web MVC
- Spring Data JPA dan Hibernate
- PostgreSQL 18 untuk runtime lokal
- H2 dalam mode kompatibilitas PostgreSQL untuk pengujian
- Jakarta Validation
- Lombok
- Gradle Wrapper 9.7.1
- Docker Compose

### Arsitektur

Diagram berikut menggunakan **C4 Model Level 3 (Component Diagram)**. Batas diagram adalah
container `SIMBG Backend`; setiap komponen modul merangkum controller, service, repository,
model, serta DTO yang menangani satu domain.

![C4 Level 3](./images/C4%20SIMBG.drawio.png)

Alur internal yang berlaku pada setiap modul adalah `Controller → DTO/Validation → Service →
Repository → PostgreSQL`. Hubungan antarkomponen pada diagram menunjukkan kolaborasi bisnis di
atas alur tersebut, bukan akses HTTP internal.

Pembagian tanggung jawab tiap lapisan di dalam komponen:

- **Controller** menerima HTTP request dan membentuk response standar.
- **DTO** memisahkan kontrak API dari entity persistence serta menjalankan validasi dasar.
- **Service** menangani transaksi dan aturan bisnis, seperti partial receiving, perubahan status pesanan, FEFO, serta audit trail mutasi.
- **Repository** menjadi lapisan akses data melalui Spring Data JPA.
- **Model** merepresentasikan entity dan relasi database.
- **Global exception handler** mengubah exception menjadi response API yang konsisten.

## 2. Struktur Repository

```text
.
├── .env.example                 # Contoh variabel environment lokal
├── build.gradle                 # Plugin, dependency, dan konfigurasi build
├── docker-compose.yaml          # PostgreSQL lokal
├── gradle/
│   └── wrapper/                 # Gradle Wrapper 9.7.1
├── gradlew                      # Gradle Wrapper untuk Linux/macOS
├── gradlew.bat                  # Gradle Wrapper untuk Windows
├── settings.gradle              # Nama project Gradle
└── src/
    ├── main/
    │   ├── java/apap/ti/_6/simbg_2406495911_be/
    │   │   ├── Simbg2406495911BeApplication.java
    │   │   ├── config/          # Konfigurasi aplikasi, termasuk CORS
    │   │   ├── controllers/     # REST API controller
    │   │   ├── dto/
    │   │   │   ├── requests/   # Payload request dan validasinya
    │   │   │   └── responses/  # Kontrak response API
    │   │   ├── enums/           # Status dan jenis nilai domain
    │   │   ├── exceptions/      # Exception domain dan global handler
    │   │   ├── models/          # Entity JPA
    │   │   ├── repositories/    # Spring Data JPA repository
    │   │   ├── services/        # Service interface dan implementasi bisnis
    │   │   └── utils/           # Seeder, generator ID, dan utilitas masa simpan
    │   └── resources/
    │       └── application.yaml # Konfigurasi datasource, JPA, seed, dan CORS
    └── test/
        ├── java/apap/ti/_6/simbg_2406495911_be/
        │   ├── Simbg2406495911BeApplicationTests.java
        │   └── SimbgBusinessFlowTests.java
        └── resources/
            └── application-test.yaml
```

Domain utama di dalam project:

- `Dapur` dan `BahanBaku` sebagai data referensi.
- `Pemasok` sebagai sumber pengadaan bahan.
- `PesananPembelian` dan `DetailPesananPembelian` sebagai dokumen pemesanan.
- `PenerimaanBarang` dan `DetailPenerimaanBarang` sebagai realisasi penerimaan.
- `BatchPersediaan` sebagai stok per batch, dapur, dan bahan.
- `MutasiStok` sebagai audit trail setiap perubahan stok.

## 3. Cara Menjalankan Repository

### 3.1 Prasyarat

Pastikan perangkat memiliki:

- JDK 25, dibuktikan dengan `java --version`.
- Docker Engine atau Docker Desktop dengan Docker Compose.
- Git.

Gradle tidak perlu dipasang secara global karena repository menyediakan Gradle Wrapper.

### 3.2 Menyiapkan environment

Masuk ke direktori backend dan salin contoh environment:

```bash
cd simbg-2406495911-be
cp .env.example .env
```

Isi `.env` dengan konfigurasi database dari `docker-compose.yaml`:

```properties
DB_URL=jdbc:postgresql://localhost:15432/simbg
DB_USERNAME=simbg
DB_PASSWORD=simbg
CORS_ALLOWED_ORIGINS=http://localhost:5173
JWT_ISSUER=http://localhost:8080
```

Isi `JWT_SECRET` dengan nilai yang sama seperti di Profile. Untuk pengujian lokal, pakai nilai dari `../mock-profile/.env`. SIMBG4 memerlukan secret minimal 32 byte saat startup.

Keterangan variabel:

| Variabel               | Wajib | Nilai default                             | Keterangan                                                                |
| ---------------------- | ----: | ----------------------------------------- | ------------------------------------------------------------------------- |
| `DB_URL`               | Tidak | `jdbc:postgresql://localhost:15432/simbg` | JDBC URL PostgreSQL                                                       |
| `DB_USERNAME`          | Tidak | `simbg`                                   | Username database                                                         |
| `DB_PASSWORD`          | Tidak | `simbg`                                   | Password database                                                         |
| `CORS_ALLOWED_ORIGINS` | Tidak | `http://localhost:5173`                   | Origin frontend yang diizinkan; pisahkan dengan koma jika lebih dari satu |
| `SERVER_PORT`          | Tidak | `8080`                                    | Port HTTP backend                                                         |

> Jangan commit file `.env` yang berisi credential pribadi.

Jika menggunakan PostgreSQL lain, ubah ketiga variabel `DB_*` agar sesuai. Database tujuan harus sudah dibuat dan dapat diakses oleh user tersebut.

### 3.3 Menjalankan PostgreSQL

Jalankan service PostgreSQL yang disediakan:

```bash
docker compose up -d
```

Periksa status container dan health check:

```bash
docker compose ps
```

Container membuka PostgreSQL pada `localhost:15432` dan menyimpan data dalam volume `simbg-postgres-data` agar data tidak hilang ketika container dihentikan.

### 3.4 Menjalankan test

Linux/macOS:

```bash
chmod +x gradlew
./gradlew clean test
```

Windows:

```powershell
.\gradlew.bat clean test
```

Test menggunakan database H2 in-memory dengan mode kompatibilitas PostgreSQL, menonaktifkan seeder, dan tidak mengubah database lokal.

### 3.5 Menjalankan aplikasi

Linux/macOS:

```bash
./gradlew bootRun
```

Windows:

```powershell
.\gradlew.bat bootRun
```

Backend tersedia pada `http://localhost:8084/api`. Pada startup pertama, Hibernate membuat atau memperbarui skema karena `ddl-auto` bernilai `update`. Data contoh bersifat opsional. Gunakan `SEED_ENABLED=true` untuk mengisinya ketika tabel utama masih kosong.

Ambil JWT dari `data[0].token` pada respons login Profile, lalu pakai sebagai Bearer token:

```bash
TOKEN='<JWT dari Profile>'
curl -H "Authorization: Bearer $TOKEN" http://localhost:8084/api/dapur
```

Untuk menetapkan izin role khusus pada method controller, tambahkan anotasi seperti `@PreAuthorize("hasRole('ADMIN')")`. Method tanpa anotasi menerima JWT yang lolos aturan global, dengan cakupan dapur tetap diperiksa oleh service.

Aturan global membatasi `KOORDINATOR_BGN` ke operasi baca dan `AHLI_GIZI` ke operasi baca persediaan atau pemakaian. Izin khusus tiap endpoint mengikuti anotasinya.

Isi `INTERNAL_API_KEY` di `.env` dengan key yang sama di SIMBG4 dan layanan pemanggil. Endpoint internal memakai header `X-API-KEY`. Ketika key kosong, SIMBG4 menolak semua request internal.

Untuk menghentikan database:

```bash
docker compose down
```

Gunakan `docker compose down -v` hanya jika ingin menghapus seluruh data PostgreSQL lokal beserta volumenya.

## 4. Dokumentasi API

Base URL lokal:

```text
http://localhost:8084/api
```

### Endpoint internal

| Method | Path relatif | Parameter |
| ------ | ------------ | --------- |
| `GET` | `/internal/persediaan` | `dapurId` wajib, `bahanBakuId` opsional |
| `GET` | `/internal/pesanan` | `dapurId`, `tanggalMulai`, dan `tanggalSelesai` opsional |
| `GET` | `/internal/pesanan/{id}` | ID pesanan berstatus `SELESAI` atau `DITUTUP` |

Rentang tanggal pesanan inklusif dengan format `YYYY-MM-DD`. Nilai diterima dihitung per detail dari jumlah yang benar-benar diterima dikali harga satuan, lalu dibulatkan ke rupiah terdekat dengan `HALF_UP` sebelum dijumlahkan.

Postman collection tersedia di `docs/SIMBG 4 API Documentation.postman_collection.json` pada workspace project. Atur collection variable `BASE_URL` menjadi base URL di atas.

### 4.1 Format response

Response sukses menggunakan envelope berikut:

```json
{
  "status": 200,
  "message": "Success",
  "timestamp": "2026-10-23T10:30:00+07:00",
  "data": []
}
```

`data` selalu berbentuk array. Endpoint detail dan create mengembalikan satu object di dalam array, sedangkan endpoint update, close, cancel, atau deactivate dapat tidak mengembalikan data.

Response error menggunakan bentuk berikut:

```json
{
  "status": 400,
  "message": "Pesan kesalahan"
}
```

Status yang umum digunakan:

- `200 OK` untuk read dan mutation yang berhasil.
- `201 Created` untuk create.
- `400 Bad Request` untuk format atau validasi request yang salah.
- `404 Not Found` untuk resource yang tidak ditemukan.
- `409 Conflict` untuk operasi yang tidak sesuai state resource.

### 4.2 Beranda dan health check

| Method | Endpoint           | Keterangan                                                                                                                                                                                           |
| ------ | ------------------ | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `GET`  | `/beranda`          | Ringkasan pemasok aktif, pesanan berjalan, penerimaan hari ini, batch mendekati kedaluwarsa, batch kedaluwarsa yang masih berstok, dan pemakaian berstatus `DRAFT`. |
| `GET`  | `/`                | Ringkasan beranda dengan format respons lama. |
| `GET`  | `/actuator/health` | Memeriksa status kesehatan aplikasi.                                                                                                                                                                 |

`GET /beranda` memerlukan Bearer JWT dari `ADMIN`, `KOORDINATOR_BGN`, `KEPALA_SPPG`, atau `PETUGAS_SPPG`. Ringkasan untuk `KEPALA_SPPG` dan `PETUGAS_SPPG` memakai dapur dari token. Pemasok aktif dihitung lintas dapur.

### 4.3 Dapur dan bahan baku

| Method | Endpoint | Query opsional              | Keterangan                             |
| ------ | -------- | --------------------------- | -------------------------------------- |
| `GET` | `/dapur` | `status=AKTIF\|TIDAK_AKTIF` | Daftar dapur beserta `updatedAt`. Kepala dan petugas hanya melihat dapurnya sendiri. |
| `GET` | `/bahan` | `kategori`, `status=AKTIF\|NONAKTIF` | Daftar bahan baku. |
| `POST` | `/dapur/sinkron` | | Sinkronisasi penuh dari SIMBG3, khusus `ADMIN`. |
| `POST` | `/bahan/sinkron` | | Sinkronisasi penuh dari SIMBG1, khusus `ADMIN`. |
| `PUT` | `/bahan/{id}/stok-minimum` | | Ubah stok minimum, khusus `ADMIN` dan `KEPALA_SPPG`. |

Kedua sinkronisasi manual tanpa body dan mengembalikan `jumlahDitambahkan`, `jumlahDiperbarui`, serta `waktuSinkron` saat berhasil. Respons `409` menandakan sinkronisasi untuk replika tersebut sedang berjalan. Respons `503` menandakan sumber tidak tersedia. Contoh body stok minimum: `{"stokMinimum": 12.5}`.

Isi `SIMBG1_URL` dan `SIMBG3_URL` untuk memilih sumber data. Gunakan `SIMBG1_API_KEY` atau `SIMBG3_API_KEY` jika kuncinya berbeda dari `INTERNAL_API_KEY`. Sinkronisasi otomatis berjalan saat startup dan setiap `MASTER_SYNC_INTERVAL_MENIT` menit, dengan nilai bawaan 15. Pengaturan `MASTER_SYNC_ENABLED=false` menonaktifkan sinkronisasi otomatis.

Daftar dapur dan bahan menampilkan replika yang sudah pernah diterima dari sumbernya. Data contoh dan data lama yang belum tersinkron tetap tersimpan untuk transaksi historis.

### 4.4 Pemasok

| Method   | Endpoint                   | Keterangan                                                                                          |
| -------- | -------------------------- | --------------------------------------------------------------------------------------------------- |
| `GET`    | `/pemasok`                 | Daftar pemasok, diurutkan berdasarkan ID. Mendukung query `search` dan `status=AKTIF\|TIDAK_AKTIF`. |
| `GET`    | `/pemasok/{id}`            | Detail pemasok beserta histori pesanannya.                                                          |
| `POST`   | `/pemasok/create`          | Membuat pemasok aktif baru.                                                                         |
| `PUT`    | `/pemasok/{id}/update`     | Mengubah data pemasok.                                                                              |
| `DELETE` | `/pemasok/{id}/deactivate` | Menonaktifkan pemasok tanpa menghapus histori.                                                      |

`ADMIN`, `KOORDINATOR_BGN`, `KEPALA_SPPG`, dan `PETUGAS_SPPG` dapat membaca pemasok. `ADMIN` dan `KEPALA_SPPG` dapat membuat, mengubah, dan menonaktifkan pemasok. Pada detail pemasok, `KEPALA_SPPG` dan `PETUGAS_SPPG` hanya melihat histori pesanan dari dapur sendiri.

Contoh penggunaan filter daftar pemasok:

```text
GET /pemasok?search=sejahtera&status=AKTIF
```

Payload create dan update pemasok:

```json
{
  "nama": "Koperasi Ajeng",
  "telepon": "022-7200-1001",
  "alamat": "Jl. Merdeka No. 20, Bandung",
  "email": "ajeng@example.com"
}
```

`nama`, `telepon`, dan `alamat` wajib diisi. `email` bersifat opsional, tetapi harus memiliki format email yang valid jika diisi.

Untuk update, `id` boleh disertakan di payload dan harus sama dengan ID di URL. Data pemasok `TIDAK_AKTIF` tetap bisa diubah. Pesanan lama tetap bisa diterima atau ditutup setelah pemasok dinonaktifkan.

### 4.5 Pesanan pembelian

| Method   | Endpoint                       | Keterangan                                                                                                                |
| -------- | ------------------------------ | ------------------------------------------------------------------------------------------------------------------------- |
| `GET`    | `/pesanan`                     | Daftar pesanan terbaru. Mendukung query `search`, `status`, `dapurId`, `pemasokId`, `tanggalMulai`, dan `tanggalSelesai`. |
| `GET`    | `/pesanan/{id}`                | Detail pesanan, detail bahan, dan histori penerimaan.                                                                     |
| `GET`    | `/pesanan/pemasok/{pemasokId}` | Histori pesanan milik satu pemasok.                                                                                       |
| `POST`   | `/pesanan/create`              | Membuat pesanan pembelian.                                                                                                |
| `PUT`    | `/pesanan/{id}/update`         | Mengubah pesanan yang masih dapat diedit.                                                                                 |
| `PUT`    | `/pesanan/{id}/close`          | Menutup pesanan berstatus `SEBAGIAN_DITERIMA`.                                                                            |
| `DELETE` | `/pesanan/{id}/cancel`         | Membatalkan pesanan yang belum memiliki penerimaan.                                                                       |

Nilai status pesanan: `DIPESAN`, `SEBAGIAN_DITERIMA`, `SELESAI`, `DITUTUP`, atau `DIBATALKAN`. Query tanggal menggunakan format `YYYY-MM-DD`.

`ADMIN`, `KOORDINATOR_BGN`, `KEPALA_SPPG`, dan `PETUGAS_SPPG` dapat membaca pesanan. `ADMIN`, `KEPALA_SPPG`, dan `PETUGAS_SPPG` dapat membuat dan mengubah pesanan. Pembatalan dan penutupan dibatasi ke `ADMIN` dan `KEPALA_SPPG`. Akses kepala dan petugas dibatasi ke dapur dari JWT.

Contoh penggunaan filter daftar pesanan:

```text
GET /pesanan?status=DIPESAN&dapurId=DPR0001&pemasokId=SUP0001&tanggalMulai=2026-10-01&tanggalSelesai=2026-10-31
```

Contoh payload create. `dapurId` wajib untuk `ADMIN`. Untuk kepala dan petugas, backend memakai `dapurId` dari JWT.

```json
{
  "dapurId": "DPR0001",
  "pemasokId": "SUP0001",
  "tanggalPesanan": "2026-10-22",
  "estimasiTanggalTiba": "2026-10-25",
  "catatan": "Pembelian bahan baku untuk kebutuhan dapur",
  "detail": [
    {
      "bahanBakuId": "BAH0001",
      "jumlahDipesan": 50,
      "hargaSatuan": 15000
    }
  ]
}
```

Contoh payload update. `id` di payload boleh disertakan dan harus sama dengan ID di URL. Dapur pesanan tetap mengikuti pesanan awal.

```json
{
  "id": "PO0001",
  "pemasokId": "SUP0001",
  "estimasiTanggalTiba": "2026-10-28",
  "catatan": "Perubahan estimasi dan jumlah pesanan",
  "detail": [
    {
      "bahanBakuId": "BAH0001",
      "jumlahDipesan": 60,
      "hargaSatuan": 15000
    }
  ]
}
```

Payload create dan update juga menerima nama field lama `estimasiTiba` dan `createDetailPesananRequest`. Respons pesanan menampilkan `tanggalPesanan`, `estimasiTanggalTiba`, `namaDapur`, dan `namaPemasok` bersama field sebelumnya.

### 4.6 Penerimaan barang

| Method | Endpoint                          | Keterangan                                                                                               |
| ------ | --------------------------------- | -------------------------------------------------------------------------------------------------------- |
| `GET`  | `/penerimaan`                     | Daftar penerimaan terbaru. Mendukung query `pemasokId`, `dapurId`, `tanggalMulai`, dan `tanggalSelesai`. |
| `GET`  | `/penerimaan/{id}`                | Detail dokumen dan seluruh detail bahan yang diterima atau ditolak.                                      |
| `GET`  | `/penerimaan/pesanan/{pesananId}` | Riwayat penerimaan untuk satu pesanan.                                                                   |
| `POST` | `/penerimaan/create`              | Mencatat penerimaan penuh atau parsial.                                                                  |

`ADMIN`, `KOORDINATOR_BGN`, `KEPALA_SPPG`, dan `PETUGAS_SPPG` dapat membaca penerimaan. Hanya `ADMIN` dan `PETUGAS_SPPG` yang dapat mencatat penerimaan. Kepala dan petugas dibatasi ke dapur dari JWT.

Contoh penggunaan filter daftar penerimaan:

```text
GET /penerimaan?pemasokId=SUP0001&dapurId=DPR0001&tanggalMulai=2026-10-01&tanggalSelesai=2026-10-31
```

Payload pencatatan penerimaan:

```json
{
  "pesananId": "PO0001",
  "tanggalPenerimaan": "2026-10-23T14:30:00",
  "nomorDokumen": "SJ-2026-100",
  "catatan": "Barang diterima dalam kondisi baik",
  "detail": [
    {
      "detailPesananId": "DPO0001",
      "jumlahDiterima": 10,
      "jumlahDitolak": 0,
      "alasanPenolakan": null,
      "kodeBatch": "LOT-2026-100",
      "tanggalKedaluwarsa": "2027-10-21"
    }
  ]
}
```

Aturan penting:

- Pesanan harus berstatus `DIPESAN` atau `SEBAGIAN_DITERIMA`.
- Minimal satu detail memiliki jumlah diterima atau ditolak lebih dari nol.
- Jumlah diterima tidak boleh melebihi sisa jumlah pesanan.
- `kodeBatch` dan `tanggalKedaluwarsa` wajib ketika `jumlahDiterima > 0`. Payload juga menerima nama field lama `detailPenerimaan` dan `tanggalKadaluarsa`.
- Tanggal atau detail penerimaan yang tidak valid menghasilkan `400`. Penerimaan pada pesanan dengan status final menghasilkan `409`.
- `alasanPenolakan` wajib ketika `jumlahDitolak > 0`.

> Collection awal memiliki request bernama **Get All Penerimaan By Pemasok Id** yang menggunakan URL sama dengan endpoint berdasarkan pesanan. Backend tidak memiliki endpoint penerimaan khusus berdasarkan pemasok; gunakan query `pemasokId` pada `GET /penerimaan`.

### 4.7 Persediaan dan masa simpan

| Method | Endpoint                              | Keterangan                                                                                                                                          |
| ------ | ------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------- |
| `GET`  | `/persediaan`                         | Ringkasan stok per kombinasi dapur dan bahan. Mendukung query `dapurId`, `kategori`, dan `kondisi=AMAN\|STOK_RENDAH`.                               |
| `GET`  | `/persediaan/{dapurId}/{bahanId}`     | Detail batch dan histori mutasi untuk satu kombinasi dapur-bahan.                                                                                   |
| `GET`  | `/persediaan/masa-simpan`             | Batch aktif berdasarkan prioritas: Kedaluwarsa, Mendekati Kedaluwarsa, lalu Aman; setiap status diurutkan berdasarkan tanggal kedaluwarsa terdekat. |
| `GET`  | `/persediaan/batch/{batchId}/expired` | Mengambil batch kedaluwarsa yang masih mempunyai stok.                                                                                              |
| `PUT`  | `/persediaan/batch/{batchId}/expired` | Mengeluarkan stok kedaluwarsa dan membuat mutasi keluar.                                                                                            |

`AHLI_GIZI` dapat membaca daftar dan detail persediaan dalam dapurnya. Prioritas masa simpan dapat dibaca oleh `ADMIN`, `KOORDINATOR_BGN`, `KEPALA_SPPG`, dan `PETUGAS_SPPG`. Pengeluaran stok kedaluwarsa khusus `ADMIN` dan `PETUGAS_SPPG`.

Contoh penggunaan filter daftar persediaan:

```text
GET /persediaan?dapurId=DPR0001&kategori=Karbohidrat&kondisi=STOK_RENDAH
```

Payload pengeluaran stok kedaluwarsa:

```json
{
  "jumlah": 1,
  "keterangan": "Stok kedaluwarsa dimusnahkan"
}
```

`jumlah` harus lebih dari nol dan tidak boleh melebihi stok tersedia. Nama lama `jumlahKeluar` juga diterima. Batch habis tetap tersedia di detail dan histori. Batch tersebut tidak ditampilkan di prioritas masa simpan.

### 4.8 Mutasi stok

| Method | Endpoint             | Keterangan                                      |
| ------ | -------------------- | ----------------------------------------------- |
| `GET`  | `/mutasi`            | Riwayat dari tanggal terbaru, dengan filter `dapurId`, `bahanBakuId`, `jenis`, dan `alasan`. |
| `POST` | `/mutasi/adjustment` | Membuat penyesuaian stok masuk atau keluar.     |

Payload penyesuaian:

```json
{
  "dapurId": "DPR0001",
  "bahanBakuId": "BAH0001",
  "batchId": "BAT0001",
  "jenis": "MASUK",
  "jumlah": 10,
  "keterangan": "Penyesuaian berdasarkan hasil stock opname"
}
```

`jenis` menerima `MASUK` atau `KELUAR`. Nama lama `bahanId` dan `jenisPenyesuaian` juga diterima. Payload invalid menghasilkan `400`. Mutasi keluar yang melebihi stok pada penyesuaian menghasilkan `409`. Riwayat menyertakan pelaku dan mendukung alasan `PENERIMAAN`, `PENYESUAIAN`, `KEDALUWARSA`, dan `PEMAKAIAN`.

Saat aplikasi mulai dengan `ddl-auto=update`, skema PostgreSQL lama diperbarui agar kolom alasan juga menerima `PEMAKAIAN`. API menggunakan ejaan `KEDALUWARSA` dan `MENDEKATI_KEDALUWARSA` untuk respons.

Saat sequence mutasi dibuat, nomor awal diambil dari nomor terbesar pada ID mutasi yang sudah tersimpan ditambah satu. Penerimaan, penyesuaian, pengeluaran kedaluwarsa, dan data contoh memakai sequence yang sama. Format ID `MUT...` tetap berlaku setelah restart.

### 4.9 Menu siklus tersedia untuk pemakaian

Atur `SIMBG1_URL` dan `SIMBG3_URL` ke alamat dasar service, misalnya `http://localhost:8081/api` dan `http://localhost:8083/api`. Alamat tanpa akhiran `/api` juga diterima. Panggilan internal memakai `X-API-KEY` dari `INTERNAL_API_KEY`. Jika kedua service memakai key berbeda, isi `SIMBG1_API_KEY` dan `SIMBG3_API_KEY` masing-masing.

```text
GET /api/pemakaian/menu-tersedia?tanggal=2026-11-24&dapurId=DPR0001
Authorization: Bearer <JWT>
```

Parameter `tanggal` wajib untuk kedua role. `ADMIN` wajib mengirim `dapurId`. Untuk `PETUGAS_SPPG`, dapur diambil dari JWT.

SIMBG4 mengambil pemetaan sekolah dari SIMBG3 lalu meminta menu `DISETUJUI` ke SIMBG1 untuk setiap sekolah. Pemakaian berstatus `DRAFT` atau `DIKONFIRMASI` menyembunyikan menu di dapur yang sama. Pemakaian `DIBATALKAN` mengizinkan menu muncul kembali. Daftar kosong mendapat `200 Success` dengan `data: []`. Jika service gagal dihubungi atau timeout, respons `503` menyebut nama service terkait.

### 4.10 Buat pemakaian bahan

```http
POST /api/pemakaian/create?dapurId=DPR0001
Authorization: Bearer <JWT>
Content-Type: application/json

{
  "menuSiklusId": "MSK0001",
  "jumlahPorsi": 120
}
```

`jumlahPorsi` opsional dan memakai `targetPenerima` dari menu jika tidak dikirim. Untuk `ADMIN`, query `dapurId` memilih dapur. Jika dihilangkan, SIMBG4 memakai satu-satunya dapur lokal yang melayani sekolah menu. `PETUGAS_SPPG` selalu memakai dapur dari JWT.

SIMBG1 menyediakan resep lewat `GET /api/internal/menu-siklus/{id}/kebutuhan-bahan`. SIMBG4 memerlukan `tanggal`, `sekolahId`, dan `status` bersama data resep untuk memvalidasi menu. Kuantitas `jumlahPerPorsiResep` dikalikan dengan jumlah porsi yang diminta. Jika respons juga memberikan kuantitas total `jumlah` untuk resep, total tersebut diskalakan menurut `jumlahPorsi / targetPorsiResep`.

Respons `201` berisi pemakaian `DRAFT` dan detail kebutuhan, stok layak saat ini, serta kekurangan per bahan. Pembuatan draft tidak mengubah stok. Menu tidak ditemukan mendapat `404`. Menu yang belum disetujui, sekolah di luar cakupan dapur, atau pemakaian ganda mendapat `409`. Tanggal lewat atau jumlah porsi tidak positif mendapat `400`. Kegagalan service atau timeout mendapat `503`.

### 4.11 Daftar pemakaian bahan

```http
GET /api/pemakaian?status=DRAFT&tanggalMulai=2026-11-01&tanggalSelesai=2026-11-30
Authorization: Bearer <JWT>
```

Ketiga filter opsional. Status menerima `DRAFT`, `DIKONFIRMASI`, atau `DIBATALKAN`. Batas tanggal produksi bersifat inklusif dan memakai format `yyyy-MM-dd`. Filter invalid mendapat `400`.

`ADMIN` dan `KOORDINATOR_BGN` dapat membaca semua dapur. `KEPALA_SPPG`, `PETUGAS_SPPG`, dan `AHLI_GIZI` melihat dapur sesuai JWT. Hasil diurutkan dari tanggal produksi terbaru. Hasil kosong mendapat `200 Success` dengan `data: []`.

### 4.12 Detail, konfirmasi, dan pembatalan pemakaian

| Method dan path | Perilaku |
| --- | --- |
| `GET /api/pemakaian/{id}` | Membaca detail dari SIMBG4 dan menghitung stok layak serta kekurangan saat request. Riwayat mutasi per batch tersedia untuk status `DIKONFIRMASI`. Alasan pembatalan tersedia untuk status `DIBATALKAN`. |
| `PUT /api/pemakaian/{id}/konfirmasi` | Mengambil stok layak dari tanggal kedaluwarsa terdekat, lalu tanggal masuk terlama. Setiap batch yang dipakai menghasilkan satu mutasi `KELUAR` beralasan `PEMAKAIAN`. |
| `PUT /api/pemakaian/batalkan` | Membatalkan draft dan menyimpan alasan, identitas pelaku, serta waktu pembatalan tanpa mengubah stok. |

Detail mengikuti izin dan cakupan dapur pada daftar. Konfirmasi dan pembatalan dapat dilakukan oleh `ADMIN` dan `PETUGAS_SPPG` terhadap pemakaian `DRAFT` yang berada dalam cakupannya.

Payload konfirmasi opsional. Detail yang tidak diberikan memakai `jumlahKebutuhan`.

```json
{
  "detail": [
    { "id": "DPM0001", "jumlahDipakai": 2.5 }
  ]
}
```

Jika stok kurang, respons `409` memuat daftar bahan di `data`, dengan `dibutuhkan`, `stokLayak`, dan `kurang`. Stok dan status draft tetap utuh. ID detail yang salah atau jumlah tidak positif mendapat `400`.

Payload pembatalan wajib memuat ID dan alasan.

```json
{
  "id": "PMK0001",
  "alasan": "Produksi dijadwalkan ulang"
}
```
