package dev.xpotato.mc.materials;

import java.math.BigDecimal;
import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Read-only physical references. No game bindings, synthetic fixtures or network access.
 * Source IDs and measurement conditions are stored with each value.
 */
public final class ReferenceCatalog {
    private ReferenceCatalog() {}

    private static final Catalog CATALOG;
    private static final Map<String, URI> SOURCES;

    private static final Map<String, ThermalProperties> THERMAL;
    private static final String TABLE = "moran:table_a19";

    private record Element(int atomicNumber, String symbol, String name,
                           String gramsPerCubicCentimetre, String meltingKelvin,
                           String specificHeat, String modulusGPa) {}

    static {
        var specs = new HashMap<String, Catalog.Spec>();
        var sources = new HashMap<String, URI>();
        for (var e : List.of(
                new Element(3, "li", "lithium", "0.534", "453.65", "3582", null),
                new Element(4, "be", "beryllium", "1.85", "1560", "1825", null),
                new Element(12, "mg", "magnesium", "1.74", "923", "1023", "44.7"),
                new Element(13, "al", "aluminium", "2.70", "933.473", null, "70.3"),
                new Element(14, "si", "silicon", "2.3296", "1687", "712", null),
                new Element(22, "ti", "titanium", "4.506", "1943", "524", "115.7"),
                new Element(23, "v", "vanadium", "6.0", "2183", "489", "127.6"),
                new Element(24, "cr", "chromium", "7.15", "2180", "449", "279.1"),
                new Element(25, "mn", "manganese", "7.3", "1519", "479", null),
                new Element(26, "fe", "iron", "7.87", "1811", null, null),
                new Element(27, "co", "cobalt", "8.86", "1768", "421", null),
                new Element(28, "ni", "nickel", "8.90", "1728", "444", null),
                new Element(29, "cu", "copper", "8.96", "1357.77", null, "129.8"),
                new Element(30, "zn", "zinc", "7.134", "692.677", "388", "108.4"),
                new Element(39, "y", "yttrium", "4.47", "1795", "298", "63.5"),
                new Element(40, "zr", "zirconium", "6.52", "2127", "278", null),
                new Element(41, "nb", "niobium", "8.57", "2750", "265", "104.9"),
                new Element(42, "mo", "molybdenum", "10.2", "2895", "251", null),
                new Element(46, "pd", "palladium", "12.0", "1828", "244", null),
                new Element(47, "ag", "silver", "10.5", "1234.93", null, "82.7"),
                new Element(50, "sn", "tin", "7.287", "505.078", null, "49.9"),
                new Element(60, "nd", "neodymium", "7.01", "1289", "190", "41.4"),
                new Element(73, "ta", "tantalum", "16.4", "3290", "140", "185.7"),
                new Element(74, "w", "tungsten", "19.3", "3687", "132", "411.0"),
                new Element(78, "pt", "platinum", "21.5", "2041.4", "133", "168.0"),
                new Element(79, "au", "gold", "19.3", "1337.33", "129", "78.0"),
                new Element(82, "pb", "lead", "11.3", "600.612", null, "16.1"),
                new Element(92, "u", "uranium", "19.1", "1408", "116", null))) {
            String source = "rsc:" + e.name();
            String spec = "mat:" + e.symbol() + "_reference";
            URI uri = URI.create("https://periodic-table.rsc.org/element/" + e.atomicNumber() + "/" + e.name());
            var density = new BigDecimal(e.gramsPerCubicCentimetre()).movePointRight(3);
            var melting = new BigDecimal(e.meltingKelvin());
            var values = new HashMap<String, Catalog.Value>();
            values.put("mat:density", new Catalog.Value(density, "kg/m3", "mat:solid_room_temperature", source));
            values.put("mat:melting_point", new Catalog.Value(melting, "K", "mat:element_phase_transition", source));
            if (e.specificHeat() != null)
                values.put("mat:specific_heat", new Catalog.Value(new BigDecimal(e.specificHeat()),
                        "J/(kg*K)", "mat:rsc_unspecified_temperature", source));
            if (e.modulusGPa() != null)
                values.put("mat:elastic_modulus", modulus(e.modulusGPa(), "mat:rsc_unspecified_temperature", source));
            var entry = new Catalog.Spec("mat:" + e.name(), values);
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
        for (var row : naturalMaterials()) {
            var props = new HashMap<String, Catalog.Value>();
            String source = "natural:" + row.id();
            String condition = "mat:" + row.condition();
            props.put("mat:density", new Catalog.Value(new BigDecimal(row.density()), "kg/m3", condition, source));
            if (row.modulusGPa() != null)
                props.put("mat:elastic_modulus", modulus(row.modulusGPa(), "mat:wood_bending", source));
            String id = "mat:" + row.id();
            if (sources.putIfAbsent(source, URI.create(row.url())) != null
                    || specs.putIfAbsent(id + "_reference", new Catalog.Spec(id, props)) != null)
                throw new IllegalStateException("Duplicate natural material " + id);
        }
        AdditionalProperties.add(specs, sources);
        THERMAL = Map.copyOf(thermal);
        SOURCES = Map.copyOf(sources);
        CATALOG = new Catalog(5, specs);
    }

    private static Catalog.Value modulus(String gpa, String condition, String source) {
        return new Catalog.Value(new BigDecimal(gpa).movePointRight(9), "Pa", condition, source);
    }

    private record Natural(String id, String density, String modulusGPa, String condition, String url) {}

    private static List<Natural> naturalMaterials() {
        String wood = "https://www.wood-database.com/";
        String japan = "https://www.wood-shop.co.jp/kinotisiki/zukan/";
        return List.of(
                new Natural("sugi", "360", "7.65", "average_dried", wood + "sugi/"),
                new Natural("european_beech", "710", "14.31", "average_dried", wood + "european-beech/"),
                new Natural("silver_fir", "415", "8.28", "average_dried", wood + "european-silver-fir/"),
                new Natural("european_larch", "575", "11.80", "average_dried", wood + "european-larch/"),
                new Natural("red_alder", "450", "9.52", "average_dried", wood + "red-alder/"),
                new Natural("mulberry", "690", "9.32", "average_dried", wood + "mulberry/"),
                new Natural("ginkgo", "465", "9.04", "average_dried", wood + "ginkgo/"),
                new Natural("jarrah", "835", "14.70", "average_dried", wood + "jarrah/"),
                new Natural("ubame_oak", "990", null, "air_dry_sg", japan + "ubamegasi.htm"),
                new Natural("kaya", "530", null, "air_dry_sg", japan + "kaya.htm"),
                new Natural("japanese_red_pine", "520", null, "air_dry_sg", japan + "akamatu.htm"),
                new Natural("japanese_maple", "450", null, "itree_table_28",
                        "https://www.fs.usda.gov/nrs/pubs/gtr/gtrnrs200_appendixes/gtr_nrs200_appendix11.pdf#page=2"),
                new Natural("kapok", "288.33", null, "air_dry_18_pcf",
                        "https://www.tropicaltimber.info/wp-content/uploads/2015/06/USDA.TropicalTimbersoftheWorld-Chudnoff.Total1980version.pdf#page=89"),
                new Natural("umbrella_thorn", "867.3", null, "sample_particles",
                        "https://www.mdpi.com/2227-9717/8/5/546"),
                new Natural("skarn", "3400", null, "hedenbergite_ilvaite_range_midpoint",
                        "https://www.mdpi.com/2218-1997/5/1/34"),
                new Natural("travertine", "2350", null, "apparent_density_range_midpoint",
                        "https://www.hellenic-granite.gr/uploads/TechData/TRAVERTINO%20-%20Technical%20data%20sheet.pdf#page=1"),
                new Natural("volcanic_breccia", "2530", null, "junggar_composite",
                        "https://www.sciencedirect.com/topics/earth-and-planetary-sciences/volcanic-rock"));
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
