import { church } from '../content';
import PageHero from '../components/PageHero';
import Reveal from '../components/Reveal';
import Photo from '../components/Photo';
import Btn from '../components/Btn';

export default function Give() {
  return (
    <>
      <PageHero eyebrow="Generosity" title={['Give', <em key="e">cheerfully.</em>]} lead="“Each of you should give what you have decided in your heart to give, not reluctantly or under compulsion, for God loves a cheerful giver.” 2 Corinthians 9:7" />
      <section className="section">
        <div className="wrap give">
          <div className="give__frame">
            <iframe src={church.give} title="Give to Pine Valley Church" loading="lazy" allow="payment" />
            <p className="muted small">
              Giving form not loading? <a href={church.give} target="_blank" rel="noopener noreferrer">Open it in a new tab</a>.
            </p>
          </div>
          <Reveal className="give__ways" stagger={0.08}>
            <div className="card" data-reveal>
              <p className="card__meta">Scan to give</p>
              <Photo name="give-qr.png" alt="QR code for online giving" className="give__qr" />
            </div>
            <div className="card" data-reveal>
              <p className="card__meta">In person</p>
              <p>Drop your gift in the offering box at the back of the sanctuary on Sunday mornings.</p>
            </div>
            <div className="card" data-reveal>
              <p className="card__meta">By mail</p>
              <p>Pine Valley Church<br />{church.mailing}</p>
            </div>
            <div className="card" data-reveal>
              <p className="card__meta">Heritage Arena</p>
              <p>Give toward building the PVHA event center debt-free.</p>
              <Btn href={church.pvhaDonate} variant="ghost">Donate to PVHA</Btn>
            </div>
            <p className="muted small" data-reveal>Pine Valley Church is a 501(c)(3) non-profit. Gifts are tax-deductible to the extent allowed by law.</p>
          </Reveal>
        </div>
      </section>
    </>
  );
}
