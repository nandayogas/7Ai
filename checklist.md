# 7Ai — Development Checklist

Status aktual per **v0.3** (diperbarui berdasarkan review source code). Centang berarti sudah ada & berfungsi di kode saat ini — bukan sekadar direncanakan.

> Legenda: `[x]` selesai/implemented · `[~]` sebagian/partial · `[ ]` belum ada

---

## Phase 1 — Foundation
- [x] Android project (Kotlin + Jetpack Compose, Gradle 8.7.3, minSdk 26, arm64-v8a only)
- [x] UI dasar (Home dengan tombol install + log, Dark Neon theme di `Theme.kt`)
- [x] Debian Runtime Manager (`RuntimeManager.kt`)
- [x] Installer framework (`Downloader.kt` + `Extractor.kt`, resume download, verifikasi SHA-256, path-traversal protection saat ekstrak tar.xz)

## Phase 2 — Hermes Integration
- [x] Hermes Installer (`HermesManager.install` — pakai install.sh resmi dari `hermes-agent.nousresearch.com`, bukan simulasi)
- [ ] Dependency Manager terpisah (saat ini masih inline di satu perintah apt-get)
- [~] Configuration Manager (baru set `model.provider` + `.env` untuk OpenRouter; belum ada UI konfigurasi umum)
- [x] API Bridge (HTTP lokal ke `127.0.0.1:8642`, endpoint OpenAI-compatible resmi Hermes)
- [x] Runtime Controller (`RuntimeManager.process` via PRoot, start/stop gateway)

## Phase 3 — AI Platform
- [ ] Multi-provider (baru **OpenRouter saja** yang di-hardcode di `HermesManager.start`; Gemini/OpenAI/Claude/DeepSeek/NVIDIA NIM/Ollama/Nous Portal/custom belum ada)
- [ ] Model selector UI (baru input teks manual nama model)
- [x] Chatbot dasar (`HermesPanel.kt` — kirim pesan, tampilkan balasan)
- [x] Streaming response (parsing SSE di `HermesManager.chat`)
- [ ] Conversation history **persisten** (riwayat chat baru disimpan di `JSONArray` in-memory, hilang saat app ditutup — belum ke SQLite)
- [ ] Multiple conversation, regenerate, edit prompt, copy response, markdown rendering, code highlighting, image/document upload, voice input/output, custom system prompt/personality, export, search percakapan

## Phase 4 — AI Coding
- [ ] Code Editor (belum ada)
- [ ] File Explorer (belum ada)
- [ ] Terminal UI untuk pengguna (PRoot shell baru dipakai internal oleh `RuntimeManager.run`, belum ada layar Terminal)
- [ ] Git Manager (belum ada)
- [ ] Package Manager / Build Manager / Test Runner UI (belum ada)
- [ ] Autonomous Coding workflow (plan → code → run → test → fix → report) belum diimplementasikan di app

## Phase 5 — Advanced Agent
- [ ] Memory management UI
- [ ] Skill Management
- [ ] Tool Configuration
- [ ] Subagent Management
- [ ] Uncensored Mode (custom system prompt, developer mode, dll)
- [ ] Hermes Control Center lengkap (baru ada Start/Install/Chat; belum ada Stop/Restart/Status/Process Monitor/Logs viewer/System Prompt Editor)

## Phase 6 — Background & Stability
- [ ] Foreground Service (app saat ini hanya jalan selagi Activity terbuka — pakai `FLAG_KEEP_SCREEN_ON`, bukan background service)
- [ ] Health Monitoring / Auto Recovery / Runtime Restart
- [ ] Agent Notification
- [ ] Battery Awareness
- [ ] Resume Interrupted Tasks (download resume **sudah ada**, tapi task/agent resume belum)
- [~] Backup & Restore (belum ada; data provider/konfigurasi belum di SQLite jadi belum ada yang perlu di-backup secara terstruktur)

## Phase 7 — Release
- [x] CI build APK (GitHub Actions `apk.yml`)
- [ ] ⚠️ **CI saat ini gagal** — secret `KEYSTORE_B64` / `KEYSTORE_PASSWORD` belum diisi di repo (lihat instruksi generate keystore yang sudah diberikan)
- [ ] Testing menyeluruh tiap fitur sebelum rilis
- [ ] Instalasi diuji di perangkat fisik ARM64 beragam

---

## Acceptance Criteria (PRD §19) — status MVP

| # | Kriteria | Status |
|---|---|---|
| 1 | APK terpasang di Android ARM64 | ⚠️ CI build belum sukses (keystore secret kosong) |
| 2 | Debian terpasang otomatis | ✅ implemented, belum diuji nyata di device |
| 3 | Hermes terpasang tanpa Termux manual | ✅ implemented, perlu verifikasi flag `--skip-computer-use` valid di install.sh |
| 4 | Hermes berhasil dijalankan | ✅ implemented (gateway start + health check) |
| 5 | API Bridge komunikasi dgn Android | ✅ implemented (HTTP lokal 127.0.0.1:8642) |
| 6 | Pengguna hubungkan provider AI | ⚠️ baru OpenRouter |
| 7 | Chatbot kirim/terima respons | ✅ implemented |
| 8 | Streaming berfungsi | ✅ implemented |
| 9 | Riwayat percakapan tersimpan | ❌ belum persisten (in-memory saja) |
| 10 | Hermes jalankan tugas coding di workspace | ❌ belum ada UI coding workspace |
| 11 | Terminal dapat digunakan (pengguna) | ❌ belum ada layar terminal |
| 12 | Agent jalan di background | ❌ belum ada foreground service |
| 13 | Data tidak hilang setelah restart | ❌ belum ada SQLite / penyimpanan konfigurasi persisten |
| 14 | Error instalasi dapat didiagnosis & diperbaiki | ⚠️ ada retry 3x + log, belum ada "Repair Installation" dedicated |

**Kesimpulan:** app masih di **akhir Phase 2 / awal Phase 3** dari 7 phase PRD. Fondasi (Debian + Hermes install + API bridge + chat streaming) sudah solid dan nyata (bukan mock), tapi multi-provider, persistence (SQLite), coding workspace, terminal UI, background service, dan Hermes Control Center lengkap masih harus dibangun.

---

## Known Issues
- [ ] CI gagal: secret `KEYSTORE_B64` belum diisi di GitHub repo settings
- [ ] Flag `--skip-computer-use` di perintah install Hermes (`HermesManager.install`) perlu dicek — tidak ditemukan di daftar flag resmi install.sh Hermes Agent
- [ ] `model.provider` di-hardcode `openrouter` — perlu digeneralisasi untuk multi-provider
- [ ] Riwayat chat (`history` JSONArray di `HermesManager`) tidak persisten lintas restart app
