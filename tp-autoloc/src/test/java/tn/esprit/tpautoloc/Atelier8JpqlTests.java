package tn.esprit.tpautoloc;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.tpautoloc.domain.*;
import tn.esprit.tpautoloc.domain.enums.*;
import tn.esprit.tpautoloc.repository.*;
import tn.esprit.tpautoloc.web.dto.ChiffreAffaireAgenceDTO;
import tn.esprit.tpautoloc.web.dto.TopClientDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Exercice 10 — contrôles des requêtes JPQL (rollback après chaque test). */
@SpringBootTest
@Transactional
class Atelier8JpqlTests {

    @Autowired private IVehiculeRepository vehiculeRepository;
    @Autowired private IReservationRepository reservationRepository;
    @Autowired private IContratRepository contratRepository;
    @Autowired private IAgenceRepository agenceRepository;
    @Autowired private IClientRepository clientRepository;

    private static final String VILLE = "VilleJpqlTest";
    private static final LocalDate D1 = LocalDate.of(2030, 1, 10);
    private static final LocalDate D2 = LocalDate.of(2030, 1, 15);

    private Agence agence(String nom) {
        Agence a = new Agence();
        a.setNom(nom);
        a.setVille(VILLE);
        return agenceRepository.save(a);
    }

    private Vehicule vehicule(Agence a, StatutVehicule statut) {
        Vehicule v = new Vehicule();
        v.setImmatriculation("JPQL-" + System.nanoTime());
        v.setCategorie(CategorieVehicule.BERLINE);
        v.setStatut(statut);
        v.setTarifJournalier(new BigDecimal("90"));
        v.setAgence(a);
        return vehiculeRepository.save(v);
    }

    private Client client(String nom) {
        return clientRepository.save(Client.builder().nom(nom).prenom("Test").email(nom + "@jpql.test").build());
    }

    private Reservation reservation(Client c, Vehicule v, LocalDate debut, LocalDate fin, StatutReservation s) {
        return reservationRepository.save(Reservation.builder()
                .client(c).vehicule(v).dateDebut(debut).dateFin(fin).statut(s).build());
    }

    private void contrat(Reservation r, double montant, boolean valide) {
        Contrat c = new Contrat();
        c.setReservation(r);
        c.setMontantTotal(montant);
        c.setValide(valide);
        c.setDateSignature(r.getDateDebut());
        contratRepository.save(c);
    }

    private List<Long> disponibles(LocalDate debut, LocalDate fin) {
        return vehiculeRepository.rechercherVehiculesDisponibles(VILLE, CategorieVehicule.BERLINE, debut, fin)
                .stream().map(Vehicule::getIdVehicule).toList();
    }

    @Test
    void ex7_1_disponibilite_chevauchement_bornes_statuts() {
        Agence a = agence("AgJpql");
        Vehicule v = vehicule(a, StatutVehicule.DISPONIBLE);
        Vehicule enMaintenance = vehicule(a, StatutVehicule.MAINTENANCE);
        Client c = client("cliJpql");
        reservation(c, v, D1, D2, StatutReservation.CONFIRMEE);

        assertFalse(disponibles(D1.plusDays(2), D2.plusDays(2)).contains(v.getIdVehicule()), "chevauchement → exclu");
        assertTrue(disponibles(D2, D2.plusDays(3)).contains(v.getIdVehicule()), "bornes qui se touchent → disponible");
        assertTrue(disponibles(D2.plusDays(1), D2.plusDays(3)).contains(v.getIdVehicule()), "sans chevauchement → disponible");
        assertFalse(disponibles(D2.plusDays(1), D2.plusDays(3)).contains(enMaintenance.getIdVehicule()), "statut MAINTENANCE → exclu");

        // réservation annulée : ne bloque pas
        Vehicule v2 = vehicule(a, StatutVehicule.DISPONIBLE);
        reservation(c, v2, D1, D2, StatutReservation.ANNULEE);
        assertTrue(disponibles(D1, D2).contains(v2.getIdVehicule()));

        // aucun résultat
        assertTrue(vehiculeRepository.rechercherVehiculesDisponibles("VilleInexistanteJpql", CategorieVehicule.BERLINE, D1, D2).isEmpty());
    }

    @Test
    void ex7_2_vehicules_a_liberer() {
        Agence a = agence("AgJpql2");
        Vehicule loue = vehicule(a, StatutVehicule.LOUE);
        Client c = client("cliJpql2");
        reservation(c, loue, D1, D2, StatutReservation.CONFIRMEE);

        // dateFin dépassée → à libérer ; dateFin = aujourd'hui → pas encore
        assertTrue(vehiculeRepository.trouverVehiculesAReleaser(D2.plusDays(1)).stream()
                .anyMatch(v -> v.getIdVehicule().equals(loue.getIdVehicule())));
        assertTrue(vehiculeRepository.trouverVehiculesAReleaser(D2).stream()
                .noneMatch(v -> v.getIdVehicule().equals(loue.getIdVehicule())));

        // une autre réservation CONFIRMEE en cours → ne pas libérer
        reservation(c, loue, D2.plusDays(1), D2.plusDays(5), StatutReservation.CONFIRMEE);
        assertTrue(vehiculeRepository.trouverVehiculesAReleaser(D2.plusDays(2)).stream()
                .noneMatch(v -> v.getIdVehicule().equals(loue.getIdVehicule())));
    }

    @Test
    void ex8_1_top_clients_ordre_et_mapping() {
        Vehicule v = vehicule(agence("AgJpql3"), StatutVehicule.DISPONIBLE);
        Client gros = client("grosJpql");
        Client petit = client("petitJpql");
        for (int i = 0; i < 50; i++) {
            reservation(gros, v, D1.plusDays(i), D1.plusDays(i + 1), StatutReservation.TERMINEE);
        }
        reservation(petit, v, D1, D2, StatutReservation.TERMINEE);

        List<TopClientDTO> top = reservationRepository.topClients(PageRequest.of(0, 5));
        assertTrue(top.size() <= 5);
        TopClientDTO premier = top.get(0);
        assertEquals(gros.getIdClient(), premier.clientId());
        assertEquals("grosJpql", premier.nom());
        assertEquals(50L, premier.nombreReservations());
        for (int i = 1; i < top.size(); i++) {
            assertTrue(top.get(i - 1).nombreReservations() >= top.get(i).nombreReservations());
        }
    }

    @Test
    void ex9_1_chiffre_affaires_par_agence() {
        Agence a = agence("AgJpqlCA");
        Vehicule v = vehicule(a, StatutVehicule.DISPONIBLE);
        Client c = client("cliJpqlCA");
        contrat(reservation(c, v, D1, D2, StatutReservation.TERMINEE), 100.0, true);
        contrat(reservation(c, v, D2, D2.plusDays(2), StatutReservation.TERMINEE), 250.5, true);
        contrat(reservation(c, v, D2.plusDays(3), D2.plusDays(4), StatutReservation.ANNULEE), 999.0, false); // ignoré

        ChiffreAffaireAgenceDTO ca = contratRepository.chiffreAffaireParAgence().stream()
                .filter(d -> d.agenceId().equals(a.getIdAgence())).findFirst().orElseThrow();
        assertEquals("AgJpqlCA", ca.nomAgence());
        assertEquals(0, new BigDecimal("350.5").compareTo(ca.chiffreAffaires()));
    }

    @Test
    void ex9_2_contrats_echeance_proche() {
        Vehicule v = vehicule(agence("AgJpqlEch"), StatutVehicule.DISPONIBLE);
        Client c = client("cliJpqlEch");
        contrat(reservation(c, v, D1, D2, StatutReservation.CONFIRMEE), 100.0, true);

        assertEquals(1, contratRepository.trouverContratsAEcheanceProche(D2.minusDays(3), D2).stream()
                .filter(k -> k.getReservation().getDateFin().equals(D2)).count());
        assertTrue(contratRepository.trouverContratsAEcheanceProche(D2.plusDays(100), D2.plusDays(101)).stream()
                .noneMatch(k -> k.getReservation().getVehicule().getIdVehicule().equals(v.getIdVehicule())));
    }
}
