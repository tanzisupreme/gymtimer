/* Suoni sintetizzati (Web Audio) e schermo sempre acceso (Wake Lock) */
/* audio */
let AC;const ac=()=>{try{AC=AC||new(window.AudioContext||window.webkitAudioContext)();if(AC.state==="suspended")AC.resume()}catch(e){}return AC};
function tone(f,t0,d,v){const o=AC.createOscillator(),g=AC.createGain();o.frequency.value=f;g.gain.setValueAtTime(0,t0);g.gain.linearRampToValueAtTime(v,t0+.01);g.gain.setValueAtTime(v,t0+d-.02);g.gain.linearRampToValueAtTime(0,t0+d);o.connect(g);g.connect(AC.destination);o.start(t0);o.stop(t0+d+.02)}
function beep(f,ms){if(!S.set.sound||!ac())return;try{tone(f,AC.currentTime,ms/1000,.25*S.set.volume/100)}catch(e){}}
function timerEnd(){if(S.set.vib&&navigator.vibrate)try{navigator.vibrate([200,100,200,100,400])}catch(e){}
if(!S.set.sound||!ac())return;try{let t=AC.currentTime;for(const[f,d]of[[880,.17],[0,.09],[880,.17],[0,.09],[880,.17],[0,.16],[1320,.6]]){if(f)tone(f,t,d,.3*S.set.volume/100);t+=d}}catch(e){}}
/* wake lock */
let WL;async function wake(){if(!S.set.keepScreenOn){unwake();return}try{if(navigator.wakeLock&&R&&!R.done)WL=await navigator.wakeLock.request("screen")}catch(e){}}
const unwake=()=>{try{WL&&WL.release()}catch(e){}WL=null};
document.addEventListener("visibilitychange",()=>{if(document.visibilityState==="visible"&&R&&!R.done)wake()});
