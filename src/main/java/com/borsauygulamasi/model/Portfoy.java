package com.borsauygulamasi.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

/**
 * Portföy modeli, Kullanıcı ile Hisse arasındaki sahiplik ilişkisini (hangi kullanıcı hangi hisseden ne kadar aldı) tutar.
 */
@Entity
public class Portfoy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Her portföy kaydı için üretilen benzersiz numara

    // ManyToOne (Çoğa - Bir) ilişkisi: Birden fazla portföy kaydı tek bir kullanıcıya ait olabilir.
    @ManyToOne
    @JoinColumn(name = "kullanici_id") // Veritabanı tablosundaki ilişki sütununun adı
    private Kullanici kullanici;

    // ManyToOne (Çoğa - Bir) ilişkisi: Birden fazla portföy kaydı tek bir hisseye ait olabilir.
    @ManyToOne
    @JoinColumn(name = "hisse_id")
    private Hisse hisse;

    private Integer adet; // Kullanıcının bu hisseden kaç tane sahip olduğu
    private Double alimMaliyeti; // Hissenin alındığı sıradaki fiyatı (maliyet hesaplamak için)

    public Portfoy() {
        // JPA/Hibernate kurucu metodu
    }

    public Portfoy(Kullanici kullanici, Hisse hisse, Integer adet, Double alimMaliyeti) {
        this.kullanici = kullanici;
        this.hisse = hisse;
        this.adet = adet;
        this.alimMaliyeti = alimMaliyeti;
    }

    // Get ve Set metodları:

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Kullanici getKullanici() {
        return kullanici;
    }

    public void setKullanici(Kullanici kullanici) {
        this.kullanici = kullanici;
    }

    public Hisse getHisse() {
        return hisse;
    }

    public void setHisse(Hisse hisse) {
        this.hisse = hisse;
    }

    public Integer getAdet() {
        return adet;
    }

    public void setAdet(Integer adet) {
        this.adet = adet;
    }

    public Double getAlimMaliyeti() {
        return alimMaliyeti;
    }

    public void setAlimMaliyeti(Double alimMaliyeti) {
        this.alimMaliyeti = alimMaliyeti;
    }
}