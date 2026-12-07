package com.mycompany.desamonitor.model;

import java.util.Map;

/**
 * Pertemuan 9 (Interface):
 * Kontrak perilaku untuk objek yang detail datanya bisa ditampilkan ke layar.
 * Diterapkan oleh class Infrastruktur dan Laporan.
 */
public interface DapatDitampilkan {

    /**
     * Mengambil pasangan label dan nilai detail objek untuk ditampilkan di UI.
     *
     * @return map berisi label dan nilai data
     */
    Map<String, String> getDetail();
}
