# PRODUCT REQUIREMENTS DOCUMENT (PRD)

## 7Ai — Your AI. Your Rules.

- **Versi:** 1.0
- **Platform:** Android APK
- **Kategori:** Personal AI Agent & Coding Platform
- **Linux Environment:** Debian ARM64
- **Agent Engine:** Hermes Agent — Nous Research
- **Runtime:** Embedded Linux Userspace / PRoot
- **Prioritas:** AI Coding, Multi-Provider, Autonomous Agent

---

## 1. VISI PRODUK

7Ai adalah aplikasi AI pribadi berbasis Android yang mengintegrasikan Hermes Agent ke dalam lingkungan Debian Linux secara langsung.

Pengguna dapat menggunakan berbagai model AI, melakukan percakapan, membangun software, menjalankan perintah Linux, mengelola proyek, dan menjalankan tugas secara otomatis.

7Ai bukan sekadar chatbot. 7Ai merupakan platform AI Agent dengan lingkungan kerja developer yang terintegrasi.

**Tagline:** Your AI. Your Rules.

## 2. TUJUAN UTAMA

1. Mengintegrasikan Hermes Agent tanpa mengharuskan pengguna memasang Termux atau Linux secara manual.
2. Menyediakan instalasi Hermes otomatis melalui satu tombol.
3. Mendukung provider AI gratis dan berbayar.
4. Menyediakan chatbot lengkap.
5. Menjadikan AI Coding sebagai fitur unggulan.
6. Mendukung autonomous coding dan multi-agent.
7. Memberikan kontrol konfigurasi Hermes kepada pengguna.
8. Menyediakan Debian Linux terintegrasi.
9. Mendukung agent berjalan di background selama diizinkan Android.

## 3. TARGET PLATFORM DAN TEKNOLOGI

| Komponen | Teknologi |
|---|---|
| Platform | Android APK |
| Bahasa utama | Kotlin |
| UI | Jetpack Compose |
| Linux | Debian ARM64 |
| Runtime | PRoot |
| AI Agent | Hermes Agent |
| API Bridge | Python / FastAPI |
| Database lokal | SQLite |
| Streaming | SSE / WebSocket |
| Credential Storage | Android Keystore |
| Editor kode | Embedded Code Editor |

Target awal: Android ARM64 tanpa root.

## 4. ONE-CLICK INSTALLER

Pengguna tidak perlu mengoperasikan terminal untuk memasang Hermes.

Sediakan tombol: **INSTALL HERMES**

Proses otomatis:

1. Memeriksa kompatibilitas perangkat.
2. Menyiapkan direktori penyimpanan.
3. Mengunduh Debian ARM64.
4. Memverifikasi integritas file.
5. Mengekstrak Debian.
6. Memasang dependensi.
7. Mengunduh dan memasang Hermes Agent resmi.
8. Mengonfigurasi Hermes.
9. Memasang API Bridge.
10. Menguji koneksi agent.
11. Mengaktifkan Hermes.

Fitur tambahan:

- Progress instalasi.
- Log instalasi.
- Pause dan resume download.
- Retry otomatis.
- Repair Installation.
- Update Hermes.
- Uninstall.
- Backup dan Restore.

Instalasi harus dapat dilanjutkan setelah aplikasi tertutup atau perangkat mengalami gangguan.

## 5. MULTI-PROVIDER AI

7Ai harus mendukung berbagai provider AI.

Provider yang ditargetkan:

- Google Gemini.
- OpenAI.
- Anthropic Claude.
- DeepSeek.
- OpenRouter.
- NVIDIA NIM.
- Ollama.
- Nous Portal.
- Custom OpenAI-compatible API.

Fitur:

- Menambahkan API key.
- OAuth jika didukung provider.
- Menghapus dan mengganti provider.
- Memilih model.
- Mengatur provider utama.
- Model fallback.
- Test connection.
- Penggunaan token.
- Estimasi biaya.
- Riwayat penggunaan.
- Konfigurasi model per fitur.

Kategori model:

- General Chat.
- Coding.
- Reasoning.
- Vision.
- Auxiliary / Background Tasks.

Pengguna bebas menggunakan layanan gratis maupun berbayar sesuai ketersediaan provider.

## 6. AI CHAT SYSTEM

Membangun chatbot lengkap dengan:

- Streaming response.
- Multiple conversation.
- Conversation history.
- Persistent memory.
- Regenerate response.
- Edit prompt.
- Copy response.
- Markdown rendering.
- Code highlighting.
- Image upload.
- Document upload.
- Voice input.
- Voice output.
- Custom system prompt.
- Custom personality.
- Model switching.
- Export conversation.
- Conversation search.

Chatbot harus terhubung langsung dengan Hermes Agent.

## 7. AI CODING WORKSPACE

AI Coding merupakan prioritas pengembangan tertinggi.

**Code Generation**

- Membuat kode berdasarkan instruksi.
- Membuat proyek dari nol.
- Membuat struktur direktori.
- Membuat banyak file sekaligus.

**Code Editing**

- Membaca seluruh struktur proyek.
- Mengedit file.
- Membuat file baru.
- Menghapus file.
- Melakukan perubahan lintas file.
- Mempertahankan konteks proyek.

**Debugging**

- Membaca error.
- Menganalisis penyebab.
- Memperbaiki kode.
- Menjalankan ulang pengujian.
- Memeriksa hasil perbaikan.

**Development Tools**

- Terminal terintegrasi.
- File Explorer.
- Code Editor.
- Git Manager.
- Package Manager.
- Build Manager.
- Test Runner.
- Project Workspace.

**Bahasa Pemrograman**

- Python.
- JavaScript.
- TypeScript.
- Kotlin.
- Java.
- Dart.
- C/C++.
- PHP.
- HTML.
- CSS.
- SQL.
- Bahasa lainnya sesuai dependensi.

## 8. AUTONOMOUS CODING AGENT

Hermes harus dapat mengerjakan tugas pengembangan software dalam beberapa tahap.

Contoh workflow:

1. Pengguna memberikan instruksi.
2. Agent menganalisis kebutuhan.
3. Agent membuat rencana.
4. Agent memeriksa struktur proyek.
5. Agent mengembangkan kode.
6. Agent menjalankan perintah.
7. Agent melakukan testing.
8. Agent memperbaiki error.
9. Agent memeriksa hasil.
10. Agent memberikan laporan.

Dukung:

- Task planning.
- Multi-step execution.
- Persistent project context.
- Subagent.
- Skill integration.
- Tool execution.
- Task history.
- Resume interrupted tasks.

## 9. HERMES CONTROL CENTER

Sediakan panel khusus untuk mengatur Hermes.

Fitur:

- Start Agent.
- Stop Agent.
- Restart Agent.
- Agent Status.
- Process Monitor.
- Memory Management.
- Skill Management.
- Tool Configuration.
- Subagent Management.
- Model Configuration.
- System Prompt Editor.
- Agent Logs.

Pengguna harus dapat mengatur perilaku dan konfigurasi agent tanpa harus mengedit source code aplikasi.

## 10. UNCENSORED MODE

Sediakan Uncensored Mode sebagai pilihan konfigurasi AI.

Fitur:

- Custom System Prompt.
- Minim unnecessary refusals.
- Direct Answer Mode.
- Custom Personality.
- Developer Mode.
- Autonomous Coding.
- Model Selection.
- Custom Agent Instructions.
- Configurable Tool Permissions.

Tujuannya adalah mengurangi pembatasan yang tidak diperlukan untuk kreativitas, pengembangan software, eksperimen, dan pekerjaan teknis.

Kebijakan provider, kemampuan model, dan batas sistem operasi tetap berlaku.

## 11. HERMES SECURITY & PERMISSION CONTROL

Pengguna dapat mengatur izin agent.

Kategori:

- Terminal Access.
- File Access.
- Shell Commands.
- Network Access.
- Git Operations.
- Package Installation.
- Browser Tools.
- Autonomous Tasks.
- Subagent Creation.

Mode:

- Restricted.
- Developer.
- Autonomous.

Tidak perlu meminta konfirmasi berulang untuk tindakan yang sudah diizinkan.

Tetap pertahankan perlindungan kredensial, izin Android, dan pembatasan terhadap akses di luar ruang lingkup aplikasi.

## 12. DEBIAN LINUX ENVIRONMENT

Debian berjalan di dalam lingkungan privat aplikasi 7Ai.

Komponen:

- Debian ARM64.
- PRoot Runtime.
- Bash.
- Python.
- Git.
- Node.js.
- Pip.
- Virtual Environment.
- Development Dependencies.
- Hermes Agent.

Fitur:

- Terminal.
- File Management.
- Package Installation.
- Shell Execution.
- Workspace Management.
- Environment Variables.
- Runtime Monitoring.

Pengguna tidak perlu membuka aplikasi Linux terpisah.

## 13. BACKGROUND AGENT SYSTEM

Hermes dapat berjalan di background selama Android mengizinkan.

Fitur:

- Background Runtime.
- Foreground Service.
- Persistent Agent State.
- Health Check.
- Auto Recovery.
- Runtime Restart.
- Agent Notification.
- Battery Awareness.
- Resume Interrupted Tasks.

Jika proses dihentikan Android, aplikasi harus dapat mendeteksi kondisi tersebut dan memulihkan agent ketika memungkinkan.

Jangan menjanjikan operasi background tanpa batas karena Android tetap mengatur lifecycle proses.

## 14. LOCAL API BRIDGE

Aplikasi Android berkomunikasi dengan Hermes melalui API lokal.

Fungsi:

- Chat Request.
- Streaming Response.
- Agent Status.
- Task Management.
- Model Management.
- Memory Access.
- Runtime Control.
- Terminal Integration.

Gunakan antarmuka API resmi Hermes yang tersedia pada versi terpasang.

Komunikasi dibatasi ke localhost dengan autentikasi dan validasi request.

## 15. USER INTERFACE DESIGN

Gaya visual: **Dark Neon Developer Interface**

Identitas warna:

- Background: Dark Black.
- Primary Accent: Purple.
- Secondary Accent: Magenta.
- Technical Accent: Cyan.
- Success: Green.
- Error: Red.

UI harus:

- Modern.
- Profesional.
- Minimalis.
- Tidak terlalu ramai.
- Nyaman digunakan di layar Android.
- Responsif.
- Tidak terlihat seperti template chatbot generik.

Navigasi utama:

1. Home.
2. AI Chat.
3. AI Coding.
4. Agent Manager.
5. Linux Terminal.
6. File Manager.
7. Memory & Skills.
8. AI Providers.
9. Security Center.
10. Settings.

AI Chat dan AI Coding menjadi dua fitur yang paling mudah dijangkau.

## 16. DATABASE DAN PENYIMPANAN

Gunakan SQLite untuk data aplikasi.

Data yang disimpan:

- Conversations.
- Messages.
- Provider Configuration.
- Model Configuration.
- Agent Settings.
- Task History.
- Project Metadata.
- Runtime Status.
- Application Preferences.

Memori dan konfigurasi Hermes harus dipertahankan sesuai mekanisme penyimpanan Hermes.

Data tidak boleh hilang ketika Hermes diperbarui atau aplikasi mengalami restart.

## 17. NON-FUNCTIONAL REQUIREMENTS

- Mendukung Android ARM64.
- Tidak membutuhkan root.
- Tidak mewajibkan Termux.
- Instalasi mudah.
- Penggunaan RAM efisien.
- UI responsif.
- API streaming stabil.
- Penyimpanan persisten.
- Error handling.
- Recovery mechanism.
- Backup dan restore.
- Modular architecture.
- Update tanpa merusak database.
- Kompatibilitas versi Hermes.

## 18. TAHAP PENGEMBANGAN

**Phase 1 — Foundation**
- Android project.
- UI dasar.
- Debian Runtime Manager.
- Installer framework.

**Phase 2 — Hermes Integration**
- Hermes Installer.
- Dependency Manager.
- Configuration Manager.
- API Bridge.
- Runtime Controller.

**Phase 3 — AI Platform**
- Multi-provider.
- Model selector.
- Chatbot.
- Streaming.
- Conversation history.

**Phase 4 — AI Coding**
- Code Editor.
- File Explorer.
- Terminal.
- Git Manager.
- Autonomous Coding.

**Phase 5 — Advanced Agent**
- Memory.
- Skills.
- Tools.
- Subagents.
- Uncensored Mode.
- Agent Control Center.

**Phase 6 — Background & Stability**
- Foreground Service.
- Health Monitoring.
- Recovery.
- Backup.
- Performance Optimization.

**Phase 7 — Release**
- Testing.
- Bug Fixing.
- APK Build.
- Installation Testing.
- Final Release.

## 19. ACCEPTANCE CRITERIA

7Ai dinyatakan mencapai MVP apabila:

1. APK dapat dipasang pada perangkat Android ARM64 yang didukung.
2. Debian dapat dipasang otomatis.
3. Hermes dapat dipasang tanpa Termux manual.
4. Hermes berhasil dijalankan.
5. API Bridge dapat berkomunikasi dengan Android.
6. Pengguna dapat menghubungkan provider AI.
7. Chatbot dapat mengirim dan menerima respons.
8. Streaming berfungsi.
9. Riwayat percakapan tersimpan.
10. Hermes dapat menjalankan tugas coding di workspace.
11. Terminal dapat digunakan.
12. Agent dapat berjalan di background selama diizinkan Android.
13. Data tidak hilang setelah restart.
14. Error instalasi dapat didiagnosis dan diperbaiki.

## 20. ATURAN PENTING PENGEMBANGAN

- Jangan mengganti Hermes Agent dengan simulasi chatbot.
- Jangan membuat mock functionality untuk fitur utama.
- Jangan membuat tombol yang tidak berfungsi.
- Jangan mengarang status instalasi atau agent.
- Gunakan Hermes Agent asli dari sumber resmi.
- Jangan mewajibkan pengguna menginstal Termux.
- Jangan membutuhkan root.
- Jangan merusak database ketika update.
- Jangan membuat seluruh aplikasi hanya dalam satu file.
- Pisahkan Android, Linux Runtime, Hermes, API Bridge, dan Storage.
- Semua fitur harus diuji secara nyata sebelum dinyatakan selesai.
- Jangan mengklaim fitur sudah berfungsi sebelum pengujian berhasil.

---

## HASIL AKHIR YANG DIHARAPKAN

7Ai adalah aplikasi Android AI Agent mandiri yang memiliki:

- Hermes Agent asli.
- Debian Linux terintegrasi.
- One-Click Installer.
- Multi-provider AI.
- Chatbot lengkap.
- Autonomous Coding Agent.
- Coding Workspace.
- Terminal Linux.
- Memory dan Skills.
- Subagent.
- Uncensored Mode.
- Custom Agent Control.
- Background Agent.

**7Ai — Your AI. Your Rules.**

Prioritas: membangun sistem yang benar-benar berfungsi, bukan sekadar membuat tampilan yang terlihat canggih.
