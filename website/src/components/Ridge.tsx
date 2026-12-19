import { useRef } from 'react';
import { gsap } from 'gsap';
import { useGSAP } from '@gsap/react';
import { ScrollTrigger } from 'gsap/ScrollTrigger';

gsap.registerPlugin(ScrollTrigger, useGSAP);

const LAYERS = [
  'M0 120 L0 70 L90 38 L170 66 L260 18 L340 58 L430 30 L520 72 L610 26 L700 60 L790 14 L880 54 L960 34 L1050 70 L1140 22 L1230 58 L1320 36 L1440 64 L1440 120 Z',
  'M0 120 L0 84 L110 56 L200 80 L300 44 L390 78 L480 50 L580 86 L680 48 L770 82 L860 52 L960 88 L1060 46 L1160 80 L1250 58 L1350 84 L1440 60 L1440 120 Z',
  'M0 120 L0 98 L130 78 L240 100 L360 74 L470 98 L600 80 L720 102 L840 76 L950 100 L1080 82 L1200 104 L1320 80 L1440 96 L1440 120 Z'
];

/**
 * Three ridgelines that slide at different speeds as they pass, like walking past a range.
 * `from` is the colour of the section above, `to` the section below.
 */
export default function Ridge({ from = 'var(--snow)', to = 'var(--night)', flip = false }: { from?: string; to?: string; flip?: boolean }) {
  const ref = useRef<HTMLDivElement>(null);
  useGSAP(
    () => {
      if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) return;
      gsap.utils.toArray<SVGPathElement>('.ridge__layer').forEach((layer, i) => {
        gsap.fromTo(layer, { xPercent: -2 - i * 1.5 }, { xPercent: 2 + i * 1.5, ease: 'none', scrollTrigger: { trigger: ref.current, start: 'top bottom', end: 'bottom top', scrub: true } });
      });
    },
    { scope: ref }
  );
  return (
    <div ref={ref} className={`ridge ${flip ? 'ridge--flip' : ''}`} style={{ background: from }} aria-hidden="true">
      <svg viewBox="0 0 1440 120" preserveAspectRatio="none">
        <path className="ridge__layer" d={LAYERS[0]} fill={to} opacity="0.35" />
        <path className="ridge__layer" d={LAYERS[1]} fill={to} opacity="0.6" />
        <path className="ridge__layer" d={LAYERS[2]} fill={to} />
      </svg>
    </div>
  );
}
