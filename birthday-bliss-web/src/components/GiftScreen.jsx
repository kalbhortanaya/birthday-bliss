import React from 'react';
import { ConfettiBurst, FloatingHeartsAndPetals } from './Effects.jsx';
import { IconGift, IconHeart } from './Icons.jsx';

export function GiftScreen({ palette, recipientName, isOpened, burstId, onOpenGift }) {
  return (
    <section className="stage" aria-label="Opening Birthday Gift">
      <FloatingHeartsAndPetals palette={palette} includePetals={false} includeHearts densityCount={24} />
      <ConfettiBurst palette={palette} burstKey={burstId} originYFrac={0.5} pieceCount={105} />

      <div className="stage-inner">
        <p className="script-subtitle">For {recipientName}</p>
        <h1 className="display-title" style={{ color: 'var(--cream)' }}>
          A little surprise for you…
        </h1>

        <div
          className={`gift-stage ${isOpened ? 'opened' : ''}`}
          role="button"
          tabIndex={0}
          aria-label="Open animated birthday gift box"
          onClick={onOpenGift}
          onKeyDown={(e) => {
            if (e.key === 'Enter' || e.key === ' ') {
              e.preventDefault();
              onOpenGift();
            }
          }}
        >
          <div className="gift-halo" />
          <div className="gift-beam" />

          <div className="gift-box-wrap">
            <div className="gift-shadow" />
            <div className="gift-heart-pop">
              <IconHeart size={46} />
            </div>

            <div className="gift-body">
              <div className="gift-ribbon-v" />
              <div className="gift-ribbon-h" />
            </div>

            <div className="gift-lid">
              <div className="gift-ribbon-v" />
              <div className="gift-bow">
                <span className="bow-loop left" />
                <span className="bow-loop right" />
                <span className="bow-knot" />
              </div>
            </div>
          </div>
        </div>

        <button type="button" className="btn-gold" onClick={onOpenGift}>
          <IconGift />
          <span>{isOpened ? 'Continue' : 'Open Your Surprise'}</span>
        </button>

        <p className="muted-note" style={{ marginTop: 14 }}>
          {isOpened ? 'Unwrapping your celebration…' : 'Tap the ribbon or button to begin'}
        </p>
      </div>
    </section>
  );
}
