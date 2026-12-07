package com.mycompany.desamonitor.model;

import java.util.List;
import java.util.Map;

/**
 * Subclass untuk infrastruktur Saluran Drainase desa.
 *
 * Penerapan Materi Praktikum:
 * - Pertemuan 6 (Inheritance): Mewarisi Infrastruktur dengan 'extends' dan 'super'
 * - Pertemuan 7 (Polymorphism): Method Overriding (@Override)
 * - Pertemuan 4 (Encapsulation): Field panjangMeter bersifat private dengan getter/setter
 */
public class Drainase extends Infrastruktur {

    public static final List<String> OPSI_KONDISI = List.of("Lancar", "Tersumbat", "Rusak");

    private double panjangMeter;

    public Drainase(String id, String nama, String lokasi,
                    double latitude, double longitude, String kondisi, double panjangMeter) {
        super(id, nama, lokasi, latitude, longitude, kondisi);
        setPanjangMeter(panjangMeter);
    }

    @Override
    public String getJenis() {
        return JENIS_DRAINASE;
    }

    @Override
    public char getSimbol() {
        return 'D';
    }

    @Override
    public List<String> getOpsiKondisi() {
        return OPSI_KONDISI;
    }

    @Override
    public String getEkstra() {
        return formatAngka(panjangMeter);
    }

    @Override
    public Map<String, String> getDetail() {
        Map<String, String> detail = super.getDetail();
        detail.put("Panjang", formatAngka(panjangMeter) + " meter");
        return detail;
    }

    /** @return panjang meter */
    public double getPanjangMeter() {
        return panjangMeter;
    }

    /**
     * @param panjangMeter panjang baru dalam meter
     * @throws IllegalArgumentException jika tidak lebih dari 0
     */
    public void setPanjangMeter(double panjangMeter) {
        this.panjangMeter = Validasi.angkaPositif(panjangMeter, "Panjang drainase");
    }
}
