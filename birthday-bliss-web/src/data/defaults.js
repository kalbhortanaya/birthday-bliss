export const CHAPTERS = [
  { id: 'gift', label: 'Gift' },
  { id: 'announcement', label: 'Celebrate' },
  { id: 'cake', label: 'Wish' },
  { id: 'balloons', label: 'Balloons' },
  { id: 'memories', label: 'Memories' },
  { id: 'letter', label: 'Letter' },
  { id: 'finale', label: 'Finale' },
];

export const PALETTES = [
  {
    id: 'velvet_wine',
    label: 'Velvet Wine',
    deepWine: '#280A19',
    wineMid: '#4B1230',
    wineSurface: '#3A1025',
    rosePink: '#EB7FA3',
    blushPink: '#F7C3D4',
    lavender: '#CBB6FF',
    cream: '#FFF7EE',
    creamMuted: '#EAD9CF',
    softGold: '#F5CA7B',
    deepGold: '#C99342',
    nightSkyTop: '#190612',
    nightSkyBottom: '#47122D',
  },
  {
    id: 'rose_quartz',
    label: 'Rose Quartz',
    deepWine: '#341221',
    wineMid: '#61243E',
    wineSurface: '#4A1B30',
    rosePink: '#F59BB8',
    blushPink: '#FDD6E2',
    lavender: '#E0CCF7',
    cream: '#FFFAF6',
    creamMuted: '#F0DFE4',
    softGold: '#F3D299',
    deepGold: '#C79B5A',
    nightSkyTop: '#210A15',
    nightSkyBottom: '#5A213A',
  },
  {
    id: 'midnight_lavender',
    label: 'Midnight Lavender',
    deepWine: '#1B102E',
    wineMid: '#3B215E',
    wineSurface: '#2B1847',
    rosePink: '#E091EB',
    blushPink: '#F2CCF7',
    lavender: '#BEB0FF',
    cream: '#FAF6FF',
    creamMuted: '#E2D8F2',
    softGold: '#F6D28B',
    deepGold: '#C6994C',
    nightSkyTop: '#100820',
    nightSkyBottom: '#331A54',
  },
  {
    id: 'golden_dusk',
    label: 'Golden Dusk',
    deepWine: '#2A1116',
    wineMid: '#582329',
    wineSurface: '#40191F',
    rosePink: '#F39386',
    blushPink: '#FAC9C0',
    lavender: '#D7B5CC',
    cream: '#FFF6EB',
    creamMuted: '#EEDACE',
    softGold: '#F9C562',
    deepGold: '#CA8C32',
    nightSkyTop: '#1A090D',
    nightSkyBottom: '#4C1C23',
  },
];

export const getPaletteById = (id) =>
  PALETTES.find((p) => p.id === id) || PALETTES[0];

export const DEFAULT_CONFIG = {
  recipientName: 'Hritik',
  senderSignOff: 'With all my heart',
  paletteId: 'velvet_wine',
  greetingNote:
    'Here’s to another radiant year of laughter, late-night talks, soft golden sunsets, and dreams turning real. Today belongs completely to you.',
  balloonMessages: [
    'Your smile has a quiet magic that lights up every single room you walk into.',
    'May this year bring adventures that leave you breathless and mornings that feel calm.',
    'Thank you for being effortlessly kind, endlessly thoughtful, and wonderfully you.',
    'Wishing you warm coffee, golden skies, good music, and zero reasons to rush.',
    'Every ordinary moment feels a little more special when shared with you.',
    'Keep dreaming big — the very best chapters of your story are still ahead!',
  ],
  letterBody:
    'My dearest Hritik,\n\n' +
    'Happy Birthday! I wanted to make a quiet little corner of the world just for you today — something soft, warm, and filled with everything that reminds me of how bright you make life.\n\n' +
    'Thank you for the laughs that come easy, the warmth you carry so naturally, and the way you make even simple days feel like memories worth framing.\n\n' +
    'May this new chapter wrap you in good health, unexpected joys, deep peace, and dreams that unfold even more beautifully than you imagined.\n\n' +
    'Never forget how truly cherished you are — today and on every ordinary day in between.',
  memories: [
    {
      id: 'mem_sunset',
      caption: 'Chasing lavender & gold skies',
      dateLabel: 'Golden Hour',
      src: './assets/img_memory_sunset.jpg',
      rotationDeg: -2.8,
    },
    {
      id: 'mem_sparklers',
      caption: 'Sparklers & midnight wishes',
      dateLabel: 'Favorite Night',
      src: './assets/img_memory_sparklers.jpg',
      rotationDeg: 2.4,
    },
    {
      id: 'mem_flowers',
      caption: 'Soft blooms & handwritten notes',
      dateLabel: 'Always Cherished',
      src: './assets/img_memory_flowers.jpg',
      rotationDeg: -1.6,
    },
  ],
};

export const STORAGE_KEY = 'birthday_bliss_web_config_v1';

export function loadSavedConfig() {
  try {
    const raw = window.localStorage.getItem(STORAGE_KEY);
    if (!raw) return DEFAULT_CONFIG;
    const parsed = JSON.parse(raw);
    return {
      recipientName: parsed.recipientName?.trim() || DEFAULT_CONFIG.recipientName,
      senderSignOff: parsed.senderSignOff?.trim() || DEFAULT_CONFIG.senderSignOff,
      paletteId: getPaletteById(parsed.paletteId).id,
      greetingNote: parsed.greetingNote?.trim() || DEFAULT_CONFIG.greetingNote,
      letterBody: parsed.letterBody?.trim() || DEFAULT_CONFIG.letterBody,
      balloonMessages:
        Array.isArray(parsed.balloonMessages) && parsed.balloonMessages.length === 6
          ? parsed.balloonMessages.map((m, i) => m?.trim() || DEFAULT_CONFIG.balloonMessages[i])
          : DEFAULT_CONFIG.balloonMessages,
      memories: Array.isArray(parsed.memories) ? parsed.memories : DEFAULT_CONFIG.memories,
    };
  } catch {
    return DEFAULT_CONFIG;
  }
}

export function saveConfig(config) {
  try {
    window.localStorage.setItem(STORAGE_KEY, JSON.stringify(config));
  } catch {
    // Gracefully ignore storage quota / privacy mode errors
  }
}
