```jsx
import React from 'react';
import { FloatingHeartsAndPetals } from './Effects.jsx';
import {
  IconArrowForward,
  IconHeart,
} from './Icons.jsx';

export function LetterScreen({
  palette,
  recipientName,
  letterBody,
  senderSignOff,
  isEnvelopeOpen,
  onOpenEnvelope,
  onContinue,
}) {
  return (
    <section className="stage" aria-label="Personalised Birthday Letter">
      <FloatingHeartsAndPetals
        palette={palette}
        includePetals
        includeHearts={false}
        densityCount={18}
      />

      <div className="stage-inner">
        <h2 className="section-title">
          A Letter For You
        </h2>

        <p
          className="muted-note"
          style={{ color: 'var(--soft-gold)' }}
        >
          {!isEnvelopeOpen
            ? 'Tap the wax seal to open'
            : `Written specially for ${recipientName}`}
        </p>

        {!isEnvelopeOpen ? (
          <div
            className="envelope-wrap"
            role="button"
            tabIndex={0}
            aria-label="Open wax-sealed birthday envelope"
            onClick={onOpenEnvelope}
            onKeyDown={(e) => {
              if (e.key === 'Enter' || e.key === ' ') {
                e.preventDefault();
                onOpenEnvelope();
              }
            }}
          >
            <div className="envelope-body">
              <div className="envelope-fold-left" />
              <div className="envelope-fold-right" />
              <div className="envelope-fold-bottom" />
              <div className="envelope-to">
                For {recipientName}
              </div>
            </div>

            <div className="envelope-flap" />

            <div className="wax-seal">
              <IconHeart size={26} />
            </div>
          </div>
        ) : (
          <article className="parchment-card">
            <div className="parchment-header">
              <h3 className="parchment-salutation">
                Dearest {recipientName},
              </h3>

              <span className="mini-wax">
                <IconHeart size={13} />
              </span>
            </div>

            <p className="parchment-body">
              {letterBody}
            </p>

            <p className="parchment-signoff">
              {senderSignOff}
            </p>
          </article>
        )}

        <div className="btn-row" style={{ marginTop: 22 }}>
          <button
            type="button"
            className="btn-gold"
            onClick={!isEnvelopeOpen ? onOpenEnvelope : onContinue}
          >
            <span>
              {!isEnvelopeOpen ? 'Open Envelope' : 'Grand Finale'}
            </span>
            <IconArrowForward />
          </button>
        </div>
      </div>
    </section>
  );
}
```
