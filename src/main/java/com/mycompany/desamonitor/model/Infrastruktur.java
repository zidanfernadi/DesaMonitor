package com.mycompany.desamonitor.model;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Superclass untuk semua jenis infrastruktur desa.
 *
 * Penerapan Materi Praktikum:
 * - Pertemuan 3: Class, Field, Constructor
 * - Pertemuan 4: Encapsulation (field private + getter/setter, keyword this, static)
 * - Pertemuan 9: Abstract Class, Abstract Method, dan Interface (implements DapatDitampilkan)
 * - Pertemuan 10: Exception Handling (throw dan throws pada setter)
 * - Pertemuan 11: Object Serialization (implements Serializable)
 */
public abstract class Infrastruktur implements DapatDitampilkan, Serializable {

    private static final long serialVersionUID = 1L;

    // Konstanta static final untuk jenis infrastruktur yang didukung sistem
    public static final String JENIS_JALAN = "Jalan";
    public static final String JENIS_LAMPU = "Lampu Jalan";
    public static final String JENIS_JEMBATAN = "Jembatan";
    public static final String JENIS_DRAINASE = "Drainase";
    public static final String JENIS_FASILITAS = "Fasilitas Umum";

    /** Daftar semua jenis infrastruktur yang dikenal sistem. */
    public static final List<String> DAFTAR_JENIS = List.of(
            JENIS_JALAN, JENIS_LAMPU, JENIS_JEMBATAN, JENIS_DRAINASE, JENIS_FASILITAS);

    /** Konstanta tingkat kondisi untuk pewarnaan status di peta dan tabel. */
    public static final int TINGKAT_BAIK = 0;
    public static final int TINGKAT_PERHATIAN = 1;
    public static final int TINGKAT_BERMASALAH = 2;

    private static final double LATITUDE_MAKS = 90;
    private static final double LONGITUDE_MAKS = 180;
    private static final String TANPA_FOTO = "-";

    // Pertemuan 4 (Encapsulation): Semua field dibuat private agar tidak diubah sembarangan dari luar
    private String id;
    private String nama;
    private String lokasi;
    private double latitude;
    private double longitude;
    private String kondisi;
    private String foto = TANPA_FOTO;

    /**
     * Constructor untuk mengisi data awal infrastruktur.
     * Semua nilai langsung divalidasi melalui setter.
     *
     * @param id        kode unik, misalnya INF-001
     * @param nama      nama infrastruktur
     * @param lokasi    nama dusun atau letak singkat
     * @param latitude  garis lintang (-90 sampai 90)
     * @param longitude garis bujur (-180 sampai 180)
     * @param kondisi   salah satu dari {@link #getOpsiKondisi()}
     * @throws IllegalArgumentException jika ada nilai yang tidak valid
     */
    public Infrastruktur(String id, String nama, String lokasi,
                         double latitude, double longitude, String kondisi) throws IllegalArgumentException {
        this.id = id;
        setNama(nama);
        setLokasi(lokasi);
        setLatitude(latitude);
        setLongitude(longitude);
        setKondisi(kondisi);
    }

    // Pertemuan 9 (Abstract Method): Wajib di-override oleh setiap subclass (Jalan, LampuJalan, dll.)

    /** @return nama jenis infrastruktur, misalnya "Jalan" */
    public abstract String getJenis();

    /** @return satu huruf simbol penanda titik di peta */
    public abstract char getSimbol();

    /** @return daftar pilihan kondisi yang valid (urut dari terbaik ke terburuk) */
    public abstract List<String> getOpsiKondisi();

    /** @return nilai atribut khusus subclass sebagai teks */
    public abstract String getEkstra();

    /**
     * Menentukan tingkat kondisi berdasarkan urutan opsi di {@link #getOpsiKondisi()}.
     * Pilihan pertama dianggap baik, pilihan terakhir bermasalah, sisanya perlu perhatian.
     *
     * @return {@link #TINGKAT_BAIK}, {@link #TINGKAT_PERHATIAN}, atau {@link #TINGKAT_BERMASALAH}
     */
    public int getTingkatKondisi() {
        List<String> opsi = getOpsiKondisi();
        int urutan = opsi.indexOf(kondisi);
        if (urutan == 0) {
            return TINGKAT_BAIK;
        }
        if (urutan == opsi.size() - 1) {
            return TINGKAT_BERMASALAH;
        }
        return TINGKAT_PERHATIAN;
    }

    /**
     * Pertemuan 9 (Implementasi Interface DapatDitampilkan) & Pertemuan 7 (Polymorphism):
     * Menyusun data umum infrastruktur; subclass akan memanggil super.getDetail()
     * lalu menambahkan atribut khususnya masing-masing.
     *
     * @return pasangan label dan nilai detail infrastruktur
     */
    @Override
    public Map<String, String> getDetail() {
        Map<String, String> detail = new LinkedHashMap<>();
        detail.put("ID", id);
        detail.put("Jenis", getJenis());
        detail.put("Nama", nama);
        detail.put("Lokasi", lokasi);
        detail.put("Koordinat", latitude + ", " + longitude);
        detail.put("Kondisi", kondisi);
        detail.put("Foto", foto);
        return detail;
    }

    /**
     * Mengubah angka desimal bulat menjadi teks tanpa ".0" (misal 850.0 menjadi "850").
     *
     * @param angka angka yang akan diformat
     * @return teks angka
     */
    protected static String formatAngka(double angka) {
        if (angka == (long) angka) {
            return String.valueOf((long) angka);
        }
        return String.valueOf(angka);
    }

    // ---------- Getter (Pertemuan 4: Encapsulation) ----------

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public String getLokasi() {
        return lokasi;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public String getKondisi() {
        return kondisi;
    }

    public String getFoto() {
        return foto;
    }

    // ---------- Setter dengan validasi (Pertemuan 4 & Pertemuan 10: throw/throws) ----------

    public void setNama(String nama) throws IllegalArgumentException {
        this.nama = Validasi.teksWajib(nama, "Nama infrastruktur");
    }

    public void setLokasi(String lokasi) throws IllegalArgumentException {
        this.lokasi = Validasi.teksWajib(lokasi, "Lokasi");
    }

    public void setLatitude(double latitude) throws IllegalArgumentException {
        this.latitude = Validasi.dalamRentang(latitude, -LATITUDE_MAKS, LATITUDE_MAKS, "Latitude");
    }

    public void setLongitude(double longitude) throws IllegalArgumentException {
        this.longitude = Validasi.dalamRentang(longitude, -LONGITUDE_MAKS, LONGITUDE_MAKS, "Longitude");
    }

    public void setKondisi(String kondisi) throws IllegalArgumentException {
        if (kondisi == null || !getOpsiKondisi().contains(kondisi)) {
            throw new IllegalArgumentException(
                    "Kondisi '" + kondisi + "' tidak valid untuk " + getJenis() + ".");
        }
        this.kondisi = kondisi;
    }

    /**
     * Mengatur nama file foto. Jika kosong, otomatis diisi "-".
     *
     * @param foto nama file foto
     */
    public void setFoto(String foto) {
        if (foto == null || foto.trim().isEmpty()) {
            this.foto = TANPA_FOTO;
        } else {
            this.foto = foto.trim();
        }
    }
}
