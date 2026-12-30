import React from 'react';
import { CHAPTERS } from '../data/defaults.js';
import { IconArrowBack, IconMusicOff, IconMusicOn, IconPalette } from './Icons.jsx';

export function TopBar({
  chapterIndex,
  isMusicOn,
  onBack,
  onSelectChapter,
  onToggleMusic,
  onOpenCustomise,
}) {
  return (
    <header className="top-bar">
      {chapterIndex > 0 ? (
        <button
          type="button"
          className="icon-circle-btn"
          onClick={onBack}
          aria-label="Go to previous chapter"
        >
          <IconArrowBack />
        </button>
      ) : (
        <div className="top-bar-spacer" />
      )}

      <nav className="chapter-dots-pill" aria-label="Birthday chapters">
        {CHAPTERS.map((ch, idx) => {
          const active = idx === chapterIndex;
          const past = idx < chapterIndex;
          return (
            <button
              key={ch.id}
              type="button"
              className="chapter-dot-btn"
              onClick={() => onSelectChapter(idx)}
              aria-label={`Jump to ${ch.label}`}
              aria-current={active ? 'step' : undefined}
              title={ch.label}
            >
              <span className={`chapter-dot ${active ? 'active' : past ? 'past' : ''}`} />
            </button>
          );
        })}
      </nav>

      <div className="top-bar-right">
        <button
          type="button"
          className={`icon-circle-btn ${isMusicOn ? 'active' : ''}`}
          onClick={onToggleMusic}
          aria-label={isMusicOn ? 'Mute background music' : 'Play background music'}
          title={isMusicOn ? 'Mute music' : 'Play music'}
        >
          {isMusicOn ? <IconMusicOn /> : <IconMusicOff />}
        </button>
        <button
          type="button"
          className="icon-circle-btn"
          onClick={onOpenCustomise}
          aria-label="Personalise birthday surprise"
          title="Personalise"
        >
          <IconPalette />
        </button>
      </div>
    </header>
  );
}
