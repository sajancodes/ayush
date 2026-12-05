import { useState, useRef, useEffect } from 'react';
import { motion, AnimatePresence, useMotionValue, animate } from 'framer-motion';
import { Heart, Maximize2, Move, RotateCcw, Sparkles, X, ZoomIn, ZoomOut } from 'lucide-react';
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
    return { x: 0, y: 0, rotate: -1.6 };
  }
  const offsetX = ((index % 3) - 1) * 4;
  const offsetY = ((index % 4) - 1.5) * 3;
  const rot = (index % 2 === 0 ? -1 : 1) * (1.8 + (index % 4) * 1.1);
  return { x: offsetX, y: offsetY, rotate: rot };
}

function getScatteredTarget(
  index: number,
  total: number,
  isIntro: boolean,
  boardW: number,
  boardH: number,
  isMobile: boolean
): CardTarget {
  const halfW = Math.max(boardW / 2 - (isMobile ? 54 : 96), 60);
  const halfH = Math.max(boardH / 2 - (isMobile ? 68 : 112), 70);

  if (isIntro) {
    return {
      x: Math.round(-halfW * 0.85),
      y: Math.round(-halfH * 0.85),
      rotate: -7,
    };
  }

  // Distribute nicely across a spacious organic 3-column (mobile) or 5-column (desktop) collage layout
  const cols = isMobile ? 3 : 5;
  const rows = Math.ceil(total / cols);
  const col = index % cols;
  const row = Math.floor(index / cols);

  const normX = cols > 1 ? col / (cols - 1) - 0.5 : 0;
  const normY = rows > 1 ? row / (rows - 1) - 0.5 : 0;

  // Add subtle organic jitter so it feels like hand-placed Polaroids
  const jitterX = ((index * 19) % 15) - 7;
  const jitterY = ((index * 23) % 15) - 7;

  return {
    x: Math.round(normX * halfW * 1.82 + jitterX),
    y: Math.round(normY * halfH * 1.72 + jitterY),
    rotate: (index % 2 === 0 ? -1 : 1) * (2.5 + (index % 4) * 2.2),
  };
}

interface DraggableBoardCardProps {
  id: number;
  zIndex: number;
  target: CardTarget;
  layoutSignal: number;
  boardScale: number;
  boardRef: React.RefObject<HTMLDivElement | null>;
  onBringToFront: (id: number) => void;
  children: React.ReactNode;
}

function DraggableBoardCard({
  id,
  zIndex,
  target,
  layoutSignal,
  boardScale,
  boardRef,
  onBringToFront,
  children,
}: DraggableBoardCardProps) {
  const x = useMotionValue(target.x);
  const y = useMotionValue(target.y);
  const rotate = useMotionValue(target.rotate);

  useEffect(() => {
    const cx = animate(x, target.x, { type: 'spring', stiffness: 220, damping: 24 });
    const cy = animate(y, target.y, { type: 'spring', stiffness: 220, damping: 24 });
    const cr = animate(rotate, target.rotate, { type: 'spring', stiffness: 220, damping: 24 });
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
      dragElastic={0.06}
      dragMomentum={false}
      onPointerDown={() => {
        onBringToFront(id);
        musicBox.playKeyTap(Math.abs(id) % 9);
      }}
      animate={{ scale: boardScale }}
      whileDrag={{
        scale: boardScale * 1.09,
        rotate: 0,
        boxShadow: '0 24px 48px rgba(59, 18, 40, 0.28)',
      }}
      style={{ x, y, rotate, zIndex }}
      className="absolute left-1/2 top-1/2 -ml-[68px] sm:-ml-[92px] -mt-[88px] sm:-mt-[118px] w-[136px] sm:w-[184px] cursor-grab active:cursor-grabbing select-none touch-none"
    >
      {children}
    </motion.div>
  );
}

export function PolaroidDeckStage({ photos, onContinue }: PolaroidDeckStageProps) {
  const boardRef = useRef<HTMLDivElement | null>(null);
  const [boardSize, setBoardSize] = useState({ width: 380, height: 520 });
  const [boardScale, setBoardScale] = useState(0.92);
  const [zoomedPhoto, setZoomedPhoto] = useState<MemoryPhoto | null>(null);
  const [failedIds, setFailedIds] = useState<Record<number, boolean>>({});
  const [layoutMode, setLayoutMode] = useState<'stacked' | 'scattered'>('stacked');
  const [layoutSignal, setLayoutSignal] = useState(0);
  const [zOrder, setZOrder] = useState<Record<number, number>>(() => {
    const map: Record<number, number> = {};
    photos.forEach((p, i) => {
      map[p.id] = photos.length - i;
    });
    map[INTRO_CARD_ID] = photos.length + 5;
    return map;
  });
  const topZRef = useRef(photos.length + 6);

  useEffect(() => {
    const el = boardRef.current;
    if (!el) return;
    const updateSize = () => {
      setBoardSize({ width: el.clientWidth || 380, height: el.clientHeight || 500 });
    };
    updateSize();
    const observer = new ResizeObserver(updateSize);
    observer.observe(el);
    return () => observer.disconnect();
  }, []);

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

  const handleZoomOut = () => {
    musicBox.playKeyTap(2);
    setBoardScale((s) => Math.max(0.65, Number((s - 0.14).toFixed(2))));
  };

  const handleZoomIn = () => {
    musicBox.playKeyTap(6);
    setBoardScale((s) => Math.min(1.2, Number((s + 0.14).toFixed(2))));
  };

  useEffect(() => {
    if (!zoomedPhoto) return;
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') setZoomedPhoto(null);
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [zoomedPhoto]);

  const isMobile = boardSize.width < 640;

  return (
    <div className="relative flex flex-col items-center justify-between w-full h-[calc(100dvh-56px)] px-2 sm:px-6 pb-2.5 overflow-hidden">
      {/* Compact Header so the collage table gets maximum screen space */}
      <div className="text-center z-20 pointer-events-none shrink-0 pt-0.5">
        <h2 className="font-display text-2xl sm:text-3xl font-semibold text-[#BE185D] leading-tight">
          Our Sweetest Moments
        </h2>
        <p className="text-xs sm:text-sm text-[#7A4B63]">
          Drag &amp; arrange every photo anywhere on your screen
        </p>
      </div>

      {/* Full-Bleed Zoomed-Out Free-Drag Polaroid Canvas */}
      <div
        ref={boardRef}
        className="relative w-full flex-1 min-h-0 my-1 rounded-2xl"
      >
        {/* All 10 Couple Polaroid Photos (compact & zoomed out for generous mobile arrangement space) */}
        {photos.map((photo, index) => {
          const target =
            layoutMode === 'scattered'
              ? getScatteredTarget(
                  index,
                  photos.length,
                  false,
                  boardSize.width,
                  boardSize.height,
                  isMobile
                )
              : getStackedTarget(index, false);
          const failed = failedIds[photo.id];

          return (
            <DraggableBoardCard
              key={photo.id}
              id={photo.id}
              zIndex={zOrder[photo.id] ?? 1}
              target={target}
              layoutSignal={layoutSignal}
              boardScale={boardScale}
              boardRef={boardRef}
              onBringToFront={bringToFront}
            >
              <div className="relative rounded-[12px] sm:rounded-[15px] bg-[#FFFDF9] border border-[#BE185D]/14 p-1.5 pb-2.5 sm:p-2 sm:pb-3 shadow-[0_12px_28px_rgba(59,18,40,0.16)]">
                {/* Translucent Champagne Washi Tape Accent */}
                <div
                  aria-hidden="true"
                  className="absolute -top-2 left-1/2 -translate-x-1/2 h-3.5 w-10 sm:h-4 sm:w-12 rounded-xs bg-[#F6E3B4]/80 border border-[#D4A359]/30 shadow-2xs pointer-events-none"
                />

                <div className="relative w-full aspect-[4/4.1] rounded-lg overflow-hidden bg-[#FCE7F3]">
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
                    <div className="h-full w-full flex flex-col items-center justify-center p-2 text-center bg-gradient-to-br from-[#FCE7F3] to-[#FDE2EC]">
                      <Heart className="h-5 w-5 text-[#BE185D]/50 mb-1" />
                      <p className="font-display italic text-xs text-[#BE185D]">{photo.caption}</p>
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
                    className="absolute top-1.5 right-1.5 h-6 w-6 sm:h-7 sm:w-7 rounded-full bg-[#281226]/50 backdrop-blur-sm text-white flex items-center justify-center hover:bg-[#281226]/75 transition-colors cursor-pointer"
                  >
                    <Maximize2 className="h-3 w-3" />
                  </button>
                </div>

                <div className="mt-1.5 sm:mt-2 text-center px-0.5">
                  <p className="font-display italic text-[11px] sm:text-sm font-medium text-[#BE185D] leading-tight line-clamp-1">
                    {photo.caption}
                  </p>
                  <p className="mt-0.5 text-[9px] sm:text-[11px] font-medium text-[#7A4B63] line-clamp-1">
                    {photo.subCaption}
                  </p>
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
              ? getScatteredTarget(0, photos.length, true, boardSize.width, boardSize.height, isMobile)
              : getStackedTarget(0, true)
          }
          layoutSignal={layoutSignal}
          boardScale={boardScale}
          boardRef={boardRef}
          onBringToFront={bringToFront}
        >
          <div className="relative rounded-[14px] sm:rounded-[16px] bg-[#FFFDF9] border-2 border-[#D4A359]/60 p-3 sm:p-4 h-[176px] sm:h-[234px] flex flex-col items-center justify-between text-center shadow-[0_18px_40px_rgba(190,24,93,0.2)] letter-lined">
            <div
              aria-hidden="true"
              className="absolute -top-2 left-1/2 -translate-x-1/2 h-3.5 w-11 sm:h-4 sm:w-14 rounded-xs bg-[#F6E3B4]/85 border border-[#D4A359]/40 shadow-xs pointer-events-none"
            />

            <div className="mt-1 h-7 w-7 sm:h-9 sm:w-9 rounded-full bg-[#FCE7F3] border border-[#BE185D]/18 flex items-center justify-center shrink-0">
              <Move className="h-3.5 w-3.5 sm:h-4 sm:w-4 text-[#BE185D]" />
            </div>

            <div className="px-0.5">
              <h3 className="font-display italic text-lg sm:text-2xl font-semibold text-[#BE185D] leading-tight">
                Drag the pictures
              </h3>
              <p className="mt-1.5 text-[10px] sm:text-xs leading-snug text-[#7A4B63]">
                Move this note aside &amp; place every memory anywhere on screen.
              </p>
            </div>

            <motion.div
              animate={{ x: [-3, 3, -3] }}
              transition={{ duration: 2.2, repeat: Infinity, ease: 'easeInOut' }}
              className="inline-flex items-center gap-1 text-[9px] sm:text-[11px] font-semibold text-[#D4A359]"
            >
              <Heart className="h-2.5 w-2.5 sm:h-3 sm:w-3 fill-[#BE185D] text-[#BE185D]" />
              <span>Grab &amp; drag</span>
            </motion.div>
          </div>
        </DraggableBoardCard>
      </div>

      {/* Compact Bottom Floating Controls (always visible, zero scrolling) */}
      <div className="relative z-[999] w-full max-w-md shrink-0 flex flex-col gap-2 px-2">
        <div className="flex items-center gap-1.5">
          <button
            type="button"
            onClick={handleScatter}
            className="flex-1 min-h-[40px] rounded-xl border border-[#D4A359]/45 bg-[#FFFDF9]/92 backdrop-blur-md hover:bg-white flex items-center justify-center gap-1.5 text-xs sm:text-sm font-medium text-[#3B1228] shadow-2xs transition-colors cursor-pointer"
          >
            <Sparkles className="h-3.5 w-3.5 text-[#D4A359]" />
            <span>Scatter</span>
          </button>
          <button
            type="button"
            onClick={handleRestack}
            className="flex-1 min-h-[40px] rounded-xl border border-[#BE185D]/22 bg-[#FFFDF9]/92 backdrop-blur-md hover:bg-white flex items-center justify-center gap-1.5 text-xs sm:text-sm font-medium text-[#7A4B63] shadow-2xs transition-colors cursor-pointer"
          >
            <RotateCcw className="h-3.5 w-3.5" />
            <span>Restack</span>
          </button>
          <button
            type="button"
            onClick={handleZoomOut}
            aria-label="Zoom out pictures"
            className="h-10 w-10 rounded-xl border border-[#BE185D]/20 bg-[#FFFDF9]/92 backdrop-blur-md hover:bg-white flex items-center justify-center text-[#7A4B63] shadow-2xs transition-colors cursor-pointer shrink-0"
          >
            <ZoomOut className="h-4 w-4" />
          </button>
          <button
            type="button"
            onClick={handleZoomIn}
            aria-label="Zoom in pictures"
            className="h-10 w-10 rounded-xl border border-[#BE185D]/20 bg-[#FFFDF9]/92 backdrop-blur-md hover:bg-white flex items-center justify-center text-[#7A4B63] shadow-2xs transition-colors cursor-pointer shrink-0"
          >
            <ZoomIn className="h-4 w-4" />
          </button>
        </div>

        <motion.button
          type="button"
          whileHover={{ y: -1 }}
          whileTap={{ scale: 0.97 }}
          onClick={onContinue}
          className="w-full min-h-[46px] sm:min-h-[50px] rounded-2xl bg-gradient-to-r from-[#BE185D] to-[#DB2777] px-5 py-2.5 text-sm sm:text-base font-semibold text-white shadow-[0_10px_24px_rgba(190,24,93,0.28)] hover:from-[#9D174D] hover:to-[#BE185D] transition-all cursor-pointer"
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
