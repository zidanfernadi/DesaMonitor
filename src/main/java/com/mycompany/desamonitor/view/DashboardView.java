package com.mycompany.desamonitor.view;

import com.mycompany.desamonitor.controller.DesaController;
import com.mycompany.desamonitor.model.Infrastruktur;
import com.mycompany.desamonitor.model.Laporan;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.ArrayList;

/**
 * Halaman Dashboard Admin: menampilkan ringkasan statistik, infrastruktur bermasalah,
 * laporan menunggu, serta tombol simpan/muat data ke file.
 *
 * Penerapan Materi Praktikum:
 * - Pertemuan 2 & 10: Perulangan for-each dan ArrayList untuk menyaring laporan menunggu
 * - Pertemuan 11 (File I/O): Simpan & muat data via Object Serialization
 * - Pertemuan 13: Event Handling tombol & Alert Dialog
 */
public class DashboardView extends Halaman {

    private static final String NAMA_FILE_DATA = "desamonitor_data.dat";

    private final FlowPane kartu = new FlowPane(12, 12);
    private final TableView<Infrastruktur> tabelInfra = new TableView<>();
    private final TableView<Laporan> tabelLaporan = new TableView<>();

    public DashboardView(DesaController controller) {
        super(controller);

        // Menyiapkan kolom tabel infrastruktur yang perlu ditangani
        tabelInfra.getColumns().add(Komponen.<Infrastruktur>kolom("ID", 70, Infrastruktur::getId));
        tabelInfra.getColumns().add(Komponen.<Infrastruktur>kolom("Nama", 190, Infrastruktur::getNama));
        tabelInfra.getColumns().add(Komponen.<Infrastruktur>kolom("Lokasi", 140, Infrastruktur::getLokasi));
        tabelInfra.getColumns().add(Komponen.<Infrastruktur>kolomBadge("Kondisi", 120, Komponen::badgeKondisi));
        tabelInfra.setPlaceholder(new Label("Semua infrastruktur dalam kondisi baik."));
        tabelInfra.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        // Menyiapkan kolom tabel laporan yang menunggu pemeriksaan
        tabelLaporan.getColumns().add(Komponen.<Laporan>kolom("Kode", 70, Laporan::getKode));
        tabelLaporan.getColumns().add(Komponen.<Laporan>kolom("Pelapor", 120, Laporan::getNamaPelapor));
        tabelLaporan.getColumns().add(Komponen.<Laporan>kolom("Jenis", 100, Laporan::getJenis));
        tabelLaporan.getColumns().add(Komponen.<Laporan>kolom("Lokasi", 150, Laporan::getLokasi));
        tabelLaporan.setPlaceholder(new Label("Tidak ada laporan yang menunggu."));
        tabelLaporan.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        VBox panelInfra = buatPanelTabel("Infrastruktur yang perlu ditangani", tabelInfra);
        VBox panelLaporan = buatPanelTabel("Laporan menunggu pemeriksaan", tabelLaporan);
        HBox tabelTabel = new HBox(14, panelInfra, panelLaporan);
        VBox.setVgrow(tabelTabel, Priority.ALWAYS);

        getChildren().addAll(kartu, buatBarisFileIO(), tabelTabel);
        segarkan();
    }

    /** Membuat tombol Simpan dan Muat Data (Pertemuan 11: File I/O & Pertemuan 13: Alert). */
    private HBox buatBarisFileIO() {
        Button btnSimpan = new Button("Simpan Data ke File");
        btnSimpan.getStyleClass().add("btn-primary");
        btnSimpan.setOnAction(e -> simpanData());

        Button btnMuat = new Button("Muat Data dari File");
        btnMuat.setOnAction(e -> muatData());

        Label info = new Label("Penyimpanan cadangan ke file: " + NAMA_FILE_DATA);
        info.getStyleClass().add("hint");

        HBox baris = new HBox(10, btnSimpan, btnMuat, info);
        baris.setAlignment(Pos.CENTER_LEFT);
        return baris;
    }

    private void simpanData() {
        try {
            controller.simpanDataKeFile(NAMA_FILE_DATA);
            Komponen.tampilkanAlert(AlertType.INFORMATION, "Simpan Berhasil",
                    "Seluruh data berhasil disimpan ke file " + NAMA_FILE_DATA);
        } catch (IOException ex) {
            Komponen.tampilkanAlert(AlertType.ERROR, "Gagal Menyimpan",
                    "Terjadi kesalahan saat menyimpan file: " + ex.getMessage());
        }
    }

    private void muatData() {
        try {
            controller.muatDataDariFile(NAMA_FILE_DATA);
            segarkan();
            Komponen.tampilkanAlert(AlertType.INFORMATION, "Muat Berhasil",
                    "Data berhasil dimuat dari file " + NAMA_FILE_DATA);
        } catch (IOException | ClassNotFoundException ex) {
            Komponen.tampilkanAlert(AlertType.ERROR, "Gagal Memuat",
                    "File data belum ada atau gagal dibaca: " + ex.getMessage());
        }
    }

    private VBox buatPanelTabel(String judul, TableView<?> tabel) {
        VBox.setVgrow(tabel, Priority.ALWAYS);
        VBox panel = new VBox(8, Komponen.judulPanel(judul), tabel);
        HBox.setHgrow(panel, Priority.ALWAYS);
        panel.setPrefWidth(400);
        return panel;
    }

    @Override
    public void segarkan() {
        int perluDitangani = controller.getInfrastrukturPerluPerhatian().size();

        kartu.getChildren().setAll(
                buatKartu(controller.getDaftarInfrastruktur().size(), "Infrastruktur terdata", false),
                buatKartu(perluDitangani, "Perlu ditangani", perluDitangani > 0),
                buatKartu(controller.getDaftarLaporan().size(), "Total laporan masuk", false),
                buatKartu(controller.hitungLaporan(Laporan.MENUNGGU), Laporan.MENUNGGU,
                        controller.hitungLaporan(Laporan.MENUNGGU) > 0),
                buatKartu(controller.hitungLaporan(Laporan.DITANGANI), Laporan.DITANGANI, false),
                buatKartu(controller.hitungLaporan(Laporan.SELESAI), Laporan.SELESAI, false),
                buatKartu(controller.hitungLaporan(Laporan.DITOLAK), Laporan.DITOLAK, false));

        tabelInfra.setItems(FXCollections.observableArrayList(controller.getInfrastrukturPerluPerhatian()));

        // Pertemuan 2 & 10: Menyaring laporan yang statusnya Menunggu dengan for-each dan ArrayList
        ArrayList<Laporan> laporanMenunggu = new ArrayList<>();
        for (Laporan lap : controller.getDaftarLaporan()) {
            if (lap.isMenunggu()) {
                laporanMenunggu.add(lap);
            }
        }
        tabelLaporan.setItems(FXCollections.observableArrayList(laporanMenunggu));
    }

    private VBox buatKartu(int angka, String keterangan, boolean sorot) {
        Label nilai = new Label(String.valueOf(angka));
        nilai.getStyleClass().add("stat-value");
        Label label = new Label(keterangan);
        label.getStyleClass().add("stat-label");
        VBox kotak = new VBox(2, nilai, label);
        kotak.getStyleClass().add("stat-card");
        if (sorot) {
            kotak.getStyleClass().add("perhatian");
        }
        return kotak;
    }
}
