import React from 'react';
import { FloatingHeartsAndPetals } from './Effects.jsx';
import { IconCake, IconHeart, IconSparkle } from './Icons.jsx';

export function AnnouncementScreen({ palette, recipientName, greetingNote, onContinue }) {
  return (
    <section className="stage" aria-label="Birthday Announcement">
      <FloatingHeartsAndPetals palette={palette} includePetals includeHearts densityCount={34} />

      <div className="stage-inner">
        <span className="crest-badge">
          <IconSparkle size={14} />
          A Celebration of You
        </span>

        <h1
          className="display-title shimmer-text"
          style={{ marginTop: 22, fontSize: 'clamp(2.2rem, 6.5vw, 3.2rem)' }}
        >
          It’s officially your day!
        </h1>

        <p
          className="script-subtitle"
          style={{
            marginTop: 10,
            fontSize: 'clamp(2rem, 5.5vw, 2.7rem)',
            color: 'var(--rose-pink)',
          }}
        >
          Happy Birthday, {recipientName}
        </p>

        <div className="heart-divider">
          <IconHeart size={16} />
        </div>

        <div className="frosted-card">
          <p className="quote-text">“{greetingNote}”</p>
          <p
            style={{
              fontFamily: 'var(--font-script)',
              fontSize: '1.35rem',
              color: 'var(--lavender)',
              margin: 0,
            }}
          >
            — Made with love, just for you
          </p>
        </div>

        <div className="btn-row" style={{ marginTop: 28 }}>
          <button type="button" className="btn-gold" onClick={onContinue}>
            <IconCake />
            <span>See Your Cake</span>
          </button>
        </div>
      </div>
    </section>
  );
}
