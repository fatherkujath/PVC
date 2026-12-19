import { baptism, church } from '../content';
import PageHero from '../components/PageHero';
import Reveal from '../components/Reveal';
import SplitHeading from '../components/SplitHeading';
import Btn from '../components/Btn';

export default function Baptism() {
  return (
    <>
      <PageHero eyebrow="A public declaration" title={['Baptism.']} lead="An outward expression of an inward decision to follow Jesus." />
      <section className="section">
        <div className="wrap split2 split2--top">
          <div>
            <p className="eyebrow">Why be baptized?</p>
            <SplitHeading className="display" lines={['Following', <>Jesus’ <em>example.</em></>]} />
          </div>
          <Reveal>
            <p className="lead" data-reveal>{baptism.why}</p>
            <p className="muted" data-reveal>{baptism.whyRefs}</p>
          </Reveal>
        </div>
      </section>
      <section className="section section--stone">
        <div className="wrap">
          <p className="eyebrow">What it symbolizes</p>
          <SplitHeading className="display" lines={[<>Three <em>declarations.</em></>]} />
          <Reveal className="cards cards--3" stagger={0.08}>
            {baptism.symbols.map(s => (
              <div className="card card--big" key={s.ref} data-reveal>
                <p className="card__meta">{s.ref}</p>
                <h3>{s.body}</h3>
              </div>
            ))}
          </Reveal>
        </div>
      </section>
      <section className="section">
        <div className="wrap wrap--mid">
          <p className="eyebrow">Good questions</p>
          <div className="faq">
            {baptism.faq.map(f => (
              <details key={f.q}>
                <summary>{f.q}</summary>
                <p>{f.a}</p>
              </details>
            ))}
          </div>
          <div className="blk cta">
            <div>
              <h2 className="h2">Ready to take the plunge?</h2>
              <p>Reach out to the church office and we’ll help you prepare.</p>
            </div>
            <Btn href={`mailto:${church.email}?subject=${encodeURIComponent('Baptism request')}`} variant="light">Request baptism</Btn>
          </div>
        </div>
      </section>
    </>
  );
}
