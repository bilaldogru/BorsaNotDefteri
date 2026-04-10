package com.borsauygulamasi;

import com.borsauygulamasi.Arayuz.AnaPencere;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.scheduling.annotation.EnableScheduling;

import javax.swing.*;
import java.awt.Color;

@SpringBootApplication
@EnableScheduling
public class borsauygulamasi {

    public static void main(String[] args) {
        // FlatLaf Koyu Temayı (Mac Dark Mode) Yükle ve Modernleştir
        try {
            UIManager.put( "Button.arc", 15 );
            UIManager.put( "Component.arc", 15 );
            UIManager.put( "ProgressBar.arc", 15 );
            UIManager.put( "TextComponent.arc", 15 );
            UIManager.put( "TabbedPane.showTabSeparators", true );
            UIManager.put( "TabbedPane.selectedBackground", new Color(43, 45, 48) );
            UIManager.put( "ScrollBar.thumbArc", 10 );
            UIManager.put( "ScrollBar.thumbInsets", new java.awt.Insets( 2, 2, 2, 2 ) );
            
            UIManager.setLookAndFeel(new FlatMacDarkLaf());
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