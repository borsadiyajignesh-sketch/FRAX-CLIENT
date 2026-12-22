#!/usr/bin/env python3
"""Dump game and Fabric API class signatures for one Minecraft version.

Development aid for porting the adapters: signatures only (javap -p) plus, for
classes FRAX mixes into, the list of methods each method calls. Needs the
fraxClasspath Gradle task to have run first.

Usage: ci_probe.py <mc-version> <output-dir>
"""
import gzip
import os
import pathlib
import subprocess
import sys
import zipfile

ROOT = pathlib.Path(__file__).resolve().parent.parent

MIXIN_TARGETS = """
net.minecraft.client.Minecraft net.minecraft.client.gui.Gui net.minecraft.client.gui.Hud
net.minecraft.client.renderer.GameRenderer net.minecraft.client.Camera net.minecraft.client.MouseHandler
net.minecraft.client.KeyboardHandler net.minecraft.client.gui.screens.LoadingOverlay
net.minecraft.client.renderer.entity.EntityRenderDispatcher net.minecraft.client.particle.ParticleEngine
net.minecraft.client.renderer.texture.SpriteContents net.minecraft.client.renderer.texture.TextureAtlas
net.minecraft.client.renderer.FogRenderer net.minecraft.client.renderer.fog.FogRenderer
net.minecraft.client.gui.components.BossHealthOverlay net.minecraft.client.gui.components.PlayerTabOverlay
net.minecraft.client.renderer.entity.EntityRenderer net.minecraft.client.renderer.entity.LivingEntityRenderer
net.minecraft.client.gui.screens.TitleScreen net.minecraft.client.gui.components.ChatComponent
net.minecraft.client.renderer.texture.OverlayTexture net.minecraft.client.multiplayer.ClientPacketListener
net.minecraft.client.player.LocalPlayer net.minecraft.client.renderer.ScreenEffectRenderer
net.minecraft.client.renderer.ItemInHandRenderer com.mojang.blaze3d.platform.FramerateLimitTracker
net.minecraft.client.renderer.LevelRenderer
""".split()


def classes_in(jar: pathlib.Path, prefixes):
    with zipfile.ZipFile(jar) as z:
        for n in z.namelist():
            if n.endswith(".class") and n.startswith(prefixes) and "module-info" not in n:
                yield n[:-6].replace("/", ".")


def javap(args, cp, classes):
    tool = os.path.join(os.environ.get("JAVA_HOME_25_X64", ""), "bin", "javap")
    if not os.path.exists(tool):
        tool = "javap"
    out = []
    for i in range(0, len(classes), 400):
        r = subprocess.run([tool, *args, "-cp", cp, *classes[i:i + 400]], capture_output=True, text=True)
        out.append(r.stdout)
    return "".join(out)


def call_summary(text: str) -> str:
    keep = []
    for line in text.splitlines():
        stripped = line.strip()
        if line.startswith(("public ", "final ", "class ", "interface ", "abstract ", "Compiled")):
            keep.append(line)
        elif line.startswith("  ") and not line.startswith("   ") and stripped.endswith(";"):
            keep.append(line)
        elif ": invoke" in stripped or ": getfield" in stripped or ": putfield" in stripped:
            keep.append("      " + stripped.split(": ", 1)[1])
    return "\n".join(keep) + "\n"


def main() -> int:
    mc, out = sys.argv[1], pathlib.Path(sys.argv[2])
    out.mkdir(parents=True, exist_ok=True)
    cp_file = ROOT / "versions" / mc / "build" / "frax-classpath.txt"
    jars = [pathlib.Path(p) for p in cp_file.read_text().split("\n") if p.endswith(".jar")]
    cp = os.pathsep.join(map(str, jars))
    game = [j for j in jars if j.name.startswith("minecraft")]
    fabric = [j for j in jars if j.name.startswith("fabric-")]
    (out / "classpath.txt").write_text("\n".join(j.name for j in jars))

    game_classes = sorted({c for j in game for c in classes_in(j, ("net/minecraft/", "com/mojang/blaze3d/"))})
    (out / "game-classes.txt").write_text("\n".join(game_classes) + "\n")
    wanted = [c for c in game_classes if c.startswith(("net.minecraft.client.", "com.mojang.blaze3d.",
              "net.minecraft.world.entity.player.", "net.minecraft.world.level.Level",
              "net.minecraft.world.item.ItemStack", "net.minecraft.world.effect.", "net.minecraft.world.scores.",
              "net.minecraft.network.chat.", "net.minecraft.world.level.levelgen.", "net.minecraft.world.level.GameRules",
              "net.minecraft.world.level.gamerules.", "net.minecraft.world.entity.Entity",
              "net.minecraft.world.entity.LivingEntity", "net.minecraft.world.level.biome.",
              "net.minecraft.world.level.block.state.", "net.minecraft.core.BlockPos", "net.minecraft.core.Holder",
              "net.minecraft.resources.", "net.minecraft.util.Mth", "net.minecraft.SharedConstants",
              "net.minecraft.Util", "net.minecraft.util.Util", "net.minecraft.ChatFormatting"))]
    sigs = javap(["-p"], cp, wanted)
    (out / "game-signatures.txt.gz").write_bytes(gzip.compress(sigs.encode()))

    fabric_classes = sorted({c for j in fabric for c in classes_in(j, ("net/fabricmc/fabric/api/",))})
    (out / "fabric-signatures.txt.gz").write_bytes(gzip.compress(javap(["-p"], cp, fabric_classes).encode()))

    targets = [c for c in MIXIN_TARGETS if c in set(game_classes)]
    calls = call_summary(javap(["-c", "-p"], cp, targets))
    (out / "mixin-target-calls.txt.gz").write_bytes(gzip.compress(calls.encode()))
    print(f"{mc}: {len(game_classes)} game classes, {len(wanted)} dumped, {len(targets)} mixin targets")
    return 0


if __name__ == "__main__":
    sys.exit(main())
