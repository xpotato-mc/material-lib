package dev.xpotato.mc.materials;

import java.math.BigDecimal;
import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Read-only physical references. No game bindings, synthetic fixtures or network access.
 * RSC Fact box and Moran et al., Table A-19. Sources checked 2026-12-27.
 */
public final class ReferenceCatalog {
    private ReferenceCatalog() {}

    private static final Catalog CATALOG;
    private static final Map<String, URI> SOURCES;

    private static final Map<String, ThermalProperties> THERMAL;
    private static final String TABLE = "moran:table_a19";

    private record Element(int atomicNumber, String symbol, String name,
                           String gramsPerCubicCentimetre, String meltingKelvin) {}

    static {
        var specs = new HashMap<String, Catalog.Spec>();
        var sources = new HashMap<String, URI>();
        for (var e : List.of(
                new Element(12, "mg", "magnesium", "1.74", "923"),
                new Element(13, "al", "aluminium", "2.70", "933.473"),
                new Element(14, "si", "silicon",   "2.3296", "1687"),
                new Element(22, "ti", "titanium",  "4.506", "1943"),
                new Element(24, "cr", "chromium",  "7.15", "2180"),
                new Element(25, "mn", "manganese", "7.3", "1519"),
                new Element(26, "fe", "iron",      "7.87", "1811"),
                new Element(27, "co", "cobalt",    "8.86", "1768"),
                new Element(28, "ni", "nickel",    "8.90", "1728"),
                new Element(29, "cu", "copper",    "8.96", "1357.77"),
                new Element(30, "zn", "zinc",      "7.134", "692.677"),
                new Element(47, "ag", "silver",    "10.5", "1234.93"),
                new Element(50, "sn", "tin",       "7.287", "505.078"),
                new Element(74, "w", "tungsten",  "19.3", "3687"),
                new Element(79, "au", "gold",      "19.3", "1337.33"),
                new Element(82, "pb", "lead",      "11.3", "600.612"))) {
            String source = "rsc:" + e.name();
            String spec = "mat:" + e.symbol() + "_reference";
            URI uri = URI.create("https://periodic-table.rsc.org/element/" + e.atomicNumber() + "/" + e.name());
            var density = new BigDecimal(e.gramsPerCubicCentimetre()).movePointRight(3);
            var melting = new BigDecimal(e.meltingKelvin());
            var entry = new Catalog.Spec("mat:" + e.name(), Map.of(
                    "mat:density", new Catalog.Value(density, "kg/m3", "mat:solid_room_temperature", source),
                    "mat:melting_point", new Catalog.Value(melting, "K", "mat:element_phase_transition", source)));
            if (sources.putIfAbsent(source, uri) != null || specs.putIfAbsent(spec, entry) != null)
                throw new IllegalStateException("Duplicate reference " + spec);
        }
        sources.put(TABLE, URI.create("https://engineering.purdue.edu/ME300/Spring%202020/ME%20300%20Property%20Table%209ed.pdf#page=36"));
        // For existing elements, preserve the RSC room-temperature density and melting point.
        var thermal = new HashMap<String, ThermalProperties>();
        for (var row : List.of(
                new Row("al", "903", "237"),
                new Row("cu", "385", "401"),
                new Row("fe", "447", "80.2"),
                new Row("pb", "129", "35.3"),
                new Row("ag", "235", "429"),
                new Row("sn", "227", "66.6"),
                new Row("granite", "775", "2.79", "2630"),
                new Row("sand", "800", "0.27", "1520"),
                new Row("soil", "1840", "0.52", "2050"),
                new Row("plate_glass", "750", "1.4", "2500"),
                new Row("common_brick", "835", "0.72", "1920"),
                new Row("limestone", "810", "2.15", "2320"),
                new Row("softwood", "1380", "0.12", "510"),
                new Row("saturated_water", "4179", "0.613", "996.5"))) {
            String spec = "mat:" + row.id() + "_reference";
            var existing = specs.get(spec);
            if ((existing == null) != (row.density() != null))
                throw new IllegalStateException("Missing or duplicate density for " + spec);
            var props = new HashMap<String, Catalog.Value>();
            String condition = row.id().equals("saturated_water") ? "mat:saturated_liquid_300k" : "mat:solid_300k";
            if (existing != null) props.putAll(existing.properties());
            else props.put("mat:density", new Catalog.Value(new BigDecimal(row.density()), "kg/m3", condition, TABLE));
            var heat = new BigDecimal(row.specificHeat());
            var conductivity = new BigDecimal(row.conductivity());
            props.put("mat:specific_heat", new Catalog.Value(heat, "J/(kg*K)", condition, TABLE));
            props.put("mat:thermal_conductivity", new Catalog.Value(conductivity, "W/(m*K)", condition, TABLE));
            specs.put(spec, new Catalog.Spec(existing == null ? "mat:" + row.id() : existing.material(), props));
            if (thermal.putIfAbsent(spec, new ThermalProperties(heat.doubleValue(), conductivity.doubleValue())) != null)
                throw new IllegalStateException("Duplicate thermal property pair for " + spec);
        }
        THERMAL = Map.copyOf(thermal);
        SOURCES = Map.copyOf(sources);
        CATALOG = new Catalog(3, specs);
    }

    private record Row(String id, String specificHeat, String conductivity, String density) {
        Row(String id, String specificHeat, String conductivity) { this(id, specificHeat, conductivity, null); }
    }

    static Optional<ThermalProperties> thermal(String spec) {
        return Optional.ofNullable(THERMAL.get(spec));
    }

    /** A shared immutable snapshot. Revisions are local to this catalog. */
    public static Catalog catalog() { return CATALOG; }

    /** Resolves a reference value's source ID to its table, without fetching the page. */
    public static Optional<URI> sourceUrl(String sourceId) {
        return Optional.ofNullable(SOURCES.get(sourceId));
    }
}
