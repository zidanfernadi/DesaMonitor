package com.mycompany.desamonitor.model;

import java.util.List;
import java.util.Map;

/**
 * Subclass untuk infrastruktur Lampu Penerangan Jalan.
 *
 * Penerapan Materi Praktikum:
 * - Pertemuan 6 (Inheritance): Mewarisi Infrastruktur dengan 'extends' dan 'super'
 * - Pertemuan 7 (Polymorphism): Method Overriding (@Override) pada perilaku khusus LampuJalan
 * - Pertemuan 4 (Encapsulation): Field jumlahTitik bersifat private dengan getter/setter
 */
public class LampuJalan extends Infrastruktur {

    public static final List<String> OPSI_KONDISI = List.of("Berfungsi", "Belum tersedia", "Mati");

    private int jumlahTitik;

    public LampuJalan(String id, String nama, String lokasi,
                      double latitude, double longitude, String kondisi, int jumlahTitik) {
        super(id, nama, lokasi, latitude, longitude, kondisi);
        setJumlahTitik(jumlahTitik);
    }

    @Override
    public String getJenis() {
        return JENIS_LAMPU;
    }

    @Override
    public char getSimbol() {
        return 'L';
    }

    @Override
    public List<String> getOpsiKondisi() {
        return OPSI_KONDISI;
    }

    @Override
    public String getEkstra() {
        return String.valueOf(jumlahTitik);
    }

    @Override
    public Map<String, String> getDetail() {
        Map<String, String> detail = super.getDetail();
        detail.put("Jumlah titik", jumlahTitik + " lampu");
        return detail;
    }

    /** @return jumlah titik */
    public int getJumlahTitik() {
        return jumlahTitik;
    }

    /**
     * @param jumlahTitik jumlah titik baru
     * @throws IllegalArgumentException jika negatif
     */
    public void setJumlahTitik(int jumlahTitik) {
        this.jumlahTitik = Validasi.angkaTidakNegatif(jumlahTitik, "Jumlah titik lampu");
    }
}
