"""Survival flower harvesting and fruit bush pruning regression in an already-open isolated MCP world.

Fixtures use commands; actual harvest uses native attack input. No creative-break or loot command.
"""
import argparse,json,pathlib,time,urllib.request,urllib.parse

def check_pruning(cmd, call, block):
    for bush in ("lime_bush", "pomegranate_bush"):
        for age, targets in ((2, (100, 101)), (3, (101, 100))):
            cmd("setblock 0 101 0 minecraft:air")
            cmd("setblock 0 100 0 minecraft:air")
            cmd("setblock 0 99 0 minecraft:farmland[moisture=7]")
            for y, half in ((100, "lower"), (101, "upper")):
                cmd(f"setblock 0 {y} 0 collectorsreap:{bush}[age={age},half={half},stunted=false]")
            cmd("item replace entity @s weapon.mainhand with minecraft:iron_axe")
            for target in targets:
                use = call("/singleplayer/use-held-on-block", x=0, y=target, z=0, direction="south")
                assert use["result"] == "BLOCK_USE_SENT", use
                time.sleep(0.4)
                for y, half in ((100, "lower"), (101, "upper")):
                    state = block(y)
                    assert state["block"] == "block.collectorsreap." + bush, state
                    assert state["properties"] == {"age": str(age), "half": half, "stunted": "true"}, state
                # The second click on the other half must leave the same one point of wear.
                damage = cmd('data get entity @s SelectedItem.components."minecraft:damage"')
                assert any(msg["text"].endswith(": 1") for msg in damage["new_messages"]), damage
            print("PASS", bush, "prune and repeat", age, flush=True)
            yield dict(bush=bush, age=age, first=targets[0], damage=1)


def main():
    p=argparse.ArgumentParser()
    p.add_argument('--game-dir',required=True,type=pathlib.Path)
    p.add_argument('--output',required=True,type=pathlib.Path)
    args=p.parse_args();root=args.game_dir.resolve(strict=True);out=args.output.resolve()
    # This regression owns only the dedicated fixture world, never a multiplayer connection.
    import os
    token = os.environ["CR_MCP_TOKEN"]
    records=list((root/'config/mcp-tool-for-agent-client.instances').glob('*.json'))
    port=json.loads(max(records,key=lambda f:f.stat().st_mtime).read_text())['port']
    evidence=[]
    def call(path,**params):
        url='http://127.0.0.1:'+str(port)+path+('?' + urllib.parse.urlencode(params) if params else '')
        with urllib.request.urlopen(urllib.request.Request(url,headers={'Authorization':'Bearer '+token}),timeout=40) as r:result=json.load(r)
        if result.get('phase')=='queued':
            for _ in range(30):
                time.sleep(.1)
                with urllib.request.urlopen(urllib.request.Request('http://127.0.0.1:'+str(port)+'/operation?id='+result['operation_id'],headers={'Authorization':'Bearer '+token}),timeout=40) as r:result=json.load(r)
                if result.get('phase')!='queued':break
        assert result.get('phase') not in ('failed','blocked','queued'),result
        assert result.get('judgement',{}).get('state') not in ('failed','blocked'),result
        action=result.get('evidence',{}).get('action',{})
        evidence.append(dict(path=path,params=params,action=action))
        return action
    def cmd(text):
        return call('/command-transcript',text=text,allow_dangerous='true',wait_ms=150)
    def block(y):return call('/block-state',x=0,y=y,z=0)
    def aim(y):
        for x,z in [(.5,.5),(.35,.35),(.65,.65),(.35,.65),(.65,.35)]:
            call('/look-at',x=x,y=y+.25,z=z);time.sleep(.15)
            hit=call('/hit-result').get('hit_result',{})
            if hit.get('block_pos')=='0, '+str(y)+', 0':return hit
        raise AssertionError('Native crosshair did not hit fixture')
    # Direct state response includes authoritative client connection and local world identity.
    url='http://127.0.0.1:'+str(port)+'/state'
    with urllib.request.urlopen(urllib.request.Request(url,headers={'Authorization':'Bearer '+token}),timeout=40) as r:state=json.load(r)
    state=state.get('evidence',{}).get('state',state)
    assert state['connection']['singleplayer'] and state['player']['present'], 'Local integrated world required'
    assert state['player']['gamemode']=='SURVIVAL', 'Open the fixture in survival mode before regression'
    for text in ['gamerule randomTickSpeed 0','gamerule doDaylightCycle false','time set day','difficulty peaceful',
                 'fill -5 99 -5 5 99 5 minecraft:stone','fill -5 100 -5 5 104 5 minecraft:air',
                 'tp @s 0.5 100 3.5 180 0','gamemode survival','clear @s']:
        cmd(text)
    results=[]
    try:
        for flower in ['heartpetals','bulbous_rose']:
            for age in [0,1,2,3,4,None]:
                for target in ([0,1] if age in [3,4,None] else [0]):
                    cmd('kill @e[type=minecraft:item,distance=..10]');cmd('clear @s')
                    cmd('setblock 0 101 0 minecraft:air');cmd('setblock 0 100 0 minecraft:air')
                    cmd('setblock 0 99 0 '+('minecraft:dirt' if age is None else 'minecraft:farmland[moisture=7]'))
                    name=flower+('_crop' if age is not None else '')
                    props=('age='+str(age)+',' if age is not None else '')
                    cmd('setblock 0 100 0 collectorsreap:'+name+'['+props+'half=lower]')
                    if age in [3,4,None]:cmd('setblock 0 101 0 collectorsreap:'+name+'['+props+'half=upper]')
                    before=[block(100),block(101)]
                    assert not before[0]['air'] and before[1]['air']==(age in [0,1,2]),before
                    hit=aim(100+target)
                    call('/singleplayer/hold-mining-key',action='attack',duration_ms=150,allow_destructive='true');time.sleep(.5)
                    after=[block(100),block(101)]
                    items=call('/nearby-entities',radius=7,type='minecraft:item',limit=32)
                    expected=flower+('_seeds' if age in [0,1,2,3] else '')
                    stacks=[]
                    for entity in items.get('entities',[]):
                        stacks+=cmd('data get entity '+entity['uuid']+' Item').get('new_messages',[])
                    row=dict(flower=flower,age=age,target=target,hit=hit,before=before,after=after,items=items,stacks=stacks)
                    results.append(row)
                    assert all(b['air'] for b in after),row
                    assert items['count']==1,row
                    text=' '.join(s['text'] for s in stacks)
                    assert 'id: "collectorsreap:'+expected+'"' in text and 'count: 1,' in text,row
                    print('PASS',flower,age,'upper' if target else 'lower',expected,flush=True)
            # Bonemeal follows native right-click growth through the short->tall transition.
            cmd('setblock 0 99 0 minecraft:farmland[moisture=7]')
            cmd('setblock 0 100 0 collectorsreap:'+flower+'_crop[age=0,half=lower]')
            cmd('give @s minecraft:bone_meal 16');call('/hotbar/select',slot=0)
            stages=[]
            for age in range(1,5):
                aim(100);call('/interact',mode='use',count=1);time.sleep(.4)
                pair=[block(100),block(101)];stages.append(pair)
                assert pair[0]['properties'].get('age')==str(age),pair
                assert pair[1]['air']==(age<3),pair
                if age>=3:assert pair[1]['properties']=={'age':str(age),'half':'upper'},pair
            results.append(dict(flower=flower,growth=stages))
            print('PASS',flower,'bonemeal age0->4',flush=True)
            cmd('setblock 0 101 0 minecraft:air');cmd('setblock 0 100 0 minecraft:air')
        results.extend(check_pruning(cmd, call, block))
    finally:
        call('/release-all-keys')
        out.parent.mkdir(parents=True,exist_ok=True)
        out.write_text(json.dumps(dict(results=results,actions=evidence),ensure_ascii=False,indent=2),encoding='utf-8')
    print('ALL PASS',len(results),'cases',str(out),flush=True)

if __name__=='__main__':main()
