// ---------- KayKit 3D modellar (CC0) ----------
const GLB={},TINT={};let ready=false;
const WEAP=/Sword|Shield|Offhand|Knife|Crossbow|Throwable|Spellbook|Wand|Staff|Axe|Mug/;
function fighter(k,keep=[],tint,size=1.25){const src=GLB[k],g=new T.Group(),s=T.skelClone(src.scene);
 s.traverse(o=>{if(WEAP.test(o.name))o.visible=keep.includes(o.name);if(o.isMesh){o.castShadow=true;o.frustumCulled=false;if(tint){const id=o.material.uuid+tint;o.material=TINT[id]||(TINT[id]=o.material.clone());o.material.color.set(tint)}}});
 s.scale.setScalar(size);g.add(s);const mix=new T.AnimationMixer(s),act={};for(const c of src.animations)act[c.name]=mix.clipAction(c);
 g.userData={legs:[],arms:[],mix,act,cur:'',last:0};return g}
function animate(u,t,moving,hit){const name=hit?(u.cast?'Spellcast_Shoot':'1H_Melee_Attack_Slice_Diagonal'):moving?'Running_A':'Idle';
 if(name!=u.cur&&u.act[name]){if(u.act[u.cur])u.act[u.cur].fadeOut(.15);u.act[name].reset().fadeIn(.15).play();u.act[name].timeScale=hit?2:1;u.cur=name}
 u.mix.update(Math.min(.05,t-u.last));u.last=t}
const FOE={Qaroqchi:['rogue',['Knife'],'#c9a27a'],Goblin:['rogue',['Knife','Knife_Offhand'],'#7fd03a',.9],'Qora elf':['rogue',['2H_Crossbow'],'#9a7ae0'],'Skelet-jangchi':['skel',[]],'Tosh golem':['barbarian',[],'#777777',1.7],'Muz trolli':['barbarian',['1H_Axe'],'#6fb8e8',1.7],Yeti:['barbarian',[],'#ffffff',1.8],Demon:['minion',[],'#ff4a4a',1.4],'Jahannam ritsari':['knight',['1H_Sword','Spike_Shield'],'#55465e',1.4],
 'Qaroqchilar sardori':['barbarian',['1H_Axe'],'#d08a5a'],'Qora Elf malikasi':['mage',['2H_Staff'],'#b070ff'],'Piramida Golemi':['barbarian',[],'#c9a060',1.6],'Ajdarho suyagi ruhi':['skel',[],'#a8e8ff',1.4],Malakor:['knight',['2H_Sword'],'#3a2448',1.4]};
const HERO={q:['knight',['1H_Sword','Round_Shield']],s:['mage',['2H_Staff']],a:['rogue',['Knife','Knife_Offhand']],c:['barbarian',['1H_Wand']]};
