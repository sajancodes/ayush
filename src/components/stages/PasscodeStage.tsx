import { useState, useEffect, useCallback } from 'react';
import { motion } from 'framer-motion';
import { Delete, Heart } from 'lucide-react';
import { musicBox } from '../../utils/audioEngine';
import { HD_ART } from '../../utils/hdImages';

interface PasscodeStageProps {
  expectedPasscode: string;
  passcodeHint: string;
  onUnlocked: () => void;
  onOpenPersonalize: () => void;
}

export function PasscodeStage({
  expectedPasscode,
  passcodeHint,
  onUnlocked,
  onOpenPersonalize,
}: PasscodeStageProps) {
  const [entered, setEntered] = useState('');
  const [isError, setIsError] = useState(false);
  const [isUnlocked, setIsUnlocked] = useState(false);
  const [showHint, setShowHint] = useState(false);

  const pushDigit = useCallback(
    (digit: string) => {
      if (isUnlocked || isError) return;
      setEntered((prev) => {
        if (prev.length >= 4) return prev;
        musicBox.playKeyTap(Number(digit));
        return prev + digit;
      });
    },
    [isUnlocked, isError]
  );

  const popDigit = useCallback(() => {
    if (isUnlocked || isError) return;
    setEntered((prev) => prev.slice(0, -1));
  }, [isUnlocked, isError]);

  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.target instanceof HTMLInputElement || e.target instanceof HTMLTextAreaElement) return;
      if (/^[0-9]$/.test(e.key)) {
        pushDigit(e.key);
      } else if (e.key === 'Backspace') {
        popDigit();
      }
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [pushDigit, popDigit]);

  useEffect(() => {
    if (entered.length !== 4) return;
    if (entered === expectedPasscode) {
      setIsUnlocked(true);
      musicBox.playUnlock();
      const timer = window.setTimeout(() => {
        onUnlocked();
      }, 980);
      return () => window.clearTimeout(timer);
    } else {
      setIsError(true);
      musicBox.playWrongCode();
      const timer = window.setTimeout(() => {
        setEntered('');
        setIsError(false);
      }, 620);
      return () => window.clearTimeout(timer);
    }
  }, [entered, expectedPasscode, onUnlocked]);

  const rows = [
    ['1', '2', '3'],
    ['4', '5', '6'],
    ['7', '8', '9'],
  ];

  const progressRatio = entered.length / 4;
  const ringCircumference = 2 * Math.PI * 74;

  return (
    <div className="flex flex-col items-center justify-between w-full max-w-md mx-auto min-h-[calc(100dvh-68px)] px-6 py-4">
      <div className="flex flex-col items-center text-center mt-1">
        {/* HD Photorealistic Rose-Gold Heart Padlock Medallion */}
        <motion.div
          animate={
            isError
              ? { x: [-12, 12, -9, 9, -4, 0] }
              : isUnlocked
                ? { scale: [1, 1.12, 1.04], rotate: [0, -4, 4, 0] }
                : { y: [-4, 4, -4] }
          }
          transition={
            isError
              ? { duration: 0.45 }
              : isUnlocked
                ? { duration: 0.72, ease: [0.16, 1, 0.3, 1] }
                : { duration: 3.6, repeat: Infinity, ease: 'easeInOut' }
          }
          className="relative h-40 w-40 flex items-center justify-center"
        >
          {/* Ambient golden bloom on unlock */}
          <motion.div
            animate={isUnlocked ? { scale: 1.55, opacity: 0.85 } : { scale: 0.95, opacity: 0.28 }}
            transition={{ duration: 0.65 }}
            className="absolute inset-2 rounded-full bg-gradient-to-tr from-[#F472B6]/45 via-[#D4A359]/35 to-[#FBCFE8]/50 blur-xl pointer-events-none"
          />

          {/* Progressive champagne-gold ring */}
          <svg
            viewBox="0 0 160 160"
            className="absolute inset-0 h-full w-full -rotate-90 pointer-events-none"
          >
            <circle
              cx="80"
              cy="80"
              r="74"
              fill="none"
              stroke="rgba(190, 24, 93, 0.14)"
              strokeWidth="2.5"
            />
            <motion.circle
              cx="80"
              cy="80"
              r="74"
              fill="none"
              stroke={isError ? '#E11D48' : isUnlocked ? '#D4A359' : '#BE185D'}
              strokeWidth="3.5"
              strokeLinecap="round"
              strokeDasharray={ringCircumference}
              animate={{ strokeDashoffset: ringCircumference * (1 - progressRatio) }}
              transition={{ type: 'spring', stiffness: 220, damping: 24 }}
            />
          </svg>

          {/* HD Photorealistic Padlock Image */}
          <div className="relative h-[136px] w-[136px] rounded-full overflow-hidden border-2 border-white/85 shadow-[0_18px_36px_rgba(190,24,93,0.22)] bg-[#FDE7F0]">
            <img
              src={HD_ART.padlock}
              alt="Rose gold crystal heart padlock with antique key"
              referrerPolicy="no-referrer"
              className="h-full w-full object-cover scale-105"
            />
            {/* Soft metallic sheen sweep */}
            <motion.div
              animate={{ x: ['-130%', '180%'] }}
              transition={{ duration: 3.4, repeat: Infinity, repeatDelay: 2.2, ease: 'easeInOut' }}
              className="absolute inset-y-0 w-1/2 -skew-x-12 bg-gradient-to-r from-transparent via-white/45 to-transparent pointer-events-none"
            />
          </div>
        </motion.div>

        <h1 className="mt-4 font-display text-3xl sm:text-4xl font-semibold text-[#3B1228] tracking-tight text-balance">
          {isUnlocked ? 'Unlocked with Love' : 'Enter Passcode'}
        </h1>
        <p
          className={`mt-1.5 text-sm sm:text-base transition-colors ${
            isError ? 'text-[#E11D48] font-medium' : 'text-[#7A4B63]'
          }`}
        >
          {isError
            ? 'Not quite right — try our special anniversary date'
            : showHint
              ? passcodeHint
              : 'For Geeta, from Aayush — enter our date to unlock'}
        </p>

        {/* 4 Passcode Digit Slots */}
        <motion.div
          animate={isError ? { x: [-10, 10, -7, 7, 0] } : { x: 0 }}
          transition={{ duration: 0.4 }}
          className="mt-5 flex items-center gap-3.5"
        >
          {[0, 1, 2, 3].map((slot) => {
            const char = entered[slot];
            const filled = Boolean(char);
            return (
              <motion.div
                key={slot}
                animate={{ scale: filled ? 1.07 : 1 }}
                transition={{ type: 'spring', stiffness: 420, damping: 22 }}
                className={`h-14 w-14 rounded-2xl border backdrop-blur-md flex items-center justify-center tabular-nums text-xl font-semibold transition-colors ${
                  isError
                    ? 'border-[#E11D48] bg-[#FFF1F2] text-[#E11D48]'
                    : filled
                      ? 'border-[#BE185D] bg-[#BE185D]/10 text-[#BE185D] shadow-[0_6px_16px_rgba(190,24,93,0.12)]'
                      : 'border-[#BE185D]/18 bg-white/80 text-[#3B1228]'
                }`}
              >
                {filled ? (
                  <motion.span
                    initial={{ scale: 0.45, opacity: 0 }}
                    animate={{ scale: 1, opacity: 1 }}
                    className="flex items-center justify-center"
                  >
                    {isUnlocked ? (
                      <Heart className="h-5 w-5 fill-[#D4A359] text-[#D4A359]" />
                    ) : (
                      char
                    )}
                  </motion.span>
                ) : (
                  <span className="h-1.5 w-1.5 rounded-full bg-[#BE185D]/20" />
                )}
              </motion.div>
            );
          })}
        </motion.div>
      </div>

      {/* Tactile 3x4 Circular Keypad */}
      <div className="my-5 flex flex-col items-center gap-3">
        {rows.map((row, rowIdx) => (
          <div key={rowIdx} className="flex items-center gap-4 sm:gap-5">
            {row.map((digit) => (
              <motion.button
                key={digit}
                type="button"
                whileHover={{ y: -2 }}
                whileTap={{ scale: 0.9 }}
                onClick={() => pushDigit(digit)}
                className="h-16 w-16 rounded-full bg-white/88 backdrop-blur-md border border-[#BE185D]/15 shadow-[0_8px_20px_rgba(190,24,93,0.09)] text-2xl font-medium tabular-nums text-[#3B1228] hover:bg-white hover:border-[#BE185D]/35 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#BE185D] transition-colors cursor-pointer"
              >
                {digit}
              </motion.button>
            ))}
          </div>
        ))}

        <div className="flex items-center gap-4 sm:gap-5">
          <button
            type="button"
            onClick={() => setShowHint((v) => !v)}
            className="h-16 w-16 rounded-full flex items-center justify-center text-sm font-medium text-[#7A4B63] hover:text-[#BE185D] hover:bg-white/60 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#BE185D] transition-colors cursor-pointer"
          >
            Hint
          </button>

          <motion.button
            type="button"
            whileHover={{ y: -2 }}
            whileTap={{ scale: 0.9 }}
            onClick={() => pushDigit('0')}
            className="h-16 w-16 rounded-full bg-white/88 backdrop-blur-md border border-[#BE185D]/15 shadow-[0_8px_20px_rgba(190,24,93,0.09)] text-2xl font-medium tabular-nums text-[#3B1228] hover:bg-white hover:border-[#BE185D]/35 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#BE185D] transition-colors cursor-pointer"
          >
            0
          </motion.button>

          <motion.button
            type="button"
            whileHover={{ y: -2 }}
            whileTap={{ scale: 0.9 }}
            onClick={popDigit}
            aria-label="Delete last digit"
            className="h-16 w-16 rounded-full bg-white/88 backdrop-blur-md border border-[#BE185D]/15 shadow-[0_8px_20px_rgba(190,24,93,0.09)] flex items-center justify-center text-[#3B1228] hover:bg-white hover:border-[#BE185D]/35 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#BE185D] transition-colors cursor-pointer"
          >
            <Delete className="h-5 w-5" />
          </motion.button>
        </div>
      </div>

      <button
        type="button"
        onClick={onOpenPersonalize}
        className="min-h-[44px] px-4 text-xs sm:text-sm font-medium text-[#7A4B63] hover:text-[#BE185D] underline decoration-[#BE185D]/30 underline-offset-4 transition-colors cursor-pointer"
      >
        Personalize name, code &amp; letter
      </button>
    </div>
  );
}
