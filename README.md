# Vision AI Studio 1.5

Created and Developed by AngkuRiz. Intelligent Editing. Unlimited Creativity.

## Membuat APK (lewat GitHub, gratis untuk repository publik)
1. Buat repository baru di github.com.
2. Ekstrak ZIP ini, unggah seluruh isinya ke repository, termasuk folder `.github`.
3. Buka tab **Actions** > **Build APK** > **Run workflow**.
4. Setelah selesai, unduh **VisionAIStudio-apk**, ekstrak, lalu pasang `app-debug.apk`
   (izinkan "instal aplikasi tidak dikenal"). Butuh Android 10 atau lebih baru.

APK ini versi debug: untuk pemakaian pribadi, bukan untuk Play Store. Sebelum memasang
build baru, hapus dulu versi lama (kunci tanda tangannya berbeda tiap build).

Status: pipeline dan kode Android BELUM pernah di-build atau diuji di perangkat.

## Versi web (PWA)
Unggah isi folder `web/` ke hosting HTTPS mana pun, buka di Chrome, pilih "Tambahkan ke layar utama".

## Mengubah editor
Sunting `src/editor.html`, lalu jalankan `python3 build.py`.

## Subtitle otomatis (APK)
Whisper base berjalan di perangkat lewat Transformers.js. Diunduh saat build oleh `fetch-model.sh`.

## Fitur
Impor, timeline satu trek, belah, pangkas, susun, undo/redo, Edit Otomatis (analisis suara dan gambar, pilih bagian sesuai durasi target),
kecepatan, zoom, warna, volume, fade, transisi, musik latar yang mengecil otomatis, teks,
impor/unduh SRT, watermark, sisipan gambar/logo, green screen, efek, gerak kamera, gaya teks, penjernih suara, periksa kualitas, rasio 9:16/16:9/1:1/4:5, ekspor sampai 1080p, simpan/buka proyek.

## Belum ada
Terjemahan, AI generatif, asisten AI di APK/PWA (hanya ada di halaman claude.ai), hapus background, B-roll, motion graphics,
multitrack, keyframe, installer Windows, AAB, backend/cloud, plugin.
