import { church, coffee } from '../content';
import PageHero from '../components/PageHero';
import Reveal from '../components/Reveal';
import Btn from '../components/Btn';

export default function Coffee() {
  return (
    <>
      <PageHero eyebrow="Connect · Relax · Enjoy" title={['Coffee', <em key="e">Shop.</em>]} lead="A warm welcome with every cup. Pull up a seat before or after service; every drink supports our missions.">
        <div className="ticket">
          <div><span>Hours</span>{coffee.hours}</div>
          <div><span>Where</span>{coffee.where}</div>
          <div><span>Proceeds</span>100% to missions</div>
        </div>
      </PageHero>
      <section className="section">
        <div className="wrap menu-board">
          {coffee.menu.map(sec => (
            <Reveal className="menu-board__sec" key={sec.section} stagger={0.03}>
              <h2 className="h2" data-reveal>{sec.section}</h2>
              <ul>
                {sec.items.map(([name, price]) => (
                  <li key={name} data-reveal>
                    <span>{name}</span>
                    <i aria-hidden="true" />
                    <strong>{price}</strong>
                  </li>
                ))}
              </ul>
            </Reveal>
          ))}
          <Reveal className="menu-board__sec">
            <h2 className="h2" data-reveal>Flavors</h2>
            <ul className="chips" data-reveal>
              {coffee.flavors.map(f => <li key={f}>{f}</li>)}
            </ul>
            <p className="eyebrow" style={{ marginTop: '1.5rem' }} data-reveal>Sugar-free</p>
            <ul className="chips" data-reveal>
              {coffee.sugarFree.map(f => <li key={f}>{f}</li>)}
            </ul>
            <p className="muted" style={{ marginTop: '1.5rem' }} data-reveal>{coffee.note}</p>
          </Reveal>
        </div>
        <div className="wrap wrap--mid">
          <div className="blk cta">
            <div>
              <h2 className="h2">Serve in the Coffee Shop</h2>
              <p>No barista experience required, just a heart to serve and connect with others.</p>
            </div>
            <Btn href={`mailto:${church.email}?subject=${encodeURIComponent('Coffee Shop volunteer')}`} variant="light">Join the team</Btn>
          </div>
        </div>
      </section>
    </>
  );
}
