import React, { useEffect, useState } from 'react';
import { ConfettiBurst, FloatingHeartsAndPetals } from './Effects.jsx';
import { IconArrowForward, IconClose, IconHeart, IconRefresh } from './Icons.jsx';

export function BalloonsScreen({
  palette,
  messages,
  poppedBalloons,
  revealedBalloon,
  onPopBalloon,
  onDismissMessage,
  onReset,
  onContinue,
}) {
  const [allPoppedBurst, setAllPoppedBurst] = useState(0);

  useEffect(() => {
    if (poppedBalloons.length === 6) {
      setAllPoppedBurst((n) => n + 1);
    }
  }, [poppedBalloons.length]);

  const specs = [
    { x: 20, y: 20, tint: palette.rosePink, hi: palette.blushPink, label: 'Joy', delay: '0s' },
    { x: 76, y: 17, tint: palette.lavender, hi: '#F3ECFF', label: 'Dream', delay: '0.7s' },
    { x: 49, y: 34, tint: palette.softGold, hi: palette.cream, label: 'Warmth', delay: '1.3s' },
    { x: 18, y: 56, tint: '#D65E8A', hi: palette.blushPink, label: 'Love', delay: '0.4s' },
    { x: 80, y: 52, tint: '#A78BFA', hi: palette.cream, label: 'Magic', delay: '1.1s' },
    { x: 48, y: 72, tint: palette.blushPink, hi: palette.cream, label: 'Always', delay: '1.6s' },
  ];

  const activeSpec = revealedBalloon !== null ? specs[revealedBalloon] : null;

  return (
    <section className="stage" aria-label="Pop the Balloons">
      <FloatingHeartsAndPetals palette={palette} includePetals={false} includeHearts={false} densityCount={18} />
      <ConfettiBurst palette={palette} burstKey={allPoppedBurst} originYFrac={0.44} pieceCount={95} />

      <div className="stage-inner">
        <h2 className="section-title">Pop the Balloons</h2>
        <p className="muted-note">Each balloon holds a little note just for you</p>
        <span className="progress-pill">
          {poppedBalloons.length} / {specs.length} notes unlocked
        </span>

        <div className="balloon-sky">
          {specs.map((spec, idx) => {
            const isPopped = poppedBalloons.includes(idx);
            return (
              <button
                key={idx}
                type="button"
                className="balloon-slot"
                style={{
                  left: `${spec.x}%`,
                  top: `${spec.y}%`,
                  color: spec.tint,
                  animationDelay: spec.delay,
                }}
                onClick={() => onPopBalloon(idx)}
                aria-label={isPopped ? `Re-read note ${idx + 1}: ${spec.label}` : `Pop balloon ${idx + 1}: ${spec.label}`}
              >
                {!isPopped ? (
                  <>
                    <span
                      className="balloon-body"
                      style={{
                        background: `radial-gradient(circle at 30% 26%, ${spec.hi}, ${spec.tint} 65%, ${spec.tint}cc)`,
                      }}
                    >
                      <span className="balloon-gloss" />
                      <span className="balloon-num">{idx + 1}</span>
                    </span>
                    <span className="balloon-knot" />
                    <span className="balloon-string" />
                  </>
                ) : (
                  <span className="balloon-popped-dot" style={{ color: spec.tint }}>
                    <IconHeart size={20} />
                  </span>
                )}
              </button>
            );
          })}

          {activeSpec && (
            <div className="balloon-note-card" style={{ borderColor: activeSpec.tint }}>
              <button
                type="button"
                className="balloon-note-close"
                onClick={onDismissMessage}
                aria-label="Close note"
              >
                <IconClose size={17} />
              </button>
              <div
                style={{
                  fontFamily: 'var(--font-script)',
                  fontSize: '1.35rem',
                  color: 'var(--wine-mid)',
                  marginBottom: 4,
                }}
              >
                Note #{revealedBalloon + 1} · {activeSpec.label}
              </div>
              <p
                style={{
                  fontFamily: 'var(--font-display)',
                  fontStyle: 'italic',
                  fontSize: '1rem',
                  lineHeight: 1.55,
                  margin: 0,
                  color: 'var(--deep-wine)',
                }}
              >
                “{messages[revealedBalloon]}”
              </p>
            </div>
          )}
        </div>

        <div className="btn-row" style={{ marginTop: 8 }}>
          {poppedBalloons.length > 0 && (
            <button type="button" className="btn-glass" onClick={onReset}>
              <IconRefresh />
              <span>Float Again</span>
            </button>
          )}
          <button type="button" className="btn-gold" onClick={onContinue}>
            <span>Memories</span>
            <IconArrowForward />
          </button>
        </div>
      </div>
    </section>
  );
}
