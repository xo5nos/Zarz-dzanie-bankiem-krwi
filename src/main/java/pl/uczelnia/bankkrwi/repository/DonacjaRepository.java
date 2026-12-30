package pl.uczelnia.bankkrwi.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pl.uczelnia.bankkrwi.dto.PozycjaRankinguDto;
import pl.uczelnia.bankkrwi.model.Donacja;
import java.time.LocalDate;
import java.util.List;

public interface DonacjaRepository extends JpaRepository<Donacja, Long> {

    List<Donacja> findAllByOrderByDataDonacjiDesc();

    @Query("SELECT COALESCE(SUM(d.objetoscMl), 0) FROM Donacja d WHERE d.badanieZaliczone = true")
    long sumaMl();

    @Query("SELECT COALESCE(SUM(d.objetoscMl), 0) FROM Donacja d WHERE d.dawca.id = :dawcaId AND d.badanieZaliczone = true")
    long sumaMlDawcy(@Param("dawcaId") Long dawcaId);

    @Query("""
        SELECT new pl.uczelnia.bankkrwi.dto.PozycjaRankinguDto(
            d.dawca.id, d.dawca.nazwa, d.dawca.grupaKrwi, SUM(d.objetoscMl), COUNT(d)
        )
        FROM Donacja d
        WHERE d.badanieZaliczone = true AND (:odKiedy IS NULL OR d.dataDonacji >= :odKiedy)
        GROUP BY d.dawca.id, d.dawca.nazwa, d.dawca.grupaKrwi
        ORDER BY SUM(d.objetoscMl) DESC
    """)
    List<PozycjaRankinguDto> rankingDawcow(@Param("odKiedy") LocalDate odKiedy, Pageable limit);

    long countByDawcaId(Long dawcaId);

    long countByDawcaIdAndBadanieZaliczoneFalse(Long dawcaId);

    long countByBadanieZaliczone(boolean badanieZaliczone);
}
