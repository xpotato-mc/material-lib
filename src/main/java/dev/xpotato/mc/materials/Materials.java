package dev.xpotato.mc.materials;

import java.util.*;

/** Read-only SI reference data. Item binding belongs to the consuming mod. */
public final class Materials {
    private Materials() {}
    public enum Property {
        DENSITY, MELTING_POINT, SPECIFIC_HEAT, THERMAL_CONDUCTIVITY, ELASTIC_MODULUS,
        RESISTIVITY, RADIAL_SHRINKAGE, TANGENTIAL_SHRINKAGE, MOHS_MIN, MOHS_MAX, IDEAL_METAL_FRACTION,
        COMPRESSIVE_STRENGTH_MIN, COMPRESSIVE_STRENGTH_MAX, FLEXURAL_STRENGTH_MIN, FLEXURAL_STRENGTH_MAX,
        OPEN_POROSITY_MIN, OPEN_POROSITY_MAX, WATER_ABSORPTION_MIN, WATER_ABSORPTION_MAX;
        public String id() { return "mat:" + name().toLowerCase(Locale.ROOT); }
    }
    private static final Catalog DATA = ReferenceCatalog.catalog();
    private static final List<String> IDS = DATA.specs().keySet().stream().sorted().toList();

    /** All reference spec IDs, sorted and immutable. */
    public static List<String> ids() { return IDS; }
    /** IDs with a measurement for the requested property. */
    public static List<String> with(Property property) {
        Objects.requireNonNull(property);
        return IDS.stream().filter(id -> lookup(id, property).isPresent()).toList();
    }
    /** Empty if the spec or property is unknown. Never substitutes zero. */
    public static Optional<Catalog.Value> lookup(String spec, Property property) {
        return DATA.lookup(Objects.requireNonNull(spec), property.id());
    }
}
