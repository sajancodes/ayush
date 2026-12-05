import { useState, useCallback } from 'react';
import { AnimatePresence, motion } from 'framer-motion';
import { ArrowLeft, Volume2, VolumeX } from 'lucide-react';
import { AmbientDreamscape } from './components/AmbientDreamscape';
import { PersonalizeDrawer } from './components/PersonalizeDrawer';
import { PasscodeStage } from './components/stages/PasscodeStage';
import { GreetingStage } from './components/stages/GreetingStage';
import { BalloonPopStage } from './components/stages/BalloonPopStage';
import { CandleBlowStage } from './components/stages/CandleBlowStage';
import { RoseBouquetStage } from './components/stages/RoseBouquetStage';
import { PolaroidDeckStage } from './components/stages/PolaroidDeckStage';
import { EnvelopeLetterStage } from './components/stages/EnvelopeLetterStage';
import { GiftFinaleStage } from './components/stages/GiftFinaleStage';
import { useSurpriseConfig } from './hooks/useSurpriseConfig';
import { BurstEvent, SkyMood } from './types/surprise';
import { musicBox } from './utils/audioEngine';

const TOTAL_STAGES = 8;

export default function App() {
  const { config, saveConfig, resetConfig } = useSurpriseConfig();
  const [stageIndex, setStageIndex] = useState(0);
  const [direction, setDirection] = useState(1);
  const [skyMood, setSkyMood] = useState<SkyMood>('pastel');
  const [soundEnabled, setSoundEnabled] = useState(true);
  const [personalizeOpen, setPersonalizeOpen] = useState(false);
  const [latestBurst, setLatestBurst] = useState<BurstEvent | null>(null);

  const triggerBurst = useCallback(
    (x = 0.5, y = 0.45, count = 48, palette?: string[]) => {
      setLatestBurst({ id: Date.now() + Math.random(), x, y, count, palette });
    },
    []
  );

  const navigateTo = useCallback((nextIndex: number) => {
    setStageIndex((prev) => {
      const clamped = Math.max(0, Math.min(TOTAL_STAGES - 1, nextIndex));
      setDirection(clamped >= prev ? 1 : -1);
      setSkyMood(clamped === 7 ? 'celebration' : 'pastel');
      return clamped;
    });
  }, []);

  const handleToggleSound = () => {
    setSoundEnabled((prev) => {
      const next = !prev;
      musicBox.setEnabled(next);
      if (next && stageIndex > 0) {
        musicBox.startMelody();
      }
      return next;
    });
  };

  const handleReplay = () => {
    setDirection(-1);
    setSkyMood('pastel');
    setStageIndex(0);
  };

  const isTwilight = skyMood === 'twilight';

  return (
    <div className="relative min-h-[100dvh] w-full overflow-x-hidden flex flex-col">
      <AmbientDreamscape skyMood={skyMood} latestBurst={latestBurst} />

      {/* Minimal Top Bar — no 1/8 or 2/8 step numbers */}
      <header className="sticky top-0 z-30 h-14 w-full max-w-5xl mx-auto px-3 sm:px-6 flex items-center justify-between pointer-events-none">
        <div className="w-11 flex items-center justify-start pointer-events-auto">
          {stageIndex > 0 && (
            <button
              type="button"
              onClick={() => navigateTo(stageIndex - 1)}
              aria-label="Go back"
              className={`min-h-[44px] min-w-[44px] rounded-full flex items-center justify-center backdrop-blur-sm transition-colors cursor-pointer ${
                isTwilight
                  ? 'text-[#FFF4FA] bg-white/10 hover:bg-white/20'
                  : 'text-[#3B1228] bg-white/55 hover:bg-white/85'
              }`}
            >
              <ArrowLeft className="h-5 w-5" />
            </button>
          )}
        </div>

        <div className="w-11 flex items-center justify-end pointer-events-auto">
          <button
            type="button"
            onClick={handleToggleSound}
            aria-label={soundEnabled ? 'Mute sound' : 'Enable sound'}
            className={`min-h-[44px] min-w-[44px] rounded-full flex items-center justify-center backdrop-blur-sm transition-colors cursor-pointer ${
              isTwilight
                ? 'text-[#FFF4FA] bg-white/10 hover:bg-white/20'
                : 'text-[#3B1228] bg-white/55 hover:bg-white/85'
            }`}
          >
            {soundEnabled ? <Volume2 className="h-5 w-5" /> : <VolumeX className="h-5 w-5" />}
          </button>
        </div>
      </header>

      {/* Active Stage Viewport with Cinematic Cross-Scale Transitions */}
      <main className="relative z-10 flex-1 flex items-center justify-center w-full">
        <AnimatePresence mode="wait" custom={direction}>
          <motion.div
            key={stageIndex}
            custom={direction}
            initial={{ opacity: 0, x: direction * 26, scale: 0.985 }}
            animate={{ opacity: 1, x: 0, scale: 1 }}
            exit={{ opacity: 0, x: direction * -22, scale: 0.985 }}
            transition={{ duration: 0.4, ease: [0.16, 1, 0.3, 1] }}
            className="w-full"
          >
            {stageIndex === 0 && (
              <PasscodeStage
                expectedPasscode={config.passcode}
                passcodeHint={config.passcodeHint}
                onUnlocked={() => {
                  if (soundEnabled) musicBox.startMelody();
                  triggerBurst(0.5, 0.36, 62);
                  navigateTo(1);
                }}
                onOpenPersonalize={() => setPersonalizeOpen(true)}
              />
            )}

            {stageIndex === 1 && (
              <GreetingStage
                recipientName={config.recipientName}
                onContinue={() => {
                  triggerBurst(0.5, 0.48, 48);
                  navigateTo(2);
                }}
              />
            )}

            {stageIndex === 2 && (
              <BalloonPopStage
                words={config.balloonWords}
                onPopBurst={(x, y, color) =>
                  triggerBurst(x, y, 40, [color, '#BE185D', '#D4A359', '#FFFDF9'])
                }
                onContinue={() => navigateTo(3)}
              />
            )}

            {stageIndex === 3 && (
              <CandleBlowStage
                recipientName={config.recipientName}
                onExtinguished={() => {
                  setSkyMood('twilight');
                  triggerBurst(0.5, 0.4, 54, ['#FDE68A', '#F9A8D4', '#FFFDF9', '#D4A359']);
                }}
                onContinue={() => navigateTo(4)}
              />
            )}

            {stageIndex === 4 && (
              <RoseBouquetStage
                notes={config.bouquetNotes}
                onBloomBurst={() => triggerBurst(0.5, 0.48, 52)}
                onNoteBurst={(x, y) => triggerBurst(x, y, 22)}
                onContinue={() => navigateTo(5)}
              />
            )}

            {stageIndex === 5 && (
              <PolaroidDeckStage
                photos={config.photos}
                onContinue={() => navigateTo(6)}
              />
            )}

            {stageIndex === 6 && (
              <EnvelopeLetterStage
                recipientName={config.recipientName}
                paragraphs={config.letterParagraphs}
                signoff={config.senderSignoff}
                onEnvelopeOpen={() => triggerBurst(0.5, 0.46, 42)}
                onContinue={() => navigateTo(7)}
              />
            )}

            {stageIndex === 7 && (
              <GiftFinaleStage
                recipientName={config.recipientName}
                photos={config.photos}
                onUnwrapBurst={() => {
                  setSkyMood('celebration');
                  triggerBurst(0.5, 0.42, 86);
                }}
                onReplay={handleReplay}
              />
            )}
          </motion.div>
        </AnimatePresence>
      </main>

      <PersonalizeDrawer
        open={personalizeOpen}
        config={config}
        onClose={() => setPersonalizeOpen(false)}
        onSave={saveConfig}
        onReset={resetConfig}
      />
    </div>
  );
}
