package dev.xpotato.mc.materials;

import java.math.BigDecimal;
import java.util.Set;

public final class ReferenceCatalogTest {
    private static final Catalog DATA = ReferenceCatalog.catalog();

    public static void main(String[] args) {
        double dry=Air.densityKgPerM3(288.15,101325,0);
        if (Math.abs(dry-1.225)>.0001 || Air.densityKgPerM3(288.15,101325,1000)>=dry
                || Air.densityKgPerM3(300,101325,0)>=dry) throw new AssertionError("air density");
        for (double e:new double[]{-1,101325,Double.NaN,Double.POSITIVE_INFINITY}) {
            try { Air.densityKgPerM3(300,101325,e); throw new AssertionError("invalid partial pressure"); }
            catch (IllegalArgumentException expected) {}
        }
        if (DATA != ReferenceCatalog.catalog() || DATA.revision() != 2 || DATA.specs().size() != 16)
            throw new AssertionError("Unexpected catalog snapshot");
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
                || DATA.lookup("mat:cu_reference", "mat:resistivity").isPresent()
                || ReferenceCatalog.sourceUrl("test:synthetic").isPresent())
            throw new AssertionError("Synthetic data or implicit fallback");
        try {
            DATA.specs().get("mat:fe_reference").properties().clear();
            throw new AssertionError("Mutable properties");
        } catch (UnsupportedOperationException expected) {
            // The shared entries must remain immutable.
        }
        System.out.println("Reference catalog OK: 16 elements, 32 SI values");
    }

    private static void verify(String symbol, String name, int number, String density, String melting) {
        String id = "mat:" + symbol + "_reference";
        var spec = DATA.specs().get(id);
        if (!spec.material().equals("mat:" + name)
                || !spec.properties().keySet().equals(Set.of("mat:density", "mat:melting_point")))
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
