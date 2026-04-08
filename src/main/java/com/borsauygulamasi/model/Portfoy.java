package com.borsauygulamasi.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Portfoy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "kullanici_id")
    private Kullanici kullanici;

    @ManyToOne
    @JoinColumn(name = "hisse_id")
    private Hisse hisse;

    private Integer adet;
    private Double alimMaliyeti;

    public Portfoy() {
    }

    public Portfoy(Kullanici kullanici, Hisse hisse, Integer adet, Double alimMaliyeti) {
        this.kullanici = kullanici;
        this.hisse = hisse;
        this.adet = adet;
        this.alimMaliyeti = alimMaliyeti;
    }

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