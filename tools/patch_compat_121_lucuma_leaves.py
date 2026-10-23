"""Repair legacy silk-touch predicates without changing any drop probabilities."""
import argparse
import copy
import hashlib
import json
from pathlib import Path
from zipfile import ZipFile, ZipInfo, ZIP_DEFLATED

BASE_HASH = '2998804e359b57b345a7641da8a76ff320da0083742e24ef66fdea6dca38d569'
TABLE = 'data/collectorsreap/loot_table/blocks/lucuma_leaves.json'
TOML = 'META-INF/neoforge.mods.toml'
OLD = {'enchantments': [{'enchantment': 'minecraft:silk_touch', 'levels': {'min': 1}}]}
NEW = {'predicates': {'minecraft:enchantments': [{'enchantments': 'minecraft:silk_touch', 'levels': {'min': 1}}]}}

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('base', type=Path)
    parser.add_argument('output', type=Path)
    args = parser.parse_args()
    base, out = args.base.resolve(strict=True), args.output.resolve()
    assert base != out and not out.exists(), 'Never overwrite a baseline or existing artifact'
    assert hashlib.sha256(base.read_bytes()).hexdigest() == BASE_HASH
    with ZipFile(base) as src:
        assert src.testzip() is None
        original = json.loads(src.read(TABLE))
        table = copy.deepcopy(original)
        paths = ((0, 'entries', 0, 'children', 0, 'conditions', 0, 'terms', 1),
                 (1, 'conditions', 0, 'term', 'terms', 1),
                 (2, 'conditions', 0, 'term', 'terms', 1))
        for path in paths:
            node = table['pools']
            for key in path:
                node = node[key]
            assert node == {'condition': 'minecraft:match_tool', 'predicate': OLD}
            node['predicate'] = copy.deepcopy(NEW)
        # Prove all pool structure, probabilities and other conditions are unchanged.
        restored = copy.deepcopy(table)
        for path in paths:
            node = restored['pools']
            for key in path:
                node = node[key]
            node['predicate'] = copy.deepcopy(OLD)
        assert restored == original
        old_version = b'version="1.21.1-1.5.10"'
        metadata = src.read(TOML)
        assert metadata.count(old_version) == 1
        changes = {TABLE: json.dumps(table, indent=2).encode() + b'\n',
                   TOML: metadata.replace(old_version, b'version="1.21.1-1.5.11"')}
        out.parent.mkdir(parents=True, exist_ok=True)
        with ZipFile(out, 'x') as dst:
            for info in src.infolist():
                if info.filename not in changes:
                    dst.writestr(copy.copy(info), src.read(info))
            for name, raw in sorted(changes.items()):
                info = ZipInfo(name, (1980, 1, 1, 0, 0, 0))
                info.compress_type = ZIP_DEFLATED
                info.create_system = 3
                info.external_attr = 0o644 << 16
                dst.writestr(info, raw)
        with ZipFile(out) as dst:
            assert dst.testzip() is None
            assert set(src.namelist()) == set(dst.namelist())
            for name in src.namelist():
                assert dst.read(name) == changes.get(name, src.read(name)), name
        print(json.dumps({'path': str(out), 'bytes': out.stat().st_size,
                          'sha256': hashlib.sha256(out.read_bytes()).hexdigest(),
                          'changed_entries': list(changes)}, indent=2))

if __name__ == '__main__':
    main()
