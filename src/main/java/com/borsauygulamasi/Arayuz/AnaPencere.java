package com.borsauygulamasi.Arayuz;

import com.borsauygulamasi.model.Hisse;
import com.borsauygulamasi.model.Kullanici;
import com.borsauygulamasi.model.Portfoy;
import com.borsauygulamasi.servis.BorsaServis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.List;

@Component
public class AnaPencere extends JFrame {

    private final BorsaServis borsaServis;
    private final Long AKTIF_KULLANICI_ID = 1L;

    private JLabel lblKullaniciAdi;
    private JLabel lblBakiye;
    private JTable piyasaTablosu;
    private JTable portfoyTablosu;
    private DefaultTableModel piyasaModel;
    private DefaultTableModel portfoyModel;

    private final DecimalFormat df = new DecimalFormat("#,##0.00 ₺");

    @Autowired
    public AnaPencere(BorsaServis borsaServis) {
        this.borsaServis = borsaServis;
        initUI();
    }

    private void initUI() {
        setTitle("BorsaTakip - Masaüstü Pro");
        setSize(900, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        setLayout(new BorderLayout(10, 10));
        
        // Üst panel (Kullanıcı Bilgileri)
        JPanel ustPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        lblKullaniciAdi = new JLabel("Kullanıcı: ");
        lblKullaniciAdi.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblBakiye = new JLabel("Bakiye: ");
        lblBakiye.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblBakiye.setForeground(new Color(56, 189, 248)); // Açık mavi bakiye rengi
        ustPanel.add(lblKullaniciAdi);
        ustPanel.add(lblBakiye);
        add(ustPanel, BorderLayout.NORTH);

        // Orta Panel (Tablolar)
        JPanel ortaPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        ortaPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Piyasa Tablosu Alanı
        piyasaModel = new DefaultTableModel(new String[]{"ID", "Sembol", "Şirket Adı", "Fiyat"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        piyasaTablosu = new JTable(piyasaModel);
        piyasaTablosu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane piyasaScroll = new JScrollPane(piyasaTablosu);
        piyasaScroll.setBorder(BorderFactory.createTitledBorder("Piyasa Çarşısı"));
        
        // Piyasa Alt Panel (Al butonu için)
        JPanel piyasaAltPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnAl = new JButton("Seçili Hisseyi Al");
        btnAl.setBackground(new Color(16, 185, 129));
        btnAl.setForeground(Color.WHITE);
        btnAl.addActionListener(e -> hisseAlDialog());
        piyasaAltPanel.add(btnAl);
        
        JPanel pnlPiyasa = new JPanel(new BorderLayout());
        pnlPiyasa.add(piyasaScroll, BorderLayout.CENTER);
        pnlPiyasa.add(piyasaAltPanel, BorderLayout.SOUTH);
        ortaPanel.add(pnlPiyasa);

        // Portföy Tablosu Alanı
        portfoyModel = new DefaultTableModel(new String[]{"Hisse ID", "Sembol", "Adet", "Maliyet", "Güncel Değer"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        portfoyTablosu = new JTable(portfoyModel);
        portfoyTablosu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane portfoyScroll = new JScrollPane(portfoyTablosu);
        portfoyScroll.setBorder(BorderFactory.createTitledBorder("Portföyüm"));

        // Portföy Alt Panel (Sat butonu için)
        JPanel portfoyAltPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnSat = new JButton("Seçili Hisseyi Sat");
        btnSat.setBackground(new Color(239, 68, 68));
        btnSat.setForeground(Color.WHITE);
        btnSat.addActionListener(e -> hisseSatDialog());
        portfoyAltPanel.add(btnSat);

        JPanel pnlPortfoy = new JPanel(new BorderLayout());
        pnlPortfoy.add(portfoyScroll, BorderLayout.CENTER);
        pnlPortfoy.add(portfoyAltPanel, BorderLayout.SOUTH);
        ortaPanel.add(pnlPortfoy);

        add(ortaPanel, BorderLayout.CENTER);
    }

    public void verileriYukle() {
        Kullanici kullanici = borsaServis.getKullanici(AKTIF_KULLANICI_ID);
        if (kullanici != null) {
            lblKullaniciAdi.setText("Merhaba, " + kullanici.getKullaniciAdi());
            lblBakiye.setText("Bakiye: " + df.format(kullanici.getBakiye()));
        }

        // Piyasa
        piyasaModel.setRowCount(0);
        List<Hisse> hisseler = borsaServis.getTumHisseler();
        for (Hisse h : hisseler) {
            piyasaModel.addRow(new Object[]{h.getId(), h.getSembol(), h.getSirketAdi(), df.format(h.getGuncelFiyat())});
        }

        // Portföy
        portfoyModel.setRowCount(0);
        List<Portfoy> portfoyListesi = borsaServis.getKullaniciPortfoyu(AKTIF_KULLANICI_ID);
        for (Portfoy p : portfoyListesi) {
            double guncelDeger = p.getAdet() * p.getHisse().getGuncelFiyat();
            portfoyModel.addRow(new Object[]{
                p.getHisse().getId(), 
                p.getHisse().getSembol(), 
                p.getAdet(), 
                df.format(p.getAlimMaliyeti()), 
                df.format(guncelDeger)
            });
        }
    }

    private void hisseAlDialog() {
        int selectedRow = piyasaTablosu.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Lütfen almak istediğiniz hisseyi listeden seçin.", "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Long hisseId = (Long) piyasaModel.getValueAt(selectedRow, 0);
        String sembol = (String) piyasaModel.getValueAt(selectedRow, 1);
        
        String input = JOptionPane.showInputDialog(this, "Kaç adet " + sembol + " almak istiyorsunuz?", "Hisse Al", JOptionPane.QUESTION_MESSAGE);
        if (input != null && !input.trim().isEmpty()) {
            try {
                int adet = Integer.parseInt(input);
                String sonuc = borsaServis.hisseAl(AKTIF_KULLANICI_ID, hisseId, adet);
                JOptionPane.showMessageDialog(this, sonuc, "İşlem Sonucu", "Başarılı".equals(sonuc) || sonuc.contains("başarılı") ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
                verileriYukle();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Lütfen geçerli bir sayı giriniz.", "Hata", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void hisseSatDialog() {
        int selectedRow = portfoyTablosu.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Lütfen satmak istediğiniz hisseyi portföyünüzden seçin.", "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Long hisseId = (Long) portfoyModel.getValueAt(selectedRow, 0);
        String sembol = (String) portfoyModel.getValueAt(selectedRow, 1);
        int mevcutAdet = (Integer) portfoyModel.getValueAt(selectedRow, 2);
        
        String input = JOptionPane.showInputDialog(this, "Kaç adet " + sembol + " satmak istiyorsunuz? (Maksimum: " + mevcutAdet + ")", "Hisse Sat", JOptionPane.QUESTION_MESSAGE);
        if (input != null && !input.trim().isEmpty()) {
            try {
                int adet = Integer.parseInt(input);
                if (adet > mevcutAdet) {
                    JOptionPane.showMessageDialog(this, "Elibizde o kadar hisse yok!", "Hata", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                String sonuc = borsaServis.hisseSat(AKTIF_KULLANICI_ID, hisseId, adet);
                JOptionPane.showMessageDialog(this, sonuc, "İşlem Sonucu", sonuc.contains("başarılı") ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
                verileriYukle();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Lütfen geçerli bir sayı giriniz.", "Hata", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
