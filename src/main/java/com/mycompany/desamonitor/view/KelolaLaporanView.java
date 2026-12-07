package com.mycompany.desamonitor.view;

import com.mycompany.desamonitor.controller.DesaController;
import com.mycompany.desamonitor.model.Laporan;
import javafx.collections.FXCollections;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Halaman admin untuk memeriksa laporan masuk lalu menerima, menolak, atau menyelesaikannya.
 *
 * Penerapan Materi Praktikum:
 * - Pertemuan 10 (Exception Handling): try-catch untuk menangani error validasi dan status
 * - Pertemuan 12 & 13: TableView, Controls, dan Event Handling tombol (setOnAction)
 * - Pertemuan 14 (MVC): Perubahan status laporan dilakukan melalui DesaController
 */
public class KelolaLaporanView extends Halaman {

    private final TableView<Laporan> tabel = new TableView<>();
    private final VBox isiDetail = new VBox(10);
    private final TextField kolomKeterangan = new TextField();
    private final Button tombolTerima = new Button("Terima");
    private final Button tombolTolak = new Button("Tolak");
    private final Button tombolSelesai = new Button("Tandai Selesai");
    private final Label pesan = new Label();

    public KelolaLaporanView(DesaController controller) {
        super(controller);

        HBox isi = new HBox(14, buatPanelTabel(), buatPanelProses());
        VBox.setVgrow(isi, Priority.ALWAYS);
        getChildren().add(isi);

        tabel.getSelectionModel().selectedItemProperty().addListener((o, lama, baru) -> {
            kolomKeterangan.clear();
            Komponen.setPesan(pesan, "", false);
            tampilkanLaporan(baru);
        });
        tampilkanLaporan(null);
        segarkan();
    }

    @Override
    public void segarkan() {
        Laporan terpilih = tabel.getSelectionModel().getSelectedItem();
        tabel.setItems(FXCollections.observableArrayList(controller.getDaftarLaporan()));
        if (terpilih != null) {
            tabel.getSelectionModel().select(terpilih);
        }
    }

    // ---------- Susunan tampilan ----------

    private VBox buatPanelTabel() {
        tabel.getColumns().add(Komponen.<Laporan>kolom("Kode", 70, Laporan::getKode));
        tabel.getColumns().add(Komponen.<Laporan>kolom("Pelapor", 130, Laporan::getNamaPelapor));
        tabel.getColumns().add(Komponen.<Laporan>kolom("Jenis", 100, Laporan::getJenis));
        tabel.getColumns().add(Komponen.<Laporan>kolom("Lokasi", 170, Laporan::getLokasi));
        tabel.getColumns().add(Komponen.<Laporan>kolomBadge("Status", 160, Komponen::badgeStatus));
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabel.setPlaceholder(new Label("Belum ada laporan masuk."));
        VBox.setVgrow(tabel, Priority.ALWAYS);

        VBox panel = new VBox(8, Komponen.judulPanel("Laporan Masuk"), tabel);
        HBox.setHgrow(panel, Priority.ALWAYS);
        return panel;
    }

    private VBox buatPanelProses() {
        kolomKeterangan.setPromptText("Catatan untuk pelapor atau alasan penolakan");

        tombolTerima.getStyleClass().add("btn-primary");
        tombolTerima.setOnAction(e -> aksiTerima());

        tombolTolak.getStyleClass().add("btn-bahaya");
        tombolTolak.setOnAction(e -> aksiTolak());

        tombolSelesai.getStyleClass().add("btn-primary");
        tombolSelesai.setOnAction(e -> aksiSelesai());

        Komponen.setPesan(pesan, "", false);
        pesan.setWrapText(true);

        HBox tombol = new HBox(8, tombolTerima, tombolTolak, tombolSelesai);
        VBox panel = new VBox(10, Komponen.judulPanel("Proses Laporan"), isiDetail,
                Komponen.labelField("Keterangan (wajib saat menolak)"), kolomKeterangan, tombol, pesan);
        panel.getStyleClass().add("panel");
        panel.setPrefWidth(380);
        panel.setMinWidth(380);
        panel.setMaxWidth(380);
        return panel;
    }

    // ---------- Aksi admin memproses laporan ----------

    private void tampilkanLaporan(Laporan laporan) {
        isiDetail.getChildren().clear();
        if (laporan == null) {
            Label petunjuk = new Label("Pilih laporan di tabel untuk melihat isinya dan memprosesnya.");
            petunjuk.getStyleClass().add("hint");
            petunjuk.setWrapText(true);
            isiDetail.getChildren().add(petunjuk);
        } else {
            isiDetail.getChildren().addAll(Komponen.badgeStatus(laporan), Komponen.gridDetail(laporan));
        }
        // Aktifkan tombol sesuai status laporan saat ini
        tombolTerima.setDisable(laporan == null || !laporan.isMenunggu());
        tombolTolak.setDisable(laporan == null || !laporan.isMenunggu());
        tombolSelesai.setDisable(laporan == null || !laporan.isDitangani());
        kolomKeterangan.setDisable(laporan == null);
    }

    private void aksiTerima() {
        Laporan laporan = tabel.getSelectionModel().getSelectedItem();
        if (laporan == null) {
            return;
        }
        try {
            controller.terimaLaporan(laporan, kolomKeterangan.getText());
            selesaiProses(laporan, "Laporan diterima dan sekarang ditangani.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            Komponen.setPesan(pesan, e.getMessage(), false);
        }
    }

    private void aksiTolak() {
        Laporan laporan = tabel.getSelectionModel().getSelectedItem();
        if (laporan == null) {
            return;
        }
        try {
            controller.tolakLaporan(laporan, kolomKeterangan.getText());
            selesaiProses(laporan, "Laporan ditolak.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            Komponen.setPesan(pesan, e.getMessage(), false);
        }
    }

    private void aksiSelesai() {
        Laporan laporan = tabel.getSelectionModel().getSelectedItem();
        if (laporan == null) {
            return;
        }
        try {
            controller.selesaikanLaporan(laporan, kolomKeterangan.getText());
            selesaiProses(laporan, "Laporan selesai. Jangan lupa perbarui kondisi infrastrukturnya di tab Kelola Infrastruktur.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            Komponen.setPesan(pesan, e.getMessage(), false);
        }
    }

    private void selesaiProses(Laporan laporan, String pesanSukses) {
        kolomKeterangan.clear();
        tabel.refresh();
        tampilkanLaporan(laporan);
        Komponen.setPesan(pesan, pesanSukses, true);
    }
}
