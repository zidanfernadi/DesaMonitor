package com.mycompany.desamonitor.view;

import com.mycompany.desamonitor.controller.DesaController;
import com.mycompany.desamonitor.model.Infrastruktur;
import com.mycompany.desamonitor.model.Laporan;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

/**
 * Halaman masyarakat untuk mengirim laporan kerusakan infrastruktur.
 *
 * Penerapan Materi Praktikum:
 * - Pertemuan 10 (Exception Handling): try-catch untuk menangkap error validasi input
 * - Pertemuan 13: Form Input (TextField, ComboBox, TextArea) dan Event Handling
 * - Pertemuan 14 (MVC): Data form dikirim ke DesaController untuk diproses Model
 */
public class LaporanFormView extends Halaman {

    private final TextField kolomNama = new TextField();
    private final ComboBox<String> pilihJenis = new ComboBox<>();
    private final TextField kolomLokasi = new TextField();
    private final TextArea kolomDeskripsi = new TextArea();
    private final PemilihFoto pemilihFoto = new PemilihFoto();
    private final Label pesan = new Label();

    /** @param controller controller yang dipakai halaman ini */
    public LaporanFormView(DesaController controller) {
        super(controller);

        pilihJenis.getItems().addAll(Infrastruktur.DAFTAR_JENIS);
        pilihJenis.setPromptText("Pilih jenis infrastruktur");
        pilihJenis.setMaxWidth(Double.MAX_VALUE);
        kolomNama.setPromptText("Nama lengkap Anda");
        kolomLokasi.setPromptText("Contoh: Simpang Tiga Dusun II");
        kolomDeskripsi.setPromptText("Ceritakan apa yang rusak dan sudah berapa lama");
        kolomDeskripsi.setPrefRowCount(5);
        kolomDeskripsi.setWrapText(true);

        Button tombolKirim = new Button("Kirim Laporan");
        tombolKirim.getStyleClass().add("btn-primary");
        tombolKirim.setOnAction(e -> kirim());
        Komponen.setPesan(pesan, "", true);
        pesan.setWrapText(true);

        VBox form = new VBox(6,
                Komponen.judulPanel("Formulir Laporan Kerusakan"),
                Komponen.labelField("Nama pelapor"), kolomNama,
                Komponen.labelField("Jenis infrastruktur"), pilihJenis,
                Komponen.labelField("Lokasi kejadian"), kolomLokasi,
                Komponen.labelField("Deskripsi masalah"), kolomDeskripsi,
                Komponen.labelField("Foto (opsional)"), pemilihFoto,
                tombolKirim, pesan);
        form.getStyleClass().add("panel");
        form.setMaxWidth(560);
        form.setSpacing(6);
        VBox.setMargin(tombolKirim, new javafx.geometry.Insets(10, 0, 0, 0));

        Label petunjuk = new Label("Laporan Anda akan diperiksa petugas desa. "
                + "Simpan kode laporan yang muncul setelah mengirim untuk mengecek statusnya.");
        petunjuk.getStyleClass().add("hint");
        petunjuk.setWrapText(true);
        petunjuk.setMaxWidth(560);

        getChildren().addAll(form, petunjuk);
    }

    @Override
    public void segarkan() {
        // Form tidak menampilkan data dari controller, jadi tidak ada yang perlu dimuat ulang
    }

    private void kirim() {
        try {
            Laporan laporan = controller.kirimLaporan(kolomNama.getText(), pilihJenis.getValue(),
                    kolomLokasi.getText(), kolomDeskripsi.getText(), pemilihFoto.getNama());
            kosongkanForm();
            Komponen.setPesan(pesan, "Laporan terkirim. Kode laporan Anda: " + laporan.getKode()
                    + " (simpan untuk cek status).", true);
        } catch (IllegalArgumentException e) {
            Komponen.setPesan(pesan, e.getMessage(), false);
        }
    }

    private void kosongkanForm() {
        kolomNama.clear();
        pilihJenis.setValue(null);
        kolomLokasi.clear();
        kolomDeskripsi.clear();
        pemilihFoto.setNama("");
    }
}
