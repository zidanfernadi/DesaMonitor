package com.mycompany.desamonitor.view;

import com.mycompany.desamonitor.controller.DesaController;
import com.mycompany.desamonitor.model.Infrastruktur;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Group;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.paint.Color;

import java.util.ArrayList;

/**
 * Halaman untuk masyarakat dan admin: peta sebaran titik infrastruktur,
 * tabel data, dan panel detail.
 *
 * Penerapan Materi Praktikum:
 * - Pertemuan 2 & 10: Perulangan for-each dan ArrayList untuk memfilter data
 * - Pertemuan 7 (Polymorphism): Memanggil getSimbol(), getTingkatKondisi(), dan getDetail()
 *   secara polimorfik pada setiap objek turunan Infrastruktur
 * - Pertemuan 12 & 14: Layout JavaFX (HBox, VBox, Pane) dan View dalam pola MVC
 */
public class PetaView extends Halaman {

    private static final String SEMUA_JENIS = "Semua jenis";
    private static final double TINGGI_PETA = 250;
    private static final double MARGIN_PETA = 36;
    private static final double RADIUS_TITIK = 12;
    private static final int JUMLAH_GARIS_BANTU = 4;

    private final ArrayList<Infrastruktur> semuaData = new ArrayList<>();
    private final ObservableList<Infrastruktur> dataTampil = FXCollections.observableArrayList();
    private final TableView<Infrastruktur> tabel = new TableView<>(dataTampil);
    private final Pane peta = new Pane();
    private final ComboBox<String> filterJenis = new ComboBox<>();
    private final TextField kolomCari = new TextField();
    private final Label jumlah = new Label();
    private final VBox isiDetail = new VBox(10);

    /** @param controller controller yang dipakai halaman ini */
    public PetaView(DesaController controller) {
        super(controller);

        HBox isi = new HBox(14, buatPanelKiri(), buatPanelDetail());
        VBox.setVgrow(isi, Priority.ALWAYS);
        getChildren().addAll(buatToolbar(), isi);

        tabel.getSelectionModel().selectedItemProperty().addListener((o, lama, baru) -> {
            tampilkanDetail(baru);
            gambarPeta();
        });
        segarkan();
    }

    @Override
    public void segarkan() {
        Infrastruktur terpilih = tabel.getSelectionModel().getSelectedItem();
        semuaData.clear();
        semuaData.addAll(controller.getDaftarInfrastruktur());
        terapkanFilter();
        if (terpilih != null && dataTampil.contains(terpilih)) {
            tabel.getSelectionModel().select(terpilih);
        }
    }

    // ---------- Susunan tampilan ----------

    private HBox buatToolbar() {
        filterJenis.getItems().add(SEMUA_JENIS);
        filterJenis.getItems().addAll(Infrastruktur.DAFTAR_JENIS);
        filterJenis.setValue(SEMUA_JENIS);
        filterJenis.valueProperty().addListener((o, a, b) -> terapkanFilter());

        kolomCari.setPromptText("Cari nama atau lokasi...");
        kolomCari.setPrefWidth(260);
        kolomCari.textProperty().addListener((o, a, b) -> terapkanFilter());

        jumlah.getStyleClass().add("hint");
        Region pengisi = new Region();
        HBox.setHgrow(pengisi, Priority.ALWAYS);

        HBox toolbar = new HBox(10, filterJenis, kolomCari, pengisi, jumlah);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        return toolbar;
    }

    private VBox buatPanelKiri() {
        peta.getStyleClass().add("peta");
        peta.setPrefHeight(TINGGI_PETA);
        peta.setMinHeight(TINGGI_PETA);
        peta.setMaxHeight(TINGGI_PETA);
        Rectangle potong = new Rectangle();
        potong.widthProperty().bind(peta.widthProperty());
        potong.heightProperty().bind(peta.heightProperty());
        peta.setClip(potong);
        peta.widthProperty().addListener((o, a, b) -> gambarPeta());
        peta.heightProperty().addListener((o, a, b) -> gambarPeta());

        Label legendaJenis = new Label("J = Jalan    L = Lampu Jalan    B = Jembatan    D = Drainase    F = Fasilitas Umum");
        legendaJenis.getStyleClass().add("hint");
        HBox legendaWarna = new HBox(16,
                itemLegenda("tingkat-0", "Baik"),
                itemLegenda("tingkat-1", "Perlu perhatian"),
                itemLegenda("tingkat-2", "Bermasalah"));
        legendaWarna.setAlignment(Pos.CENTER_LEFT);

        tabel.getColumns().add(Komponen.<Infrastruktur>kolom("ID", 70, Infrastruktur::getId));
        tabel.getColumns().add(Komponen.<Infrastruktur>kolom("Jenis", 110, Infrastruktur::getJenis));
        tabel.getColumns().add(Komponen.<Infrastruktur>kolom("Nama", 200, Infrastruktur::getNama));
        tabel.getColumns().add(Komponen.<Infrastruktur>kolom("Lokasi", 170, Infrastruktur::getLokasi));
        tabel.getColumns().add(Komponen.<Infrastruktur>kolomBadge("Kondisi", 130, Komponen::badgeKondisi));
        tabel.setPlaceholder(new Label("Tidak ada data yang cocok."));
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(tabel, Priority.ALWAYS);

        VBox panel = new VBox(8, Komponen.judulPanel("Peta Sebaran Infrastruktur"), peta,
                legendaWarna, legendaJenis, tabel);
        HBox.setHgrow(panel, Priority.ALWAYS);
        return panel;
    }

    private VBox buatPanelDetail() {
        isiDetail.setFillWidth(true);
        VBox panel = new VBox(10, Komponen.judulPanel("Detail Infrastruktur"), isiDetail);
        panel.getStyleClass().add("panel");
        panel.setPrefWidth(300);
        panel.setMinWidth(300);
        panel.setMaxWidth(300);
        tampilkanDetail(null);
        return panel;
    }

    private HBox itemLegenda(String kelasTingkat, String teks) {
        Circle titik = new Circle(6);
        titik.getStyleClass().addAll("titik", kelasTingkat);
        Label label = new Label(teks);
        label.getStyleClass().add("hint");
        HBox kotak = new HBox(6, titik, label);
        kotak.setAlignment(Pos.CENTER_LEFT);
        return kotak;
    }

    // ---------- Filter dan detail ----------

    /**
     * Pertemuan 2 (Control Flow: for-each & if):
     * Menyaring data infrastruktur berdasarkan jenis dan kata kunci pencarian.
     */
    private void terapkanFilter() {
        String jenis = filterJenis.getValue();
        String kata = (kolomCari.getText() == null) ? "" : kolomCari.getText().trim().toLowerCase();

        dataTampil.clear();
        for (Infrastruktur inf : semuaData) {
            if (cocokJenis(inf, jenis) && cocokKata(inf, kata)) {
                dataTampil.add(inf);
            }
        }
        jumlah.setText(dataTampil.size() + " dari " + semuaData.size() + " titik");
        gambarPeta();
    }

    private boolean cocokJenis(Infrastruktur inf, String jenis) {
        return jenis == null || jenis.equals(SEMUA_JENIS) || inf.getJenis().equals(jenis);
    }

    private boolean cocokKata(Infrastruktur inf, String kata) {
        return kata.isEmpty()
                || inf.getNama().toLowerCase().contains(kata)
                || inf.getLokasi().toLowerCase().contains(kata);
    }

    private void tampilkanDetail(Infrastruktur inf) {
        isiDetail.getChildren().clear();
        if (inf == null) {
            Label petunjuk = new Label("Klik titik pada peta atau baris pada tabel untuk melihat detailnya.");
            petunjuk.setWrapText(true);
            petunjuk.getStyleClass().add("hint");
            isiDetail.getChildren().add(petunjuk);
            return;
        }
        isiDetail.getChildren().addAll(Komponen.badgeKondisi(inf), Komponen.gridDetail(inf));
    }

    // ---------- Menggambar peta ----------

    private void gambarPeta() {
        peta.getChildren().clear();
        double lebar = peta.getWidth();
        double tinggi = peta.getHeight();
        if (lebar < 2 * MARGIN_PETA || tinggi < 2 * MARGIN_PETA) {
            return;
        }
        gambarGarisBantu(lebar, tinggi);
        if (semuaData.isEmpty()) {
            return;
        }

        // Batas koordinat dihitung dari semua data agar posisi titik tidak bergeser saat difilter
        double minLat = semuaData.get(0).getLatitude();
        double maxLat = minLat;
        double minLon = semuaData.get(0).getLongitude();
        double maxLon = minLon;
        for (Infrastruktur inf : semuaData) {
            minLat = Math.min(minLat, inf.getLatitude());
            maxLat = Math.max(maxLat, inf.getLatitude());
            minLon = Math.min(minLon, inf.getLongitude());
            maxLon = Math.max(maxLon, inf.getLongitude());
        }

        Infrastruktur terpilih = tabel.getSelectionModel().getSelectedItem();
        for (Infrastruktur inf : dataTampil) {
            if (inf != terpilih) {
                tambahTitik(inf, minLat, maxLat, minLon, maxLon, lebar, tinggi, false);
            }
        }
        // Titik terpilih digambar terakhir agar berada paling atas
        if (terpilih != null && dataTampil.contains(terpilih)) {
            tambahTitik(terpilih, minLat, maxLat, minLon, maxLon, lebar, tinggi, true);
        }
    }

    private void gambarGarisBantu(double lebar, double tinggi) {
        for (int i = 0; i <= JUMLAH_GARIS_BANTU; i++) {
            double x = MARGIN_PETA + i * (lebar - 2 * MARGIN_PETA) / JUMLAH_GARIS_BANTU;
            double y = MARGIN_PETA + i * (tinggi - 2 * MARGIN_PETA) / JUMLAH_GARIS_BANTU;
            Line tegak = new Line(x, MARGIN_PETA, x, tinggi - MARGIN_PETA);
            Line datar = new Line(MARGIN_PETA, y, lebar - MARGIN_PETA, y);
            tegak.getStyleClass().add("garis-peta");
            datar.getStyleClass().add("garis-peta");
            peta.getChildren().addAll(tegak, datar);
        }
        Text utara = new Text(lebar - 60, 20, "Utara ↑");
        utara.getStyleClass().add("teks-peta");
        peta.getChildren().add(utara);
    }

    private void tambahTitik(Infrastruktur inf, double minLat, double maxLat,
                             double minLon, double maxLon,
                             double lebar, double tinggi, boolean terpilih) {
        double x = skala(inf.getLongitude(), minLon, maxLon, MARGIN_PETA, lebar - MARGIN_PETA);
        // Latitude besar berarti lebih ke utara, jadi digambar di bagian atas
        double y = skala(inf.getLatitude(), maxLat, minLat, MARGIN_PETA, tinggi - MARGIN_PETA);

        Circle lingkaran = new Circle(x, y, terpilih ? RADIUS_TITIK + 3 : RADIUS_TITIK);
        lingkaran.getStyleClass().addAll("titik", "tingkat-" + inf.getTingkatKondisi());
        if (terpilih) {
            lingkaran.getStyleClass().add("terpilih");
        }

        Text huruf = new Text(String.valueOf(inf.getSimbol()));
        huruf.setFont(Font.font("System", FontWeight.BOLD, 12));
        huruf.setFill(Color.WHITE);
        huruf.setX(x - huruf.getLayoutBounds().getWidth() / 2);
        huruf.setY(y + 4);
        huruf.setMouseTransparent(true);

        Group titik = new Group(lingkaran, huruf);
        titik.setCursor(Cursor.HAND);
        Tooltip.install(titik, new Tooltip(inf.getNama() + " (" + inf.getKondisi() + ")"));
        titik.setOnMouseClicked(e -> {
            tabel.getSelectionModel().select(inf);
            tabel.scrollTo(inf);
        });
        peta.getChildren().add(titik);
    }

    /** Memetakan nilai dari rentang [awal, akhir] ke rentang piksel [keMin, keMax]. */
    private double skala(double nilai, double awal, double akhir, double keMin, double keMax) {
        if (akhir == awal) {
            return (keMin + keMax) / 2;
        }
        return keMin + (nilai - awal) / (akhir - awal) * (keMax - keMin);
    }
}
