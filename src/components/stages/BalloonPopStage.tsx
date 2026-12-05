import { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { musicBox } from '../../utils/audioEngine';

interface BalloonPopStageProps {
  words: [string, string, string, string];
  onPopBurst: (x: number, y: number, color: string) => void;
  onContinue: () => void;
}

const BALLOONS = [
  {
    top: '#FCE7F3',
    mid: '#F472B6',
    deep: '#BE185D',
    glow: 'rgba(244, 114, 182, 0.35)',
    delay: 0,
  },
  {
    top: '#FEF3C7',
    mid: '#E7B975',
    deep: '#B07D36',
    glow: 'rgba(212, 163, 89, 0.35)',
    delay: 0.35,
  },
  {
    top: '#FFE4E6',
    mid: '#FB7185',
    deep: '#BE123C',
    glow: 'rgba(251, 113, 133, 0.35)',
    delay: 0.6,
  },
  {
    top: '#F3E8FF',
    mid: '#C084FC',
    deep: '#7E22CE',
    glow: 'rgba(192, 132, 252, 0.32)',
    delay: 0.2,
  },
];

export function BalloonPopStage({ words, onPopBurst, onContinue }: BalloonPopStageProps) {
  const [popped, setPopped] = useState<number[]>([]);
  const [shockwave, setShockwave] = useState<number | null>(null);
  const allPopped = popped.length === 4;

  const handlePop = (idx: number, e: React.MouseEvent<HTMLButtonElement>) => {
    if (popped.includes(idx)) return;
    const rect = e.currentTarget.getBoundingClientRect();
    const nx = (rect.left + rect.width / 2) / Math.max(window.innerWidth, 1);
    const ny = (rect.top + rect.height * 0.4) / Math.max(window.innerHeight, 1);

    musicBox.playBalloonPop();
    onPopBurst(nx, ny, BALLOONS[idx].mid);
    setShockwave(idx);
    setPopped((prev) => [...prev, idx]);
  };

  return (
    <div className="flex flex-col items-center justify-between w-full max-w-xl mx-auto min-h-[calc(100dvh-68px)] px-6 py-5">
      <div className="text-center">
        <h2 className="font-display text-3xl sm:text-4xl font-semibold text-[#BE185D] text-balance">
          {allPopped ? 'Every word belongs to you' : 'Pop the floating balloons'}
        </h2>
        <p className="mt-2 text-sm sm:text-base text-[#7A4B63]">
          {allPopped
            ? 'Our favorite promise, revealed one heart at a time'
            : 'Tap each pearl balloon to uncover a hidden promise'}
        </p>
      </div>

      <div className="w-full flex-1 flex items-center justify-center my-4">
        <AnimatePresence mode="wait">
          {allPopped ? (
            <motion.div
              key="merged-phrase"
              initial={{ opacity: 0, scale: 0.84 }}
              animate={{ opacity: 1, scale: 1 }}
              transition={{ type: 'spring', stiffness: 190, damping: 18 }}
              className="text-center px-6 py-10 rounded-[32px] bg-[#FFFDF9]/85 backdrop-blur-md border border-[#D4A359]/35 shadow-[0_24px_56px_rgba(190,24,93,0.14)]"
            >
              <p className="font-display italic text-4xl sm:text-5xl font-semibold text-[#BE185D] leading-snug text-balance">
                {words.join(' ')}
              </p>
              <motion.svg
                viewBox="0 0 220 30"
                className="mx-auto mt-5 w-52 h-7"
                initial={{ opacity: 0 }}
                animate={{ opacity: 1 }}
                transition={{ delay: 0.2 }}
              >
                <motion.path
                  d="M14 16 Q110 3 206 16"
                  fill="none"
                  stroke="#D4A359"
                  strokeWidth="2.4"
                  strokeLinecap="round"
                  initial={{ pathLength: 0 }}
                  animate={{ pathLength: 1 }}
                  transition={{ duration: 0.9, ease: 'easeOut' }}
                />
              </motion.svg>
              <p className="mt-4 text-base text-[#7A4B63]">
                Every day beside you feels like coming home.
              </p>
            </motion.div>
          ) : (
            <motion.div
              key="balloon-grid"
              exit={{ opacity: 0, scale: 0.94 }}
              className="grid grid-cols-2 gap-x-8 gap-y-6 sm:gap-x-16 sm:gap-y-8 place-items-center"
            >
              {BALLOONS.map((balloon, idx) => {
                const isPopped = popped.includes(idx);
                return (
                  <div
                    key={idx}
                    className="relative h-48 w-36 sm:h-52 sm:w-40 flex items-center justify-center"
                  >
                    {shockwave === idx && (
                      <motion.div
                        initial={{ scale: 0.4, opacity: 0.8 }}
                        animate={{ scale: 1.9, opacity: 0 }}
                        transition={{ duration: 0.5, ease: 'easeOut' }}
                        className="absolute h-24 w-24 rounded-full border-2 border-[#D4A359]/60 pointer-events-none"
                      />
                    )}
                    <AnimatePresence mode="wait">
                      {isPopped ? (
                        <motion.span
                          key="word"
                          initial={{ scale: 0.4, opacity: 0, y: 10 }}
                          animate={{ scale: 1, opacity: 1, y: 0 }}
                          transition={{ type: 'spring', stiffness: 300, damping: 16 }}
                          className="font-display italic text-3xl sm:text-4xl font-semibold text-[#BE185D] text-center drop-shadow-[0_4px_12px_rgba(190,24,93,0.18)]"
                        >
                          {words[idx]}
                        </motion.span>
                      ) : (
                        <motion.button
                          key="balloon"
                          type="button"
                          aria-label={`Pop balloon ${idx + 1}`}
                          onClick={(e) => handlePop(idx, e)}
                          animate={{
                            y: [-10, 8, -10],
                            rotate: [-3, 3, -3],
                          }}
                          transition={{
                            duration: 3.1 + idx * 0.25,
                            delay: balloon.delay,
                            repeat: Infinity,
                            ease: 'easeInOut',
                          }}
                          whileHover={{ scale: 1.08 }}
                          whileTap={{ scale: 0.85 }}
                          exit={{ scale: 1.5, opacity: 0, transition: { duration: 0.16 } }}
                          className="h-full w-full flex items-center justify-center focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#BE185D] rounded-3xl cursor-pointer"
                        >
                          <svg
                            viewBox="0 0 130 190"
                            className="h-full w-full overflow-visible"
                            style={{ filter: `drop-shadow(0 18px 24px ${balloon.glow})` }}
                          >
                            <defs>
                              <radialGradient id={`hdBalloon-${idx}`} cx="34%" cy="28%" r="72%">
                                <stop offset="0%" stopColor="#FFFFFF" stopOpacity="0.95" />
                                <stop offset="28%" stopColor={balloon.top} />
                                <stop offset="72%" stopColor={balloon.mid} />
                                <stop offset="100%" stopColor={balloon.deep} />
                              </radialGradient>
                              <linearGradient id={`rimLight-${idx}`} x1="0%" y1="0%" x2="100%" y2="100%">
                                <stop offset="0%" stopColor="#FFFFFF" stopOpacity="0.85" />
                                <stop offset="100%" stopColor="#FFFFFF" stopOpacity="0.08" />
                              </linearGradient>
                            </defs>
                            {/* Silk curling string */}
                            <path
                              d="M65 122 C48 144 82 160 61 186"
                              fill="none"
                              stroke="#D4A359"
                              strokeOpacity="0.7"
                              strokeWidth="2.2"
                              strokeLinecap="round"
                            />
                            {/* Pearlescent 3D balloon */}
                            <ellipse
                              cx="65"
                              cy="60"
                              rx="48"
                              ry="56"
                              fill={`url(#hdBalloon-${idx})`}
                              stroke={`url(#rimLight-${idx})`}
                              strokeWidth="1.5"
                            />
                            {/* Specular studio window reflection */}
                            <ellipse
                              cx="46"
                              cy="37"
                              rx="10"
                              ry="18"
                              transform="rotate(-24 46 37)"
                              fill="rgba(255,255,255,0.68)"
                            />
                            <circle cx="38" cy="59" r="4" fill="rgba(255,255,255,0.5)" />
                            {/* Bottom ambient bounce */}
                            <path
                              d="M44 98 Q65 112 86 98"
                              fill="none"
                              stroke="rgba(255,255,255,0.38)"
                              strokeWidth="3"
                              strokeLinecap="round"
                            />
                            {/* Knot */}
                            <polygon points="57,122 73,122 65,114" fill={balloon.deep} />
                          </svg>
                        </motion.button>
                      )}
                    </AnimatePresence>
                  </div>
                );
              })}
            </motion.div>
          )}
        </AnimatePresence>
      </div>

      <div className="w-full max-w-md pb-4 min-h-[60px] flex items-center justify-center">
        {allPopped ? (
          <motion.button
            type="button"
            initial={{ opacity: 0, y: 12 }}
            animate={{ opacity: 1, y: 0 }}
            whileHover={{ y: -2 }}
            whileTap={{ scale: 0.97 }}
            onClick={onContinue}
            className="w-full min-h-[54px] rounded-2xl bg-gradient-to-r from-[#BE185D] to-[#DB2777] px-6 py-3 text-base font-semibold text-white shadow-[0_12px_28px_rgba(190,24,93,0.3)] hover:from-[#9D174D] hover:to-[#BE185D] transition-all cursor-pointer"
          >
            Continue
          </motion.button>
        ) : (
          <p className="text-sm text-[#7A4B63]">Tap every balloon to reveal the promise</p>
        )}
      </div>
    </div>
  );
}
