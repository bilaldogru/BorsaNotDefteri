package com.borsauygulamasi.Arayuz;

import com.borsauygulamasi.model.Hisse;
import com.borsauygulamasi.model.Kullanici;
import com.borsauygulamasi.model.Portfoy;
import com.borsauygulamasi.servis.BorsaServis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.List;
import org.knowm.xchart.PieChart;
import org.knowm.xchart.PieChartBuilder;
import org.knowm.xchart.XChartPanel;
import org.knowm.xchart.style.Styler;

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
    private DefaultTableModel portfoyAnalizModel;
    private JTable portfoyAnalizTablosu;
    private PieChart portfoyPieChart;
    private JPanel pieChartPanel;

    private final DecimalFormat df = new DecimalFormat("#,##0.00 ₺");
    private final DecimalFormat yuzdeDf = new DecimalFormat("% #,##0.00");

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

        // --- TABBED PANE OLUŞTURMA ---
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.BOLD, 14));
        
        // 1. SEKME: Piyasa ve Portföy Özeti (Eski ortaPanel)
        JPanel piyasaVeOzetPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        piyasaVeOzetPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Piyasa Tablosu Alanı
        piyasaModel = new DefaultTableModel(new String[]{"ID", "Sembol", "Şirket Adı", "Fiyat"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        piyasaTablosu = new JTable(piyasaModel);
        piyasaTablosu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        piyasaTablosu.setRowHeight(30); // Modern yükseklik
        piyasaTablosu.setShowGrid(false); // Gridleri gizle (MacOS stili)
        piyasaTablosu.setIntercellSpacing(new Dimension(0, 0));
        
        JScrollPane piyasaScroll = new JScrollPane(piyasaTablosu);
        piyasaScroll.setBorder(BorderFactory.createTitledBorder("Piyasa Çarşısı"));
        
        // Piyasa Alt Panel (Al butonu için)
        JPanel piyasaAltPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnAl = new JButton(" Seçili Hisseyi Al ");
        btnAl.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnAl.setBackground(new Color(16, 185, 129));
        btnAl.setForeground(Color.WHITE);
        btnAl.addActionListener(e -> hisseAlDialog());
        piyasaAltPanel.add(btnAl);
        
        JPanel pnlPiyasa = new JPanel(new BorderLayout());
        pnlPiyasa.add(piyasaScroll, BorderLayout.CENTER);
        pnlPiyasa.add(piyasaAltPanel, BorderLayout.SOUTH);
        piyasaVeOzetPanel.add(pnlPiyasa);

        // Portföy Tablosu Alanı (Özet)
        portfoyModel = new DefaultTableModel(new String[]{"Hisse ID", "Sembol", "Adet", "Maliyet", "Güncel Değer"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        portfoyTablosu = new JTable(portfoyModel);
        portfoyTablosu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        portfoyTablosu.setRowHeight(30);
        portfoyTablosu.setShowGrid(false);
        portfoyTablosu.setIntercellSpacing(new Dimension(0, 0));
        
        JScrollPane portfoyScroll = new JScrollPane(portfoyTablosu);
        portfoyScroll.setBorder(BorderFactory.createTitledBorder("Portföyüm (Özet)"));

        // Portföy Alt Panel (Sat butonu için)
        JPanel portfoyAltPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnSat = new JButton(" Seçili Hisseyi Sat ");
        btnSat.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnSat.setBackground(new Color(239, 68, 68));
        btnSat.setForeground(Color.WHITE);
        btnSat.addActionListener(e -> hisseSatDialog());
        portfoyAltPanel.add(btnSat);

        JPanel pnlPortfoyOzet = new JPanel(new BorderLayout());
        pnlPortfoyOzet.add(portfoyScroll, BorderLayout.CENTER);
        pnlPortfoyOzet.add(portfoyAltPanel, BorderLayout.SOUTH);
        piyasaVeOzetPanel.add(pnlPortfoyOzet);
        
        tabbedPane.addTab("Piyasa ve İşlemler", piyasaVeOzetPanel);

        // 2. SEKME: Gelişmiş Portföy Analizi
        JPanel portfoyAnalizPanel = new JPanel(new BorderLayout(10, 10));
        portfoyAnalizPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Üst Kısım: Portföy Detay Tablosu (Analiz)
        portfoyAnalizModel = new DefaultTableModel(new String[]{"Sembol", "Adet", "Maliyet (₺)", "Güncel (₺)", "Kâr / Zarar (₺)", "Kâr / Zarar (%)", "Portföy Oranı"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        portfoyAnalizTablosu = new JTable(portfoyAnalizModel);
        portfoyAnalizTablosu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        portfoyAnalizTablosu.setRowHeight(35);
        portfoyAnalizTablosu.setShowGrid(false);
        portfoyAnalizTablosu.setIntercellSpacing(new Dimension(0, 0));
        portfoyAnalizTablosu.setFont(new Font("SansSerif", Font.PLAIN, 14));
        
        // --- Kâr Zarar Karşılaştırmasına Göre Kırmızı & Yeşil Renklendirici ---
        DefaultTableCellRenderer pnlAnalizRenderer = new DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                java.awt.Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (value != null && !isSelected) {
                    String strVal = value.toString();
                    if (strVal.startsWith("-") || (strVal.contains("-") && strVal.contains("₺"))) {
                        c.setForeground(new Color(239, 68, 68)); // Apple Kırmızı
                    } else if (!strVal.equals("0,00 ₺") && !strVal.equals("% 0,00") && 
                              (column == 4 || column == 5)) { // Sadece Kar Zarar kolonları
                        c.setForeground(new Color(34, 197, 94)); // Apple Yeşil
                    } else {
                        c.setForeground(UIManager.getColor("Table.foreground"));
                    }
                }
                return c;
            }
        };
        portfoyAnalizTablosu.getColumnModel().getColumn(4).setCellRenderer(pnlAnalizRenderer);
        portfoyAnalizTablosu.getColumnModel().getColumn(5).setCellRenderer(pnlAnalizRenderer);
        
        JScrollPane pnlAnalizScroll = new JScrollPane(portfoyAnalizTablosu);
        pnlAnalizScroll.setBorder(BorderFactory.createTitledBorder("Detaylı Portföy Analizi"));
        
        // Alt Kısım: Pasta Grafiği (Pie Chart)
        portfoyPieChart = new PieChartBuilder().width(800).height(400).title("Portföy Dağılımı (Güncel Değer)").build();
        
        // XChart Modernizasyonu (Karanlık Tema ve Şık Stil)
        portfoyPieChart.getStyler().setChartBackgroundColor(UIManager.getColor("Panel.background"));
        portfoyPieChart.getStyler().setPlotBackgroundColor(UIManager.getColor("Panel.background"));
        portfoyPieChart.getStyler().setLegendBackgroundColor(UIManager.getColor("Panel.background"));
        portfoyPieChart.getStyler().setChartFontColor(Color.WHITE);
        portfoyPieChart.getStyler().setPlotBorderVisible(false);
        portfoyPieChart.getStyler().setLegendBorderColor(UIManager.getColor("Panel.background"));
        portfoyPieChart.getStyler().setLegendPosition(Styler.LegendPosition.InsideNE);
        portfoyPieChart.getStyler().setPlotContentSize(.7); // Biraz küçük boyutlu ama yuvarlak dursun

        // --- PASTEL RENK PALETİ (Farklı Pastel Tonlar) ---
        Color[] pastelRenkler = new Color[] {
            new Color(255, 182, 193), // Pastel Pembe
            new Color(173, 216, 230), // Pastel Mavi
            new Color(152, 251, 152), // Pastel Yeşili
            new Color(255, 253, 150), // Pastel Sarı
            new Color(221, 160, 221), // Pastel Mor
            new Color(255, 218, 185), // Pastel Şeftali
            new Color(175, 238, 238), // Pastel Turkuaz
            new Color(230, 230, 250)  // Pastel Lavanta
        };
        portfoyPieChart.getStyler().setSeriesColors(pastelRenkler);
        
        pieChartPanel = new XChartPanel<>(portfoyPieChart);
        pieChartPanel.setBorder(BorderFactory.createTitledBorder("Portföy Oranları (Pasta Grafiği)"));
        // Boş grafik hatası vermemesi için boş veri beklemesi
        portfoyPieChart.addSeries("Boş Portföy", 1);
        
        // Analiz panelini böl
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, pnlAnalizScroll, pieChartPanel);
        splitPane.setDividerLocation(250); // tablonun yüksekliği (ilk açılışta)
        portfoyAnalizPanel.add(splitPane, BorderLayout.CENTER);

        tabbedPane.addTab("Portföy Analizi", portfoyAnalizPanel);

        add(tabbedPane, BorderLayout.CENTER);
        
        // --- CANLI EKRAN YENİLEME TİMER ---
        // Uygulama her 5 saniyede bir tabloları otomatik tazeler
        Timer canliYenilemeTimer = new Timer(5000, e -> {
            int sirPiyasa = piyasaTablosu.getSelectedRow();
            int sirPortfoyOzet = portfoyTablosu.getSelectedRow();
            int sirPortfoyAnaliz = portfoyAnalizTablosu.getSelectedRow();
            
            verileriYukle();
            
            // Seçimleri geri yükle ki tıklarken veriler kaybolmasın
            if (sirPiyasa >= 0 && sirPiyasa < piyasaTablosu.getRowCount()) piyasaTablosu.setRowSelectionInterval(sirPiyasa, sirPiyasa);
            if (sirPortfoyOzet >= 0 && sirPortfoyOzet < portfoyTablosu.getRowCount()) portfoyTablosu.setRowSelectionInterval(sirPortfoyOzet, sirPortfoyOzet);
            if (sirPortfoyAnaliz >= 0 && sirPortfoyAnaliz < portfoyAnalizTablosu.getRowCount()) portfoyAnalizTablosu.setRowSelectionInterval(sirPortfoyAnaliz, sirPortfoyAnaliz);
        });
        canliYenilemeTimer.start();

        // Tablolara Çift Tıklayarak Grafik Açma (Mouse Listener)
        java.awt.event.MouseAdapter grafikAcici = new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    JTable target = (JTable) e.getSource();
                    int row = target.getSelectedRow();
                    if (row >= 0) {
                        String sembol = target.getModel().getValueAt(row, 1).toString(); // Çoğunda Sembol 1. kolon (Piyasa ve Portföy Ozet)
                        if (target == portfoyAnalizTablosu) {
                            sembol = target.getModel().getValueAt(row, 0).toString(); // Analizde 0. kolon
                        }
                        
                        final String finalSembol = sembol; // Lambda içinde kullanmak için final değişken
                        
                        // Şu anki fiyatı bul
                        double guncel = borsaServis.getTumHisseler().stream()
                                .filter(h -> h.getSembol().equals(finalSembol))
                                .findFirst().map(com.borsauygulamasi.model.Hisse::getGuncelFiyat).orElse(0.0);
                                
                        // Portföydeki alış maliyetini bul (varsa)
                        Double maliyet = null;
                        Portfoy p = borsaServis.getKullaniciPortfoyu(AKTIF_KULLANICI_ID).stream()
                                .filter(po -> po.getHisse().getSembol().equals(finalSembol))
                                .findFirst().orElse(null);
                        if (p != null) maliyet = p.getAlimMaliyeti();

                        hisseGrafikGoster(finalSembol, guncel, maliyet);
                    }
                }
            }
        };
        piyasaTablosu.addMouseListener(grafikAcici);
        portfoyTablosu.addMouseListener(grafikAcici);
        portfoyAnalizTablosu.addMouseListener(grafikAcici);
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

        // Portföy & Analiz
        portfoyModel.setRowCount(0);
        portfoyAnalizModel.setRowCount(0);
        
        List<Portfoy> portfoyListesi = borsaServis.getKullaniciPortfoyu(AKTIF_KULLANICI_ID);
        
        double toplamPortfoyDegeri = 0.0;
        for (Portfoy p : portfoyListesi) {
            toplamPortfoyDegeri += (p.getAdet() * p.getHisse().getGuncelFiyat());
        }

        // Portföy Pie Chart Modeli Temizliği
        // ConcurrentModificationException önlemek için key'leri kopyalıyoruz
        java.util.List<String> mevcutSeriler = new java.util.ArrayList<>(portfoyPieChart.getSeriesMap().keySet());
        for (String seriAdi : mevcutSeriler) {
            portfoyPieChart.removeSeries(seriAdi);
        }

        if (portfoyListesi.isEmpty()) {
            portfoyPieChart.addSeries("Boş Portföy", 1);
        }

        for (Portfoy p : portfoyListesi) {
            double guncelDeger = p.getAdet() * p.getHisse().getGuncelFiyat();
            double maliyet = p.getAdet() * p.getAlimMaliyeti();
            double karZarar = guncelDeger - maliyet;
            double karZararYuzde = maliyet > 0 ? (karZarar / maliyet) * 100 : 0.0;
            double oran = toplamPortfoyDegeri > 0 ? (guncelDeger / toplamPortfoyDegeri) * 100 : 0.0;
            
            // Portföy Özet Tablosu Eklemesi
            portfoyModel.addRow(new Object[]{
                p.getHisse().getId(), 
                p.getHisse().getSembol(), 
                p.getAdet(), 
                df.format(p.getAlimMaliyeti()), 
                df.format(guncelDeger)
            });

            // Portföy Analiz Tablosu Eklemesi
            portfoyAnalizModel.addRow(new Object[]{
                p.getHisse().getSembol(),
                p.getAdet(),
                df.format(maliyet),
                df.format(guncelDeger),
                df.format(karZarar),
                yuzdeDf.format(karZararYuzde / 100.0), // Formatlayıcı % ile çalıştığı için 100'e böldük. (Yada manuel "15.5 %" yazabiliriz).
                yuzdeDf.format(oran / 100.0)
            });

            // Pie Chart Serisine Ekleme
            portfoyPieChart.addSeries(p.getHisse().getSembol(), guncelDeger);
        }

        // Grafiğin yeniden çizilmesi
        pieChartPanel.revalidate();
        pieChartPanel.repaint();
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

    private void hisseGrafikGoster(String sembol, double guncelFiyat, Double maliyet) {
        JDialog dialog = new JDialog(this, sembol + " - Geçmiş & Maliyet Analizi", true);
        dialog.setSize(800, 500);
        dialog.setLocationRelativeTo(this);

        // 30 Günlük Sahte Geçmiş Veri Simülasyonu
        double[] xData = new double[30];
        double[] yData = new double[30];
        
        // Simülasyonu geriye dönük hesaplama (Yumuşak dalgalanma)
        double gecmisFiyat = guncelFiyat; 
        java.util.Random rnd = new java.util.Random();
        
        // Mantıklı görünmesi için veriyi sondan başa dolduralım
        yData[29] = guncelFiyat;
        xData[29] = 30; // 30. gün (bugün)
        
        for (int i = 28; i >= 0; i--) {
            double degisim = -0.03 + (0.06 * rnd.nextDouble());
            gecmisFiyat = gecmisFiyat / (1.0 + degisim); // geriye doğru gidiyoruz
            yData[i] = gecmisFiyat;
            xData[i] = i + 1;
        }

        // XYChart Oluşturma
        org.knowm.xchart.XYChart hisseChart = new org.knowm.xchart.XYChartBuilder()
                .width(800).height(500)
                .title(sembol + " Son 30 Günlük Fiyat Hareketi (Simüle)")
                .xAxisTitle("Gün")
                .yAxisTitle("Fiyat (₺)")
                .build();
                
        // Karanlık Tema Modernizasyonu
        hisseChart.getStyler().setChartBackgroundColor(UIManager.getColor("Panel.background"));
        hisseChart.getStyler().setPlotBackgroundColor(UIManager.getColor("Panel.background"));
        hisseChart.getStyler().setLegendBackgroundColor(UIManager.getColor("Panel.background"));
        hisseChart.getStyler().setChartFontColor(Color.WHITE);
        hisseChart.getStyler().setPlotBorderVisible(false);
        hisseChart.getStyler().setLegendBorderColor(UIManager.getColor("Panel.background"));
        hisseChart.getStyler().setAxisTickLabelsColor(Color.LIGHT_GRAY);
        
        // Hisse Çizgisi Eklentisi (Area Line formatında)
        org.knowm.xchart.XYSeries series = hisseChart.addSeries(sembol + " Fiyatı", xData, yData);
        series.setXYSeriesRenderStyle(org.knowm.xchart.XYSeries.XYSeriesRenderStyle.Area);
        series.setFillColor(new Color(56, 189, 248, 100)); // Saydam Mavi
        series.setLineColor(new Color(56, 189, 248)); // Parlak Mavi
        series.setMarkerColor(Color.WHITE);

        // Satın Alınan Maliyet Çizgisi Varsa
        if (maliyet != null) {
            double[] maliyetY = new double[30];
            for (int i = 0; i < 30; i++) maliyetY[i] = maliyet;
            
            org.knowm.xchart.XYSeries maliyetSeries = hisseChart.addSeries("Alım Maliyeti", xData, maliyetY);
            maliyetSeries.setXYSeriesRenderStyle(org.knowm.xchart.XYSeries.XYSeriesRenderStyle.Line);
            maliyetSeries.setLineColor(new Color(239, 68, 68)); // Kırmızı Çizgi
            maliyetSeries.setMarker(org.knowm.xchart.style.markers.SeriesMarkers.NONE); // Marker gizle
            
            // Kullanıcı nereden satın aldığını ve şu anda fiyatın altında mı üstünde mi olduğunu çok net görür
        }

        XChartPanel<org.knowm.xchart.XYChart> chartPanel = new XChartPanel<>(hisseChart);
        dialog.add(chartPanel);
        dialog.setVisible(true);
    }
}
