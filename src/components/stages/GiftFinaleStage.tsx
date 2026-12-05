import { useState, useEffect } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { Heart, RotateCcw } from 'lucide-react';
import { MemoryPhoto } from '../../types/surprise';
import { musicBox } from '../../utils/audioEngine';
import { HD_ART } from '../../utils/hdImages';

interface GiftFinaleStageProps {
  recipientName: string;
  photos: MemoryPhoto[];
  onUnwrapBurst: () => void;
  onReplay: () => void;
}

export function GiftFinaleStage({
  recipientName,
  photos,
  onUnwrapBurst,
  onReplay,
}: GiftFinaleStageProps) {
  const [isUnwrapping, setIsUnwrapping] = useState(false);
  const [isRevealed, setIsRevealed] = useState(false);

  useEffect(() => {
    if (!isUnwrapping) return;
    const t = window.setTimeout(() => setIsRevealed(true), 760);
    return () => window.clearTimeout(t);
  }, [isUnwrapping]);

  const handleUnwrap = () => {
    if (isUnwrapping) return;
    setIsUnwrapping(true);
    musicBox.playCelebration();
    onUnwrapBurst();
  };

  return (
    <div className="flex flex-col items-center justify-between w-full max-w-lg mx-auto min-h-[calc(100dvh-68px)] px-6 py-5">
      <div className="text-center">
        <h2 className="font-display text-3xl sm:text-4xl font-semibold text-[#BE185D] text-balance">
          {isRevealed ? 'Forever & Always Yours' : 'One Last Thing...'}
        </h2>
        <p className="mt-2 text-sm sm:text-base text-[#7A4B63]">
          {isRevealed
            ? `Happy Anniversary, ${recipientName}`
            : 'Tap the velvet gift box to unwrap your finale'}
        </p>
      </div>

      <div className="w-full flex-1 flex items-center justify-center my-5">
        <AnimatePresence mode="wait">
          {!isRevealed ? (
            <motion.button
              key="hd-giftbox"
              type="button"
              onClick={handleUnwrap}
              aria-label="Unwrap velvet anniversary gift box"
              animate={
                isUnwrapping
                  ? { scale: [1, 1.15, 0.92], opacity: [1, 1, 0] }
                  : { rotate: [-2.5, 2.5, -2, 2, 0], y: [-4, 4, -4] }
              }
              transition={
                isUnwrapping
                  ? { duration: 0.72, ease: [0.16, 1, 0.3, 1] }
                  : { duration: 2.2, repeat: Infinity, ease: 'easeInOut' }
              }
              whileHover={{ scale: 1.04 }}
              className="relative h-64 w-64 sm:h-72 sm:w-72 flex items-center justify-center focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#BE185D] rounded-[34px] cursor-pointer"
            >
              {/* Luminous golden aura */}
              <motion.div
                animate={{ scale: [0.95, 1.14, 0.95], opacity: [0.35, 0.65, 0.35] }}
                transition={{ duration: 2.6, repeat: Infinity, ease: 'easeInOut' }}
                className="absolute inset-0 rounded-full bg-gradient-to-tr from-[#D4A359]/40 via-[#F472B6]/35 to-[#FFFDF9]/50 blur-2xl pointer-events-none"
              />
              <div className="relative h-full w-full rounded-[32px] p-2.5 bg-[#FFFDF9]/92 border border-[#D4A359]/45 shadow-[0_26px_60px_rgba(190,24,93,0.2)]">
                <div className="h-full w-full rounded-[24px] overflow-hidden bg-[#FCE7F3]">
                  <img
                    src={HD_ART.luxuryGiftbox}
                    alt="Luxury blush velvet anniversary keepsake gift box tied with champagne gold satin ribbon"
                    referrerPolicy="no-referrer"
                    className="h-full w-full object-cover"
                  />
                </div>
              </div>
            </motion.button>
          ) : (
            <motion.div
              key="keepsake"
              initial={{ opacity: 0, scale: 0.88, y: 20 }}
              animate={{ opacity: 1, scale: 1, y: 0 }}
              transition={{ type: 'spring', stiffness: 200, damping: 20 }}
              className="w-full rounded-[28px] bg-[#FFFDF9]/95 border border-[#D4A359]/40 shadow-[0_26px_60px_rgba(190,24,93,0.18)] p-6 sm:p-8 text-center"
            >
              <motion.div
                animate={{ scale: [1, 1.14, 1] }}
                transition={{ duration: 1.8, repeat: Infinity, ease: 'easeInOut' }}
                className="mx-auto h-14 w-14 rounded-full bg-gradient-to-br from-[#FCE7F3] to-[#FEF3C7] border border-[#D4A359]/30 flex items-center justify-center"
              >
                <Heart className="h-7 w-7 fill-[#E11D48] text-[#E11D48]" />
              </motion.div>

              <p className="mt-5 font-display italic text-2xl sm:text-3xl font-medium text-[#3B1228] leading-snug text-balance">
                Every year beside you is my greatest gift.
              </p>

              {/* Overlapping Fanned Polaroid Keepsake Strip */}
              <div className="mt-6 grid grid-cols-3 gap-2.5">
                {photos.slice(0, 3).map((photo, idx) => (
                  <motion.div
                    key={photo.id}
                    initial={{ opacity: 0, y: 14, rotate: idx === 0 ? -8 : idx === 2 ? 8 : 0 }}
                    animate={{ opacity: 1, y: 0, rotate: idx === 0 ? -4 : idx === 2 ? 4 : 0 }}
                    transition={{ delay: 0.15 + idx * 0.1, type: 'spring', stiffness: 220, damping: 18 }}
                    className="rounded-xl bg-white p-1.5 pb-3 border border-[#BE185D]/14 shadow-[0_10px_24px_rgba(59,18,40,0.12)]"
                  >
                    <div className="aspect-square rounded-lg overflow-hidden bg-[#FCE7F3]">
                      <img
                        src={photo.src}
                        alt={photo.caption}
                        referrerPolicy="no-referrer"
                        className="h-full w-full object-cover"
                      />
                    </div>
                  </motion.div>
                ))}
              </div>

              <p className="mt-6 text-sm sm:text-base text-[#7A4B63]">
                Here&apos;s to forever together,{' '}
                <span className="font-semibold text-[#BE185D]">{recipientName}</span> — love always,{' '}
                <span className="font-semibold text-[#3B1228]">Aayush</span>.
              </p>
            </motion.div>
          )}
        </AnimatePresence>
      </div>

      <div className="w-full max-w-md pb-4 min-h-[60px] flex items-center justify-center">
        {isRevealed && (
          <motion.button
            type="button"
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            whileHover={{ y: -2 }}
            whileTap={{ scale: 0.97 }}
            onClick={onReplay}
            className="w-full min-h-[54px] rounded-2xl bg-gradient-to-r from-[#BE185D] to-[#DB2777] px-6 py-3 text-base font-semibold text-white shadow-[0_12px_28px_rgba(190,24,93,0.3)] hover:from-[#9D174D] hover:to-[#BE185D] flex items-center justify-center gap-2 transition-all cursor-pointer"
          >
            <RotateCcw className="h-4 w-4" />
            <span>Replay Anniversary Surprise</span>
          </motion.button>
        )}
      </div>
    </div>
  );
}
