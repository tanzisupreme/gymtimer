/* Interfaccia: toast/annulla, finestre, editor, preset, dialogo esercizio */
/* toast / undo */
let U=null,TT;function toast(m,u){U=u||null;$("#tt").textContent=m;$("#toast").classList.add("on");$("#toast button").style.display=u?"":"none";clearTimeout(TT);TT=setTimeout(()=>$("#toast").classList.remove("on"),5000)}
function undoable(){const p=JSON.stringify({c:S.cur,n:S.name,s:S.snap,p:S.presets});return()=>{const o=JSON.parse(p);S.cur=o.c;S.name=o.n;S.snap=o.s;S.presets=o.p;persist();render()}}
/* modal */
const modal=h=>{$("#ov").innerHTML='<div class="sheet">'+h+"</div>";$("#ov").classList.add("open")};
const closeModal=()=>{$("#ov").classList.remove("open");$("#ov").innerHTML=""};
function settingsDialog(){modal(`<h2>Impostazioni</h2><div class="settings-section-title">Aspetto e schermo</div>
<label class="setting setting-select"><span><b>Tema</b><span class="mut sm">Scegli come appare l’app</span></span><select data-set="theme" aria-label="Tema"><option value="system" ${S.set.theme==="system"?"selected":""}>Automatico</option><option value="light" ${S.set.theme==="light"?"selected":""}>Chiaro</option><option value="dark" ${S.set.theme==="dark"?"selected":""}>Scuro</option></select></label>
<label class="setting setting-select"><span><b>Orientamento</b><span class="mut sm">Preferisci verticale o orizzontale</span></span><select data-set="orientation" aria-label="Orientamento schermo"><option value="auto" ${S.set.orientation==="auto"?"selected":""}>Automatico</option><option value="portrait" ${S.set.orientation==="portrait"?"selected":""}>Verticale</option><option value="landscape" ${S.set.orientation==="landscape"?"selected":""}>Orizzontale</option></select></label>
<p class="setting-note">Il blocco dell’orientamento è disponibile solo su alcuni browser e dispositivi; spesso richiede l’app installata o lo schermo intero.</p>
<label class="setting"><span><b>Animazioni</b><span class="mut sm">Transizioni e movimenti dell’interfaccia</span></span><input type="checkbox" data-set="animations" ${S.set.animations?"checked":""}></label>
<div class="settings-section-title settings-section-gap">Allenamento</div>
<label class="setting"><span><b>Suoni</b><span class="mut sm">Avvisi audio durante l’allenamento</span></span><input type="checkbox" data-set="sound" ${S.set.sound?"checked":""}></label>
<label class="setting"><span><b>Volume</b><span class="mut sm">Regola il volume degli avvisi</span></span><output id="volumeValue">${S.set.volume}%</output></label>
<input class="volume" type="range" min="0" max="100" step="5" value="${S.set.volume}" data-set="volume" aria-label="Volume avvisi">
<label class="setting"><span><b>Vibrazione</b><span class="mut sm">Vibra al termine di timer e recuperi</span></span><input type="checkbox" data-set="vib" ${S.set.vib?"checked":""}></label>
<label class="setting"><span><b>Conto alla rovescia</b><span class="mut sm">Segnale sonoro negli ultimi 3 secondi</span></span><input type="checkbox" data-set="countdown" ${S.set.countdown?"checked":""}></label>
<label class="setting"><span><b>Tieni acceso lo schermo</b><span class="mut sm">Durante la sessione, se supportato dal browser</span></span><input type="checkbox" data-set="keepScreenOn" ${S.set.keepScreenOn?"checked":""}></label>
<p class="mut sm">La vibrazione e lo schermo sempre acceso dipendono dal supporto del dispositivo e del browser.</p>
<div class="bar2"><button class="pri" data-a="close">Chiudi</button></div>`)}
/* views */
function editorHTML(){const n=S.cur.length,sets=S.cur.reduce((a,e)=>a+e.s,0);
let h=`<div class="top"><div><div class="h1">${esc(S.name||"Nuovo allenamento")}</div><div class="mut sm">${n} esercizi, ${sets} serie${n?", circa "+est()+" min":""}</div></div>${dirty()?'<span class="badge">Non salvato</span>':""}</div>`;
if(!n)h+='<div class="empty">Nessun esercizio.<br>Aggiungine uno o carica una scheda dai Preset.</div>';
S.cur.forEach((e,i)=>{h+=`<div class="card"><div class="idx">${i+1}</div><div class="grow"><b>${esc(e.n)}</b><div class="mut sm">${details(e)}</div></div><div class="acts"><button data-a="up" data-i="${i}" ${i?"":"disabled"} aria-label="Su">↑</button><button data-a="down" data-i="${i}" ${i<n-1?"":"disabled"} aria-label="Giù">↓</button><button data-a="edit" data-i="${i}" aria-label="Modifica">✎</button><button data-a="dup" data-i="${i}" aria-label="Duplica">⧉</button><button data-a="del" data-i="${i}" aria-label="Elimina">✕</button></div></div>`});
h+=`<div class="bar2"><button data-a="add">Aggiungi esercizio</button><button data-a="save" ${n?"":"disabled"}>Salva scheda</button><button data-a="clear" ${n?"":"disabled"}>Svuota</button></div><button class="pri start" data-a="start" ${n?"":"disabled"}>Avvia allenamento</button>`;return h}
function presetsHTML(){let h=`<div class="top"><div class="h1">Le tue schede</div><button data-a="backup">Backup</button></div>`;
if(!S.presets.length)h+='<div class="empty">Nessuna scheda salvata.<br>Crea un allenamento e premi Salva scheda.</div>';
S.presets.forEach((p,i)=>{const cur=S.name&&p.name.toLowerCase()===S.name.toLowerCase();h+=`<div class="card ${cur?"cur":""}"><div class="grow"><b>${esc(p.name)}</b><div class="mut sm">${p.ex.length} esercizi, ${p.ex.reduce((a,e)=>a+e.s,0)} serie${cur?", in uso":""}</div></div><div class="acts" style="gap:8px"><button style="width:auto;padding:0 12px" data-a="load" data-i="${i}">Carica</button><button data-a="delp" data-i="${i}" aria-label="Elimina">✕</button></div></div>`});return h}
/* exercise dialog */
let D=null;
const vtxt=(k,v)=>k==="w"||k==="t"?(v?human(v):"Off"):k==="r"?(v||"Off"):v;
function exDialog(){const e=D.e;const row=(l,k,st)=>`<div class="row"><span>${l}</span><div class="stp"><button data-a="stp" data-k="${k}" data-d="${-st}" aria-label="Meno">−</button><b id="v-${k}">${vtxt(k,e[k])}</b><button data-a="stp" data-k="${k}" data-d="${st}" aria-label="Più">+</button></div></div>`;
modal(`<h2>${D.i<0?"Nuovo esercizio":"Modifica esercizio"}</h2><input id="nm" list="dl" maxlength="40" placeholder="Nome esercizio" value="${esc(e.n)}" autocomplete="off">${row("Serie","s",1)}${row("Ripetizioni","r",1)}${row("Timer esercizio","w",5)}${row("Recupero","t",5)}<p class="mut sm">Ripetizioni a Off: esercizio solo a tempo. Timer a Off: a fine serie premi Fatto e parte il recupero.</p><div class="bar2"><button class="ghost" data-a="close">Annulla</button><button class="pri" data-a="exok">Conferma</button></div>`);
setTimeout(()=>{const i=$("#nm");if(i&&D.i<0)i.focus()},50)}
