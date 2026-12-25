# 7Ai — Development Checklist

Status per **v0.3**, disusun dari review source code (25 Des 2026). Centang berarti ada di kode saat ini. **Belum ada satu pun yang diuji di perangkat fisik**, jadi `[x]` berarti "diimplementasikan", bukan "terbukti berfungsi".

> Legenda: `[x]` implemented · `[~]` sebagian · `[ ]` belum ada

---

## Phase 1 — Foundation
- [x] Android project (Kotlin + Compose, AGP 8.7.3, minSdk 26, targetSdk 28 sengaja, arm64-v8a saja)
- [x] UI dasar: Home grid 8 menu, tema Dark Neon (`Theme.kt`, `HomeGrid.kt`)
- [x] Debian Runtime Manager (`RuntimeManager.kt`)
- [x] Installer framework (`Downloader.kt` + `Extractor.kt`): resume download, SHA-256, retry 3x, proteksi path-traversal, rootfs dikunci per versi
- [x] Download: versi image yang sudah hilang dari server (404) otomatis diganti versi terbaru pada percobaan berikutnya

## Phase 2 — Hermes Integration
- [x] Hermes Installer (`HermesManager.install`, `install.sh` resmi Nous Research)
- [ ] Dependency Manager terpisah (masih satu perintah `apt-get` inline)
- [~] Configuration Manager (set `model.provider`, `model.default`, `.env`; belum ada UI konfigurasi umum)
- [x] API Bridge (HTTP `127.0.0.1:8642`, endpoint OpenAI-compatible, bearer token acak per start)
- [x] Runtime Controller (PRoot: start/stop gateway, `HermesManager.running` = status proses nyata)

## Phase 3 — AI Platform
- [~] Multi-provider: 5 provider sudah ada (OpenRouter, DeepSeek, Gemini, OpenAI, NVIDIA NIM). ID provider dan env var dicocokkan dengan dokumentasi Hermes. Belum ada: Anthropic, Ollama, Nous Portal (OAuth), custom endpoint, fallback model, test connection
- [ ] Model selector UI (baru input teks ID model)
- [x] Chatbot dasar (`HermesPanel.kt`), tampilan chat terpisah dari log instalasi
- [x] Streaming response (SSE di `HermesManager.chat`)
- [x] Riwayat chat persisten di SQLite (`ChatStore`); 40 pesan terakhir dikirim sebagai konteks; pesan hanya disimpan setelah balasan lengkap
- [ ] Multiple conversation (saat ini satu riwayat global)
- [ ] Regenerate, edit prompt, copy, markdown, code highlighting, upload gambar/dokumen, voice, system prompt/personality, export, pencarian
- [ ] Penggunaan token / estimasi biaya

## Phase 4 — AI Coding
- [ ] Code Editor
- [~] File Explorer (`FileManagerScreen`): hanya jelajah dan baca (maks 20 KB), di dalam rootfs. Belum bisa buat/edit/hapus/ganti nama
- [~] Terminal (`TerminalScreen`): jalan, tapi tiap perintah proses baru tanpa PTY dan tanpa stdin. `cd` tidak terbawa; `vim`, REPL, dan prompt interaktif tidak bisa
- [ ] Git Manager
- [ ] Package / Build / Test Runner UI
- [ ] Alur Autonomous Coding di app (plan → code → run → test → fix → report)

## Phase 5 — Advanced Agent
- [ ] Memory management UI
- [ ] Skill Management
- [ ] Tool Configuration
- [ ] Subagent Management
- [ ] Uncensored Mode (system prompt kustom, developer mode)
- [~] Hermes Control Center: ada Install, Start, Stop, pilih provider/model. Belum ada Restart, Status, Process Monitor, viewer Logs, System Prompt Editor
- [ ] Layar Agent Manager, Memory & Skills, AI Providers, Security Center (tile ada di Home, layarnya "Segera hadir")

## Phase 6 — Background & Stability
- [~] Foreground Service (`HermesService`): menjaga proses app saat di background. Cek gateway tiap 10 detik; layanan berhenti sendiri bila gateway mati, tidak ada notifikasi "berjalan" palsu. Tidak START_STICKY: bila Android mematikan proses, gateway tidak otomatis pulih
- [ ] Auto Recovery / Runtime Restart (deteksi sudah ada lewat `running`, pemulihan belum)
- [ ] Agent Notification (status, tugas selesai)
- [ ] Battery Awareness
- [ ] Resume Interrupted Tasks (resume download sudah ada; resume task agent belum)
- [ ] Backup & Restore
- [ ] Repair Installation / Update Hermes / Uninstall

## Phase 7 — Release
- [x] CI build APK (GitHub Actions `apk.yml`)
- [ ] ⚠️ CI gagal sampai secret `KEYSTORE_B64` dan `KEYSTORE_PASSWORD` diisi di repo
- [ ] Pengujian tiap fitur di perangkat fisik ARM64 beragam
- [ ] Verifikasi PRoot dari repo Termux berjalan dengan `targetSdk 28` di berbagai versi Android

---

## Acceptance Criteria (PRD §19)

| # | Kriteria | Status |
|---|---|---|
| 1 | APK terpasang di Android ARM64 | ⚠️ CI belum sukses (secret keystore kosong) |
| 2 | Debian terpasang otomatis | ✅ implemented, belum diuji di device |
| 3 | Hermes terpasang tanpa Termux | ✅ implemented, **flag `--skip-computer-use` belum terverifikasi** |
| 4 | Hermes berhasil dijalankan | ✅ implemented (gateway + health check) |
| 5 | API Bridge ↔ Android | ✅ implemented (127.0.0.1:8642) |
| 6 | Pengguna hubungkan provider AI | ⚠️ 5 provider via API key; belum ada OAuth/custom |
| 7 | Chatbot kirim/terima respons | ✅ implemented |
| 8 | Streaming berfungsi | ✅ implemented |
| 9 | Riwayat percakapan tersimpan | ✅ SQLite (satu percakapan global) |
| 10 | Hermes jalankan tugas coding di workspace | ❌ belum ada UI coding workspace |
| 11 | Terminal dapat digunakan | ⚠️ perintah non-interaktif saja |
| 12 | Agent jalan di background | ⚠️ foreground service ada, belum ada auto-recovery |
| 13 | Data tidak hilang setelah restart | ⚠️ riwayat chat ya; API key dan konfigurasi provider tidak disimpan di app |
| 14 | Error instalasi dapat didiagnosis & diperbaiki | ⚠️ retry 3x + log; belum ada "Repair Installation" |

**Kesimpulan:** app berada di sekitar **Phase 3 dengan sebagian Phase 4 dan 6**. Fondasi (Debian, Hermes, API bridge, chat streaming, riwayat SQLite) nyata, bukan mock. Risiko terbesar sekarang bukan fitur yang kurang, tapi **belum adanya uji di perangkat sungguhan**.

---

## Known Issues
- [ ] CI gagal: secret `KEYSTORE_B64` / `KEYSTORE_PASSWORD` belum diisi
- [ ] Flag `--skip-computer-use` di `HermesManager.install` belum terverifikasi terhadap `install.sh` resmi. Jika tidak dikenal dan skrip menolaknya, instalasi Hermes gagal
- [ ] API key tidak disimpan (diketik ulang tiap Start). Saat Start, key ditulis plaintext ke `~/.hermes/.env` di dalam rootfs (storage privat app). PRD meminta Android Keystore
- [ ] Terminal tanpa PTY/stdin (lihat Phase 4)
- [ ] `Extractor` memakai `canonicalPath` host untuk cek path; symlink absolut ke direktori di rootfs bisa membuat ekstraksi ditolak (belum terjadi pada image yang dipakai, belum diuji)
- [ ] Checksum rootfs diambil dari server yang sama dengan file-nya: melindungi dari file rusak, bukan dari server yang dibajak (tanpa verifikasi GPG)

## Selesai di revisi ini
- [x] Chat dan log gateway dipisah (`ChatLog` vs `Install.log`), balasan AI tidak lagi tercampur baris log
- [x] Notifikasi foreground jujur: berhenti sendiri jika gateway mati; `START_NOT_STICKY`
- [x] Pesan user tidak lagi tersimpan "yatim" bila request gagal; konteks dibatasi 40 pesan
- [x] Download tidak macet permanen bila versi image yang dikunci sudah dihapus dari server
- [x] Penulisan log disinkronkan antar-thread (`@Synchronized`)
- [x] Koneksi health check ditutup
