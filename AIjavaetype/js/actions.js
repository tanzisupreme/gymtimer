/* Gestione di tutti i click e dei tasti */
/* actions */
document.addEventListener("click",ev=>{const b=ev.target.closest("[data-a]");if(!b)return;const a=b.dataset.a,i=+b.dataset.i;
if(a==="close"&&b.id==="ovbg"&&ev.target!==b)return;
switch(a){
case"nav":S.view=b.dataset.v;render();break;
case"settings":settingsDialog();break;
case"undo":if(U)U();U=null;$("#toast").classList.remove("on");break;
case"add":{const l=S.cur[S.cur.length-1];D={i:-1,e:l?{...l,n:""}:{n:"",s:3,r:10,w:0,t:60}};exDialog();break}
case"edit":D={i,e:{...S.cur[i]}};exDialog();break;
case"dup":S.cur.splice(i+1,0,{...S.cur[i]});persist();render();break;
case"up":case"down":{const j=a==="up"?i-1:i+1;[S.cur[i],S.cur[j]]=[S.cur[j],S.cur[i]];persist();render();break}
case"del":{const u=undoable();S.cur.splice(i,1);persist();render();toast("Esercizio eliminato",u);break}
case"stp":{const k=b.dataset.k,lim={s:[1,20],r:[0,100],w:[0,3600],t:[0,600]}[k];D.e[k]=clamp(D.e[k]+ +b.dataset.d,lim[0],lim[1]);$("#v-"+k).textContent=vtxt(k,D.e[k]);break}
case"exok":{const n=$("#nm").value.trim();if(!n){$("#nm").focus();toast("Inserisci il nome dell’esercizio");break}D.e.n=n;D.i<0?S.cur.push(D.e):S.cur[D.i]=D.e;persist();closeModal();render();break}
case"close":closeModal();break;
case"clear":{const u=undoable();S.cur=[];S.name=null;S.snap=null;persist();render();toast("Allenamento svuotato",u);break}
case"save":modal(`<h2>Salva scheda</h2><input id="pn" maxlength="40" placeholder="Nome della scheda" value="${esc(S.name||"")}" autocomplete="off"><div class="bar2"><button class="ghost" data-a="close">Annulla</button><button class="pri" data-a="saveok">Salva</button></div>`);setTimeout(()=>$("#pn").focus(),50);break;
case"saveok":{const n=$("#pn").value.trim();if(!n){toast("Dai un nome alla scheda");break}const p={name:n,ex:S.cur.map(e=>({...e}))},j=S.presets.findIndex(x=>x.name.toLowerCase()===n.toLowerCase());j>=0?S.presets[j]=p:S.presets.push(p);S.name=n;S.snap=JSON.stringify(S.cur);persist();closeModal();render();toast(j>=0?"Scheda aggiornata":"Scheda salvata");break}
case"load":{const u=undoable(),p=S.presets[i];S.cur=p.ex.map(e=>({...e}));S.name=p.name;S.snap=JSON.stringify(S.cur);S.view="editor";persist();render();toast("Scheda caricata",u);break}
case"delp":{const u=undoable(),p=S.presets[i];S.presets.splice(i,1);if(S.name&&S.name.toLowerCase()===p.name.toLowerCase()){S.name=null;S.snap=null}persist();render();toast("Scheda eliminata",u);break}
case"backup":modal(`<h2>Backup schede</h2><p class="mut sm">Copia il testo per salvarlo altrove. Per ripristinare, incolla un backup qui sotto e premi Importa.</p><textarea id="bk">${esc(JSON.stringify(S.presets))}</textarea><div class="bar2"><button data-a="copy">Copia</button><button class="pri" data-a="imp">Importa</button><button class="ghost" data-a="close">Chiudi</button></div>`);break;
case"copy":{const t=$("#bk");t.select();try{navigator.clipboard.writeText(t.value).then(()=>toast("Copiato"),()=>toast("Seleziona il testo e copialo a mano"))}catch(e){toast("Seleziona il testo e copialo a mano")}break}
case"imp":{try{const arr=JSON.parse($("#bk").value);if(!Array.isArray(arr))throw 0;let n=0;arr.forEach(p=>{if(!p||!p.name||!Array.isArray(p.ex))return;const q={name:String(p.name).slice(0,40),ex:p.ex.map(clean)},j=S.presets.findIndex(x=>x.name.toLowerCase()===q.name.toLowerCase());j>=0?S.presets[j]=q:S.presets.push(q);n++});persist();closeModal();render();toast(n+" schede importate")}catch(e){toast("Il testo non è un backup valido")}break}
case"start":if(!S.cur.length)break;if(S.set.orientation!=="auto")applyOrientation(S.set.orientation,false);R={steps:build(),i:0,sets:0,t0:Date.now()};ac();wake();enter(0);break;
case"pause":R.rem=R.end-Date.now();R.paused=true;render();break;
case"resume":R.end=Date.now()+R.rem;R.paused=false;render();break;
case"add15":if(R.paused)R.rem+=15000;else R.end+=15000;R.dur+=15;R.left+=15;upd();break;
case"done":R.sets++;advance();break;
case"skip":advance();break;
case"back":if(R.i>0)enter(R.i-1);break;
case"stop":if(R.stopArm){finish()}else{R.stopArm=true;render();setTimeout(()=>{if(R&&!R.done){R.stopArm=false;render()}},3000)}break;
case"close-s":R=null;unwake();render();break;
}});
document.addEventListener("keydown",ev=>{if(ev.key==="Enter"){if(ev.target.id==="nm")$("[data-a=exok]").click();if(ev.target.id==="pn")$("[data-a=saveok]").click()}if(ev.key==="Escape")closeModal()});
$("#ov").addEventListener("click",ev=>{if(ev.target.id==="ov")closeModal()});
document.addEventListener("input",ev=>{if(ev.target.matches('[data-set="volume"]'))$("#volumeValue").textContent=ev.target.value+"%"});
document.addEventListener("change",ev=>{const el=ev.target.closest("[data-set]");if(!el)return;const key=el.dataset.set;const value=key==="volume"?clamp(+el.value,0,100):el.type==="checkbox"?el.checked:el.value;S.set[key]=value;persist();if(key==="theme"||key==="animations")applyAppearance();if(key==="orientation")applyOrientation(value);if(key==="keepScreenOn"){if(S.set.keepScreenOn)wake();else unwake()}});
