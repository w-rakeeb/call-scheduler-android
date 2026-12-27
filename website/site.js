const menu=document.querySelector('#menu');
const nav=document.querySelector('#nav');
function toggleMenu(open){
  nav.classList.toggle('open',open);
  menu.setAttribute('aria-expanded',open);
}
menu.addEventListener('click',()=>toggleMenu(!nav.classList.contains('open')));
document.addEventListener('click',event=>{if(!menu.contains(event.target))toggleMenu(false)});
document.addEventListener('keydown',event=>{
  if(event.key==='Escape' && nav.classList.contains('open')){toggleMenu(false);menu.focus()}
});
const reduced=matchMedia('(prefers-reduced-motion: reduce)');
const device=document.querySelector('.device');
const modes=device.querySelectorAll('[data-mode]');
modes.forEach(btn=>btn.addEventListener('click',()=>{
  const light=btn.dataset.mode==='light';
  modes.forEach(other=>other.setAttribute('aria-pressed',other===btn));
  device.classList.toggle('light',light);
  device.querySelector('img:first-child').setAttribute('aria-hidden',light);
  device.querySelector('.day-screen').setAttribute('aria-hidden',!light);
}));
const preview=document.querySelector('#preview');
const controls=document.querySelectorAll('.feature button');
function move(el){
  if(!reduced.matches)el.animate([{opacity:.4,transform:'translateY(6px)'},{opacity:1,transform:'none'}],{duration:320,easing:'ease-out'});
}
controls.forEach((btn,i)=>{
  btn.addEventListener('click',()=>{
    if(btn.getAttribute('aria-expanded')==='true')return;
    controls.forEach(b=>{
      const open=b===btn;
      b.setAttribute('aria-expanded',open);
      b.nextElementSibling.hidden=!open;
    });
    const file=btn.dataset.file;
    preview.srcset='assets/preview/'+file+'-424.webp 424w, assets/preview/'+file+'-848.webp 848w, assets/'+file+'.webp 1696w';
    preview.src='assets/'+file+'.webp';
    preview.alt=btn.dataset.alt;
    move(preview);move(btn.nextElementSibling);
  });
  btn.addEventListener('keydown',e=>{
    if(!['ArrowUp','ArrowDown'].includes(e.key))return;
    e.preventDefault();
    const next=controls[(i+(e.key==='ArrowDown'?1:-1)+controls.length)%controls.length];
    next.focus();next.click();
  });
});
const buttons=document.querySelectorAll('.switch button');
const firstCall=document.querySelector('#start');
function previewTimes(){
  const growing=buttons[1].getAttribute('aria-pressed')==='true';
  const minutes=[150,600,285][firstCall.selectedIndex];
  const times=growing?[0,2,5,10,20]:[0,2,4,6,8];
  document.querySelectorAll('.graph li').forEach((el,j)=>{
    const time=minutes+times[j];
    el.textContent=Math.floor(time/60)+':'+String(time%60).padStart(2,'0');
    move(el);
  });
  document.querySelector('#timeline').textContent=growing?'Gaps grow from 2 to 3, 5 and 10 minutes.':'Calls stay 2 minutes apart.';
}
buttons.forEach(b=>b.addEventListener('click',()=>{
  buttons.forEach(x=>x.setAttribute('aria-pressed',x===b));
  previewTimes();
}));
firstCall.addEventListener('change',previewTimes);
previewTimes();

const viewer=document.querySelector('#viewer');
const slides=Array.from(viewer.querySelectorAll('.slides img'));
const arrows=viewer.querySelectorAll('.arrows button');
const viewport=viewer.querySelector('.slides');
const zoomButtons=Array.from(viewer.querySelectorAll('[data-scale]'));
const original=viewer.querySelector('.original');
let current=0,scale=1,drag=null,swipe=null;
function fit(){
  const width=Math.min(viewport.clientWidth-2,Math.floor((viewport.clientHeight-2)*2544/5544));
  viewport.style.setProperty('--fit',Math.max(width,1)+'px');
}
function zoom(next,x=.5,y=.5){
  scale=next;
  viewport.dataset.zoom=String(scale);
  zoomButtons.forEach(btn=>btn.setAttribute('aria-pressed',Number(btn.dataset.scale)===scale));
  const img=slides[current];
  viewport.scrollLeft=img.clientWidth*x-viewport.clientWidth/2;
  viewport.scrollTop=img.clientHeight*y-viewport.clientHeight/2;
}
function slide(index){
  current=(index+slides.length)%slides.length;
  const active=slides[current];
  const src='assets/full/'+active.dataset.name+'.webp';
  if(!active.hasAttribute('src'))active.src=src;
  original.href=src;
  original.setAttribute('aria-label','Open original '+active.alt+' screenshot in a new tab');
  slides.forEach((img,i)=>{
    img.hidden=i!==current;
    if(Math.min(Math.abs(i-current),slides.length-Math.abs(i-current))>1)img.removeAttribute('src');
  });
  viewer.querySelector('#screen-title').textContent=active.alt;
  viewer.querySelector('#counter').textContent=(current+1)+' / '+slides.length;
  zoom(1);
  move(active);
}
function openScreen(name,closeup=false){
  const index=slides.findIndex(img=>img.dataset.name===name);
  if(index<0)return;
  viewer.showModal();fit();slide(index);
  if(closeup && viewport.clientWidth>=2*slides[index].clientWidth+20)zoom(2,.5,.255);
}
document.querySelectorAll('#enlarge,.zoom').forEach(btn=>btn.addEventListener('click',()=>{
  openScreen(document.querySelector('.feature button[aria-expanded=true]').dataset.file);
}));
document.querySelector('#hero-open').addEventListener('click',()=>openScreen(device.classList.contains('light')?'light':'home'));
document.querySelectorAll('[data-shot]').forEach(btn=>btn.addEventListener('click',()=>openScreen(btn.dataset.shot,true)));
zoomButtons.forEach(btn=>btn.addEventListener('click',()=>zoom(Number(btn.dataset.scale))));
window.addEventListener('resize',()=>{if(viewer.open){fit();zoom(1)}});
viewer.querySelector('.dismiss').addEventListener('click',()=>viewer.close());
arrows.forEach((btn,i)=>btn.addEventListener('click',()=>slide(current+(i?1:-1))));
viewer.addEventListener('click',e=>{if(e.target===viewer)viewer.close()});
viewer.addEventListener('keydown',e=>{
  if(e.ctrlKey||e.metaKey||e.altKey)return;
  if(e.key==='ArrowLeft'||e.key==='ArrowRight'){
    if(scale>1 && e.target===viewport)return;
    e.preventDefault();slide(current+(e.key==='ArrowRight'?1:-1));
  }
  if(e.key==='+'||e.key==='=')zoom(Math.min(4,scale*2));
  if(e.key==='-')zoom(Math.max(1,scale/2));
  if(e.key==='0')zoom(1);
});
viewport.addEventListener('click',e=>{
  if(scale!==1||e.target!==slides[current])return;
  const r=e.target.getBoundingClientRect();
  zoom(2,(e.clientX-r.left)/r.width,(e.clientY-r.top)/r.height);
});
viewport.addEventListener('pointerdown',e=>{
  if(scale===1||e.pointerType==='touch'||e.button!==0||e.target!==slides[current])return;
  drag={x:e.clientX+viewport.scrollLeft,y:e.clientY+viewport.scrollTop};
  viewport.setPointerCapture(e.pointerId);viewport.classList.add('dragging');
});
viewport.addEventListener('pointermove',e=>{
  if(drag){viewport.scrollLeft=drag.x-e.clientX;viewport.scrollTop=drag.y-e.clientY}
});
viewport.addEventListener('lostpointercapture',()=>{drag=null;viewport.classList.remove('dragging')});
viewport.addEventListener('touchstart',e=>{
  swipe=scale===1&&e.touches.length===1?e.touches[0]:null;
},{passive:true});
viewport.addEventListener('touchend',e=>{
  if(!swipe)return;
  const dx=e.changedTouches[0].clientX-swipe.clientX;
  const dy=e.changedTouches[0].clientY-swipe.clientY;
  if(Math.abs(dx)>60&&Math.abs(dx)>Math.abs(dy))slide(current+(dx<0?1:-1));
  swipe=null;
},{passive:true});
viewer.addEventListener('close',()=>{
  swipe=null;drag=null;
  slides.forEach(img=>img.removeAttribute('src'));
});
if(!reduced.matches && 'IntersectionObserver' in window){
  const enter=new IntersectionObserver(entries=>entries.forEach(e=>{
    if(!e.isIntersecting)return;
    e.target.classList.add('reveal');enter.unobserve(e.target);
  }),{threshold:.13});
  document.querySelectorAll('.gallery,.choice h2,.options,.demo h2,.planner,.faq h2,.questions,.closing').forEach(el=>enter.observe(el));
}
