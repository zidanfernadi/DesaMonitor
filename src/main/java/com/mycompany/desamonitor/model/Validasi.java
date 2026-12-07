package com.mycompany.desamonitor.model;

/**
 * Kelas utilitas untuk validasi input yang dipakai bersama oleh Model dan Controller.
 *
 * Penerapan Materi Praktikum:
 * - Pertemuan 4: Method static (bisa dipanggil langsung tanpa membuat objek Validasi)
 * - Pertemuan 10: Exception Handling (try-catch, throw, dan throws)
 */
public class Validasi {

    private Validasi() {
        // Constructor private agar kelas utilitas tidak perlu diinstansiasi
    }

    /**
     * Memastikan teks tidak null dan tidak kosong.
     *
     * @param nilai teks yang diperiksa
     * @param label nama kolom untuk pesan error
     * @return teks yang sudah dirapikan (trim)
     * @throws IllegalArgumentException jika teks null atau kosong
     */
    public static String teksWajib(String nilai, String label) throws IllegalArgumentException {
        if (nilai == null || nilai.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " tidak boleh kosong.");
        }
        return nilai.trim();
    }

    /**
     * Memastikan angka desimal bernilai positif (lebih dari 0).
     *
     * @param nilai angka yang diperiksa
     * @param label nama kolom untuk pesan error
     * @return angka yang valid
     * @throws IllegalArgumentException jika angka 0, negatif, NaN, atau tak hingga
     */
    public static double angkaPositif(double nilai, String label) throws IllegalArgumentException {
        if (Double.isNaN(nilai) || Double.isInfinite(nilai) || nilai <= 0) {
            throw new IllegalArgumentException(label + " harus lebih dari 0.");
        }
        return nilai;
    }

    /**
     * Memastikan bilangan bulat tidak negatif.
     *
     * @param nilai angka yang diperiksa
     * @param label nama kolom untuk pesan error
     * @return angka yang valid
     * @throws IllegalArgumentException jika angka negatif
     */
    public static int angkaTidakNegatif(int nilai, String label) throws IllegalArgumentException {
        if (nilai < 0) {
            throw new IllegalArgumentException(label + " tidak boleh negatif.");
        }
        return nilai;
    }

    /**
     * Memastikan angka berada dalam rentang min sampai max.
     *
     * @param nilai angka yang diperiksa
     * @param min   batas bawah
     * @param max   batas atas
     * @param label nama kolom untuk pesan error
     * @return angka yang valid
     * @throws IllegalArgumentException jika di luar rentang atau NaN
     */
    public static double dalamRentang(double nilai, double min, double max, String label)
            throws IllegalArgumentException {
        if (Double.isNaN(nilai) || nilai < min || nilai > max) {
            throw new IllegalArgumentException(
                    String.format("%s harus antara %.0f dan %.0f.", label, min, max));
        }
        return nilai;
    }

    /**
     * Mengubah teks menjadi angka desimal (menerima koma maupun titik).
     * Menggunakan try-catch untuk menangkap NumberFormatException (Pertemuan 10).
     *
     * @param teks  teks input
     * @param label nama kolom untuk pesan error
     * @return nilai double
     * @throws IllegalArgumentException jika teks kosong atau bukan angka
     */
    public static double parseDesimal(String teks, String label) throws IllegalArgumentException {
        String bersih = teksWajib(teks, label).replace(",", ".");
        try {
            return Double.parseDouble(bersih);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " harus berupa angka.");
        }
    }

    /**
     * Mengubah teks menjadi bilangan bulat.
     * Menggunakan try-catch untuk menangkap NumberFormatException (Pertemuan 10).
     *
     * @param teks  teks input
     * @param label nama kolom untuk pesan error
     * @return nilai integer
     * @throws IllegalArgumentException jika teks kosong atau bukan bilangan bulat
     */
    public static int parseBulat(String teks, String label) throws IllegalArgumentException {
        try {
            return Integer.parseInt(teksWajib(teks, label));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " harus berupa bilangan bulat.");
        }
    }
}
