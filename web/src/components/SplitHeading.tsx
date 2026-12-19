import { useRef, type ElementType, type ReactNode } from 'react';
import { gsap } from 'gsap';
import { useGSAP } from '@gsap/react';
import { ScrollTrigger } from 'gsap/ScrollTrigger';

gsap.registerPlugin(ScrollTrigger, useGSAP);

/**
 * A display heading whose lines rise out of a mask. Pass lines as an array; each can hold
 * inline markup such as <em>. Animates on mount (immediate) or when scrolled into view.
 */
export default function SplitHeading({
  lines,
  as: Tag = 'h2',
  className = '',
  immediate = false,
  delay = 0
}: {
  lines: ReactNode[];
  as?: ElementType;
  className?: string;
  immediate?: boolean;
  delay?: number;
}) {
  const ref = useRef<HTMLElement>(null);
  useGSAP(
    () => {
      if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) return;
      gsap.from(ref.current!.querySelectorAll('.split__inner'), {
        yPercent: 115,
        rotate: 2,
        duration: 1.3,
        ease: 'expo.out',
        stagger: 0.1,
        delay,
        ...(immediate ? {} : { scrollTrigger: { trigger: ref.current, start: 'top 88%', once: true } })
      });
    },
    { scope: ref }
  );
  return (
    <Tag ref={ref} className={`split ${className}`}>
      {lines.map((line, i) => (
        <span className="split__line" key={i}>
          <span className="split__inner">{line}</span>
        </span>
      ))}
    </Tag>
  );
}
