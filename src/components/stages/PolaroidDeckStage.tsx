import { useState, useRef, useEffect } from 'react';
import { motion, AnimatePresence, useMotionValue, animate } from 'framer-motion';
import { Heart, Maximize2, Move, RotateCcw, Sparkles, X } from 'lucide-react';
import { MemoryPhoto } from '../../types/surprise';
import { musicBox } from '../../utils/audioEngine';

interface PolaroidDeckStageProps {
  photos: MemoryPhoto[];
  onContinue: () => void;
}

interface CardTarget {
  x: number;
  y: number;
  rotate: number;
}

const INTRO_CARD_ID = -1;

function getStackedTarget(index: number, isIntro: boolean): CardTarget {
  if (isIntro) {
    return { x: 0, y: 0, rotate: -1.4 };
  }
  const offsetX = ((index % 3) - 1) * 5;
  const offsetY = ((index % 4) - 1.5) * 4;
  const rot = (index % 2 === 0 ? -1 : 1) * (1.5 + (index % 4) * 1.1);
  return { x: offsetX, y: offsetY, rotate: rot };
}

function getScatteredTarget(index: number, total: number, isIntro: boolean, viewportW: number, viewportH: number): CardTarget {
  if (isIntro) {
    return {
      x: Math.max(-viewportW * 0.34, -360),
      y: Math.max(-viewportH * 0.22, -165),
      rotate: -7,
    };
  }
  const isCompact = viewportW < 768;
  const spreadX = isCompact ? Math.min(viewportW * 0.27, 115) : Math.min(viewportW * 0.36, 440);
  const spreadY = isCompact ? Math.min(viewportH * 0.22, 130) : Math.min(viewportH * 0.24, 175);

  const angle = (index / Math.max(total, 1)) * Math.PI * 2 - Math.PI / 2;
  const ring = index % 2 === 0 ? 1 : 0.62;
  return {
    x: Math.round(Math.cos(angle) * spreadX * ring),
    y: Math.round(Math.sin(angle) * spreadY * ring),
    rotate: (index % 2 === 0 ? -1 : 1) * (3 + (index % 5) * 2.2),
  };
}

interface DraggablePolaroidProps {
  id: number;
  zIndex: number;
  target: CardTarget;
  layoutSignal: number;
  boardRef: React.RefObject<HTMLDivElement | null>;
  onBringToFront: (id: number) => void;
  children: React.ReactNode;
}

function DraggableBoardCard({
  id,
  zIndex,
  target,
  layoutSignal,
  boardRef,
  onBringToFront,
  children,
}: DraggablePolaroidProps) {
  const x = useMotionValue(target.x);
  const y = useMotionValue(target.y);
  const rotate = useMotionValue(target.rotate);

  useEffect(() => {
    const cx = animate(x, target.x, { type: 'spring', stiffness: 210, damping: 24 });
    const cy = animate(y, target.y, { type: 'spring', stiffness: 210, damping: 24 });
    const cr = animate(rotate, target.rotate, { type: 'spring', stiffness: 210, damping: 24 });
    return () => {
      cx.stop();
      cy.stop();
      cr.stop();
    };
  }, [layoutSignal, target.x, target.y, target.rotate, x, y, rotate]);

  return (
    <motion.div
      drag
      dragConstraints={boardRef}
      dragElastic={0.08}
      dragMomentum={false}
      onPointerDown={() => {
        onBringToFront(id);
        musicBox.playKeyTap(Math.abs(id) % 9);
      }}
      whileHover={{ scale: 1.02 }}
      whileDrag={{
        scale: 1.07,
        rotate: 0,
        boxShadow: '0 32px 64px rgba(59, 18, 40, 0.28)',
      }}
      style={{ x, y, rotate, zIndex }}
      className="absolute left-1/2 top-1/2 -ml-[136px] sm:-ml-[150px] -mt-[175px] sm:-mt-[192px] w-[272px] sm:w-[300px] cursor-grab active:cursor-grabbing select-none touch-none"
    >
      {children}
    </motion.div>
  );
}

export function PolaroidDeckStage({ photos, onContinue }: PolaroidDeckStageProps) {
  const boardRef = useRef<HTMLDivElement | null>(null);
  const [zoomedPhoto, setZoomedPhoto] = useState<MemoryPhoto | null>(null);
  const [failedIds, setFailedIds] = useState<Record<number, boolean>>({});
  const [layoutMode, setLayoutMode] = useState<'stacked' | 'scattered'>('stacked');
  const [layoutSignal, setLayoutSignal] = useState(0);
  const [zOrder, setZOrder] = useState<Record<number, number>>(() => {
    const map: Record<number, number> = {};
    photos.forEach((p, i) => {
      // First photo right beneath the intro note card
      map[p.id] = photos.length - i;
    });
    map[INTRO_CARD_ID] = photos.length + 5;
    return map;
  });
  const topZRef = useRef(photos.length + 6);

  const bringToFront = (id: number) => {
    topZRef.current += 1;
    const nextZ = topZRef.current;
    setZOrder((prev) => ({ ...prev, [id]: nextZ }));
  };

  const handleScatter = () => {
    musicBox.playUnlock();
    setLayoutMode('scattered');
    setLayoutSignal((s) => s + 1);
  };

  const handleRestack = () => {
    musicBox.playKeyTap(3);
    setLayoutMode('stacked');
    setLayoutSignal((s) => s + 1);
    const resetMap: Record<number, number> = {};
    photos.forEach((p, i) => {
      resetMap[p.id] = photos.length - i;
    });
    topZRef.current += 10;
    resetMap[INTRO_CARD_ID] = topZRef.current;
    setZOrder(resetMap);
  };

  useEffect(() => {
    if (!zoomedPhoto) return;
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') setZoomedPhoto(null);
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [zoomedPhoto]);

  const vw = typeof window !== 'undefined' ? window.innerWidth : 1200;
  const vh = typeof window !== 'undefined' ? window.innerHeight : 800;

  return (
    <div className="relative flex flex-col items-center justify-between w-full min-h-[calc(100dvh-68px)] px-4 sm:px-8 py-3 overflow-hidden">
      {/* Subtle Poetic Header */}
      <div className="text-center z-20 pointer-events-none">
        <h2 className="font-display text-3xl sm:text-4xl font-semibold text-[#BE185D]">
          Our Sweetest Moments
        </h2>
        <p className="mt-1 text-sm text-[#7A4B63]">
          Pull &amp; place every Polaroid anywhere across your screen
        </p>
      </div>

      {/* Full-Viewport Free-Drag Polaroid Canvas */}
      <div
        ref={boardRef}
        className="relative w-full flex-1 min-h-[450px] sm:min-h-[520px] my-2"
      >
        {/* All 10 Couple Polaroid Photos (bottom-to-top stacking) */}
        {photos.map((photo, index) => {
          const target =
            layoutMode === 'scattered'
              ? getScatteredTarget(index, photos.length, false, vw, vh)
              : getStackedTarget(index, false);
          const failed = failedIds[photo.id];

          return (
            <DraggableBoardCard
              key={photo.id}
              id={photo.id}
              zIndex={zOrder[photo.id] ?? 1}
              target={target}
              layoutSignal={layoutSignal}
              boardRef={boardRef}
              onBringToFront={bringToFront}
            >
              <div className="relative rounded-[18px] bg-[#FFFDF9] border border-[#BE185D]/14 p-3 pb-4 shadow-[0_18px_40px_rgba(59,18,40,0.16)]">
                {/* Translucent Champagne Washi Tape Accent */}
                <div
                  aria-hidden="true"
                  className="absolute -top-2.5 left-1/2 -translate-x-1/2 h-5 w-16 rounded-xs bg-[#F6E3B4]/75 border border-[#D4A359]/30 shadow-2xs pointer-events-none"
                />

                <div className="relative w-full aspect-[4/4.2] rounded-xl overflow-hidden bg-[#FCE7F3]">
                  {!failed ? (
                    <img
                      src={photo.src}
                      alt={photo.caption}
                      referrerPolicy="no-referrer"
                      draggable={false}
                      onError={() => setFailedIds((prev) => ({ ...prev, [photo.id]: true }))}
                      className="h-full w-full object-cover object-center pointer-events-none"
                    />
                  ) : (
                    <div className="h-full w-full flex flex-col items-center justify-center p-5 text-center bg-gradient-to-br from-[#FCE7F3] to-[#FDE2EC]">
                      <Heart className="h-7 w-7 text-[#BE185D]/50 mb-2" />
                      <p className="font-display italic text-base text-[#BE185D]">{photo.caption}</p>
                    </div>
                  )}

                  <button
                    type="button"
                    onPointerDown={(e) => e.stopPropagation()}
                    onClick={(e) => {
                      e.stopPropagation();
                      setZoomedPhoto(photo);
                    }}
                    aria-label={`View ${photo.caption} fullscreen`}
                    className="absolute top-2 right-2 h-9 w-9 rounded-full bg-[#281226]/45 backdrop-blur-sm text-white flex items-center justify-center hover:bg-[#281226]/70 transition-colors cursor-pointer"
                  >
                    <Maximize2 className="h-3.5 w-3.5" />
                  </button>
                </div>

                <div className="mt-3 text-center px-1">
                  <p className="font-display italic text-lg sm:text-xl font-medium text-[#BE185D] leading-snug">
                    {photo.caption}
                  </p>
                  <p className="mt-0.5 text-xs font-medium text-[#7A4B63]">{photo.subCaption}</p>
                </div>
              </div>
            </DraggableBoardCard>
          );
        })}

        {/* First Note Card ON TOP Before the Pictures: "Drag the pictures" */}
        <DraggableBoardCard
          id={INTRO_CARD_ID}
          zIndex={zOrder[INTRO_CARD_ID] ?? 30}
          target={
            layoutMode === 'scattered'
              ? getScatteredTarget(0, photos.length, true, vw, vh)
              : getStackedTarget(0, true)
          }
          layoutSignal={layoutSignal}
          boardRef={boardRef}
          onBringToFront={bringToFront}
        >
          <div className="relative rounded-[20px] bg-[#FFFDF9] border-2 border-[#D4A359]/55 p-6 h-[352px] sm:h-[384px] flex flex-col items-center justify-between text-center shadow-[0_24px_54px_rgba(190,24,93,0.2)] letter-lined">
            {/* Translucent Champagne Washi Tape Accent */}
            <div
              aria-hidden="true"
              className="absolute -top-3 left-1/2 -translate-x-1/2 h-6 w-20 rounded-xs bg-[#F6E3B4]/85 border border-[#D4A359]/40 shadow-xs pointer-events-none"
            />

            <div className="mt-3 h-12 w-12 rounded-full bg-[#FCE7F3] border border-[#BE185D]/18 flex items-center justify-center">
              <Move className="h-5 w-5 text-[#BE185D]" />
            </div>

            <div className="px-2">
              <h3 className="font-display italic text-3xl sm:text-4xl font-semibold text-[#BE185D] leading-tight">
                Drag the pictures
              </h3>
              <p className="mt-4 text-sm sm:text-base leading-relaxed text-[#7A4B63]">
                Move this note aside, then grab each memory underneath and place them anywhere on
                your screen.
              </p>
            </div>

            <motion.div
              animate={{ x: [-5, 5, -5] }}
              transition={{ duration: 2.2, repeat: Infinity, ease: 'easeInOut' }}
              className="inline-flex items-center gap-1.5 text-xs font-semibold text-[#D4A359]"
            >
              <Heart className="h-3.5 w-3.5 fill-[#BE185D] text-[#BE185D]" />
              <span>Grab &amp; drag anywhere</span>
            </motion.div>
          </div>
        </DraggableBoardCard>
      </div>

      {/* Bottom Floating Actions */}
      <div className="relative z-[999] w-full max-w-lg pb-3 flex flex-col gap-2.5">
        <div className="flex items-center gap-2.5">
          <button
            type="button"
            onClick={handleScatter}
            className="flex-1 min-h-[46px] rounded-2xl border border-[#D4A359]/45 bg-[#FFFDF9]/90 backdrop-blur-md hover:bg-white flex items-center justify-center gap-2 text-sm font-medium text-[#3B1228] shadow-xs transition-colors cursor-pointer"
          >
            <Sparkles className="h-4 w-4 text-[#D4A359]" />
            <span>Scatter All</span>
          </button>
          <button
            type="button"
            onClick={handleRestack}
            className="flex-1 min-h-[46px] rounded-2xl border border-[#BE185D]/22 bg-[#FFFDF9]/90 backdrop-blur-md hover:bg-white flex items-center justify-center gap-2 text-sm font-medium text-[#7A4B63] shadow-xs transition-colors cursor-pointer"
          >
            <RotateCcw className="h-4 w-4" />
            <span>Restack</span>
          </button>
        </div>

        <motion.button
          type="button"
          whileHover={{ y: -1 }}
          whileTap={{ scale: 0.97 }}
          onClick={onContinue}
          className="w-full min-h-[54px] rounded-2xl bg-gradient-to-r from-[#BE185D] to-[#DB2777] px-6 py-3 text-base font-semibold text-white shadow-[0_12px_28px_rgba(190,24,93,0.3)] hover:from-[#9D174D] hover:to-[#BE185D] transition-all cursor-pointer"
        >
          Continue to love letter
        </motion.button>
      </div>

      {/* Fullscreen Lightbox */}
      <AnimatePresence>
        {zoomedPhoto && (
          <motion.div
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            exit={{ opacity: 0 }}
            onClick={() => setZoomedPhoto(null)}
            className="fixed inset-0 z-[1000] bg-[#241022]/85 backdrop-blur-md flex items-center justify-center p-5"
          >
            <button
              type="button"
              onClick={() => setZoomedPhoto(null)}
              aria-label="Close full photo"
              className="fixed top-5 right-5 h-11 w-11 rounded-full bg-white/15 text-white flex items-center justify-center hover:bg-white/25 transition-colors cursor-pointer"
            >
              <X className="h-5 w-5" />
            </button>
            <motion.div
              initial={{ scale: 0.9, opacity: 0 }}
              animate={{ scale: 1, opacity: 1 }}
              exit={{ scale: 0.92, opacity: 0 }}
              onClick={(e) => e.stopPropagation()}
              className="max-w-md w-full rounded-[24px] bg-[#FFFDF9] p-4 pb-6 shadow-2xl"
            >
              <img
                src={zoomedPhoto.src}
                alt={zoomedPhoto.caption}
                referrerPolicy="no-referrer"
                className="w-full max-h-[68vh] object-contain rounded-xl bg-[#FCE7F3]"
              />
              <p className="mt-4 font-display italic text-2xl text-[#BE185D] text-center">
                {zoomedPhoto.caption}
              </p>
              <p className="mt-1 text-sm text-[#7A4B63] text-center">{zoomedPhoto.subCaption}</p>
            </motion.div>
          </motion.div>
        )}
      </AnimatePresence>
    </div>
  );
}
