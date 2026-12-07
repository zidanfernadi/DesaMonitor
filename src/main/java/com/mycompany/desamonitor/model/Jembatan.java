package com.mycompany.desamonitor.model;

import java.util.List;
import java.util.Map;

/**
 * Subclass untuk infrastruktur Jembatan desa.
 *
 * Penerapan Materi Praktikum:
 * - Pertemuan 6 (Inheritance): Mewarisi Infrastruktur dengan 'extends' dan 'super'
 * - Pertemuan 7 (Polymorphism): Method Overriding (@Override)
 * - Pertemuan 4 (Encapsulation): Field bahan bersifat private dengan getter/setter
 */
public class Jembatan extends Infrastruktur {

    public static final List<String> OPSI_KONDISI = List.of("Baik", "Rusak ringan", "Rusak berat");

    private String bahan;

    public Jembatan(String id, String nama, String lokasi,
                    double latitude, double longitude, String kondisi, String bahan) {
        super(id, nama, lokasi, latitude, longitude, kondisi);
        setBahan(bahan);
    }

    @Override
    public String getJenis() {
        return JENIS_JEMBATAN;
    }

    @Override
    public char getSimbol() {
        return 'B';
    }

    @Override
    public List<String> getOpsiKondisi() {
        return OPSI_KONDISI;
    }

    @Override
    public String getEkstra() {
        return bahan;
    }

    @Override
    public Map<String, String> getDetail() {
        Map<String, String> detail = super.getDetail();
        detail.put("Bahan", bahan);
        return detail;
    }

    /** @return bahan */
    public String getBahan() {
        return bahan;
    }

    /**
     * @param bahan bahan baru
     * @throws IllegalArgumentException jika kosong
     */
    public void setBahan(String bahan) {
        this.bahan = Validasi.teksWajib(bahan, "Bahan jembatan");
    }
}
