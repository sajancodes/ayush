class MusicBoxAudio {
  private ctx: AudioContext | null = null;
  private melodyTimer: number | null = null;
  private melodyStep = 0;
  private enabled = true;

  private ensureContext(): AudioContext | null {
    if (typeof window === 'undefined') return null;
    if (!this.ctx) {
      const AudioCtx = window.AudioContext || (window as unknown as { webkitAudioContext: typeof AudioContext }).webkitAudioContext;
      if (!AudioCtx) return null;
      this.ctx = new AudioCtx();
    }
    if (this.ctx.state === 'suspended') {
      void this.ctx.resume();
    }
    return this.ctx;
  }

  setEnabled(next: boolean) {
    this.enabled = next;
    if (!next) {
      this.stopMelody();
    }
  }

  startMelody() {
    if (!this.enabled || this.melodyTimer !== null) return;
    const notes = [
      523.25, 587.33, 659.25, 783.99,
      659.25, 587.33, 523.25, 440.0,
      493.88, 587.33, 659.25, 783.99,
      880.0, 783.99, 659.25, 523.25,
    ];
    this.melodyTimer = window.setInterval(() => {
      if (!this.enabled) return;
      const freq = notes[this.melodyStep % notes.length];
      this.melodyStep += 1;
      this.playTone(freq, 0.55, 0.032, 'sine');
    }, 680);
  }

  stopMelody() {
    if (this.melodyTimer !== null) {
      window.clearInterval(this.melodyTimer);
      this.melodyTimer = null;
    }
  }

  playKeyTap(digit: number) {
    if (!this.enabled) return;
    const scale = [523.25, 554.37, 587.33, 659.25, 698.46, 783.99, 880.0, 987.77, 1046.5, 659.25];
    this.playTone(scale[Math.max(0, Math.min(9, digit))], 0.14, 0.08, 'triangle');
  }

  playWrongCode() {
    if (!this.enabled) return;
    this.playTone(220, 0.14, 0.08, 'sine');
    window.setTimeout(() => this.playTone(185, 0.18, 0.07, 'sine'), 90);
  }

  playUnlock() {
    if (!this.enabled) return;
    [523.25, 659.25, 783.99, 1046.5].forEach((freq, i) => {
      window.setTimeout(() => this.playTone(freq, 0.34, 0.085, 'triangle'), i * 95);
    });
  }

  playBalloonPop() {
    if (!this.enabled) return;
    this.playTone(720, 0.07, 0.1, 'triangle');
    window.setTimeout(() => this.playTone(1046.5, 0.16, 0.06, 'sine'), 40);
  }

  playWishShimmer() {
    if (!this.enabled) return;
    [587.33, 739.99, 880.0, 1174.66].forEach((freq, i) => {
      window.setTimeout(() => this.playTone(freq, 0.45, 0.075, 'sine'), i * 115);
    });
  }

  playCelebration() {
    if (!this.enabled) return;
    [523.25, 659.25, 783.99, 1046.5, 1318.51].forEach((freq, i) => {
      window.setTimeout(() => this.playTone(freq, 0.38, 0.09, 'triangle'), i * 85);
    });
  }

  private playTone(freq: number, duration: number, peakGain: number, type: OscillatorType) {
    const ctx = this.ensureContext();
    if (!ctx) return;

    const now = ctx.currentTime;
    const osc = ctx.createOscillator();
    const harmonic = ctx.createOscillator();
    const gain = ctx.createGain();
    const harmonicGain = ctx.createGain();

    osc.type = type;
    osc.frequency.setValueAtTime(freq, now);

    harmonic.type = 'sine';
    harmonic.frequency.setValueAtTime(freq * 2, now);
    harmonicGain.gain.setValueAtTime(0.18, now);

    gain.gain.setValueAtTime(0.0001, now);
    gain.gain.linearRampToValueAtTime(peakGain, now + 0.015);
    gain.gain.exponentialRampToValueAtTime(0.0001, now + duration);

    osc.connect(gain);
    harmonic.connect(harmonicGain);
    harmonicGain.connect(gain);
    gain.connect(ctx.destination);

    osc.start(now);
    harmonic.start(now);
    osc.stop(now + duration + 0.02);
    harmonic.stop(now + duration + 0.02);
  }
}

export const musicBox = new MusicBoxAudio();
