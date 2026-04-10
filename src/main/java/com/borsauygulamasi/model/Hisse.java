package com.borsauygulamasi.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * Hisse (Stock) modeli, piyasadaki bir hisse senedinin veritabanındaki karşılığıdır.
 * Şirketin adını, sembolünü (Borsa Kodu) ve güncel fiyatını tutar.
 */
@Entity
public class Hisse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Veritabanındaki benzersiz kimlik numarası (Otomatik artar)

    private String sembol; // Hissenin Borsa Sembolü (Örn: THYAO, ASELS)
    private String sirketAdi; // Hissenin ait olduğu Şirket Adı
    private Double guncelFiyat; // Hissenin o anki piyasa değeri / fiyatı

    public Hisse() {
        // JPA/Hibernate'in veritabanından veri çekerken sınıfı yaratabilmesi için boş kurucu metod zorunludur.
    }

    public Hisse(String sembol, String sirketAdi, Double guncelFiyat) {
        this.sembol = sembol;
        this.sirketAdi = sirketAdi;
        this.guncelFiyat = guncelFiyat;
    }

    // Aşağıdaki kısımlar alanlara (değişkenlere) erişmek ve onları ayarlamak için Get / Set metodlarıdır:

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSembol() {
        return sembol;
    }

    public void setSembol(String sembol) {
        this.sembol = sembol;
    }

    public String getSirketAdi() {
        return sirketAdi;
    }

    public void setSirketAdi(String sirketAdi) {
        this.sirketAdi = sirketAdi;
    }

    public Double getGuncelFiyat() {
        return guncelFiyat;
    }

    public void setGuncelFiyat(Double guncelFiyat) {
        this.guncelFiyat = guncelFiyat;
    }
}