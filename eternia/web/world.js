var WALLS=[],ROOFS=[],NPC=[],DOORS=[];
const CW=W*K,TX=CW*1.5,TZ=CW*1.5,TH=45; // shahar markazi va yarim eni
function wallBox(g,ox,oz,cx,cz,sx,sz,h,c){part(g,'box',c,sx,h,sz,cx,h/2,cz);WALLS.push([ox+cx-sx/2-.4,ox+cx+sx/2+.4,oz+cz-sz/2-.4,oz+cz+sz/2+.4])}
function sign(t,x,y,z){const c=document.createElement('canvas');c.width=512;c.height=96;const q=c.getContext('2d');q.fillStyle='#3a2414';q.fillRect(0,0,512,96);q.fillStyle='#ffd76a';q.font='bold 52px sans-serif';q.textAlign='center';q.fillText(t,256,66);
 const s=new T.Sprite(new T.SpriteMaterial({map:new T.CanvasTexture(c)}));s.scale.set(5,.95,1);s.position.set(x,y,z);sc.add(s)}
function house(x,z,w,d,roof,kind,name){const g=new T.Group();g.position.set(x,0,z);sc.add(g);const H=kind=='palace'?8:5,wc=kind=='palace'?'#d9dde8':['#e8dcc0','#d8c3a0','#c9b8a8'][(w|0)%3];
 part(g,'box','#8a5a34',w,.1,d,0,.06);wallBox(g,x,z,0,-d/2,w,.5,H,wc);wallBox(g,x,z,-w/2,0,.5,d,H,wc);wallBox(g,x,z,w/2,0,.5,d,H,wc);const s=(w-4)/2;wallBox(g,x,z,-2-s/2,d/2,s,.5,H,wc);wallBox(g,x,z,2+s/2,d/2,s,.5,H,wc);
 part(g,'box',wc,4,H-3.8,.5,0,3.8+(H-3.8)/2,d/2);
 const door=new T.Group();door.position.set(-2,0,d/2);part(door,'box','#6b3f1f',3.9,3.8,.25,1.95,1.9);part(door,'sph','#ffd23f',.12,.12,.12,3.4,1.8,.2);g.add(door);DOORS.push({o:door,x,z:z+d/2});
 for(const k of[-1,1]){part(g,'box','#5b3a22',1.7,1.7,.1,k*(w/2-2),2.4,d/2+.3);part(g,'box','#9fd8ff',1.4,1.4,.12,k*(w/2-2),2.4,d/2+.32)}
 const r=new T.Group();part(r,'box','#7a5a3a',w,.2,d,0,H);part(r,'cone',roof,w*.76,H*.75,d*.76,0,H*1.37).rotation.y=Math.PI/4;
 if(kind=='palace')for(const i of[-1,1])for(const j of[-1,1]){part(g,'cyl','#c8ccda',1.8,13,1.8,i*w/2,6.5,j*d/2);part(r,'cone',roof,2.4,4,2.4,i*w/2,15,j*d/2)}
 g.add(r);ROOFS.push([r,x,z,w/2,d/2]);if(name)sign(name,x,4.6,z+d/2+.6);
 const table=(tx,tz)=>{part(g,'box','#6b4226',2,.15,1.3,tx,1,tz);part(g,'box','#4a2c1c',.25,1,.25,tx,.5,tz);for(const k of[-1.5,1.5])part(g,'box','#5b3a22',.7,.6,.7,tx+k,.3,tz)};
 const back=-d/2;
 if(kind=='guild'||kind=='shop'||kind=='inn'){part(g,'box','#6b4226',w*.45,1.2,.9,0,.6,back+3);for(let k=-2;k<=2;k++)part(g,'box',['#c33','#3a6','#46c','#ca3','#a4c'][k+2],.6,.8,.5,k*1.3,2.2,back+.6);part(g,'box','#5b3a22',w*.6,.15,.9,0,1.7,back+.6)}
 if(kind=='guild'){part(g,'box','#a22',3,.04,d-2,0,.13);for(const a of[-w/2+3.5,w/2-3.5])for(const b of[0,d/2-3])table(a,b)}
 if(kind=='inn')for(const a of[-w/2+3,w/2-3])table(a,1.5);
 if(kind=='palace'){part(g,'box','#a1122a',4,.05,d-1,0,.13);part(g,'box','#d4af37',2.4,1,2,0,.5,back+2);part(g,'box','#d4af37',2.4,3.4,.4,0,2.2,back+1);for(const k of[-8,8])for(const j of[-4,2])part(g,'cyl','#eee',.6,H,.6,k,H/2,j)}
 if(kind=='smith'){part(g,'box','#444',2.4,1.6,1.8,-w/2+2,.8,back+2);part(g,'box','#ff6a1a',1.4,.5,.2,-w/2+2,.8,back+2.95);part(g,'box','#222',1.4,.4,.6,1,1,0);part(g,'box','#333',.5,.9,.5,1,.45,0);for(let k=0;k<4;k++)part(g,'box','#ccd',.12,1.8,.1,w/2-.6,2,-2+k)}
 if(kind=='home'){part(g,'box','#7a2f3a',2.2,.6,3.4,-w/2+1.8,.4,back+2.4);part(g,'box','#fff',1.8,.3,.9,-w/2+1.8,.85,back+1.3);table(w/2-3,back+2.5)}}
function town(){const g=new T.Group();g.position.set(TX,0,TZ);sc.add(g);
 const floor=part(g,'box','#b7ab93',TH*2,.06,TH*2,0,.02);floor.castShadow=false;floor.receiveShadow=true;
 for(const[sx,sz,hor]of[[0,-1,1],[0,1,1],[-1,0,0],[1,0,0]]){const len=TH-5;for(const k of[-1,1]){const m=k*(5+len/2);hor?wallBox(g,TX,TZ,m,sz*TH,len,2,7,'#9a9ca6'):wallBox(g,TX,TZ,sx*TH,m,2,len,7,'#9a9ca6')}
  for(let k=-TH+2;k<TH;k+=4)if(Math.abs(k)>6)part(g,'box','#85878f',hor?2:2.2,1.2,hor?2.2:2,hor?k:sx*TH,7.6,hor?sz*TH:k);
  for(const k of[-6,6]){const x=hor?k:sx*TH,z=hor?sz*TH:k;part(g,'cyl','#8b8d97',2.4,11,2.4,x,5.5,z);part(g,'cone','#a33a2a',3,3.5,3,x,12.7,z)}}
 for(const a of[-1,1])for(const b of[-1,1]){part(g,'cyl','#8b8d97',3.6,13,3.6,a*TH,6.5,b*TH);part(g,'cone','#3b4fa8',4.4,5,4.4,a*TH,15.5,b*TH)}
 part(g,'cyl','#aaa',4,.8,4,0,.4);part(g,'cyl','#6cf',3.2,.2,3.2,0,.85);part(g,'cyl','#999',.5,3,.5,0,1.5);part(g,'sph','#6cf',.7,.7,.7,0,3.2);
 const at=(x,z,...a)=>house(TX+x,TZ+z,...a);
 at(0,-31,30,18,'#3b4fa8','palace','QIROL SAROYI');at(27,-8,20,15,'#6a2f8f','guild','GILDIYA');at(-27,-8,15,12,'#444a55','smith','TEMIRCHI');at(-27,14,14,12,'#2f7a4a','shop',"DO'KON");at(27,14,16,13,'#b5652f','inn','MEHMONXONA');
 for(const[x,z]of[[-31,33],[-16,33],[16,33],[31,33],[-32,-31],[32,-31]])at(x,z,11,10,'#b5432f','home');
 const npc=(x,z,k,w,role,name,path)=>NPC.push({x:TX+x,z:TZ+z,k,w,role,name,path,i:0});
 npc(27,-13,'mage',['Spellbook_open'],'guild','Gildiya xodimi Mira');npc(-27,-9,'barbarian',['1H_Axe'],'smith','Temirchi Rustam');npc(-27,10,'rogue',[],'shop','Sotuvchi Dilnoza');npc(27,10,'mage',[],'inn','Mehmonxonachi Nodira');
 npc(0,-34,'knight',['1H_Sword','Badge_Shield'],'king','Qirol Aldric');npc(-4,42,'knight',['1H_Sword','Spike_Shield'],'guard','Soqchi Temur');npc(4,42,'knight',['1H_Sword','Spike_Shield'],'guard','Soqchi Olim');
 npc(22,-5,'barbarian',['Mug'],'adv','Sarguzashtchi Borak');npc(33,-4,'rogue',['Knife'],'adv','Sarguzashtchi Sora');
 npc(-10,6,'rogue',[],'folk','Bola Ali',[[-10,6],[10,6],[10,-12],[-10,-12]]);npc(12,20,'mage',[],'folk','Buvi Oysha',[[12,20],[-12,20],[-4,4]]);npc(-5,-18,'barbarian',['Mug'],'folk','Savdogar Karim',[[-5,-18],[5,28]])}
// ---------- suhbatlar ----------
const talkBtn=document.createElement('button');talkBtn.style.cssText='position:fixed;left:50%;bottom:16px;transform:translateX(-50%);z-index:3;display:none';document.body.appendChild(talkBtn);
let nearNpc=null;talkBtn.onclick=()=>nearNpc&&talk(nearNpc);
function ask(n,text,yes,no){speak(text,/Mira|Dilnoza|Nodira|Oysha|Sora/.test(n.name)?'girl':'m');show(`<h3>${n.name}</h3><p style="font-size:17px;line-height:1.5">${text}</p>`,yes?[['✅ Ha',yes],['❌ Yo\'q',no||close]]:[['Xayr',close]])}
const done_=(n,t)=>{save();ui();ask(n,t)};
function talk(n){const q=P.quest;
 if(n.role=='guild'){if(!q)return ask(n,"Xush kelibsan! Darvoza tashqarisidagi 10 ta maxluqni yo'q qilish topshirig'i bor. Qabul qilasanmi?",()=>{P.quest={have:0,need:10};done_(n,"Yozib qo'ydim. Omad!")});
  if(q.have<q.need)return ask(n,`Hali ${q.have}/${q.need}. Gildiya kartangni ko'rasanmi?`,guild);
  return ask(n,"Topshiriq bajarildi! Mukofotni tasdiqlaymi?",()=>{P.quest=null;P.gold+=120*(P.lv/5+1)|0;P.mat+=6;P.xp+=150;done_(n,"Tasdiqlandi. Oltin va material seniki!")})}
 if(n.role=='smith')return ask(n,"Temirchilikka xush kelibsan. Qurol yoki zirh yasaymizmi?",craft);
 if(n.role=='shop')return ask(n,`Iksir 15 oltin. Sotib olasanmi? (Oltining: ${P.gold|0})`,()=>{if(P.gold<15)return ask(n,"Oltining yetmaydi.");P.gold-=15;P.pot++;done_(n,"Marhamat, iksiring!")});
 if(n.role=='inn')return ask(n,"Charchabsan. 10 oltinga dam olasanmi?",()=>{if(P.gold<10)return ask(n,"Oltining yetmaydi.");P.gold-=10;P.hp=maxhp();clock=20;done_(n,"Yaxshi uxlading. Tong otdi!")});
 if(n.role=='king')return ask(n,"Qahramon, qirollik xavf ostida. Malakorga qarshi turishga qasam ichasanmi?",()=>ask(n,"Unda to'rtta Kalit-Kristallni yig'. Janubdagi qal'a faqat shunda ochiladi."),()=>ask(n,"Fikring o'zgarsa, qaytib kel."));
 if(n.role=='guard')return ask(n,"Tashqarida maxluqlar ko'p. Darvozadan chiqmoqchimisan?",()=>ask(n,"Ehtiyot bo'l. Shahar ichi xavfsiz."),()=>ask(n,"To'g'ri, avval gildiya va temirchiga kirib o't."));
 if(n.role=='adv')return ask(n,"Yangi kelganmisan? Bitta maslahat beraymi?",()=>ask(n,"Sardorni yengsang, Kalit-Kristall va yangi hamroh olasan."));
 ask(n,["Bugun bozor gavjum. Saroyni ko'rdingmi?","Kechasi ko'chada ehtiyot bo'l, bolam.","Gildiyada ish ko'p deyishyapti. Borasanmi?"][n.name.length%3])}
function npcStep(px,pz,time,dt){if(ready&&!NPC.made){NPC.made=1;for(const n of NPC){n.m=fighter(n.k,n.w,n.role=='king'?'#ffd76a':0,n.name.startsWith('Bola')?.75:1);n.m.position.set(n.x,0,n.z);sc.add(n.m)}}
 let best=null,bd=4;for(const n of NPC){if(!n.m)continue;const d=Math.hypot(px-n.x,pz-n.z);let mv=0;
  if(n.path&&d>4&&!pause){const[tx,tz]=n.path[n.i],gx=TX+tx-n.x,gz=TZ+tz-n.z,l=Math.hypot(gx,gz);if(l<.5)n.i=(n.i+1)%n.path.length;else{n.x+=gx/l*2.2*dt;n.z+=gz/l*2.2*dt;n.m.rotation.y=Math.atan2(gx,gz);mv=1}}
  if(d<6&&!mv)n.m.rotation.y=Math.atan2(px-n.x,pz-n.z);n.m.position.set(n.x,0,n.z);animate(n.m.userData,time,mv,0);if(d<bd){bd=d;best=n}}
 nearNpc=best;talkBtn.style.display=best&&!pause?'block':'none';if(best)talkBtn.textContent='💬 '+best.name;
 for(const o of DOORS){const open_=Math.hypot(px-o.x,pz-o.z)<5;o.o.rotation.y+=((open_?-1.9:0)-o.o.rotation.y)*Math.min(1,dt*5)}}
// ---------- kamera ----------
let yaw=0,pitch=.45,look=null;
const inWall=(x,z)=>WALLS.some(([a,b,c,d])=>x>a&&x<b&&z>c&&z<d);
function camera(px,pz){const inside=ROOFS.some(([r,x,z,hw,hd])=>{const i=Math.abs(px-x)<hw&&Math.abs(pz-z)<hd;r.visible=!i;return i});
 let dist=inside?6.5:8,ph=inside?Math.max(pitch,.85):pitch;const dx=Math.sin(yaw),dz=Math.cos(yaw);
 if(!inside)for(let t=1;t<=dist;t+=.4)if(inWall(px+dx*t,pz+dz*t)&&1.8+t*Math.tan(ph)<8){dist=Math.max(2.5,t-.5);ph=Math.max(ph,.7);break}
 cam.position.set(px+dx*dist*Math.cos(ph),1.8+dist*Math.sin(ph),pz+dz*dist*Math.cos(ph));cam.lookAt(px-dx*1.5,1.8,pz-dz*1.5)}
// ---------- syujet sahnalari ----------
let CINE=null;
function cine(n){if(CINE&&CINE.n==n)return;const s=new T.Scene(),c=new T.PerspectiveCamera(55,innerWidth/innerHeight,.1,300),up=[];
 s.background=new T.Color(['#0b1030','#0b1030','#ffffff','#cfe6ff','#8fc8f5'][n]);const amb=new T.HemisphereLight(0xffffff,0x334466,n<2?.9:1.8),dl=new T.DirectionalLight(n<2?0x99aaff:0xffffff,n<2?.7:1.6);dl.position.set(4,8,6);s.add(amb,dl);
 const box=(col,sx,sy,sz,x,y,z,p=s)=>part(p,'box',col,sx,sy,sz,x,y,z),person=(hair,col)=>{const h=human(col,hair,{long:n==3});s.add(h);return h};
 if(n<2){box('#23252e',14,.2,90,0,-.1,-20);for(let k=0;k<14;k++)box('#eee',.3,.02,2.4,0,.02,8-k*5);for(const x of[-7.5,7.5])box('#555a66',1.5,.4,90,x,.1,-20);
  for(let k=0;k<20;k++){const x=(k%2?1:-1)*(11+rnd()*3),z=8-(k>>1)*7,h=7+rnd()*11;box(['#2b2f45','#3a3350','#25384a'][k%3],5,h,6,x,h/2,z);for(let w=0;w<8;w++){const m=box('#ffd97a',.08,.8,.9,x-Math.sign(x)*2.55,1.5+rnd()*(h-3),z-2+rnd()*4);m.material=new T.MeshBasicMaterial({color:'#ffd97a'})}}
  for(let k=0;k<8;k++){const x=k%2?6.5:-6.5,z=4-(k>>1)*10;part(s,'cyl','#222',.12,5,.12,x,2.5,z);part(s,'sph','#fff2b0',.3,.3,.3,x,5,z);if(k<4){const l=new T.PointLight(0xffd080,25,14);l.position.set(x,4.8,z);s.add(l)}}
  const h=person('#2a1a10','#3a4a7a');box('#7a4a22',.35,.45,.6,0,-.9,0,h.userData.arms[1]);
  const walkA=(t)=>{h.userData.legs.forEach((l,i)=>l.rotation.x=Math.sin(t*6)*(i?-.6:.6))};
  if(n==0)up.push(t=>{h.position.set(-4+Math.min(t,8)*.5,0,2-t*.4);h.rotation.y=2.6;walkA(t);c.position.set(2,3.2,9-t*.4);c.lookAt(h.position.x,2,h.position.z-3)});
  else{const tr=new T.Group();s.add(tr);box('#c8202a',3.4,2.6,2.4,0,2,0,tr);box('#9fd8ff',3,1,.1,0,2.6,1.25,tr);box('#a01820',3.4,3.4,5,0,2.4,-3.8,tr);box('#ddd',3.5,.4,.3,0,.9,1.25,tr);
   for(const x of[-1.2,1.2]){const m=part(tr,'sph','#fff',.28,.28,.15,x,1.4,1.3);m.material=new T.MeshBasicMaterial({color:'#fff'});for(const z of[.2,-4.8])part(tr,'cyl','#111',.7,.5,.7,x*1.35,.7,z).rotation.z=1.57}
   const l=new T.PointLight(0xffffee,120,25);l.position.set(0,1.6,3);tr.add(l);
   up.push(t=>{h.position.set(0,0,0);h.rotation.y=Math.PI-Math.min(t,1.2)*2.4;const z=-32+Math.min(1,t*t/9)*30.5;tr.position.set(0,0,z);c.position.set(3.5+Math.random()*(t>2?.25:0),2.6,8);c.lookAt(0,1.8,-2);if(t>3)s.background.set('#fff')})}}
 if(n==3){for(let k=0;k<120;k++){const m=part(s,'sph','#ffe9a0',.08,.08,.08,(rnd()-.5)*30,rnd()*14-3,(rnd()-.6)*30);m.material=new T.MeshBasicMaterial({color:'#ffd76a'});m.userData.y=m.position.y;up.push(t=>m.position.y=m.userData.y+Math.sin(t+m.position.x)*.4)}
  const a=person('#fff1b0','#f6f6ff');a.userData.legs.forEach(l=>l.visible=false);part(a,'cone','#f6f6ff',.8,1.5,.6,0,.5);part(a,'sph','#ffd76a',.6,.06,.6,0,3.55);
  const wings=[-1,1].map(k=>{const w=new T.Group();for(let i=0;i<7;i++){const m=part(w,'cone','#ffffff',.25,2.6-i*.22,.1,k*(.5+i*.38),.7-i*.22,0);m.rotation.z=-k*(.6+i*.22)}w.position.set(0,2,-.4);a.add(w);return w});
  up.push(t=>{a.position.y=Math.sin(t*1.4)*.25;wings.forEach((w,i)=>w.rotation.y=(i?-1:1)*Math.sin(t*1.8)*.35);c.position.set(Math.sin(t*.25)*2,2.6,Math.max(4.6,8-t*.6));c.lookAt(0,2.2,0)})}
 if(n==4){box('#5a9a45',60,.2,60,0,-6,0);for(let k=0;k<60;k++){const x=(rnd()-.5)*50,z=(rnd()-.5)*50;part(s,'cyl','#6b4a2e',.25,1.6,.25,x,-5.2,z);part(s,'leaf','#3d8030',1.2,1.4,1.2,x,-3.8,z)}
  const rings=[2,2.8,3.4].map(r=>{const m=new T.Mesh(new T.TorusGeometry(r,.07,8,48),new T.MeshBasicMaterial({color:'#7cf'}));m.rotation.x=1.57;s.add(m);return m});const h=person('#3a2414',P?P.col:'#4aa8ff');
  up.push(t=>{h.position.y=Math.max(-5.9,7-t*t*.9);h.rotation.set(0,t*3,Math.sin(t*2)*.4);rings.forEach((m,i)=>{m.position.y=7-i*1.5;m.rotation.z=t*(i+1)});c.position.set(8,h.position.y+3,9);c.lookAt(0,h.position.y+1.5,0)})}
 CINE={n,s,c,up,t:0}}
