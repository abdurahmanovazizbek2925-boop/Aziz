#!/usr/bin/env python3
"""web/base.html + modellar + ovozlar -> app/src/main/assets/index.html"""
import base64,json,pathlib
root=pathlib.Path(__file__).parent
s=(root/'web/base.html').read_text()
def rep(a,b):
    global s
    assert a in s,a
    s=s.replace(a,b,1)
b64=lambda p:base64.b64encode(p.read_bytes()).decode()
bundle=(root/'web/three.bundle.js').read_text().replace('</script','<\\/script')
rep('<script src="https://cdn.jsdelivr.net/npm/three@0.160.0/build/three.min.js"></script>','<script>'+bundle+'</script>')
models={p.stem:b64(p) for p in sorted((root/'models').glob('*.glb'))}
voices={p.stem:b64(p) for p in sorted((root/'voices').glob('*.mp3'))}
rep('<script>\nconst $=','<script>\nconst MODEL64='+json.dumps(models)+';\nconst VOICE64='+json.dumps(voices)+';\n</script>\n<script>\nconst $=')
# modellar
rep('// ---------- OVOZ ----------',"// ---------- OVOZ ----------\nlet clip=null;")
rep("function speak(t,w='n',queue){if(mute)return;try{","""function speak(t,w='n',queue){if(mute)return;try{if(clip)clip.pause();
 const key=t.includes("Hozir ko'rsataman")?'hero':t.includes("o'lmagan olov")?'angel':0;
 if(key&&VOICE64[key]){try{speechSynthesis.cancel()}catch(e){}if(window.Android)Android.stop();clip=new Audio('data:audio/mpeg;base64,'+VOICE64[key]);clip.play().catch(()=>{});return}
 if(window.Android){const[p,r]=WHO[w];Android.speak(t.replace(/<[^>]*>/g,' ').replace(/[^\\p{L}\\p{N}\\s.,!?'’\\-]/gu,''),p,r);return}
 """)
rep("speak(CLS[c].sk[i][0]+'!','hero')","speak(i==CLS[c].sk.length-1?\"Hozir ko'rsataman!\":CLS[c].sk[i][0]+'!','hero')")
rep("function makeEnemy(e){let g;",(root/'web/models.js').read_text()+"""function makeEnemy(e){let g;const f=FOE[e.boss?e.n:e.n];
 if(ready&&f&&GLB[f[0]]){g=fighter(f[0],f[1],f[2],f[3]);g.userData.cast=/mage/.test(f[0]);if(e.boss)g.scale.setScalar(e.fin?2:1.7)}
 else """)
rep("if(e.fin){g=new T.Group();","if(e.fin){g=new T.Group();")
rep("function walk(m,o,t){const u=m.userData;","""function walk(m,o,t){const u=m.userData;if(u&&u.mix){const mv=o._px!==undefined&&Math.hypot(o.x-o._px,o.y-o._py)>.3;o._px=o.x;o._py=o.y;
 animate(u,t,mv,o===P?P.cd.atk>0:o.cd>0&&o.cd<.3);return}""")
rep("const key=P.cls+P.col;if(key!=heroKey){if(hero)sc.remove(hero);heroKey=key;hero=human(","""const key=P.cls+P.col+ready;if(key!=heroKey){if(hero)sc.remove(hero);heroKey=key;const h=HERO[P.cls];hero=ready&&GLB[h[0]]?fighter(h[0],h[1]):human(""")
rep("hero.userData.cast","hero.userData.cast") if False else None
rep("if(P.cd.atk>.15)hero.userData.arms[1]","hero.userData.cast=P.cls=='s';if(P.cd.atk>.15&&hero.userData.arms[1])hero.userData.arms[1]")
rep("sync(MA,A,q=>{if(q.ally!=null){","""sync(MA,A,q=>{if(q.ally!=null){if(ready){const[k,w,c]=[['mage',['1H_Wand'],'#ffb0e0'],['knight',['1H_Sword','Badge_Shield'],'#c8d8ff'],['rogue',['2H_Crossbow'],'#b0ffc8']][q.ally];return fighter(k,w,c,1.15)}""")
rep('title();requestAnimationFrame(loop);',(root/'web/load.js').read_text()+'title();requestAnimationFrame(loop);')
(root/'app/src/main/assets/index.html').write_text(s)
print('index.html',len(s)//1024,'KB, ovozlar:',list(voices))
