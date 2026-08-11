# BlastAI v2 — 2048 Blast Bot

Versi 2 menggunakan AccessibilityService + screenshot + Google ML Kit OCR.

Fitur:
- Papan 8 x 5.
- Membaca angka tile dari layar.
- Mencari kelompok angka yang terhubung 4-arah.
- Memilih kelompok berdasarkan ukuran, nilai hasil merge, dan posisi.
- Tap satu tile di kelompok terpilih.
- Membaca papan kembali setelah animasi.
- Tidak membutuhkan Android Studio di komputer; project dapat dibuild dengan GitHub Actions.

## Cara build
1. Upload seluruh isi folder ini ke repository GitHub.
2. Pastikan `.github/workflows/build-apk.yml` ikut ter-upload.
3. Buka tab Actions dan tunggu workflow selesai.
4. Download artifact `BlastAI-v2-debug-apk`.
5. Install APK di HP.
6. Buka BlastAI dan aktifkan Accessibility untuk BlastAI.
7. Buka game, kembali ke BlastAI, tekan Start Bot.

## Catatan
OCR bekerja paling baik pada tampilan portrait seperti screenshot contoh. Jika posisi papan pada HP berbeda, gunakan pengaturan Board Top/Bottom di aplikasi.
