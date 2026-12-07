package com.mycompany.desamonitor.view;

import com.mycompany.desamonitor.controller.DesaController;
import com.mycompany.desamonitor.model.Infrastruktur;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.Map;

/**
 * Halaman admin: daftar infrastruktur dengan form untuk menambah data baru
 * atau mengubah data yang dipilih di tabel.
 *
 * Penerapan Materi Praktikum:
 * - Pertemuan 10 (Exception Handling): try-catch untuk menangani kesalahan input
 * - Pertemuan 13: Form Input (ComboBox, TextField) dan Event Handling
 * - Pertemuan 14 (MVC): Logika tambah & ubah data diserahkan ke DesaController
 */
public class KelolaInfraView extends Halaman {

    private static final Map<String, String> LABEL_EKSTRA = Map.of(
            Infrastruktur.JENIS_JALAN, "Panjang jalan (meter)",
            Infrastruktur.JENIS_LAMPU, "Jumlah titik lampu",
            Infrastruktur.JENIS_JEMBATAN, "Bahan jembatan (beton, kayu, besi)",
            Infrastruktur.JENIS_DRAINASE, "Panjang drainase (meter)",
            Infrastruktur.JENIS_FASILITAS, "Jenis fasilitas (masjid, balai desa, dst.)");

    private final TableView<Infrastruktur> tabel = new TableView<>();
    private final Label judulForm = Komponen.judulPanel("Tambah Infrastruktur");
    private final ComboBox<String> pilihJenis = new ComboBox<>();
    private final TextField kolomNama = new TextField();
    private final TextField kolomLokasi = new TextField();
    private final TextField kolomLat = new TextField();
    private final TextField kolomLon = new TextField();
    private final Label labelEkstra = Komponen.labelField("");
    private final TextField kolomEkstra = new TextField();
    private final ComboBox<String> pilihKondisi = new ComboBox<>();
    private final PemilihFoto pemilihFoto = new PemilihFoto();
    private final Button tombolSimpan = new Button("Tambah Data");
    private final Button tombolBaru = new Button("Data Baru");
    private final Label pesan = new Label();

    /** Infrastruktur yang sedang diubah; null berarti form dalam mode tambah data. */
    private Infrastruktur sedangDiubah;

    /** @param controller controller yang dipakai halaman ini */
    public KelolaInfraView(DesaController controller) {
        super(controller);

        VBox panelTabel = buatPanelTabel();
        VBox panelForm = buatPanelForm();
        HBox isi = new HBox(14, panelTabel, panelForm);
        VBox.setVgrow(isi, Priority.ALWAYS);
        getChildren().add(isi);

        tabel.getSelectionModel().selectedItemProperty().addListener((o, lama, baru) -> {
            if (baru != null) {
                isiFormDari(baru);
            }
        });
        pilihJenis.valueProperty().addListener((o, lama, baru) -> aturFormUntukJenis(baru));
        modeTambah();
        segarkan();
    }

    @Override
    public void segarkan() {
        Infrastruktur terpilih = sedangDiubah;
        tabel.setItems(FXCollections.observableArrayList(controller.getDaftarInfrastruktur()));
        if (terpilih != null) {
            tabel.getSelectionModel().select(terpilih);
        }
    }

    // ---------- Susunan tampilan ----------

    private VBox buatPanelTabel() {
        tabel.getColumns().add(Komponen.<Infrastruktur>kolom("ID", 70, Infrastruktur::getId));
        tabel.getColumns().add(Komponen.<Infrastruktur>kolom("Jenis", 110, Infrastruktur::getJenis));
        tabel.getColumns().add(Komponen.<Infrastruktur>kolom("Nama", 200, Infrastruktur::getNama));
        tabel.getColumns().add(Komponen.<Infrastruktur>kolom("Lokasi", 160, Infrastruktur::getLokasi));
        tabel.getColumns().add(Komponen.<Infrastruktur>kolomBadge("Kondisi", 130, Komponen::badgeKondisi));
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabel.setPlaceholder(new Label("Belum ada data infrastruktur."));
        VBox.setVgrow(tabel, Priority.ALWAYS);

        Label petunjuk = new Label("Pilih baris untuk mengubah data, atau isi form di kanan untuk menambah data baru.");
        petunjuk.getStyleClass().add("hint");

        VBox panel = new VBox(8, Komponen.judulPanel("Data Infrastruktur"), petunjuk, tabel);
        HBox.setHgrow(panel, Priority.ALWAYS);
        return panel;
    }

    private VBox buatPanelForm() {
        pilihJenis.getItems().addAll(Infrastruktur.DAFTAR_JENIS);
        pilihJenis.setMaxWidth(Double.MAX_VALUE);
        pilihKondisi.setMaxWidth(Double.MAX_VALUE);
        kolomLat.setPromptText("-5.3702");
        kolomLon.setPromptText("105.2411");

        HBox koordinat = new HBox(8, kolomLat, kolomLon);
        HBox.setHgrow(kolomLat, Priority.ALWAYS);
        HBox.setHgrow(kolomLon, Priority.ALWAYS);

        tombolSimpan.getStyleClass().add("btn-primary");
        tombolSimpan.setOnAction(e -> simpan());
        tombolBaru.setOnAction(e -> {
            tabel.getSelectionModel().clearSelection();
            modeTambah();
        });
        HBox tombol = new HBox(8, tombolSimpan, tombolBaru);
        VBox.setMargin(tombol, new Insets(10, 0, 0, 0));

        Komponen.setPesan(pesan, "", false);
        pesan.setWrapText(true);

        VBox form = new VBox(6, judulForm,
                Komponen.labelField("Jenis"), pilihJenis,
                Komponen.labelField("Nama"), kolomNama,
                Komponen.labelField("Lokasi"), kolomLokasi,
                Komponen.labelField("Latitude dan longitude"), koordinat,
                labelEkstra, kolomEkstra,
                Komponen.labelField("Kondisi"), pilihKondisi,
                Komponen.labelField("Foto (opsional)"), pemilihFoto,
                tombol, pesan);
        form.getStyleClass().add("panel");
        form.setPrefWidth(340);
        form.setMinWidth(340);
        form.setMaxWidth(340);
        return form;
    }

    // ---------- Mode form ----------

    private void modeTambah() {
        sedangDiubah = null;
        Komponen.setPesan(pesan, "", false);
        judulForm.setText("Tambah Infrastruktur");
        tombolSimpan.setText("Tambah Data");
        pilihJenis.setDisable(false);
        kolomEkstra.setDisable(false);
        kolomNama.clear();
        kolomLokasi.clear();
        kolomLat.clear();
        kolomLon.clear();
        kolomEkstra.clear();
        pemilihFoto.setNama("");
        pilihJenis.setValue(Infrastruktur.DAFTAR_JENIS.get(0));
        aturFormUntukJenis(pilihJenis.getValue());
    }

    private void isiFormDari(Infrastruktur inf) {
        sedangDiubah = inf;
        judulForm.setText("Ubah " + inf.getId());
        tombolSimpan.setText("Simpan Perubahan");
        Komponen.setPesan(pesan, "", false);

        pilihJenis.setValue(inf.getJenis());
        pilihJenis.setDisable(true);
        kolomNama.setText(inf.getNama());
        kolomLokasi.setText(inf.getLokasi());
        kolomLat.setText(String.valueOf(inf.getLatitude()));
        kolomLon.setText(String.valueOf(inf.getLongitude()));
        // Isian khusus jenis hanya ditampilkan, tidak diubah lewat form ini
        kolomEkstra.setText(inf.getEkstra());
        kolomEkstra.setDisable(true);
        pilihKondisi.setValue(inf.getKondisi());
        pemilihFoto.setNama(inf.getFoto());
    }

    /** Menyesuaikan label isian khusus dan pilihan kondisi dengan jenis yang dipilih. */
    private void aturFormUntukJenis(String jenis) {
        if (jenis == null) {
            return;
        }
        labelEkstra.setText(LABEL_EKSTRA.get(jenis));
        pilihKondisi.setItems(FXCollections.observableArrayList(controller.getOpsiKondisi(jenis)));
        pilihKondisi.getSelectionModel().selectFirst();
    }

    // ---------- Aksi ----------

    private void simpan() {
        try {
            if (sedangDiubah == null) {
                Infrastruktur baru = controller.tambahInfrastruktur(pilihJenis.getValue(),
                        kolomNama.getText(), kolomLokasi.getText(), kolomLat.getText(), kolomLon.getText(),
                        pilihKondisi.getValue(), kolomEkstra.getText(), pemilihFoto.getNama());
                segarkan();
                modeTambah();
                Komponen.setPesan(pesan, "Data ditambahkan dengan ID " + baru.getId() + ".", true);
            } else {
                controller.ubahInfrastruktur(sedangDiubah, kolomNama.getText(), kolomLokasi.getText(),
                        kolomLat.getText(), kolomLon.getText(), pilihKondisi.getValue(), pemilihFoto.getNama());
                tabel.refresh();
                Komponen.setPesan(pesan, "Perubahan tersimpan.", true);
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            Komponen.setPesan(pesan, e.getMessage(), false);
        }
    }
}
