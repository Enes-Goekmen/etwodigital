// Public website interactions imported from the approved design reference.
// DOM queries and global subscriptions are scoped to this route.
export function mountLanding(root, submitContact) {
let alive=true,submitting=false;
const controller=new AbortController(),observers=[],frames=new Set(),timers=new Set();
const byId=id=>root.querySelector('#'+CSS.escape(id));
const addEventListener=(type,listener,options={})=>window.addEventListener(type,listener,{...options,signal:controller.signal});
const matchMedia=query=>window.matchMedia(query);
const watchMedia=(media,cb)=>media.addEventListener('change',cb,{signal:controller.signal});
class ScopedIntersectionObserver extends window.IntersectionObserver {constructor(...args){super(...args);observers.push(this)}}
class ScopedResizeObserver extends window.ResizeObserver {constructor(...args){super(...args);observers.push(this)}}
const requestAnimationFrame=cb=>{if(!alive)return 0;const frame=window.requestAnimationFrame(t=>{frames.delete(frame);if(alive)cb(t)});frames.add(frame);return frame};
const cancelAnimationFrame=frame=>{window.cancelAnimationFrame(frame);frames.delete(frame)};
const setTimeout=(cb,ms)=>{if(!alive)return 0;const timer=window.setTimeout(()=>{timers.delete(timer);if(alive)cb()},ms);timers.add(timer);return timer};
const clearTimeout=timer=>{window.clearTimeout(timer);timers.delete(timer)};

const $=q=>root.querySelector(q),id=q=>byId(q)
function menu(open){$('.links').classList.toggle('show',open);$('.menu').setAttribute('aria-expanded',open);$('.menu').setAttribute('aria-label',open?'Menü schließen':'Menü öffnen');$('.menu').innerHTML=open?'<i class="public-icon" data-icon="close" aria-hidden="true"></i>':'<i class="public-icon" data-icon="menu" aria-hidden="true"></i>'}$('.menu').onclick=()=>menu(!$('.links').classList.contains('show'));$('.links').onclick=()=>menu(false);addEventListener('keydown',e=>{if(e.key==='Escape')menu(false)})
const c=$('canvas'),ctx=c.getContext('2d'),still=matchMedia('(prefers-reduced-motion: reduce)').matches
function resize(){c.width=c.offsetWidth;c.height=c.offsetHeight}
resize();addEventListener('resize',resize)
let last=-100
function draw(t){if(!still&&c.offsetWidth)requestAnimationFrame(draw);if(scrollY>c.height||t-last<48)return;last=t;const w=c.width,h=c.height;ctx.clearRect(0,0,w,h);ctx.lineCap='round';ctx.lineWidth=2.6
for(let x=6;x<w;x+=15)for(let y=8;y<h;y+=22){let u=x/w,v=y/h,r=Math.hypot((u-.5)*1.5,(v-.44)*.95),q=Math.min(1,Math.max(0,(r-.42)*3.6))*Math.min(1,v*6),b=(Math.sin(r*32+u*5-t*.00085+Math.sin(v*10+u*7+t*.00045)*2)+1)/2,k=.11+.89*Math.pow(b,4);if(q<.01)continue;ctx.strokeStyle='rgba(195,229,255,'+q*(.12+.78*k)+')';ctx.beginPath();ctx.moveTo(x,y);ctx.lineTo(x,y+q*(4+11*k));ctx.stroke()}}draw(0)
const assets=["/landing/asset-02.jpg","/landing/asset-03.jpg","/landing/asset-04.jpg","/landing/asset-05.jpg","/landing/asset-06.jpg","/landing/asset-07.jpg","/landing/asset-08.jpg"]
const work=[['Street Dogs','Webdesign · Social Media','Street<br>Dogs.','Zum Menü','#ffbf9b','#120f10','white','#e44024',0],['White Fashion','Webshop · Terminbuchung','White<br>Fashion','Kollektion','#e7e2de','#f8f2ed','#352722','#75605a',1],['Schnitzel Zone','Designkonzept · Gastronomie','Schnitzel Zone','Speisekarte','#ffdc99','#100e02','white','#e5891b'],['Band-Amir','Designkonzept · Gastronomie','Band-Amir','Tisch reservieren','#bfcedc','#081625','white','#25687c'],['Huqqa Zone','Website · Tischreservierung','Huqqa<br>Zone','Tisch reservieren','#e8dcc8','#1c140f','#f6efe3','#a07a4c']]
const marks=["/landing/asset-11.png","/landing/asset-12.png","/landing/asset-13.png","/landing/asset-14.png","/landing/asset-15.svg"]
const services=[['Webdesign','Wir planen die Seitenstruktur, gestalten die Oberfläche und optimieren den Weg zur Anfrage.','M3 4H21V20H3ZM3 9H21M9 10V20'],['Webshops','Von der ersten Produktansicht bis zur Zahlung gestalten wir den Einkauf auf jedem Gerät.','M4 8H20L22 21H2ZM8 10V6a4 4 0 0 1 8 0v4'],['App-Entwicklung','Wir skizzieren die wichtigsten Abläufe und entwickeln daraus einen klickbaren Prototyp und deine App.','M6 2H18V22H6ZM10 18H14'],['Social Media Marketing','Wir planen Themen, drehen Reels und betreuen deine Kampagnen.','M3 5H16V19H3ZM16 10L22 6V18L16 14Z'],['Branding & Design','Wir entwerfen Logo, Farben und Typografie für einen wiedererkennbaren Auftritt.','M12 2L22 8L12 14L2 8ZM2 13L12 19L22 13M2 17L12 23L22 17'],['SEO','Wir prüfen Suchanfragen, Seiteninhalte und Technik, damit Kunden dein Angebot leichter finden.','M18 10A8 8 0 1 1 2 10A8 8 0 1 1 18 10M16 16L22 22'],['Hosting & Wartung','Wir kümmern uns um Updates, Backups und den laufenden Betrieb deiner Website.','M2 3H22V10H2ZM2 14H22V21H2ZM6 6H8M6 17H8'],['Website-Redesign','Wir überarbeiten Navigation, Texte und Gestaltung und erhalten bestehende Inhalte, die gut funktionieren.','M3 10A9 9 0 0 1 19 6L21 9M21 3V9H15M21 14A9 9 0 0 1 5 18L3 15M3 21V15H9'],['ERP-Software','Unser ERP-System für Autohäuser: Deine Kunden lassen ihr Fahrzeug online bewerten. Teste es in der Live-Demo.','M3 3H10V12H3ZM14 3H21V8H14ZM14 12H21V21H14ZM3 16H10V21H3Z']]
const strokeIcon=d=>'<svg viewBox="0 0 24 24" aria-hidden="true"><path d="'+d+'"/></svg>'
let pos=0
const posts=[
  ['09','Street Dogs'],
  ['07','Helal Corn Dogs'],
  ['04','20 % auf alles'],
  ['18','Der längste Corn Dog'],
  ['13','50 € Challenge']
]
function slide(d){const R=$('.reels'),before=new Map([...R.children].map(el=>[el.dataset.i,el.getBoundingClientRect()]));pos=(pos+d+5)%5;R.innerHTML=posts.map((_,j)=>{let i=(pos+j+3)%5,[clip,title]=posts[i];return '<button class="phone" data-i="'+i+'"><img loading="lazy" decoding="async" src="/landing/dogs-'+clip+'.jpg" alt=""><span><i class="public-icon" data-icon="play" aria-hidden="true"></i><br>'+title+'</span></button>'}).join('');if(!d||still)return;R.classList.add('ready');[...R.children].forEach(el=>{const a=before.get(el.dataset.i);if(!a)return;const b=el.getBoundingClientRect(),sp=b.width/el.offsetWidth,dx=(a.left+a.width/2-b.left-b.width/2)/sp;if(Math.abs(dx)*sp>b.width*2.6)el.animate([{opacity:0,transform:'translateX('+d*40+'px)'},{opacity:1,transform:'none'}],{duration:360,easing:'cubic-bezier(.23,1,.32,1)'});else el.animate([{transform:'translateX('+dx+'px) scale('+a.width/b.width+')'},{transform:'none'}],{duration:420,easing:'cubic-bezier(.23,1,.32,1)'})})}slide(0)
$('.arrows button:first-child').onclick=()=>slide(-1);$('.arrows button:last-child').onclick=()=>slide(1);$('.reels').onclick=e=>{const el=e.target.closest('[data-i]');if(el)showPost(+el.dataset.i)};$('dialog .round').onclick=()=>$('dialog').close()
function showPost(i){
  const [clip,title]=posts[i]
  const video=document.createElement('video')
  video.playsInline=true
  video.controls=true
  video.autoplay=true
  video.setAttribute('aria-label',title)
  video.poster='/landing/dogs-'+clip+'.jpg'
  video.src='/landing/dogs-'+clip+'.mp4'
  id('media').replaceChildren(video)
  $('dialog').showModal()
}
$('dialog').onclose=()=>{
  const video=id('media').querySelector('video')
  if(video){
    video.pause()
    video.removeAttribute('src')
    video.load()
  }
  setTimeout(()=>{if(!$('dialog').open)id('media').replaceChildren()},200)
}
function swipe(q,fn){let x;$(q).addEventListener('touchstart',e=>x=e.touches[0].clientX);$(q).addEventListener('touchend',e=>{let dx=x-e.changedTouches[0].clientX;if(Math.abs(dx)>50)fn(dx>0?1:-1)})}swipe('.reels',slide)
const times=['09:30','10:30','13:00','14:30','16:00','17:30'],opts=['Website / Shop','Mobile App','Branding','Social Media','SEO / Hosting','Redesign','Software / ERP'],today=new Date();today.setHours(0,0,0,0);let date=new Date(today),ti=1,oi=0
function advance(){while([0,6].includes(date.getDay())||date<=today)date.setDate(date.getDate()+1)}advance()
function buttons(q,arr,active,cb){$(q).innerHTML=arr.map((x,i)=>'<button type="button" class="'+(i===active?'on':'')+'">'+x+'</button>').join('');$(q).querySelectorAll('button').forEach((el,i)=>el.onclick=()=>{cb(i);render()})}
let arcAt=null,arcRaf
function arcTo(goal){const a=id('arc'),l=a.getTotalLength(),set=f=>{const pt=a.getPointAtLength(l*f);a.style.strokeDasharray=l*f+' '+l;id('knob').setAttribute('cx',pt.x);id('knob').setAttribute('cy',pt.y);arcAt=f}
cancelAnimationFrame(arcRaf);if(arcAt===null||still)return set(goal);const from=arcAt,t0=performance.now();(function step(t){const p=Math.min(1,(t-t0)/320),e=1-Math.pow(1-p,4);set(from+(goal-from)*e);if(p<1)arcRaf=requestAnimationFrame(step)})(t0)}
function render(){id('notice').textContent='';buttons('#times',times,ti,i=>ti=i);buttons('.options',opts,oi,i=>oi=i);let time=times[ti],end=Number(time.slice(0,2))+(time.endsWith('30')?1:0);id('hour').textContent=time+' – '+end+(time.endsWith('30')?':00':':30');arcTo(ti/5)
let y=date.getFullYear(),m=date.getMonth(),first=new Date(y,m,1);id('prev').disabled=first<=today||new Date(y,m,0)<=today;id('month').textContent=date.toLocaleDateString('de-AT',{month:'long',year:'numeric'});id('day').textContent=date.toLocaleDateString('de-AT',{day:'numeric',month:'short'});let grid=$('.dates');grid.innerHTML='Mo Di Mi Do Fr Sa So'.split(' ').map(d=>'<b>'+d+'</b>').join('')+'<i></i>'.repeat((first.getDay()+6)%7)
for(let d=1;d<=new Date(y,m+1,0).getDate();d++){let b=document.createElement('button'),v=new Date(y,m,d);b.type='button';b.textContent=d;b.disabled=v<=today||[0,6].includes(v.getDay());if(d===date.getDate())b.className='on';b.onclick=()=>{date=v;render()};grid.append(b)}
id('summary').textContent=date.toLocaleDateString('de-AT')+' · '+time+' Uhr';id('choice').textContent=opts[oi]}
function change(n){date=new Date(date.getFullYear(),date.getMonth()+n,1);advance();render()}id('prev').onclick=()=>change(-1);id('next').onclick=()=>change(1);render();$('form').onsubmit=async e=>{e.preventDefault();if(submitting)return;const f=e.currentTarget,notice=id('notice'),button=f.querySelector('.forward');if(!f.reportValidity())return;submitting=true;button.disabled=true;notice.dataset.error='false';notice.textContent='Anfrage wird gesendet …';const data=new FormData(f);try{const receipt=await submitContact({contact:String(data.get('contact')||'').trim(),email:String(data.get('email')||'').trim(),phone:String(data.get('phone')||'').trim(),interests:opts[oi],notes:'Terminwunsch: '+date.toLocaleDateString('de-AT')+' um '+times[ti]+' Uhr (Wien), 30 Minuten, online. Projektfokus: '+opts[oi]+(data.get('message')?'\nNachricht: '+data.get('message'):''),consent:data.get('consent')==='on',websiteUrl:String(data.get('websiteUrl')||'')});if(!alive)return;f.reset();notice.textContent='Danke! Deine Anfrage #'+receipt.id+' ist bei uns angekommen. Wir bestätigen deinen Termin persönlich.'}catch(err){if(!alive)return;notice.dataset.error='true';notice.textContent=err instanceof Error&&err.message.startsWith('Zu viele Anfragen')?err.message:'Senden fehlgeschlagen. Bitte prüfe deine Angaben und versuche es erneut.'}finally{submitting=false;if(alive)button.disabled=false}}

;

(()=>{
const bot=byId('buddy'),ridge=root.querySelector('.ridge'),brand=root.querySelector('nav .icon'),quiet=matchMedia('(prefers-reduced-motion: reduce)'),nav=root.querySelector('nav')
const second=false;let lastY=scrollY,timer,wait,frame
function place(){
frame=0
const w=innerWidth,h=innerHeight,origin=ridge.getBoundingClientRect().top,small=!second,logo=brand.getBoundingClientRect(),size=w<761?46:60,base=(w<600?88:112)*(second?.82:1),
p=Math.max(0,Math.min(1,scrollY/Math.max(1,origin+scrollY-h*.28))),t=quiet.matches?(p>.45?1:0):p*p*(3-2*p),
x=w/2+(second?1:-1)*base*.47*(1-t)+((small?logo.left+logo.width/2:w-size*.56)-w/2)*t,
initialY=Math.min(origin+(second?9:0),h-base*.55)*(1-t)+(small?logo.top+logo.height/2:h*.73)*t;let y=initialY;if(second&&t>.97&&w<1350){const boxes=Array.from(root.querySelectorAll("form button, input, .arrows button, .tile .round, .ticket, .time, .phone:nth-child(3)")).map(n=>n.getBoundingClientRect()).filter(r=>r.right>w-size-4&&r.bottom>0&&r.top<h);for(let i=0;i<32;i++){let target=initialY+(i%2?1:-1)*Math.ceil(i/2)*size*.6;if(target<110||target>h-size*.65)continue;if(!boxes.some(r=>target>r.top-size*.55&&target<r.bottom+size*.55)){y=target;break}}}
bot.style.transform='translate3d('+(x-58)+'px,'+(y-58)+'px,0) scale('+((base+(size-base)*t)/116)+')'
if(!second)brand.style.opacity=small?Math.max(0,1-t**12):1
bot.style.pointerEvents=t>0&&t<.99?'none':'auto'
if(quiet.matches)return
const dir=Math.sign(scrollY-lastY);lastY=scrollY
if(dir){look(0,dir*3,dir*6);clearTimeout(wait);wait=setTimeout(()=>look(0,0,0),350)}
}
function look(x,y,a){bot.style.setProperty('--x',x+'px');bot.style.setProperty('--y',y+'px');bot.style.setProperty('--lean',a+'deg')}
function schedule(){if(!frame)frame=requestAnimationFrame(place)}
function wave(){if(quiet.matches)return;bot.classList.add('wave');clearTimeout(timer);timer=setTimeout(()=>bot.classList.remove('wave'),1480)}
bot.onclick=wave;bot.onpointerenter=wave
addEventListener('pointermove',e=>{if(quiet.matches||e.pointerType!='mouse')return;let r=bot.getBoundingClientRect(),dx=e.clientX-r.left-r.width/2,dy=e.clientY-r.top-r.height/2;look(3*Math.tanh(dx/150),2*Math.tanh(dy/100),4*Math.tanh(dx/180))})
addEventListener('scroll',schedule,{passive:true});addEventListener('resize',schedule);new ScopedResizeObserver(schedule).observe(nav);place()
})()

;

(()=>{
const f=root.querySelector('.book form'),book=f.parentNode,topbox=document.createElement('div'),action=document.createElement('a'),wide=matchMedia('(min-width:1000px)'),anchors=[...root.querySelectorAll('a[href="#termin"]')]
topbox.id='topbook';topbox.innerHTML='<small>Terminwunsch · Bestätigung folgt persönlich</small>';action.className='btn';action.href='#topbook';action.innerHTML='Erstgespräch planen <b><i class="public-icon" data-icon="arrow-up" aria-hidden="true"></i></b>'
function changeLayout(){
if(wide.matches){root.querySelector('.ridge').before(topbox);topbox.prepend(f);book.append(action)}
else{book.append(f);action.remove();topbox.remove()}
anchors.forEach(a=>a.href=wide.matches?'#topbook':'#termin')
}
watchMedia(wide,changeLayout);changeLayout()
})()

;

(()=>{
const f=root.querySelector('form'),get=q=>f.querySelector(q),fields=[...f.querySelectorAll('input')],options=get('.options'),cal=get('.cal'),time=get('.time'),ticket=get('.ticket')
ticket.hidden=true;ticket.querySelector('button').remove()
f.classList.add('flow')
const block=document.createElement('div')
block.innerHTML='<div class="split"><small>Erstgespräch · 30 Min.</small><small id="step"></small></div><div class="progress"><i></i><i></i><i></i></div><h3 tabindex="-1" aria-live="polite"></h3><div class="pages"><div class="widget first"></div><div class="second"></div><div class="third"><div class="review"></div></div></div><div class="controls"><button type="button" class="back"><i class="public-icon" data-icon="arrow-left" aria-hidden="true"></i> Zurück</button><button type="button" class="btn forward"></button></div>'
f.prepend(block)
get('.first').append(options);get('.second').append(cal,time)
fields.forEach((v,i)=>{const label=document.createElement('label');label.textContent=['Dein Name *','E-Mail-Adresse *','Telefonnummer (optional)'][i];v.placeholder='';label.append(v);get('.third').append(label)})
block.append(get('#notice'));get('.focus').remove()

const consentLabel=document.createElement('label');consentLabel.className='consent-row';consentLabel.innerHTML='<input name="consent" type="checkbox" required><span>Ich bin mit der Speicherung meiner Angaben zur Bearbeitung der Anfrage einverstanden. <a href="/datenschutz" target="_blank" rel="noopener">Datenschutzerklärung</a></span>';get('.third').append(consentLabel);fields.push(consentLabel.querySelector('input'));
const honeypot=document.createElement('div');honeypot.hidden=true;honeypot.className='honeypot';honeypot.innerHTML='<label>Website<input name="websiteUrl" maxlength="255" tabindex="-1" autocomplete="off"></label>';f.append(honeypot);
const note=document.createElement('label');note.innerHTML='Nachricht (optional)<textarea name="message" rows="2" maxlength="3000" placeholder="Erzähl uns kurz von deinem Projekt."></textarea>';get('.third').insertBefore(note,consentLabel);

let s=0,shown=false
const calm=matchMedia('(prefers-reduced-motion: reduce)')
function show(n){
const dir=Math.sign(n-s),h0=f.offsetHeight
s=n
get('#step').textContent='Schritt '+(s+1)+' von 3'
get('h3').textContent=['Worum geht’s?','Wann passt es dir?','Wie erreichen wir dich?'][s]
get('.review').textContent=get('#choice').textContent+' · '+get('#summary').textContent+' · Online'
Array.from(get('.pages').children).forEach((el,i)=>el.hidden=s!==i)
f.querySelectorAll('.progress i').forEach((el,i)=>el.classList.toggle('filled',i<=s))
get('.back').hidden=!s
get('.forward').innerHTML=['Weiter zur Terminauswahl <i class="public-icon" data-icon="arrow-right" aria-hidden="true"></i>','Weiter zu deinen Daten <i class="public-icon" data-icon="arrow-right" aria-hidden="true"></i>','Termin anfragen <i class="public-icon" data-icon="arrow-up-right" aria-hidden="true"></i>'][s]
get('#notice').textContent=''
fields.forEach(v=>v.disabled=s!==2)
if(shown&&dir&&!calm.matches){const ease='cubic-bezier(.23,1,.32,1)',h1=f.offsetHeight;get('.pages').children[s].animate([{opacity:0,transform:'translateX('+dir*18+'px)'},{opacity:1,transform:'none'}],{duration:260,easing:ease});if(h0!==h1)f.animate([{height:h0+'px'},{height:h1+'px'}],{duration:260,easing:ease})}
shown=true
}
function move(n){show(n);get('h3').focus({preventScroll:true});if(f.getBoundingClientRect().top<80||f.getBoundingClientRect().bottom>innerHeight-12)f.scrollIntoView({block:'start'})}
get('.back').onclick=()=>move(s-1)
get('.forward').onclick=()=>{if(s<2)move(s+1);else f.requestSubmit()}
show(0)
})()

;

(()=>{
})()

;

(()=>{
const dialog=document.createElement('dialog');dialog.id='caseView';root.append(dialog)
const shots={0:'/landing/asset-16.jpg',1:'/landing/asset-17.jpg',3:'/landing/asset-18.jpg'}
const caseUrls={0:'https://www.streetdogswien.at/',1:'https://www.whitefashion.at/',3:'https://www.bandamirrestaurant.at/'},caseSoon=[2, 4];shots[4]='/landing/asset-19.webp';
const cases=[
['Street Dogs','Vom ersten Reel bis zur Großbestellung','Streetfood für Feiern direkt per WhatsApp anfragen.','Website','Bestellweg','599.470','Aufrufe auf Instagram & TikTok in 3 Monaten','Für Street Dogs haben wir eine eigene Fläche für Feiern gestaltet. Eine Collage zeigt die Auswahl, der WhatsApp-Button öffnet eine vorbereitete Anfrage. In den Reels erzählt der Gründer selbst, was hinter dem Angebot steckt.'],
['White Fashion','Vom Wunschkleid zur Anprobe','Kollektion und Terminwahl in einem Entwurf.','Shop','Kollektion','1.262','Terminbuchungen für Anproben','Der Entwurf stellt die Kleider in den Mittelpunkt. Wer ein Modell gefunden hat, soll direkt von der Kollektion zur Terminwahl für eine Anprobe gelangen.'],
['Schnitzel Zone','Mit wenigen Klicks zur Speisekarte','Ein digitaler Auftritt rund um die Wortmarke.','Menü','Navigation','300+','Google-Bewertungen generiert','Im Designkonzept dient die markante Wortmarke als Ausgangspunkt. Die Speisekarte ist direkt im ersten Bildschirm erreichbar. Auf dem Handy bleibt der Weg zum Angebot genauso kurz.'],
['Band-Amir','Ein Platz am Tisch, direkt von der Startseite','Das runde Signet als Zentrum des Restaurantauftritts.','Marke','Gestaltung','Tisch','Reservierung','Das Konzept gibt dem filigranen Signet Raum auf dunklem Grund. Für Gäste steht die Tischreservierung im Vordergrund. Der Entwurf zeigt die Gestaltung für Desktop und Smartphone.'],['Huqqa Zone','Vom ersten Klick zum Lieblingstisch','Online-Tischreservierung für Gäste und ein digitaler Tischplan für das Team.','Online','Tischreservierung für Gäste','Tischplan','Übersicht für das Team','Für die Shisha-Lounge Huqqa Zone in Wien-Simmering haben wir eine Website mit warmer, ruhiger Bildsprache gestaltet. Gäste reservieren ihren Tisch direkt online. Das Team sieht alle Reservierungen übersichtlich im Tischplan und behält auch an vollen Abenden den Überblick.']]
const box=root.querySelector('.offerGrid'),q=id('moreFinder'),cta=id('showOffers')
function icon(i){return '<div class="agIcon">'+strokeIcon(services[i][2])+'</div>'}
function openView(markup,topic){
dialog.innerHTML='<button class="round" aria-label="Schließen"><i class="public-icon" data-icon="close" aria-hidden="true"></i></button>'+markup+'<button class="action ask">Erstgespräch vereinbaren</button>'
dialog.querySelector('.round').onclick=()=>dialog.close();dialog.querySelector('.ask').onclick=()=>{dialog.close();while(!$('.back').hidden)$('.back').click();oi=topic;render();$(innerWidth>=1000?'#topbook':'#termin').scrollIntoView()}
if(!dialog.open)dialog.showModal();dialog.scrollTop=0
}
const keys=['homepage website','shop ecommerce','mobile','reels instagram marketing','logo marke','google suche','pflege','neugestaltung','erp software autohaus fahrzeugbewertung warenwirtschaft']
const order=[0,3,8,4,5,1,2,6,7],topics=[0,0,1,3,2,4,4,5,6]
function offers(){
const use=order.filter((i,j)=>q.hidden?j<4:(services[i].slice(0,2).join(' ')+' '+keys[i]).toLowerCase().includes(q.value.toLowerCase().trim()))
box.replaceChildren();id('noOffer').hidden=use.length>0
use.forEach(i=>{let [a,d]=services[i],btn=document.createElement('button');btn.className='offer';btn.innerHTML=icon(i)+'<h3>'+a+'</h3><p>'+d+'</p><strong>'+(i===8?'Zur Live-Demo':'Mehr erfahren')+'</strong>';btn.onclick=i===8?()=>id('autohaus').scrollIntoView({behavior:'smooth'}):()=>openView(icon(i)+'<h3>'+a+'</h3><p>'+d+'</p><br><p>'+['Gemeinsam legen wir fest, welche Informationen auf die Startseite gehören und welche Aktion für deine Besucher am wichtigsten ist.','Wir planen Produktseiten, Warenkorb und Checkout und prüfen den Ablauf auf dem Smartphone.','Wir beginnen mit der wichtigsten Aufgabe deiner App und testen sie in einer klickbaren Vorschau.','Wir entwickeln aus deinen Themen ein Konzept mit Drehplan, Schnitt und Untertiteln.','Wir halten Farben, Schrift und Logoeinsatz in einem Leitfaden für dein Team fest.','Wir priorisieren die Seiten, auf denen Interessenten am ehesten zu einer Anfrage gelangen.','Wir stimmen ab, welche Systeme wir betreuen und wie oft wir Sicherungen erstellen.','Wir sichten die bestehende Website gemeinsam und entscheiden, was erhalten bleibt.','In der Live-Demo siehst du, wie das ERP im Autohaus-Alltag funktioniert.'][i]+'</p>',topics[i]);box.append(btn)})}
cta.onclick=()=>{q.hidden=!q.hidden;q.value='';cta.textContent=q.hidden?'Alle Leistungen':'Weniger anzeigen';cta.setAttribute('aria-expanded',!q.hidden);offers();if(!q.hidden)q.focus()};q.oninput=offers;offers()
root.querySelectorAll('.proofs article').forEach((a,i)=>a.insertAdjacentHTML('afterbegin',icon([4,2,6][i])))
const logos=marks.map((m,i)=>'<a class="l'+i+'" href="#case'+i+'" aria-label="'+work[i][0]+'"><img alt="'+work[i][0]+'" src="'+m+'"></a>').join('')
const set='<div class="logoset">'+logos+logos.replaceAll('<a ','<a tabindex="-1" aria-hidden="true" ')+'</div>'
$('.track').innerHTML=set+set.replaceAll('<a ','<a tabindex="-1" aria-hidden="true" ')
function picture(i){const [name,desc,title,action,bg,ink,fg,accent,img]=work[i]
return '<div class="mock m'+i+'" style="--ink:'+ink+';--fg:'+fg+';--accent:'+accent+'"><div class="device">'+(shots[i]?'<div class="screen shot"><img src="'+shots[i]+'" alt="Startseite von '+name+'"></div>':i<2?'<div class="screen '+(i?'fashion':'')+'"><img src="'+assets[img]+'" alt=""><strong>'+name+'</strong><h3>'+title+'</h3><span>'+action+'　<i class="public-icon" data-icon="arrow-up-right" aria-hidden="true"></i></span></div>':'<div class="screen marked"><img class="clientmark" src="'+marks[i]+'" alt=""><p>'+name+'</p><span>'+action+'　<i class="public-icon" data-icon="arrow-up-right" aria-hidden="true"></i></span></div>')+'</div></div>'}
function showCase(i){openView(picture(i)+'<h3>'+cases[i][0]+'</h3><p>'+cases[i][7]+'</p>',0)}
cases.forEach(([brand,title,intro,m,n,o,r],i)=>{const url=caseUrls[i],host=url&&url.replace(/^https?:\/\/(www\.)?/,'').replace(/\/$/,'');let item=document.createElement(url?'a':'button');item.className='casestudy';item.id='case'+i;if(url){item.href=url;item.target='_blank';item.rel='noopener'}const soon=caseSoon.includes(i);if(soon)item.classList.add('soon');item.innerHTML=(soon?picture(i).replace('<div class="device">','<span class="soonTag">Coming soon</span><div class="device">'):picture(i))+'<div class="caseInfo"><small>'+brand+' · '+(soon?'Coming soon':url?'Case Study':'Designkonzept')+'</small><h3>'+title+'</h3><p>'+intro+'</p>'+(url?'<span class="caseGo">'+host+' <b><i class="public-icon" data-icon="arrow-up-right" aria-hidden="true"></i></b></span>':'')+'</div><div class="caseFoot"><div><b>'+m+'</b>'+n+'</div><div><b>'+o+'</b>'+r+'</div></div>';if(!url)item.onclick=()=>showCase(i);root.querySelectorAll('.caseCol')[i%2].append(item)})
id('allCases').onclick=()=>{openView('<h3>Alle Projekte</h3>'+cases.map((a,i)=>caseUrls[i]?'<a class="caseLink" href="'+caseUrls[i]+'" target="_blank" rel="noopener">'+a[0]+' <i class="public-icon" data-icon="arrow-up-right" aria-hidden="true"></i></a>':'<button class="caseLink" data-i="'+i+'">'+a[0]+(caseSoon.includes(i)?' · Coming soon':' <i class="public-icon" data-icon="arrow-up-right" aria-hidden="true"></i>')+'</button>').join(''),0);dialog.querySelectorAll('button.caseLink').forEach(el=>el.onclick=()=>showCase(+el.dataset.i))}
const io=new ScopedIntersectionObserver(([e])=>{if(!e.isIntersecting)return;io.disconnect();root.querySelectorAll('.metric b').forEach(n=>{const target=+n.textContent,start=performance.now();function count(t){let p=Math.min(1,(t-start)/1250);n.textContent=Math.round(target*(1-(1-p)**3));if(p<1)requestAnimationFrame(count)}if(!still)requestAnimationFrame(count)})});$('.nums')&&io.observe($('.nums'))
})()

;

(()=>{let items=[...root.querySelectorAll('.mile')],current=null
function highlight(){const best=items.reduce((o,n)=>Math.abs(n.getBoundingClientRect().top-innerHeight*.37)<Math.abs(o.getBoundingClientRect().top-innerHeight*.37)?n:o);if(current!==best){current?.classList.remove('current');best.classList.add('current');current=best}}

root.querySelector('.erpAsk').onclick=()=>{while(!$('.back').hidden)$('.back').click();oi=opts.indexOf('Software / ERP');render()}
})()
;

(()=>{
root.classList.add('js-reveal')
const calm=matchMedia('(prefers-reduced-motion: reduce)')
// Projekte: Karten beim Reinscrollen zeigen
const io=new ScopedIntersectionObserver(es=>es.forEach(e=>{if(e.isIntersecting){e.target.classList.add('seen');io.unobserve(e.target)}}),{rootMargin:'0px 0px -12% 0px'})
root.querySelectorAll('#agency .casestudy').forEach(c=>io.observe(c))
// "Ansehen"-Kreis folgt der Maus mit Nachlauf
if(matchMedia('(hover:hover) and (pointer:fine)').matches&&!calm.matches){
 const dot=document.createElement('div');dot.id='viewDot';dot.innerHTML='Ansehen';root.append(dot)
 let x=0,y=0,tx=0,ty=0,raf=0,on=false
 const tick=()=>{x+=(tx-x)*.2;y+=(ty-y)*.2;dot.style.transform='translate3d('+x+'px,'+y+'px,0)';raf=(on||Math.abs(tx-x)+Math.abs(ty-y)>.5)?requestAnimationFrame(tick):0}
 root.querySelectorAll('#agency .casestudy .mock').forEach(m=>{
  m.addEventListener('pointerenter',e=>{dot.innerHTML=m.closest('a')?'Website <i class="public-icon" data-icon="arrow-up-right" aria-hidden="true"></i>':'Ansehen';if(!on&&!raf){x=tx=e.clientX;y=ty=e.clientY}on=true;dot.classList.add('on');if(!raf)raf=requestAnimationFrame(tick)})
  m.addEventListener('pointermove',e=>{tx=e.clientX;ty=e.clientY})
  m.addEventListener('pointerleave',()=>{on=false;dot.classList.remove('on')})
 })
 addEventListener('scroll',()=>{if(on&&!root.querySelector('#agency .mock:hover')){on=false;dot.classList.remove('on')}},{passive:true})
}
// Schritte: Zustand und Linienfortschritt an die Scrollposition koppeln
const miles=[...root.querySelectorAll('#schritte .mile')];let pend=false
function update(){pend=false;const anchor=innerHeight*.68,c=miles.map(m=>{const r=m.querySelector('b').getBoundingClientRect();return r.top+r.height/2});let cur=-1
 c.forEach((v,i)=>{if(v<anchor)cur=i})
 miles.forEach((m,i)=>{m.classList.toggle('current',i===cur);m.classList.toggle('done',i<cur);if(i<miles.length-1){const p=calm.matches?(i<cur?1:0):Math.min(1,Math.max(0,(anchor-c[i])/(c[i+1]-c[i])));m.style.setProperty('--p',p.toFixed(3))}})}
const sched=()=>{if(!pend){pend=true;requestAnimationFrame(update)}}
addEventListener('scroll',sched,{passive:true});addEventListener('resize',sched);update()
})()

;

(()=>{['#kunden','#reasons','#projekte','#social','#autohaus','#schritte','#stimmen','#faq','#termin'].forEach((s,i)=>{const el=root.querySelector(s);if(!el)return;const r=document.createElement('div');r.className='rule';r.setAttribute('aria-hidden','true');r.innerHTML='<i></i>';r.style.setProperty('--x',(15+i*23)%70+'%');el.before(r)})})()

;

(()=>{const f=byId('fuss'),c=f.querySelector('canvas'),x=c.getContext('2d'),calm=matchMedia('(prefers-reduced-motion: reduce)').matches,wide=matchMedia('(min-width:1000px)')
// Buchungslinks wie im Rest der Seite: Desktop -> Formular im Hero
const fix=()=>f.querySelectorAll('.fbook').forEach(a=>a.href=wide.matches?'#topbook':'#termin');fix();watchMedia(wide,fix)

let on=false,last=-99
function size(){c.width=c.offsetWidth;c.height=c.offsetHeight}
function draw(t){if(on&&!calm&&c.offsetWidth)requestAnimationFrame(draw);if(t-last<48)return;last=t;const w=c.width,h=c.height;x.clearRect(0,0,w,h);x.lineCap='round';x.lineWidth=2.4
 for(let px=6;px<w;px+=15)for(let py=8;py<h*.62;py+=22){const u=px/w,v=py/h,side=Math.min(1,Math.abs(u-.5)*2.6),top=1-Math.min(1,v/.6),q=side*side*top;if(q<.03)continue
 const b=(Math.sin(u*40+v*18-t*.0008+Math.sin(v*9+u*6+t*.0004)*2)+1)/2,k=.15+.85*b**4;x.strokeStyle='rgba(215,236,255,'+q*(.2+.8*k)+')';x.beginPath();x.moveTo(px,py);x.lineTo(px,py+3+12*k*q);x.stroke()}}
new ScopedIntersectionObserver(([e])=>{const was=on;on=e.isIntersecting;if(on&&!was){size();requestAnimationFrame(draw)}}).observe(f)
addEventListener('resize',()=>{if(on){size();draw(performance.now()+99)}})
size();draw(0)})()

;

(()=>{const n=root.querySelector('.viewstat b'),to=+n.dataset.to,fmt=v=>v.toLocaleString('de-DE');if(matchMedia('(prefers-reduced-motion: reduce)').matches)return
n.style.minWidth=n.offsetWidth+'px';n.textContent=fmt(0)
const io=new ScopedIntersectionObserver(([e])=>{if(!e.isIntersecting)return;io.disconnect();const t0=performance.now();(function f(t){const p=Math.min(1,(t-t0)/1600);n.textContent=fmt(Math.round(to*(1-(1-p)**4)));if(p<1)requestAnimationFrame(f)})(t0)},{threshold:.6});io.observe(n)})()

;

(()=>{const s=byId('zahlen'),calm=matchMedia('(prefers-reduced-motion: reduce)').matches,fmt=v=>v.toLocaleString('de-DE')
const nums=[...s.querySelectorAll('b')];if(!calm)nums.forEach(n=>{n.style.minWidth=n.offsetWidth+'px';n.textContent='0'+(n.dataset.suffix||'')})
const io=new ScopedIntersectionObserver(([e])=>{if(!e.isIntersecting)return;io.disconnect();s.classList.add('seen');if(calm)return
nums.forEach((n,i)=>{const to=+n.dataset.to,suf=n.dataset.suffix||'',t0=performance.now()+i*80;(function f(t){const p=Math.max(0,Math.min(1,(t-t0)/1500));n.textContent=fmt(Math.round(to*(1-(1-p)**4)))+suf;if(p<1)requestAnimationFrame(f)})(t0)})},{threshold:.35});io.observe(s)})()

;
(()=>{const wide=matchMedia('(min-width:1000px)'),ask=root.querySelector('.erpAsk')
const fix=()=>{if(ask)ask.href=wide.matches?'#topbook':'#termin'};fix();watchMedia(wide,fix)
const note=root.querySelector('.erpNote a');if(note&&ask)note.onclick=e=>{e.preventDefault();ask.click()}
root.querySelectorAll('[data-demo]').forEach(a=>{if(a.getAttribute('href')==='#')a.onclick=e=>e.preventDefault()})})()
// Hash links are handled explicitly because the landing page lives in a shadow root.
function jump(hash,behavior='smooth'){
  let name=hash.replace(/^#/,'');if(name==='kontakt')name=matchMedia('(min-width:1000px)').matches?'topbook':'termin';
  const target=byId(name);if(!target)return false;
  if(name==='start')window.scrollTo({top:0,behavior});else target.scrollIntoView({behavior,block:'start'});
  return true;
}
root.addEventListener('click',e=>{const a=e.target.closest?.('a[href^="#"]');if(!a||e.defaultPrevented)return;const hash=a.getAttribute('href');if(!hash||hash==='#')return;if(jump(hash,still?'auto':'smooth')){e.preventDefault();history.replaceState(history.state,'',hash)}},{signal:controller.signal});
addEventListener('hashchange',()=>jump(location.hash,still?'auto':'smooth'));
if(location.hash)requestAnimationFrame(()=>jump(location.hash,'auto'));
return ()=>{alive=false;controller.abort();observers.forEach(o=>o.disconnect());frames.forEach(f=>window.cancelAnimationFrame(f));timers.forEach(t=>window.clearTimeout(t));root.querySelectorAll('dialog[open]').forEach(d=>d.close());root.querySelectorAll('video').forEach(v=>v.pause())};
}
