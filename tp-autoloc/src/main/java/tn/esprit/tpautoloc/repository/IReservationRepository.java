package tn.esprit.tpautoloc.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.tpautoloc.domain.Reservation;
import tn.esprit.tpautoloc.domain.enums.StatutReservation;
import tn.esprit.tpautoloc.web.dto.TopClientDTO;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByClientIdClient(Long idClient);

    List<Reservation> findByVehicule_IdAndStatutNot(Long vehiculeId, StatutReservation statut);

    List<Reservation> findByStatut(StatutReservation statut);

    List<Reservation> findByDateDebutBetween(LocalDate debut, LocalDate fin);

    List<Reservation> findByDateFinAfter(LocalDate date);

    List<Reservation> findByStatutAndVehiculeAgenceId(StatutReservation statut, Long agenceId);

    boolean existsByVehicule_IdAndStatut(Long vehiculeId, StatutReservation statut);

    // ---- Partie II — JPQL ----

    // 8.1 : clients classés par nombre de réservations (décroissant). Limiter via PageRequest.of(0, 5).
    @Query("""
            SELECT new tn.esprit.tpautoloc.web.dto.TopClientDTO(c.idClient, c.nom, c.prenom, COUNT(r))
            FROM Reservation r JOIN r.client c
            GROUP BY c.idClient, c.nom, c.prenom
            ORDER BY COUNT(r) DESC
            """)
    List<TopClientDTO> topClients(Pageable pageable);
}