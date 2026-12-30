```jsx
import React from 'react';
import { FloatingHeartsAndPetals } from './Effects.jsx';
import { IconArrowForward } from './Icons.jsx';

export function MemoriesScreen({
  palette,
  memories,
  onContinue,
}) {
  return (
    <section className="stage" aria-label="Sweetest Memories">
      <FloatingHeartsAndPetals
        palette={palette}
        includePetals={false}
        includeHearts
        densityCount={16}
      />

      <div className="stage-inner wide">
        <h2 className="section-title">Sweetest Memories</h2>

        <p className="muted-note">
          Moments worth keeping close forever
        </p>

        <div className="polaroid-grid">
          {memories.map((item) => (
            <div
              key={item.id}
              className="polaroid-wrap"
              style={{
                transform: `rotate(${item.rotationDeg || 0}deg)`
              }}
            >
              <div className="washi-tape" />

              <div className="polaroid-card">
                <img
                  src={item.src}
                  alt={item.caption}
                  className="polaroid-photo"
                />

                <span className="polaroid-caption">
                  {item.caption}
                </span>

                <span className="polaroid-date">
                  {item.dateLabel}
                </span>
              </div>
            </div>
          ))}
        </div>

        <div className="btn-row" style={{ marginTop: 22 }}>
          <button
            type="button"
            className="btn-gold"
            onClick={onContinue}
          >
            <span>Read Letter</span>
            <IconArrowForward />
          </button>
        </div>
      </div>
    </section>
  );
}
```
