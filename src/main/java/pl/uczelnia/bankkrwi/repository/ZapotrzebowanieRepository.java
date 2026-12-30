package pl.uczelnia.bankkrwi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pl.uczelnia.bankkrwi.model.Zapotrzebowanie;
import pl.uczelnia.bankkrwi.model.enums.StatusZapotrzebowania;
import java.util.List;

public interface ZapotrzebowanieRepository extends JpaRepository<Zapotrzebowanie, Long> {

    List<Zapotrzebowanie> findBySzpitalEmailOrderByDataZlozeniaDesc(String email);

    @Query("""
        SELECT z FROM Zapotrzebowanie z
        ORDER BY CASE z.pilnosc
            WHEN pl.uczelnia.bankkrwi.model.enums.Pilnosc.KRYTYCZNA THEN 1
            WHEN pl.uczelnia.bankkrwi.model.enums.Pilnosc.PILNA THEN 2
            ELSE 3
        END ASC, z.dataZlozenia ASC
    """)
    List<Zapotrzebowanie> wszystkieWedlugPilnosci();

    long countByStatus(StatusZapotrzebowania status);
}
