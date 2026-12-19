import { lazy, Suspense } from 'react';
import { church, knowGod, prayer } from '../content';
import Reveal from '../components/Reveal';
import SplitHeading from '../components/SplitHeading';
import Btn from '../components/Btn';
import Ridge from '../components/Ridge';

const Topography = lazy(() => import('../bits/Topography'));

export default function KnowGod() {
  return (
    <>
      <section className="kg-hero">
        <div className="kg-hero__topo" aria-hidden="true">
          <Suspense fallback={null}>
            <Topography color="#e3b23c" lineCount={30} speed={0.18} tilt={30} elevation={1.3} glow={0.5} fog={0.45} opacity={0.7} mouseInteraction hoverEffect="lift" clickEffect="peak" intro />
          </Suspense>
        </div>
        <div className="wrap kg-hero__inner">
          <p className="eyebrow eyebrow--light">The best decision you’ll ever make</p>
          <SplitHeading as="h1" immediate className="phero__title" lines={['Know', <em key="e">God.</em>]} />
          <p className="phero__lead">Saying yes to Jesus is the best decision you will ever make. It doesn’t only change your life now. It changes it forever.</p>
        </div>
        <Ridge from="transparent" to="var(--snow)" />
      </section>

      <section className="section">
        <div className="wrap wrap--mid">
          {knowGod.map((k, i) => (
            <Reveal className="kg-step" key={k.step}>
              <span className="kg-step__n" data-reveal>0{i + 1}</span>
              <div>
                <h2 className="display" data-reveal>{k.step}</h2>
                <p className="lead" data-reveal>{k.body}</p>
                <blockquote data-reveal>
                  “{k.verse}” <cite>{k.ref}</cite>
                </blockquote>
              </div>
            </Reveal>
          ))}
        </div>
      </section>

      <Ridge from="var(--snow)" to="var(--night)" />
      <section className="section section--night">
        <div className="wrap wrap--narrow center">
          <p className="eyebrow eyebrow--light">A prayer of commitment</p>
          <SplitHeading className="display" lines={['Pray', <em key="e">with us.</em>]} />
          <Reveal>
            <p className="prayer" data-reveal>“{prayer}”</p>
            <div data-reveal>
              <p className="muted-light">Did you say yes? We’d love to celebrate with you and help you take your next step.</p>
              <div className="row row--center" style={{ marginTop: '1.5rem' }}>
                <Btn href={`mailto:${church.email}?subject=${encodeURIComponent('I said yes to Jesus')}`} variant="light">Share your decision</Btn>
                <Btn to="/connect/baptism" variant="line">Baptism</Btn>
              </div>
            </div>
          </Reveal>
        </div>
      </section>
      <Ridge from="var(--night)" to="var(--snow)" />
    </>
  );
}
