package com.mycompany.desamonitor.model;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Class laporan kerusakan infrastruktur dari masyarakat.
 * Alur status: Menunggu pemeriksaan -> Sedang ditangani -> Selesai,
 * atau Menunggu pemeriksaan -> Ditolak (dengan alasan).
 *
 * Penerapan Materi Praktikum:
 * - Pertemuan 3 & 4: Class, Constructor, Encapsulation (field private + getter/setter)
 * - Pertemuan 9: Implements Interface DapatDitampilkan
 * - Pertemuan 10: Exception Handling (throw dan throws)
 * - Pertemuan 11: Object Serialization (implements Serializable)
 */
public class Laporan implements DapatDitampilkan, Serializable {

    private static final long serialVersionUID = 1L;

    public static final String MENUNGGU = "Menunggu pemeriksaan";
    public static final String DITANGANI = "Sedang ditangani";
    public static final String SELESAI = "Selesai";
    public static final String DITOLAK = "Ditolak";

    private static final String TANPA_FOTO = "-";

    private final String kode;
    private String namaPelapor;
    private final String jenis;
    private String lokasi;
    private String deskripsi;
    private final String foto;
    private String status;
    private String keterangan;

    /**
     * Membuat laporan baru dengan status awal {@link #MENUNGGU}.
     *
     * @param kode        kode unik laporan, misalnya LP-001
     * @param namaPelapor nama pelapor
     * @param jenis       salah satu dari {@link Infrastruktur#DAFTAR_JENIS}
     * @param lokasi      lokasi kejadian
     * @param deskripsi   uraian masalah
     * @param foto        nama file foto (opsional)
     * @throws IllegalArgumentException jika ada isian wajib kosong atau jenis tidak valid
     */
    public Laporan(String kode, String namaPelapor, String jenis,
                   String lokasi, String deskripsi, String foto) throws IllegalArgumentException {
        this.kode = kode;
        setNamaPelapor(namaPelapor);
        if (jenis == null || !Infrastruktur.DAFTAR_JENIS.contains(jenis)) {
            throw new IllegalArgumentException("Jenis infrastruktur belum dipilih.");
        }
        this.jenis = jenis;
        setLokasi(lokasi);
        setDeskripsi(deskripsi);
        if (foto == null || foto.trim().isEmpty()) {
            this.foto = TANPA_FOTO;
        } else {
            this.foto = foto.trim();
        }
        this.status = MENUNGGU;
        this.keterangan = "";
    }

    // ---------- Getter ----------

    public String getKode() {
        return kode;
    }

    public String getNamaPelapor() {
        return namaPelapor;
    }

    public String getJenis() {
        return jenis;
    }

    public String getLokasi() {
        return lokasi;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public String getFoto() {
        return foto;
    }

    public String getStatus() {
        return status;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public boolean isMenunggu() {
        return MENUNGGU.equals(status);
    }

    public boolean isDitangani() {
        return DITANGANI.equals(status);
    }

    // ---------- Setter dengan validasi ----------

    public void setNamaPelapor(String namaPelapor) throws IllegalArgumentException {
        this.namaPelapor = Validasi.teksWajib(namaPelapor, "Nama pelapor");
    }

    public void setLokasi(String lokasi) throws IllegalArgumentException {
        this.lokasi = Validasi.teksWajib(lokasi, "Lokasi");
    }

    public void setDeskripsi(String deskripsi) throws IllegalArgumentException {
        this.deskripsi = Validasi.teksWajib(deskripsi, "Deskripsi masalah");
    }

    // ---------- Logika perubahan status laporan ----------

    /**
     * Menerima laporan: status berubah dari Menunggu ke Sedang ditangani.
     *
     * @param keterangan catatan untuk pelapor (boleh kosong)
     * @throws IllegalStateException jika status saat ini bukan Menunggu
     */
    public void terima(String keterangan) throws IllegalStateException {
        if (!isMenunggu()) {
            throw new IllegalStateException(
                    "Hanya laporan berstatus '" + MENUNGGU + "' yang bisa diterima.");
        }
        this.status = DITANGANI;
        this.keterangan = (keterangan == null) ? "" : keterangan.trim();
    }

    /**
     * Menolak laporan: status berubah dari Menunggu ke Ditolak.
     *
     * @param alasan alasan penolakan (wajib diisi)
     * @throws IllegalStateException    jika status saat ini bukan Menunggu
     * @throws IllegalArgumentException jika alasan kosong
     */
    public void tolak(String alasan) throws IllegalStateException, IllegalArgumentException {
        if (!isMenunggu()) {
            throw new IllegalStateException(
                    "Hanya laporan berstatus '" + MENUNGGU + "' yang bisa ditolak.");
        }
        this.keterangan = Validasi.teksWajib(alasan, "Alasan penolakan");
        this.status = DITOLAK;
    }

    /**
     * Menyelesaikan laporan: status berubah dari Sedang ditangani ke Selesai.
     *
     * @param keterangan catatan penyelesaian (boleh kosong)
     * @throws IllegalStateException jika status saat ini bukan Sedang ditangani
     */
    public void selesai(String keterangan) throws IllegalStateException {
        if (!isDitangani()) {
            throw new IllegalStateException(
                    "Hanya laporan berstatus '" + DITANGANI + "' yang bisa diselesaikan.");
        }
        this.status = SELESAI;
        if (keterangan != null && !keterangan.trim().isEmpty()) {
            this.keterangan = keterangan.trim();
        }
    }

    /**
     * Pertemuan 9 (Implementasi Interface DapatDitampilkan):
     * Mengembalikan data lengkap laporan untuk ditampilkan ke layar.
     *
     * @return pasangan label dan nilai laporan
     */
    @Override
    public Map<String, String> getDetail() {
        Map<String, String> detail = new LinkedHashMap<>();
        detail.put("Kode", kode);
        detail.put("Pelapor", namaPelapor);
        detail.put("Jenis", jenis);
        detail.put("Lokasi", lokasi);
        detail.put("Masalah", deskripsi);
        detail.put("Foto", foto);
        detail.put("Status", status);
        if (!keterangan.isEmpty()) {
            detail.put("Keterangan", keterangan);
        }
        return detail;
    }
}
