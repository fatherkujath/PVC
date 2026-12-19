import { Link } from 'react-router-dom';
import { nextSteps } from '../content';
import PageHero from '../components/PageHero';
import Reveal from '../components/Reveal';
import Verse from '../components/Verse';

export default function NextSteps() {
  return (
    <>
      <PageHero eyebrow="Your journey · Your pace" title={['There’s always', <>a <em>next step.</em></>]} lead="Whether you’re thinking about following Jesus, just said yes, are new to Pine Valley, or have been here for years, there’s a step that fits." />
      <section className="section section--tight">
        <div className="wrap wrap--narrow">
          <Verse text="Draw near to God and He will draw near to you." cite="James 4:8" />
        </div>
      </section>
      <section className="section section--flush">
        <div className="wrap">
          <Reveal className="paths__grid" stagger={0.06}>
            {nextSteps.map((s, i) => {
              const inner = (
                <>
                  <span className="path__n">0{i + 1}</span>
                  <span className="path__label">{s.title}</span>
                  <span className="path__body">{s.body}</span>
                  <span className="path__arrow" aria-hidden="true">↗</span>
                </>
              );
              return s.to ? (
                <Link to={s.to} className="path" key={s.title} data-reveal>{inner}</Link>
              ) : (
                <a href={s.href} className="path" key={s.title} target="_blank" rel="noopener noreferrer" data-reveal>{inner}</a>
              );
            })}
          </Reveal>
        </div>
      </section>
    </>
  );
}
