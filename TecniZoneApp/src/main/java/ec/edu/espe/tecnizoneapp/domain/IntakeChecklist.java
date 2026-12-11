package ec.edu.espe.tecnizoneapp.domain;

/**
 * PB-04: warranty and physical condition checks made when the device is
 * received. A repair is covered by warranty only when the device still
 * has a valid warranty and shows no physical damage.
 *
 * @author CodeX3Team, @ESPE
 */
public record IntakeChecklist(
        boolean underWarranty,
        boolean hasPhysicalDamage,
        boolean includesAccessories) {

    public static final String COVERED_BY_WARRANTY = "Garantia";
    public static final String PAID_SERVICE = "Pagado";

    public boolean isCoveredByWarranty() {

        return underWarranty && !hasPhysicalDamage;
    }

    public String serviceType() {

        return isCoveredByWarranty()
                ? COVERED_BY_WARRANTY
                : PAID_SERVICE;
    }
}
