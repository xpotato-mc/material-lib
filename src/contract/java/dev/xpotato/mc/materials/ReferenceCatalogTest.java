package dev.xpotato.mc.materials;

import java.math.BigDecimal;

public final class ReferenceCatalogTest {
    private static final Catalog DATA = ReferenceCatalog.catalog();

    public static void main(String[] args) {
        var batch = Timber.fromWetMass(Timber.Species.SUGI, 12, 2);
        if (batch.dryKg() != 4 || batch.waterKg() != 8 || batch.dryBasisMoisture() != 2)
            throw new AssertionError("moisture basis");
        reject(() -> Timber.fromWetMass(Timber.Species.SUGI, 1, -1));
        if (DATA.lookup("mat:cu_reference", "mat:resistivity").orElseThrow().number().compareTo(new BigDecimal("1.68E-8")) != 0
                || Materials.with(Materials.Property.MOHS_MIN).size() != 39
                || Materials.with(Materials.Property.RESISTIVITY).size() != 8
                || Materials.with(Materials.Property.RADIAL_SHRINKAGE).size() != 7)
            throw new AssertionError("property coverage");
        for (String id : Materials.ids()) {
            var props = DATA.specs().get(id).properties();
            if (!props.containsKey("mat:density")) throw new AssertionError(id);
            for (var key : props.keySet()) {
                var v = props.get(key);
                if (v.unit().equals("1") && v.number().compareTo(BigDecimal.ONE) > 0)
                    throw new AssertionError(id + key);
                if (key.endsWith("_min") || key.endsWith("_max")) {
                    String prefix = key.substring(0, key.length() - 3);
                    var low = props.get(prefix + "min");
                    var high = props.get(prefix + "max");
                    if (low == null || high == null || !low.unit().equals(high.unit())
                            || !low.condition().equals(high.condition()) || low.number().compareTo(high.number()) > 0)
                        throw new AssertionError(id + key);
                }
            }
        }
        var log = new Timber(Timber.Species.UBAME_OAK, 8.5, 2.5);
        var seasoned = log.removeWater(1);
        var white = Timber.Finish.KILN_REFINED_ASH_QUENCHED;
        if (log.assess(white).premiumCandidate() || !seasoned.assess(white).premiumCandidate()
                || seasoned.assess(Timber.Finish.FURNACE).product() != Timber.Product.CHARCOAL
                || seasoned.assess(Timber.Finish.KILN_SEALED).product() != Timber.Product.BLACK_CHARCOAL
                || new Timber(Timber.Species.OAK, 8.5, 0).assess(white).premiumCandidate()
                || seasoned.dryKg()!=log.dryKg() || new FlowSection(8,12).speedMPerS()!=1.5)
            throw new AssertionError("wood and flow");
        for (double n : new double[]{-1, 3, Double.NaN, Double.POSITIVE_INFINITY}) {
            try { log.removeWater(n); throw new AssertionError("drying"); }
            catch (IllegalArgumentException expected) {}
        }
        try { new FlowSection(0,1); throw new AssertionError("area"); }
        catch (IllegalArgumentException expected) {}
        var carrot = FoodPortion.rawCarrot(.1);
        var dried = carrot.removeWater(.05);
        if (dried.energyJ()!=149000 || dried.energyJ()!=carrot.energyJ() || dried.massKg()!=.05
                || Math.abs(dried.waterKg()-.0391)>1e-12 || dried.fibreKg()!=carrot.fibreKg()
                || Math.abs(dried.carbohydrateKg()-.0093)>1e-12 || carrot.removeWater(carrot.waterKg()).waterKg()!=0)
            throw new AssertionError("water balance");
        for (double kg:new double[]{-.1,.09,Double.NaN}) {
            try { carrot.removeWater(kg); throw new AssertionError("invalid removal"); }
            catch (IllegalArgumentException expected) {}
        }
        double dry=Air.densityKgPerM3(288.15,101325,0);
        if (Math.abs(dry-1.225)>.0001 || Air.densityKgPerM3(288.15,101325,1000)>=dry
                || Air.densityKgPerM3(300,101325,0)>=dry) throw new AssertionError("air density");
        for (double e:new double[]{-1,101325,Double.NaN,Double.POSITIVE_INFINITY}) {
            try { Air.densityKgPerM3(300,101325,e); throw new AssertionError("invalid partial pressure"); }
            catch (IllegalArgumentException expected) {}
        }
        if (DATA != ReferenceCatalog.catalog() || DATA.revision() != 5 || DATA.specs().size() != 92)
            throw new AssertionError("Unexpected catalog snapshot");
        verify("li", "lithium", 3, "534", "453.65");
        verify("mo", "molybdenum", 42, "10200", "2895");
        verify("pt", "platinum", 78, "21500", "2041.4");
        verify("u", "uranium", 92, "19100", "1408");
        verify("zr", "zirconium", 40, "6520", "2127");
        verify("be", "beryllium", 4, "1850", "1560");
        verify("v", "vanadium", 23, "6000", "2183");
        verify("nd", "neodymium", 60, "7010", "1289");
        verify("y", "yttrium", 39, "4470", "1795");
        verify("pd", "palladium", 46, "12000", "1828");
        verify("ta", "tantalum", 73, "16400", "3290");
        verify("nb", "niobium", 41, "8570", "2750");
        for (var spec : DATA.specs().values()) {
            for (var value : spec.properties().values())
                if (value.number().signum() <= 0 || !ReferenceCatalog.sourceUrl(value.source()).orElseThrow()
                        .getScheme().equals("https")) throw new AssertionError(value);
        }
        if (Materials.with(Materials.Property.SPECIFIC_HEAT).size() != 36
                || Materials.with(Materials.Property.ELASTIC_MODULUS).size() != 25
                || !DATA.lookup("mat:sugi_reference", "mat:elastic_modulus").orElseThrow().number()
                    .equals(new BigDecimal("7650000000"))
                || !DATA.lookup("mat:skarn_reference", "mat:density").orElseThrow().condition().endsWith("_midpoint")
                || DATA.lookup("mat:fe_reference", "mat:elastic_modulus").isPresent())
            throw new AssertionError("reference conditions");
        verify("mg", "magnesium", 12, "1740", "923");
        verify("al", "aluminium", 13, "2700", "933.473");
        verify("si", "silicon", 14, "2329.6", "1687");
        verify("ti", "titanium", 22, "4506", "1943");
        verify("cr", "chromium", 24, "7150", "2180");
        verify("mn", "manganese", 25, "7300", "1519");
        verify("fe", "iron", 26, "7870", "1811");
        verify("co", "cobalt", 27, "8860", "1768");
        verify("ni", "nickel", 28, "8900", "1728");
        verify("cu", "copper", 29, "8960", "1357.77");
        verify("zn", "zinc", 30, "7134", "692.677");
        verify("ag", "silver", 47, "10500", "1234.93");
        verify("sn", "tin", 50, "7287", "505.078");
        verify("w", "tungsten", 74, "19300", "3687");
        verify("au", "gold", 79, "19300", "1337.33");
        verify("pb", "lead", 82, "11300", "600.612");
        if (DATA.lookup("mat:cu_standard", "mat:density").isPresent()
                || DATA.lookup("mat:zn_ore", "mat:density").isPresent()
                || DATA.lookup("mat:soil_reference", "mat:resistivity").isPresent()
                || ReferenceCatalog.sourceUrl("test:synthetic").isPresent())
            throw new AssertionError("Synthetic data or implicit fallback");
        try {
            DATA.specs().get("mat:fe_reference").properties().clear();
            throw new AssertionError("Mutable properties");
        } catch (UnsupportedOperationException expected) {
            // The shared entries must remain immutable.
        }
        verifyThermal();
        if (DATA.specs().values().stream().mapToInt(s -> s.properties().size()).sum() != 308)
            throw new AssertionError("Unexpected property count");
        System.out.println("Reference catalog OK: 92 specs, 308 reference values");
    }

    private static void verifyThermal() {
        verifyPair("al", 903, 237, null);
        verifyPair("cu", 385, 401, null);
        verifyPair("fe", 447, 80.2, null);
        verifyPair("pb", 129, 35.3, null);
        verifyPair("ag", 235, 429, null);
        verifyPair("sn", 227, 66.6, null);
        verifyPair("granite", 775, 2.79, "2630");
        verifyPair("sand", 800, .27, "1520");
        verifyPair("soil", 1840, .52, "2050");
        verifyPair("plate_glass", 750, 1.4, "2500");
        verifyPair("common_brick", 835, .72, "1920");
        verifyPair("limestone", 810, 2.15, "2320");
        verifyPair("softwood", 1380, .12, "510");
        verifyPair("saturated_water", 4179, .613, "996.5");

        if (ThermalProperties.reference("mat:cu_standard").isPresent()
                || ThermalProperties.reference("mat:zn_reference").isPresent()
                || !ReferenceCatalog.sourceUrl("moran:table_a19").orElseThrow().toString().endsWith(".pdf#page=36"))
            throw new AssertionError("Reference resolution");
        var wood = ThermalProperties.reference("mat:softwood_reference").orElseThrow();
        if (wood.heatCapacityJPerK(.5) != 690 || Math.abs(wood.resistanceKPerW(.06, 2) - .25) > 1e-12)
            throw new AssertionError("Slab model");
        for (double n : new double[]{0, -1, Double.NaN, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY}) {
            reject(() -> new ThermalProperties(n, 1));
            reject(() -> new ThermalProperties(1, n));
            reject(() -> wood.heatCapacityJPerK(n));
            reject(() -> wood.resistanceKPerW(n, 1));
            reject(() -> wood.resistanceKPerW(1, n));
        }
        reject(() -> wood.heatCapacityJPerK(Double.MAX_VALUE));
        reject(() -> wood.resistanceKPerW(Double.MAX_VALUE, 1));
        reject(() -> wood.resistanceKPerW(Double.MIN_VALUE, 100));
    }

    private static void reject(Runnable action) {
        try { action.run(); throw new AssertionError("Invalid thermal input or result accepted"); }
        catch (IllegalArgumentException expected) {}
    }

    private static void verifyPair(String id, int cp, double k, String density) {
        String spec = "mat:" + id + "_reference";
        String condition = id.equals("saturated_water") ? "mat:saturated_liquid_300k" : "mat:solid_300k";
        String source = "moran:table_a19";
        var heat = new Catalog.Value(BigDecimal.valueOf(cp), "J/(kg*K)", condition, source);
        var conductivity = new Catalog.Value(BigDecimal.valueOf(k).stripTrailingZeros(), "W/(m*K)", condition, source);
        if (!heat.equals(DATA.lookup(spec, "mat:specific_heat").orElseThrow())
                || !conductivity.equals(DATA.lookup(spec, "mat:thermal_conductivity").orElseThrow())
                || !ThermalProperties.reference(spec).orElseThrow().equals(new ThermalProperties(cp, k)))
            throw new AssertionError(spec);
        if (density != null && (!DATA.specs().get(spec).material().equals("mat:" + id)
                || !new Catalog.Value(new BigDecimal(density), "kg/m3", condition, source)
                    .equals(DATA.lookup(spec, "mat:density").orElseThrow())))
            throw new AssertionError("Density " + spec);
    }

    private static void verify(String symbol, String name, int number, String density, String melting) {
        String id = "mat:" + symbol + "_reference";
        var spec = DATA.specs().get(id);
        if (!spec.material().equals("mat:" + name))
            throw new AssertionError(id);
        String source = "rsc:" + name;
        var expectedDensity = new Catalog.Value(new BigDecimal(density), "kg/m3", "mat:solid_room_temperature", source);
        var expectedMelting = new Catalog.Value(new BigDecimal(melting), "K", "mat:element_phase_transition", source);
        if (!DATA.lookup(id, "mat:density").orElseThrow().equals(expectedDensity)
                || !DATA.lookup(id, "mat:melting_point").orElseThrow().equals(expectedMelting)
                || !ReferenceCatalog.sourceUrl(source).orElseThrow().toString()
                        .equals("https://periodic-table.rsc.org/element/" + number + "/" + name))
            throw new AssertionError(id);
    }
}
