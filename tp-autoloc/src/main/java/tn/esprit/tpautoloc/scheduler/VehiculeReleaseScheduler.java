package tn.esprit.tpautoloc.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.tpautoloc.domain.Reservation;
import tn.esprit.tpautoloc.domain.Vehicule;
import tn.esprit.tpautoloc.domain.enums.StatutReservation;
import tn.esprit.tpautoloc.domain.enums.StatutVehicule;
import tn.esprit.tpautoloc.repository.IReservationRepository;
import tn.esprit.tpautoloc.repository.IVehiculeRepository;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class VehiculeReleaseScheduler {
    private final IVehiculeRepository vehiculeRepository;
    private final IReservationRepository reservationRepository;
    @Scheduled(cron = "0 * * * * *")
    @Transactional
    public void libererVehicules() {
        LocalDate aujourdhui = LocalDate.now(java.time.ZoneId.systemDefault());
        List<Vehicule> vehicules =
                vehiculeRepository.trouverVehiculesAReleaser(aujourdhui);
        for (Vehicule vehicule : vehicules) {
            vehicule.setStatut(StatutVehicule.DISPONIBLE);
            vehiculeRepository.save(vehicule);
            List<Reservation> reservations =
                    reservationRepository.findByVehicule_IdAndStatutNot(
                            vehicule.getId(), StatutReservation.ANNULEE);
            for (Reservation r : reservations) {
                if (r.getStatut() == StatutReservation.CONFIRMEE
                        && r.getDateFin().isBefore(aujourdhui)) {
                    r.setStatut(StatutReservation.TERMINEE);
                    reservationRepository.save(r);
                }
            }
            log.info("[SCHEDULER] Vehicule {} libere",
                    vehicule.getImmatriculation());
        }
        log.info("[SCHEDULER] {} vehicule(s) libere(s)",
                vehicules.size());
    }
}