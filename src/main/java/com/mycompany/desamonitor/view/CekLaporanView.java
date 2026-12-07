package com.mycompany.desamonitor.view;

import com.mycompany.desamonitor.controller.DesaController;
import com.mycompany.desamonitor.model.Laporan;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Halaman masyarakat untuk mengecek status laporan berdasarkan kode laporan.
 *
 * Penerapan Materi Praktikum:
 * - Pertemuan 10 (Exception Handling): try-catch saat kode laporan tidak ditemukan
 * - Pertemuan 12 & 13: Event Handling (setOnAction) pada TextField dan Button
 * - Pertemuan 14 (MVC): Pencarian laporan dilakukan melalui DesaController
 */
public class CekLaporanView extends Halaman {

    private final TextField kolomKode = new TextField();
    private final Label pesan = new Label();
    private final VBox hasil = new VBox(10);

    /** @param controller controller yang dipakai halaman ini */
    public CekLaporanView(DesaController controller) {
        super(controller);

        kolomKode.setPromptText("Contoh: LP-001");
        HBox.setHgrow(kolomKode, Priority.ALWAYS);
        kolomKode.setOnAction(e -> cari());
        Button tombolCari = new Button("Cek Status");
        tombolCari.getStyleClass().add("btn-primary");
        tombolCari.setOnAction(e -> cari());
        HBox baris = new HBox(8, kolomKode, tombolCari);
        baris.setAlignment(Pos.CENTER_LEFT);

        Komponen.setPesan(pesan, "", false);
        hasil.setVisible(false);
        hasil.setManaged(false);

        VBox panel = new VBox(8,
                Komponen.judulPanel("Cek Status Laporan"),
                Komponen.labelField("Kode laporan"), baris, pesan, hasil);
        panel.getStyleClass().add("panel");
        panel.setMaxWidth(560);
        getChildren().add(panel);
    }

    @Override
    public void segarkan() {
        // Hasil pencarian hanya diperbarui saat pengguna menekan Cek Status
    }

    private void cari() {
        try {
            Laporan laporan = controller.cekLaporan(kolomKode.getText());
            Komponen.setPesan(pesan, "", false);
            hasil.getChildren().setAll(Komponen.badgeStatus(laporan), Komponen.gridDetail(laporan));
            hasil.setVisible(true);
            hasil.setManaged(true);
        } catch (IllegalArgumentException e) {
            hasil.setVisible(false);
            hasil.setManaged(false);
            Komponen.setPesan(pesan, e.getMessage(), false);
        }
    }
}
