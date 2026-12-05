import { useState, useEffect } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { X, RotateCcw } from 'lucide-react';
import { SurpriseConfig } from '../types/surprise';

interface PersonalizeDrawerProps {
  open: boolean;
  config: SurpriseConfig;
  onClose: () => void;
  onSave: (next: Partial<SurpriseConfig>) => void;
  onReset: () => void;
}

export function PersonalizeDrawer({
  open,
  config,
  onClose,
  onSave,
  onReset,
}: PersonalizeDrawerProps) {
  const [recipientName, setRecipientName] = useState(config.recipientName);
  const [passcode, setPasscode] = useState(config.passcode);
  const [passcodeHint, setPasscodeHint] = useState(config.passcodeHint);
  const [letterText, setLetterText] = useState(config.letterParagraphs.join('\n\n'));
  const [senderSignoff, setSenderSignoff] = useState(config.senderSignoff);

  useEffect(() => {
    if (open) {
      setRecipientName(config.recipientName);
      setPasscode(config.passcode);
      setPasscodeHint(config.passcodeHint);
      setLetterText(config.letterParagraphs.join('\n\n'));
      setSenderSignoff(config.senderSignoff);
    }
  }, [open, config]);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!/^\d{4}$/.test(passcode)) return;
    const paragraphs = letterText
      .split(/\n\s*\n/)
      .map((p) => p.trim())
      .filter(Boolean);
    onSave({
      recipientName: recipientName.trim() || 'Geeta',
      passcode,
      passcodeHint: passcodeHint.trim() || 'Our special four-digit anniversary date',
      letterParagraphs: paragraphs.length > 0 ? paragraphs : config.letterParagraphs,
      senderSignoff: senderSignoff.trim() || 'Forever & always yours, Aayush',
    });
    onClose();
  };

  return (
    <AnimatePresence>
      {open && (
        <motion.div
          initial={{ opacity: 0 }}
          animate={{ opacity: 1 }}
          exit={{ opacity: 0 }}
          className="fixed inset-0 z-50 flex items-end sm:items-center justify-center bg-[#281226]/55 backdrop-blur-sm p-0 sm:p-6"
          onClick={onClose}
        >
          <motion.div
            initial={{ y: 48, opacity: 0 }}
            animate={{ y: 0, opacity: 1 }}
            exit={{ y: 48, opacity: 0 }}
            transition={{ type: 'spring', damping: 28, stiffness: 320 }}
            onClick={(e) => e.stopPropagation()}
            className="w-full sm:max-w-lg max-h-[88vh] overflow-y-auto rounded-t-3xl sm:rounded-3xl bg-[#FFFDF9] border border-[#BE185D]/15 shadow-2xl p-6 sm:p-7 text-[#3B1228]"
          >
            <div className="mx-auto mb-4 h-1.5 w-10 rounded-full bg-[#BE185D]/20 sm:hidden" />

            <div className="flex items-start justify-between gap-4">
              <div>
                <h2 className="font-display text-2xl font-semibold text-[#3B1228]">
                  Personalize Anniversary
                </h2>
                <p className="mt-1 text-sm text-[#7A4B63]">
                  Customize your partner&apos;s name, 4-digit passcode, or anniversary letter anytime.
                </p>
              </div>
              <button
                type="button"
                onClick={onClose}
                aria-label="Close personalize panel"
                className="min-h-[44px] min-w-[44px] flex items-center justify-center rounded-full text-[#7A4B63] hover:bg-[#BE185D]/10 transition-colors cursor-pointer"
              >
                <X className="h-5 w-5" />
              </button>
            </div>

            <form onSubmit={handleSubmit} className="mt-6 space-y-4">
              <div>
                <label className="block text-sm font-medium text-[#3B1228] mb-1.5">
                  Partner&apos;s Name
                </label>
                <input
                  type="text"
                  value={recipientName}
                  onChange={(e) => setRecipientName(e.target.value)}
                  placeholder="Geeta"
                  className="w-full rounded-xl border border-[#BE185D]/20 bg-white px-4 py-3 text-sm text-[#3B1228] focus:border-[#BE185D] focus:outline-none focus:ring-2 focus:ring-[#BE185D]/20"
                />
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium text-[#3B1228] mb-1.5">
                    4-Digit Passcode
                  </label>
                  <input
                    type="text"
                    inputMode="numeric"
                    maxLength={4}
                    value={passcode}
                    onChange={(e) => setPasscode(e.target.value.replace(/\D/g, '').slice(0, 4))}
                    className="w-full rounded-xl border border-[#BE185D]/20 bg-white px-4 py-3 text-sm tabular-nums tracking-widest text-[#3B1228] focus:border-[#BE185D] focus:outline-none focus:ring-2 focus:ring-[#BE185D]/20"
                  />
                </div>
                <div>
                  <label className="block text-sm font-medium text-[#3B1228] mb-1.5">
                    Passcode Hint
                  </label>
                  <input
                    type="text"
                    value={passcodeHint}
                    onChange={(e) => setPasscodeHint(e.target.value)}
                    className="w-full rounded-xl border border-[#BE185D]/20 bg-white px-4 py-3 text-sm text-[#3B1228] focus:border-[#BE185D] focus:outline-none focus:ring-2 focus:ring-[#BE185D]/20"
                  />
                </div>
              </div>

              <div>
                <label className="block text-sm font-medium text-[#3B1228] mb-1.5">
                  Anniversary Letter (separate paragraphs with a blank line)
                </label>
                <textarea
                  rows={5}
                  value={letterText}
                  onChange={(e) => setLetterText(e.target.value)}
                  className="w-full rounded-xl border border-[#BE185D]/20 bg-white px-4 py-3 text-sm leading-relaxed text-[#3B1228] focus:border-[#BE185D] focus:outline-none focus:ring-2 focus:ring-[#BE185D]/20"
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-[#3B1228] mb-1.5">
                  Closing Sign-off
                </label>
                <input
                  type="text"
                  value={senderSignoff}
                  onChange={(e) => setSenderSignoff(e.target.value)}
                  className="w-full rounded-xl border border-[#BE185D]/20 bg-white px-4 py-3 text-sm text-[#3B1228] focus:border-[#BE185D] focus:outline-none focus:ring-2 focus:ring-[#BE185D]/20"
                />
              </div>

              <div className="pt-2 flex flex-col sm:flex-row items-stretch sm:items-center gap-3">
                <button
                  type="button"
                  onClick={() => {
                    onReset();
                    onClose();
                  }}
                  className="min-h-[48px] inline-flex items-center justify-center gap-2 rounded-xl border border-[#BE185D]/25 px-4 py-2.5 text-sm font-medium text-[#7A4B63] hover:bg-[#BE185D]/5 transition-colors cursor-pointer"
                >
                  <RotateCcw className="h-4 w-4" />
                  <span>Reset Defaults</span>
                </button>
                <button
                  type="submit"
                  disabled={passcode.length !== 4}
                  className="min-h-[48px] flex-1 rounded-xl bg-[#BE185D] px-6 py-2.5 text-sm font-semibold text-white shadow-sm hover:bg-[#9D174D] disabled:opacity-45 transition-colors cursor-pointer"
                >
                  Save Changes
                </button>
              </div>
            </form>
          </motion.div>
        </motion.div>
      )}
    </AnimatePresence>
  );
}
