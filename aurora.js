(() => {
  const canvas = document.createElement('canvas');
  canvas.setAttribute('aria-hidden', 'true');
  canvas.style.cssText = 'position:fixed;inset:0;width:100vw;height:100vh;pointer-events:none;z-index:-1;background:#060d20';
  document.body.prepend(canvas);
  const ctx = canvas.getContext('2d', {alpha:false});
  if (!ctx) return;
  const motion = matchMedia('(prefers-reduced-motion: reduce)');
  let last=0, time=0, frame=0, x=0, y=0, px=0, py=0, w,h, base;
  function resize(){
    const scale=Math.min(devicePixelRatio,1.4,Math.sqrt(2350000/(innerWidth*innerHeight)));
    w=canvas.width=Math.ceil(innerWidth*scale);
    h=canvas.height=Math.ceil(innerHeight*scale);
    ctx.setTransform(w,0,0,h,0,0);
    ctx.fillStyle='#050b1b';
    ctx.fillRect(0,0,1,1);
    for(const [u,v,r,color] of [[.06,.14,.59,'#0e626f'],[.93,.36,.72,'#3b277a'],[.5,.87,.56,'#122b58']]){
      const g=ctx.createRadialGradient(u,v,0,u,v,r);
      g.addColorStop(0,color);g.addColorStop(1,color+'00');
      ctx.fillStyle=g;ctx.fillRect(0,0,1,1);
    }
    const cache=document.createElement('canvas');
    cache.width=w;cache.height=h;
    cache.getContext('2d').drawImage(canvas,0,0);
    base=cache;
    paint();
  }
  function silk(height,phase,color,flip){
    ctx.save();
    if(flip){ctx.translate(1,0);ctx.scale(-1,1)}
    const t=time+phase;
    const curve=(s)=>{
      ctx.beginPath();
      ctx.moveTo(-.1,height-.26+s*.40+.05*Math.sin(t));
      ctx.bezierCurveTo(.26+x*.14,height-.31+.15*Math.cos(t)+s*.23,
        .38+x*.17,height+.55+y*.11-.41*s+.10*Math.sin(t),.67,height+.08-.22*s+.10*Math.sin(t*.72));
      ctx.bezierCurveTo(.86,height-.16-.12*s+.1*Math.sin(t*.72),.94,height-.41+.38*s+.09*Math.sin(t),1.1,height-.31+s*.56);
    };
    const grad=ctx.createLinearGradient(0,0,1,0);
    grad.addColorStop(0,color);grad.addColorStop(.52,'#478bfc');grad.addColorStop(1,flip?'#2efad5':'#b386ff');
    ctx.strokeStyle=grad;
    // The compressed edge of each fold catches more light.
    for(let i=0;i<58;i++){
      const s=i/58;
      curve(s*s);
      ctx.lineWidth=.004+s*.014;
      ctx.globalAlpha=.026*(1-s*s);
      ctx.stroke();
    }
    for(const s of [0,.013,.055,.18,.39]){
      curve(s);
      ctx.globalAlpha=.26/(1+s*10);
      ctx.lineWidth=1.35/h;
      ctx.stroke();
    }
    ctx.restore();
  }
  function paint(){
    ctx.globalCompositeOperation='source-over';
    ctx.drawImage(base,0,0,1,1);
    ctx.globalCompositeOperation='lighter';
    silk(.32,.5,'#24dfc4',false);
    silk(.57,3.8,'#975aff',true);
    silk(.94,2.4,'#3084fa',false);
  }
  function tick(now){
    if(now-last>40){
      time+=Math.min(now-last,80)*.00031;
      last=now;
      x+=(px-x)*.065;y+=(py-y)*.065;
      paint();
    }
    frame=requestAnimationFrame(tick);
  }
  function sync(){
    cancelAnimationFrame(frame);
    if(!document.body.hasAttribute("data-still")&&!motion.matches&&!document.hidden) frame=requestAnimationFrame(tick);
  }
  addEventListener('pointermove',e=>{px=e.clientX/innerWidth-.5;py=e.clientY/innerHeight-.5},{passive:true});
  addEventListener('resize',resize);
  document.addEventListener('visibilitychange',sync);
  document.addEventListener("orvyn-motion",sync);
  motion.addEventListener('change',sync);
  resize();sync();
})();
