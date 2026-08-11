# Blast AI — 2048 Blast Bot

Bot ringan Android untuk 2048 Blast. Project ini dibuat supaya APK dapat dibuild
**tanpa Android Studio dan tanpa Android SDK di komputer Anda**, menggunakan GitHub Actions.

## Cara membuat APK

1. Buat akun/login di GitHub.
2. Buat repository baru, misalnya `BlastAI`.
3. Upload **isi folder `BlastAI`** ke repository tersebut.
   Pastikan file `.github/workflows/build-apk.yml` ikut ter-upload.
4. Buka tab **Actions** di repository.
5. Pilih **Build Blast AI APK**.
6. Tekan **Run workflow**.
7. Tunggu sampai proses selesai.
8. Buka hasil workflow tersebut. Di bagian **Artifacts**, download `BlastAI-debug`.
9. Ekstrak ZIP artifact. Di dalamnya ada `app-debug.apk`.
10. Kirim APK ke HP dan instal.

## Di HP setelah instal

1. Buka **Blast AI**.
2. Tekan **Aktifkan Accessibility**.
3. Cari **Blast AI** di daftar Aksesibilitas dan aktifkan.
4. Kembali ke Blast AI.
5. Tekan **Buka 2048 Blast**.
6. Tekan **Mulai / Berhenti Bot** untuk menjalankan bot.

## Penting

- Versi ini adalah prototype khusus layout 2048 Blast pada screenshot yang diberikan.
- Bot menggunakan computer vision ringan berbasis warna, bukan model AI cloud.
- Jangan langsung meninggalkan bot berjalan lama. Tes beberapa langkah terlebih dahulu.
- Game dapat berubah tampilan/layout setelah update, sehingga koordinat dan warna mungkin perlu dikalibrasi.
- Bot ini tidak menggunakan root.
- Penggunaan bot pada game online dapat melanggar aturan game dan berisiko terhadap akun.

## Jika build gagal

Kirim screenshot bagian **Actions → Build Blast AI APK → build** yang berwarna merah.
Saya bisa bantu memperbaikinya.
