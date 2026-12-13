<div align="center">

# 🧺 Manajemen Layanan Laundry (Java Swing + JDBC)

**Aplikasi Desktop CRUD Manajemen Layanan Laundry berbasis Java Swing, Event Dispatch Thread (EDT), dan MySQL Database.**

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Java Swing](https://img.shields.io/badge/GUI-Java%20Swing-007396?style=for-the-badge&logo=java&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![JDBC](https://img.shields.io/badge/Database-JDBC-blueviolet?style=for-the-badge)

[📌 Tentang Proyek](#-tentang-proyek) •
[✨ Fitur Utama](#-fitur-utama) •
[🧵 Konsep GUI & Threads](#-konsep-gui--threads) •
[🗄️ Setup Database](#️-setup-database) •
[🚀 Cara Menjalankan](#-cara-menjalankan) •
[📸 Screenshot](#-screenshot)

</div>

---

## 📌 Tentang Proyek

**Manajemen Layanan Laundry** adalah aplikasi desktop sederhana yang dibuat menggunakan **Java Swing** untuk antarmuka grafis (GUI) dan **JDBC (Java Database Connectivity)** untuk terhubung langsung ke database **MySQL**. Proyek ini dikembangkan sebagai implementasi materi **GUI dan Threads** pada mata kuliah Pemrograman Berorientasi Objek.

Melalui aplikasi ini, pengguna dapat melihat daftar layanan laundry, menambahkan layanan baru beserta tarif dan estimasi waktu, menghapus data yang dipilih, serta menyegarkan (*refresh*) tampilan tabel secara langsung dari database.

---

## ✨ Fitur Utama

| Fitur | Tombol / Aksi | Deskripsi |
| :--- | :--- | :--- |
| **Tampil Data (Read)** | Otomatis / `Refresh` | Mengambil seluruh data dari tabel `layanan` dan menampilkannya ke dalam `JTable`. |
| **Tambah Data (Create)** | `Tambah` | Memvalidasi input kosong dan menyimpan data layanan baru ke MySQL menggunakan `PreparedStatement`. |
| **Hapus Data (Delete)** | `Hapus` | Menghapus baris layanan yang sedang dipilih pada tabel berdasarkan `id_layanan`. |
| **Validasi & Notifikasi** | `JOptionPane` | Memberikan dialog konfirmasi saat operasi berhasil maupun pesan error jika input belum lengkap atau koneksi bermasalah. |

---

## 🧵 Konsep GUI & Threads

### 1. Implementasi GUI (Java Swing)
Aplikasi ini menggunakan `JFrame` (`LayananGUI extends JFrame`) dengan kombinasi layout manager:
* **`BorderLayout`** pada frame utama untuk membagi area menjadi 3 bagian:
  * `NORTH`: Panel input (`GridLayout(4, 2, 5, 5)`) berisi `JLabel` dan `JTextField`.
  * `CENTER`: `JTable` dengan `DefaultTableModel` yang dibungkus `JScrollPane`.
  * `SOUTH`: Panel tombol aksi (`Tambah`, `Hapus`, `Refresh`).
* **Event Handling**: Menggunakan *Lambda Expression* pada `ActionListener` untuk menghubungkan setiap tombol dengan method terkait.

### 2. Implementasi Threads (Event Dispatch Thread / EDT)
Pada method `main`, inisialisasi GUI dijalankan menggunakan:
```java
SwingUtilities.invokeLater(LayananGUI::new);
```
Penggunaan `SwingUtilities.invokeLater(...)` memastikan seluruh pembuatan dan pembaruan komponen Swing berjalan di **Event Dispatch Thread (EDT)**, bukan di *main thread*. Hal ini merupakan praktik standar (*thread-safe*) di Java Swing untuk mencegah *race condition* atau antarmuka yang tidak responsif saat merender komponen GUI.

### 3. Alur Kerja Aplikasi

```mermaid
flowchart LR
    A[main Thread] -->|SwingUtilities.invokeLater| B[Event Dispatch Thread / GUI]
    B -->|Tambah / Hapus / Refresh| C[JDBC DriverManager]
    C -->|SQL Query / PreparedStatement| D[(MySQL Database: laundry)]
    D -->|ResultSet| B
```

---

## 🔍 Penjelasan Struktur Kode

Klik bagian di bawah ini untuk melihat detail masing-masing method pada `LayananGUI.java`:

<details>
<summary><b>📂 1. Konfigurasi Koneksi Database</b></summary>

```java
private static final String URL = "jdbc:mysql://localhost:3306/laundry";
private static final String USER = "root";
private static final String PASS = "";
```
Menyimpan kredensial koneksi lokal ke database `laundry` pada port default MySQL (`3306`).
</details>

<details>
<summary><b>📂 2. Method <code>loadLayanan()</code></b></summary>

Mengosongkan isi `DefaultTableModel` (`model.setRowCount(0)`), lalu menjalankan query `SELECT * FROM layanan` menggunakan *try-with-resources* agar `Connection`, `Statement`, dan `ResultSet` otomatis tertutup setelah selesai membaca data.
</details>

<details>
<summary><b>📂 3. Method <code>addLayanan()</code></b></summary>

Membaca input dari 4 `JTextField`, memvalidasi agar tidak ada kolom yang kosong, lalu memasukkan data menggunakan `PreparedStatement` untuk mencegah *SQL Injection*. Setelah berhasil, form input dibersihkan dan tabel otomatis dimuat ulang.
</details>

<details>
<summary><b>📂 4. Method <code>deleteLayanan()</code></b></summary>

Mengecek baris yang dipilih pada `JTable` (`table.getSelectedRow()`). Jika ada baris terpilih, program mengambil nilai `id_layanan` pada kolom indeks `0`, mengeksekusi query `DELETE FROM layanan WHERE id_layanan = ?`, lalu menyegarkan tabel.
</details>

---

## 🗄️ Setup Database

Pastikan layanan **MySQL** (misalnya melalui **XAMPP**) sudah berjalan, lalu buat database `laundry` beserta tabel `layanan`.

<details>
<summary><b>🛠️ Klik untuk melihat Script SQL (Database & Tabel)</b></summary>

```sql
CREATE DATABASE IF NOT EXISTS laundry;
USE laundry;

CREATE TABLE IF NOT EXISTS layanan (
    id_layanan VARCHAR(20) PRIMARY KEY,
    nama_layanan VARCHAR(100) NOT NULL,
    harga_per_kg VARCHAR(50) NOT NULL,
    estimasi_waktu VARCHAR(50) NOT NULL
);

-- Contoh data awal (opsional)
INSERT INTO layanan (id_layanan, nama_layanan, harga_per_kg, estimasi_waktu) VALUES
('LYN001', 'Cuci Kering Reguler', 'Rp6000.00', '2 hari'),
('LYN002', 'Cuci Kering Kilat', 'Rp10000.00', '24 jam'),
('LYN003', 'Cuci Setrika Reguler', 'Rp8000.00', '48 jam');
```

</details>

---

## 🚀 Cara Menjalankan

### Prasyarat
* **JDK** (Java Development Kit) terinstal.
* **MySQL / XAMPP** aktif di `localhost:3306`.
* **MySQL Connector/J** (`.jar`) berada di folder proyek yang sama.

### Langkah Kompilasi & Eksekusi (Terminal / PowerShell)

1. **Clone repositori ini:**
   ```bash
   git clone [https://github.com/username-anda/nama-repo-anda.git](https://github.com/username-anda/nama-repo-anda.git)
   cd nama-repo-anda
   ```

2. **Kompilasi kode Java:**
   ```bash
   javac LayananGUI.java
   ```

3. **Jalankan aplikasi dengan menyertakan driver JDBC:**
   * **Windows (PowerShell / CMD):**
```powershell
java -cp ".;mysql-connector-j-26.10.0.jar" LayananGUI
```
   * **Linux / macOS:**
```bash
java -cp ".:mysql-connector-j-26.10.0.jar" LayananGUI
```
   > **Catatan:** Sesuaikan nama file `mysql-connector-j-26.10.0.jar` dengan versi file `.jar` yang ada di folder Anda.

---

## 📸 Screenshot

### 1. Tampilan Utama Aplikasi
![Tampilan Utama](screenshotstampilan-utama.png)

### 2. Proses Menambah Layanan Baru
![Tambah Layanan](screenshotstambah-data.png)

### 3. Proses Menghapus Layanan
![Hapus Layanan](screenshotshapus-data.png)

---

## 👤 Informasi Mahasiswa

| Keterangan | Detail |
| :--- | :--- |
| **Nama** | [Isi Nama Anda] |
| **NIM** | [Isi NIM Anda] |
| **Mata Kuliah** | Pemrograman Berorientasi Objek (GUI & Threads) |