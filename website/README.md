# Pine Valley Church site

Rebuild of pinevalleychurch.com: Vite + React + TypeScript, GSAP (ScrollTrigger) + Lenis for motion,
and a few React Bits components (Topography, PixelSnow, CircularText, CurvedLoop, CountUp) in `src/bits`.

```bash
npm install
npm run fetch-images   # copies photos from the live pinevalleychurch.com into public/images
npm run dev            # http://localhost:5180
npm run build
```

- All copy, links, service times, staff, sermons and events live in `src/content.ts`.
- URLs match the old site (`/about/who-we-are`, `/connect/im-new`, `/ministries/children`, ...) so existing links keep working.
- Ministry pages are data-driven: add one to `ministries` in `content.ts` and it gets a page at `/ministries/<slug>`.
- Sermons and events are static lists for now (the old site pulled them from Supabase and YouTube).
- The contact/prayer form opens an email to the office (`src/lib/submit.ts`); swap in a form service to deliver directly.
- Photos fall back to a pine-green panel when a file is missing, so the site works before `fetch-images` runs.
