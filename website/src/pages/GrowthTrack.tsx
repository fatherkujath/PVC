import { growthTrack, growthTrackSignup } from '../content';
import PageHero from '../components/PageHero';
import Reveal from '../components/Reveal';
import Btn from '../components/Btn';

export default function GrowthTrack() {
  return (
    <>
      <PageHero eyebrow="Equip · Discover · Develop" title={['Growth', <em key="e">Track.</em>]} lead="Three simple steps: learn the essentials of the faith, discover how God has wired you, and step into the calling He’s placed on your life.">
        <div className="row" style={{ marginTop: '2rem' }}>
          <Btn href={growthTrackSignup} variant="light">Sign up</Btn>
        </div>
      </PageHero>
      <section className="section">
        <div className="wrap">
          <Reveal className="track" stagger={0.12}>
            {growthTrack.map(g => (
              <div className="track__step" key={g.n} data-reveal>
                <span className="track__n">{g.n}</span>
                <p className="card__meta">{g.when}</p>
                <h3>{g.title}</h3>
                <p>{g.body}</p>
              </div>
            ))}
          </Reveal>
        </div>
      </section>
    </>
  );
}
