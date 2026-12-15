# Pengumpul Tugas MBKM

REST API untuk pengumpulan laporan dan tugas akhir MBKM. Frontend: [PengumpulTugasMBKM-web](https://github.com/yahyahouse/PengumpulTugasMBKM-web).

## Stack

- Java 21, Spring Boot 4.2
- PostgreSQL
- Spring Security + JWT (jjwt 0.13)
- springdoc-openapi (Swagger UI)

## Menjalankan

1. Siapkan PostgreSQL dengan schema `mbkm_app`. Koneksi default ada di `src/main/resources/application.properties` (`jdbc:postgresql://localhost:5432/postgres?currentSchema=mbkm_app`).
2. `cp .env.example .env` lalu isi minimal `JWT_SECRET`. File `.env` di-ignore git dan dibaca otomatis oleh Spring Boot.
3. `./mvnw spring-boot:run`

API berjalan di `http://localhost:8083`. Swagger UI: `http://localhost:8083/swagger-ui.html`.

## Environment variable

| Variable | Fungsi | Default |
| --- | --- | --- |
| `JWT_SECRET` | Kunci tanda tangan JWT (HS512, minimal 64 karakter). Wajib, aplikasi tidak start tanpanya. | - |
| `MAIL_USERNAME`, `MAIL_PASSWORD` | Akun SMTP Gmail (app password) untuk email reset password | kosong |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | Koneksi PostgreSQL | PostgreSQL lokal, `postgres`/`postgres` |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | Membuat admin pertama saat start jika belum ada admin. Jika email sudah terdaftar, akun itu diberi role ADMIN. | kosong (dilewati) |
| `ADMIN_USERNAME` | Username admin yang dibuat | `administrator` |
| `CORS_ALLOWED_ORIGINS` | Origin frontend yang boleh memanggil API, dipisah koma | `http://localhost:5173` |

## Role

- **MAHASISWA**: semua pendaftaran lewat `POST /api/v1/auth/register`. Field `role` dari client tidak dipakai.
- **ADMIN**: admin pertama dari `ADMIN_EMAIL`/`ADMIN_PASSWORD`.
- **DOSEN**: diberikan admin lewat `POST /api/v1/admin/lecturers/{userId}`. `DELETE /api/v1/admin/lecturers/{dosenId}` mencabutnya.

## Test

```bash
./mvnw test   # laporan coverage di target/site/jacoco
```
