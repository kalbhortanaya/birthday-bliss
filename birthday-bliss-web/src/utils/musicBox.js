// Gentle Web Audio API music-box / celesta arrangement of "Happy Birthday"
// Zero external MP3 files required; works on iOS Safari, Android Chrome, and Desktop browsers.

const MELODY = [
  // Happy birthday to you
  { f: 523.25, b: 0.75, h: 261.63 },
  { f: 523.25, b: 0.25, h: 261.63 },
  { f: 587.33, b: 1.0, h: 261.63 },
  { f: 523.25, b: 1.0, h: 261.63 },
  { f: 698.46, b: 1.0, h: 261.63 },
  { f: 659.25, b: 2.0, h: 329.63 },
  // Happy birthday to you
  { f: 523.25, b: 0.75, h: 261.63 },
  { f: 523.25, b: 0.25, h: 261.63 },
  { f: 587.33, b: 1.0, h: 261.63 },
  { f: 523.25, b: 1.0, h: 261.63 },
  { f: 783.99, b: 1.0, h: 349.23 },
  { f: 698.46, b: 2.0, h: 261.63 },
  // Happy birthday dear ...
  { f: 523.25, b: 0.75, h: 261.63 },
  { f: 523.25, b: 0.25, h: 261.63 },
  { f: 1046.5, b: 1.0, h: 349.23 },
  { f: 880.0, b: 1.0, h: 349.23 },
  { f: 698.46, b: 1.0, h: 293.66 },
  { f: 659.25, b: 1.0, h: 261.63 },
  { f: 587.33, b: 1.75, h: 233.08 },
  // Happy birthday to you
  { f: 932.33, b: 0.75, h: 233.08 },
  { f: 932.33, b: 0.25, h: 233.08 },
  { f: 880.0, b: 1.0, h: 261.63 },
  { f: 698.46, b: 1.0, h: 293.66 },
  { f: 783.99, b: 1.0, h: 329.63 },
  { f: 698.46, b: 2.5, h: 349.23 },
  // Gentle pause before repeat
  { f: 0, b: 2.0, h: 0 },
];

class MusicBoxSynth {
  constructor() {
    this.ctx = null;
    this.masterGain = null;
    this.timer = null;
    this.running = false;
    this.noteIndex = 0;
  }

  ensureContext() {
    const AudioCtx = window.AudioContext || window.webkitAudioContext;
    if (!AudioCtx) return null;
    if (!this.ctx) {
      this.ctx = new AudioCtx();
      this.masterGain = this.ctx.createGain();
      this.masterGain.gain.value = 0.22;
      this.masterGain.connect(this.ctx.destination);
    }
    if (this.ctx.state === 'suspended') {
      this.ctx.resume().catch(() => {});
    }
    return this.ctx;
  }

  playTone(freq, durationSec, gainAmount, harmonicRatio = 1) {
    if (!this.ctx || !this.masterGain || freq <= 0) return;
    const now = this.ctx.currentTime;
    const osc = this.ctx.createOscillator();
    const env = this.ctx.createGain();

    osc.type = 'sine';
    osc.frequency.setValueAtTime(freq * harmonicRatio, now);

    env.gain.setValueAtTime(0.0001, now);
    env.gain.exponentialRampToValueAtTime(gainAmount, now + 0.018);
    env.gain.exponentialRampToValueAtTime(0.0001, now + Math.max(durationSec * 1.15, 0.25));

    osc.connect(env);
    env.connect(this.masterGain);

    osc.start(now);
    osc.stop(now + Math.max(durationSec * 1.2, 0.28));
  }

  scheduleNext() {
    if (!this.running) return;
    const note = MELODY[this.noteIndex];
    const beatMs = 460;
    const durMs = note.b * beatMs;
    const durSec = durMs / 1000;

    if (note.f > 0) {
      this.playTone(note.f, durSec, 0.55, 1);
      this.playTone(note.f, durSec * 0.6, 0.14, 2);
      this.playTone(note.f, durSec * 0.4, 0.05, 3);
      if (note.h > 0) {
        this.playTone(note.h, durSec * 1.4, 0.12, 1);
      }
    }

    this.noteIndex = (this.noteIndex + 1) % MELODY.length;
    this.timer = window.setTimeout(() => this.scheduleNext(), durMs);
  }

  start() {
    if (this.running) return;
    const ctx = this.ensureContext();
    if (!ctx) return;
    this.running = true;
    this.scheduleNext();
  }

  stop() {
    this.running = false;
    if (this.timer) {
      window.clearTimeout(this.timer);
      this.timer = null;
    }
  }
}

export const musicBox = new MusicBoxSynth();
