import { Link } from 'react-router-dom';
import { ministries, ministryGroups, serveTeams } from '../content';
import PageHero from '../components/PageHero';
import Reveal from '../components/Reveal';
import SplitHeading from '../components/SplitHeading';
import Btn from '../components/Btn';
import Ridge from '../components/Ridge';

export default function GetInvolved() {
  return (
    <>
      <PageHero eyebrow="Serve · Care · Connect · Build" title={['Find your', <em key="e">place.</em>]} lead="Discover the ways you can use your gifts, your time, and your heart at Pine Valley Church." />

      <section className="section">
        <div className="wrap">
          <div className="section__head">
            <p className="eyebrow">Ministries</p>
            <SplitHeading className="display" lines={[<>Every age, <em>every season.</em></>]} />
          </div>
          <div className="mindex">
            {ministryGroups.map(g => (
              <Reveal className="mindex__group" key={g} stagger={0.04}>
                <p className="mindex__label" data-reveal>{g}</p>
                <ul>
                  {ministries
                    .filter(m => m.group === g)
                    .map(m => (
                      <li key={m.slug} data-reveal>
                        <Link to={`/ministries/${m.slug}`}>
                          <span>{m.name}</span>
                          <small>{m.summary}</small>
                        </Link>
                      </li>
                    ))}
                  {g === 'Serve' && (
                    <li data-reveal>
                      <Link to="/ministries/coffee-shop">
                        <span>Coffee Shop</span>
                        <small>A warm welcome with every cup. All proceeds go to missions.</small>
                      </Link>
                    </li>
                  )}
                </ul>
              </Reveal>
            ))}
          </div>
        </div>
      </section>

      <Ridge from="var(--snow)" to="var(--night)" />
      <section className="section section--night">
        <div className="wrap">
          <div className="section__head">
            <p className="eyebrow eyebrow--light">Serve teams</p>
            <SplitHeading className="display" lines={[<>Put your hands <em>to work.</em></>]} />
          </div>
          <Reveal className="cards cards--dark cards--4" stagger={0.05}>
            {serveTeams.map(s => {
              const body = (
                <>
                  {s.soon && <p className="card__meta">Coming soon</p>}
                  <h3>{s.title}</h3>
                  <p>{s.body}</p>
                </>
              );
              return s.to ? (
                <Link to={s.to} className="card card--link" key={s.title} data-reveal>{body}</Link>
              ) : (
                <div className="card" key={s.title} data-reveal>{body}</div>
              );
            })}
          </Reveal>
          <div className="blk cta cta--onDark">
            <div>
              <h2 className="h2">Not sure where to start?</h2>
              <p>Reach out and we’ll help you find the right place to serve based on your gifts, schedule, and passions.</p>
            </div>
            <Btn to="/about/contact" variant="light">Contact us</Btn>
          </div>
        </div>
      </section>
      <Ridge from="var(--night)" to="var(--snow)" />
    </>
  );
}
