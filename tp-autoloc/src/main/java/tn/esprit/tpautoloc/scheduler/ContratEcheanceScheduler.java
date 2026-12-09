package tn.esprit.tpautoloc.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tn.esprit.tpautoloc.config.AgenceGlobalConfig;
import tn.esprit.tpautoloc.domain.Contrat;
import tn.esprit.tpautoloc.repository.IContratRepository;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class ContratEcheanceScheduler {
    private final IContratRepository contratRepository;
    @Scheduled(cron = "0 * * * * *")
    public void alerterContratsAEcheance() {
        int seuilHeures =
                AgenceGlobalConfig.getInstance()
                        .getSeuilAlerteEcheanceHeures();
        LocalDate aujourdhui = LocalDate.now(java.time.ZoneId.systemDefault());
        LocalDate dateLimite = aujourdhui.plusDays(
                Math.max(seuilHeures / 24, 1)
        );
        List<Contrat> contrats =
                contratRepository.trouverContratsAEcheanceProche(
                        aujourdhui, dateLimite
                );
        contrats.forEach(c -> log.warn("[ALERTE ECHEANCE] Contrat #{} - reservation #{} - seuil {}h",
                c.getId(), c.getReservation().getId(), seuilHeures
        ));
        log.info("[SCHEDULER] {} contrat(s) detecte(s)", contrats.size());
    }
}