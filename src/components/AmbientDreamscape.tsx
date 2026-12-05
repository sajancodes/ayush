import { useEffect, useRef } from 'react';
import { BurstEvent, SkyMood } from '../types/surprise';

interface AmbientDreamscapeProps {
  skyMood: SkyMood;
  latestBurst: BurstEvent | null;
}

interface Petal {
  x: number;
  y: number;
  size: number;
  speedY: number;
  driftAmp: number;
  phase: number;
  rot: number;
  rotSpeed: number;
  isHeart: boolean;
  color: string;
}

interface BurstParticle {
  x: number;
  y: number;
  vx: number;
  vy: number;
  size: number;
  color: string;
  life: number;
  maxLife: number;
  rot: number;
  rotSpeed: number;
  isHeart: boolean;
}

interface Star {
  x: number;
  y: number;
  r: number;
  phase: number;
}

const DEFAULT_BURST_COLORS = ['#BE185D', '#F472B6', '#D4A359', '#FBCFE8', '#E11D48', '#FFFDF9'];

function drawHeart(ctx: CanvasRenderingContext2D, x: number, y: number, r: number) {
  ctx.beginPath();
  ctx.moveTo(x, y + r * 0.72);
  ctx.bezierCurveTo(x - r * 1.2, y + r * 0.05, x - r * 0.9, y - r * 0.95, x, y - r * 0.22);
  ctx.bezierCurveTo(x + r * 0.9, y - r * 0.95, x + r * 1.2, y + r * 0.05, x, y + r * 0.72);
  ctx.closePath();
  ctx.fill();
}

export function AmbientDreamscape({ skyMood, latestBurst }: AmbientDreamscapeProps) {
  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const moodRef = useRef<SkyMood>(skyMood);
  const burstsRef = useRef<BurstParticle[]>([]);
  const trailCooldownRef = useRef(0);

  useEffect(() => {
    moodRef.current = skyMood;
  }, [skyMood]);

  useEffect(() => {
    if (!latestBurst) return;
    const count = latestBurst.count ?? 42;
    const palette = latestBurst.palette ?? DEFAULT_BURST_COLORS;
    for (let i = 0; i < count; i++) {
      const angle = Math.random() * Math.PI * 2;
      const speed = 110 + Math.random() * 290;
      burstsRef.current.push({
        x: latestBurst.x,
        y: latestBurst.y,
        vx: Math.cos(angle) * speed,
        vy: Math.sin(angle) * speed - 95,
        size: 5 + Math.random() * 8,
        color: palette[Math.floor(Math.random() * palette.length)],
        life: 0,
        maxLife: 0.9 + Math.random() * 0.85,
        rot: Math.random() * Math.PI * 2,
        rotSpeed: (Math.random() - 0.5) * 6,
        isHeart: Math.random() < 0.45,
      });
    }
  }, [latestBurst]);

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    const prefersReduced = window.matchMedia('(prefers-reduced-motion: reduce)').matches;

    let width = window.innerWidth;
    let height = window.innerHeight;

    const resize = () => {
      const dpr = Math.min(window.devicePixelRatio || 1, 2);
      width = window.innerWidth;
      height = window.innerHeight;
      canvas.width = Math.floor(width * dpr);
      canvas.height = Math.floor(height * dpr);
      canvas.style.width = `${width}px`;
      canvas.style.height = `${height}px`;
      ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
    };
    resize();
    window.addEventListener('resize', resize);

    const petalColors = [
      'rgba(244, 114, 182, 0.36)',
      'rgba(251, 113, 133, 0.32)',
      'rgba(251, 207, 232, 0.55)',
      'rgba(212, 163, 89, 0.30)',
      'rgba(249, 168, 212, 0.42)',
    ];

    const petals: Petal[] = Array.from({ length: prefersReduced ? 10 : 32 }, () => ({
      x: Math.random(),
      y: Math.random(),
      size: 6 + Math.random() * 10,
      speedY: 0.018 + Math.random() * 0.036,
      driftAmp: 0.012 + Math.random() * 0.025,
      phase: Math.random() * Math.PI * 2,
      rot: Math.random() * Math.PI * 2,
      rotSpeed: (Math.random() - 0.5) * 1.1,
      isHeart: Math.random() < 0.45,
      color: petalColors[Math.floor(Math.random() * petalColors.length)],
    }));

    const stars: Star[] = Array.from({ length: 65 }, () => ({
      x: Math.random(),
      y: Math.random() * 0.88,
      r: 1 + Math.random() * 2.1,
      phase: Math.random() * Math.PI * 2,
    }));

    const handlePointerMove = (e: PointerEvent) => {
      if (prefersReduced) return;
      const now = performance.now();
      if (now - trailCooldownRef.current < 90) return;
      trailCooldownRef.current = now;
      burstsRef.current.push({
        x: e.clientX / Math.max(width, 1),
        y: e.clientY / Math.max(height, 1),
        vx: (Math.random() - 0.5) * 28,
        vy: -24 - Math.random() * 26,
        size: 3.8 + Math.random() * 3.5,
        color: moodRef.current === 'twilight' ? '#FDE68A' : '#F472B6',
        life: 0,
        maxLife: 0.65,
        rot: Math.random() * Math.PI * 2,
        rotSpeed: 1.5,
        isHeart: true,
      });
    };
    window.addEventListener('pointermove', handlePointerMove, { passive: true });

    let rafId = 0;
    let lastTime = performance.now();

    const render = (now: number) => {
      const dt = Math.min((now - lastTime) / 1000, 0.05);
      lastTime = now;
      const sec = now / 1000;
      const mood = moodRef.current;

      ctx.clearRect(0, 0, width, height);

      if (mood === 'twilight') {
        for (const s of stars) {
          const alpha = 0.25 + 0.75 * ((Math.sin(sec * 2.1 + s.phase) + 1) * 0.5);
          ctx.fillStyle = `rgba(255, 246, 214, ${alpha.toFixed(3)})`;
          ctx.beginPath();
          ctx.arc(s.x * width, s.y * height, s.r, 0, Math.PI * 2);
          ctx.fill();
        }
        // Shooting star streak
        const cycle = (sec % 4.6) / 4.6;
        if (!prefersReduced && cycle < 0.22) {
          const p = cycle / 0.22;
          const sx = width * (0.14 + p * 0.62);
          const sy = height * (0.1 + p * 0.16);
          const grad = ctx.createLinearGradient(sx - 110, sy - 30, sx, sy);
          grad.addColorStop(0, 'rgba(255, 246, 214, 0)');
          grad.addColorStop(1, `rgba(255, 246, 214, ${(1 - p).toFixed(2)})`);
          ctx.strokeStyle = grad;
          ctx.lineWidth = 2;
          ctx.beginPath();
          ctx.moveTo(sx - 110, sy - 30);
          ctx.lineTo(sx, sy);
          ctx.stroke();
        }
      } else {
        // Dreamy floating bokeh cloud blobs
        const drift = prefersReduced ? 0 : Math.sin(sec * 0.25) * 32;
        const drawCloud = (cx: number, cy: number, radius: number, color: string) => {
          const grad = ctx.createRadialGradient(cx, cy, radius * 0.08, cx, cy, radius);
          grad.addColorStop(0, color);
          grad.addColorStop(1, 'rgba(255, 255, 255, 0)');
          ctx.fillStyle = grad;
          ctx.beginPath();
          ctx.arc(cx, cy, radius, 0, Math.PI * 2);
          ctx.fill();
        };
        drawCloud(width * 0.14 + drift, height * 0.16, Math.min(width, height) * 0.36, 'rgba(255, 255, 255, 0.72)');
        drawCloud(width * 0.86 - drift, height * 0.82, Math.min(width, height) * 0.42, 'rgba(255, 255, 255, 0.65)');
        drawCloud(width * 0.82 + drift * 0.5, height * 0.22, Math.min(width, height) * 0.3, 'rgba(251, 207, 232, 0.46)');
      }

      // Ambient falling petals & blush hearts
      const petalOpacityMultiplier = mood === 'twilight' ? 0.32 : 1;
      for (const p of petals) {
        if (!prefersReduced) {
          p.y += p.speedY * dt;
          p.rot += p.rotSpeed * dt;
          if (p.y > 1.06) {
            p.y = -0.06;
            p.x = Math.random();
          }
        }
        const px = (p.x + Math.sin(sec * 0.85 + p.phase) * p.driftAmp) * width;
        const py = p.y * height;

        ctx.save();
        ctx.translate(px, py);
        ctx.rotate(p.rot);
        ctx.globalAlpha = petalOpacityMultiplier;
        ctx.fillStyle = p.color;
        if (p.isHeart) {
          drawHeart(ctx, 0, 0, p.size * 0.52);
        } else {
          ctx.beginPath();
          ctx.ellipse(0, 0, p.size * 0.6, p.size * 0.34, 0, 0, Math.PI * 2);
          ctx.fill();
        }
        ctx.restore();
      }

      // Burst particles
      const activeBursts = burstsRef.current;
      for (let i = activeBursts.length - 1; i >= 0; i--) {
        const b = activeBursts[i];
        b.life += dt;
        if (b.life >= b.maxLife) {
          activeBursts.splice(i, 1);
          continue;
        }
        b.x += (b.vx * dt) / Math.max(width, 1);
        b.y += (b.vy * dt) / Math.max(height, 1);
        b.vy += 320 * dt;
        b.rot += b.rotSpeed * dt;

        const alpha = Math.max(0, 1 - b.life / b.maxLife);
        ctx.save();
        ctx.translate(b.x * width, b.y * height);
        ctx.rotate(b.rot);
        ctx.globalAlpha = alpha;
        ctx.fillStyle = b.color;
        if (b.isHeart) {
          drawHeart(ctx, 0, 0, b.size * 0.62);
        } else {
          ctx.fillRect(-b.size * 0.45, -b.size * 0.25, b.size * 0.9, b.size * 0.5);
        }
        ctx.restore();
      }

      rafId = window.requestAnimationFrame(render);
    };

    rafId = window.requestAnimationFrame(render);

    return () => {
      window.cancelAnimationFrame(rafId);
      window.removeEventListener('resize', resize);
      window.removeEventListener('pointermove', handlePointerMove);
    };
  }, []);

  return (
    <div
      className="fixed inset-0 -z-10 transition-colors duration-1000"
      style={{
        background:
          skyMood === 'twilight'
            ? 'linear-gradient(180deg, #241022 0%, #3E1734 55%, #551E43 100%)'
            : skyMood === 'celebration'
              ? 'linear-gradient(180deg, #FFF1F6 0%, #FDE2EE 55%, #FBCFE8 100%)'
              : 'linear-gradient(180deg, #FFF5F9 0%, #FDE7F0 60%, #FAD8E7 100%)',
      }}
    >
      <canvas ref={canvasRef} className="block h-full w-full pointer-events-none" aria-hidden="true" />
    </div>
  );
}
