package com.mycompany.desamonitor.view;

import com.mycompany.desamonitor.controller.DesaController;
import javafx.scene.layout.VBox;

/**
 * Pertemuan 9 (Abstract Class) & Pertemuan 12 (Layout VBox):
 * Kelas induk abstrak untuk semua halaman (tab) pada aplikasi.
 * Setiap halaman turunan wajib mengimplementasikan method segarkan().
 */
public abstract class Halaman extends VBox {

    // Pertemuan 11 (Aggregation): Setiap halaman terhubung ke controller yang sama
    protected final DesaController controller;

    /**
     * Constructor untuk mengatur layout dasar halaman.
     *
     * @param controller controller penghubung ke model
     */
    protected Halaman(DesaController controller) {
        this.controller = controller;
        getStyleClass().add("page");
        setSpacing(14);
    }

    /**
     * Pertemuan 9 (Abstract Method):
     * Memuat ulang data terbaru dari controller setiap kali tab dibuka.
     */
    public abstract void segarkan();
}
