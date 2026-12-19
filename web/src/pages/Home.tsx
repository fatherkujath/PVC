import { lazy, Suspense, useRef, useState } from 'react';
import { Link } from 'react-router-dom';
import { gsap } from 'gsap';
import { useGSAP } from '@gsap/react';
import { ScrollTrigger } from 'gsap/ScrollTrigger';
import { church, events, img, pillars, quickLinks, sermons, testimonial } from '../content';
import Btn from '../components/Btn';
import SplitHeading from '../components/SplitHeading';
import Reveal from '../components/Reveal';
import Ridge from '../components/Ridge';
import SermonPlayer from '../components/SermonPlayer';
import Timeline from '../components/Timeline';
import CircularText from '../bits/CircularText';
import CurvedLoop from '../bits/CurvedLoop';
import CountUp from '../bits/CountUp';

gsap.registerPlugin(ScrollTrigger, useGSAP);

const PixelSnow = lazy(() => import('../bits/PixelSnow'));

function Hero() {
  const ref = useRef<HTMLElement>(null);
  const [photo, setPhoto] = useState(true);

  useGSAP(
    () => {
      if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) return;
      gsap.fromTo('.hero__photo img', { scale: 1.18 }, { scale: 1.04, duration: 2.6, ease: 'expo.out' });
      gsap.from('.hero__fade', { y: 24, opacity: 0, duration: 1.2, ease: 'expo.out', stagger: 0.08, delay: 0.7 });
      gsap.to('.hero__photo', { yPercent: 18, ease: 'none', scrollTrigger: { trigger: ref.current, start: 'top top', end: 'bottom top', scrub: true } });
      gsap.to('.hero__content', { yPercent: -12, opacity: 0.2, ease: 'none', scrollTrigger: { trigger: ref.current, start: 'top top', end: 'bottom top', scrub: true } });
    },
    { scope: ref }
  );

  return (
    <section className="hero" ref={ref}>
      <div className="hero__photo">{photo && <img src={img('hero-bg.jpg')} alt="Autumn aspens below the San Juan Mountains" onError={() => setPhoto(false)} />}</div>
      <div className="hero__wash" />
      <div className="hero__snow" aria-hidden="true">
        <Suspense fallback={null}>
          <PixelSnow variant="round" color="#f4f2ec" density={0.28} speed={0.55} wind={0.2} flakeSize={0.8} pixelSize={2} depth={0.7} glow={0.5} opacity={0.55} mouseInteraction />
        </Suspense>
      </div>

      <div className="hero__content wrap">
        <p className="eyebrow eyebrow--light hero__fade">Bayfield, Colorado · Since 1996</p>
        <SplitHeading
          as="h1"
          immediate
          delay={0.2}
          className="hero__title"
          lines={[
            'Passionately loving God.',
            <>
              Genuinely loving <em>people.</em>
            </>
          ]}
        />
        <p className="hero__lead hero__fade">A place to meet Jesus, find life-giving community, and discover that you belong.</p>
        <div className="row hero__fade">
          <Btn to="/connect/im-new" variant="light">Plan your visit</Btn>
          <Btn to="/sermons" variant="line">Watch a sermon</Btn>
        </div>
      </div>

      <div className="hero__badge hero__fade">
        <CircularText text="SUNDAYS ✦ 8:30 & 10:30 ✦ BAYFIELD CO ✦ " size={150} fontSize={12} letterSpacing={2} color="#f4f2ec" spinDuration={26} onHover="slowDown" />
        <span className="hero__badge-mark">PVC</span>
      </div>

      <div className="hero__strip wrap hero__fade">
        <div>
          <span>Sunday</span>8:30 & 10:30am
        </div>
        <div>
          <span>Wednesday</span>Kids, junior & senior high
        </div>
        <div>
          <span>Find us</span>
          <a href={church.mapsUrl} target="_blank" rel="noopener noreferrer">{church.street}</a>
        </div>
      </div>
    </section>
  );
}

export default function Home() {
  const latest = sermons[0];
  return (
    <>
      <Hero />

      <section className="section welcome">
        <div className="wrap welcome__grid">
          <div>
            <p className="eyebrow">Welcome home</p>
            <SplitHeading
              className="display welcome__title"
              lines={[
                'Everyone is welcome',
                <>
                  at the <em>table.</em>
                </>
              ]}
            />
          </div>
          <Reveal className="welcome__body">
            <p className="lead" data-reveal>{church.intro}</p>
            <ol className="pillars" data-reveal>
              {pillars.map((p, i) => (
                <li key={p}>
                  <span>0{i + 1}</span>
                  {p}
                </li>
              ))}
            </ol>
            <div data-reveal>
              <Btn to="/about/who-we-are" variant="ghost">Who we are</Btn>
            </div>
          </Reveal>
        </div>
      </section>

      <section className="loop" aria-label="Our mission">
        <CurvedLoop marqueeText="Know God ✦ Find Freedom ✦ Discover Purpose ✦ Make a Difference ✦ " speed={1.2} curveAmount={140} shape="arc" color="#f4f2ec" fontSize={64} interactive />
      </section>

      <section className="section paths">
        <div className="wrap">
          <div className="section__head">
            <p className="eyebrow">Start here</p>
            <SplitHeading className="display" lines={[<>Find your <em>way in.</em></>]} />
          </div>
          <Reveal className="paths__grid" stagger={0.06}>
            {quickLinks.map((q, i) => (
              <Link to={q.to} className="path" key={q.label} data-reveal>
                <span className="path__n">0{i + 1}</span>
                <span className="path__label">{q.label}</span>
                <span className="path__body">{q.body}</span>
                <span className="path__arrow" aria-hidden="true">↗</span>
              </Link>
            ))}
          </Reveal>
        </div>
      </section>

      <Ridge from="var(--snow)" to="var(--night)" />
      <section className="section section--night media">
        <div className="wrap media__grid">
          <div className="media__main">
            <div className="section__head section__head--row">
              <div>
                <p className="eyebrow eyebrow--light">Latest message</p>
                <SplitHeading className="display" lines={[<>Sunday, <em>on demand.</em></>]} />
              </div>
              <Btn to="/sermons" variant="line">All sermons</Btn>
            </div>
            <SermonPlayer id={latest.id} title={latest.title} date={`Pastor Scott Kujath · ${latest.date}`} big />
          </div>
          <aside className="media__events">
            <p className="eyebrow eyebrow--light">Coming up</p>
            <Reveal as="ul" className="evlist" stagger={0.08}>
              {events.slice(0, 3).map(e => (
                <li key={e.title} data-reveal>
                  <span className="evdate">
                    <small>{e.month}</small>
                    {e.day}
                  </span>
                  <span>
                    <span className="evlist__tag">{e.tag}</span>
                    <span className="evlist__title">{e.title}</span>
                    <span className="evlist__when">{e.when}</span>
                  </span>
                </li>
              ))}
            </Reveal>
            <Link to="/events" className="textlink textlink--light">View all events →</Link>
          </aside>
        </div>
      </section>

      <Timeline />

      <section className="section section--pine stats">
        <div className="wrap stats__grid">
          {[
            { to: 50, suffix: '+', label: 'Small groups meeting each week' },
            { to: 19, label: 'Countries reached through missions' },
            { to: 35, label: 'Missionaries we stand behind' },
            { to: 9000, label: 'Meals served from our kitchen in a year', sep: ',' }
          ].map(s => (
            <div className="stat" key={s.label}>
              <p className="stat__n">
                <CountUp to={s.to} duration={2.2} separator={s.sep ?? ''} suffix={s.suffix ?? ''} />
              </p>
              <p className="stat__label">{s.label}</p>
            </div>
          ))}
        </div>
      </section>
      <Ridge from="var(--pine)" to="var(--snow)" />

      <section className="section quote">
        <div className="wrap quote__inner">
          <Reveal>
            <p className="eyebrow" data-reveal>From our family</p>
            <blockquote className="quote__text" data-reveal>“{testimonial.quote}”</blockquote>
            <p className="quote__name" data-reveal>{testimonial.name}</p>
          </Reveal>
        </div>
      </section>
    </>
  );
}
