package com.mycompany.desamonitor.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Pengujian method bantu validasi. */
public class ValidasiTest {

    @Test
    void testTeksWajibMengembalikanTeksTanpaSpasiPinggir() {
        assertEquals("Dusun I", Validasi.teksWajib("  Dusun I ", "Lokasi"));
    }

    @Test
    void testTeksWajibNullAtauKosongMelemparExceptionDenganLabel() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> Validasi.teksWajib(null, "Lokasi"));

        assertEquals("Lokasi tidak boleh kosong.", e.getMessage());
        assertThrows(IllegalArgumentException.class, () -> Validasi.teksWajib("   ", "Lokasi"));
    }

    @Test
    void testParseDesimalMenerimaKomaSebagaiPemisah() {
        assertEquals(-5.37, Validasi.parseDesimal("-5,37", "Latitude"), 0.0001);
        assertEquals(105.24, Validasi.parseDesimal(" 105.24 ", "Longitude"), 0.0001);
    }

    @Test
    void testParseDesimalBukanAngkaMelemparException() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> Validasi.parseDesimal("abc", "Latitude"));

        assertEquals("Latitude harus berupa angka.", e.getMessage());
    }

    @Test
    void testParseBulatDesimalAtauKosongMelemparException() {
        assertEquals(6, Validasi.parseBulat("6", "Jumlah"));
        assertThrows(IllegalArgumentException.class, () -> Validasi.parseBulat("6.5", "Jumlah"));
        assertThrows(IllegalArgumentException.class, () -> Validasi.parseBulat("", "Jumlah"));
    }

    @Test
    void testAngkaPositifMenolakNolNegatifNaNDanTakHingga() {
        assertEquals(1.5, Validasi.angkaPositif(1.5, "Panjang"), 0.0001);
        assertThrows(IllegalArgumentException.class, () -> Validasi.angkaPositif(0, "Panjang"));
        assertThrows(IllegalArgumentException.class, () -> Validasi.angkaPositif(-1, "Panjang"));
        assertThrows(IllegalArgumentException.class, () -> Validasi.angkaPositif(Double.NaN, "Panjang"));
        assertThrows(IllegalArgumentException.class,
                () -> Validasi.angkaPositif(Double.POSITIVE_INFINITY, "Panjang"));
    }

    @Test
    void testDalamRentangMenerimaBatasDanMenolakDiLuarnya() {
        assertEquals(90, Validasi.dalamRentang(90, -90, 90, "Latitude"), 0.0001);
        assertThrows(IllegalArgumentException.class, () -> Validasi.dalamRentang(90.0001, -90, 90, "Latitude"));
    }
}
