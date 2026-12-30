import React, { useEffect, useState } from 'react';
import { ConfettiBurst, FireworksCanvas, FloatingHeartsAndPetals } from './Effects.jsx';
import { IconHeart, IconPalette, IconRefresh, IconSparkle } from './Icons.jsx';

export function FinaleScreen({
  palette,
  recipientName,
  senderSignOff,
  onReplay,
  onOpenCustomise,
}) {
  const [burstId, setBurstId] = useState(0);

  useEffect(() => {
    setBurstId(1);
  }, []);

  return (
    <section className="stage" aria-label="Birthday Finale">
      <FireworksCanvas palette={palette} />
      <FloatingHeartsAndPetals palette={palette} includePetals={false} includeHearts densityCount={26} />
      <ConfettiBurst palette={palette} burstKey={burstId} originYFrac={0.45} pieceCount={125} />

      <div className="stage-inner">
        <span className="crest-badge">
          <IconSparkle size={14} />
          Cheers to You
        </span>

        <h1
          className="display-title shimmer-text"
          style={{
            marginTop: 22,
            fontSize: 'clamp(2.4rem, 7.6vw, 3.8rem)',
            lineHeight: 1.12,
            letterSpacing: '0.03em',
          }}
        >
          HAPPY BIRTHDAY
          <br />
          {recipientName.toUpperCase()}!
        </h1>

        <div className="heart-divider">
          <IconHeart size={19} />
        </div>

        <p
          style={{
            fontSize: 'clamp(1rem, 3vw, 1.15rem)',
            lineHeight: 1.65,
            maxWidth: 420,
            margin: '0 auto',
            color: 'var(--cream)',
          }}
        >
          Wishing you a year as bright, warm, and unforgettable as your heart.
        </p>

        <p
          className="script-subtitle"
          style={{
            marginTop: 12,
            fontSize: 'clamp(1.6rem, 4.5vw, 2.05rem)',
            color: 'var(--blush-pink)',
          }}
        >
          {senderSignOff}
        </p>

        <div className="btn-row" style={{ marginTop: 32 }}>
          <button type="button" className="btn-gold" onClick={onReplay}>
            <IconRefresh />
            <span>Replay Surprise</span>
          </button>
          <button type="button" className="btn-glass" onClick={onOpenCustomise}>
            <IconPalette size={18} />
            <span>Customise Gift</span>
          </button>
        </div>
      </div>
    </section>
  );
}
