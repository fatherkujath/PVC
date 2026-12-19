// Copies the photos from the current pinevalleychurch.com build into public/images.
// Run once on a machine that can reach pinevalleychurch.com:  npm run fetch-images
import { mkdir, writeFile } from 'node:fs/promises';

const SITE = 'https://pinevalleychurch.com';
const files = {
  'hero-bg.jpg': '/assets/hero-bg-44vFPmeN.jpg',
  'logo.png': '/assets/pvc-logo-CPzVh4eg.png',
  'give-qr.png': '/assets/give-qr-C1xXcYJn.png',
  'healing-room-hero.jpg': '/assets/healing-room-hero-DAmMhVqG.jpg',
  'hero-believe.jpg': '/assets/hero-believe-DsDxQKOR.jpg',
  'hero-leadership.jpg': '/assets/hero-leadership-dRAv5lVo.jpg',
  'hero-our-story.jpg': '/assets/hero-our-story-CRZBmRAa.jpg',
  'hero-who-we-are.jpg': '/assets/hero-who-we-are-DXA61WsH.jpg',
  'know-god-hero.jpg': '/assets/know-god-hero-DrA6j7B7.jpg',
  'mens-hero.jpg': '/assets/mens-hero-CLacJRsP.jpg',
  'missions-hero.jpg': '/assets/missions-hero-B5gEjAWp.jpg',
  'sermon-bg.jpg': '/assets/sermon-bg-DtyDRKlK.jpg',
  'what-we-believe-hero.jpg': '/images/what-we-believe-hero.jpg',
  'staff/jill-shocklee.jpg': '/images/staff/jill-shocklee.jpg',
  'staff/andy-anna-kujath.jpg': '/images/staff/andy-anna-kujath.jpg',
  'staff/lauren-grumke.jpg': '/images/staff/lauren-grumke.jpg',
  'staff/julie-pope.jpg': '/images/staff/julie-pope.jpg',
  'staff/mara-kalow.jpg': '/images/staff/mara-kalow.jpg',
  'staff/linda-walter.jpg': '/images/staff/linda-walter.jpg',
  'staff/terry-prothero.jpg': '/images/staff/terry-prothero.jpg',
  'staff/lisa-prothero.jpg': '/images/staff/lisa-prothero.jpg',
  'staff/dan-kinney.jpg': '/images/staff/dan-kinney.jpg',
  'staff/clara-johnson.jpg': '/images/staff/clara-johnson.jpg'
};

await mkdir(new URL('../public/images/staff/', import.meta.url), { recursive: true });
for (const [local, remote] of Object.entries(files)) {
  const res = await fetch(SITE + remote);
  const type = res.headers.get('content-type') ?? '';
  if (!res.ok || type.includes('text/html')) {
    console.warn(`skip ${remote}: HTTP ${res.status} ${type}`);
    continue;
  }
  await writeFile(new URL(`../public/images/${local}`, import.meta.url), Buffer.from(await res.arrayBuffer()));
  console.log(`saved public/images/${local}`);
}
