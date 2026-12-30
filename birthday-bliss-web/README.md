# Birthday Bliss — Web Version

A self-contained, responsive **React + Vite** interactive birthday surprise website featuring deep wine, rose pink, lavender, cream, and soft gold themes. No login, backend, Firebase, or API keys required.

## Included Assets
All photographs and fonts are bundled locally inside `public/`:
- `public/assets/` — Cake artwork, three aesthetic Polaroid memories, and favicon
- `public/fonts/` — `Playfair Display`, `Dancing Script`, and `Plus Jakarta Sans`

## Run Locally
```bash
cd birthday-bliss-web
npm install
npm run dev
```
Open the local URL printed by Vite in your browser.

## Free Static Hosting on Netlify

### Option A: Drag & Drop
1. Inside `birthday-bliss-web/`, run:
   ```bash
   npm install
   npm run build
   ```
2. Open [app.netlify.com/drop](https://app.netlify.com/drop).
3. Drag and drop the generated `dist/` folder onto the page.
4. Share your free live link!

### Option B: Deploy from GitHub
1. Push this repository (or just the `birthday-bliss-web/` folder) to GitHub.
2. In Netlify, choose **Add new site → Import an existing project**.
3. If using the full repo, set **Base directory** to `birthday-bliss-web`.
4. Netlify auto-detects `netlify.toml` (`npm run build`, publish `dist`).
5. Click **Deploy site**.

## Features
1. Opening animated 3D velvet gift box with light beam, confetti, and floating hearts
2. Blooming birthday announcement with floating petals, sparkles, and frosted card
3. Interactive three-tier cake with glowing flickering candles, smoke wisps, and Make a Wish confetti
4. Six poppable floating balloons revealing personalised birthday notes
5. Polaroid-style memories wall with real photo uploads (saved locally in browser `localStorage`) and caption/date editor
6. Wax-sealed 3D envelope with typewriter animation and inline editable birthday letter
7. Fireworks finale with floating hearts, confetti cannon, and Replay button
8. Optional synthesized music-box birthday lullaby (Web Audio API) with mute/unmute toggle
9. Personalise panel for recipient name, sign-off, greeting, letter, balloon messages, and four colour themes
