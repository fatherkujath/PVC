import { church, pillars } from '../content';
import PageHero from '../components/PageHero';
import Reveal from '../components/Reveal';
import SplitHeading from '../components/SplitHeading';
import Timeline from '../components/Timeline';
import Btn from '../components/Btn';
import Ridge from '../components/Ridge';

export default function WhoWeAre() {
  return (
    <>
      <PageHero eyebrow="Pine Valley Church" title={['Who we', <em key="e">are.</em>]} lead="A place where people can meet Jesus, engage in life-giving community, and everyone is welcome." image="hero-who-we-are.jpg" />
      <section className="section">
        <div className="wrap welcome__grid">
          <div>
            <p className="eyebrow">Why we’re here</p>
            <SplitHeading className="display" lines={['Passionately loving God,', <>genuinely loving <em>people.</em></>]} />
          </div>
          <Reveal className="welcome__body">
            <p className="lead" data-reveal>{church.intro}</p>
            <p data-reveal>We’re here to help people:</p>
            <ol className="pillars" data-reveal>
              {pillars.map((p, i) => (
                <li key={p}><span>0{i + 1}</span>{p}</li>
              ))}
            </ol>
          </Reveal>
        </div>
      </section>
      <Ridge from="var(--snow)" to="var(--night)" />
      <Timeline />
      <section className="section section--night">
        <div className="wrap split2">
          <div>
            <p className="eyebrow eyebrow--light">Looking forward</p>
            <SplitHeading className="display" lines={['Pine Valley', <em key="e">Heritage Arena.</em>]} />
          </div>
          <Reveal>
            <p className="lead" data-reveal>An indoor event center where people meet Jesus in a non-traditional way, the valley’s western heritage passes to the next generation, and every event helps fund ministry around the world.</p>
            <div className="row" data-reveal>
              <Btn to="/ministries/pvha" variant="light">The vision</Btn>
              <Btn href="https://pvha.com/donate" variant="line">Donate</Btn>
            </div>
          </Reveal>
        </div>
      </section>
      <Ridge from="var(--night)" to="var(--snow)" />
      <section className="section section--tight">
        <div className="wrap row row--center">
          <Btn to="/about/what-we-believe" variant="ghost">What we believe</Btn>
          <Btn to="/about/leadership" variant="ghost">Meet our leaders</Btn>
        </div>
      </section>
    </>
  );
}
