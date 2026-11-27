/* Utilita: selettori, formattazione, storage locale, validazione */
const $=s=>document.querySelector(s);
const store={get(k,d){try{const v=localStorage.getItem(k);return v?JSON.parse(v):d}catch(e){return d}},set(k,v){try{localStorage.setItem(k,JSON.stringify(v))}catch(e){}}};
const esc=s=>String(s).replace(/[&<>"]/g,c=>({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;"}[c]));
const clamp=(v,a,b)=>Math.min(b,Math.max(a,v));
const fmt=s=>{s=Math.max(0,Math.round(s));return Math.floor(s/60)+":"+String(s%60).padStart(2,"0")};
const human=s=>s<60?s+" s":(s%60?Math.floor(s/60)+" min "+s%60+" s":Math.floor(s/60)+" min");
const clean=e=>({n:String(e.n||"").slice(0,40)||"Esercizio",s:clamp(+e.s||1,1,20),r:clamp(+e.r||0,0,100),w:clamp(+e.w||0,0,3600),t:clamp(+e.t||0,0,600)});
