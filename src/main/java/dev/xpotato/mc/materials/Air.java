package dev.xpotato.mc.materials;

/** Moist ideal gas. The caller supplies the local water vapour partial pressure. */
public final class Air {
    private Air() {}

    public static double densityKgPerM3(double kelvin, double pressurePa, double vapourPa) {
        if (!Double.isFinite(kelvin) || kelvin <= 0 || !Double.isFinite(pressurePa)
                || !Double.isFinite(vapourPa) || vapourPa < 0 || vapourPa >= pressurePa)
            throw new IllegalArgumentException("Invalid gas state");
        double density = ((pressurePa - vapourPa) / 287.05 + vapourPa / 461.5) / kelvin;
        if (!Double.isFinite(density) || density <= 0) throw new IllegalArgumentException("Density out of range");
        return density;
    }
}
