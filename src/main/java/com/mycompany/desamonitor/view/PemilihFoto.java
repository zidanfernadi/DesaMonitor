package com.mycompany.desamonitor.view;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;

import java.io.File;

/**
 * Isian foto: tombol untuk memilih file gambar. Yang disimpan hanya nama file-nya.
 */
public class PemilihFoto extends HBox {

    private static final String BELUM_ADA = "Belum ada foto";

    private final Label labelNama = new Label(BELUM_ADA);
    private String nama = "";

    /** Membuat isian foto kosong. */
    public PemilihFoto() {
        super(8);
        setAlignment(Pos.CENTER_LEFT);

        Button tombolPilih = new Button("Pilih foto...");
        tombolPilih.setOnAction(e -> pilihFile());
        Button tombolHapus = new Button("Hapus");
        tombolHapus.setOnAction(e -> setNama(""));

        labelNama.getStyleClass().add("hint");
        getChildren().addAll(tombolPilih, tombolHapus, labelNama);
    }

    private void pilihFile() {
        FileChooser pemilih = new FileChooser();
        pemilih.setTitle("Pilih foto");
        pemilih.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Gambar", "*.jpg", "*.jpeg", "*.png"));
        File file = pemilih.showOpenDialog(getScene().getWindow());
        if (file != null) {
            setNama(file.getName());
        }
    }

    /** @return nama file yang dipilih, kosong jika tidak ada */
    public String getNama() {
        return nama;
    }

    /** @param nama nama file; kosong atau "-" berarti tanpa foto */
    public void setNama(String nama) {
        this.nama = (nama == null || nama.equals("-")) ? "" : nama;
        labelNama.setText(this.nama.isEmpty() ? BELUM_ADA : this.nama);
    }
}
