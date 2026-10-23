"""Cumulative 1.5.12 -> 1.5.13: repair FD tag owner and use native FD shears ability."""
import argparse,copy,hashlib,json
from pathlib import Path
from zipfile import ZipFile,ZipInfo,ZIP_DEFLATED

def main():
 p=argparse.ArgumentParser();p.add_argument('base',type=Path);p.add_argument('patched_class',type=Path);p.add_argument('output',type=Path);a=p.parse_args()
 base=a.base.resolve(strict=True);patch=a.patched_class.resolve(strict=True);out=a.output.resolve()
 assert base!=out and not out.exists()
 assert hashlib.sha256(base.read_bytes()).hexdigest()=='dbb1b96dd5455c65cb2cce7305e7aa9b09c4c3f9db6a4cb5fa601564685e9e6a'
 table='data/collectorsreap/loot_table/blocks/portobello_colony.json';entry='net/brdle/collectorsreap/common/block/PortobelloBlock.class';meta='META-INF/neoforge.mods.toml'
 with ZipFile(base) as src:
  assert src.testzip() is None
  old=json.loads(src.read(table));new=copy.deepcopy(old);changed=[]
  def walk(n):
   if isinstance(n,dict):
    if n.get('condition')=='minecraft:match_tool':
     assert n['predicate']=={'tag':'c:shears'};n.clear();n.update({'condition':'neoforge:can_item_perform_ability','ability':'shears_harvest'});changed.append(n)
    else:
     for v in n.values():walk(v)
   elif isinstance(n,list):
    for v in n:walk(v)
  walk(new);assert len(changed)==2
  restored=copy.deepcopy(new)
  def restore(n):
   if isinstance(n,dict):
    if n.get('condition')=='neoforge:can_item_perform_ability':
     assert n['ability']=='shears_harvest';n.clear();n.update({'condition':'minecraft:match_tool','predicate':{'tag':'c:shears'}})
    else:
     for v in n.values():restore(v)
   elif isinstance(n,list):
    for v in n:restore(v)
  restore(restored);assert restored==old
  toml=src.read(meta);oldver=b'version="1.21.1-1.5.12"';assert toml.count(oldver)==1
  changes={table:json.dumps(new,indent=2).encode()+b'\n',entry:patch.read_bytes(),meta:toml.replace(oldver,b'version="1.21.1-1.5.13"')}
  assert changes[entry][:4]==b'\xca\xfe\xba\xbe' and changes[entry]!=src.read(entry)
  out.parent.mkdir(parents=True,exist_ok=True)
  with ZipFile(out,'x') as dst:
   for info in src.infolist():
    if info.filename not in changes:dst.writestr(copy.copy(info),src.read(info))
   for name,raw in sorted(changes.items()):
    info=ZipInfo(name,(1980,1,1,0,0,0));info.compress_type=ZIP_DEFLATED;info.create_system=3;info.external_attr=0o644<<16;dst.writestr(info,raw)
  with ZipFile(out) as dst:
   assert dst.testzip() is None and set(dst.namelist())==set(src.namelist())
   for name in src.namelist():assert dst.read(name)==changes.get(name,src.read(name)),name
 print(json.dumps(dict(path=str(out),sha256=hashlib.sha256(out.read_bytes()).hexdigest(),changed_entries=list(changes)),indent=2))
if __name__=='__main__':main()
