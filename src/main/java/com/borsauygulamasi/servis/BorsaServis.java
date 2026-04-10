package com.borsauygulamasi.servis;

import com.borsauygulamasi.depo.HisseDepo;
import com.borsauygulamasi.depo.KullaniciDepo;
import com.borsauygulamasi.depo.PortfoyDepo;
import com.borsauygulamasi.model.Hisse;
import com.borsauygulamasi.model.Kullanici;
import com.borsauygulamasi.model.Portfoy;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BorsaServis {

    @Autowired
    private KullaniciDepo kullaniciDepo;

    @Autowired
    private HisseDepo hisseDepo;

    @Autowired
    private PortfoyDepo portfoyDepo;

    @PostConstruct
    public void initData() {
        if (kullaniciDepo.count() == 0) {
            Kullanici kullanici = new Kullanici("Test Kullanıcısı", 10000.0);
            kullaniciDepo.save(kullanici);

            hisseDepo.save(new Hisse("THYAO", "Türk Hava Yolları", 280.50));
            hisseDepo.save(new Hisse("ASELS", "Aselsan", 55.20));
            hisseDepo.save(new Hisse("GARAN", "Garanti Bankası", 75.30));
            hisseDepo.save(new Hisse("TUPRS", "Tüpraş", 160.40));
            hisseDepo.save(new Hisse("KCHOL", "Koç Holding", 185.00));
        }
    }

    public Kullanici getKullanici(Long id) {
        return kullaniciDepo.findById(id).orElse(null);
    }

    public List<Hisse> getTumHisseler() {
        return hisseDepo.findAll();
    }

    public Hisse getHisse(Long id) {
        return hisseDepo.findById(id).orElse(null);
    }

    public List<Portfoy> getKullaniciPortfoyu(Long kullaniciId) {
        return portfoyDepo.findByKullaniciId(kullaniciId);
    }

    @Transactional
    public String hisseAl(Long kullaniciId, Long hisseId, Integer adet) {
        if (adet == null || adet <= 0) return "Geçersiz adet.";
        
        Kullanici kullanici = kullaniciDepo.findById(kullaniciId).orElse(null);
        Hisse hisse = hisseDepo.findById(hisseId).orElse(null);

        if (kullanici == null || hisse == null) {
            return "Kullanıcı veya hisse bulunamadı.";
        }

        Double toplamMaliyet = hisse.getGuncelFiyat() * adet;

        if (kullanici.getBakiye() < toplamMaliyet) {
            return "Yetersiz bakiye!";
        }

        kullanici.setBakiye(kullanici.getBakiye() - toplamMaliyet);
        kullaniciDepo.save(kullanici);

        Portfoy mevcutPortfoy = portfoyDepo.findByKullaniciIdAndHisseId(kullaniciId, hisseId);
        if (mevcutPortfoy != null) {
            mevcutPortfoy.setAdet(mevcutPortfoy.getAdet() + adet);
            mevcutPortfoy.setAlimMaliyeti(hisse.getGuncelFiyat());
            portfoyDepo.save(mevcutPortfoy);
        } else {
            Portfoy yeniPortfoy = new Portfoy(kullanici, hisse, adet, hisse.getGuncelFiyat());
            portfoyDepo.save(yeniPortfoy);
        }

        return "Satın alma işlemi başarılı!";
    }

    @Transactional
    public String hisseSat(Long kullaniciId, Long hisseId, Integer adet) {
        if (adet == null || adet <= 0) return "Geçersiz adet.";

        Kullanici kullanici = kullaniciDepo.findById(kullaniciId).orElse(null);
        Hisse hisse = hisseDepo.findById(hisseId).orElse(null);
        Portfoy portfoy = portfoyDepo.findByKullaniciIdAndHisseId(kullaniciId, hisseId);

        if (kullanici == null || hisse == null || portfoy == null) {
            return "Portföyde bu hisse bulunamadı.";
        }

        if (portfoy.getAdet() < adet) {
            return "Yeterli hisse adedine sahip değilsiniz.";
        }

        Double kazanilanTutar = hisse.getGuncelFiyat() * adet;
        kullanici.setBakiye(kullanici.getBakiye() + kazanilanTutar);
        kullaniciDepo.save(kullanici);

        if (portfoy.getAdet().equals(adet)) {
            portfoyDepo.delete(portfoy);
        } else {
            portfoy.setAdet(portfoy.getAdet() - adet);
            portfoyDepo.save(portfoy);
        }

        return "Satış işlemi başarılı!";
    }

    // --- CANLI PİYASA SİMÜLATÖRÜ ---
    // Yahoo kütüphanesi bloklandığı için sistem her 5 saniyede bir fiyatları gerçekçi dalgalandırır.
    @org.springframework.scheduling.annotation.Scheduled(fixedRate = 5000)
    @Transactional
    public void canliPiyasaSimilatoru() {
        if (hisseDepo.count() > 0) {
            List<Hisse> hisseler = hisseDepo.findAll();
            java.util.Random rnd = new java.util.Random();
            for (Hisse h : hisseler) {
                // -0.015 ile +0.015 arasında rastgele bir değişim katsayısı
                double degisimOrani = -0.015 + (0.03 * rnd.nextDouble());
                double yeniFiyat = h.getGuncelFiyat() * (1.0 + degisimOrani);
                
                // Fiyatın saçma sapan seviyelere inmesini engelle (Minimum 1 ₺)
                if(yeniFiyat < 1.0) yeniFiyat = 1.0;

                h.setGuncelFiyat(yeniFiyat);
                hisseDepo.save(h);
            }
        }
    }
}
