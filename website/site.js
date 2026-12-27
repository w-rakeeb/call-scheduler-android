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
    preview.src='assets/'+btn.dataset.file+'.webp';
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
let current=0;
function slide(index){
  current=(index+slides.length)%slides.length;
  slides.forEach((img,i)=>img.hidden=i!==current);
  document.querySelector('#screen-title').textContent=slides[current].alt;
  document.querySelector('#counter').textContent=(current+1)+' / '+slides.length;
  move(slides[current]);
}
document.querySelectorAll('#enlarge,.zoom').forEach(b=>b.addEventListener('click',()=>{
  slide(slides.findIndex(img=>img.src===preview.src));
  viewer.showModal();
}));
document.querySelector('.dismiss').addEventListener('click',()=>viewer.close());
arrows.forEach((b,i)=>b.addEventListener('click',()=>slide(current+(i?1:-1))));
viewer.addEventListener('click',e=>{if(e.target===viewer)viewer.close()});
viewer.addEventListener('keydown',e=>{
  if(e.key==='ArrowLeft')slide(current-1);
  if(e.key==='ArrowRight')slide(current+1);
});
let startX;
viewer.addEventListener('touchstart',e=>startX=e.touches[0].clientX,{passive:true});
viewer.addEventListener('touchend',e=>{
  const delta=e.changedTouches[0].clientX-startX;
  if(Math.abs(delta)>60)slide(current+(delta<0?1:-1));
},{passive:true});
if(!reduced.matches && 'IntersectionObserver' in window){
  const enter=new IntersectionObserver(entries=>entries.forEach(e=>{
    if(!e.isIntersecting)return;
    e.target.classList.add('reveal');enter.unobserve(e.target);
  }),{threshold:.13});
  document.querySelectorAll('.gallery,.choice h2,.options,.demo h2,.planner,.faq h2,.questions,.closing').forEach(el=>enter.observe(el));
}
