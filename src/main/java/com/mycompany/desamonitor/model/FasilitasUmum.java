package com.mycompany.desamonitor.model;

import java.util.List;
import java.util.Map;

/**
 * Subclass untuk infrastruktur Fasilitas Umum desa (masjid, lapangan, balai desa, dll.).
 *
 * Penerapan Materi Praktikum:
 * - Pertemuan 6 (Inheritance): Mewarisi Infrastruktur dengan 'extends' dan 'super'
 * - Pertemuan 7 (Polymorphism): Method Overriding (@Override)
 * - Pertemuan 4 (Encapsulation): Field jenisFasilitas bersifat private dengan getter/setter
 */
public class FasilitasUmum extends Infrastruktur {

    public static final List<String> OPSI_KONDISI = List.of("Baik", "Rusak ringan", "Rusak berat");

    private String jenisFasilitas;

    public FasilitasUmum(String id, String nama, String lokasi,
                         double latitude, double longitude, String kondisi, String jenisFasilitas) {
        super(id, nama, lokasi, latitude, longitude, kondisi);
        setJenisFasilitas(jenisFasilitas);
    }

    @Override
    public String getJenis() {
        return JENIS_FASILITAS;
    }

    @Override
    public char getSimbol() {
        return 'F';
    }

    @Override
    public List<String> getOpsiKondisi() {
        return OPSI_KONDISI;
    }

    @Override
    public String getEkstra() {
        return jenisFasilitas;
    }

    @Override
    public Map<String, String> getDetail() {
        Map<String, String> detail = super.getDetail();
        detail.put("Fasilitas", jenisFasilitas);
        return detail;
    }

    /** @return jenis fasilitas */
    public String getJenisFasilitas() {
        return jenisFasilitas;
    }

    /**
     * @param jenisFasilitas macam fasilitas baru
     * @throws IllegalArgumentException jika kosong
     */
    public void setJenisFasilitas(String jenisFasilitas) {
        this.jenisFasilitas = Validasi.teksWajib(jenisFasilitas, "Jenis fasilitas");
    }
}
