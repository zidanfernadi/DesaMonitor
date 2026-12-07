package com.mycompany.desamonitor.view;

import com.mycompany.desamonitor.model.DapatDitampilkan;
import com.mycompany.desamonitor.model.Infrastruktur;
import com.mycompany.desamonitor.model.Laporan;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;

import java.util.Map;
import java.util.function.Function;

/**
 * Kumpulan komponen bantu tampilan JavaFX yang dipakai bersama oleh halaman-halaman View.
 *
 * Penerapan Materi Praktikum:
 * - Pertemuan 4: Method static pada kelas utilitas
 * - Pertemuan 7: Method Overloading (gridDetail untuk Map dan DapatDitampilkan)
 * - Pertemuan 12 & 13: Controls (Label), Layout (GridPane), dan Dialog Alert
 */
public class Komponen {

    /** Lokasi file CSS untuk styling tampilan aplikasi. */
    public static final String CSS =
            Komponen.class.getResource("/css/desamonitor.css").toExternalForm();

    private Komponen() {
        // Kelas utilitas, tidak perlu dibuat objeknya
    }

    /**
     * Pertemuan 13 (Alert / Dialog JavaFX):
     * Helper method untuk menampilkan pop-up pesan (Information, Warning, Error).
     *
     * @param tipe  jenis alert (INFORMATION, WARNING, ERROR)
     * @param judul judul jendela dialog
     * @param pesan isi pesan yang ditampilkan
     */
    public static void tampilkanAlert(AlertType tipe, String judul, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    /** Membuat label kecil untuk nama kolom input pada form. */
    public static Label labelField(String teks) {
        Label label = new Label(teks);
        label.getStyleClass().add("field-label");
        return label;
    }

    /** Membuat label judul panel. */
    public static Label judulPanel(String teks) {
        Label label = new Label(teks);
        label.getStyleClass().add("panel-title");
        return label;
    }

    /**
     * Menampilkan atau menyembunyikan teks pesan status di bawah form.
     *
     * @param label  komponen Label target
     * @param teks   isi pesan (kosong untuk menyembunyikan)
     * @param sukses true untuk pesan berhasil (hijau), false untuk error (merah)
     */
    public static void setPesan(Label label, String teks, boolean sukses) {
        label.getStyleClass().removeAll("pesan-error", "pesan-sukses");
        if (sukses) {
            label.getStyleClass().add("pesan-sukses");
        } else {
            label.getStyleClass().add("pesan-error");
        }
        label.setText(teks);
        label.setVisible(!teks.isEmpty());
        label.setManaged(!teks.isEmpty());
    }

    /** Membuat badge berwarna sesuai tingkat kondisi infrastruktur. */
    public static Label badgeKondisi(Infrastruktur inf) {
        Label badge = new Label(inf.getKondisi());
        badge.getStyleClass().addAll("badge", "tingkat-" + inf.getTingkatKondisi());
        return badge;
    }

    /**
     * Pertemuan 2 (Control Flow - switch):
     * Membuat badge berwarna sesuai status laporan masyarakat.
     */
    public static Label badgeStatus(Laporan laporan) {
        String kelas;
        switch (laporan.getStatus()) {
            case Laporan.DITANGANI:
                kelas = "status-ditangani";
                break;
            case Laporan.SELESAI:
                kelas = "status-selesai";
                break;
            case Laporan.DITOLAK:
                kelas = "status-ditolak";
                break;
            default:
                kelas = "status-menunggu";
                break;
        }
        Label badge = new Label(laporan.getStatus());
        badge.getStyleClass().addAll("badge", kelas);
        return badge;
    }

    /** Membuat kolom TableView berisi teks dari setiap baris data. */
    public static <T> TableColumn<T, String> kolom(String judul, double lebar, Function<T, String> isi) {
        TableColumn<T, String> kolom = new TableColumn<>(judul);
        kolom.setPrefWidth(lebar);
        kolom.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(isi.apply(data.getValue())));
        return kolom;
    }

    /** Membuat kolom TableView berisi komponen badge Label berwarna. */
    public static <T> TableColumn<T, T> kolomBadge(String judul, double lebar, Function<T, Label> pembuat) {
        TableColumn<T, T> kolom = new TableColumn<>(judul);
        kolom.setPrefWidth(lebar);
        kolom.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue()));
        kolom.setCellFactory(k -> new TableCell<T, T>() {
            @Override
            protected void updateItem(T item, boolean kosong) {
                super.updateItem(item, kosong);
                if (kosong || item == null) {
                    setGraphic(null);
                } else {
                    setGraphic(pembuat.apply(item));
                }
            }
        });
        return kolom;
    }

    /**
     * Pertemuan 7 (Method Overloading) & Pertemuan 9 (Interface Polymorphism):
     * Menyusun GridPane detail langsung dari objek apa pun yang mengimplementasikan DapatDitampilkan.
     */
    public static GridPane gridDetail(DapatDitampilkan item) {
        return gridDetail(item.getDetail());
    }

    /**
     * Pertemuan 12 (GridPane Layout):
     * Menyusun pasangan label dan nilai ke dalam tata letak dua kolom.
     */
    public static GridPane gridDetail(Map<String, String> data) {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(8);
        grid.setPadding(new Insets(4, 0, 0, 0));

        ColumnConstraints kolomLabel = new ColumnConstraints(90);
        ColumnConstraints kolomNilai = new ColumnConstraints();
        kolomNilai.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(kolomLabel, kolomNilai);

        int baris = 0;
        for (Map.Entry<String, String> entry : data.entrySet()) {
            Label nilai = new Label(entry.getValue());
            nilai.setWrapText(true);
            grid.add(labelField(entry.getKey()), 0, baris);
            grid.add(nilai, 1, baris);
            baris++;
        }
        return grid;
    }
}
