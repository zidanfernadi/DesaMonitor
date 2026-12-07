package com.mycompany.desamonitor.model;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Pengujian kelas Infrastruktur dan subclass-nya (pola Arrange-Act-Assert). */
public class InfrastrukturTest {

    private Jalan buatJalan() {
        return new Jalan("INF-001", "Jalan Dusun I", "Dusun I", -5.3702, 105.2411, "Sudah diaspal", 850);
    }

    // ---------- Skenario normal ----------

    @Test
    void testBuatJalanMenyimpanSemuaData() {
        // Arrange + Act
        Jalan jalan = buatJalan();

        // Assert
        assertEquals("INF-001", jalan.getId());
        assertEquals("Jalan", jalan.getJenis());
        assertEquals("Jalan Dusun I", jalan.getNama());
        assertEquals(850, jalan.getPanjangMeter(), 0.001);
        assertEquals("-", jalan.getFoto());
    }

    @Test
    void testNamaDirapikanDariSpasi() {
        Jalan jalan = buatJalan();

        jalan.setNama("   Jalan Baru   ");

        assertEquals("Jalan Baru", jalan.getNama());
    }

    @Test
    void testFotoKosongMenjadiStrip() {
        Jalan jalan = buatJalan();
        jalan.setFoto("jalan.jpg");

        jalan.setFoto("  ");

        assertEquals("-", jalan.getFoto());
    }

    @Test
    void testDetailMemuatDataKhususSubclass() {
        Jalan jalan = buatJalan();

        Map<String, String> detail = jalan.getDetail();

        assertEquals("850 meter", detail.get("Panjang"));
        assertEquals("Sudah diaspal", detail.get("Kondisi"));
    }

    @Test
    void testTingkatKondisiMengikutiUrutanOpsi() {
        Jalan jalan = buatJalan();

        // Arrange: kondisi pertama = baik
        assertEquals(Infrastruktur.TINGKAT_BAIK, jalan.getTingkatKondisi());

        jalan.setKondisi("Belum diaspal");
        assertEquals(Infrastruktur.TINGKAT_PERHATIAN, jalan.getTingkatKondisi());

        jalan.setKondisi("Rusak");
        assertEquals(Infrastruktur.TINGKAT_BERMASALAH, jalan.getTingkatKondisi());
    }

    @Test
    void testLampuMatiDianggapBermasalah() {
        LampuJalan lampu = new LampuJalan("INF-003", "Lampu", "Dusun II", -5.37, 105.24, "Mati", 4);

        assertEquals(Infrastruktur.TINGKAT_BERMASALAH, lampu.getTingkatKondisi());
        assertEquals("4 lampu", lampu.getDetail().get("Jumlah titik"));
    }

    // ---------- Kasus batas ----------

    @Test
    void testKoordinatDiBatasMasihValid() {
        Jalan jalan = buatJalan();

        jalan.setLatitude(90);
        jalan.setLatitude(-90);
        jalan.setLongitude(180);
        jalan.setLongitude(-180);

        assertEquals(-180, jalan.getLongitude(), 0.001);
    }

    @Test
    void testJumlahTitikLampuNolDiperbolehkan() {
        LampuJalan lampu = new LampuJalan("INF-009", "Lampu Baru", "Dusun I", -5.37, 105.24, "Belum tersedia", 0);

        assertEquals(0, lampu.getJumlahTitik());
    }

    // ---------- Exception ----------

    @Test
    void testNamaKosongMelemparException() {
        Jalan jalan = buatJalan();

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> jalan.setNama("  "));

        assertEquals("Nama infrastruktur tidak boleh kosong.", e.getMessage());
    }

    @Test
    void testLatitudeDiLuarRentangMelemparException() {
        Jalan jalan = buatJalan();

        assertThrows(IllegalArgumentException.class, () -> jalan.setLatitude(90.1));
        assertThrows(IllegalArgumentException.class, () -> jalan.setLatitude(Double.NaN));
    }

    @Test
    void testLongitudeDiLuarRentangMelemparException() {
        Jalan jalan = buatJalan();

        assertThrows(IllegalArgumentException.class, () -> jalan.setLongitude(-180.5));
    }

    @Test
    void testKondisiTidakValidMelemparException() {
        Jalan jalan = buatJalan();

        // "Berfungsi" hanya valid untuk lampu jalan
        assertThrows(IllegalArgumentException.class, () -> jalan.setKondisi("Berfungsi"));
        assertThrows(IllegalArgumentException.class, () -> jalan.setKondisi(null));
    }

    @Test
    void testPanjangJalanNolAtauNegatifMelemparException() {
        Jalan jalan = buatJalan();

        assertThrows(IllegalArgumentException.class, () -> jalan.setPanjangMeter(0));
        assertThrows(IllegalArgumentException.class, () -> jalan.setPanjangMeter(-10));
    }

    @Test
    void testJumlahTitikNegatifMelemparException() {
        assertThrows(IllegalArgumentException.class,
                () -> new LampuJalan("INF-009", "Lampu", "Dusun I", -5.37, 105.24, "Berfungsi", -1));
    }

    @Test
    void testBahanJembatanKosongMelemparException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Jembatan("INF-005", "Jembatan", "Dusun I", -5.37, 105.24, "Baik", ""));
    }
}
