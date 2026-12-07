package com.mycompany.desamonitor.controller;

import com.mycompany.desamonitor.model.Infrastruktur;
import com.mycompany.desamonitor.model.Laporan;
import com.mycompany.desamonitor.model.SistemDesa;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pengujian logika controller: login, data infrastruktur, dan alur laporan. */
public class DesaControllerTest {

    private DesaController controller;

    @BeforeEach
    void siapkanController() {
        // Sistem kosong supaya hasil tes tidak bergantung pada data contoh
        controller = new DesaController(new SistemDesa(false));
    }

    private void loginSebagaiAdmin() {
        assertTrue(controller.login("admin", "admin123"));
    }

    // ---------- Login ----------

    @Test
    void testLoginBerhasilDenganAkunBenar() {
        boolean hasil = controller.login("petugas", "petugas123");

        assertTrue(hasil);
        assertTrue(controller.isAdminLogin());
        assertEquals("petugas", controller.getAdminAktif());
    }

    @Test
    void testLoginGagalDenganPasswordSalah() {
        boolean hasil = controller.login("admin", "salah");

        assertFalse(hasil);
        assertFalse(controller.isAdminLogin());
    }

    @Test
    void testLoginDenganInputNullTidakCrash() {
        assertFalse(controller.login(null, null));
    }

    @Test
    void testLogoutMenghapusSesi() {
        loginSebagaiAdmin();

        controller.logout();

        assertFalse(controller.isAdminLogin());
    }

    // ---------- Infrastruktur ----------

    @Test
    void testTambahInfrastrukturBerhasilDanIdBerurutan() {
        loginSebagaiAdmin();

        Infrastruktur pertama = controller.tambahInfrastruktur("Jalan", "Jalan Mawar", "Dusun I",
                "-5.37", "105,24", "Sudah diaspal", "500", "");
        Infrastruktur kedua = controller.tambahInfrastruktur("Lampu Jalan", "Lampu Pasar", "Pasar",
                "-5.38", "105.25", "Berfungsi", "3", "lampu.jpg");

        assertEquals("INF-001", pertama.getId());
        assertEquals("INF-002", kedua.getId());
        assertEquals(105.24, pertama.getLongitude(), 0.0001);
        assertEquals("lampu.jpg", kedua.getFoto());
        assertEquals(2, controller.getDaftarInfrastruktur().size());
    }

    @Test
    void testTambahInfrastrukturSemuaJenis() {
        loginSebagaiAdmin();
        String[][] data = {
            {"Jembatan", "Baik", "Beton"},
            {"Drainase", "Lancar", "120"},
            {"Fasilitas Umum", "Baik", "Balai desa"}
        };

        for (String[] baris : data) {
            Infrastruktur inf = controller.tambahInfrastruktur(baris[0], "Contoh " + baris[0], "Dusun I",
                    "-5.37", "105.24", baris[1], baris[2], "");
            assertEquals(baris[0], inf.getJenis());
        }
    }

    @Test
    void testTambahInfrastrukturTanpaLoginDitolak() {
        assertThrows(IllegalStateException.class, () -> controller.tambahInfrastruktur(
                "Jalan", "Jalan", "Dusun I", "-5.37", "105.24", "Rusak", "100", ""));
    }

    @Test
    void testTambahInfrastrukturDenganIsianTidakValidMelemparException() {
        loginSebagaiAdmin();

        // Latitude bukan angka
        assertThrows(IllegalArgumentException.class, () -> controller.tambahInfrastruktur(
                "Jalan", "Jalan", "Dusun I", "abc", "105.24", "Rusak", "100", ""));
        // Panjang jalan negatif
        assertThrows(IllegalArgumentException.class, () -> controller.tambahInfrastruktur(
                "Jalan", "Jalan", "Dusun I", "-5.37", "105.24", "Rusak", "-5", ""));
        // Kondisi belum dipilih
        assertThrows(IllegalArgumentException.class, () -> controller.tambahInfrastruktur(
                "Jalan", "Jalan", "Dusun I", "-5.37", "105.24", null, "100", ""));
        // Jenis tidak dikenal
        assertThrows(IllegalArgumentException.class, () -> controller.tambahInfrastruktur(
                "Gedung", "Gedung", "Dusun I", "-5.37", "105.24", "Baik", "1", ""));
        // Tidak ada data yang tersimpan dari percobaan yang gagal
        assertTrue(controller.getDaftarInfrastruktur().isEmpty());
    }

    @Test
    void testUbahInfrastrukturMengubahSemuaIsian() {
        loginSebagaiAdmin();
        Infrastruktur inf = controller.tambahInfrastruktur("Jalan", "Jalan Lama", "Dusun I",
                "-5.37", "105.24", "Belum diaspal", "500", "");

        controller.ubahInfrastruktur(inf, "Jalan Baru", "Dusun II", "-5.40", "105.30", "Sudah diaspal", "foto.png");

        assertEquals("Jalan Baru", inf.getNama());
        assertEquals("Dusun II", inf.getLokasi());
        assertEquals(-5.40, inf.getLatitude(), 0.0001);
        assertEquals("Sudah diaspal", inf.getKondisi());
        assertEquals("foto.png", inf.getFoto());
    }

    @Test
    void testUbahInfrastrukturGagalMengembalikanNilaiSemula() {
        loginSebagaiAdmin();
        Infrastruktur inf = controller.tambahInfrastruktur("Jalan", "Jalan Lama", "Dusun I",
                "-5.37", "105.24", "Belum diaspal", "500", "");

        // Nama valid, tetapi latitude tidak valid: nama tidak boleh ikut berubah
        assertThrows(IllegalArgumentException.class, () -> controller.ubahInfrastruktur(
                inf, "Nama Tidak Jadi", "Dusun X", "999", "105.24", "Rusak", ""));

        assertEquals("Jalan Lama", inf.getNama());
        assertEquals("Dusun I", inf.getLokasi());
        assertEquals("Belum diaspal", inf.getKondisi());
    }

    @Test
    void testOpsiKondisiSesuaiJenis() {
        assertTrue(controller.getOpsiKondisi("Lampu Jalan").contains("Berfungsi"));
        assertTrue(controller.getOpsiKondisi("Drainase").contains("Tersumbat"));
        assertThrows(IllegalArgumentException.class, () -> controller.getOpsiKondisi("Gedung"));
        assertThrows(IllegalArgumentException.class, () -> controller.getOpsiKondisi(null));
    }

    @Test
    void testInfrastrukturPerluPerhatianHanyaYangBelumBaik() {
        loginSebagaiAdmin();
        controller.tambahInfrastruktur("Jalan", "Jalan A", "Dusun I", "-5.37", "105.24", "Sudah diaspal", "100", "");
        controller.tambahInfrastruktur("Jalan", "Jalan B", "Dusun I", "-5.38", "105.25", "Rusak", "100", "");

        assertEquals(1, controller.getInfrastrukturPerluPerhatian().size());
        assertEquals("Jalan B", controller.getInfrastrukturPerluPerhatian().get(0).getNama());
    }

    // ---------- Laporan ----------

    @Test
    void testKirimLaporanMendapatKodeBerurutan() {
        Laporan pertama = controller.kirimLaporan("Budi", "Jalan", "Dusun I", "Berlubang", "");
        Laporan kedua = controller.kirimLaporan("Siti", "Drainase", "Dusun II", "Tersumbat", "");

        assertEquals("LP-001", pertama.getKode());
        assertEquals("LP-002", kedua.getKode());
        assertEquals(2, controller.getDaftarLaporan().size());
    }

    @Test
    void testKirimLaporanTidakPerluLogin() {
        assertFalse(controller.isAdminLogin());

        Laporan laporan = controller.kirimLaporan("Budi", "Jalan", "Dusun I", "Berlubang", "");

        assertNotNull(laporan);
    }

    @Test
    void testKirimLaporanKosongMelemparExceptionDanTidakTersimpan() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.kirimLaporan("", "Jalan", "Dusun I", "Berlubang", ""));

        assertTrue(controller.getDaftarLaporan().isEmpty());
    }

    @Test
    void testCekLaporanTanpaMembedakanHurufBesarKecil() {
        controller.kirimLaporan("Budi", "Jalan", "Dusun I", "Berlubang", "");

        Laporan ditemukan = controller.cekLaporan(" lp-001 ");

        assertEquals("Budi", ditemukan.getNamaPelapor());
    }

    @Test
    void testCekLaporanTidakAdaMelemparException() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> controller.cekLaporan("LP-999"));

        assertEquals("Laporan dengan kode LP-999 tidak ditemukan.", e.getMessage());
        assertThrows(IllegalArgumentException.class, () -> controller.cekLaporan(""));
    }

    @Test
    void testAdminMemprosesLaporanSampaiSelesai() {
        loginSebagaiAdmin();
        Laporan laporan = controller.kirimLaporan("Budi", "Jalan", "Dusun I", "Berlubang", "");

        controller.terimaLaporan(laporan, "Disurvei besok");
        assertEquals(1, controller.hitungLaporan(Laporan.DITANGANI));

        controller.selesaikanLaporan(laporan, "Sudah ditambal");
        assertEquals(Laporan.SELESAI, laporan.getStatus());
        assertEquals(0, controller.hitungLaporan(Laporan.MENUNGGU));
    }

    @Test
    void testMemprosesLaporanTanpaLoginDitolak() {
        Laporan laporan = controller.kirimLaporan("Budi", "Jalan", "Dusun I", "Berlubang", "");

        assertThrows(IllegalStateException.class, () -> controller.terimaLaporan(laporan, ""));
        assertThrows(IllegalStateException.class, () -> controller.tolakLaporan(laporan, "alasan"));
        assertEquals(Laporan.MENUNGGU, laporan.getStatus());
    }

    @Test
    void testTolakLaporanTanpaAlasanMelemparException() {
        loginSebagaiAdmin();
        Laporan laporan = controller.kirimLaporan("Budi", "Jalan", "Dusun I", "Berlubang", "");

        assertThrows(IllegalArgumentException.class, () -> controller.tolakLaporan(laporan, ""));

        assertEquals(Laporan.MENUNGGU, laporan.getStatus());
    }

    @Test
    void testDataContohLengkapSemuaStatus() {
        DesaController denganContoh = new DesaController();

        assertEquals(8, denganContoh.getDaftarInfrastruktur().size());
        assertEquals(1, denganContoh.hitungLaporan(Laporan.MENUNGGU));
        assertEquals(1, denganContoh.hitungLaporan(Laporan.DITANGANI));
        assertEquals(1, denganContoh.hitungLaporan(Laporan.SELESAI));
        assertEquals(1, denganContoh.hitungLaporan(Laporan.DITOLAK));
    }
}
