"""Build a Minecraft-specific source port on top of its parent version."""
import argparse
import shutil
import subprocess
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
PORTS = ROOT / "ports"


def build(version):
    target = ROOT / "build" / "ports" / version
    target.mkdir(parents=True, exist_ok=True)
    if (target / "src").exists():
        shutil.rmtree(target / "src")
    shutil.copytree(ROOT / "src", target / "src")
    shutil.copytree(ROOT / "gradle", target / "gradle", dirs_exist_ok=True)
    for name in ("build.gradle", "settings.gradle", "gradlew", "gradle.properties"):
        shutil.copy2(ROOT / name, target / name)
    patches = []
    current = version
    while current != "1.21.4":
        directory = PORTS / current
        patches.append(directory / "changes.patch")
        current = (directory / "parent").read_text().strip()
    for patch in reversed(patches):
        subprocess.run(["git", "apply", "--no-index", str(patch)], cwd=target, check=True)
    subprocess.run(["./gradlew", "build", "--console=plain"], cwd=target, check=True)
    (ROOT / "build/libs").mkdir(parents=True, exist_ok=True)
    for jar in (target / "build/libs").glob(f"*+{version}.jar"):
        shutil.copy2(jar, ROOT / "build/libs" / jar.name)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("version", choices=sorted(p.name for p in PORTS.iterdir() if (p / "parent").is_file()))
    build(parser.parse_args().version)
