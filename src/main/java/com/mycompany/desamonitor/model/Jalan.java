package com.mycompany.desamonitor.model;

import java.util.List;
import java.util.Map;

/**
 * Subclass untuk infrastruktur Jalan desa.
 *
 * Penerapan Materi Praktikum:
 * - Pertemuan 6 (Inheritance): Mewarisi Infrastruktur dengan 'extends' dan memanggil 'super'
 * - Pertemuan 7 (Polymorphism): Meng-override abstract method dan getDetail()
 * - Pertemuan 4 (Encapsulation): Field panjangMeter bersifat private dengan getter/setter
 */
public class Jalan extends Infrastruktur {

    public static final List<String> OPSI_KONDISI = List.of("Sudah diaspal", "Belum diaspal", "Rusak");

    private double panjangMeter;

    public Jalan(String id, String nama, String lokasi,
                 double latitude, double longitude, String kondisi, double panjangMeter) {
        // Memanggil constructor superclass (Infrastruktur)
        super(id, nama, lokasi, latitude, longitude, kondisi);
        setPanjangMeter(panjangMeter);
    }

    // Method Overriding: mengisi implementasi abstract method dari Infrastruktur
    @Override
    public String getJenis() {
        return JENIS_JALAN;
    }

    @Override
    public char getSimbol() {
        return 'J';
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
        this.panjangMeter = Validasi.angkaPositif(panjangMeter, "Panjang jalan");
    }
}
