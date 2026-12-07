package com.mycompany.desamonitor.view;

import com.mycompany.desamonitor.controller.DesaController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.application.Application;

import java.util.ArrayList;

/**
 * Jendela utama aplikasi JavaFX (View utama dalam arsitektur MVC).
 *
 * Penerapan Materi Praktikum:
 * - Pertemuan 12: Pewarisan Application, Stage, Scene, Layout (BorderPane, HBox, VBox, GridPane),
 *   Controls (Label, TextField, PasswordField, Button), dan Event Handling (setOnAction)
 * - Pertemuan 13: Form Login dengan validasi input dan Alert dialog
 * - Pertemuan 14: Pola MVC (semua aksi diteruskan ke DesaController)
 */
public class DesaMonitorApp extends Application {

    private static final double LEBAR_JENDELA = 1180;
    private static final double TINGGI_JENDELA = 760;

    private final DesaController controller = new DesaController();
    private final TabPane tab = new TabPane();
    private final Label labelAdmin = new Label();
    private final Button tombolMasuk = new Button();
    private final ArrayList<Tab> tabAdmin = new ArrayList<>();

    @Override
    public void start(Stage stage) {
        // 1. Menyiapkan tab halaman untuk masyarakat umum
        tab.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tab.getTabs().addAll(
                buatTab("Peta dan Data", new PetaView(controller)),
                buatTab("Kirim Laporan", new LaporanFormView(controller)),
                buatTab("Cek Laporan", new CekLaporanView(controller)));

        // Setiap kali pengguna berpindah tab, data di halaman tersebut dimuat ulang
        tab.getSelectionModel().selectedItemProperty().addListener((o, lama, baru) -> {
            if (baru != null && baru.getContent() instanceof Halaman) {
                Halaman halaman = (Halaman) baru.getContent();
                halaman.segarkan();
            }
        });

        // 2. Event handling tombol Masuk/Keluar Admin
        tombolMasuk.getStyleClass().add("header-button");
        tombolMasuk.setOnAction(e -> {
            if (controller.isAdminLogin()) {
                keluarAdmin();
            } else {
                tampilkanLogin(stage);
            }
        });
        labelAdmin.getStyleClass().add("header-user");
        perbaruiHeader();

        // 3. Menyusun layout utama menggunakan BorderPane
        BorderPane root = new BorderPane();
        root.setTop(buatHeader());
        root.setCenter(tab);

        // 4. Memasang Scene ke Stage utama dan menampilkannya
        Scene scene = new Scene(root, LEBAR_JENDELA, TINGGI_JENDELA);
        scene.getStylesheets().add(Komponen.CSS);
        stage.setTitle("DesaMonitor");
        stage.setMinWidth(1000);
        stage.setMinHeight(660);
        stage.setScene(scene);
        stage.show();
    }

    /** Membuat bagian header atas berisi judul aplikasi dan tombol login admin. */
    private HBox buatHeader() {
        Label judul = new Label("DesaMonitor");
        judul.getStyleClass().add("app-title");
        Label subjudul = new Label("Pantau dan laporkan kondisi infrastruktur desa");
        subjudul.getStyleClass().add("app-subtitle");

        Region pengisi = new Region();
        HBox.setHgrow(pengisi, Priority.ALWAYS);

        HBox header = new HBox(12, new VBox(2, judul, subjudul), pengisi, labelAdmin, tombolMasuk);
        header.getStyleClass().add("header");
        header.setAlignment(Pos.CENTER_LEFT);
        return header;
    }

    private Tab buatTab(String judul, Halaman halaman) {
        Tab baru = new Tab(judul, halaman);
        baru.setClosable(false);
        return baru;
    }

    /** Memperbarui teks tombol dan label nama admin sesuai status login. */
    private void perbaruiHeader() {
        if (controller.isAdminLogin()) {
            labelAdmin.setText("Masuk sebagai " + controller.getAdminAktif());
            tombolMasuk.setText("Keluar");
        } else {
            labelAdmin.setText("");
            tombolMasuk.setText("Masuk Admin");
        }
    }

    // ---------- Form Login Admin (Pertemuan 12 & 13: Stage, GridPane, Validasi, Alert) ----------

    /**
     * Membuka jendela modal login admin dengan batas maksimal percobaan login.
     */
    private void tampilkanLogin(Stage owner) {
        Stage jendelaLogin = new Stage();
        jendelaLogin.initOwner(owner);
        jendelaLogin.initModality(Modality.APPLICATION_MODAL);
        jendelaLogin.setTitle("Masuk Admin");
        jendelaLogin.setResizable(false);

        Label lblJudul = Komponen.judulPanel("Login Admin / Petugas");
        TextField kolomUser = new TextField();
        kolomUser.setPromptText("Username");
        PasswordField kolomSandi = new PasswordField();
        kolomSandi.setPromptText("Password");

        Label pesan = new Label();
        Komponen.setPesan(pesan, "", false);

        Button btnMasuk = new Button("Masuk");
        btnMasuk.getStyleClass().add("btn-primary");
        Button btnBatal = new Button("Batal");

        // Tata letak form menggunakan GridPane (Pertemuan 13)
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        grid.add(lblJudul, 0, 0, 2, 1);
        grid.add(Komponen.labelField("Username"), 0, 1);
        grid.add(kolomUser, 1, 1);
        grid.add(Komponen.labelField("Password"), 0, 2);
        grid.add(kolomSandi, 1, 2);
        grid.add(pesan, 0, 3, 2, 1);
        grid.add(new HBox(8, btnMasuk, btnBatal), 1, 4);

        final int[] percobaan = {0};

        // Event handling tombol Masuk (Pertemuan 13)
        btnMasuk.setOnAction(e -> {
            String user = kolomUser.getText().trim();
            String sandi = kolomSandi.getText();

            // Validasi input kosong
            if (user.isEmpty() || sandi.isEmpty()) {
                Komponen.setPesan(pesan, "Username dan password wajib diisi!", false);
                return;
            }

            if (controller.login(user, sandi)) {
                jendelaLogin.close();
                tampilkanModeAdmin();
                Komponen.tampilkanAlert(AlertType.INFORMATION, "Login Berhasil",
                        "Selamat datang, " + controller.getAdminAktif() + "!");
            } else {
                percobaan[0]++;
                int sisa = DesaController.MAKS_PERCOBAAN_LOGIN - percobaan[0];
                if (sisa > 0) {
                    Komponen.setPesan(pesan, "Username atau password salah. Sisa percobaan: " + sisa, false);
                } else {
                    Komponen.setPesan(pesan, "Login gagal " + DesaController.MAKS_PERCOBAAN_LOGIN
                            + " kali. Silakan tutup dan coba lagi.", false);
                    btnMasuk.setDisable(true);
                }
            }
        });

        btnBatal.setOnAction(e -> jendelaLogin.close());

        Scene sceneLogin = new Scene(grid, 360, 230);
        sceneLogin.getStylesheets().add(Komponen.CSS);
        jendelaLogin.setScene(sceneLogin);
        jendelaLogin.showAndWait();
    }

    /** Menambahkan tab khusus admin setelah login berhasil. */
    private void tampilkanModeAdmin() {
        tabAdmin.clear();
        tabAdmin.add(buatTab("Dashboard", new DashboardView(controller)));
        tabAdmin.add(buatTab("Kelola Infrastruktur", new KelolaInfraView(controller)));
        tabAdmin.add(buatTab("Kelola Laporan", new KelolaLaporanView(controller)));

        tab.getTabs().addAll(tabAdmin);
        tab.getSelectionModel().select(tabAdmin.get(0));
        perbaruiHeader();
    }

    /** Menghapus tab admin dan mengakhiri sesi saat admin keluar. */
    private void keluarAdmin() {
        controller.logout();
        tab.getTabs().removeAll(tabAdmin);
        tabAdmin.clear();
        tab.getSelectionModel().selectFirst();
        perbaruiHeader();
    }
}
