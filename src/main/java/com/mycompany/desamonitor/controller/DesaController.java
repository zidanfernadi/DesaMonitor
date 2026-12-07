package com.mycompany.desamonitor.controller;

import com.mycompany.desamonitor.model.Drainase;
import com.mycompany.desamonitor.model.FasilitasUmum;
import com.mycompany.desamonitor.model.Infrastruktur;
import com.mycompany.desamonitor.model.Jalan;
import com.mycompany.desamonitor.model.Jembatan;
import com.mycompany.desamonitor.model.LampuJalan;
import com.mycompany.desamonitor.model.Laporan;
import com.mycompany.desamonitor.model.SistemDesa;
import com.mycompany.desamonitor.model.Validasi;

import java.io.IOException;
import java.util.List;

/**
 * Controller: penghubung antara View (tampilan JavaFX) dan Model (data & aturan bisnis).
 *
 * Penerapan Materi Praktikum:
 * - Pertemuan 14 (MVC & Separation of Concerns): View meneruskan input pengguna ke sini,
 *   lalu Controller memvalidasi dan meneruskannya ke Model tanpa mencampur kode tampilan.
 * - Pertemuan 11 (Aggregation): Controller menyimpan referensi objek SistemDesa.
 * - Pertemuan 7 (Polymorphism): Mengelola berbagai subclass Infrastruktur lewat tipe induk Infrastruktur.
 */
public class DesaController {

    /** Batas maksimal percobaan login admin dalam satu dialog. */
    public static final int MAKS_PERCOBAAN_LOGIN = 3;

    private SistemDesa sistem;
    private String adminAktif;

    /** Constructor default: membuat SistemDesa baru dengan data contoh. */
    public DesaController() {
        this(new SistemDesa());
    }

    /**
     * Constructor overloading (Pertemuan 4/7):
     * Menerima objek SistemDesa dari luar (berguna untuk pengujian JUnit).
     *
     * @param sistem objek penyimpanan data sistem desa
     */
    public DesaController(SistemDesa sistem) {
        this.sistem = sistem;
    }

    // ---------- Fungsi Login dan Sesi Admin ----------

    /**
     * Memverifikasi login admin. Jika berhasil, username disimpan sebagai adminAktif.
     */
    public boolean login(String username, String password) {
        if (sistem.loginAdmin(username, password)) {
            this.adminAktif = username;
            return true;
        }
        return false;
    }

    /** Menghapus sesi admin yang sedang login. */
    public void logout() {
        this.adminAktif = null;
    }

    public boolean isAdminLogin() {
        return adminAktif != null;
    }

    public String getAdminAktif() {
        return adminAktif;
    }

    /**
     * Memastikan aksi admin hanya bisa dijalankan jika sudah login.
     * Melempar IllegalStateException jika belum login (Pertemuan 10: throw/throws).
     */
    private void pastikanAdmin() throws IllegalStateException {
        if (!isAdminLogin()) {
            throw new IllegalStateException("Silakan login sebagai admin terlebih dahulu.");
        }
    }

    // ---------- Fungsi Manajemen Infrastruktur ----------

    public List<Infrastruktur> getDaftarInfrastruktur() {
        return sistem.getDaftarInfrastruktur();
    }

    public List<Infrastruktur> getInfrastrukturPerluPerhatian() {
        return sistem.getInfrastrukturPerluPerhatian();
    }

    /**
     * Pertemuan 2 (Control Flow - switch):
     * Mengambil daftar pilihan kondisi sesuai jenis infrastruktur yang dipilih.
     */
    public List<String> getOpsiKondisi(String jenis) throws IllegalArgumentException {
        if (jenis == null) {
            throw new IllegalArgumentException("Jenis infrastruktur belum dipilih.");
        }
        switch (jenis) {
            case Infrastruktur.JENIS_JALAN:
                return Jalan.OPSI_KONDISI;
            case Infrastruktur.JENIS_LAMPU:
                return LampuJalan.OPSI_KONDISI;
            case Infrastruktur.JENIS_JEMBATAN:
                return Jembatan.OPSI_KONDISI;
            case Infrastruktur.JENIS_DRAINASE:
                return Drainase.OPSI_KONDISI;
            case Infrastruktur.JENIS_FASILITAS:
                return FasilitasUmum.OPSI_KONDISI;
            default:
                throw new IllegalArgumentException("Jenis infrastruktur tidak dikenal: " + jenis);
        }
    }

    /**
     * Menambah data infrastruktur baru (khusus admin).
     * Pertemuan 7 (Polymorphism): Variabel 'baru' bertipe Reference Infrastruktur,
     * sedangkan Object Type-nya dibuat sesuai jenis yang dipilih (Jalan, LampuJalan, dll.).
     */
    public Infrastruktur tambahInfrastruktur(String jenis, String nama, String lokasi,
                                             String lat, String lon, String kondisi,
                                             String ekstra, String foto)
            throws IllegalStateException, IllegalArgumentException {
        pastikanAdmin();

        List<String> opsi = getOpsiKondisi(jenis);
        if (kondisi == null || !opsi.contains(kondisi)) {
            throw new IllegalArgumentException("Kondisi belum dipilih.");
        }

        String id = sistem.buatIdInfrastruktur();
        double latitude = Validasi.parseDesimal(lat, "Latitude");
        double longitude = Validasi.parseDesimal(lon, "Longitude");

        Infrastruktur baru;
        switch (jenis) {
            case Infrastruktur.JENIS_JALAN:
                double panjangJalan = Validasi.parseDesimal(ekstra, "Panjang jalan");
                baru = new Jalan(id, nama, lokasi, latitude, longitude, kondisi, panjangJalan);
                break;
            case Infrastruktur.JENIS_LAMPU:
                int jumlahLampu = Validasi.parseBulat(ekstra, "Jumlah titik lampu");
                baru = new LampuJalan(id, nama, lokasi, latitude, longitude, kondisi, jumlahLampu);
                break;
            case Infrastruktur.JENIS_JEMBATAN:
                baru = new Jembatan(id, nama, lokasi, latitude, longitude, kondisi, ekstra);
                break;
            case Infrastruktur.JENIS_DRAINASE:
                double panjangDrainase = Validasi.parseDesimal(ekstra, "Panjang drainase");
                baru = new Drainase(id, nama, lokasi, latitude, longitude, kondisi, panjangDrainase);
                break;
            default:
                baru = new FasilitasUmum(id, nama, lokasi, latitude, longitude, kondisi, ekstra);
                break;
        }

        baru.setFoto(foto);
        sistem.tambahInfrastruktur(baru);
        return baru;
    }

    /**
     * Mengubah data infrastruktur yang sudah ada (khusus admin).
     * Pertemuan 10 (try-catch): Jika ada input yang tidak valid saat diubah,
     * seluruh nilai dikembalikan ke kondisi semula (rollback) sebelum melempar exception.
     */
    public void ubahInfrastruktur(Infrastruktur inf, String nama, String lokasi,
                                  String lat, String lon, String kondisi, String foto)
            throws IllegalStateException, IllegalArgumentException {
        pastikanAdmin();

        String namaLama = inf.getNama();
        String lokasiLama = inf.getLokasi();
        double latLama = inf.getLatitude();
        double lonLama = inf.getLongitude();
        String kondisiLama = inf.getKondisi();
        String fotoLama = inf.getFoto();

        try {
            inf.setNama(nama);
            inf.setLokasi(lokasi);
            inf.setLatitude(Validasi.parseDesimal(lat, "Latitude"));
            inf.setLongitude(Validasi.parseDesimal(lon, "Longitude"));
            inf.setKondisi(kondisi);
            inf.setFoto(foto);
        } catch (IllegalArgumentException e) {
            // Kembalikan semua data lama jika terjadi kesalahan validasi
            inf.setNama(namaLama);
            inf.setLokasi(lokasiLama);
            inf.setLatitude(latLama);
            inf.setLongitude(lonLama);
            inf.setKondisi(kondisiLama);
            inf.setFoto(fotoLama);
            throw e;
        }
    }

    // ---------- Fungsi Manajemen Laporan Masyarakat ----------

    public List<Laporan> getDaftarLaporan() {
        return sistem.getDaftarLaporan();
    }

    /**
     * Mengirim laporan kerusakan baru dari masyarakat (tidak perlu login).
     */
    public Laporan kirimLaporan(String nama, String jenis, String lokasi, String deskripsi, String foto)
            throws IllegalArgumentException {
        String kodeBaru = sistem.buatKodeLaporan();
        Laporan laporan = new Laporan(kodeBaru, nama, jenis, lokasi, deskripsi, foto);
        sistem.tambahLaporan(laporan);
        return laporan;
    }

    /**
     * Mencari laporan berdasarkan kode laporan menggunakan HashMap di SistemDesa.
     */
    public Laporan cekLaporan(String kode) throws IllegalArgumentException {
        String kodeBersih = Validasi.teksWajib(kode, "Kode laporan");
        Laporan laporan = sistem.cariLaporan(kodeBersih);
        if (laporan == null) {
            throw new IllegalArgumentException("Laporan dengan kode " + kodeBersih + " tidak ditemukan.");
        }
        return laporan;
    }

    /** Menerima laporan masuk agar segera ditangani (khusus admin). */
    public void terimaLaporan(Laporan laporan, String keterangan)
            throws IllegalStateException {
        pastikanAdmin();
        laporan.terima(keterangan);
    }

    /** Menolak laporan masuk dengan alasan wajib (khusus admin). */
    public void tolakLaporan(Laporan laporan, String alasan)
            throws IllegalStateException, IllegalArgumentException {
        pastikanAdmin();
        laporan.tolak(alasan);
    }

    /** Menandai laporan yang sedang ditangani menjadi selesai (khusus admin). */
    public void selesaikanLaporan(Laporan laporan, String keterangan)
            throws IllegalStateException {
        pastikanAdmin();
        laporan.selesai(keterangan);
    }

    public int hitungLaporan(String status) {
        return sistem.hitungLaporanByStatus(status);
    }

    // ---------- Fungsi Simpan & Muat Data ke File (Pertemuan 11: File I/O) ----------

    /** Menyimpan seluruh data sistem ke file biner (.dat). */
    public void simpanDataKeFile(String namaFile) throws IOException {
        pastikanAdmin();
        sistem.simpanKeFile(namaFile);
    }

    /** Memuat data sistem dari file biner (.dat) yang sudah disimpan sebelumnya. */
    public void muatDataDariFile(String namaFile) throws IOException, ClassNotFoundException {
        pastikanAdmin();
        this.sistem = SistemDesa.muatDariFile(namaFile);
    }
}
