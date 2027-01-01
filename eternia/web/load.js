{const L=new T.GLTFLoader(),names=Object.keys(MODEL64);let n=names.length;
 for(const k of names){const b=Uint8Array.from(atob(MODEL64[k]),c=>c.charCodeAt(0)).buffer;
  const done=g=>{if(g)GLB[k]=g;if(--n==0){ready=true;heroKey='';for(const m of[MESH,MA]){for(const o of m.values())sc.remove(o);m.clear()}}};
  L.parse(b,'',done,e=>{console.log(e);done()})}}
