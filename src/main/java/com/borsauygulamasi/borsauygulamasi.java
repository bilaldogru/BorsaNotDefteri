package com.borsauygulamasi;

import com.borsauygulamasi.Arayuz.AnaPencere;
import com.formdev.flatlaf.FlatDarkLaf;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import javax.swing.*;

@SpringBootApplication
public class borsauygulamasi {

    public static void main(String[] args) {
        // FlatLaf Koyu Temayı (Dark Mode) Yükle
        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());
        } catch (Exception ex) {
            System.err.println("Failed to initialize LaF");
        }

        // Headless modu kapatıp GUI çalışmasına izin verelim
        ConfigurableApplicationContext context = new SpringApplicationBuilder(borsauygulamasi.class)
                .headless(false)
                .run(args);

        // Spring context üzerinden AnaPencere nesnemizi çekip görünür yapalım
        SwingUtilities.invokeLater(() -> {
            AnaPencere anaPencere = context.getBean(AnaPencere.class);
            anaPencere.verileriYukle();
            anaPencere.setVisible(true);
        });
    }
}