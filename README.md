Nama: Vazha Khayri

Kelas: APAP A

NPM: 2406495911

# SIMBG 4 Backend

Backend modul pengadaan dan persediaan bahan baku untuk **Sistem Informasi Makan Bergizi Gratis (SIMBG)**.

## 1. Penjelasan Singkat Project

Project ini menyediakan REST API untuk siklus pengadaan bahan baku pada dapur SPPG, mulai dari pengelolaan pemasok, pembuatan pesanan pembelian, penerimaan barang, pembentukan batch persediaan, pencatatan mutasi stok, pemantauan masa simpan, sampai pemakaian bahan untuk produksi menu.

Alur bisnis utamanya adalah:

1. Dapur membuat pesanan pembelian kepada pemasok.
2. Barang diterima secara penuh atau bertahap berdasarkan detail pesanan.
3. Setiap bahan yang diterima menghasilkan batch persediaan dan mutasi stok masuk.
4. Stok dapat disesuaikan melalui mutasi masuk atau keluar yang tercatat sebagai audit trail.
5. Batch diprioritaskan berdasarkan tanggal kedaluwarsa menggunakan prinsip FEFO (_First Expired, First Out_).
6. Dapur mencatat pemakaian bahan dari menu siklus yang disetujui SIMBG1. Konfirmasi pemakaian mengurangi stok batch secara FEFO.

Teknologi utama yang digunakan:

- Java 25
- Spring Boot 4.1.1
- Spring Web MVC
- Spring Security OAuth2 Resource Server (JWT HS256)
- Spring Data JPA dan Hibernate
- Spring Boot Actuator
- PostgreSQL 18 untuk runtime lokal
- H2 dalam mode kompatibilitas PostgreSQL untuk pengujian
- Jakarta Validation
- Lombok
- JaCoCo untuk laporan coverage
- Gradle Wrapper 9.7.1
- Docker, Docker Compose, dan Nginx
- GitLab CI/CD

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
- **Mapper** merakit DTO response yang membutuhkan data tambahan dari repository, misalnya `pemakaianId` pada riwayat mutasi.
- **Repository** menjadi lapisan akses data melalui Spring Data JPA.
- **Model** merepresentasikan entity dan relasi database.
- **Security** membaca role dan cakupan dapur dari JWT.
- **Global exception handler** mengubah exception menjadi response API yang konsisten.

SIMBG4 juga terhubung ke layanan lain melalui HTTP:

- **SIMBG1** sebagai sumber bahan baku, menu siklus, dan kebutuhan bahan resep.
- **SIMBG3** sebagai sumber dapur dan pemetaan sekolah.
- **Profile** sebagai penerbit JWT yang dipakai untuk mengakses SIMBG4.
- Layanan lain dapat membaca stok dan pesanan SIMBG4 melalui endpoint `/internal`.

## 2. Struktur Repository

```text
.
├── .env.example                 # Contoh variabel environment lokal
├── .gitlab-ci.yml               # Pipeline test, build image, dan deploy blue-green
├── build.gradle                 # Plugin, dependency, dan konfigurasi build
├── docker-compose.yaml          # PostgreSQL dan Nginx lokal
├── Dockerfile                   # Build image aplikasi multi-stage
├── nginx.conf                   # Reverse proxy /api/ ke container aktif
├── upstream.inc                 # Nama container backend aktif (blue/green)
├── docs/
│   └── SIMBG 4 API Documentation.postman_collection.json
├── images/                      # Diagram arsitektur
├── gradle/wrapper/              # Gradle Wrapper 9.7.1
├── gradlew / gradlew.bat        # Gradle Wrapper untuk Linux/macOS dan Windows
├── settings.gradle              # Nama project Gradle
└── src/
    ├── main/
    │   ├── java/apap/ti/_6/simbg_2406495911_be/
    │   │   ├── Simbg2406495911BeApplication.java
    │   │   ├── config/          # Security, CORS, client integrasi, scheduler sinkronisasi, migrasi skema
    │   │   ├── controllers/     # REST API controller
    │   │   ├── dto/
    │   │   │   ├── integration/ # Kontrak data dari SIMBG1 dan SIMBG3
    │   │   │   ├── requests/    # Payload request dan validasinya
    │   │   │   └── responses/   # Kontrak response API
    │   │   ├── enums/           # Status dan jenis nilai domain
    │   │   ├── exceptions/      # Exception domain dan global handler
    │   │   ├── mapper/          # Interface dan implementasi perakitan response
    │   │   ├── models/          # Entity JPA
    │   │   ├── repositories/    # Spring Data JPA repository
    │   │   ├── security/        # Role pengguna dan cakupan dapur dari JWT
    │   │   ├── services/        # Service interface dan implementasi bisnis
    │   │   └── utils/           # Seeder, generator ID, dan utilitas masa simpan
    │   └── resources/
    │       └── application.yaml # Konfigurasi datasource, JPA, JWT, integrasi, seed, dan CORS
    └── test/
        ├── java/apap/ti/_6/simbg_2406495911_be/
        │   ├── config/          # Test migrasi skema dan konfigurasi
        │   ├── controllers/     # Unit dan integration test controller
        │   ├── exceptions/
        │   ├── models/
        │   ├── repositories/
        │   ├── security/
        │   ├── services/        # Unit dan integration test service
        │   ├── support/         # Helper test
        │   └── utils/
        └── resources/
            └── application-test.yaml
```

Domain utama di dalam project:

- `Dapur` dan `BahanBaku` sebagai data referensi replika dari SIMBG3 dan SIMBG1.
- `Pemasok` sebagai sumber pengadaan bahan.
- `PesananPembelian` dan `DetailPesananPembelian` sebagai dokumen pemesanan.
- `PenerimaanBarang` dan `DetailPenerimaanBarang` sebagai realisasi penerimaan.
- `BatchPersediaan` sebagai stok per batch, dapur, dan bahan.
- `MutasiStok` sebagai audit trail setiap perubahan stok.
- `PemakaianBahan` dan `DetailPemakaianBahan` sebagai rencana dan realisasi pemakaian bahan untuk produksi menu.

## 3. Cara Menjalankan Repository

### 3.1 Prasyarat

Pastikan perangkat memiliki:

- JDK 25, dibuktikan dengan `java --version`.
- Docker Engine atau Docker Desktop dengan Docker Compose.
- Git.

Gradle tidak perlu dipasang secara global karena repository menyediakan Gradle Wrapper.

### 3.2 Menyiapkan environment

Dari root repository, salin contoh environment:

```bash
cp .env.example .env
```

Contoh isi `.env` untuk pengembangan lokal:

```properties
PORT=8084
DB_SCHEMA=simbg4
DB_URL=jdbc:postgresql://localhost:15432/simbg4
DB_USERNAME=simbg4
DB_PASSWORD=simbg4
ALLOWED_ORIGINS=http://localhost:5173
JWT_SECRET=<secret yang sama dengan Profile, minimal 32 byte>
JWT_ISSUER=http://localhost:8080
INTERNAL_API_KEY=<key bersama antarlayanan SIMBG>
SIMBG1_URL=http://localhost:8081/api
SIMBG3_URL=http://localhost:8083/api
MASTER_SYNC_INTERVAL_MENIT=15
MASTER_SYNC_ENABLED=true
SEED_ENABLED=false
```

Isi `JWT_SECRET` dengan nilai yang sama seperti di Profile. Untuk pengujian lokal, pakai nilai dari `../mock-profile/.env`.

Keterangan variabel:

| Variabel                     | Wajib | Nilai default                              | Keterangan |
| ---------------------------- | :---: | ------------------------------------------ | ---------- |
| `PORT`                       | Tidak | `8084`                                     | Port HTTP backend. Context path selalu `/api`. |
| `DB_URL`                     | Tidak | `jdbc:postgresql://localhost:15432/simbg4` | JDBC URL PostgreSQL. |
| `DB_USERNAME`                | Tidak | `simbg4`                                   | Username database. |
| `DB_PASSWORD`                | Tidak | `simbg4`                                   | Password database. |
| `DB_SCHEMA`                  | Untuk Docker Compose | -                           | Nama database yang dibuat oleh container PostgreSQL (`POSTGRES_DB`). Samakan dengan nama database di `DB_URL`. |
| `ALLOWED_ORIGINS`            | Tidak | `http://localhost:5173`                    | Origin frontend yang diizinkan. Pisahkan dengan koma jika lebih dari satu. |
| `JWT_SECRET`                 | Ya    | -                                          | Secret HMAC untuk memverifikasi JWT. Aplikasi gagal start jika kosong atau kurang dari 32 byte. |
| `JWT_ISSUER`                 | Tidak | `http://localhost:8080`                    | Nilai klaim `iss` yang diterima. |
| `INTERNAL_API_KEY`           | Ya    | -                                          | Key untuk header `X-API-KEY`, baik yang diterima pada `/internal` maupun yang dikirim ke SIMBG1 dan SIMBG3. Variabel harus didefinisikan. Jika kosong, semua request `/internal` ditolak. |
| `SIMBG1_URL`                 | Tidak | `http://localhost:8081`                    | Alamat dasar SIMBG1. Akhiran `/api` ditambahkan otomatis jika belum ada. |
| `SIMBG3_URL`                 | Tidak | `http://localhost:8083`                    | Alamat dasar SIMBG3. Akhiran `/api` ditambahkan otomatis jika belum ada. |
| `SIMBG_CONNECT_TIMEOUT`      | Tidak | `2s`                                       | Batas waktu koneksi ke SIMBG1 dan SIMBG3. |
| `SIMBG_READ_TIMEOUT`         | Tidak | `3s`                                       | Batas waktu membaca respons SIMBG1 dan SIMBG3. |
| `MASTER_SYNC_ENABLED`        | Tidak | `true`                                     | Mengaktifkan sinkronisasi otomatis dapur dan bahan baku. |
| `MASTER_SYNC_INTERVAL_MENIT` | Tidak | `15`                                       | Interval sinkronisasi otomatis dalam menit. |
| `SEED_ENABLED`               | Tidak | `false`                                    | Mengisi data contoh ketika tabel utama masih kosong. |

Jika SIMBG1 atau SIMBG3 memakai key yang berbeda dari `INTERNAL_API_KEY`, timpa key per layanan dengan variabel `APP_INTEGRATION_SIMBG1_API_KEY` atau `APP_INTEGRATION_SIMBG3_API_KEY`. Spring Boot membaca keduanya lewat _relaxed binding_.

> Jangan commit file `.env` yang berisi credential pribadi.

Jika menggunakan PostgreSQL lain, ubah ketiga variabel `DB_*` agar sesuai. Database tujuan harus sudah dibuat dan dapat diakses oleh user tersebut.

### 3.3 Menjalankan PostgreSQL

`docker-compose.yaml` berisi service PostgreSQL (`simbg-apap-db`) dan Nginx (`nginx`). Untuk pengembangan lokal cukup jalankan database:

```bash
docker compose up -d simbg-apap-db
```

Periksa status container dan health check:

```bash
docker compose ps
```

Container membuka PostgreSQL pada `localhost:15432` dan menyimpan data dalam volume `simbg-apap-db` agar data tidak hilang ketika container dihentikan.

Service `nginx` dipakai pada server deployment. Service ini meneruskan `/api/` ke container `simbg4-blue` atau `simbg4-green` sesuai `upstream.inc`, sehingga tidak diperlukan saat menjalankan aplikasi langsung dengan Gradle.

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

Test menggunakan database H2 in-memory dengan mode kompatibilitas PostgreSQL. Seeder, scheduler, dan sinkronisasi otomatis dinonaktifkan, sehingga test tidak mengubah database lokal. JWT secret dan internal API key untuk test sudah tersedia di `application-test.yaml`.

Laporan coverage JaCoCo dibuat otomatis setelah test di `build/reports/jacoco/test/html/index.html`.

Hasil pengujian performa API tersedia di [Hasil Load Test dan Stress Test](#5-hasil-load-test-dan-stress-test).
Penggunaan sumber daya aplikasi dan host EC2 dicatat di [Profiling](#6-profiling).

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

Periksa aplikasi tanpa token:

```bash
curl http://localhost:8084/api/actuator/health
```

Ambil JWT dari `data[0].token` pada respons login Profile, lalu pakai sebagai Bearer token:

```bash
TOKEN='<JWT dari Profile>'
curl -H "Authorization: Bearer $TOKEN" http://localhost:8084/api/dapur
```

Untuk menghentikan database:

```bash
docker compose down
```

Gunakan `docker compose down -v` hanya jika ingin menghapus seluruh data PostgreSQL lokal beserta volumenya.

### 3.6 Build image dan deployment

Image dibuat dengan `Dockerfile` multi-stage: stage pertama menjalankan `bootJar`, stage kedua menjalankan JAR dengan JRE 25 sebagai user non-root `10001`.

```bash
docker build -t simbg4-be .
docker run --env-file .env -e PORT=8084 -p 8084:8084 simbg4-be
```

Pipeline GitLab CI memiliki lima stage.

| Stage    | Job                                 | Keterangan |
| -------- | ----------------------------------- | ---------- |
| `test`   | `test`, `gitleaks`, `trivy-fs`, `release-route` | Menjalankan test Gradle dan JaCoCo, memindai checkout, serta memeriksa arah merge request ke `staging` atau branch utama. |
| `build`  | `build`, `promote`                  | `build` membuat image dari branch `develop`. `promote` menentukan digest image untuk `staging` dan branch utama. |
| `scan`   | `trivy-image`                       | Memindai image Docker Hub sesuai digest yang dipilih oleh `promote`. |
| `deploy` | `deploy-staging`, `deploy`          | Deploy blue-green ke server staging atau production setelah scan lulus. |
| `rollback` | `rollback`                      | Job manual untuk mengalihkan traffic production ke container standby yang sehat. |

Kedua scan Trivy menggagalkan pipeline jika menemukan temuan HIGH atau CRITICAL. Laporan tersedia sebagai artifact GitLab selama 7 hari, termasuk saat scan gagal karena temuan.
Gitleaks dan scan filesystem Trivy mengecualikan folder `docs/` di root repo.

Deploy blue-green menjalankan container baru (`simbg4-blue` atau `simbg4-green`) pada port `8084`, menunggu `GET /api/actuator/health` sehat, lalu memindahkan Nginx ke container tersebut melalui `upstream.inc`.

Deploy production menyimpan referensi image setiap container aktif dan mempertahankan container sebelumnya sebagai standby. Job `rollback` dapat memulai standby yang berhenti atau membuatnya kembali dari image yang tersimpan. Jika standby hilang dan image sebelumnya belum tercatat atau sudah tidak tersedia, isi variabel `ROLLBACK_DIGEST` di job manual dengan digest `sha256:…` dari image production sebelumnya. Nginx hanya berpindah setelah standby mengembalikan HTTP 200 dengan status `UP`.

## 4. Dokumentasi API

Base URL lokal:

```text
http://localhost:8084/api
```

Semua path pada bagian ini relatif terhadap base URL tersebut. Contoh: `GET /pemasok` berarti `GET http://localhost:8084/api/pemasok`.

Postman collection tersedia di `docs/SIMBG 4 API Documentation.postman_collection.json`. Atur collection variable `BASE_URL` ke base URL di atas dan `AUTH_TOKEN` ke JWT dari Profile.

### 4.1 Autentikasi dan otorisasi

Endpoint publik (`/actuator/health`) dan endpoint internal (`/internal/**`) tidak memakai JWT. Endpoint lain wajib mengirim header berikut:

```http
Authorization: Bearer <JWT>
```

JWT harus memenuhi syarat berikut:

| Syarat           | Keterangan |
| ---------------- | ---------- |
| Algoritma        | `HS256` dengan secret `JWT_SECRET`. |
| `iss`            | Sama dengan `JWT_ISSUER`. |
| `exp`            | Wajib ada dan belum lewat. |
| `sub`            | ID pengguna, wajib dan tidak kosong. Dipakai sebagai `dilakukanOleh` atau `dibuatOleh`. |
| `nama`           | Nama pengguna, wajib dan tidak kosong. Dipakai sebagai `namaPelaku` atau `namaPembuat`. |
| `role`           | Salah satu dari `ADMIN`, `KOORDINATOR_BGN`, `KEPALA_SPPG`, `PETUGAS_SPPG`, `AHLI_GIZI`, atau `OPERATOR_SEKOLAH`. |
| `dapurId`        | Wajib untuk `KEPALA_SPPG`, `PETUGAS_SPPG`, dan `AHLI_GIZI`. Tanpa klaim ini, token ditolak dengan `403`. |

Role `KEPALA_SPPG`, `PETUGAS_SPPG`, dan `AHLI_GIZI` hanya dapat mengakses data dapur dari klaim `dapurId`. Akses ke resource dapur lain ditolak dengan `403`, sedangkan filter daftar ke dapur lain menghasilkan `data: []`. Role `ADMIN` dan `KOORDINATOR_BGN` dapat mengakses seluruh dapur. `OPERATOR_SEKOLAH` dikenali tetapi tidak memiliki akses ke endpoint SIMBG4.

Ringkasan izin per role (`R` = baca, `W` = tulis):

| Modul                        | `ADMIN` | `KOORDINATOR_BGN` | `KEPALA_SPPG` | `PETUGAS_SPPG` | `AHLI_GIZI` |
| ---------------------------- | :-----: | :---------------: | :-----------: | :------------: | :---------: |
| Beranda                      | R       | R                 | R             | R              | -           |
| Dapur dan bahan baku         | R, W    | R                 | R, W stok minimum | R          | -           |
| Pemasok                      | R, W    | R                 | R, W          | R              | -           |
| Pesanan (create/update)      | R, W    | R                 | R, W          | R, W           | -           |
| Pesanan (close/cancel)       | W       | -                 | W             | -              | -           |
| Penerimaan barang            | R, W    | R                 | R             | R, W           | -           |
| Persediaan                   | R       | R                 | R             | R              | R           |
| Masa simpan                  | R       | R                 | R             | R              | -           |
| Pengeluaran stok kedaluwarsa | W       | -                 | -             | W              | -           |
| Mutasi stok                  | R, W    | R                 | R             | R, W           | -           |
| Pemakaian bahan              | R, W    | R                 | R             | R, W           | R           |

Endpoint internal memakai header berikut, bukan JWT:

```http
X-API-KEY: <INTERNAL_API_KEY>
```

Header harus dikirim tepat satu kali dan nilainya sama dengan `INTERNAL_API_KEY`. Selain itu, request mendapat `401 Unauthorized`.

### 4.2 Format response

Response sukses menggunakan envelope berikut:

```json
{
  "status": 200,
  "message": "Success",
  "timestamp": "2026-10-23T10:30:00+07:00",
  "data": []
}
```

`data` selalu berbentuk array. Endpoint detail dan create mengembalikan satu object di dalam array. Endpoint update, close, cancel, deactivate, dan pengeluaran stok kedaluwarsa mengembalikan `data` kosong atau `null`. `timestamp` memakai zona waktu `Asia/Jakarta`.

Response error memakai envelope yang sama:

```json
{
  "status": 400,
  "message": "Pesan kesalahan",
  "timestamp": "2026-10-23T10:30:00+07:00",
  "data": []
}
```

Pesan dari beberapa error validasi field digabung dengan pemisah `;`. Satu-satunya error yang mengisi `data` adalah `409` stok tidak cukup saat konfirmasi pemakaian (lihat 4.12).

Format nilai:

- Tanggal memakai `YYYY-MM-DD`, contoh `2026-10-23`.
- Tanggal dan waktu memakai ISO-8601 tanpa offset, contoh `2026-10-23T14:30:00`.
- Enum dikirim dan diterima sebagai string huruf kapital, contoh `AKTIF` atau `MASUK`.

Status HTTP yang digunakan:

| Status                      | Keterangan |
| --------------------------- | ---------- |
| `200 OK`                    | Read dan mutation yang berhasil. |
| `201 Created`               | Create yang berhasil. |
| `400 Bad Request`           | JSON tidak valid, tipe parameter salah, parameter wajib hilang, atau validasi gagal. |
| `401 Unauthorized`          | JWT tidak ada, tidak valid, atau kedaluwarsa; atau `X-API-KEY` salah pada endpoint internal. |
| `403 Forbidden`             | Role tidak berwenang, dapur di luar cakupan, atau origin CORS tidak diizinkan. Pesan: `Anda tidak memiliki akses ke resource ini.` |
| `404 Not Found`             | Resource tidak ditemukan. |
| `409 Conflict`              | Operasi tidak sesuai state resource, misalnya status pesanan final, stok tidak cukup, atau sinkronisasi sedang berjalan. |
| `500 Internal Server Error` | Error yang tidak tertangani. |
| `503 Service Unavailable`   | SIMBG1 atau SIMBG3 gagal dihubungi atau timeout. Pesan menyebut nama layanan terkait. |

### 4.3 Daftar endpoint

| Method   | Path                              | Akses                                 | Keterangan |
| -------- | --------------------------------- | ------------------------------------- | ---------- |
| `GET`    | `/actuator/health`                | Publik                                | Health check. |
| `GET`    | `/beranda`                        | Admin, Koordinator, Kepala, Petugas   | Ringkasan beranda. |
| `GET`    | `/`                               | Admin, Koordinator, Kepala, Petugas   | Ringkasan beranda format lama. |
| `GET`    | `/dapur`                          | Admin, Koordinator, Kepala, Petugas   | Daftar dapur. |
| `POST`   | `/dapur/sinkron`                  | Admin                                 | Sinkronisasi dapur dari SIMBG3. |
| `GET`    | `/bahan`                          | Admin, Koordinator, Kepala, Petugas   | Daftar bahan baku. |
| `POST`   | `/bahan/sinkron`                  | Admin                                 | Sinkronisasi bahan dari SIMBG1. |
| `PUT`    | `/bahan/{id}/stok-minimum`        | Admin, Kepala                         | Ubah stok minimum. |
| `GET`    | `/pemasok`                        | Admin, Koordinator, Kepala, Petugas   | Daftar pemasok. |
| `GET`    | `/pemasok/{id}`                   | Admin, Koordinator, Kepala, Petugas   | Detail dan histori pesanan pemasok. |
| `POST`   | `/pemasok/create`                 | Admin, Kepala                         | Buat pemasok. |
| `PUT`    | `/pemasok/{id}/update`            | Admin, Kepala                         | Ubah pemasok. |
| `DELETE` | `/pemasok/{id}/deactivate`        | Admin, Kepala                         | Nonaktifkan pemasok. |
| `GET`    | `/pesanan`                        | Admin, Koordinator, Kepala, Petugas   | Daftar pesanan. |
| `GET`    | `/pesanan/{id}`                   | Admin, Koordinator, Kepala, Petugas   | Detail pesanan. |
| `GET`    | `/pesanan/pemasok/{pemasokId}`    | Admin, Koordinator, Kepala, Petugas   | Pesanan milik satu pemasok. |
| `POST`   | `/pesanan/create`                 | Admin, Kepala, Petugas                | Buat pesanan. |
| `PUT`    | `/pesanan/{id}/update`            | Admin, Kepala, Petugas                | Ubah pesanan. |
| `PUT`    | `/pesanan/{id}/close`             | Admin, Kepala                         | Tutup pesanan sebagian diterima. |
| `DELETE` | `/pesanan/{id}/cancel`            | Admin, Kepala                         | Batalkan pesanan. |
| `GET`    | `/penerimaan`                     | Admin, Koordinator, Kepala, Petugas   | Daftar penerimaan. |
| `GET`    | `/penerimaan/{id}`                | Admin, Koordinator, Kepala, Petugas   | Detail penerimaan. |
| `GET`    | `/penerimaan/pesanan/{pesananId}` | Admin, Koordinator, Kepala, Petugas   | Penerimaan untuk satu pesanan. |
| `POST`   | `/penerimaan/create`              | Admin, Petugas                        | Catat penerimaan. |
| `GET`    | `/persediaan`                     | Semua role kecuali Operator Sekolah   | Ringkasan stok. |
| `GET`    | `/persediaan/{dapurId}/{bahanId}` | Semua role kecuali Operator Sekolah   | Detail batch dan histori mutasi. |
| `GET`    | `/persediaan/masa-simpan`         | Admin, Koordinator, Kepala, Petugas   | Prioritas masa simpan. |
| `GET`    | `/persediaan/batch/{id}/expired`  | Semua role kecuali Operator Sekolah   | Batch kedaluwarsa yang masih berstok. |
| `PUT`    | `/persediaan/batch/{id}/expired`  | Admin, Petugas                        | Keluarkan stok kedaluwarsa. |
| `GET`    | `/mutasi`                         | Admin, Koordinator, Kepala, Petugas   | Riwayat mutasi. |
| `POST`   | `/mutasi/adjustment`              | Admin, Petugas                        | Penyesuaian stok. |
| `GET`    | `/pemakaian`                      | Semua role kecuali Operator Sekolah   | Daftar pemakaian. |
| `GET`    | `/pemakaian/menu-tersedia`        | Admin, Petugas                        | Menu yang dapat dicatat pemakaiannya. |
| `POST`   | `/pemakaian/create`               | Admin, Petugas                        | Buat draft pemakaian. |
| `GET`    | `/pemakaian/{id}`                 | Semua role kecuali Operator Sekolah   | Detail pemakaian. |
| `PUT`    | `/pemakaian/{id}/konfirmasi`      | Admin, Petugas                        | Konfirmasi pemakaian dan kurangi stok. |
| `PUT`    | `/pemakaian/batalkan`             | Admin, Petugas                        | Batalkan draft pemakaian. |
| `GET`    | `/internal/persediaan`            | `X-API-KEY`                           | Stok layak per bahan untuk layanan lain. |
| `GET`    | `/internal/pesanan`               | `X-API-KEY`                           | Pesanan selesai atau ditutup. |
| `GET`    | `/internal/pesanan/{id}`          | `X-API-KEY`                           | Detail satu pesanan selesai atau ditutup. |

### 4.4 Beranda dan health check

#### `GET /beranda`

Ringkasan untuk `KEPALA_SPPG` dan `PETUGAS_SPPG` memakai dapur dari token. Pemasok aktif dihitung lintas dapur.

| Field response                   | Tipe   | Keterangan |
| -------------------------------- | ------ | ---------- |
| `jumlahPemasokAktif`             | number | Pemasok berstatus `AKTIF`. |
| `jumlahPesananBerjalan`          | number | Pesanan yang masih berjalan. |
| `jumlahPenerimaanHariIni`        | number | Penerimaan pada tanggal hari ini. |
| `jumlahBatchMendekatiKedaluwarsa`| number | Batch berstok yang mendekati kedaluwarsa. |
| `jumlahBatchKedaluwarsa`         | number | Batch kedaluwarsa yang masih berstok. |
| `jumlahPemakaianDraft`           | number | Pemakaian berstatus `DRAFT`. |

#### `GET /`

Format lama dari ringkasan beranda. `data[0]` berisi `jumlahPemasokAktif`, `jumlahPesananBerjalan`, `jumlahPenerimaanHariIni`, `jumlahBatchMendekatiKadaluarsa`, dan `jumlahBatchKadaluarsa`.

#### `GET /actuator/health`

Tidak memerlukan token. Dipakai juga oleh pipeline deploy untuk memeriksa container baru.

```json
{ "status": "UP" }
```

### 4.5 Dapur dan bahan baku

#### `GET /dapur`

| Query    | Wajib | Nilai                   |
| -------- | :---: | ----------------------- |
| `status` | Tidak | `AKTIF` atau `TIDAK_AKTIF` |

Kepala dan petugas hanya melihat dapurnya sendiri. Field response: `id`, `nama`, `lokasi`, `status`, `updatedAt`.

#### `GET /bahan`

| Query      | Wajib | Nilai |
| ---------- | :---: | ----- |
| `kategori` | Tidak | Nama kategori, contoh `Karbohidrat`. |
| `status`   | Tidak | `AKTIF`, `NONAKTIF`, atau `TIDAK_AKTIF`. Nilai lain mendapat `400`. |

Field response: `id`, `nama`, `kategori`, `satuan`, `stokMinimum`, `status`. Nilai `satuan`: `KG`, `LITER`, `PCS`, `PACK`, `GRAM`, `MILILITER`, `BUTIR`, atau `BUNGKUS`.

#### `POST /dapur/sinkron` dan `POST /bahan/sinkron`

Tanpa body. Sinkronisasi penuh dapur dari SIMBG3 atau bahan dari SIMBG1. Khusus `ADMIN`.

| Field response      | Tipe     | Keterangan |
| ------------------- | -------- | ---------- |
| `jumlahDitambahkan` | number   | Data baru yang dibuat. |
| `jumlahDiperbarui`  | number   | Data lama yang diperbarui. |
| `waktuSinkron`      | datetime | Waktu sinkronisasi dengan offset. |

Respons `409` menandakan sinkronisasi untuk replika tersebut sedang berjalan. Respons `503` menandakan sumber tidak tersedia.

Sinkronisasi otomatis berjalan saat startup dan setiap `MASTER_SYNC_INTERVAL_MENIT` menit, dengan nilai bawaan 15. Pengaturan `MASTER_SYNC_ENABLED=false` menonaktifkan sinkronisasi otomatis. Daftar dapur dan bahan menampilkan replika yang sudah pernah diterima dari sumbernya. Data contoh dan data lama yang belum tersinkron tetap tersimpan untuk transaksi historis.

#### `PUT /bahan/{id}/stok-minimum`

```json
{ "stokMinimum": 12.5 }
```

| Field         | Tipe   | Aturan |
| ------------- | ------ | ------ |
| `stokMinimum` | number | Wajib, tidak boleh negatif, dan tidak melebihi batas penyimpanan. |

Response berisi bahan baku yang sudah diperbarui.

### 4.6 Pemasok

#### `GET /pemasok`

Daftar pemasok, diurutkan berdasarkan ID.

| Query    | Wajib | Keterangan |
| -------- | :---: | ---------- |
| `search` | Tidak | Kata kunci pencarian. |
| `status` | Tidak | `AKTIF` atau `TIDAK_AKTIF`. |

```text
GET /pemasok?search=sejahtera&status=AKTIF
```

Field response: `id`, `nama`, `alamat`, `telepon`, `email`, `status`.

#### `GET /pemasok/{id}`

Response berisi `pemasok` (format seperti di atas) dan `historiPesanan` (format response pesanan pada 4.7). `KEPALA_SPPG` dan `PETUGAS_SPPG` hanya melihat histori pesanan dari dapur sendiri.

#### `POST /pemasok/create` dan `PUT /pemasok/{id}/update`

```json
{
  "nama": "Koperasi Ajeng",
  "telepon": "022-7200-1001",
  "alamat": "Jl. Merdeka No. 20, Bandung",
  "email": "ajeng@example.com"
}
```

| Field     | Tipe   | Aturan |
| --------- | ------ | ------ |
| `id`      | string | Hanya untuk update dan opsional. Jika diisi, harus sama dengan ID di URL. |
| `nama`    | string | Wajib. |
| `telepon` | string | Wajib. |
| `alamat`  | string | Wajib. |
| `email`   | string | Opsional. Jika diisi, harus berformat email valid. |

Create mengembalikan `201` dengan pemasok baru berstatus `AKTIF`. Update mengembalikan `200` tanpa data. Data pemasok `TIDAK_AKTIF` tetap bisa diubah.

#### `DELETE /pemasok/{id}/deactivate`

Menonaktifkan pemasok tanpa menghapus histori. Pesanan lama tetap bisa diterima atau ditutup setelah pemasok dinonaktifkan.

### 4.7 Pesanan pembelian

Nilai status pesanan: `DIPESAN`, `SEBAGIAN_DITERIMA`, `SELESAI`, `DITUTUP`, atau `DIBATALKAN`. Akses kepala dan petugas dibatasi ke dapur dari JWT.

#### `GET /pesanan`

Daftar pesanan terbaru.

| Query            | Wajib | Keterangan |
| ---------------- | :---: | ---------- |
| `search`         | Tidak | Kata kunci pencarian. |
| `status`         | Tidak | Status pesanan. |
| `dapurId`        | Tidak | Filter dapur. |
| `pemasokId`      | Tidak | Filter pemasok. |
| `tanggalMulai`   | Tidak | Batas awal tanggal pesanan, `YYYY-MM-DD`. |
| `tanggalSelesai` | Tidak | Batas akhir tanggal pesanan, `YYYY-MM-DD`. |

Filter `status`, `tanggalMulai`, dan `tanggalSelesai` yang dikirim kosong mendapat `400`.

```text
GET /pesanan?status=DIPESAN&dapurId=DPR0001&pemasokId=SUP0001&tanggalMulai=2026-10-01&tanggalSelesai=2026-10-31
```

| Field response        | Tipe   | Keterangan |
| --------------------- | ------ | ---------- |
| `id`                  | string | ID pesanan, contoh `PO0001`. |
| `pemasok`             | object | Data pemasok. |
| `dapur`               | object | Data dapur. |
| `namaPemasok`         | string | Nama pemasok. |
| `namaDapur`           | string | Nama dapur. |
| `tanggalPesanan`      | date   | Tanggal pesanan. Juga tersedia sebagai `tanggalPesan`. |
| `estimasiTanggalTiba` | date   | Estimasi tiba. Juga tersedia sebagai `estimasiTiba`. |
| `totalPesanan`        | number | Total nilai pesanan dalam rupiah. |
| `status`              | string | Status pesanan. |
| `catatan`             | string | Catatan pesanan. |

#### `GET /pesanan/{id}`

Response berisi:

- `pesanan`: format seperti daftar pesanan.
- `detailPesanan`: daftar detail berisi `id`, `bahanBaku`, `jumlahDipesan`, `hargaSatuan`, `subtotal`, `jumlahDiterima`, dan `sisaJumlah`.
- `penerimaan`: histori penerimaan (format pada 4.8).

#### `GET /pesanan/pemasok/{pemasokId}`

Histori pesanan milik satu pemasok dengan format seperti daftar pesanan.

#### `POST /pesanan/create`

`dapurId` wajib untuk `ADMIN`. Untuk kepala dan petugas, backend memakai `dapurId` dari JWT.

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

| Field                        | Tipe    | Aturan |
| ---------------------------- | ------- | ------ |
| `dapurId`                    | string  | Wajib untuk `ADMIN`. Diabaikan untuk role berbasis dapur. |
| `pemasokId`                  | string  | Wajib. |
| `tanggalPesanan`             | date    | Wajib. |
| `estimasiTanggalTiba`        | date    | Wajib. Nama lama `estimasiTiba` juga diterima. |
| `catatan`                    | string  | Opsional, maksimal 255 karakter. |
| `detail`                     | array   | Wajib, minimal satu item. Nama lama `createDetailPesananRequest` juga diterima. |
| `detail[].bahanBakuId`       | string  | Wajib. |
| `detail[].jumlahDipesan`     | integer | Wajib, lebih dari 0, bilangan bulat. |
| `detail[].hargaSatuan`       | integer | Wajib, lebih dari 0, bilangan bulat rupiah. |

Response `201` berisi pesanan baru berstatus `DIPESAN`.

#### `PUT /pesanan/{id}/update`

Mengubah pesanan yang masih dapat diedit. `id` di payload boleh disertakan dan harus sama dengan ID di URL. Dapur pesanan tetap mengikuti pesanan awal. Field lain sama dengan create, kecuali `tanggalPesanan` yang tidak diubah.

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

#### `PUT /pesanan/{id}/close` dan `DELETE /pesanan/{id}/cancel`

Tanpa body. `close` menutup pesanan berstatus `SEBAGIAN_DITERIMA` menjadi `DITUTUP`. `cancel` membatalkan pesanan yang belum memiliki penerimaan menjadi `DIBATALKAN`. Status yang tidak sesuai mendapat `409`.

### 4.8 Penerimaan barang

#### `GET /penerimaan`

Daftar penerimaan terbaru.

| Query            | Wajib | Keterangan |
| ---------------- | :---: | ---------- |
| `pemasokId`      | Tidak | Filter pemasok. |
| `dapurId`        | Tidak | Filter dapur. |
| `tanggalMulai`   | Tidak | `YYYY-MM-DD`. |
| `tanggalSelesai` | Tidak | `YYYY-MM-DD`. |

```text
GET /penerimaan?pemasokId=SUP0001&dapurId=DPR0001&tanggalMulai=2026-10-01&tanggalSelesai=2026-10-31
```

| Field response        | Tipe     | Keterangan |
| --------------------- | -------- | ---------- |
| `id`                  | string   | ID penerimaan. |
| `pesananId`           | string   | ID pesanan. |
| `namaPemasok`         | string   | Nama pemasok. |
| `namaDapur`           | string   | Nama dapur. |
| `tanggalPenerimaan`   | datetime | Waktu penerimaan. Juga tersedia sebagai `tanggalTerima`. |
| `nomorDokumen`        | string   | Nomor surat jalan atau dokumen. |
| `catatan`             | string   | Catatan penerimaan. |
| `jumlahJenisDiterima` | number   | Jumlah jenis bahan yang diterima. |

#### `GET /penerimaan/{id}`

Response berisi `penerimaan` (format seperti di atas) dan `detailPenerimaan`. Setiap detail berisi `id`, `detailPesananId`, `bahanBaku`, `namaBahan`, `jumlahDiterima`, `jumlahDitolak`, `alasanPenolakan`, `kodeBatch`, `tanggalKedaluwarsa` (juga sebagai `tanggalKadaluarsa`), dan `batchId`.

#### `GET /penerimaan/pesanan/{pesananId}`

Riwayat penerimaan untuk satu pesanan. Untuk filter berdasarkan pemasok, gunakan query `pemasokId` pada `GET /penerimaan`.

#### `POST /penerimaan/create`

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

| Field                         | Tipe     | Aturan |
| ----------------------------- | -------- | ------ |
| `pesananId`                   | string   | Wajib. |
| `tanggalPenerimaan`           | datetime | Wajib. |
| `nomorDokumen`                | string   | Opsional, maksimal 255 karakter. |
| `catatan`                     | string   | Opsional, maksimal 255 karakter. |
| `detail`                      | array    | Wajib, minimal satu item. Nama lama `detailPenerimaan` juga diterima. |
| `detail[].detailPesananId`    | string   | Wajib. |
| `detail[].jumlahDiterima`     | number   | Default 0, tidak boleh negatif, dan tidak melebihi sisa jumlah pesanan. |
| `detail[].jumlahDitolak`      | number   | Default 0, tidak boleh negatif. |
| `detail[].alasanPenolakan`    | string   | Wajib ketika `jumlahDitolak > 0`, maksimal 255 karakter. |
| `detail[].kodeBatch`          | string   | Wajib ketika `jumlahDiterima > 0`, maksimal 255 karakter. |
| `detail[].tanggalKedaluwarsa` | date     | Wajib ketika `jumlahDiterima > 0`. Nama lama `tanggalKadaluarsa` juga diterima. |

Aturan penting:

- Pesanan harus berstatus `DIPESAN` atau `SEBAGIAN_DITERIMA`. Pesanan dengan status final mendapat `409`.
- Minimal satu detail memiliki jumlah diterima atau ditolak lebih dari nol.
- Setiap detail yang diterima membuat satu batch persediaan dan satu mutasi `MASUK` beralasan `PENERIMAAN`.
- Status pesanan berubah menjadi `SEBAGIAN_DITERIMA` atau `SELESAI` sesuai sisa jumlah.
- Tanggal atau detail penerimaan yang tidak valid menghasilkan `400`.

### 4.9 Persediaan dan masa simpan

#### `GET /persediaan`

Ringkasan stok per kombinasi dapur dan bahan.

| Query      | Wajib | Keterangan |
| ---------- | :---: | ---------- |
| `dapurId`  | Tidak | Filter dapur. Tanpa filter, role berbasis dapur memakai dapur dari JWT. Jika meminta dapur lain, hasilnya `data: []`. |
| `kategori` | Tidak | Kategori bahan, tidak membedakan huruf besar dan kecil. |
| `kondisi`  | Tidak | `AMAN` atau `STOK_RENDAH`. |

```text
GET /persediaan?dapurId=DPR0001&kategori=Karbohidrat&kondisi=STOK_RENDAH
```

| Field response      | Tipe   | Keterangan |
| ------------------- | ------ | ---------- |
| `id`                | string | ID batch pertama pada kombinasi dapur dan bahan. |
| `dapurId`, `namaDapur` | string | Dapur. |
| `bahanBakuId`, `namaBahan`, `kategori`, `satuan` | string | Bahan baku. |
| `totalStokTersedia` | number | Total stok batch berstatus `AMAN` dan `MENDEKATI_KEDALUWARSA`. Batch kedaluwarsa tidak dihitung. |
| `stokMinimum`       | number | Stok minimum bahan. |
| `kondisiStok`       | string | `AMAN` jika total stok di atas stok minimum, selain itu `STOK_RENDAH`. |

#### `GET /persediaan/{dapurId}/{bahanId}`

Response berisi:

- `persediaan`: ringkasan seperti di atas.
- `batch`: daftar batch berisi `id`, `dapur`, `bahanBaku`, `detailPenerimaanId`, `kodeBatch`, `tanggalMasuk`, `tanggalKedaluwarsa` (juga sebagai `tanggalKadaluarsa`), `stokAwal`, `stokTersedia`, dan `statusMasaSimpan`.
- `historiMutasi`: riwayat mutasi dengan format pada 4.10.

Batch yang habis tetap tampil di detail dan histori.

#### `GET /persediaan/masa-simpan`

Batch berstok dengan urutan prioritas: `KEDALUWARSA`, `MENDEKATI_KEDALUWARSA`, lalu `AMAN`. Setiap status diurutkan berdasarkan tanggal kedaluwarsa terdekat. Batch `HABIS` tidak ditampilkan. `AHLI_GIZI` tidak dapat mengakses endpoint ini.

| Field response       | Tipe     | Keterangan |
| -------------------- | -------- | ---------- |
| `batchId`            | string   | ID batch. |
| `namaDapur`          | string   | Nama dapur. |
| `namaBahan`          | string   | Nama bahan. |
| `kodeBatch`          | string   | Kode batch dari penerimaan. |
| `tanggalMasuk`       | datetime | Waktu batch masuk. |
| `tanggalKedaluwarsa` | date     | Tanggal kedaluwarsa. Juga tersedia sebagai `tanggalKadaluarsa`. |
| `sisaHari`           | number   | Selisih hari dari hari ini. Bernilai negatif jika sudah lewat. |
| `stokTersedia`       | number   | Stok batch. |
| `statusMasaSimpan`   | string   | `AMAN`, `MENDEKATI_KEDALUWARSA`, atau `KEDALUWARSA`. |

#### `GET /persediaan/batch/{id}/expired`

Mengambil batch kedaluwarsa yang masih memiliki stok. Format response sama dengan item `batch` pada detail persediaan.

#### `PUT /persediaan/batch/{id}/expired`

Mengeluarkan stok kedaluwarsa dan membuat mutasi `KELUAR` beralasan `KEDALUWARSA`.

```json
{
  "jumlah": 1,
  "keterangan": "Stok kedaluwarsa dimusnahkan"
}
```

| Field        | Tipe   | Aturan |
| ------------ | ------ | ------ |
| `jumlah`     | number | Lebih dari 0 dan tidak melebihi stok tersedia. Nama lama `jumlahKeluar` juga diterima. |
| `keterangan` | string | Opsional, maksimal 255 karakter. |

Response `200` tanpa data.

### 4.10 Mutasi stok

#### `GET /mutasi`

Riwayat mutasi dari tanggal terbaru.

| Query         | Wajib | Nilai |
| ------------- | :---: | ----- |
| `dapurId`     | Tidak | Filter dapur. Tanpa filter, role berbasis dapur memakai dapur dari JWT. Jika meminta dapur lain, hasilnya `data: []`. |
| `bahanBakuId` | Tidak | Filter bahan. |
| `jenis`       | Tidak | `MASUK` atau `KELUAR`. |
| `alasan`      | Tidak | `PENERIMAAN`, `PENYESUAIAN`, `KEDALUWARSA`, atau `PEMAKAIAN`. Nilai lain mendapat `400`. |

| Field response      | Tipe     | Keterangan |
| ------------------- | -------- | ---------- |
| `id`                | string   | ID mutasi dengan format `MUT...`. |
| `batchId`           | string   | Batch yang berubah. |
| `dapurId`, `namaDapur` | string | Dapur. |
| `bahanBakuId`, `namaBahan` | string | Bahan baku. |
| `tanggalMutasi`     | datetime | Waktu mutasi. |
| `jenis`             | string   | `MASUK` atau `KELUAR`. |
| `jumlah`            | number   | Jumlah perubahan stok. |
| `alasan`            | string   | Alasan mutasi. |
| `stokSebelum`       | number   | Stok batch sebelum mutasi. |
| `stokSesudah`       | number   | Stok batch sesudah mutasi. |
| `referensiId`       | string   | ID dokumen sumber, misalnya detail penerimaan atau detail pemakaian. |
| `pemakaianId`       | string   | Hanya muncul untuk alasan `PEMAKAIAN` yang referensinya cocok dengan dapur dan bahan mutasi. |
| `keterangan`        | string   | Keterangan mutasi. |
| `dilakukanOleh`     | string   | Klaim `sub` pelaku. |
| `namaPelaku`        | string   | Klaim `nama` pelaku. |
| `kodeBatch`         | string   | Hanya muncul pada `mutasiStok` di detail pemakaian. |
| `tanggalKedaluwarsa`| date     | Hanya muncul pada `mutasiStok` di detail pemakaian. |

#### `POST /mutasi/adjustment`

Membuat penyesuaian stok masuk atau keluar dengan alasan `PENYESUAIAN`.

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

| Field         | Tipe   | Aturan |
| ------------- | ------ | ------ |
| `dapurId`     | string | Wajib. |
| `bahanBakuId` | string | Wajib. Nama lama `bahanId` juga diterima. |
| `batchId`     | string | Wajib. Batch harus ada dan milik dapur serta bahan tersebut; selain itu mendapat `400`. |
| `jenis`       | string | Wajib, `MASUK` atau `KELUAR`. Nama lama `jenisPenyesuaian` juga diterima. |
| `jumlah`      | number | Wajib, lebih dari 0. |
| `keterangan`  | string | Wajib, maksimal 255 karakter. |

Response `201` berisi mutasi yang dibuat. Payload invalid menghasilkan `400`. Mutasi keluar yang melebihi stok batch menghasilkan `409`.

Saat aplikasi mulai dengan `ddl-auto=update`, skema PostgreSQL lama diperbarui agar kolom alasan juga menerima `PEMAKAIAN`. API menggunakan ejaan `KEDALUWARSA` dan `MENDEKATI_KEDALUWARSA` untuk respons.

Saat sequence mutasi dibuat, nomor awal diambil dari nomor terbesar pada ID mutasi yang sudah tersimpan ditambah satu. Penerimaan, penyesuaian, pengeluaran kedaluwarsa, pemakaian, dan data contoh memakai sequence yang sama. Format ID `MUT...` tetap berlaku setelah restart.

### 4.11 Pemakaian bahan

Status pemakaian: `DRAFT`, `DIKONFIRMASI`, atau `DIBATALKAN`.

#### `GET /pemakaian/menu-tersedia`

```http
GET /api/pemakaian/menu-tersedia?tanggal=2026-11-24&dapurId=DPR0001
Authorization: Bearer <JWT>
```

| Query     | Wajib | Keterangan |
| --------- | :---: | ---------- |
| `tanggal` | Ya    | Tanggal menu, `YYYY-MM-DD`. |
| `dapurId` | Untuk `ADMIN` | `PETUGAS_SPPG` selalu memakai dapur dari JWT. |

SIMBG4 mengambil pemetaan sekolah dari SIMBG3 lalu meminta menu `DISETUJUI` ke SIMBG1 untuk setiap sekolah. Pemakaian berstatus `DRAFT` atau `DIKONFIRMASI` menyembunyikan menu di dapur yang sama. Pemakaian `DIBATALKAN` mengizinkan menu muncul kembali.

Field response: `menuSiklusId`, `namaMenu`, `tanggal`, `sekolahId`, `namaSekolah`, dan `targetPenerima`. Daftar kosong mendapat `200` dengan `data: []`. Kegagalan atau timeout layanan mendapat `503`.

#### `POST /pemakaian/create`

```http
POST /api/pemakaian/create?dapurId=DPR0001
Authorization: Bearer <JWT>
Content-Type: application/json

{
  "menuSiklusId": "MSK0001",
  "jumlahPorsi": 120
}
```

| Parameter            | Lokasi | Aturan |
| -------------------- | ------ | ------ |
| `dapurId`            | Query  | Opsional untuk `ADMIN`. Jika dihilangkan, SIMBG4 memakai satu-satunya dapur lokal yang melayani sekolah menu. Diabaikan untuk `PETUGAS_SPPG`. |
| `menuSiklusId`       | Body   | Wajib. |
| `jumlahPorsi`        | Body   | Opsional, lebih dari 0. Default memakai `targetPenerima` dari menu. |

SIMBG1 menyediakan resep lewat `GET /api/internal/menu-siklus/{id}/kebutuhan-bahan`. SIMBG4 memerlukan `tanggal`, `sekolahId`, dan `status` bersama data resep untuk memvalidasi menu. Kuantitas `jumlahPerPorsiResep` dikalikan dengan jumlah porsi yang diminta. Jika respons juga memberikan kuantitas total `jumlah` untuk resep, total tersebut diskalakan menurut `jumlahPorsi / targetPorsiResep`.

Respons `201` berisi pemakaian `DRAFT` (format pada 4.12). Pembuatan draft tidak mengubah stok.

| Status | Penyebab |
| ------ | -------- |
| `400`  | Tanggal menu sudah lewat atau jumlah porsi tidak positif. |
| `404`  | Menu tidak ditemukan. |
| `409`  | Menu belum disetujui, sekolah di luar cakupan dapur, atau pemakaian ganda. |
| `503`  | SIMBG1 atau SIMBG3 gagal dihubungi atau timeout. |

#### `GET /pemakaian`

```http
GET /api/pemakaian?status=DRAFT&tanggalMulai=2026-11-01&tanggalSelesai=2026-11-30
Authorization: Bearer <JWT>
```

| Query            | Wajib | Keterangan |
| ---------------- | :---: | ---------- |
| `status`         | Tidak | `DRAFT`, `DIKONFIRMASI`, atau `DIBATALKAN`. |
| `tanggalMulai`   | Tidak | Batas awal tanggal produksi, inklusif, `YYYY-MM-DD`. |
| `tanggalSelesai` | Tidak | Batas akhir tanggal produksi, inklusif, `YYYY-MM-DD`. |

Filter invalid mendapat `400`. `ADMIN` dan `KOORDINATOR_BGN` dapat membaca semua dapur. `KEPALA_SPPG`, `PETUGAS_SPPG`, dan `AHLI_GIZI` melihat dapur sesuai JWT. Hasil diurutkan dari tanggal produksi terbaru. Hasil kosong mendapat `200` dengan `data: []`.

Field response: `id`, `namaDapur`, `namaMenu`, `tanggalProduksi`, `jumlahPorsi`, `status`, dan `namaPembuat`.

### 4.12 Detail, konfirmasi, dan pembatalan pemakaian

| Method dan path | Perilaku |
| --- | --- |
| `GET /pemakaian/{id}` | Membaca detail dari SIMBG4 dan menghitung stok layak serta kekurangan saat request. Riwayat mutasi per batch tersedia untuk status `DIKONFIRMASI`. Alasan pembatalan tersedia untuk status `DIBATALKAN`. |
| `PUT /pemakaian/{id}/konfirmasi` | Mengambil stok layak dari tanggal kedaluwarsa terdekat, lalu tanggal masuk terlama. Setiap batch yang dipakai menghasilkan satu mutasi `KELUAR` beralasan `PEMAKAIAN`. |
| `PUT /pemakaian/batalkan` | Membatalkan draft dan menyimpan alasan, identitas pelaku, serta waktu pembatalan tanpa mengubah stok. |

Detail mengikuti izin dan cakupan dapur pada daftar. Konfirmasi dan pembatalan dapat dilakukan oleh `ADMIN` dan `PETUGAS_SPPG` terhadap pemakaian `DRAFT` yang berada dalam cakupannya. Ketiga endpoint mengembalikan `200` dengan format pemakaian berikut:

| Field response       | Tipe     | Keterangan |
| -------------------- | -------- | ---------- |
| `id`                 | string   | ID pemakaian, contoh `PMK0001`. |
| `dapurId`, `namaDapur` | string | Dapur. |
| `menuSiklusId`, `namaMenu` | string | Menu siklus dari SIMBG1. |
| `tanggalProduksi`    | date     | Tanggal produksi. |
| `jumlahPorsi`        | number   | Jumlah porsi. |
| `status`             | string   | Status pemakaian. |
| `dibuatOleh`, `namaPembuat` | string | Pembuat draft. |
| `detail`             | array    | Detail per bahan (lihat tabel berikutnya). |
| `createdAt`, `updatedAt` | datetime | Muncul jika tersedia. |
| `dikonfirmasiOleh`, `namaPengonfirmasi`, `dikonfirmasiAt` | string, datetime | Pelaku dan waktu finalisasi. Muncul setelah konfirmasi atau pembatalan. |
| `alasanPembatalan`   | string   | Muncul untuk status `DIBATALKAN`. |
| `mutasiStok`         | array    | Muncul untuk status `DIKONFIRMASI`. Format mutasi pada 4.10, ditambah `kodeBatch` dan `tanggalKedaluwarsa`. |

| Field `detail[]`  | Tipe   | Keterangan |
| ----------------- | ------ | ---------- |
| `id`              | string | ID detail, contoh `DPM0001`. |
| `bahanBakuId`, `namaBahan`, `satuan` | string | Bahan baku. |
| `jumlahKebutuhan` | number | Kebutuhan dari resep. |
| `jumlahDipakai`   | number | Jumlah yang dipakai saat konfirmasi. |
| `stokLayak`       | number | Stok layak saat request. |
| `kekurangan`      | number | Selisih kebutuhan dan stok layak, tidak pernah negatif. |

Payload konfirmasi opsional. Detail yang tidak diberikan memakai `jumlahKebutuhan`.

```json
{
  "detail": [
    { "id": "DPM0001", "jumlahDipakai": 2.5 }
  ]
}
```

| Field                    | Tipe   | Aturan |
| ------------------------ | ------ | ------ |
| `detail`                 | array  | Opsional. |
| `detail[].id`            | string | Wajib, ID detail milik pemakaian tersebut. |
| `detail[].jumlahDipakai` | number | Wajib, lebih dari 0. |

Jika stok kurang, respons `409` memuat daftar bahan di `data`. Stok dan status draft tetap utuh.

```json
{
  "status": 409,
  "message": "Stok layak tidak mencukupi untuk konfirmasi pemakaian bahan",
  "timestamp": "2026-11-24T08:00:00+07:00",
  "data": [
    {
      "id": "DPM0001",
      "bahanBakuId": "BAH0001",
      "namaBahan": "Beras",
      "satuan": "KG",
      "dibutuhkan": 2.5,
      "stokLayak": 1.25,
      "kurang": 1.25
    }
  ]
}
```

ID detail yang salah atau jumlah tidak positif mendapat `400`.

Payload pembatalan wajib memuat ID dan alasan.

```json
{
  "id": "PMK0001",
  "alasan": "Produksi dijadwalkan ulang"
}
```

| Field    | Tipe   | Aturan |
| -------- | ------ | ------ |
| `id`     | string | Wajib. |
| `alasan` | string | Wajib. |

### 4.13 Endpoint internal

Endpoint ini dipakai layanan SIMBG lain dan memerlukan header `X-API-KEY` (lihat 4.1).

#### `GET /internal/persediaan`

| Query         | Wajib | Keterangan |
| ------------- | :---: | ---------- |
| `dapurId`     | Ya    | Dapur yang diminta. Nilai kosong mendapat `400`. |
| `bahanBakuId` | Tidak | Batasi ke satu bahan. |

Hanya batch berstatus `AMAN` dan `MENDEKATI_KEDALUWARSA` yang dihitung sebagai stok layak.

| Field response | Tipe   | Keterangan |
| -------------- | ------ | ---------- |
| `bahanBakuId`, `namaBahan`, `satuan` | string | Bahan baku. |
| `stokLayak`    | number | Total stok layak pakai. |
| `stokMinimum`  | number | Stok minimum bahan. |
| `kondisiStok`  | string | `AMAN` atau `STOK_RENDAH`. |

#### `GET /internal/pesanan`

Daftar pesanan berstatus `SELESAI` atau `DITUTUP`.

| Query            | Wajib | Keterangan |
| ---------------- | :---: | ---------- |
| `dapurId`        | Tidak | Filter dapur. |
| `tanggalMulai`   | Tidak | Batas awal tanggal pesanan, inklusif, `YYYY-MM-DD`. |
| `tanggalSelesai` | Tidak | Batas akhir tanggal pesanan, inklusif, `YYYY-MM-DD`. |

#### `GET /internal/pesanan/{id}`

Detail satu pesanan berstatus `SELESAI` atau `DITUTUP`.

| Field response                | Tipe   | Keterangan |
| ----------------------------- | ------ | ---------- |
| `id`                          | string | ID pesanan. |
| `dapurId`                     | string | Dapur pemesan. |
| `pemasok`                     | object | Data pemasok. |
| `tanggalPesanan`              | date   | Tanggal pesanan. |
| `status`                      | string | `SELESAI` atau `DITUTUP`. |
| `detail[].id`                 | string | ID detail pesanan. |
| `detail[].bahanBakuId`, `detail[].namaBahan` | string | Bahan baku. |
| `detail[].jumlahDiterima`     | number | Jumlah yang benar-benar diterima. |
| `detail[].hargaSatuan`        | number | Harga satuan dalam rupiah. |
| `detail[].nilaiDiterima`      | number | `jumlahDiterima × hargaSatuan`, dibulatkan ke rupiah terdekat dengan `HALF_UP`. |
| `totalNilaiDiterima`          | number | Jumlah seluruh `nilaiDiterima`. |

## 5. Hasil Load Test dan Stress Test

Apache JMeter digunakan untuk menguji endpoint `GET /api/persediaan?page=1` pada 29 November 2026. Tabel membandingkan load test dengan sesi stress test terbaru. VU berarti *virtual user* dan p95 menunjukkan waktu respons yang dicapai oleh sekitar 95% request.

| Metrik | Load test (10 VU) | Stress test terbaru (puncak 86 VU) |
| --- | ---: | ---: |
| Total request | 2.265 | 6.445 |
| Error | 0% | 0% |
| Throughput rata-rata | 32,24 request/detik | 64,45 request/detik |
| Waktu respons rata-rata | 289,54 ms | 575,29 ms |
| p95 | 323 ms | 1.013,70 ms |
| p99 | 553 ms | 1.782 ms |
| Waktu respons terlama | 798 ms | 5,095 detik |
| Request di atas 1 detik | 0 | 331 (5,14%) |

Semua request mendapat HTTP 200 dan selesai dalam 10 detik. Dengan target p95 maksimal 1 detik, load test memenuhi target dan stress test terbaru melewatinya sekitar 14 ms. Stress test menargetkan 100 VU dengan ramp-up 100 detik dan durasi thread group 85 detik. Puncak yang tercatat adalah 86 VU aktif secara bersamaan, sehingga kestabilan di 100 VU masih perlu diuji.

### 5.1 Dashboard Load Test

![Dashboard Apache JMeter untuk load test endpoint persediaan](./images/load-test-report.png)

### 5.2 Dashboard Stress Test Terbaru

Dashboard ini menampilkan sesi terbaru pada 29 November 2026 pukul 19.06–19.08 WIB. Unduh atau klon repositori untuk membuka [dashboard HTML](./docs/stress-test-result/index.html) secara lokal.

![Dashboard Apache JMeter untuk sesi stress test terbaru endpoint persediaan](./images/stress-test-result.png)

Untuk membuat ulang laporan dari file `.jtl` gabungan, filter waktu sesi dengan format `yyyyMMddHHmmss` dan gunakan folder output baru atau kosong.

```bash
TZ=Asia/Jakarta jmeter -g docs/stress-test-result.jtl \
  -Jjmeter.reportgenerator.start_date=20261129190652 \
  -Jjmeter.reportgenerator.end_date=20261129190833 \
  -Jjmeter.reportgenerator.overall_granularity=10000 \
  -o docs/stress-test-latest-report
```

## 6. Profiling

Profiling SIMBG4 menggunakan dashboard Grafana untuk mengamati waktu respons HTTP, penggunaan memori JVM, dan penggunaan sumber daya host EC2. Prometheus mengambil metrik aplikasi yang disediakan Spring Boot Actuator dan Micrometer melalui `GET /api/actuator/prometheus`.

### 6.1 Profiling Aplikasi

Dashboard **SIMBG 4 · Aplikasi** menampilkan metrik HTTP dan JVM dalam rentang 15 menit.

![Dashboard Grafana untuk profiling aplikasi SIMBG4](./images/profiling-appllication.jpg)

| Metrik | Nilai terakhir pada dashboard |
| --- | ---: |
| Status scrape | `UP` |
| Laju operasi HTTP | 0,200 operasi/detik |
| Durasi HTTP rata-rata | 3,97 ms |
| Durasi HTTP maksimum | 6,10 ms |
| Heap JVM terpakai | 128 MiB (13,04%) |
| Non-heap JVM terpakai | 135 MiB (10,65%) |

Dalam rentang pengamatan, penggunaan heap sempat mencapai 198 MiB sebelum turun ke 128 MiB. Panel **Errors** menampilkan `No data`, sehingga tingkat error untuk rentang tersebut belum dapat ditentukan dari panel itu.

### 6.2 Profiling Hardware

Dashboard **SIMBG 4 · EC2** menampilkan penggunaan CPU, memori, jaringan, dan disk host dalam rentang 30 menit.

![Dashboard Grafana untuk profiling host EC2 SIMBG4](./images/profiling-hardware.jpg)

| Metrik | Nilai pada dashboard |
| --- | ---: |
| Status scrape | `UP` |
| CPU | 1,7% terpakai dari 2 core |
| RAM | 39,7% terpakai dari 4 GiB |
| Filesystem root | 35,6% terpakai dari 18 GiB |
| Kapasitas swap | 0 B |

Penggunaan CPU host pada tangkapan layar masih rendah. Untuk menilai apakah CPU atau memori membatasi performa API, cocokkan grafik host dan aplikasi dengan waktu kenaikan p95 saat uji beban.

### 6.3 Mengulang Pengamatan

1. Jalankan backend sesuai [cara menjalankan repository](#3-cara-menjalankan-repository), lalu periksa endpoint metrik lokal.

   ```bash
   curl --fail --silent --show-error http://localhost:8084/api/actuator/prometheus
   ```

2. Pada [konfigurasi contoh Prometheus](./prometheus.yaml), sesuaikan target job `simbg4-app` dengan alamat backend yang dapat dijangkau dari Prometheus. Untuk backend dengan konfigurasi default, gunakan port `8084` dan ubah `metrics_path` menjadi `/api/actuator/prometheus`. Jika Prometheus dan backend berjalan langsung pada mesin yang sama, gunakan target `localhost:8084`.
3. Di Grafana, pastikan status scrape aplikasi dan EC2 menunjukkan `UP`. Pilih rentang waktu yang sama di kedua dashboard, lalu amati kondisi awal sebelum menjalankan skenario JMeter untuk `GET /api/persediaan?page=1`. [Test plan JMeter](./docs/Load%20Test%20%26%20Stress%20Test%20API%20SIMBG4%20Request.jmx)
4. Catat waktu mulai dan selesai pengujian. Bandingkan p95, throughput, dan error dari JMeter dengan grafik HTTP, heap JVM, CPU, dan RAM pada rentang waktu yang sama. Tangkapan layar di atas mendokumentasikan kondisi pada rentang waktu yang tampil di Grafana. Angka uji beban 29 November 2026 tersedia di [bagian 5](#5-hasil-load-test-dan-stress-test).
