package com.mycompany.desamonitor.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pengujian alur status pada kelas Laporan. */
public class LaporanTest {

    private Laporan buatLaporan() {
        return new Laporan("LP-001", "Budi", "Lampu Jalan", "Simpang Tiga", "Lampu mati", "");
    }

    @Test
    void testLaporanBaruBerstatusMenunggu() {
        Laporan laporan = buatLaporan();

        assertEquals(Laporan.MENUNGGU, laporan.getStatus());
        assertTrue(laporan.isMenunggu());
        assertEquals("-", laporan.getFoto());
    }

    @Test
    void testAlurTerimaLaluSelesai() {
        Laporan laporan = buatLaporan();

        laporan.terima("Akan disurvei");
        assertEquals(Laporan.DITANGANI, laporan.getStatus());
        assertEquals("Akan disurvei", laporan.getKeterangan());

        laporan.selesai("Sudah diganti");
        assertEquals(Laporan.SELESAI, laporan.getStatus());
        assertEquals("Sudah diganti", laporan.getKeterangan());
    }

    @Test
    void testSelesaiTanpaKeteranganMempertahankanCatatanLama() {
        Laporan laporan = buatLaporan();
        laporan.terima("Catatan awal");

        laporan.selesai("");

        assertEquals("Catatan awal", laporan.getKeterangan());
    }

    @Test
    void testTolakMenyimpanAlasan() {
        Laporan laporan = buatLaporan();

        laporan.tolak("Bukan kerusakan");

        assertEquals(Laporan.DITOLAK, laporan.getStatus());
        assertEquals("Bukan kerusakan", laporan.getKeterangan());
        assertFalse(laporan.isMenunggu());
    }

    @Test
    void testTolakTanpaAlasanMelemparExceptionDanStatusTidakBerubah() {
        Laporan laporan = buatLaporan();

        assertThrows(IllegalArgumentException.class, () -> laporan.tolak("  "));

        assertEquals(Laporan.MENUNGGU, laporan.getStatus());
    }

    @Test
    void testSelesaiSebelumDiterimaMelemparException() {
        Laporan laporan = buatLaporan();

        assertThrows(IllegalStateException.class, () -> laporan.selesai("langsung selesai"));
    }

    @Test
    void testLaporanYangSudahDitolakTidakBisaDiterima() {
        Laporan laporan = buatLaporan();
        laporan.tolak("Ditolak");

        assertThrows(IllegalStateException.class, () -> laporan.terima(""));
    }

    @Test
    void testIsianWajibKosongMelemparException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Laporan("LP-002", "", "Jalan", "Dusun I", "Berlubang", ""));
        assertThrows(IllegalArgumentException.class,
                () -> new Laporan("LP-002", "Budi", "Jalan", "", "Berlubang", ""));
        assertThrows(IllegalArgumentException.class,
                () -> new Laporan("LP-002", "Budi", "Jalan", "Dusun I", " ", ""));
    }

    @Test
    void testJenisTidakDikenalMelemparException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Laporan("LP-002", "Budi", "Gedung", "Dusun I", "Retak", ""));
        assertThrows(IllegalArgumentException.class,
                () -> new Laporan("LP-002", "Budi", null, "Dusun I", "Retak", ""));
    }
}
