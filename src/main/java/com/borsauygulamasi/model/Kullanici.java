package com.borsauygulamasi.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * Kullanıcı modeli, sistemi kullanan kişinin bilgilerini tutar.
 * Kimlik numarası, sistemdeki kullanıcı adı ve işlem yapabileceği "bakiye" bilgisini saklar.
 */
@Entity
public class Kullanici {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Veritabanındaki benzersiz kullanıcı kimliği (Otomatik artar)

    private String kullaniciAdi; // Sisteme kayıtlı isim
    private Double bakiye; // Kullanıcının hesabındaki güncel para miktarı

    public Kullanici() {
        // JPA/Hibernate kurucu metodu
    }

    public Kullanici(String kullaniciAdi, Double bakiye) {
        this.kullaniciAdi = kullaniciAdi;
        this.bakiye = bakiye;
    }

    // Get ve Set metodları:

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getKullaniciAdi() {
        return kullaniciAdi;
    }

    public void setKullaniciAdi(String kullaniciAdi) {
        this.kullaniciAdi = kullaniciAdi;
    }

    public Double getBakiye() {
        return bakiye;
    }

    public void setBakiye(Double bakiye) {
        this.bakiye = bakiye; // Bakiye değiştirme/güncelleme işleminde kullanılır
    }
}