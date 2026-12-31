package dev.xpotato.mc.materials;

import java.util.Objects;

/** Batch quantities in kg. Moisture here is wet basis, not dry-basis lumber moisture. */
public record Timber(Species species, double dryKg, double waterKg) {
    public enum Species { UNSPECIFIED, OAK, UBAME_OAK, SUGI, EUROPEAN_BEECH, SILVER_FIR,
        LARCH, ALDER, MULBERRY, GINKGO, EUCALYPTUS, KAYA, RED_PINE, JAPANESE_MAPLE, KAPOK, UMBRELLA_THORN }
    public enum Finish { FURNACE, KILN_SEALED, KILN_REFINED_ASH_QUENCHED }
    public enum Product { CHARCOAL, BLACK_CHARCOAL, WHITE_CHARCOAL }
    public record Assessment(Product product, boolean premiumCandidate) {}

    public Timber {
        Objects.requireNonNull(species);
        if (!(dryKg > 0) || waterKg < 0 || !Double.isFinite(dryKg + waterKg))
            throw new IllegalArgumentException("invalid timber mass");
    }

    public double wetFraction() { return waterKg / (dryKg + waterKg); }
    /** Conventional dry-basis moisture ratio. May exceed one for fresh timber. */
    public double dryBasisMoisture() { return waterKg / dryKg; }

    public static Timber fromWetMass(Species species, double wetKg, double dryBasisMoisture) {
        if (!Double.isFinite(dryBasisMoisture) || dryBasisMoisture < 0)
            throw new IllegalArgumentException("dry-basis moisture");
        double dry = wetKg / (1 + dryBasisMoisture);
        return new Timber(species, dry, wetKg - dry);
    }

    public Timber removeWater(double kg) {
        if (!(kg >= 0 && kg <= waterKg)) throw new IllegalArgumentException("water");
        return new Timber(species, dryKg, waterKg - kg);
    }

    /** Classifies a completed process. The 15% threshold is a game tuning value. */
    public Assessment assess(Finish completed) {
        return switch (completed) {
            case FURNACE -> new Assessment(Product.CHARCOAL, false);
            case KILN_SEALED -> new Assessment(Product.BLACK_CHARCOAL, false);
            case KILN_REFINED_ASH_QUENCHED -> new Assessment(Product.WHITE_CHARCOAL,
                    species == Species.UBAME_OAK && wetFraction() <= 0.15);
        };
    }
}
