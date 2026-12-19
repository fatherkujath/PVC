import { useEffect, useRef, useState } from 'react';
import { Link, NavLink, useLocation } from 'react-router-dom';
import { gsap } from 'gsap';
import { useGSAP } from '@gsap/react';
import { church } from '../content';
import { pauseScroll } from '../lib/smooth';
import Logo from './Logo';
import { nav } from './nav';

export default function Header() {
  const [open, setOpen] = useState(false);
  const [drop, setDrop] = useState<string | null>(null);
  const [scrolled, setScrolled] = useState(false);
  const [hidden, setHidden] = useState(false);
  const menuRef = useRef<HTMLDivElement>(null);
  const tl = useRef<gsap.core.Timeline | null>(null);
  const { pathname } = useLocation();

  useEffect(() => {
    setOpen(false);
    setDrop(null);
  }, [pathname]);

  useEffect(() => {
    let last = window.scrollY;
    const onScroll = () => {
      const y = window.scrollY;
      setScrolled(y > 60);
      setHidden(y > 400 && y > last + 2);
      if (y < last - 2) setHidden(false);
      last = y;
    };
    onScroll();
    window.addEventListener('scroll', onScroll, { passive: true });
    return () => window.removeEventListener('scroll', onScroll);
  }, []);

  useGSAP(
    () => {
      tl.current = gsap
        .timeline({ paused: true })
        .set(menuRef.current, { visibility: 'visible' })
        .fromTo(menuRef.current, { clipPath: 'inset(0 0 100% 0)' }, { clipPath: 'inset(0 0 0% 0)', duration: 0.9, ease: 'expo.inOut' })
        .from('.mmenu__group', { y: 40, opacity: 0, duration: 0.7, ease: 'expo.out', stagger: 0.06 }, '-=0.35')
        .from('.mmenu__foot', { opacity: 0, duration: 0.5 }, '-=0.4');
    },
    { scope: menuRef }
  );

  useEffect(() => {
    if (!tl.current) return;
    if (open) tl.current.timeScale(1).play();
    else tl.current.timeScale(1.7).reverse();
    pauseScroll(open);
    document.body.style.overflow = open ? 'hidden' : '';
  }, [open]);

  const inGroup = (items?: { to: string }[]) => items?.some(i => pathname.startsWith(i.to));

  return (
    <>
      <header className={`header ${scrolled ? 'header--solid' : ''} ${hidden && !open && !drop ? 'header--hidden' : ''} ${open ? 'header--open' : ''}`} onMouseLeave={() => setDrop(null)}>
        <div className="header__bar wrap">
          <Link to="/" className="brand" aria-label="Pine Valley Church home">
            <Logo />
          </Link>
          <nav className="nav" aria-label="Main">
            {nav.map(g =>
              g.items ? (
                <div className={`nav__item ${drop === g.label ? 'is-open' : ''}`} key={g.label} onMouseEnter={() => setDrop(g.label)}>
                  <button
                    className={`nav__link ${inGroup(g.items) ? 'is-active' : ''}`}
                    aria-expanded={drop === g.label}
                    onClick={() => setDrop(d => (d === g.label ? null : g.label))}
                    onFocus={() => setDrop(g.label)}
                  >
                    {g.label}
                    <svg width="9" height="6" viewBox="0 0 9 6" aria-hidden="true">
                      <path d="M1 1l3.5 3.5L8 1" stroke="currentColor" strokeWidth="1.4" fill="none" />
                    </svg>
                  </button>
                  <div className="drop" role="menu">
                    <div className="drop__grid">
                      {g.items.map(i => (
                        <Link key={i.to} to={i.to} className="drop__link" role="menuitem" tabIndex={drop === g.label ? 0 : -1}>
                          <span>{i.label}</span>
                          {i.note && <small>{i.note}</small>}
                        </Link>
                      ))}
                    </div>
                  </div>
                </div>
              ) : (
                <NavLink key={g.label} to={g.to!} className={({ isActive }) => `nav__link ${isActive ? 'is-active' : ''}`} onMouseEnter={() => setDrop(null)}>
                  {g.label}
                </NavLink>
              )
            )}
          </nav>
          <div className="header__cta">
            <Link to="/connect/im-new" className="header__new">
              Plan a visit
            </Link>
            <Link to="/give" className="header__give">
              Give
            </Link>
          </div>
          <button className={`burger ${open ? 'is-open' : ''}`} onClick={() => setOpen(o => !o)} aria-expanded={open} aria-label={open ? 'Close menu' : 'Open menu'}>
            <span />
            <span />
          </button>
        </div>
      </header>

      <div className="mmenu" ref={menuRef} aria-hidden={!open}>
        <div className="mmenu__inner wrap">
          <div className="mmenu__group">
            <Link className="mmenu__big" to="/" tabIndex={open ? 0 : -1}>Home</Link>
            <Link className="mmenu__big" to="/sermons" tabIndex={open ? 0 : -1}>Sermons</Link>
            <Link className="mmenu__big" to="/events" tabIndex={open ? 0 : -1}>Events</Link>
            <Link className="mmenu__big mmenu__big--gold" to="/give" tabIndex={open ? 0 : -1}>Give</Link>
          </div>
          {nav
            .filter(g => g.items)
            .map(g => (
              <div className="mmenu__group" key={g.label}>
                <p className="eyebrow eyebrow--light">{g.label}</p>
                {g.items!.map(i => (
                  <Link key={i.to} to={i.to} className="mmenu__link" tabIndex={open ? 0 : -1}>
                    {i.label}
                  </Link>
                ))}
              </div>
            ))}
          <div className="mmenu__foot">
            <p>Sundays 8:30 & 10:30am</p>
            <p>{church.street}, {church.city}</p>
            <p>
              <a href={church.phoneHref}>{church.phone}</a>
            </p>
          </div>
        </div>
      </div>
    </>
  );
}
