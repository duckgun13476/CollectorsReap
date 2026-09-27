"""Build 1.5.9 from the exact deployed 1.5.8 jar and tracked resources."""

from __future__ import annotations

import argparse
import hashlib
import json
from pathlib import Path
from zipfile import ZIP_DEFLATED, ZipFile, ZipInfo


BASE_SHA256 = "223792a20d44966680c5eddb635e0f0f9ba0dee16ac67b0df7a1731034627335"
OLD_VERSION = b'version="1.21.1-1.5.8"'
NEW_VERSION = b'version="1.21.1-1.5.9"'
OLD_LOOT = "data/collectorsreap/modifiers/loot_tables/ancient_city.json"
MODS_TOML = "META-INF/neoforge.mods.toml"
RESOURCE_ROOT = Path(__file__).resolve().parent / "patch-resources" / "lucuma"


def sha256(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as stream:
        for chunk in iter(lambda: stream.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("base", type=Path)
    parser.add_argument("output", type=Path)
    args = parser.parse_args()
    base, output = args.base.resolve(), args.output.resolve()
    if not base.is_file() or sha256(base) != BASE_SHA256:
        raise SystemExit("Baseline jar missing or SHA-256 differs from the deployed jar")
    if output == base or output.exists():
        raise SystemExit("Output must be a new file distinct from the baseline")
    resources = {
        path.relative_to(RESOURCE_ROOT).as_posix(): path.read_bytes()
        for path in sorted(RESOURCE_ROOT.rglob("*.json"))
    }
    expected_resources = {
        "data/neoforge/loot_modifiers/global_loot_modifiers.json",
        "data/collectorsreap/loot_modifiers/ancient_city_lucuma_sapling.json",
        "data/collectorsreap/loot_modifiers/ancient_city_gilded_lucuma.json",
        "data/collectorsreap/recipe/lucuma_sapling.json",
    }
    if set(resources) != expected_resources:
        raise SystemExit("Unexpected loot modifier or recipe resources")
    for name, raw in resources.items():
        json.loads(raw)
        if not name.startswith("data/"):
            raise SystemExit(f"Unexpected resource path: {name}")
    output.parent.mkdir(parents=True, exist_ok=True)
    with ZipFile(base) as source, ZipFile(output, "w") as target:
        names = set(source.namelist())
        if OLD_LOOT not in names or MODS_TOML not in names or names.intersection(resources):
            raise SystemExit("Baseline entries differ from the reviewed jar")
        for entry in source.infolist():
            if entry.filename == OLD_LOOT:
                continue
            raw = source.read(entry)
            if entry.filename == MODS_TOML:
                if raw.count(OLD_VERSION) != 1:
                    raise SystemExit("Unexpected mod version metadata")
                raw = raw.replace(OLD_VERSION, NEW_VERSION)
            target.writestr(entry, raw)
        for name, raw in resources.items():
            info = ZipInfo(name, date_time=(1980, 1, 1, 0, 0, 0))
            info.compress_type = ZIP_DEFLATED
            info.create_system = 3
            info.external_attr = 0o644 << 16
            target.writestr(info, raw)
    with ZipFile(base) as source, ZipFile(output) as target:
        for entry in source.infolist():
            name = entry.filename
            if name in (OLD_LOOT, MODS_TOML):
                continue
            if source.read(name) != target.read(name):
                raise SystemExit(f"Unexpected content change: {name}")
        if OLD_LOOT in target.namelist() or NEW_VERSION not in target.read(MODS_TOML):
            raise SystemExit("Legacy rule or version verification failed")
        for name, raw in resources.items():
            if target.read(name) != raw:
                raise SystemExit(f"Resource verification failed: {name}")
    print(f"base={base}")
    print(f"base_sha256={BASE_SHA256}")
    print(f"output={output}")
    print(f"output_sha256={sha256(output)}")
    print(f"output_bytes={output.stat().st_size}")


if __name__ == "__main__":
    main()
