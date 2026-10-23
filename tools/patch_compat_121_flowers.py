"""Package the narrow double-flower class override onto the exact cumulative 1.5.11 baseline."""
import argparse,copy,hashlib,json
from pathlib import Path
from zipfile import ZipFile,ZipInfo,ZIP_DEFLATED

def main():
    p=argparse.ArgumentParser()
    p.add_argument('base',type=Path);p.add_argument('patched_class',type=Path);p.add_argument('output',type=Path)
    args=p.parse_args()
    base=args.base.resolve(strict=True);patch=args.patched_class.resolve(strict=True);out=args.output.resolve()
    assert base!=out and not out.exists()
    # Exact cumulative baseline fingerprint is pinned below, never accept arbitrary older jars.
    assert hashlib.sha256(base.read_bytes()).hexdigest()==BASE_HASH
    entry='net/brdle/collectorsreap/common/block/TallFlowerCropBlock.class'
    metadata='META-INF/neoforge.mods.toml'
    with ZipFile(base) as src:
        assert src.testzip() is None
        old=b'version="1.21.1-1.5.11"';toml=src.read(metadata)
        assert toml.count(old)==1
        changes={entry:patch.read_bytes(),metadata:toml.replace(old,b'version="1.21.1-1.5.12"')}
        assert changes[entry][:4]==b'\xca\xfe\xba\xbe' and changes[entry]!=src.read(entry)
        out.parent.mkdir(parents=True,exist_ok=True)
        with ZipFile(out,'x') as dst:
            for info in src.infolist():
                if info.filename not in changes:dst.writestr(copy.copy(info),src.read(info))
            for name,raw in sorted(changes.items()):
                info=ZipInfo(name,(1980,1,1,0,0,0));info.compress_type=ZIP_DEFLATED
                info.create_system=3;info.external_attr=0o644<<16;dst.writestr(info,raw)
        with ZipFile(out) as dst:
            assert dst.testzip() is None and set(src.namelist())==set(dst.namelist())
            for name in src.namelist():assert dst.read(name)==changes.get(name,src.read(name)),name
    print(json.dumps(dict(path=str(out),sha256=hashlib.sha256(out.read_bytes()).hexdigest(),changed_entries=list(changes)),indent=2))

BASE_HASH='e3aec9eecf28ed76903f78b31f4309077071219d86ebe6ea111acbcb73bc71a2'
if __name__=='__main__':main()
