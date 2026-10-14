"""Migrate five inactive Blueprint sniffer entries onto registered NeoForge GLMs."""
import argparse, copy, hashlib, json
from pathlib import Path
from zipfile import ZipFile, ZipInfo, ZIP_DEFLATED

BASE_HASH = '08f7391eb9597f77d411c0e9751f450ba361e3a61eee6c0bc1c94b55d3662fe9'
SEEDS = ('damselflower_seeds', 'moontear_seeds', 'skull_lily_seeds', 'bulbous_rose_seeds', 'heartpetals_seeds')
GLOBAL = 'data/neoforge/loot_modifiers/global_loot_modifiers.json'
LEGACY = 'data/collectorsreap/modifiers/loot_tables/gameplay/sniffer_digging.json'
TOML = 'META-INF/neoforge.mods.toml'

def main():
    p = argparse.ArgumentParser()
    p.add_argument('base', type=Path)
    p.add_argument('output', type=Path)
    args = p.parse_args()
    base, out = args.base.resolve(), args.output.resolve()
    assert hashlib.sha256(base.read_bytes()).hexdigest() == BASE_HASH
    assert base != out and not out.exists()
    with ZipFile(base) as src:
        assert src.testzip() is None
        legacy = json.loads(src.read(LEGACY))
        assert legacy['selector'] == 'minecraft:gameplay/sniffer_digging'
        assert [e['name'] for e in legacy['modifiers'][0]['config']['entries']] == ['collectorsreap:'+s for s in SEEDS]
        global_data = json.loads(src.read(GLOBAL))
        assert global_data == {'replace': False, 'entries': ['collectorsreap:ancient_city_lucuma_sapling', 'collectorsreap:ancient_city_gilded_lucuma']}
        changes = {}
        for seed in SEEDS:
            name = 'sniffer_' + seed
            global_data['entries'].append('collectorsreap:'+name)
            changes['data/collectorsreap/loot_modifiers/'+name+'.json'] = json.dumps({
                'type': 'collectorsreap:add_item',
                'conditions': [
                    {'condition': 'neoforge:loot_table_id', 'loot_table_id': 'minecraft:gameplay/sniffer_digging'},
                    {'condition': 'collectorsreap:enabled', 'item': seed}],
                'item': 'collectorsreap:'+seed, 'minAmount': 1, 'maxAmount': 1, 'chance': 1/7
            }, indent=2).encode()+b'\n'
        changes[GLOBAL] = json.dumps(global_data, indent=2).encode()+b'\n'
        old_version = b'version="1.21.1-1.5.9"'
        toml = src.read(TOML)
        assert toml.count(old_version)==1
        changes[TOML] = toml.replace(old_version,b'version="1.21.1-1.5.10"')
        out.parent.mkdir(parents=True,exist_ok=True)
        with ZipFile(out,'w') as dst:
            for info in src.infolist():
                if info.filename not in changes and info.filename != LEGACY:
                    dst.writestr(copy.copy(info),src.read(info))
            for name, raw in sorted(changes.items()):
                info=ZipInfo(name,(1980,1,1,0,0,0)); info.compress_type=ZIP_DEFLATED
                info.create_system=3; info.external_attr=0o644<<16
                dst.writestr(info,raw)
        with ZipFile(out) as dst:
            assert dst.testzip() is None
            assert LEGACY not in dst.namelist()
            for name in src.namelist():
                if name not in changes and name != LEGACY:
                    assert src.read(name)==dst.read(name),name
            for name,raw in changes.items(): assert dst.read(name)==raw
            print(json.dumps({'path':str(out),'bytes':out.stat().st_size,'entries':len(dst.namelist()),'sha256':hashlib.sha256(out.read_bytes()).hexdigest()},indent=2))

if __name__=='__main__': main()
