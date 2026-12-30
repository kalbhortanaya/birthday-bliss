import React, { useEffect, useRef } from 'react';

function hexToRgba(hex, alpha) {
  const clean = hex.replace('#', '');
  const r = parseInt(clean.substring(0, 2), 16);
  const g = parseInt(clean.substring(2, 4), 16);
  const b = parseInt(clean.substring(4, 6), 16);
  return `rgba(${r}, ${g}, ${b}, ${alpha})`;
}

function drawHeartPath(ctx, cx, cy, size) {
  const s = size * 0.5;
  ctx.beginPath();
  ctx.moveTo(cx, cy + s * 0.85);
  ctx.bezierCurveTo(cx - s * 1.35, cy + s * 0.05, cx - s * 0.95, cy - s * 1.05, cx, cy - s * 0.35);
  ctx.bezierCurveTo(cx + s * 0.95, cy - s * 1.05, cx + s * 1.35, cy + s * 0.05, cx, cy + s * 0.85);
  ctx.closePath();
}

function drawSparklePath(ctx, cx, cy, r) {
  const inner = r * 0.24;
  ctx.beginPath();
  ctx.moveTo(cx, cy - r);
  ctx.lineTo(cx + inner, cy - inner);
  ctx.lineTo(cx + r, cy);
  ctx.lineTo(cx + inner, cy + inner);
  ctx.lineTo(cx, cy + r);
  ctx.lineTo(cx - inner, cy + inner);
  ctx.lineTo(cx - r, cy);
  ctx.lineTo(cx - inner, cy - inner);
  ctx.closePath();
}

function resizeCanvasToDisplay(canvas) {
  const dpr = Math.min(window.devicePixelRatio || 1, 2);
  const w = window.innerWidth;
  const h = window.innerHeight;
  if (canvas.width !== Math.floor(w * dpr) || canvas.height !== Math.floor(h * dpr)) {
    canvas.width = Math.floor(w * dpr);
    canvas.height = Math.floor(h * dpr);
    canvas.style.width = `${w}px`;
    canvas.style.height = `${h}px`;
  }
  const ctx = canvas.getContext('2d');
  ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
  return { ctx, w, h };
}

export function BokehBackdrop({ palette, nightMode = false }) {
  const canvasRef = useRef(null);

  useEffect(() => {
    let raf;
    const start = performance.now();
    const bokehSeeds = [
      [0.12, 0.18, 22],
      [0.84, 0.14, 15],
      [0.28, 0.72, 28],
      [0.76, 0.8, 20],
      [0.62, 0.28, 12],
      [0.15, 0.48, 18],
      [0.9, 0.44, 24],
      [0.42, 0.12, 10],
    ];

    const render = (now) => {
      const canvas = canvasRef.current;
      if (!canvas) return;
      const { ctx, w, h } = resizeCanvasToDisplay(canvas);
      const t = ((now - start) / 1000) * 0.42;

      ctx.clearRect(0, 0, w, h);

      const g1x = w * (0.2 + 0.06 * Math.sin(t));
      const g1y = h * (0.22 + 0.04 * Math.cos(t));
      const g1 = ctx.createRadialGradient(g1x, g1y, 0, g1x, g1y, Math.max(w, h) * 0.52);
      g1.addColorStop(0, hexToRgba(palette.rosePink, nightMode ? 0.16 : 0.22));
      g1.addColorStop(1, 'transparent');
      ctx.fillStyle = g1;
      ctx.fillRect(0, 0, w, h);

      const g2x = w * (0.85 + 0.05 * Math.cos(t));
      const g2y = h * (0.55 + 0.06 * Math.sin(t));
      const g2 = ctx.createRadialGradient(g2x, g2y, 0, g2x, g2y, Math.max(w, h) * 0.46);
      g2.addColorStop(0, hexToRgba(palette.lavender, nightMode ? 0.15 : 0.19));
      g2.addColorStop(1, 'transparent');
      ctx.fillStyle = g2;
      ctx.fillRect(0, 0, w, h);

      const g3x = w * 0.5;
      const g3y = h * (0.82 + 0.04 * Math.cos(t * 1.2));
      const g3 = ctx.createRadialGradient(g3x, g3y, 0, g3x, g3y, Math.max(w, h) * 0.44);
      g3.addColorStop(0, hexToRgba(palette.softGold, 0.14));
      g3.addColorStop(1, 'transparent');
      ctx.fillStyle = g3;
      ctx.fillRect(0, 0, w, h);

      bokehSeeds.forEach(([bx, by, r], idx) => {
        const phase = t + idx * 0.9;
        const ox = w * bx + Math.sin(phase) * 20;
        const oy = h * by + Math.cos(phase * 0.8) * 22;
        const alpha = 0.05 + 0.04 * Math.sin(phase * 1.6);
        const color = idx % 3 === 0 ? palette.softGold : idx % 3 === 1 ? palette.blushPink : palette.lavender;
        ctx.fillStyle = hexToRgba(color, Math.max(0.02, alpha));
        ctx.beginPath();
        ctx.arc(ox, oy, r * Math.min(w / 440, 1.8), 0, Math.PI * 2);
        ctx.fill();
      });

      raf = requestAnimationFrame(render);
    };

    raf = requestAnimationFrame(render);
    return () => cancelAnimationFrame(raf);
  }, [palette, nightMode]);

  return (
    <>
      <div className={`backdrop-layer ${nightMode ? 'night' : ''}`} />
      <canvas ref={canvasRef} className="fx-canvas bokeh" />
    </>
  );
}

export function FloatingHeartsAndPetals({
  palette,
  includePetals = true,
  includeHearts = true,
  densityCount = 28,
}) {
  const canvasRef = useRef(null);

  useEffect(() => {
    const particles = Array.from({ length: densityCount }, (_, i) => {
      let kind = 1;
      if (includePetals && includeHearts) kind = i % 3;
      else if (includeHearts) kind = i % 2 === 0 ? 0 : 1;
      else if (includePetals) kind = i % 2 === 0 ? 2 : 1;
      return {
        xFrac: Math.random(),
        yOffset: Math.random(),
        speed: 0.03 + Math.random() * 0.05,
        size: 7 + Math.random() * 10,
        swayAmp: 12 + Math.random() * 24,
        swayFreq: 0.7 + Math.random() * 1.5,
        phase: Math.random() * Math.PI * 2,
        kind,
        slot: i % 4,
      };
    });

    let raf;
    const start = performance.now();

    const render = (now) => {
      const canvas = canvasRef.current;
      if (!canvas) return;
      const { ctx, w, h } = resizeCanvasToDisplay(canvas);
      const t = (now - start) / 1000;
      ctx.clearRect(0, 0, w, h);

      const colors = [palette.rosePink, palette.lavender, palette.softGold, palette.blushPink];

      particles.forEach((p) => {
        const color = colors[p.slot];
        let progress = p.yOffset;
        if (p.kind === 2) progress = (p.yOffset + t * p.speed) % 1;
        if (p.kind === 0) progress = 1 - ((p.yOffset + t * p.speed) % 1);

        const x = p.xFrac * w + Math.sin(t * p.swayFreq + p.phase) * p.swayAmp;
        const y = progress * (h + 60) - 30;
        const edgeFade = Math.sin(progress * Math.PI);

        if (p.kind === 0) {
          ctx.fillStyle = hexToRgba(color, 0.54 * edgeFade);
          drawHeartPath(ctx, x, y, p.size * 1.3);
          ctx.fill();
        } else if (p.kind === 1) {
          const twinkle = 0.25 + 0.75 * (0.5 + 0.5 * Math.sin(t * 2.8 + p.phase));
          ctx.fillStyle = hexToRgba(palette.softGold, 0.75 * twinkle);
          drawSparklePath(ctx, x, y, p.size * 0.75 * (0.6 + 0.4 * twinkle));
          ctx.fill();
        } else {
          ctx.save();
          ctx.translate(x, y);
          ctx.rotate(t * 0.8 + p.phase);
          ctx.fillStyle = hexToRgba(color, 0.55 * edgeFade);
          ctx.beginPath();
          ctx.ellipse(0, 0, p.size * 0.44, p.size * 0.82, 0, 0, Math.PI * 2);
          ctx.fill();
          ctx.restore();
        }
      });

      raf = requestAnimationFrame(render);
    };

    raf = requestAnimationFrame(render);
    return () => cancelAnimationFrame(raf);
  }, [palette, includePetals, includeHearts, densityCount]);

  return <canvas ref={canvasRef} className="fx-canvas ambient" />;
}

export function ConfettiBurst({ palette, burstKey, originYFrac = 0.48, pieceCount = 95 }) {
  const canvasRef = useRef(null);

  useEffect(() => {
    if (!burstKey) return;
    const colors = [palette.softGold, palette.rosePink, palette.lavender, palette.cream, palette.blushPink];
    const pieces = Array.from({ length: pieceCount }, (_, i) => {
      const angle = Math.random() * Math.PI * 2;
      const speed = 170 + Math.random() * 440;
      return {
        x0: 0.5 + (Math.random() - 0.5) * 0.14,
        y0: originYFrac + (Math.random() - 0.5) * 0.08,
        vx: Math.cos(angle) * speed * 0.85,
        vy: Math.sin(angle) * speed - 340,
        rot0: Math.random() * Math.PI * 2,
        rotSpeed: (Math.random() - 0.5) * 8,
        w: 6 + Math.random() * 7,
        h: 9 + Math.random() * 9,
        isHeart: i % 5 === 0,
        color: colors[i % colors.length],
      };
    });

    let raf;
    const start = performance.now();

    const render = (now) => {
      const canvas = canvasRef.current;
      if (!canvas) return;
      const elapsed = (now - start) / 1000;
      const { ctx, w, h } = resizeCanvasToDisplay(canvas);
      ctx.clearRect(0, 0, w, h);

      if (elapsed >= 3.6) return;
      const fade = Math.max(0, Math.min(1, 1 - (elapsed - 2.1) / 1.5));
      const gravity = 520;

      pieces.forEach((p) => {
        const drag = Math.max(0.4, 1 - elapsed * 0.22);
        const px = p.x0 * w + p.vx * elapsed * drag;
        const py = p.y0 * h + p.vy * elapsed + 0.5 * gravity * elapsed * elapsed;
        const angle = p.rot0 + p.rotSpeed * elapsed;

        ctx.save();
        ctx.translate(px, py);
        ctx.rotate(angle);
        ctx.fillStyle = hexToRgba(p.color, fade);
        if (p.isHeart) {
          drawHeartPath(ctx, 0, 0, p.h * 1.15);
          ctx.fill();
        } else {
          const sx = 0.35 + 0.65 * Math.abs(Math.cos(elapsed * 6 + p.rot0));
          ctx.fillRect((-p.w * sx) / 2, -p.h / 2, p.w * sx, p.h);
        }
        ctx.restore();
      });

      raf = requestAnimationFrame(render);
    };

    raf = requestAnimationFrame(render);
    return () => cancelAnimationFrame(raf);
  }, [palette, burstKey, originYFrac, pieceCount]);

  return <canvas ref={canvasRef} className="fx-canvas confetti" />;
}

export function FireworksCanvas({ palette }) {
  const canvasRef = useRef(null);

  useEffect(() => {
    const specs = [
      [0.24, 0.24, 0.1],
      [0.76, 0.2, 1.0],
      [0.5, 0.16, 1.9],
      [0.22, 0.42, 2.8],
      [0.78, 0.38, 3.6],
      [0.42, 0.28, 4.4],
    ];
    const cycle = 5.4;
    const bursts = specs.map(([xFrac, yFrac, startTime], idx) => {
      const count = 34;
      const sparks = Array.from({ length: count }, (_, i) => ({
        angle: (i / count) * Math.PI * 2 + (Math.random() - 0.5) * 0.14,
        speed: i % 3 === 0 ? 75 + Math.random() * 40 : 140 + Math.random() * 90,
      }));
      return { xFrac, yFrac, startTime, slot: idx % 4, sparks };
    });

    let raf;
    const start = performance.now();

    const render = (now) => {
      const canvas = canvasRef.current;
      if (!canvas) return;
      const { ctx, w, h } = resizeCanvasToDisplay(canvas);
      const localCycle = ((now - start) / 1000) % cycle;
      const colors = [palette.softGold, palette.rosePink, palette.lavender, palette.cream];
      const scale = Math.min(Math.max(w / 460, 0.85), 1.65);

      ctx.clearRect(0, 0, w, h);

      bursts.forEach((b) => {
        let age = localCycle - b.startTime;
        if (age < 0) age += cycle;
        const baseColor = colors[b.slot];

        if (age >= 0 && age <= 0.45) {
          const t = age / 0.45;
          const eased = 1 - (1 - t) * (1 - t);
          const rx = b.xFrac * w;
          const ry = h * 0.88 + (b.yFrac * h - h * 0.88) * eased;

          const grad = ctx.createLinearGradient(rx, ry, rx, ry + 56);
          grad.addColorStop(0, hexToRgba(palette.softGold, 0.78));
          grad.addColorStop(1, 'transparent');
          ctx.strokeStyle = grad;
          ctx.lineWidth = 2.5;
          ctx.beginPath();
          ctx.moveTo(rx, ry);
          ctx.lineTo(rx, ry + 56);
          ctx.stroke();

          ctx.fillStyle = palette.softGold;
          ctx.beginPath();
          ctx.arc(rx, ry, 3.5, 0, Math.PI * 2);
          ctx.fill();
        } else if (age > 0.45 && age <= 2.25) {
          const ex = age - 0.45;
          const norm = Math.min(1, ex / 1.8);
          const fade = Math.max(0, 1 - norm * norm);
          const cx = b.xFrac * w;
          const cy = b.yFrac * h;

          if (ex < 0.25) {
            const flashAlpha = (1 - ex / 0.25) * 0.48;
            const fg = ctx.createRadialGradient(cx, cy, 0, cx, cy, 110 * scale);
            fg.addColorStop(0, hexToRgba(baseColor, flashAlpha));
            fg.addColorStop(1, 'transparent');
            ctx.fillStyle = fg;
            ctx.beginPath();
            ctx.arc(cx, cy, 110 * scale, 0, Math.PI * 2);
            ctx.fill();
          }

          b.sparks.forEach((s) => {
            const exPrev = Math.max(0, ex - 0.14);
            const sx = cx + Math.cos(s.angle) * s.speed * scale * ex * 0.78;
            const sy = cy + Math.sin(s.angle) * s.speed * scale * ex * 0.78 + 46 * ex * ex * scale;
            const tx = cx + Math.cos(s.angle) * s.speed * scale * exPrev * 0.78;
            const ty = cy + Math.sin(s.angle) * s.speed * scale * exPrev * 0.78 + 46 * exPrev * exPrev * scale;

            ctx.strokeStyle = hexToRgba(baseColor, fade * 0.7);
            ctx.lineWidth = 2.2 * scale;
            ctx.beginPath();
            ctx.moveTo(tx, ty);
            ctx.lineTo(sx, sy);
            ctx.stroke();

            ctx.fillStyle = `rgba(255,255,255,${fade * 0.88})`;
            ctx.beginPath();
            ctx.arc(sx, sy, (2.2 + 1.2 * (1 - norm)) * scale, 0, Math.PI * 2);
            ctx.fill();
          });
        }
      });

      raf = requestAnimationFrame(render);
    };

    raf = requestAnimationFrame(render);
    return () => cancelAnimationFrame(raf);
  }, [palette]);

  return <canvas ref={canvasRef} className="fx-canvas fireworks" />;
}
