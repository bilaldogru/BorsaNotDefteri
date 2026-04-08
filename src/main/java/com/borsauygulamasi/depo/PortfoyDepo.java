package com.borsauygulamasi.depo;

import com.borsauygulamasi.model.Portfoy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PortfoyDepo extends JpaRepository<Portfoy, Long> {
    List<Portfoy> findByKullaniciId(Long kullaniciId);
    Portfoy findByKullaniciIdAndHisseId(Long kullaniciId, Long hisseId);
}
