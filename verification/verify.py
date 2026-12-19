"""Check the reobfuscated distribution, not just development classes."""
import json
from pathlib import Path
from zipfile import ZipFile

libs = Path("build/libs")
jar, = [p for p in libs.glob("IdealIndustrialCoreMod-*.jar")
        if not p.stem.endswith(("-dev", "-sources", "-api"))]
assert jar.with_name(jar.stem + "-sources.jar").is_file()
with ZipFile(jar) as z:
    assert z.testzip() is None
    info, = json.loads(z.read("mcmod.info"))
    assert info["modid"] == "idealindustrialcore"
    assert jar.stem == "IdealIndustrialCoreMod-" + info["version"]
    assert info["version"].encode() in z.read("ru/iis/core/IdealCore.class")
    manifest = z.read("META-INF/MANIFEST.MF")
    assert b"FMLCorePlugin: ru.iis.core.bootstrap.IdealPlugin" in manifest
    assert b"FMLCorePluginContainsFMLMod: true" in manifest
    assert z.read("assets/idealindustrialcore/icon.png").startswith(b"\x89PNG")
    for suffix in ("", ".early", ".late", ".refmap"):
        json.loads(z.read("mixins.idealindustrialcore" + suffix + ".json"))
    for name in z.namelist():
        if not name.endswith(".class"):
            continue
        assert name.startswith("ru/iis/core/"), name
        if "/client/" not in name and "/mixin/mixins/" not in name and "/bootstrap/" not in name:
            for dep in (b"net/minecraft/client/", b"org/lwjgl/", b"alexiil/", b"lumien/"):
                assert dep not in z.read(name), (name, dep)
    print("Verified", jar)
