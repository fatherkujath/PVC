import { sermons } from '../content';
import PageHero from '../components/PageHero';
import SermonPlayer from '../components/SermonPlayer';
import Reveal from '../components/Reveal';

export default function Sermons() {
  const [first, ...rest] = sermons;
  return (
    <>
      <PageHero eyebrow="Media" title={['Sermons.']} lead="Catch up on recent messages from Pine Valley Church. The 10:30 Sunday service streams live." to="var(--night)" />
      <section className="section section--night section--flushtop">
        <div className="wrap">
          <SermonPlayer id={first.id} title={first.title} date={first.date} big />
          <Reveal className="sermons" stagger={0.04}>
            {rest.map(s => (
              <div data-reveal key={s.id}>
                <SermonPlayer {...s} />
              </div>
            ))}
          </Reveal>
        </div>
      </section>
    </>
  );
}
