package dev.xpotato.mc.materials;

/** Absolute amounts in an edible portion. Fibre belongs to carbohydrates. */
public record FoodPortion(double massKg, double waterKg, double proteinKg, double fatKg,
                          double carbohydrateKg, double fibreKg, double energyJ) {
    public FoodPortion {
        if (!Double.isFinite(massKg) || massKg<=0 || !Double.isFinite(energyJ) || energyJ<0
                || !(waterKg>=0 && proteinKg>=0 && fatKg>=0 && carbohydrateKg>=fibreKg && fibreKg>=0)
                || !Double.isFinite(waterKg+proteinKg+fatKg+carbohydrateKg)
                || waterKg+proteinKg+fatKg+carbohydrateKg > massKg+4*Math.ulp(massKg))
            throw new IllegalArgumentException("Invalid edible portion");
    }

    /** MEXT 06212, raw unpeeled carrot root. Never infer mass from stack size. */
    public static FoodPortion rawCarrot(double edibleKg) {
        return new FoodPortion(edibleKg, .891*edibleKg, .007*edibleKg, .002*edibleKg,
                .093*edibleKg, .028*edibleKg, 1490000*edibleKg);
    }

    /** Ideal drying without solids loss. Press juice requires a separate solids balance. */
    public FoodPortion removeWater(double kg) {
        if (!(kg>=0 && kg<=waterKg)) throw new IllegalArgumentException("Invalid water removal");
        return new FoodPortion(massKg-kg,waterKg-kg,proteinKg,fatKg,carbohydrateKg,fibreKg,energyJ);
    }
}
