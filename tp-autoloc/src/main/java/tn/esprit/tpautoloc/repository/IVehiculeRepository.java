package tn.esprit.tpautoloc.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.tpautoloc.domain.Vehicule;
import tn.esprit.tpautoloc.domain.enums.CategorieVehicule;
import tn.esprit.tpautoloc.domain.enums.StatutVehicule;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {
    List<Vehicule> findByAgenceVille(String ville);

    List<Vehicule> findByStatutAndAgence_Id(StatutVehicule statut, Long agenceId);

    Page<Vehicule> findByStatut(StatutVehicule statut, Pageable pageable);

    List<Vehicule> findByAgence_VilleAndCategorie(String ville, CategorieVehicule categorie);

    boolean existsByIdAndStatut(Long vehiculeId, StatutVehicule statut);

    long countByStatut(StatutVehicule statut);

    List<Vehicule> findByTarifJournalierLessThan(BigDecimal tarif);

    List<Vehicule> findByTarifJournalierGreaterThan(BigDecimal tarif);

    List<Vehicule> findAllByOrderByTarifJournalierAsc();

    // ---- Partie II — JPQL ----

    // 7.1 : véhicules DISPONIBLES d'une ville/catégorie, sans réservation active (EN_ATTENTE/CONFIRMEE)
    // qui chevauche [dateDebut, dateFin]. Bornes qui se touchent = pas de chevauchement
    // (une réservation qui finit le jour où la nouvelle commence ne bloque pas).
    @Query("""
            SELECT v FROM Vehicule v
            WHERE v.agence.ville = :ville
              AND v.categorie = :categorie
              AND v.statut = tn.esprit.tpautoloc.domain.enums.StatutVehicule.DISPONIBLE
              AND NOT EXISTS (
                  SELECT r FROM Reservation r
                  WHERE r.vehicule = v
                    AND r.statut IN (tn.esprit.tpautoloc.domain.enums.StatutReservation.EN_ATTENTE,
                                     tn.esprit.tpautoloc.domain.enums.StatutReservation.CONFIRMEE)
                    AND r.dateDebut < :dateFin
                    AND r.dateFin > :dateDebut)
            """)
    List<Vehicule> rechercherVehiculesDisponibles(
            @Param("ville") String ville,
            @Param("categorie") CategorieVehicule categorie,
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin);

    // 7.2 : véhicules LOUE dont une réservation CONFIRMEE est terminée (dateFin <= aujourd'hui) → à libérer
    @Query("""
            SELECT DISTINCT r.vehicule FROM Reservation r
            WHERE r.statut = tn.esprit.tpautoloc.domain.enums.StatutReservation.CONFIRMEE
              AND r.dateFin <= :aujourdhui
              AND r.vehicule.statut = tn.esprit.tpautoloc.domain.enums.StatutVehicule.LOUE
            """)
    List<Vehicule> trouverVehiculesAReleaser(@Param("aujourdhui") LocalDate aujourdhui);
}