import React, { useEffect, useState } from 'react';
import { FloatingHeartsAndPetals } from './Effects.jsx';
import { IconArrowForward, IconClose, IconEdit, IconFastForward, IconHeart, IconRefresh } from './Icons.jsx';

export function LetterScreen({
  palette,
  recipientName,
  letterBody,
  senderSignOff,
  isEnvelopeOpen,
  typingToken,
  onOpenEnvelope,
  onReplayTyping,
  onSaveLetter,
  onContinue,
}) {
  const [visibleChars, setVisibleChars] = useState(0);
  const [showEditor, setShowEditor] = useState(false);
  const [draftBody, setDraftBody] = useState(letterBody);
  const [draftSignOff, setDraftSignOff] = useState(senderSignOff);

  const isTypingDone = visibleChars >= letterBody.length;

  useEffect(() => {
    if (!isEnvelopeOpen) {
      setVisibleChars(0);
      return undefined;
    }
    setVisibleChars(0);
    let idx = 0;
    let cancelled = false;
    let timer;

    const step = () => {
      if (cancelled) return;
      if (idx >= letterBody.length) return;
      const ch = letterBody[idx];
      idx += 1;
      setVisibleChars(idx);
      let delay = 22;
      if (ch === '\n') delay = 115;
      else if (ch === '.' || ch === '!' || ch === '?') delay = 90;
      else if (ch === ',') delay = 52;
      timer = window.setTimeout(step, delay);
    };

    timer = window.setTimeout(step, 520);
    return () => {
      cancelled = true;
      window.clearTimeout(timer);
    };
  }, [isEnvelopeOpen, typingToken, letterBody]);

  const openEditor = () => {
    setDraftBody(letterBody);
    setDraftSignOff(senderSignOff);
    setShowEditor(true);
  };

  return (
    <section className="stage" aria-label="Personalised Birthday Letter">
      <FloatingHeartsAndPetals palette={palette} includePetals includeHearts={false} densityCount={18} />

      <div className="stage-inner">
        <h2 className="section-title">A Letter For You</h2>
        <p className="muted-note" style={{ color: 'var(--soft-gold)' }}>
          {!isEnvelopeOpen ? 'Tap the wax seal to open' : `Written specially for ${recipientName}`}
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
              <div className="envelope-to">For {recipientName}</div>
            </div>
            <div className="envelope-flap" />
            <div className="wax-seal">
              <IconHeart size={26} />
            </div>
          </div>
        ) : (
          <article className="parchment-card">
            <div className="parchment-header">
              <h3 className="parchment-salutation">Dearest {recipientName},</h3>
              <span className="mini-wax">
                <IconHeart size={13} />
              </span>
            </div>

            <p className="parchment-body">
              {letterBody.slice(0, visibleChars)}
              {!isTypingDone && <span style={{ color: 'var(--wine-mid)' }}> ▎</span>}
            </p>

            {isTypingDone && <p className="parchment-signoff">{senderSignOff}</p>}

            <div className="parchment-actions">
              <button
                type="button"
                className="text-action-btn"
                onClick={() => {
                  if (!isTypingDone) setVisibleChars(letterBody.length);
                  else onReplayTyping();
                }}
              >
                {!isTypingDone ? <IconFastForward /> : <IconRefresh size={15} />}
                <span>{!isTypingDone ? 'Skip typing' : 'Replay'}</span>
              </button>

              <button type="button" className="text-action-btn" onClick={openEditor}>
                <IconEdit />
                <span>Edit Letter</span>
              </button>
            </div>
          </article>
        )}

        <div className="btn-row" style={{ marginTop: 22 }}>
          {!isEnvelopeOpen && (
            <button type="button" className="btn-glass" onClick={openEditor}>
              <IconEdit />
              <span>Edit Letter</span>
            </button>
          )}
          <button
            type="button"
            className="btn-gold"
            onClick={!isEnvelopeOpen ? onOpenEnvelope : onContinue}
          >
            <span>{!isEnvelopeOpen ? 'Open Envelope' : 'Grand Finale'}</span>
            <IconArrowForward />
          </button>
        </div>
      </div>

      {showEditor && (
        <div className="modal-backdrop" onClick={() => setShowEditor(false)}>
          <div className="modal-card" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h2>Edit Birthday Letter</h2>
              <button type="button" className="icon-circle-btn" onClick={() => setShowEditor(false)} aria-label="Close">
                <IconClose />
              </button>
            </div>
            <div className="modal-scroll">
              <div className="field-group">
                <label className="field-label" htmlFor="letter-body-editor">Your Message</label>
                <textarea
                  id="letter-body-editor"
                  className="field-textarea"
                  rows={8}
                  value={draftBody}
                  onChange={(e) => setDraftBody(e.target.value)}
                />
              </div>
              <div className="field-group">
                <label className="field-label" htmlFor="letter-signoff-editor">Sign-Off</label>
                <input
                  id="letter-signoff-editor"
                  className="field-input"
                  value={draftSignOff}
                  onChange={(e) => setDraftSignOff(e.target.value)}
                />
              </div>
            </div>
            <div className="modal-footer">
              <button type="button" className="btn-glass" onClick={() => setShowEditor(false)}>Cancel</button>
              <button
                type="button"
                className="btn-gold"
                onClick={() => {
                  onSaveLetter(draftBody, draftSignOff);
                  setShowEditor(false);
                }}
              >
                Save Changes
              </button>
            </div>
          </div>
        </div>
      )}
    </section>
  );
}
