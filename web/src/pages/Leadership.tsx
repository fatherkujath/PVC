import { council, seniorPastors, staff } from '../content';
import PageHero from '../components/PageHero';
import Reveal from '../components/Reveal';
import SplitHeading from '../components/SplitHeading';
import Photo from '../components/Photo';
import Ridge from '../components/Ridge';

const initials = (n: string) =>
  n
    .split(/\s|&/)
    .filter(Boolean)
    .filter(w => /^[A-Z]/.test(w))
    .slice(0, 2)
    .map(w => w[0])
    .join('');

export default function Leadership() {
  return (
    <>
      <PageHero eyebrow="Pastors · Staff · Council" title={['The people', <>who <em>serve.</em></>]} image="hero-leadership.jpg" />
      <section className="section">
        <div className="wrap split2 split2--top">
          <div>
            <p className="eyebrow">{seniorPastors.role}</p>
            <SplitHeading className="display" lines={['Scott &', <em key="e">Carrie Kujath.</em>]} />
          </div>
          <Reveal>
            {seniorPastors.bio.map((p, i) => (
              <p className={i === 0 ? 'lead' : ''} key={i} data-reveal>{p}</p>
            ))}
          </Reveal>
        </div>
      </section>

      <section className="section section--stone">
        <div className="wrap">
          <div className="section__head">
            <p className="eyebrow">Our team</p>
            <SplitHeading className="display" lines={[<>Staff</>]} />
          </div>
          <Reveal className="team" stagger={0.05}>
            {staff.map(s => (
              <figure className="member" key={s.name} data-reveal>
                {s.photo ? (
                  <Photo name={s.photo} alt={s.name} className="member__photo" initials={initials(s.name)} />
                ) : (
                  <div className="member__photo photo photo--empty" data-initials={initials(s.name)} />
                )}
                <figcaption>
                  <strong>{s.name}</strong>
                  <span>{s.role}</span>
                </figcaption>
              </figure>
            ))}
          </Reveal>
        </div>
      </section>

      <Ridge from="var(--stone)" to="var(--night)" />
      <section className="section section--night">
        <div className="wrap split2 split2--top">
          <div>
            <p className="eyebrow eyebrow--light">Eldership</p>
            <SplitHeading className="display" lines={['Church', <em key="e">council.</em>]} />
            <p className="muted-light" style={{ marginTop: '1.5rem' }}>{council.body}</p>
          </div>
          <Reveal as="ul" className="council" stagger={0.05}>
            {council.members.map(m => (
              <li key={m} data-reveal>{m}</li>
            ))}
          </Reveal>
        </div>
      </section>
      <Ridge from="var(--night)" to="var(--snow)" />
    </>
  );
}
