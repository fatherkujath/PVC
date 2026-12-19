import { useRef, type ReactNode, type ElementType } from 'react';
import { gsap } from 'gsap';
import { ScrollTrigger } from 'gsap/ScrollTrigger';
import { useGSAP } from '@gsap/react';

gsap.registerPlugin(ScrollTrigger, useGSAP);

/** Fades and lifts every direct child marked [data-reveal] as the group scrolls into view. */
export default function Reveal({
  children,
  as: Tag = 'div',
  className,
  stagger = 0.09,
  y = 40
}: {
  children: ReactNode;
  as?: ElementType;
  className?: string;
  stagger?: number;
  y?: number;
}) {
  const ref = useRef<HTMLElement>(null);
  useGSAP(
    () => {
      const items = ref.current?.querySelectorAll('[data-reveal]');
      if (!items?.length || window.matchMedia('(prefers-reduced-motion: reduce)').matches) return;
      gsap.from(items, {
        y,
        opacity: 0,
        duration: 1.1,
        ease: 'expo.out',
        stagger,
        scrollTrigger: { trigger: ref.current, start: 'top 85%', once: true }
      });
    },
    { scope: ref }
  );
  return (
    <Tag ref={ref} className={className}>
      {children}
    </Tag>
  );
}
