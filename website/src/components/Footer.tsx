import { Link } from 'react-router-dom';
import { lazy, Suspense } from 'react';
import { church, serviceTimes } from '../content';
import { Mark } from './Logo';
import Btn from './Btn';
import useInView from '../lib/useInView';

const Topography = lazy(() => import('../bits/Topography'));

export default function Footer() {
  const [ref, seen] = useInView<HTMLDivElement>('200px');
  return (
    <footer className="footer">
      <div className="footer__cta" ref={ref}>
        <div className="footer__topo" aria-hidden="true">
          {seen && (
            <Suspense fallback={null}>
              <Topography color="#e3b23c" lineCount={26} lineWidth={1} speed={0.12} tilt={38} elevation={1.1} glow={0.35} fog={0.55} opacity={0.55} mouseInteraction hoverEffect="light" clickEffect="pulse" intro />
            </Suspense>
          )}
        </div>
        <div className="wrap footer__cta-inner">
          <p className="eyebrow eyebrow--light">Bayfield, Colorado</p>
          <h2 className="display footer__title">
            There’s a seat <em>saved</em> for you.
          </h2>
          <p className="footer__lead">Sundays at 8:30 and 10:30am, up County Road 501. Come as you are.</p>
          <div className="row">
            <Btn to="/connect/im-new" variant="light">Plan your visit</Btn>
            <Btn href={church.mapsUrl} variant="line">Get directions</Btn>
          </div>
        </div>
      </div>

      <div className="wrap footer__grid">
        <div className="footer__brand">
          <span className="footer__mark"><Mark size={44} /></span>
          <p className="footer__name">Pine Valley Church</p>
          <p className="footer__tag">{church.tagline}</p>
        </div>
        <div>
          <p className="footer__h">Gather</p>
          <ul className="footer__list">
            {serviceTimes.map(s => (
              <li key={s.label}>
                <span>{s.label}</span>
                {s.value}
              </li>
            ))}
          </ul>
        </div>
        <div>
          <p className="footer__h">Find us</p>
          <ul className="footer__list">
            <li>
              <a href={church.mapsUrl} target="_blank" rel="noopener noreferrer">{church.street}<br />{church.city}</a>
            </li>
            <li><a href={church.phoneHref}>{church.phone}</a></li>
            <li><a href={`mailto:${church.email}`}>{church.email}</a></li>
            <li><span>Office</span>{church.officeHours}</li>
          </ul>
        </div>
        <div>
          <p className="footer__h">Explore</p>
          <ul className="footer__list footer__links">
            <li><Link to="/about/who-we-are">About us</Link></li>
            <li><Link to="/connect/im-new">I’m new</Link></li>
            <li><Link to="/ministries/get-involved">Ministries</Link></li>
            <li><Link to="/sermons">Sermons</Link></li>
            <li><Link to="/events">Events</Link></li>
            <li><Link to="/give">Give</Link></li>
          </ul>
        </div>
      </div>
      <div className="wrap footer__base">
        <span>© {new Date().getFullYear()} Pine Valley Church · A Foursquare church</span>
        <span>Mailing: {church.mailing}</span>
      </div>
    </footer>
  );
}
