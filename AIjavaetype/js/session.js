/* Sessione guidata: passi, timer, anello, render principale */
/* session */
let R=null;const C=565.5;
const build=()=>{const a=[];S.cur.forEach((e,ei)=>{for(let k=1;k<=e.s;k++){a.push({k:"work",e,ei,set:k});if(e.t>0&&!(ei===S.cur.length-1&&k===e.s))a.push({k:"rest",e,ei,set:k})}});return a};
function enter(i){R.i=i;const st=R.steps[i],d=st.k==="rest"?st.e.t:st.e.w;R.dur=d;R.timed=d>0;R.left=d;R.paused=false;R.stopArm=false;if(R.timed)R.end=Date.now()+d*1000;render()}
function advance(){R.i+1>=R.steps.length?finish():enter(R.i+1)}
function finish(){R.done=true;R.total=Date.now()-R.t0;unwake();render()}
function sessionHTML(){if(R.done)return`<div class="sess"><div class="name" style="margin-top:20px">Allenamento completato</div><div class="mut">${esc(S.name||"Allenamento libero")}</div><div class="stats"><div><b>${fmt(R.total/1000)}</b><span class="mut sm">durata</span></div><div><b>${R.sets}</b><span class="mut sm">serie fatte</span></div><div><b>${S.cur.length}</b><span class="mut sm">esercizi</span></div></div><div class="ctr"><button class="pri big" data-a="close-s">Chiudi</button></div></div>`;
const st=R.steps[R.i],e=st.e,rest=st.k==="rest",nw=R.steps.slice(R.i+1).find(s=>s.k==="work");
const nxt=nw?(nw.e===e?`${esc(e.n)}, serie ${nw.set} di ${e.s}`:`${esc(nw.e.n)}, ${nw.e.s} serie`):"Fine allenamento";
const center=R.timed?`<div id="tm">${fmt(R.left)}</div><div class="mut">${rest?"recupera":e.r>0?e.r+" ripetizioni":"in corso"}</div>`:`<div class="reps">${e.r}</div><div class="mut">ripetizioni</div>`;
const main=!R.timed?`<button class="pri big" data-a="done">Fatto</button>`:R.paused?`<button class="pri big" data-a="resume">Riprendi</button>`:`<button class="pri big" data-a="pause">Pausa</button>`;
return`<div class="sess ${rest?"rest":""}"><div class="bar"><i style="width:${R.i/R.steps.length*100}%"></i></div><div class="mut">${rest?"Recupero":"Esercizio "+(st.ei+1)+" di "+S.cur.length+", serie "+st.set+" di "+e.s}</div><div class="name">${rest?"Recupera":esc(e.n)}</div><div class="ringw"><svg viewBox="0 0 200 200"><circle class="rb" cx="100" cy="100" r="90"/><circle id="rg" class="rf" cx="100" cy="100" r="90" style="stroke-dashoffset:${R.timed?C*(1-R.left/R.dur):0}"/></svg><div class="rt">${center}</div></div><div class="mut">Poi: ${nxt}</div><div class="ctr"><button data-a="back" aria-label="Indietro" ${R.i?"":"disabled"}>◀</button>${main}<button data-a="skip" aria-label="Salta">▶</button></div><div class="ctr" style="margin-top:0">${rest&&R.timed?'<button class="big" style="min-height:48px;font-size:16px" data-a="add15">+15 secondi</button>':""}<button class="big ghost" style="min-height:48px;font-size:16px;width:auto" data-a="stop">${R.stopArm?"Tocca ancora per terminare":"Termina"}</button></div></div>`}
function upd(){const t=$("#tm"),g=$("#rg");if(t)t.textContent=fmt(R.left);if(g)g.style.strokeDashoffset=C*(1-R.left/R.dur)}
setInterval(()=>{if(!R||R.done||!R.timed||R.paused)return;const ms=R.end-Date.now(),left=Math.max(0,Math.ceil(ms/1000));
if(left!==R.left){R.left=left;upd();if(left>0&&left<=3)beep(660,90)}
if(ms<=0){timerEnd();if(R.steps[R.i].k==="work")R.sets++;advance()}},150);
function render(){document.body.classList.toggle("run",!!R);
$("#app").innerHTML=R?sessionHTML():S.view==="editor"?editorHTML():presetsHTML();
document.querySelectorAll("nav button").forEach(b=>b.classList.toggle("on",b.dataset.v===S.view));
$("#bs").textContent=S.set.sound?"Suono on":"Suono off";$("#bv").textContent=S.set.vib?"Vibra on":"Vibra off"}
