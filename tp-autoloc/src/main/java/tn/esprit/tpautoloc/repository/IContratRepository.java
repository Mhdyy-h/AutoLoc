package tn.esprit.tpautoloc.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.tpautoloc.domain.Contrat;
import tn.esprit.tpautoloc.web.dto.ChiffreAffaireAgenceDTO;

public interface IContratRepository extends JpaRepository<Contrat, Long> {

    // ---- Partie II — JPQL ----


    @Query("""
            SELECT new tn.esprit.tpautoloc.web.dto.ChiffreAffaireAgenceDTO(
                a.idAgence, a.nom, CAST(SUM(c.montantTotal) AS BigDecimal))
            FROM Contrat c JOIN c.reservation r JOIN r.vehicule v JOIN v.agence a
            WHERE c.valide = true
            GROUP BY a.idAgence, a.nom
            ORDER BY SUM(c.montantTotal) DESC
            """)
    List<ChiffreAffaireAgenceDTO> chiffreAffaireParAgence();


    @Query("""
            SELECT c FROM Contrat c
            WHERE c.valide = true
              AND c.reservation.dateFin BETWEEN :aujourdhui AND :dateLimite
            ORDER BY c.reservation.dateFin
            """)
    List<Contrat> trouverContratsAEcheanceProche(
            @Param("aujourdhui") LocalDate aujourdhui,
            @Param("dateLimite") LocalDate dateLimite);
}
