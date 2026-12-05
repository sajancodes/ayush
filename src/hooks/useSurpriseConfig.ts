import { useState, useCallback } from 'react';
import { DEFAULT_CONFIG, SurpriseConfig } from '../types/surprise';

const STORAGE_KEY = 'ayush_romantic_anniversary_config_v2';

function loadStoredConfig(): SurpriseConfig {
  try {
    const raw = window.localStorage.getItem(STORAGE_KEY);
    if (!raw) return DEFAULT_CONFIG;
    const parsed = JSON.parse(raw) as Partial<SurpriseConfig>;
    return {
      ...DEFAULT_CONFIG,
      recipientName: parsed.recipientName?.trim() || DEFAULT_CONFIG.recipientName,
      passcode:
        parsed.passcode && /^\d{4}$/.test(parsed.passcode)
          ? parsed.passcode
          : DEFAULT_CONFIG.passcode,
      passcodeHint: parsed.passcodeHint?.trim() || DEFAULT_CONFIG.passcodeHint,
      letterParagraphs:
        Array.isArray(parsed.letterParagraphs) && parsed.letterParagraphs.length > 0
          ? parsed.letterParagraphs
          : DEFAULT_CONFIG.letterParagraphs,
      senderSignoff: parsed.senderSignoff?.trim() || DEFAULT_CONFIG.senderSignoff,
      photos: DEFAULT_CONFIG.photos,
    };
  } catch {
    return DEFAULT_CONFIG;
  }
}

export function useSurpriseConfig() {
  const [config, setConfig] = useState<SurpriseConfig>(() => loadStoredConfig());

  const saveConfig = useCallback((next: Partial<SurpriseConfig>) => {
    setConfig((prev) => {
      const merged: SurpriseConfig = {
        ...prev,
        ...next,
        recipientName: next.recipientName?.trim() || prev.recipientName,
        passcode:
          next.passcode && /^\d{4}$/.test(next.passcode) ? next.passcode : prev.passcode,
        passcodeHint: next.passcodeHint?.trim() || prev.passcodeHint,
        senderSignoff: next.senderSignoff?.trim() || prev.senderSignoff,
        photos: DEFAULT_CONFIG.photos,
      };
      try {
        window.localStorage.setItem(STORAGE_KEY, JSON.stringify(merged));
      } catch {
        // Ignore storage quota errors
      }
      return merged;
    });
  }, []);

  const resetConfig = useCallback(() => {
    try {
      window.localStorage.removeItem(STORAGE_KEY);
    } catch {
      // Ignore
    }
    setConfig(DEFAULT_CONFIG);
  }, []);

  return { config, saveConfig, resetConfig };
}
