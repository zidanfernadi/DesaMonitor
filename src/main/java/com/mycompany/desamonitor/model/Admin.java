package com.mycompany.desamonitor.model;

import java.io.Serializable;

/**
 * Class akun admin atau petugas desa.
 * Penerapan Pertemuan 3 (Class & Constructor), Pertemuan 4 (Encapsulation),
 * dan Pertemuan 11 (Serializable).
 */
public class Admin implements Serializable {

    private static final long serialVersionUID = 1L;

    // Field dibuat private agar username dan password terlindungi
    private final String username;
    private final String password;

    /**
     * Membuat objek akun admin baru.
     *
     * @param username nama pengguna
     * @param password kata sandi
     */
    public Admin(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    /**
     * Memeriksa kecocokan username dan password saat login.
     * Password sengaja tidak dibuatkan getter agar tidak bisa dibaca dari luar class.
     *
     * @param usernameInput username yang diketik pengguna
     * @param passwordInput password yang diketik pengguna
     * @return true jika username dan password cocok
     */
    public boolean login(String usernameInput, String passwordInput) {
        return username.equals(usernameInput) && password.equals(passwordInput);
    }
}
