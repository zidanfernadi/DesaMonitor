package com.mycompany.desamonitor.model;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

/**
 * Pengelola penyimpanan data utama sistem (Infrastruktur, Laporan, dan Admin).
 *
 * Penerapan Materi Praktikum:
 * - Pertemuan 4 & 7: Constructor Overloading (SistemDesa() dan SistemDesa(boolean))
 * - Pertemuan 10: Collection Framework (ArrayList untuk urutan data, HashMap untuk pencarian cepat)
 * - Pertemuan 11 (Relasi):
 *   * Aggregation: daftarInfrastruktur & daftarLaporan (objek dibuat di luar lalu ditambahkan)
 *   * Composition: daftarAdmin (objek Admin dibuat internal di dalam constructor SistemDesa)
 * - Pertemuan 11 (File I/O): Object Serialization & Deserialization untuk simpan/muat data
 */
public class SistemDesa implements Serializable {

    private static final long serialVersionUID = 1L;

    // Pertemuan 10: ArrayList menyimpan daftar berurutan untuk ditampilkan di tabel
    private final ArrayList<Infrastruktur> daftarInfrastruktur = new ArrayList<>();
    private final ArrayList<Laporan> daftarLaporan = new ArrayList<>();

    // Pertemuan 10: HashMap menyimpan pasangan key (ID/kode) dan value untuk pencarian instan
    private final HashMap<String, Infrastruktur> mapInfrastruktur = new HashMap<>();
    private final HashMap<String, Laporan> mapLaporan = new HashMap<>();

    // Pertemuan 11 (Composition): Akun admin dibuat langsung di dalam constructor SistemDesa
    private final ArrayList<Admin> daftarAdmin = new ArrayList<>();

    /** Constructor default: mengisi akun admin beserta data contoh. */
    public SistemDesa() {
        this(true);
    }

    /**
     * Constructor overloading (Pertemuan 4/7):
     * Memungkinkan pembuatan sistem kosong (untuk keperluan unit testing).
     *
     * @param denganDataContoh true untuk mengisi data contoh, false untuk sistem kosong
     */
    public SistemDesa(boolean denganDataContoh) {
        // Composition: objek Admin diciptakan internal di dalam SistemDesa
        daftarAdmin.add(new Admin("admin", "admin123"));
        daftarAdmin.add(new Admin("petugas", "petugas123"));
        if (denganDataContoh) {
            isiDataAwal();
        }
    }

    /** Mengisi data awal agar aplikasi langsung memiliki contoh data saat dijalankan. */
    private void isiDataAwal() {
        tambahInfrastruktur(new Jalan("INF-001", "Jalan Dusun I", "Dusun I", -5.3702, 105.2411, "Belum diaspal", 850));
        tambahInfrastruktur(new Jalan("INF-002", "Jalan Raya Desa", "Dusun II", -5.3715, 105.2438, "Sudah diaspal", 1200));
        tambahInfrastruktur(new LampuJalan("INF-003", "Lampu Simpang Tiga", "Simpang Tiga Dusun II", -5.3719, 105.2442, "Mati", 4));
        tambahInfrastruktur(new LampuJalan("INF-004", "Lampu Balai Desa", "Depan Balai Desa", -5.3708, 105.2425, "Berfungsi", 6));
        tambahInfrastruktur(new Jembatan("INF-005", "Jembatan Sungai Kecil", "Batas Dusun I dan III", -5.3690, 105.2400, "Rusak ringan", "Beton"));
        tambahInfrastruktur(new Drainase("INF-006", "Drainase Jalan Mawar", "Dusun III", -5.3725, 105.2450, "Tersumbat", 300));
        tambahInfrastruktur(new FasilitasUmum("INF-007", "Masjid Al-Ikhlas", "Dusun II", -5.3712, 105.2430, "Baik", "Masjid"));
        tambahInfrastruktur(new FasilitasUmum("INF-008", "Lapangan Olahraga Desa", "Dusun III", -5.3722, 105.2418, "Rusak ringan", "Lapangan olahraga"));

        // Laporan contoh dengan berbagai status
        tambahLaporan(new Laporan(buatKodeLaporan(), "Budi Santoso", "Lampu Jalan", "Simpang Tiga Dusun II",
                "Lampu sudah mati sekitar dua minggu, jalan gelap saat malam.", ""));

        Laporan diterima = new Laporan(buatKodeLaporan(), "Siti Aminah", "Jalan", "Jalan Dusun I, dekat SD",
                "Jalan berlubang dan becek saat hujan, sulit dilewati motor.", "");
        diterima.terima("Petugas akan survei lokasi minggu ini.");
        tambahLaporan(diterima);

        Laporan ditolak = new Laporan(buatKodeLaporan(), "Rahmat Hidayat", "Fasilitas Umum", "Balai Desa",
                "Mohon dibangunkan gazebo baru di halaman balai desa.", "");
        ditolak.tolak("Ini usulan pembangunan, bukan kerusakan. Silakan ajukan lewat musyawarah dusun.");
        tambahLaporan(ditolak);

        Laporan selesai = new Laporan(buatKodeLaporan(), "Dewi Rahayu", "Jalan", "Depan pasar desa",
                "Ada lubang besar di tengah jalan depan pasar.", "");
        selesai.terima("");
        selesai.selesai("Lubang sudah ditambal.");
        tambahLaporan(selesai);
    }

    // ---------- Manajemen Admin ----------

    /**
     * Memeriksa login admin dengan mencocokkan ke daftar akun yang ada.
     *
     * @param username username yang dimasukkan
     * @param password password yang dimasukkan
     * @return true jika cocok dengan salah satu akun admin
     */
    public boolean loginAdmin(String username, String password) {
        for (Admin admin : daftarAdmin) {
            if (admin.login(username, password)) {
                return true;
            }
        }
        return false;
    }

    // ---------- Manajemen Infrastruktur ----------

    public List<Infrastruktur> getDaftarInfrastruktur() {
        return Collections.unmodifiableList(daftarInfrastruktur);
    }

    public String buatIdInfrastruktur() {
        return String.format("INF-%03d", daftarInfrastruktur.size() + 1);
    }

    /**
     * Pertemuan 11 (Aggregation): Menambahkan objek Infrastruktur yang dibuat di luar.
     * Disimpan ke ArrayList (urutan) dan HashMap (pencarian cepat berdasarkan ID).
     */
    public void tambahInfrastruktur(Infrastruktur infrastruktur) {
        daftarInfrastruktur.add(infrastruktur);
        mapInfrastruktur.put(infrastruktur.getId().toUpperCase(), infrastruktur);
    }

    /**
     * Pertemuan 10 (HashMap): Mencari infrastruktur secara cepat menggunakan key ID.
     *
     * @param id ID infrastruktur (tidak membedakan huruf besar/kecil)
     * @return objek Infrastruktur jika ditemukan, atau null jika tidak ada
     */
    public Infrastruktur cariInfrastruktur(String id) {
        if (id == null) {
            return null;
        }
        return mapInfrastruktur.get(id.trim().toUpperCase());
    }

    /**
     * Mengambil daftar infrastruktur yang kondisinya belum baik (perlu perhatian).
     *
     * @return list infrastruktur yang tingkat kondisinya bukan TINGKAT_BAIK
     */
    public List<Infrastruktur> getInfrastrukturPerluPerhatian() {
        ArrayList<Infrastruktur> hasil = new ArrayList<>();
        for (Infrastruktur inf : daftarInfrastruktur) {
            if (inf.getTingkatKondisi() != Infrastruktur.TINGKAT_BAIK) {
                hasil.add(inf);
            }
        }
        return hasil;
    }

    // ---------- Manajemen Laporan ----------

    public List<Laporan> getDaftarLaporan() {
        return Collections.unmodifiableList(daftarLaporan);
    }

    public String buatKodeLaporan() {
        return String.format("LP-%03d", daftarLaporan.size() + 1);
    }

    /**
     * Pertemuan 11 (Aggregation): Menambahkan objek Laporan ke ArrayList dan HashMap.
     */
    public void tambahLaporan(Laporan laporan) {
        daftarLaporan.add(laporan);
        mapLaporan.put(laporan.getKode().toUpperCase(), laporan);
    }

    /**
     * Pertemuan 10 (HashMap): Mencari laporan secara instan berdasarkan kode laporan.
     *
     * @param kode kode laporan (tidak membedakan huruf besar/kecil)
     * @return objek Laporan jika ditemukan, atau null jika tidak ada
     */
    public Laporan cariLaporan(String kode) {
        if (kode == null) {
            return null;
        }
        return mapLaporan.get(kode.trim().toUpperCase());
    }

    /**
     * Menghitung jumlah laporan berdasarkan statusnya menggunakan perulangan for-each.
     *
     * @param status konstanta status dari class Laporan
     * @return jumlah laporan dengan status tersebut
     */
    public int hitungLaporanByStatus(String status) {
        int jumlah = 0;
        for (Laporan lap : daftarLaporan) {
            if (lap.getStatus().equals(status)) {
                jumlah++;
            }
        }
        return jumlah;
    }

    // ---------- File I/O: Object Serialization & Deserialization (Pertemuan 11) ----------

    /**
     * Menyimpan seluruh objek SistemDesa ke dalam file biner menggunakan ObjectOutputStream.
     *
     * @param namaFile nama atau path file tujuan
     * @throws IOException jika terjadi kesalahan saat menulis file
     */
    public void simpanKeFile(String namaFile) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(namaFile))) {
            out.writeObject(this);
        }
    }

    /**
     * Membaca kembali objek SistemDesa dari file biner menggunakan ObjectInputStream.
     *
     * @param namaFile nama atau path file sumber
     * @return objek SistemDesa hasil deserialisasi
     * @throws IOException            jika file tidak ditemukan atau gagal dibaca
     * @throws ClassNotFoundException jika class tidak dikenali saat deserialisasi
     */
    public static SistemDesa muatDariFile(String namaFile) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(namaFile))) {
            return (SistemDesa) in.readObject();
        }
    }
}
