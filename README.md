# Todo List

Aplikasi todo list sederhana untuk Android, dibangun dengan **Java** dan **XML View** menggunakan
pola arsitektur **MVVM + Repository**. Semua data tersimpan secara lokal dan permanen dengan **Room**.

<p align="center">
  <img src="docs/screenshots/02-todo-list.png" width="260" alt="Daftar todo" />
  &nbsp;&nbsp;
  <img src="docs/screenshots/03-filter-active.png" width="260" alt="Filter belum selesai" />
  &nbsp;&nbsp;
  <img src="docs/screenshots/06-swipe-undo.png" width="260" alt="Geser untuk hapus dengan undo" />
</p>

---

## Fitur

| Fitur | Keterangan |
|---|---|
| ➕ **Tambah todo** | Lewat dialog dengan validasi judul — input kosong atau hanya spasi ditolak |
| ✅ **Tandai selesai** | Checkbox dengan efek teks coret dan warna meredup |
| 🔍 **Filter** | Semua / Belum / Selesai, berpindah instan tanpa query ulang |
| 🗑️ **Geser untuk hapus** | Item memudar mengikuti gerakan jari, terhapus saat dilepas |
| ↩️ **Urungkan** | Snackbar memberi kesempatan memulihkan item yang terhapus, dengan id yang sama |
| 💾 **Data permanen** | Tersimpan di SQLite lewat Room, tetap ada setelah aplikasi ditutup |
| 🌙 **Mode gelap** | Otomatis mengikuti tema sistem |

---

## Tangkapan Layar

### Kondisi kosong
<p align="center">
  <img src="docs/screenshots/01-empty-state.png" width="300" alt="Empty state" />
</p>

Saat belum ada todo, layar menampilkan pesan yang menyesuaikan filter aktif — berbeda untuk
"Semua", "Belum", dan "Selesai".

### Menambah todo
<p align="center">
  <img src="docs/screenshots/05-add-dialog.png" width="300" alt="Dialog tambah todo" />
</p>

Dialog memakai `DialogFragment`, sehingga state-nya aman saat layar diputar. Pesan error muncul
di bawah kolom input tanpa menutup dialog.

### Filter selesai
<p align="center">
  <img src="docs/screenshots/04-filter-completed.png" width="300" alt="Filter selesai" />
</p>

---

## Arsitektur

```
┌─────────────────┐
│  MainActivity   │  Menangani UI murni — tidak tahu soal database
└────────┬────────┘
         │ observes LiveData / memanggil aksi
┌────────▼────────┐
│ TodoViewModel   │  Menyimpan state (filter aktif), menyaring data
└────────┬────────┘
         │
┌────────▼────────┐
│ TodoRepository  │  Satu-satunya pintu masuk data, mengatur threading
└────────┬────────┘
         │
┌────────▼────────┐
│    TodoDao      │  Query — implementasi di-generate Room
└────────┬────────┘
         │
┌────────▼────────┐
│  Room / SQLite  │  Penyimpanan permanen
└─────────────────┘
```

Aliran data **satu arah**:

- **Bawah ke atas** — perubahan database otomatis mengalir ke UI lewat `LiveData`, tanpa refresh manual
- **Atas ke bawah** — aksi pengguna mengalir lewat ViewModel ke repository, ditulis di background thread

---

## Struktur Proyek

```
app/src/main/java/com/example/todolist/
├── MainActivity.java              # Host UI: RecyclerView, filter, FAB, swipe-to-delete
├── data/
│   ├── Todo.java                  # Entity Room
│   ├── TodoDao.java               # Interface query
│   ├── AppDatabase.java           # Singleton database + disk executor
│   └── TodoRepository.java        # Lapisan akses data
└── ui/
    ├── TodoViewModel.java         # State filter + logika penyaringan
    ├── TodoAdapter.java           # ListAdapter dengan DiffUtil
    └── AddTodoDialog.java         # DialogFragment tambah todo
```

---

## Detail Implementasi

### Kenapa `@Ignore` di konstruktor `Todo`

`Todo` punya dua konstruktor: satu untuk membuat todo baru, satu untuk membaca dari database.
Tanpa anotasi `@Ignore` pada konstruktor pembuat, Room tidak bisa menentukan mana yang dipakai
dan **build langsung gagal** dengan pesan *"Room cannot pick a constructor"*.

### Kenapa `insertWithId` memakai `REPLACE`

Ini inti dari fitur Urungkan. Dengan `@Insert` biasa pada primary key `autoGenerate = true`,
Room akan **mengabaikan id lama** dan memberi id baru pada data yang dipulihkan. Dengan
`OnConflictStrategy.REPLACE`, id asli dipertahankan sehingga todo kembali identik — bukan sekadar
"mirip".

### Kenapa `switchMap`, bukan `map`

Filter bisa berganti sumber. `Transformations.switchMap` otomatis melepas observer lama dan
memasang yang baru setiap kali filter berubah — pengelolaan ini ditangani library sehingga
tidak ada risiko kebocoran memori yang biasa muncul saat mengelola listener manual.

### Kenapa filter di ViewModel, bukan di DAO

Hanya ada **satu sumber data** (`observeAll()`). Penyaringan dilakukan di memori. Keuntungannya:
tidak perlu tiga query berbeda, dan perpindahan filter terasa instan karena data sudah ada di tangan.

### Kenapa listener checkbox dilepas dulu di Adapter

```java
binding.checkBoxDone.setOnCheckedChangeListener(null);
binding.checkBoxDone.setText(todo.getTitle());
binding.checkBoxDone.setChecked(todo.isDone());
```

RecyclerView mendaur ulang view. Kalau listener tidak dilepas, memasang nilai baru pada view
bekas akan **memicu listener palsu** — todo bisa ter-toggle sendiri tanpa pernah disentuh pengguna.

### Kenapa listener dialog dipasang di `onStart`

Tombol positif `MaterialAlertDialogBuilder` punya listener bawaan yang langsung menutup dialog.
Kalau dibiarkan, validasi tidak akan pernah sempat berjalan. Dengan memasang listener sendiri
di `onStart` — setelah listener internal terpasang — validasi bisa menahan dialog tetap terbuka
saat judul masih kosong.

### Threading

Semua operasi tulis berjalan di `ExecutorService` single-thread milik `AppDatabase`.
Main thread tidak pernah menyentuh disk. Karena berurutan pada satu thread, tidak ada risiko
race condition antar operasi.

---

## Teknologi

| Komponen | Versi |
|---|---|
| Bahasa | Java 11 |
| minSdk / compileSdk | 24 / 37 |
| Material Components | 1.14.0 |
| AndroidX AppCompat | 1.8.0 |
| RecyclerView | 1.4.0 |
| Lifecycle (ViewModel, LiveData) | 2.11.1 |
| Room | 2.8.5 |
| View Binding | ✅ |

---

## Menjalankan Proyek

1. Clone repositori
   ```bash
   git clone https://github.com/agungdaus/TodoList.git
   ```
2. Buka di Android Studio (versi yang mendukung compileSdk 37)
3. Tunggu Gradle sync selesai
4. Jalankan pada emulator atau perangkat dengan Android 7.0 (API 24) ke atas

---

## Pengujian

**Unit test** (JVM, tanpa emulator) — logika filter dan validasi judul:

```bash
./gradlew :app:testDebugUnitTest
```

**Instrumented test** (perangkat/emulator) — DAO dengan Room in-memory:

```bash
./gradlew :app:connectedDebugAndroidTest
```

Cakupan instrumented test meliputi insert & read, toggle status selesai, hapus yang selesai,
serta **hapus lalu pulihkan** — memastikan fitur Urungkan benar-benar memulihkan baris dengan
id yang sama.

---

## Lisensi

Proyek ini dibuat untuk keperluan pembelajaran dan presentasi.
