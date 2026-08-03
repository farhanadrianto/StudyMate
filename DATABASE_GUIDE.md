# 📚 Database Guide — StudyMate

Dokumen ini menjelaskan struktur database yang digunakan pada aplikasi **StudyMate** (project Android `StudyMateCoba`), termasuk skema data, alur penyimpanan, dan cara mengakses/mengubahnya.

---

## 1. Ringkasan Teknologi

| Komponen | Teknologi | Status |
|---|---|---|
| Autentikasi user | **Firebase Authentication** (Email & Password) | ✅ Aktif |
| Data tugas/task | **Cloud Firestore** | ✅ Aktif |
| Data user lokal (lama) | **SharedPreferences** (`UserStorage.kt`) | ⚠️ Legacy, sudah tidak dipakai untuk login |
| Firebase Realtime Database | Dependency terpasang di Gradle | ⚠️ Tidak digunakan di kode |

**Project Firebase:** `studymatecoba`
**File konfigurasi:** `app/google-services.json` (sudah ada, jangan dihapus/diubah sembarangan)

---

## 2. Autentikasi (Firebase Authentication)

Login dan registrasi user **tidak** disimpan manual di database, melainkan ditangani otomatis oleh **Firebase Auth**.

- **Registrasi** → `RegisterActivity.kt` memanggil `auth.createUserWithEmailAndPassword(email, password)`
- **Login** → `LoginActivity.kt` memanggil `auth.signInWithEmailAndPassword(email, password)`
- **Cek status login** → `FirebaseAuth.getInstance().currentUser`
- **Logout** → `FirebaseAuth.getInstance().signOut()`

User yang sudah login memiliki `uid` unik (UID Firebase) yang dipakai sebagai kunci untuk mengambil data task miliknya.

> ⚠️ **Validasi password minimal 6 karakter** wajib (aturan default Firebase Auth).

---

## 3. Struktur Cloud Firestore

Semua data tugas disimpan per-user dalam struktur **subcollection**:

```
users (collection)
 └── {uid}                 ← document ID = UID user dari Firebase Auth
      └── tasks (collection)
           └── {createdTime}   ← document ID = timestamp pembuatan task (Long, dalam String)
                ├── judul: String
                ├── deskripsi: String
                ├── reminder: Long   (timestamp epoch ms)
                ├── deadline: Long   (timestamp epoch ms)
                └── createdTime: Long (timestamp epoch ms)
```

### Model data: `Task`
File: `app/src/main/java/com/studymate/app/model/Task.kt`

```kotlin
data class Task(
    var judul: String = "",
    var deskripsi: String = "",
    var reminder: Long = 0L,
    var deadline: Long = 0L,
    var createdTime: Long = 0L
)
```

- `judul` → nama/judul tugas
- `deskripsi` → catatan/detail tugas
- `reminder` → waktu notifikasi pengingat akan muncul (epoch milliseconds)
- `deadline` → batas waktu tugas (epoch milliseconds)
- `createdTime` → dipakai sekaligus sebagai **ID unik dokumen** task, **jangan diubah** setelah dibuat (kalau diubah, task lama akan jadi data "yatim" karena ID dokumen berubah)

### Path lengkap di Firestore
```
users/{currentUser.uid}/tasks/{createdTime}
```

---

## 4. Operasi Database (CRUD)

Semua operasi terhadap Firestore terpusat di:
**`app/src/main/java/com/studymate/app/storage/FirestoreTaskStorage.kt`**

| Fungsi | Deskripsi | Dipakai di |
|---|---|---|
| `saveTask(task, onSuccess, onError)` | Simpan/update task. ID dokumen = `task.createdTime.toString()` | `AddEditActivity` (tambah & edit) |
| `loadTasks(onSuccess, onError)` | Ambil semua task milik user yang login | `MainActivity`, `DeadlineActivity`, `StatistikActivity` |
| `deleteTask(task, onSuccess, onError)` | Hapus task berdasarkan `createdTime` | `MainActivity` (swipe/tombol hapus) |
| `getTaskById(taskId, onSuccess, onError)` | Ambil satu task berdasarkan `createdTime` | `AddEditActivity` (mode edit) |

Semua fungsi bersifat **asynchronous** (callback `onSuccess` / `onError`) karena Firestore berjalan secara non-blocking.

### Contoh: Menambah task baru
```kotlin
val newTask = Task(
    judul = "Tugas PKTI",
    deskripsi = "Kerjakan soal latihan",
    reminder = reminderTime,
    deadline = deadlineTime,
    createdTime = System.currentTimeMillis()
)

FirestoreTaskStorage.saveTask(
    newTask,
    onSuccess = { /* sukses */ },
    onError = { e -> /* gagal, tampilkan e.message */ }
)
```

### Contoh: Mengambil semua task
```kotlin
FirestoreTaskStorage.loadTasks(
    onSuccess = { tasks -> /* tampilkan ke RecyclerView */ },
    onError = { e -> /* tampilkan error */ }
)
```

---

## 5. Penyimpanan Lokal (SharedPreferences) — Legacy

File: `app/src/main/java/com/studymate/app/storage/UserStorage.kt`

Dulunya dipakai untuk menyimpan daftar user (`username` + `password`) secara lokal di perangkat menggunakan `SharedPreferences` (key `"studymate"`, key data `"users"`, format JSON via Gson).

```kotlin
data class User(
    val username: String,
    val password: String
)
```

**Status saat ini:** kelas ini **tidak dipanggil** di mana pun pada source code aktif (`LoginActivity`/`RegisterActivity` sudah pakai Firebase Auth). File ini bisa dianggap **sisa/legacy** dan aman dihapus jika ingin membersihkan project — tapi tidak mengganggu jika dibiarkan.

---

## 6. Firebase Realtime Database — Tidak Terpakai

Di `app/build.gradle.kts` ada dependency:
```kotlin
implementation("com.google.firebase:firebase-database")
```
Namun tidak ada satu pun kode yang memanggil `FirebaseDatabase`. Dependency ini bisa dihapus untuk mengurangi ukuran build, kecuali memang direncanakan dipakai di fitur mendatang.

---

## 7. Reminder/Notifikasi (Bukan Database, tapi Terkait)

`ReminderHelper.kt` & `ReminderReceiver.kt` menggunakan **AlarmManager** Android (bukan database) untuk menjadwalkan notifikasi lokal berdasarkan field `reminder` pada task. ID alarm dibuat dari `createdTime % Int.MAX_VALUE`.

---

## 8. Aturan Keamanan Firestore (Saran)

Karena setiap task disimpan di `users/{uid}/tasks/...`, pastikan **Firestore Security Rules** membatasi akses agar user hanya bisa membaca/menulis data miliknya sendiri:

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId}/tasks/{taskId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
  }
}
```

> Cek dan terapkan rules ini di **Firebase Console → Firestore Database → Rules**, karena rules tidak ikut di-bundle dalam project Android ini.

---

## 9. Ringkasan Alur Data

```
Login/Register  →  Firebase Auth (uid)
                          │
                          ▼
        users/{uid}/tasks/{createdTime}  (Firestore)
                          │
        ┌─────────────────┼─────────────────┐
        ▼                 ▼                  ▼
   MainActivity     DeadlineActivity    StatistikActivity
 (CRUD + list)      (sortir deadline)   (hitung statistik)
```

---

## 10. Catatan Tambahan

- Tidak ada migrasi/skema versi karena Firestore bersifat *schemaless* — field baru di `Task` akan otomatis tersimpan, tapi dokumen lama tidak otomatis memiliki field tersebut (akan bernilai default Kotlin saat `toObject()`).
- Jika ingin menambah field baru pada `Task`, cukup tambahkan property baru di `Task.kt` dengan nilai default — Firestore (via Gson/reflection) akan otomatis menyesuaikan saat baca/tulis.
