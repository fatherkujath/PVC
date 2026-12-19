import { distinctives, foursquare, tenets } from '../content';
import PageHero from '../components/PageHero';
import Reveal from '../components/Reveal';
import SplitHeading from '../components/SplitHeading';
import Verse from '../components/Verse';
import Ridge from '../components/Ridge';

export default function Beliefs() {
  return (
    <>
      <PageHero eyebrow="Foundation of faith" title={['What we', <em key="e">believe.</em>]} image="hero-believe.jpg" />
      <section className="section section--tight">
        <div className="wrap wrap--narrow">
          <Verse text="Jesus Christ is the same yesterday, today, and forever." cite="Hebrews 13:8 (NKJV)" />
        </div>
      </section>

      <section className="section section--flush">
        <div className="wrap split2">
          <div>
            <p className="eyebrow">Our foundation</p>
            <SplitHeading className="display" lines={['A Foursquare', <em key="e">church.</em>]} />
            <Reveal>
              <p className="lead" data-reveal>{foursquare.intro}</p>
              <p data-reveal>{foursquare.body}</p>
            </Reveal>
          </div>
          <Reveal className="square" stagger={0.12}>
            {foursquare.roles.map((r, i) => (
              <div className="square__cell" key={r} data-reveal>
                <span>0{i + 1}</span>
                <p>Jesus, our</p>
                <strong>{r}</strong>
              </div>
            ))}
          </Reveal>
        </div>
      </section>

      <Ridge from="var(--snow)" to="var(--night)" />
      <section className="section section--night">
        <div className="wrap">
          <div className="section__head">
            <p className="eyebrow eyebrow--light">Global distinctives</p>
            <SplitHeading className="display" lines={['What makes', <>Foursquare <em>distinct.</em></>]} />
            <p className="muted-light">Agreed together by the global Foursquare family in 2012. Whether meeting outdoors, in a gym, a tent or a complex, we worship the same God and hold the same values.</p>
          </div>
          <Reveal className="cards cards--dark cards--3" stagger={0.07}>
            {distinctives.map((d, i) => (
              <div className="card" key={d.title} data-reveal>
                <p className="card__meta">0{i + 1}</p>
                <h3>{d.title}</h3>
                <p>{d.body}</p>
              </div>
            ))}
          </Reveal>
        </div>
      </section>
      <Ridge from="var(--night)" to="var(--snow)" />

      <section className="section">
        <div className="wrap wrap--mid">
          <p className="eyebrow">Our tenets</p>
          <SplitHeading className="display" lines={['What we', <em key="e">hold to.</em>]} />
          <Reveal as="ol" className="tenets" stagger={0.06}>
            {tenets.map((t, i) => (
              <li key={i} data-reveal>
                <span>{String(i + 1).padStart(2, '0')}</span>
                {t}
              </li>
            ))}
          </Reveal>
        </div>
      </section>
    </>
  );
}
