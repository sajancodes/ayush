import { useState, useEffect, useRef, useCallback } from 'react';
import { motion } from 'framer-motion';
import { Mic, Wind } from 'lucide-react';
import { musicBox } from '../../utils/audioEngine';
import { HD_ART } from '../../utils/hdImages';

interface CandleBlowStageProps {
  recipientName: string;
  onExtinguished: () => void;
  onContinue: () => void;
}

export function CandleBlowStage({
  recipientName,
  onExtinguished,
  onContinue,
}: CandleBlowStageProps) {
  const [isListeningMic, setIsListeningMic] = useState(false);
  const [micDenied, setMicDenied] = useState(false);
  const [isHolding, setIsHolding] = useState(false);
  const [breathLevel, setBreathLevel] = useState(0);
  const [blowProgress, setBlowProgress] = useState(0);
  const [extinguished, setExtinguished] = useState(false);

  const streamRef = useRef<MediaStream | null>(null);
  const audioCtxRef = useRef<AudioContext | null>(null);
  const rafRef = useRef<number | null>(null);
  const extinguishedRef = useRef(false);
  const blowProgressRef = useRef(0);
  const onExtinguishedRef = useRef(onExtinguished);
  onExtinguishedRef.current = onExtinguished;

  const stopMic = useCallback(() => {
    if (rafRef.current !== null) {
      window.cancelAnimationFrame(rafRef.current);
      rafRef.current = null;
    }
    if (streamRef.current) {
      streamRef.current.getTracks().forEach((t) => t.stop());
      streamRef.current = null;
    }
    if (audioCtxRef.current) {
      void audioCtxRef.current.close();
      audioCtxRef.current = null;
    }
    setIsListeningMic(false);
  }, []);

  const triggerExtinguish = useCallback(() => {
    if (extinguishedRef.current) return;
    extinguishedRef.current = true;
    blowProgressRef.current = 1;
    stopMic();
    setIsHolding(false);
    setBreathLevel(0);
    setBlowProgress(1);
    setExtinguished(true);
    musicBox.playWishShimmer();
    onExtinguishedRef.current();
  }, [stopMic]);

  const advanceBlowProgress = useCallback(
    (delta: number) => {
      if (extinguishedRef.current) return;
      const next = Math.min(1, blowProgressRef.current + delta);
      blowProgressRef.current = next;
      setBlowProgress(next);
      if (next >= 1) {
        triggerExtinguish();
      }
    },
    [triggerExtinguish]
  );

  useEffect(() => {
    return () => stopMic();
  }, [stopMic]);

  const toggleMic = async () => {
    if (extinguished) return;
    if (isListeningMic) {
      stopMic();
      setBreathLevel(0);
      return;
    }

    try {
      const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
      const AudioCtx =
        window.AudioContext ||
        (window as unknown as { webkitAudioContext: typeof AudioContext }).webkitAudioContext;
      const ctx = new AudioCtx();
      const source = ctx.createMediaStreamSource(stream);
      const analyser = ctx.createAnalyser();
      analyser.fftSize = 512;
      source.connect(analyser);

      streamRef.current = stream;
      audioCtxRef.current = ctx;
      setMicDenied(false);
      setIsListeningMic(true);

      const data = new Uint8Array(analyser.fftSize);
      const tick = () => {
        if (extinguishedRef.current) return;
        analyser.getByteTimeDomainData(data);
        let sum = 0;
        for (let i = 0; i < data.length; i++) {
          const v = (data[i] - 128) / 128;
          sum += v * v;
        }
        const rms = Math.sqrt(sum / data.length);
        const level = Math.max(0, Math.min(1, (rms - 0.025) / 0.14));
        setBreathLevel(level);

        if (level > 0.22) {
          advanceBlowProgress(level * 0.045);
        }
        if (!extinguishedRef.current) {
          rafRef.current = window.requestAnimationFrame(tick);
        }
      };
      rafRef.current = window.requestAnimationFrame(tick);
    } catch {
      setMicDenied(true);
      stopMic();
    }
  };

  useEffect(() => {
    if (!isHolding || extinguished) return;
    setBreathLevel(0.85);
    const interval = window.setInterval(() => {
      advanceBlowProgress(0.065);
    }, 50);
    return () => {
      window.clearInterval(interval);
      if (!isListeningMic) setBreathLevel(0);
    };
  }, [isHolding, extinguished, isListeningMic, advanceBlowProgress]);

  const flameTilt = breathLevel * 32;
  const flameScale = Math.max(0.42, 1 - blowProgress * 0.48);

  return (
    <div className="flex flex-col items-center justify-between w-full max-w-lg mx-auto min-h-[calc(100dvh-68px)] px-6 py-5">
      <div className="text-center">
        <h2
          className={`font-display text-3xl sm:text-4xl font-semibold transition-colors duration-700 text-balance ${
            extinguished ? 'text-[#FFF4FA]' : 'text-[#BE185D]'
          }`}
        >
          {extinguished
            ? `Make an Anniversary Wish, ${recipientName}`
            : `Blow the Candle, ${recipientName}`}
        </h2>
        <p
          className={`mt-2 text-sm sm:text-base transition-colors duration-700 ${
            extinguished ? 'text-[#FBCFE8]' : 'text-[#7A4B63]'
          }`}
        >
          {extinguished
            ? 'Close your eyes & wish for all our years ahead'
            : micDenied
              ? 'Microphone unavailable — press and hold below to blow out the candle'
              : 'Blow softly into your mic, or press and hold below'}
        </p>
      </div>

      {/* HD Photorealistic Artisanal Anniversary Cake + Live Flickering Candle Composite */}
      <div className="relative my-4 w-72 h-72 sm:w-80 sm:h-80">
        <div
          className={`relative h-full w-full rounded-[32px] overflow-hidden border transition-all duration-1000 shadow-[0_24px_60px_rgba(59,18,40,0.2)] ${
            extinguished ? 'border-[#F9A8D4]/30 brightness-75' : 'border-white/80'
          }`}
        >
          <img
            src={HD_ART.anniversaryCake}
            alt="Luxury ivory buttercream anniversary cake adorned with strawberries, blush rose petals, and edible gold leaf"
            referrerPolicy="no-referrer"
            className="h-full w-full object-cover object-center"
          />

          {/* Warm candlelight wash cast across the buttercream cake */}
          {!extinguished && (
            <motion.div
              animate={{ opacity: [0.32, 0.5, 0.36] }}
              transition={{ duration: 0.4, repeat: Infinity, ease: 'easeInOut' }}
              className="absolute inset-0 pointer-events-none"
              style={{
                background:
                  'radial-gradient(circle at 50% 22%, rgba(251,191,36,0.42) 0%, rgba(245,158,11,0.14) 38%, rgba(0,0,0,0) 70%)',
              }}
            />
          )}

          {/* Tapered Champagne-Gold Candle + Living Reactive Flame / Smoke Overlay */}
          <svg
            viewBox="0 0 260 260"
            className="absolute inset-0 h-full w-full pointer-events-none overflow-visible"
          >
            <defs>
              <radialGradient id="hdFlameGlow" cx="50%" cy="50%" r="50%">
                <stop offset="0%" stopColor="#FEF08A" stopOpacity="0.92" />
                <stop offset="45%" stopColor="#F59E0B" stopOpacity="0.38" />
                <stop offset="100%" stopColor="#F59E0B" stopOpacity="0" />
              </radialGradient>
              <linearGradient id="taperCandle" x1="0%" y1="0%" x2="100%" y2="0%">
                <stop offset="0%" stopColor="#F6E3B4" />
                <stop offset="50%" stopColor="#FFFDF9" />
                <stop offset="100%" stopColor="#D4A359" />
              </linearGradient>
            </defs>

            {/* Slender Gold Taper Candle planted atop the frosting */}
            <rect x="125" y="48" width="10" height="44" rx="4" fill="url(#taperCandle)" />
            <line x1="125" y1="59" x2="135" y2="55" stroke="#D4A359" strokeOpacity="0.55" strokeWidth="1.5" />
            <line x1="125" y1="71" x2="135" y2="67" stroke="#D4A359" strokeOpacity="0.55" strokeWidth="1.5" />
            <line x1="125" y1="83" x2="135" y2="79" stroke="#D4A359" strokeOpacity="0.55" strokeWidth="1.5" />
            <line x1="130" y1="40" x2="130" y2="49" stroke="#3B1228" strokeWidth="2.2" strokeLinecap="round" />

            {!extinguished ? (
              <motion.g
                animate={{
                  rotate: [flameTilt - 3, flameTilt + 4, flameTilt - 2],
                  scale: flameScale,
                }}
                transition={{ duration: 0.22, repeat: Infinity, ease: 'easeInOut' }}
                style={{ transformOrigin: '130px 41px' }}
              >
                <circle cx="130" cy="24" r="48" fill="url(#hdFlameGlow)" />
                <path d="M130 2 Q144 24 130 41 Q116 24 130 2 Z" fill="#F59E0B" />
                <path d="M130 14 Q138 28 130 40 Q122 28 130 14 Z" fill="#FEF08A" />
                <ellipse cx="130" cy="36" rx="3.2" ry="4.5" fill="#60A5FA" fillOpacity="0.85" />
              </motion.g>
            ) : (
              <motion.g initial={{ opacity: 0 }} animate={{ opacity: 1 }}>
                <motion.path
                  d="M130 40 C116 24 146 12 126 -14"
                  fill="none"
                  stroke="#FFF4FA"
                  strokeWidth="3.5"
                  strokeLinecap="round"
                  initial={{ pathLength: 0, opacity: 0.78 }}
                  animate={{ pathLength: 1, opacity: [0.68, 0.28, 0], y: -20 }}
                  transition={{ duration: 2.5, repeat: Infinity, ease: 'easeOut' }}
                />
              </motion.g>
            )}
          </svg>
        </div>
      </div>

      {/* Controls */}
      <div className="w-full max-w-md pb-4 flex flex-col items-center gap-3">
        {!extinguished ? (
          <>
            {blowProgress > 0.02 && (
              <div className="w-3/4 h-2 rounded-full bg-[#BE185D]/15 overflow-hidden">
                <div
                  className="h-full bg-gradient-to-r from-[#D4A359] to-[#BE185D] transition-all duration-100"
                  style={{ width: `${Math.round(blowProgress * 100)}%` }}
                />
              </div>
            )}

            <motion.button
              type="button"
              whileHover={{ y: -2 }}
              whileTap={{ scale: 0.97 }}
              onClick={() => void toggleMic()}
              className="w-full min-h-[54px] rounded-2xl bg-gradient-to-r from-[#BE185D] to-[#DB2777] px-6 py-3 text-base font-semibold text-white shadow-[0_12px_28px_rgba(190,24,93,0.3)] hover:from-[#9D174D] hover:to-[#BE185D] flex items-center justify-center gap-2.5 transition-all cursor-pointer"
            >
              <Mic className="h-5 w-5" />
              <span>{isListeningMic ? 'Listening — blow now!' : 'Blow into the mic'}</span>
            </motion.button>

            <button
              type="button"
              onPointerDown={() => setIsHolding(true)}
              onPointerUp={() => setIsHolding(false)}
              onPointerLeave={() => setIsHolding(false)}
              onPointerCancel={() => setIsHolding(false)}
              className="w-full min-h-[50px] rounded-2xl border border-[#BE185D]/25 bg-white/85 backdrop-blur-sm px-6 py-2.5 text-sm font-semibold text-[#BE185D] hover:bg-white select-none touch-none transition-colors cursor-pointer"
            >
              {isHolding ? 'Keep holding to blow...' : 'Or press & hold to blow'}
            </button>
          </>
        ) : (
          <motion.div
            initial={{ opacity: 0, y: 14 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.35, duration: 0.6 }}
            className="w-full flex flex-col items-center gap-4 text-center"
          >
            <p className="font-display italic text-xl sm:text-2xl text-[#FFF4FA]">
              May every tomorrow be even sweeter than today.
            </p>
            <motion.button
              type="button"
              whileHover={{ y: -2 }}
              whileTap={{ scale: 0.97 }}
              onClick={onContinue}
              className="w-full min-h-[54px] rounded-2xl border border-[#F9A8D4]/70 bg-[#FFF4FA]/15 backdrop-blur-md px-6 py-3 text-base font-semibold text-[#FFF4FA] hover:bg-[#FFF4FA]/25 flex items-center justify-center gap-2 transition-colors cursor-pointer"
            >
              <Wind className="h-5 w-5" />
              <span>Continue to your roses</span>
            </motion.button>
          </motion.div>
        )}
      </div>
    </div>
  );
}
