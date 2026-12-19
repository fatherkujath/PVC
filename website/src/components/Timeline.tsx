import { useRef } from 'react';
import { gsap } from 'gsap';
import { useGSAP } from '@gsap/react';
import { ScrollTrigger } from 'gsap/ScrollTrigger';
import { story } from '../content';

gsap.registerPlugin(ScrollTrigger, useGSAP);

/** The church's story as a horizontal trail: the section pins and scrolling walks you across the years. */
export default function Timeline() {
  const ref = useRef<HTMLElement>(null);
  const track = useRef<HTMLDivElement>(null);

  useGSAP(
    () => {
      const mm = gsap.matchMedia();
      mm.add('(min-width: 900px) and (prefers-reduced-motion: no-preference)', () => {
        const el = track.current!;
        const distance = () => el.scrollWidth - window.innerWidth;
        const tween = gsap.to(el, {
          x: () => -distance(),
          ease: 'none',
          scrollTrigger: { trigger: ref.current, start: 'top top', end: () => `+=${distance()}`, pin: true, scrub: 0.6, invalidateOnRefresh: true }
        });
        gsap.to('.trail__progress', { scaleX: 1, ease: 'none', scrollTrigger: { trigger: ref.current, start: 'top top', end: () => `+=${distance()}`, scrub: true } });
        gsap.utils.toArray<HTMLElement>('.trail__stop').forEach(stop => {
          gsap.from(stop.querySelector('.trail__year'), {
            yPercent: 40,
            opacity: 0.15,
            ease: 'power2.out',
            scrollTrigger: { trigger: stop, containerAnimation: tween, start: 'left 85%', end: 'left 45%', scrub: true }
          });
        });
      });
    },
    { scope: ref }
  );

  return (
    <section className="trail" ref={ref}>
      <div className="trail__track" ref={track}>
        <div className="trail__intro">
          <p className="eyebrow eyebrow--light">Our story</p>
          <h2 className="display">
            Thirty years <em>in the valley.</em>
          </h2>
          <p>From seventy people in a bank lobby to a church family that reaches around the world.</p>
          <span className="trail__hint" aria-hidden="true">Scroll ⟶</span>
        </div>
        {story.map(s => (
          <article className="trail__stop" key={s.year}>
            <p className="trail__year">{s.year}</p>
            <h3>{s.title}</h3>
            <p>{s.body}</p>
          </article>
        ))}
      </div>
      <div className="trail__bar" aria-hidden="true">
        <span className="trail__progress" />
      </div>
    </section>
  );
}
