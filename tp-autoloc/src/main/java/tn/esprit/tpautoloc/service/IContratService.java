package tn.esprit.tpautoloc.service;

import java.time.LocalDate;
import java.util.List;
import tn.esprit.tpautoloc.web.dto.ChiffreAffaireAgenceDTO;
import tn.esprit.tpautoloc.web.dto.ContratDTO;

public interface IContratService {
    ContratDTO create(ContratDTO dto);
    default ContratDTO creer(ContratDTO dto) {
        return create(dto);
    }

    ContratDTO findById(Long id);
    default ContratDTO obtenirParId(Long id) {
        return findById(id);
    }

    List<ContratDTO> findAll();
    default List<ContratDTO> listerTous() {
        return findAll();
    }

    ContratDTO update(Long id, ContratDTO dto);
    void deleteById(Long id);

    // Atelier 8 — JPQL
    List<ChiffreAffaireAgenceDTO> chiffreAffaireParAgence();
    List<ContratDTO> trouverContratsAEcheanceProche(LocalDate aujourdhui, LocalDate dateLimite);
}
