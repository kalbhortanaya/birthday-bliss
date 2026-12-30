import React, { useRef, useState } from 'react';
import { FloatingHeartsAndPetals } from './Effects.jsx';
import { IconAddPhoto, IconArrowForward, IconClose, IconDelete } from './Icons.jsx';

function compressImageToDataUrl(file) {
  return new Promise((resolve) => {
    const reader = new FileReader();
    reader.onload = () => {
      const img = new Image();
      img.onload = () => {
        const maxSide = 900;
        let { width, height } = img;
        if (width > height && width > maxSide) {
          height = Math.round((height * maxSide) / width);
          width = maxSide;
        } else if (height > maxSide) {
          width = Math.round((width * maxSide) / height);
          height = maxSide;
        }
        const canvas = document.createElement('canvas');
        canvas.width = width;
        canvas.height = height;
        const ctx = canvas.getContext('2d');
        ctx.drawImage(img, 0, 0, width, height);
        resolve(canvas.toDataURL('image/jpeg', 0.82));
      };
      img.onerror = () => resolve(null);
      img.src = reader.result;
    };
    reader.onerror = () => resolve(null);
    reader.readAsDataURL(file);
  });
}

export function MemoriesScreen({
  palette,
  memories,
  onAddMemory,
  onUpdateMemory,
  onDeleteMemory,
  onContinue,
}) {
  const fileInputRef = useRef(null);
  const [pendingSrc, setPendingSrc] = useState(null);
  const [newCaption, setNewCaption] = useState('');
  const [newDate, setNewDate] = useState('');
  const [editing, setEditing] = useState(null);

  const openPicker = () => {
    if (fileInputRef.current) {
      fileInputRef.current.value = '';
      fileInputRef.current.click();
    }
  };

  const handleFileChange = async (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const dataUrl = await compressImageToDataUrl(file);
    if (dataUrl) {
      setPendingSrc(dataUrl);
      setNewCaption('');
      setNewDate('');
    }
  };

  const saveNewMemory = () => {
    if (!pendingSrc) return;
    onAddMemory(pendingSrc, newCaption, newDate);
    setPendingSrc(null);
  };

  return (
    <section className="stage" aria-label="Sweetest Memories">
      <FloatingHeartsAndPetals palette={palette} includePetals={false} includeHearts densityCount={16} />

      <input
        ref={fileInputRef}
        type="file"
        accept="image/*"
        style={{ display: 'none' }}
        onChange={handleFileChange}
      />

      <div className="stage-inner wide">
        <h2 className="section-title">Sweetest Memories</h2>
        <p className="muted-note">Moments worth keeping close forever</p>

        <div className="polaroid-grid">
          {memories.map((item) => (
            <div
              key={item.id}
              className="polaroid-wrap"
              style={{ transform: `rotate(${item.rotationDeg || 0}deg)` }}
            >
              <div className="washi-tape" />
              <button
                type="button"
                className="polaroid-card"
                onClick={() => setEditing({ ...item })}
                aria-label={`View memory: ${item.caption}`}
              >
                <img src={item.src} alt={item.caption} className="polaroid-photo" />
                <span className="polaroid-caption">{item.caption}</span>
                <span className="polaroid-date">{item.dateLabel}</span>
              </button>
            </div>
          ))}

          <div className="polaroid-wrap" style={{ transform: 'rotate(0deg)' }}>
            <button type="button" className="add-polaroid-card" onClick={openPicker}>
              <IconAddPhoto size={34} />
              <span
                style={{
                  fontFamily: 'var(--font-script)',
                  fontSize: '1.45rem',
                  color: 'var(--cream)',
                }}
              >
                Add a photo
              </span>
              <span className="muted-note" style={{ fontSize: '0.78rem' }}>
                Upload from your device
              </span>
            </button>
          </div>
        </div>

        <div className="btn-row" style={{ marginTop: 22 }}>
          <button type="button" className="btn-glass" onClick={openPicker}>
            <IconAddPhoto size={18} />
            <span>Add Photo</span>
          </button>
          <button type="button" className="btn-gold" onClick={onContinue}>
            <span>Read Letter</span>
            <IconArrowForward />
          </button>
        </div>
      </div>

      {/* Add Photo Caption Dialog */}
      {pendingSrc && (
        <div className="modal-backdrop" onClick={() => setPendingSrc(null)}>
          <div className="modal-card" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h2>Frame This Memory</h2>
              <button type="button" className="icon-circle-btn" onClick={() => setPendingSrc(null)} aria-label="Close">
                <IconClose />
              </button>
            </div>
            <div className="modal-scroll">
              <img
                src={pendingSrc}
                alt="New memory preview"
                style={{ width: '100%', maxHeight: 240, objectFit: 'cover', borderRadius: 14 }}
              />
              <div className="field-group">
                <label className="field-label" htmlFor="new-mem-caption">Caption</label>
                <input
                  id="new-mem-caption"
                  className="field-input"
                  value={newCaption}
                  onChange={(e) => setNewCaption(e.target.value)}
                  placeholder="e.g., Best coffee date ever"
                />
              </div>
              <div className="field-group">
                <label className="field-label" htmlFor="new-mem-date">Date or Moment</label>
                <input
                  id="new-mem-date"
                  className="field-input"
                  value={newDate}
                  onChange={(e) => setNewDate(e.target.value)}
                  placeholder="e.g., December 2026"
                />
              </div>
            </div>
            <div className="modal-footer">
              <button type="button" className="btn-glass" onClick={() => setPendingSrc(null)}>Cancel</button>
              <button type="button" className="btn-gold" onClick={saveNewMemory}>Save Polaroid</button>
            </div>
          </div>
        </div>
      )}

      {/* Lightbox & Edit Dialog */}
      {editing && (
        <div className="modal-backdrop" onClick={() => setEditing(null)}>
          <div className="modal-card light" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <button
                type="button"
                className="text-action-btn"
                style={{ color: '#A0324F' }}
                onClick={() => {
                  onDeleteMemory(editing.id);
                  setEditing(null);
                }}
                aria-label="Delete memory"
              >
                <IconDelete />
              </button>
              <h2 style={{ fontFamily: 'var(--font-script)', fontSize: '1.6rem' }}>Memory</h2>
              <button
                type="button"
                className="text-action-btn"
                onClick={() => setEditing(null)}
                aria-label="Close memory"
              >
                <IconClose />
              </button>
            </div>
            <div className="modal-scroll">
              <img
                src={editing.src}
                alt={editing.caption}
                style={{ width: '100%', maxHeight: 300, objectFit: 'cover', borderRadius: 10 }}
              />
              <div className="field-group">
                <label className="field-label" htmlFor="edit-mem-caption">Caption</label>
                <input
                  id="edit-mem-caption"
                  className="field-input"
                  value={editing.caption}
                  onChange={(e) => setEditing((prev) => ({ ...prev, caption: e.target.value }))}
                />
              </div>
              <div className="field-group">
                <label className="field-label" htmlFor="edit-mem-date">Date / Label</label>
                <input
                  id="edit-mem-date"
                  className="field-input"
                  value={editing.dateLabel}
                  onChange={(e) => setEditing((prev) => ({ ...prev, dateLabel: e.target.value }))}
                />
              </div>
            </div>
            <div className="modal-footer" style={{ borderColor: 'rgba(54,25,38,0.12)' }}>
              <button
                type="button"
                className="btn-gold"
                style={{ width: '100%' }}
                onClick={() => {
                  onUpdateMemory(editing.id, editing.caption, editing.dateLabel);
                  setEditing(null);
                }}
              >
                Save Caption
              </button>
            </div>
          </div>
        </div>
      )}
    </section>
  );
}
