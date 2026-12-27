package dev.xpotato.mc.materials;

/** Cross-section means; no assumption of a rectangular bed or of available shaft power. */
public record FlowSection(double wettedAreaM2, double dischargeM3PerS) {
    public FlowSection {
        if (!(wettedAreaM2 > 0) || !(dischargeM3PerS >= 0) || !Double.isFinite(wettedAreaM2)
                || !Double.isFinite(dischargeM3PerS / wettedAreaM2))
            throw new IllegalArgumentException("invalid river section");
    }
    public double speedMPerS() { return dischargeM3PerS / wettedAreaM2; }
}
