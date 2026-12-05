import { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { musicBox } from '../../utils/audioEngine';
import { HD_ART } from '../../utils/hdImages';

interface RoseBouquetStageProps {
  notes: string[];
  onBloomBurst: () => void;
  onNoteBurst: (x: number, y: number) => void;
  onContinue: () => void;
}

export function RoseBouquetStage({
  notes,
  onBloomBurst,
  onNoteBurst,
  onContinue,
}: RoseBouquetStageProps) {
  const [isBloomed, setIsBloomed] = useState(false);

  const safeNotes = notes.slice(0, 6);

  const handleBouquetTap = () => {
    setIsBloomed(true);
    musicBox.playUnlock();
    onBloomBurst();
  };

  const handleNoteClick = (e: React.MouseEvent<HTMLButtonElement>) => {
    const rect = e.currentTarget.getBoundingClientRect();
    const nx = (rect.left + rect.width / 2) / Math.max(window.innerWidth, 1);
    const ny = (rect.top + rect.height / 2) / Math.max(window.innerHeight, 1);
    musicBox.playKeyTap(7);
    onNoteBurst(nx, ny);
  };

  return (
    <div className="relative flex flex-col items-center justify-between w-full max-w-2xl mx-auto min-h-[calc(100dvh-68px)] px-5 py-5">
      <div className="text-center z-10">
        <h2 className="font-display text-3xl sm:text-4xl font-semibold text-[#BE185D]">
          Roses For My Favorite Heart
        </h2>
        <p className="mt-2 text-sm sm:text-base text-[#7A4B63]">
          {isBloomed
            ? 'Tap any love note to send a shower of hearts'
            : 'Tap the bouquet to bloom our anniversary notes'}
        </p>
      </div>

      {/* HD Bouquet & Floating Love Notes */}
      <div className="w-full flex-1 flex flex-col items-center justify-center gap-4 my-4 z-10">
        <AnimatePresence>
          {isBloomed && (
            <motion.div
              initial={{ opacity: 0, y: 12 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.45 }}
              className="grid grid-cols-2 gap-3 w-full max-w-lg"
            >
              {safeNotes.slice(0, 2).map((note, idx) => (
                <motion.button
                  key={note}
                  type="button"
                  onClick={handleNoteClick}
                  animate={{ y: idx === 0 ? [-3, 3, -3] : [3, -3, 3] }}
                  transition={{ duration: 3.4, repeat: Infinity, ease: 'easeInOut' }}
                  whileTap={{ scale: 0.95 }}
                  className="min-h-[48px] rounded-2xl bg-[#FFFDF9]/92 backdrop-blur-md border border-[#D4A359]/35 px-4 py-3 text-sm font-medium text-[#3B1228] shadow-[0_10px_24px_rgba(190,24,93,0.1)] hover:border-[#BE185D]/45 transition-colors cursor-pointer"
                >
                  {note}
                </motion.button>
              ))}
            </motion.div>
          )}
        </AnimatePresence>

        {/* Interactive HD Rose Bouquet Portrait */}
        <motion.button
          type="button"
          onClick={handleBouquetTap}
          aria-label="Bloom your rose bouquet"
          animate={{
            y: [-5, 5, -5],
            scale: isBloomed ? 1.04 : 0.96,
          }}
          transition={{
            y: { duration: 3.6, repeat: Infinity, ease: 'easeInOut' },
            scale: { type: 'spring', stiffness: 190, damping: 18 },
          }}
          whileHover={{ scale: isBloomed ? 1.07 : 1.02 }}
          whileTap={{ scale: 0.95 }}
          className="relative h-60 w-60 sm:h-68 sm:w-68 flex items-center justify-center focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#BE185D] rounded-full cursor-pointer"
        >
          {/* Radiant golden bloom halo */}
          <motion.div
            animate={
              isBloomed
                ? { scale: [1.05, 1.18, 1.05], opacity: [0.45, 0.72, 0.45] }
                : { scale: 0.92, opacity: 0.2 }
            }
            transition={{ duration: 3.2, repeat: Infinity, ease: 'easeInOut' }}
            className="absolute inset-0 rounded-full bg-gradient-to-tr from-[#F472B6]/45 via-[#D4A359]/35 to-[#FFE4E6]/60 blur-2xl pointer-events-none"
          />

          <div className="relative h-full w-full rounded-full p-2 bg-[#FFFDF9]/90 border border-[#D4A359]/40 shadow-[0_24px_56px_rgba(159,18,57,0.2)]">
            <div className="h-full w-full rounded-full overflow-hidden bg-[#FCE7F3]">
              <motion.img
                src={HD_ART.roseBouquet}
                alt="Hand-tied luxury bouquet of crimson and blush garden roses with silk ribbon"
                referrerPolicy="no-referrer"
                animate={{ scale: isBloomed ? 1.08 : 1.01 }}
                transition={{ duration: 0.7, ease: [0.16, 1, 0.3, 1] }}
                className="h-full w-full object-cover"
              />
            </div>
          </div>
        </motion.button>

        <AnimatePresence>
          {isBloomed && (
            <motion.div
              initial={{ opacity: 0, y: 14 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.45, delay: 0.12 }}
              className="grid grid-cols-2 gap-3 w-full max-w-lg"
            >
              {safeNotes.slice(2, 6).map((note, idx) => (
                <motion.button
                  key={note}
                  type="button"
                  onClick={handleNoteClick}
                  animate={{ y: idx % 2 === 0 ? [-2.5, 2.5, -2.5] : [2.5, -2.5, 2.5] }}
                  transition={{ duration: 3.1 + idx * 0.2, repeat: Infinity, ease: 'easeInOut' }}
                  whileTap={{ scale: 0.95 }}
                  className="min-h-[48px] rounded-2xl bg-[#FFFDF9]/92 backdrop-blur-md border border-[#D4A359]/35 px-4 py-3 text-sm font-medium text-[#3B1228] shadow-[0_10px_24px_rgba(190,24,93,0.1)] hover:border-[#BE185D]/45 transition-colors cursor-pointer"
                >
                  {note}
                </motion.button>
              ))}
            </motion.div>
          )}
        </AnimatePresence>
      </div>

      {/* Continue CTA */}
      <div className="w-full max-w-md pb-4 min-h-[60px] flex items-center justify-center z-10">
        {isBloomed && (
          <motion.button
            type="button"
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            whileHover={{ y: -2 }}
            whileTap={{ scale: 0.97 }}
            onClick={onContinue}
            className="w-full min-h-[54px] rounded-2xl bg-gradient-to-r from-[#BE185D] to-[#DB2777] px-6 py-3 text-base font-semibold text-white shadow-[0_12px_28px_rgba(190,24,93,0.3)] hover:from-[#9D174D] hover:to-[#BE185D] transition-all cursor-pointer"
          >
            Open our photo memories
          </motion.button>
        )}
      </div>
    </div>
  );
}
