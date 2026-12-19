import { events } from '../content';
import PageHero from '../components/PageHero';
import Reveal from '../components/Reveal';
import Btn from '../components/Btn';

export default function Events() {
  return (
    <>
      <PageHero eyebrow="What’s happening" title={['Events.']} lead="Everything coming up at Pine Valley Church." />
      <section className="section">
        <div className="wrap wrap--mid">
          <Reveal as="ul" className="events" stagger={0.07}>
            {events.map(e => (
              <li className="event" key={e.title} data-reveal>
                <span className="evdate evdate--big">
                  <small>{e.month}</small>
                  {e.day}
                </span>
                <div>
                  <span className="event__tag">{e.tag}</span>
                  <h2 className="h2">{e.title}</h2>
                  <p className="event__when">{e.when}</p>
                  <p>{e.body}</p>
                </div>
              </li>
            ))}
          </Reveal>
          <div className="row row--center" style={{ marginTop: '3rem' }}>
            <Btn href="https://pinevalleychurch.churchcenter.com/registrations" variant="ghost">Registrations on Church Center</Btn>
          </div>
        </div>
      </section>
    </>
  );
}
