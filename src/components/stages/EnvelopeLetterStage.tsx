import { useState, useEffect, useMemo } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { Heart } from 'lucide-react';
import { musicBox } from '../../utils/audioEngine';
import { HD_ART } from '../../utils/hdImages';

interface EnvelopeLetterStageProps {
  recipientName: string;
  paragraphs: string[];
  signoff: string;
  onEnvelopeOpen: () => void;
  onContinue: () => void;
}

export function EnvelopeLetterStage({
  recipientName,
  paragraphs,
  signoff,
  onEnvelopeOpen,
  onContinue,
}: EnvelopeLetterStageProps) {
  const [isOpened, setIsOpened] = useState(false);
  const [showLetter, setShowLetter] = useState(false);
  const [charCount, setCharCount] = useState(0);

  const fullText = useMemo(() => {
    const letterName = recipientName.trim().toLowerCase() === 'geeta' ? 'Nani' : recipientName;
    return `Dearest ${letterName},\n\n${paragraphs.join('\n\n')}\n\n${signoff}`;
  }, [recipientName, paragraphs, signoff]);

  useEffect(() => {
    if (!isOpened) return;
    const timer = window.setTimeout(() => setShowLetter(true), 640);
    return () => window.clearTimeout(timer);
  }, [isOpened]);

  useEffect(() => {
    if (!showLetter || charCount >= fullText.length) return;
    const timer = window.setTimeout(() => {
      setCharCount((c) => Math.min(fullText.length, c + 2));
    }, 22);
    return () => window.clearTimeout(timer);
  }, [showLetter, charCount, fullText]);

  const handleOpen = () => {
    if (isOpened) return;
    setIsOpened(true);
    musicBox.playUnlock();
    onEnvelopeOpen();
  };

  return (
    <div className="flex flex-col items-center justify-between w-full max-w-xl mx-auto min-h-[calc(100dvh-68px)] px-5 py-5">
      <div className="text-center">
        <h2 className="font-display text-3xl sm:text-4xl font-semibold text-[#BE185D]">
          A Letter From My Heart
        </h2>
        <p className="mt-1.5 text-sm sm:text-base text-[#7A4B63]">
          {showLetter ? 'For our anniversary, with all my love' : 'Tap the crimson wax seal to open'}
        </p>
      </div>

      <div className="w-full flex-1 flex items-center justify-center my-5">
        <AnimatePresence mode="wait">
          {!showLetter ? (
            <motion.div
              key="hd-envelope"
              initial={{ opacity: 0, scale: 0.94 }}
              animate={{ opacity: 1, scale: 1 }}
              exit={{ opacity: 0, y: -32, scale: 1.04 }}
              transition={{ duration: 0.45, ease: [0.16, 1, 0.3, 1] }}
              className="w-full max-w-md flex flex-col items-center"
            >
              <motion.button
                type="button"
                onClick={handleOpen}
                aria-label="Break wax seal and open anniversary letter"
                animate={isOpened ? { scale: 1.06, rotateX: 16 } : { y: [-4, 4, -4] }}
                transition={
                  isOpened
                    ? { duration: 0.5 }
                    : { duration: 3.4, repeat: Infinity, ease: 'easeInOut' }
                }
                whileHover={{ scale: 1.03 }}
                whileTap={{ scale: 0.97 }}
                className="relative w-full aspect-[4/3] rounded-[28px] p-2.5 bg-[#FFFDF9]/92 border border-[#D4A359]/45 shadow-[0_28px_64px_rgba(159,18,57,0.18)] focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#BE185D] cursor-pointer overflow-hidden"
              >
                <div className="relative h-full w-full rounded-[20px] overflow-hidden bg-[#FCE7F3]">
                  <img
                    src={HD_ART.waxEnvelope}
                    alt="Handmade cotton cream envelope trimmed with gold foil and sealed with a crimson heart wax stamp"
                    referrerPolicy="no-referrer"
                    className="h-full w-full object-cover"
                  />

                  {/* Soft pulsing shimmer ring directly over the crimson heart wax seal */}
                  <motion.div
                    animate={
                      isOpened
                        ? { scale: 2.2, opacity: 0 }
                        : { scale: [1, 1.38, 1], opacity: [0.55, 0.15, 0.55] }
                    }
                    transition={
                      isOpened
                        ? { duration: 0.45 }
                        : { duration: 2.4, repeat: Infinity, ease: 'easeInOut' }
                    }
                    className="absolute left-1/2 top-[52%] -translate-x-1/2 -translate-y-1/2 h-16 w-16 rounded-full border-2 border-[#F6E3B4] shadow-[0_0_24px_rgba(246,227,180,0.9)] pointer-events-none"
                  />
                </div>
              </motion.button>
            </motion.div>
          ) : (
            <motion.article
              key="letter"
              initial={{ opacity: 0, y: 38, scale: 0.96 }}
              animate={{ opacity: 1, y: 0, scale: 1 }}
              transition={{ duration: 0.6, ease: [0.16, 1, 0.3, 1] }}
              className="w-full max-w-lg max-h-[58dvh] overflow-y-auto rounded-[24px] bg-[#FFFDF9] border border-[#D4A359]/45 shadow-[0_24px_56px_rgba(190,24,93,0.16)] p-6 sm:p-8 letter-lined relative"
            >
              <div className="flex items-center justify-between mb-3 pb-2 border-b border-[#D4A359]/25">
                <span className="font-display italic text-sm text-[#D4A359]">Happy Anniversary</span>
                <div className="h-9 w-9 rounded-full bg-gradient-to-br from-[#E11D48] to-[#9F1239] flex items-center justify-center shadow-xs">
                  <Heart className="h-4 w-4 fill-white text-white" />
                </div>
              </div>
              <p className="font-display italic text-[18px] sm:text-[19px] leading-[32px] text-[#3B1228] whitespace-pre-line">
                {fullText.slice(0, charCount)}
                {charCount < fullText.length && (
                  <span className="inline-block w-0.5 h-5 bg-[#BE185D] ml-0.5 align-middle animate-pulse" />
                )}
              </p>
            </motion.article>
          )}
        </AnimatePresence>
      </div>

      <div className="w-full max-w-md pb-4 flex flex-col items-center gap-2 min-h-[60px]">
        {showLetter && charCount < fullText.length && (
          <button
            type="button"
            onClick={() => setCharCount(fullText.length)}
            className="min-h-[44px] px-4 text-sm font-medium text-[#7A4B63] hover:text-[#BE185D] transition-colors cursor-pointer"
          >
            Show full letter
          </button>
        )}

        {showLetter && (
          <motion.button
            type="button"
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            whileHover={{ y: -2 }}
            whileTap={{ scale: 0.97 }}
            onClick={onContinue}
            className="w-full min-h-[54px] rounded-2xl bg-gradient-to-r from-[#BE185D] to-[#DB2777] px-6 py-3 text-base font-semibold text-white shadow-[0_12px_28px_rgba(190,24,93,0.3)] hover:from-[#9D174D] hover:to-[#BE185D] transition-all cursor-pointer"
          >
            One last surprise
          </motion.button>
        )}
      </div>
    </div>
  );
}
