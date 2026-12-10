# Engagement Invitation — Swapnil & Riya

A premium, interactive, mobile-first HTML invitation designed to be shared on WhatsApp.

## Files

```
invitation/
├── index.html          # the invitation (self-contained CSS + JS)
└── assets/             # add your media here
    ├── photo1.jpg      # first couple photo  (optional)
    ├── photo2.jpg      # second couple photo (optional)
    ├── music.mp3       # background music    (optional)
    └── preview.jpg     # 1200x630 social preview for WhatsApp (optional)
```

## Quick customisation

Open `index.html` and edit the `CONFIG` object near the bottom of the file:

```js
const CONFIG = {
  eventISO: "2026-12-13T17:00:00+05:30",
  eventEndISO: "2026-12-13T23:00:00+05:30",
  title: "Engagement of Swapnil & Riya",
  dateText: "Sunday, 13 December 2026",
  timeText: "5:00 PM",
  venueName: "Amivadi Banquet Hall",
  venueAddress: "Amivadi Banquet Hall, 1st Floor, Opposite Don Bosco High School, Chandavarkar Road, Borivali West, Mumbai - 400092",
  mapQuery: "Amivadi Banquet Hall, Chandavarkar Road, Borivali West, Mumbai 400092",
  whatsappNumber: "919999999999"   // <-- change to the number that receives RSVPs
};
```

Also update the text in the `<title>`, `<meta>` and the visible card if anything changes.

## Add your photos

Drop them into `assets/` with these exact names:

- `assets/photo1.jpg`
- `assets/photo2.jpg`

The frames fall back to an elegant monogram placeholder automatically if the images are missing.

## Add background music (optional)

Place an MP3 at `assets/music.mp3`. The music button hides itself if no file is found.

## Share on WhatsApp

Two options:

1. **Best — host it and share the link** (WhatsApp shows a rich preview):
   - GitHub Pages, Netlify, Vercel, or any static host.
   - For GitHub Pages: repo → Settings → Pages → deploy from branch `main`, folder `/` (or `/invitation`).
   - URL will look like `https://<user>.github.io/<repo>/invitation/`.

2. **Send the file directly** — WhatsApp → attach → Document → `index.html`.
   The recipient opens it in a browser. Photos/music will not load unless the
   `assets/` folder is sent too, so hosting is recommended.

## What's interactive

- Tap-to-open intro cover with monogram
- Falling petals animation
- Live countdown to the event
- Add to Calendar (downloads `.ics`)
- Get Directions (Google Maps)
- Share button (native share sheet / WhatsApp fallback)
- RSVP buttons that pre-fill a WhatsApp message
- Music toggle
- Scroll-reveal animations and back-to-top
- Respects `prefers-reduced-motion`
