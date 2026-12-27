package dev.xpotato.mc.materials;

import java.util.Optional;

/** Constant specific heat and conductivity at one material condition, in SI units. */
public record ThermalProperties(double specificHeatJPerKgK, double conductivityWPerMK) {
    public ThermalProperties {
        positive(specificHeatJPerKgK, "specific heat");
        positive(conductivityWPerMK, "conductivity");
    }

    /** Shared 300 K reference pair. No fallback to a similar material or to game estimates. */
    public static Optional<ThermalProperties> reference(String spec) {
        return ReferenceCatalog.thermal(spec);
    }

    /** Sensible heat capacity for the given mass, excluding phase changes. */
    public double heatCapacityJPerK(double massKg) {
        return positive(positive(massKg, "mass") * specificHeatJPerKgK, "heat capacity");
    }

    /** Through-plane conduction in a uniform slab. No contact, convection or radiation term. */
    public double resistanceKPerW(double thicknessM, double areaM2) {
        positive(thicknessM, "thickness");
        positive(areaM2, "area");
        return positive(thicknessM / (conductivityWPerMK * areaM2), "thermal resistance");
    }

    private static double positive(double value, String name) {
        if (!Double.isFinite(value) || value <= 0)
            throw new IllegalArgumentException("Expected finite positive " + name);
        return value;
    }
}
