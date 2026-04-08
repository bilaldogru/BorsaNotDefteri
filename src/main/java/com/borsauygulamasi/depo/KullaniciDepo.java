package com.borsauygulamasi.depo;

import com.borsauygulamasi.model.Kullanici;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface KullaniciDepo extends JpaRepository<Kullanici, Long> {
}
