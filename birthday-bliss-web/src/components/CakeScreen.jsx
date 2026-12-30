import React from 'react';
import { ConfettiBurst } from './Effects.jsx';
import { IconArrowForward, IconFlame, IconRefresh, IconSparkle } from './Icons.jsx';

const CANDLE_SPECS = [
  { x: 39, y: 27.5, h: 34 },
  { x: 44.5, y: 26, h: 38 },
  { x: 50, y: 24.8, h: 42 },
  { x: 55.5, y: 26, h: 38 },
  { x: 61, y: 27.5, h: 34 },
];

export function CakeScreen({
  palette,
  recipientName,
  litCandles,
  hasMadeWish,
  burstId,
  onBlowCandle,
  onMakeWish,
  onRelight,
  onContinue,
}) {
  const allOut = litCandles.length === 0;

  return (
    <section className="stage" aria-label="Birthday Cake">
      <ConfettiBurst palette={palette} burstKey={burstId} originYFrac={0.36} pieceCount={115} />

      <div className="stage-inner">
        <p className="script-subtitle">
          {allOut ? 'Wish made!' : `Close your eyes, ${recipientName}`}
        </p>
        <h2 className="section-title">
          {allOut ? 'Your wish is sealed in the stars…' : 'Blow out the candles'}
        </h2>

        <div className="cake-frame">
          <img
            src="./assets/img_birthday_cake.jpg"
            alt="Decorated three-tier birthday cake with blush pink drip, lavender flowers, and gold leaf"
            className="cake-img"
          />
          <div className="cake-vignette" />
          <div className={`cake-glow ${allOut ? 'off' : ''}`} />

          {CANDLE_SPECS.map((spec, idx) => {
            const isLit = litCandles.includes(idx);
            return (
              <button
                key={idx}
                type="button"
                className="candle-btn"
                style={{ left: `${spec.x}%`, top: `${spec.y}%` }}
                onClick={() => isLit && onBlowCandle(idx)}
                aria-label={isLit ? `Blow out candle ${idx + 1}` : `Candle ${idx + 1} blown out`}
              >
                <span className="flame-wrap">
                  <span
                    className={`flame ${isLit ? '' : 'out'}`}
                    style={{ animationDelay: `${idx * 0.17}s` }}
                  />
                  <span className={`smoke ${isLit ? '' : 'rising'}`} />
                </span>
                <span className="candle-wick" />
                <span className="candle-stick" style={{ height: `${spec.h}px` }} />
              </button>
            );
          })}
        </div>

        {hasMadeWish && (
          <div className="wish-banner">
            <IconSparkle size={16} />
            <span>May every secret wish come true this year.</span>
          </div>
        )}

        {!allOut ? (
          <>
            <div className="btn-row" style={{ marginTop: 10 }}>
              <button type="button" className="btn-gold" onClick={onMakeWish}>
                <IconFlame />
                <span>Make a Wish</span>
              </button>
            </div>
            <p className="muted-note" style={{ marginTop: 10 }}>
              Tap individual flames or press Make a Wish
            </p>
          </>
        ) : (
          <div className="btn-row" style={{ marginTop: 10 }}>
            <button type="button" className="btn-glass" onClick={onRelight}>
              <IconRefresh />
              <span>Relight Candles</span>
            </button>
            <button type="button" className="btn-gold" onClick={onContinue}>
              <span>Pop Balloons</span>
              <IconArrowForward />
            </button>
          </div>
        )}
      </div>
    </section>
  );
}
