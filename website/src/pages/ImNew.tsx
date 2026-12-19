import { testimonial, visit } from '../content';
import PageHero from '../components/PageHero';
import Reveal from '../components/Reveal';
import SplitHeading from '../components/SplitHeading';
import Btn from '../components/Btn';
import Ridge from '../components/Ridge';

export default function ImNew() {
  return (
    <>
      <PageHero eyebrow="Welcome · Belong · Discover" title={['You’re new.', <>We’re <em>glad.</em></>]} lead="Coming to a new church can feel uncomfortable. At Pine Valley you’ll find a casual atmosphere and friendly people of all ages." image="hero-bg.jpg">
        <div className="ticket">
          <div><span>Sundays</span>8:30 & 10:30am</div>
          <div><span>Length</span>About 1 hr 15 min</div>
          <div><span>Livestream</span>10:30 service</div>
        </div>
      </PageHero>

      <section className="section">
        <div className="wrap">
          <div className="section__head">
            <p className="eyebrow">Your first Sunday</p>
            <SplitHeading className="display" lines={[<>What to <em>expect.</em></>]} />
          </div>
          <Reveal className="steps" stagger={0.07}>
            {visit.map((v, i) => (
              <div className="step" key={v.title} data-reveal>
                <span className="step__n">{String(i + 1).padStart(2, '0')}</span>
                <h3>{v.title}</h3>
                <p>{v.body}</p>
              </div>
            ))}
          </Reveal>
        </div>
      </section>

      <Ridge from="var(--snow)" to="var(--pine)" />
      <section className="section section--pine">
        <div className="wrap split2">
          <div>
            <p className="eyebrow eyebrow--light">Everyone is welcome</p>
            <SplitHeading className="display" lines={['You belong', <em key="e">here.</em>]} />
          </div>
          <Reveal>
            <p className="lead" data-reveal>No matter your story, background, or season of life, there’s a place for you at Pine Valley Church. We are a community of imperfect people passionately pursuing Jesus together, and from the moment you walk through the doors, you belong.</p>
            <blockquote className="mini-quote" data-reveal>
              “{testimonial.quote}”<cite>{testimonial.name}</cite>
            </blockquote>
          </Reveal>
        </div>
      </section>
      <Ridge from="var(--pine)" to="var(--snow)" />

      <section className="section section--tight">
        <div className="wrap row row--center">
          <Btn to="/ministries/children" variant="ghost">PVC Kids</Btn>
          <Btn to="/ministries/coffee-shop" variant="ghost">Coffee Shop menu</Btn>
          <Btn to="/connect/next-steps" variant="solid">Next steps</Btn>
        </div>
      </section>
    </>
  );
}
