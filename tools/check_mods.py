"""Check the two loader distributions against the plain Java artifact."""
import json
from pathlib import Path
import tomllib
from zipfile import ZipFile

version = next(line.split("=")[1] for line in Path("gradle.properties").read_text().splitlines()
               if line.startswith("lib_version="))
assert len(list(Path("build/mods").glob("*.jar"))) == 2
def classes(jar):
    return {name: jar.read(name) for name in jar.namelist() if name.endswith(".class")}

with ZipFile(f"build/libs/materials-{version}.jar") as jar:
    expected = classes(jar)
    assert "dev/xpotato/mc/materials/Catalog.class" in expected
    assert not {"fabric.mod.json", "META-INF/neoforge.mods.toml"}.intersection(jar.namelist())
for platform in ("neoforge", "fabric"):
    with ZipFile(f"build/mods/material-lib-{platform}-1.21.1-{version}.jar") as jar:
        assert classes(jar) == expected and jar.read("LICENSE") == Path("LICENSE").read_bytes()
        if platform == "fabric":
            assert "META-INF/neoforge.mods.toml" not in jar.namelist()
            mod = json.loads(jar.read("fabric.mod.json"))
            assert mod["id"] == "material_lib" and mod["depends"]["minecraft"] == "1.21.1"
        else:
            assert "fabric.mod.json" not in jar.namelist()
            meta = tomllib.loads(jar.read("META-INF/neoforge.mods.toml").decode())
            mod, = meta["mods"]
            assert mod["modId"] == "material_lib" and meta["modLoader"] == "lowcodefml"
            old_core, = [dep for dep in meta["dependencies"]["material_lib"] if dep["modId"]=="xpotato_core"]
            assert old_core["type"]=="incompatible" and old_core["versionRange"]=="(,0.1.13)"
        assert mod["version"] == version
print("Material Lib", version, "both loaders match", len(expected), "Java classes")
