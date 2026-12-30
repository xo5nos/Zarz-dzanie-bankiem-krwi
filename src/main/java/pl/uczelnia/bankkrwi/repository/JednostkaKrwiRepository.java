package pl.uczelnia.bankkrwi.repository;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pl.uczelnia.bankkrwi.model.JednostkaKrwi;
import pl.uczelnia.bankkrwi.model.enums.GrupaKrwi;
import pl.uczelnia.bankkrwi.model.enums.StatusJednostki;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface JednostkaKrwiRepository extends JpaRepository<JednostkaKrwi, Long> {

      @Query("""
        SELECT j FROM JednostkaKrwi j
        WHERE (:grupa IS NULL OR j.grupaKrwi = :grupa)
          AND (:status IS NULL OR j.status = :status)
          AND LOWER(j.kodWoreczka) LIKE LOWER(CONCAT('%', :fraza, '%'))
    """)
    List<JednostkaKrwi> szukaj(
        @Param("grupa") GrupaKrwi grupa,
        @Param("status") StatusJednostki status,
        @Param("fraza") String fraza,
        Sort sortowanie
    );

    Optional<JednostkaKrwi> findByKodWoreczka(String kodWoreczka);

    List<JednostkaKrwi> findByGrupaKrwiAndStatusAndDataWaznosciAfterOrderByDataWaznosciAsc(
        GrupaKrwi grupaKrwi, StatusJednostki status, LocalDate dzis
    );

    long countByGrupaKrwiAndStatus(GrupaKrwi grupaKrwi, StatusJednostki status);

    long countByStatusAndDataWaznosciBetween(StatusJednostki status, LocalDate odDnia, LocalDate doDnia);

    long countByDonacjaDawcaIdAndStatusIn(Long dawcaId, List<StatusJednostki> statusy);

    long countByStatus(StatusJednostki status);
}
