import React, { useEffect, useRef, useState } from 'react';
import { CHAPTERS, getPaletteById, loadSavedConfig, saveConfig } from './data/defaults.js';
import { musicBox } from './utils/musicBox.js';
import { BokehBackdrop } from './components/Effects.jsx';
import { TopBar } from './components/TopBar.jsx';
import { GiftScreen } from './components/GiftScreen.jsx';
import { AnnouncementScreen } from './components/AnnouncementScreen.jsx';
import { CakeScreen } from './components/CakeScreen.jsx';
import { BalloonsScreen } from './components/BalloonsScreen.jsx';
import { MemoriesScreen } from './components/MemoriesScreen.jsx';
import { LetterScreen } from './components/LetterScreen.jsx';
import { FinaleScreen } from './components/FinaleScreen.jsx';
import { CustomiseModal } from './components/CustomiseModal.jsx';

export default function App() {
  const [config, setConfig] = useState(() => loadSavedConfig());
  const [chapterIndex, setChapterIndex] = useState(0);
  const [isGiftOpened, setIsGiftOpened] = useState(false);
  const [giftBurstId, setGiftBurstId] = useState(0);
  const [litCandles, setLitCandles] = useState([0, 1, 2, 3, 4]);
  const [hasMadeWish, setHasMadeWish] = useState(false);
  const [cakeBurstId, setCakeBurstId] = useState(0);
  const [poppedBalloons, setPoppedBalloons] = useState([]);
  const [revealedBalloon, setRevealedBalloon] = useState(null);
  const [isEnvelopeOpen, setIsEnvelopeOpen] = useState(false);
  const [typingToken, setTypingToken] = useState(0);
  const [isMusicOn, setIsMusicOn] = useState(false);
  const [showCustomise, setShowCustomise] = useState(false);

  const giftTimerRef = useRef(null);
  const palette = getPaletteById(config.paletteId);

  // Apply CSS custom properties whenever the palette changes
  useEffect(() => {
    const root = document.documentElement;
    root.style.setProperty('--deep-wine', palette.deepWine);
    root.style.setProperty('--wine-mid', palette.wineMid);
    root.style.setProperty('--wine-surface', palette.wineSurface);
    root.style.setProperty('--rose-pink', palette.rosePink);
    root.style.setProperty('--blush-pink', palette.blushPink);
    root.style.setProperty('--lavender', palette.lavender);
    root.style.setProperty('--cream', palette.cream);
    root.style.setProperty('--cream-muted', palette.creamMuted);
    root.style.setProperty('--soft-gold', palette.softGold);
    root.style.setProperty('--deep-gold', palette.deepGold);
    root.style.setProperty('--night-top', palette.nightSkyTop);
    root.style.setProperty('--night-bottom', palette.nightSkyBottom);
    const metaTheme = document.querySelector('meta[name="theme-color"]');
    if (metaTheme) metaTheme.setAttribute('content', palette.deepWine);
  }, [palette]);

  // Persist config changes locally
  useEffect(() => {
    saveConfig(config);
  }, [config]);

  // Pause/resume music when tab visibility changes
  useEffect(() => {
    const onVisibility = () => {
      if (document.hidden) musicBox.stop();
      else if (isMusicOn) musicBox.start();
    };
    document.addEventListener('visibilitychange', onVisibility);
    return () => {
      document.removeEventListener('visibilitychange', onVisibility);
    };
  }, [isMusicOn]);

  useEffect(() => {
    return () => {
      musicBox.stop();
      if (giftTimerRef.current) window.clearTimeout(giftTimerRef.current);
    };
  }, []);

  // Scroll smoothly to top on chapter switch
  useEffect(() => {
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }, [chapterIndex]);

  const goNext = () => setChapterIndex((i) => Math.min(i + 1, CHAPTERS.length - 1));
  const goBack = () => setChapterIndex((i) => Math.max(i - 1, 0));

  const toggleMusic = () => {
    setIsMusicOn((prev) => {
      const next = !prev;
      if (next) musicBox.start();
      else musicBox.stop();
      return next;
    });
  };

  const handleOpenGift = () => {
    if (isGiftOpened) {
      goNext();
      return;
    }
    setIsGiftOpened(true);
    setGiftBurstId((n) => n + 1);
    giftTimerRef.current = window.setTimeout(() => {
      setChapterIndex((idx) => (idx === 0 ? 1 : idx));
    }, 1850);
  };

  const handleBlowCandle = (idx) => {
    setLitCandles((prev) => {
      if (!prev.includes(idx)) return prev;
      const next = prev.filter((c) => c !== idx);
      if (next.length === 0) {
        setHasMadeWish(true);
        setCakeBurstId((n) => n + 1);
      }
      return next;
    });
  };

  const handleMakeWish = () => {
    if (litCandles.length === 0) return;
    setLitCandles([]);
    setHasMadeWish(true);
    setCakeBurstId((n) => n + 1);
  };

  const handleRelight = () => {
    setLitCandles([0, 1, 2, 3, 4]);
    setHasMadeWish(false);
  };

  const handlePopBalloon = (idx) => {
    setPoppedBalloons((prev) => (prev.includes(idx) ? prev : [...prev, idx]));
    setRevealedBalloon(idx);
  };

  const handleAddMemory = (src, caption, dateLabel) => {
    const tilts = [-2.6, 2.2, -1.8, 2.9, -1.2, 1.7];
    setConfig((prev) => ({
      ...prev,
      memories: [
        ...prev.memories,
        {
          id: `mem_${Date.now()}_${Math.random().toString(36).slice(2, 6)}`,
          src,
          caption: caption.trim() || 'A moment worth keeping',
          dateLabel: dateLabel.trim() || 'Special Day',
          rotationDeg: tilts[prev.memories.length % tilts.length],
        },
      ],
    }));
  };

  const handleUpdateMemory = (id, caption, dateLabel) => {
    setConfig((prev) => ({
      ...prev,
      memories: prev.memories.map((m) =>
        m.id === id
          ? {
              ...m,
              caption: caption.trim() || m.caption,
              dateLabel: dateLabel.trim() || m.dateLabel,
            }
          : m
      ),
    }));
  };

  const handleDeleteMemory = (id) => {
    setConfig((prev) => ({
      ...prev,
      memories: prev.memories.filter((m) => m.id !== id),
    }));
  };

  const handleReplay = () => {
    if (giftTimerRef.current) window.clearTimeout(giftTimerRef.current);
    setChapterIndex(0);
    setIsGiftOpened(false);
    setLitCandles([0, 1, 2, 3, 4]);
    setHasMadeWish(false);
    setPoppedBalloons([]);
    setRevealedBalloon(null);
    setIsEnvelopeOpen(false);
  };

  const chapterId = CHAPTERS[chapterIndex].id;

  return (
    <div className="app-shell">
      <BokehBackdrop palette={palette} nightMode={chapterId === 'finale'} />

      <TopBar
        chapterIndex={chapterIndex}
        isMusicOn={isMusicOn}
        onBack={goBack}
        onSelectChapter={setChapterIndex}
        onToggleMusic={toggleMusic}
        onOpenCustomise={() => setShowCustomise(true)}
      />

      <main>
        {chapterId === 'gift' && (
          <GiftScreen
            key="gift"
            palette={palette}
            recipientName={config.recipientName}
            isOpened={isGiftOpened}
            burstId={giftBurstId}
            onOpenGift={handleOpenGift}
          />
        )}

        {chapterId === 'announcement' && (
          <AnnouncementScreen
            key="announcement"
            palette={palette}
            recipientName={config.recipientName}
            greetingNote={config.greetingNote}
            onContinue={goNext}
          />
        )}

        {chapterId === 'cake' && (
          <CakeScreen
            key="cake"
            palette={palette}
            recipientName={config.recipientName}
            litCandles={litCandles}
            hasMadeWish={hasMadeWish}
            burstId={cakeBurstId}
            onBlowCandle={handleBlowCandle}
            onMakeWish={handleMakeWish}
            onRelight={handleRelight}
            onContinue={goNext}
          />
        )}

        {chapterId === 'balloons' && (
          <BalloonsScreen
            key="balloons"
            palette={palette}
            messages={config.balloonMessages}
            poppedBalloons={poppedBalloons}
            revealedBalloon={revealedBalloon}
            onPopBalloon={handlePopBalloon}
            onDismissMessage={() => setRevealedBalloon(null)}
            onReset={() => {
              setPoppedBalloons([]);
              setRevealedBalloon(null);
            }}
            onContinue={goNext}
          />
        )}

        {chapterId === 'memories' && (
          <MemoriesScreen
            key="memories"
            palette={palette}
            memories={config.memories}
            onAddMemory={handleAddMemory}
            onUpdateMemory={handleUpdateMemory}
            onDeleteMemory={handleDeleteMemory}
            onContinue={goNext}
          />
        )}

        {chapterId === 'letter' && (
          <LetterScreen
            key="letter"
            palette={palette}
            recipientName={config.recipientName}
            letterBody={config.letterBody}
            senderSignOff={config.senderSignOff}
            isEnvelopeOpen={isEnvelopeOpen}
            typingToken={typingToken}
            onOpenEnvelope={() => {
              setIsEnvelopeOpen(true);
              setTypingToken((t) => t + 1);
            }}
            onReplayTyping={() => setTypingToken((t) => t + 1)}
            onSaveLetter={(body, signOff) => {
              setConfig((prev) => ({
                ...prev,
                letterBody: body.trim() || prev.letterBody,
                senderSignOff: signOff.trim() || prev.senderSignOff,
              }));
              setTypingToken((t) => t + 1);
            }}
            onContinue={goNext}
          />
        )}

        {chapterId === 'finale' && (
          <FinaleScreen
            key="finale"
            palette={palette}
            recipientName={config.recipientName}
            senderSignOff={config.senderSignOff}
            onReplay={handleReplay}
            onOpenCustomise={() => setShowCustomise(true)}
          />
        )}
      </main>

      {showCustomise && (
        <CustomiseModal
          config={config}
          onPreviewPalette={(id) => setConfig((prev) => ({ ...prev, paletteId: id }))}
          onSave={(partial) => {
            setConfig((prev) => ({ ...prev, ...partial }));
            setTypingToken((t) => t + 1);
          }}
          onClose={() => setShowCustomise(false)}
        />
      )}
    </div>
  );
}
