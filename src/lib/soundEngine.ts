import type { SoundProfile } from '../types';

type KeyKind = 'char' | 'space' | 'enter' | 'backspace' | 'mod';

class KeySoundEngine {
  private ctx: AudioContext | null = null;
  private noiseBuffer: AudioBuffer | null = null;

  private ensureContext(): AudioContext | null {
    if (typeof window === 'undefined') return null;
    if (!this.ctx) {
      const AudioCtx =
        window.AudioContext ||
        (window as unknown as { webkitAudioContext: typeof AudioContext }).webkitAudioContext;
      if (!AudioCtx) return null;
      this.ctx = new AudioCtx();
    }
    if (this.ctx.state === 'suspended') {
      this.ctx.resume().catch(() => {
        // Ignore autoplay restrictions before user gesture
      });
    }
    if (!this.noiseBuffer && this.ctx) {
      const sampleRate = this.ctx.sampleRate;
      const length = Math.floor(sampleRate * 0.045);
      const buffer = this.ctx.createBuffer(1, length, sampleRate);
      const data = buffer.getChannelData(0);
      for (let i = 0; i < length; i++) {
        data[i] = (Math.random() * 2 - 1) * Math.exp(-i / (sampleRate * 0.008));
      }
      this.noiseBuffer = buffer;
    }
    return this.ctx;
  }

  public play(
    profile: SoundProfile,
    volume: number,
    kind: KeyKind,
    opts?: {
      distinctSpace?: boolean;
      distinctEnter?: boolean;
      backspaceSound?: boolean;
      silentMode?: boolean;
    }
  ): void {
    if (opts?.silentMode || profile === 'silent' || volume <= 0.01) return;
    if (kind === 'backspace' && opts?.backspaceSound === false) return;

    const ctx = this.ensureContext();
    if (!ctx) return;

    const now = ctx.currentTime;
    const gainLevel = Math.min(0.42, Math.max(0.02, volume * 0.34));

    const pitchScale =
      kind === 'space' && opts?.distinctSpace
        ? 0.72
        : kind === 'enter' && opts?.distinctEnter
        ? 0.84
        : kind === 'backspace'
        ? 0.9
        : 1.0 + (Math.random() * 0.06 - 0.03);

    switch (profile) {
      case 'soft':
        this.playFilteredNoise(ctx, now, 1150 * pitchScale, 2.2, gainLevel * 0.75, 0.028);
        this.playTone(ctx, now, 'sine', 210 * pitchScale, 90, gainLevel * 0.32, 0.032);
        break;
      case 'mechanical':
        this.playFilteredNoise(ctx, now, 2600 * pitchScale, 1.4, gainLevel * 0.9, 0.022);
        this.playTone(ctx, now, 'triangle', 420 * pitchScale, 130, gainLevel * 0.45, 0.028);
        break;
      case 'bubble':
        this.playTone(ctx, now, 'sine', 340 * pitchScale, 590 * pitchScale, gainLevel * 0.55, 0.055);
        break;
      case 'digital':
        this.playTone(ctx, now, 'square', 920 * pitchScale, 520 * pitchScale, gainLevel * 0.14, 0.018);
        break;
      case 'typewriter':
        this.playFilteredNoise(ctx, now, 3400 * pitchScale, 0.9, gainLevel * 1.05, 0.038);
        this.playTone(ctx, now, 'sawtooth', 190 * pitchScale, 70, gainLevel * 0.28, 0.034);
        break;
    }
  }

  private playTone(
    ctx: AudioContext,
    now: number,
    type: OscillatorType,
    startFreq: number,
    endFreq: number,
    gainVal: number,
    duration: number
  ): void {
    const osc = ctx.createOscillator();
    const gain = ctx.createGain();
    osc.type = type;
    osc.frequency.setValueAtTime(startFreq, now);
    osc.frequency.exponentialRampToValueAtTime(Math.max(40, endFreq), now + duration);
    gain.gain.setValueAtTime(gainVal, now);
    gain.gain.exponentialRampToValueAtTime(0.0008, now + duration);
    osc.connect(gain);
    gain.connect(ctx.destination);
    osc.start(now);
    osc.stop(now + duration + 0.005);
  }

  private playFilteredNoise(
    ctx: AudioContext,
    now: number,
    freq: number,
    q: number,
    gainVal: number,
    duration: number
  ): void {
    if (!this.noiseBuffer) return;
    const src = ctx.createBufferSource();
    src.buffer = this.noiseBuffer;

    const filter = ctx.createBiquadFilter();
    filter.type = 'bandpass';
    filter.frequency.setValueAtTime(freq, now);
    filter.Q.setValueAtTime(q, now);

    const gain = ctx.createGain();
    gain.gain.setValueAtTime(gainVal, now);
    gain.gain.exponentialRampToValueAtTime(0.0008, now + duration);

    src.connect(filter);
    filter.connect(gain);
    gain.connect(ctx.destination);
    src.start(now);
    src.stop(now + duration + 0.005);
  }
}

export const soundEngine = new KeySoundEngine();

export function triggerHaptic(enabled: boolean, intensity: number): void {
  if (!enabled || typeof navigator === 'undefined') return;
  if (typeof navigator.vibrate === 'function') {
    const ms = Math.max(4, Math.round(intensity * 18));
    try {
      navigator.vibrate(ms);
    } catch {
      // Haptics unavailable on this device
    }
  }
}
