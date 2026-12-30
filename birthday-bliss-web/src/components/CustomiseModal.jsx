import React, { useState } from 'react';
import { DEFAULT_CONFIG, PALETTES } from '../data/defaults.js';
import { IconCheck, IconClose } from './Icons.jsx';

export function CustomiseModal({ config, onPreviewPalette, onSave, onClose }) {
  const [name, setName] = useState(config.recipientName);
  const [signOff, setSignOff] = useState(config.senderSignOff);
  const [greeting, setGreeting] = useState(config.greetingNote);
  const [paletteId, setPaletteId] = useState(config.paletteId);
  const [letterBody, setLetterBody] = useState(config.letterBody);
  const [balloons, setBalloons] = useState(() =>
    Array.from({ length: 6 }, (_, i) => config.balloonMessages[i] || DEFAULT_CONFIG.balloonMessages[i])
  );

  const handleSave = () => {
    onSave({
      recipientName: name.trim() || DEFAULT_CONFIG.recipientName,
      senderSignOff: signOff.trim() || DEFAULT_CONFIG.senderSignOff,
      greetingNote: greeting.trim() || DEFAULT_CONFIG.greetingNote,
      paletteId,
      letterBody: letterBody.trim() || DEFAULT_CONFIG.letterBody,
      balloonMessages: balloons.map((m, i) => m.trim() || DEFAULT_CONFIG.balloonMessages[i]),
    });
    onClose();
  };

  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div className="modal-card" role="dialog" aria-modal="true" aria-label="Personalise Experience" onClick={(e) => e.stopPropagation()}>
        <div className="modal-header">
          <h2>Personalise Experience</h2>
          <button type="button" className="icon-circle-btn" onClick={onClose} aria-label="Close">
            <IconClose />
          </button>
        </div>

        <div className="modal-scroll">
          <div className="field-group">
            <span className="field-label">Colour Theme</span>
            <div className="palette-grid">
              {PALETTES.map((p) => {
                const selected = paletteId === p.id;
                return (
                  <button
                    key={p.id}
                    type="button"
                    className={`palette-swatch-btn ${selected ? 'selected' : ''}`}
                    style={{ background: p.deepWine, color: p.cream }}
                    onClick={() => {
                      setPaletteId(p.id);
                      onPreviewPalette(p.id);
                    }}
                  >
                    <span className="palette-dots">
                      <span style={{ background: p.rosePink }} />
                      <span style={{ background: p.lavender }} />
                      <span style={{ background: p.softGold }} />
                    </span>
                    <span className="palette-name">{p.label.split(' ')[0]}</span>
                    {selected && (
                      <span style={{ color: p.softGold, display: 'inline-flex' }}>
                        <IconCheck size={13} />
                      </span>
                    )}
                  </button>
                );
              })}
            </div>
          </div>

          <div className="field-group">
            <label className="field-label" htmlFor="cust-name">Recipient Name</label>
            <input id="cust-name" className="field-input" value={name} onChange={(e) => setName(e.target.value)} />
          </div>

          <div className="field-group">
            <label className="field-label" htmlFor="cust-sign">Your Sign-Off</label>
            <input id="cust-sign" className="field-input" value={signOff} onChange={(e) => setSignOff(e.target.value)} />
          </div>

          <div className="field-group">
            <label className="field-label" htmlFor="cust-greet">Announcement Greeting</label>
            <textarea
              id="cust-greet"
              className="field-textarea"
              rows={3}
              value={greeting}
              onChange={(e) => setGreeting(e.target.value)}
            />
          </div>

          <div className="field-group">
            <label className="field-label" htmlFor="cust-letter">Birthday Letter</label>
            <textarea
              id="cust-letter"
              className="field-textarea"
              rows={6}
              value={letterBody}
              onChange={(e) => setLetterBody(e.target.value)}
            />
          </div>

          <div className="field-group">
            <span className="field-label">Balloon Surprise Notes</span>
            {balloons.map((msg, idx) => (
              <input
                key={idx}
                className="field-input"
                value={msg}
                aria-label={`Balloon ${idx + 1} message`}
                placeholder={`Balloon ${idx + 1} message`}
                onChange={(e) => {
                  const copy = [...balloons];
                  copy[idx] = e.target.value;
                  setBalloons(copy);
                }}
              />
            ))}
          </div>
        </div>

        <div className="modal-footer">
          <button type="button" className="btn-glass" onClick={onClose}>Cancel</button>
          <button type="button" className="btn-gold" onClick={handleSave}>Save Changes</button>
        </div>
      </div>
    </div>
  );
}
