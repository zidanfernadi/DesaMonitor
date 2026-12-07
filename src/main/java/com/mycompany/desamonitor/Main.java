package com.mycompany.desamonitor;

import com.mycompany.desamonitor.view.DesaMonitorApp;
import javafx.application.Application;

/**
 * Titik masuk program DesaMonitor.
 * Dipisah dari {@link DesaMonitorApp} supaya program bisa dijalankan dari classpath biasa.
 */
public class Main {

    /** @param args argumen baris perintah (tidak dipakai) */
    public static void main(String[] args) {
        Application.launch(DesaMonitorApp.class, args);
    }
}
