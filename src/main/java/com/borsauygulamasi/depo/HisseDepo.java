package com.borsauygulamasi.depo;

import com.borsauygulamasi.model.Hisse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HisseDepo extends JpaRepository<Hisse, Long> {
}
