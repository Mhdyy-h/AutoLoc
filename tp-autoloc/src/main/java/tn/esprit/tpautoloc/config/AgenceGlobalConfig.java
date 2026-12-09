package tn.esprit.tpautoloc.config;
import java.math.BigDecimal;
public final class AgenceGlobalConfig {
    private static volatile AgenceGlobalConfig instance;
    private final BigDecimal tarifPenaliteRetardParJour;
    private final int seuilAlerteEcheanceHeures;

    private AgenceGlobalConfig() {
        this.tarifPenaliteRetardParJour = new BigDecimal("25.00");
        this.seuilAlerteEcheanceHeures = 48;
    }

    public static AgenceGlobalConfig getInstance() {
        AgenceGlobalConfig resultat = instance;
        if (resultat == null) {
            synchronized (AgenceGlobalConfig.class) {
                resultat = instance;
                if (resultat == null) {
                    instance = resultat = new AgenceGlobalConfig();
                }
            }
        }
        return resultat;
    }

    public BigDecimal getTarifPenaliteRetardParJour() {
        return tarifPenaliteRetardParJour;
    }

    public int getSeuilAlerteEcheanceHeures() {
        return seuilAlerteEcheanceHeures;
    }
}

