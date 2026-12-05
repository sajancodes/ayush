import { useState } from 'react';
import { motion } from 'framer-motion';
import { HD_ART } from '../../utils/hdImages';

interface GreetingStageProps {
  recipientName: string;
  onContinue: () => void;
}

const DODGE_POSITIONS = [
  { x: 0, y: 0 },
  { x: 34, y: -38 },
  { x: -42, y: -22 },
  { x: 18, y: 18 },
];

const DODGE_LABELS = ['Not yet', 'Pretty please?', "You'll love it!", 'Okay, yes!'];

export function GreetingStage({ recipientName, onContinue }: GreetingStageProps) {
  const [dodgeCount, setDodgeCount] = useState(0);
  const [tilt, setTilt] = useState({ rx: 0, ry: 0 });

  const handleSecondary = () => {
    if (dodgeCount >= DODGE_LABELS.length - 1) {
      onContinue();
    } else {
      setDodgeCount((c) => c + 1);
    }
  };

  const handlePointerMove = (e: React.PointerEvent<HTMLDivElement>) => {
    const rect = e.currentTarget.getBoundingClientRect();
    const px = (e.clientX - rect.left) / rect.width - 0.5;
    const py = (e.clientY - rect.top) / rect.height - 0.5;
    setTilt({ rx: -py * 10, ry: px * 10 });
  };

  return (
    <div className="flex flex-col items-center justify-between w-full max-w-xl mx-auto min-h-[calc(100dvh-68px)] px-6 py-5">
      <div className="flex flex-col items-center text-center mt-1">
        <motion.p
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.55 }}
          className="font-display italic text-lg sm:text-xl text-[#BE185D]"
        >
          Celebrating another beautiful year of us
        </motion.p>
        <motion.h1
          initial={{ opacity: 0, y: 16 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.65, delay: 0.1 }}
          className="mt-2 font-display text-4xl sm:text-5xl font-semibold text-[#3B1228] leading-tight text-balance"
        >
          Happy Anniversary,{' '}
          <span className="italic text-[#BE185D]">{recipientName}</span>
        </motion.h1>
      </div>

      {/* HD Photorealistic Anniversary Champagne & Blush Roses Showcase with 3D Parallax */}
      <motion.div
        initial={{ opacity: 0, scale: 0.92, y: 16 }}
        animate={{ opacity: 1, scale: 1, y: 0 }}
        transition={{ type: 'spring', stiffness: 190, damping: 20, delay: 0.18 }}
        onPointerMove={handlePointerMove}
        onPointerLeave={() => setTilt({ rx: 0, ry: 0 })}
        style={{ perspective: 900 }}
        className="w-full max-w-md my-6"
      >
        <motion.div
          animate={{ rotateX: tilt.rx, rotateY: tilt.ry }}
          transition={{ type: 'spring', stiffness: 220, damping: 22 }}
          className="relative rounded-[28px] p-2.5 bg-[#FFFDF9]/92 border border-[#D4A359]/35 shadow-[0_26px_60px_rgba(190,24,93,0.18)] overflow-hidden"
        >
          <div className="relative aspect-[4/3] w-full rounded-[20px] overflow-hidden bg-[#FCE7F3]">
            <motion.img
              src={HD_ART.anniversaryHero}
              alt="Champagne flutes and blush garden roses glowing in golden hour bokeh light"
              referrerPolicy="no-referrer"
              animate={{ scale: [1.02, 1.07, 1.02] }}
              transition={{ duration: 11, repeat: Infinity, ease: 'easeInOut' }}
              className="h-full w-full object-cover"
            />
            {/* Soft golden-hour warm veil & shimmering bokeh sweep */}
            <div className="absolute inset-0 bg-gradient-to-t from-[#3B1228]/35 via-transparent to-transparent pointer-events-none" />
            <motion.div
              animate={{ x: ['-120%', '160%'] }}
              transition={{ duration: 4.5, repeat: Infinity, repeatDelay: 3, ease: 'easeInOut' }}
              className="absolute inset-y-0 w-1/3 -skew-x-12 bg-gradient-to-r from-transparent via-white/30 to-transparent pointer-events-none"
            />
            <p className="absolute bottom-3.5 inset-x-4 text-center font-display italic text-lg sm:text-xl text-white drop-shadow-[0_2px_10px_rgba(59,18,40,0.6)]">
              Here&apos;s to every memory we&apos;ve made &amp; all that&apos;s yet to come
            </p>
          </div>
        </motion.div>
      </motion.div>

      <div className="w-full max-w-md flex flex-col items-center gap-4 pb-4">
        <p className="font-display italic text-xl sm:text-2xl text-[#3B1228] text-center">
          Are you ready for our anniversary surprise?
        </p>

        <div className="w-full flex items-center gap-3.5">
          <motion.button
            type="button"
            whileHover={{ y: -2 }}
            whileTap={{ scale: 0.97 }}
            onClick={onContinue}
            className="flex-[1.35] min-h-[54px] rounded-2xl bg-gradient-to-r from-[#BE185D] to-[#DB2777] px-6 py-3 text-base font-semibold text-white shadow-[0_12px_28px_rgba(190,24,93,0.3)] hover:from-[#9D174D] hover:to-[#BE185D] focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#BE185D] focus-visible:ring-offset-2 transition-all cursor-pointer"
          >
            Yes, show me!
          </motion.button>

          <motion.button
            type="button"
            animate={DODGE_POSITIONS[dodgeCount]}
            transition={{ type: 'spring', stiffness: 320, damping: 18 }}
            whileTap={{ scale: 0.95 }}
            onClick={handleSecondary}
            className="flex-1 min-h-[54px] rounded-2xl border border-[#BE185D]/35 bg-white/85 backdrop-blur-sm px-4 py-3 text-base font-semibold text-[#BE185D] hover:bg-white focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#BE185D] transition-colors cursor-pointer whitespace-nowrap"
          >
            {DODGE_LABELS[dodgeCount]}
          </motion.button>
        </div>
      </div>
    </div>
  );
}
