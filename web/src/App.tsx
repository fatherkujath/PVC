import { useEffect, useLayoutEffect, useRef } from 'react';
import { Navigate, Route, Routes, useLocation } from 'react-router-dom';
import { gsap } from 'gsap';
import { ScrollTrigger } from 'gsap/ScrollTrigger';
import Header from './components/Header';
import Footer from './components/Footer';
import { scrollToTop, startSmoothScroll } from './lib/smooth';
import Home from './pages/Home';
import WhoWeAre from './pages/WhoWeAre';
import Beliefs from './pages/Beliefs';
import Leadership from './pages/Leadership';
import Contact from './pages/Contact';
import ImNew from './pages/ImNew';
import NextSteps from './pages/NextSteps';
import KnowGod from './pages/KnowGod';
import Baptism from './pages/Baptism';
import GrowthTrack from './pages/GrowthTrack';
import GetInvolved from './pages/GetInvolved';
import Ministry from './pages/Ministry';
import Coffee from './pages/Coffee';
import Sermons from './pages/Sermons';
import Events from './pages/Events';
import Give from './pages/Give';
import NotFound from './pages/NotFound';

const titles: Record<string, string> = {
  '/': 'Pine Valley Church · Bayfield, Colorado',
  '/about/who-we-are': 'Who We Are',
  '/about/what-we-believe': 'What We Believe',
  '/about/leadership': 'Leadership & Staff',
  '/about/contact': 'Contact',
  '/connect/im-new': "I'm New",
  '/connect/next-steps': 'Next Steps',
  '/connect/know-god': 'Know God',
  '/connect/baptism': 'Baptism',
  '/connect/growth-track': 'Growth Track',
  '/ministries/get-involved': 'Get Involved',
  '/ministries/coffee-shop': 'Coffee Shop',
  '/sermons': 'Sermons',
  '/events': 'Events',
  '/give': 'Give'
};

export default function App() {
  const { pathname } = useLocation();
  const mainRef = useRef<HTMLElement>(null);

  useEffect(() => startSmoothScroll(), []);

  useLayoutEffect(() => {
    scrollToTop();
    const t = titles[pathname];
    document.title = pathname === '/' ? t : `${t ?? 'Pine Valley Church'} · Pine Valley Church`;
    gsap.fromTo(mainRef.current, { opacity: 0 }, { opacity: 1, duration: 0.6, ease: 'power2.out' });
    const id = window.setTimeout(() => ScrollTrigger.refresh(), 500);
    return () => window.clearTimeout(id);
  }, [pathname]);

  useEffect(() => {
    if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) return;
    const ctx = gsap.context(() => {
      gsap.utils.toArray<HTMLElement>('[data-parallax]').forEach(frame => {
        const image = frame.querySelector('img');
        if (!image) return;
        gsap.fromTo(image, { yPercent: -6 }, { yPercent: 10, ease: 'none', scrollTrigger: { trigger: frame, start: 'top top', end: 'bottom top', scrub: true } });
      });
    }, mainRef);
    return () => ctx.revert();
  }, [pathname]);

  useEffect(() => {
    const onLoad = () => ScrollTrigger.refresh();
    window.addEventListener('load', onLoad);
    return () => window.removeEventListener('load', onLoad);
  }, []);

  return (
    <>
      <a className="skip" href="#main">Skip to content</a>
      <Header />
      <main id="main" ref={mainRef} key={pathname}>
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/about" element={<Navigate to="/about/who-we-are" replace />} />
          <Route path="/about/who-we-are" element={<WhoWeAre />} />
          <Route path="/about/our-story" element={<WhoWeAre />} />
          <Route path="/about/what-we-believe" element={<Beliefs />} />
          <Route path="/about/leadership" element={<Leadership />} />
          <Route path="/about/contact" element={<Contact />} />
          <Route path="/contact" element={<Navigate to="/about/contact" replace />} />
          <Route path="/connect/im-new" element={<ImNew />} />
          <Route path="/visit" element={<Navigate to="/connect/im-new" replace />} />
          <Route path="/connect/next-steps" element={<NextSteps />} />
          <Route path="/connect/know-god" element={<KnowGod />} />
          <Route path="/connect/baptism" element={<Baptism />} />
          <Route path="/connect/growth-track" element={<GrowthTrack />} />
          <Route path="/ministries" element={<Navigate to="/ministries/get-involved" replace />} />
          <Route path="/ministries/get-involved" element={<GetInvolved />} />
          <Route path="/ministries/coffee-shop" element={<Coffee />} />
          <Route path="/ministries/:slug" element={<Ministry />} />
          <Route path="/sermons" element={<Sermons />} />
          <Route path="/events" element={<Events />} />
          <Route path="/give" element={<Give />} />
          <Route path="*" element={<NotFound />} />
        </Routes>
      </main>
      <Footer />
    </>
  );
}
