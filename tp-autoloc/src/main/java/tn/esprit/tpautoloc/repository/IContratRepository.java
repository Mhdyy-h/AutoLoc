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

    // 9.1 : CA par agence = SUM(montantTotal) des contrats valides (valide = true),
    // l'agence étant celle du véhicule de la réservation liée au contrat.
    @Query("""
            SELECT new tn.esprit.tpautoloc.web.dto.ChiffreAffaireAgenceDTO(
                a.idAgence, a.nom, CAST(SUM(c.montantTotal) AS BigDecimal))
            FROM Contrat c JOIN c.reservation r JOIN r.vehicule v JOIN v.agence a
            WHERE c.valide = true
            GROUP BY a.idAgence, a.nom
            ORDER BY SUM(c.montantTotal) DESC
            """)
    List<ChiffreAffaireAgenceDTO> chiffreAffaireParAgence();

    // 9.2 : Contrat n'a pas de date d'échéance → on retient la date de fin
    // de la réservation associée comme échéance du contrat.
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
