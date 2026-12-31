package dev.xpotato.mc.materials;

import java.math.BigDecimal;
import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Reference measurements only. No ore grade, block mass or processing yield is implied. */
final class AdditionalProperties {
    private AdditionalProperties() {}

    private record Mineral(String id, int density, String low, String high) {}

    static void add(Map<String, Catalog.Spec> specs, Map<String, URI> sources) {
        for (var m : List.of(
                new Mineral("galena", 7570, "2.5", "2.75"),
                new Mineral("sphalerite", 4096, "3.5", "4"),
                new Mineral("pyrite", 5013, "6", "6.5"),
                new Mineral("chalcopyrite", 4283, "3.5", "4"),
                new Mineral("fluorite", 3180, "4", "4"),
                new Mineral("dolomite", 2876, "3.5", "4"),
                new Mineral("gypsum", 2310, "1.5", "2"),
                new Mineral("ilmenite", 4789, "5", "6"),
                new Mineral("corundum", 3997, "9", "9"),
                new Mineral("beryl", 2640, "7.5", "8"),
                new Mineral("zircon", 4714, "7.5", "7.5"),
                new Mineral("magnesite", 3010, "3.5", "4.5"),
                new Mineral("cinnabar", 8200, "2", "2.5"),
                new Mineral("halite", 2165, "2", "2.5"),
                new Mineral("cassiterite", 6993, "6", "7"),
                new Mineral("chromite", 5120, "5.5", "5.5"),
                new Mineral("molybdenite", 4998, "1", "1.5"),
                new Mineral("scheelite", 6090, "4.5", "5"),
                new Mineral("gibbsite", 2420, "2.5", "3.5"),
                new Mineral("acanthite", 7240, "2.0", "2.5"),
                new Mineral("pentlandite", 4956, "3.5", "4"),
                new Mineral("pyrolusite", 5190, "6", "6.5"),
                new Mineral("cobaltite", 6328, "5.5", "5.5"),
                new Mineral("spodumene", 3184, "6.5", "7"),
                new Mineral("graphite", 2260, "1", "2"),
                new Mineral("sylvite", 1987, "2", "2"),
                new Mineral("quartz", 2660, "7", "7"),
                new Mineral("kaolinite", 2630, "2", "2.5"),
                new Mineral("orthoclase", 2563, "6", "6.5"),
                new Mineral("muscovite", 2830, "2.5", "4"),
                new Mineral("goethite", 4180, "5", "5.5"),
                new Mineral("almandine", 4313, "7", "7.5"),
                new Mineral("borax", 1700, "2", "2.5"),
                new Mineral("uraninite", 10880, "5", "6"),
                new Mineral("niter", 2104, "2", "2"),
                new Mineral("fluorapatite", 3180, "5", "5"),
                new Mineral("sperrylite", 10780, "6", "7"),
                new Mineral("sulfur", 2076, "1.5", "2.5"),
                new Mineral("monazite_ce", 5260, "5", "5.5"))) {
            String source = "handbook:" + m.id();
            String page = switch (m.id()) {
                case "sulfur" -> "sulphur";
                case "monazite_ce" -> "monazite-Ce";
                default -> m.id();
            };
            sources.put(source, URI.create("https://www.handbookofmineralogy.org/pdfs/" + page + ".pdf"));
            String material = "mat:" + m.id();
            String hardness = switch (m.id()) {
                case "pyrolusite" -> "mat:crystals_not_massive";
                case "muscovite" -> "mat:directional_extremes";
                default -> "mat:mineral_scratch";
            };
            var values = Map.of(
                    "mat:density", new Catalog.Value(BigDecimal.valueOf(m.density()), "kg/m3", "mat:crystal_calculated", source),
                    "mat:mohs_min", new Catalog.Value(new BigDecimal(m.low()), "Mohs", hardness, source),
                    "mat:mohs_max", new Catalog.Value(new BigDecimal(m.high()), "Mohs", hardness, source));
            if (specs.putIfAbsent(material + "_reference", new Catalog.Spec(material, values)) != null)
                throw new IllegalStateException(material);
        }

        String table = "openstax:physics2_9_1";
        sources.put(table, URI.create("https://pressbooks.online.ucf.edu/osuniversityphysics2/chapter/resistivity-and-resistance/"));
        Map.of("ag", "1.59", "cu", "1.68", "au", "2.44", "al", "2.65",
                "w", "5.60", "fe", "9.71", "pt", "10.60", "pb", "22.00").forEach((id, rho) ->
                put(specs, id, "resistivity", rho + "E-8", "ohm*m", "mat:solid_293_15k", table));

        Map.of("sugi", "0.021 0.068", "european_beech", "0.058 0.117",
                "european_larch", "0.042 0.082", "red_alder", "0.044 0.073", "mulberry", "0.033 0.066",
                "jarrah", "0.063 0.094", "silver_fir", "0.040 0.087").forEach((id, pair) -> {
            String[] fractions = pair.split(" ");
            put(specs, id, "radial_shrinkage", fractions[0], "1", "mat:green_to_oven_dry", "natural:" + id);
            put(specs, id, "tangential_shrinkage", fractions[1], "1", "mat:green_to_oven_dry", "natural:" + id);
        });

        range(specs, "compressive_strength", "4E7", "6.5E7", "Pa", "mat:en_1926");
        range(specs, "flexural_strength", "1E7", "1.5E7", "Pa", "mat:en_12372");
        range(specs, "open_porosity", "0.07", "0.09", "1", "mat:en_1936_volume");
        range(specs, "water_absorption", "0.04", "0.047", "1", "mat:en_13755_mass");

        Map.of("galena", "pb 0.8660", "sphalerite", "zn 0.6710", "chalcopyrite", "cu 0.3463",
                "acanthite", "ag 0.8706", "pyrite", "fe 0.4655").forEach((id, composition) -> {
            String[] parts = composition.split(" ");
            put(specs, id, "ideal_metal_fraction", parts[1], "1", "mat:ideal_" + parts[0], "handbook:" + id);
        });
    }

    private static void range(Map<String, Catalog.Spec> specs, String property, String low, String high,
                              String unit, String condition) {
        put(specs, "travertine", property + "_min", low, unit, condition, "natural:travertine");
        put(specs, "travertine", property + "_max", high, unit, condition, "natural:travertine");
    }

    private static void put(Map<String, Catalog.Spec> specs, String id, String key, String number,
                            String unit, String condition, String source) {
        String spec = "mat:" + id + "_reference";
        var old = specs.get(spec);
        var properties = new HashMap<>(old.properties());
        var value = new Catalog.Value(new BigDecimal(number), unit, condition, source);
        if (properties.putIfAbsent("mat:" + key, value) != null) throw new IllegalStateException(spec + key);
        specs.put(spec, new Catalog.Spec(old.material(), properties));
    }
}
