/* Stato applicazione: preset, allenamento corrente, salvataggio */
const savedSettings=store.get("rl:set",{})||{};
let S={presets:store.get("rl:presets",null),cur:store.get("rl:cur",[]),name:store.get("rl:name",null),snap:store.get("rl:snap",null),set:{sound:typeof savedSettings.sound==="boolean"?savedSettings.sound:true,vib:typeof savedSettings.vib==="boolean"?savedSettings.vib:true,countdown:typeof savedSettings.countdown==="boolean"?savedSettings.countdown:true,keepScreenOn:typeof savedSettings.keepScreenOn==="boolean"?savedSettings.keepScreenOn:true,volume:Number.isFinite(savedSettings.volume)?clamp(savedSettings.volume,0,100):70},view:"editor"};
if(!S.presets)S.presets=[{name:"Full body base",ex:[{n:"Squat",s:3,r:10,w:0,t:90},{n:"Flessioni",s:3,r:12,w:0,t:60},{n:"Plank",s:3,r:0,w:45,t:30}]}];
const persist=()=>{store.set("rl:presets",S.presets);store.set("rl:cur",S.cur);store.set("rl:name",S.name);store.set("rl:snap",S.snap);store.set("rl:set",S.set)};
const dirty=()=>S.name?JSON.stringify(S.cur)!==S.snap:S.cur.length>0;
const details=e=>e.s+" serie"+(e.r>0?" × "+e.r+" rip.":"")+(e.w>0?", timer "+human(e.w):"")+", "+(e.t>0?"recupero "+human(e.t):"senza recupero");
const est=()=>Math.max(1,Math.round(S.cur.reduce((a,e)=>a+e.s*((e.w>0?e.w:e.r>0?e.r*3:30)+e.t),0)/60));
