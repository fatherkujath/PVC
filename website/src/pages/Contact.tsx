import { useState, type FormEvent } from 'react';
import { church, serviceTimes } from '../content';
import PageHero from '../components/PageHero';
import Reveal from '../components/Reveal';
import { submitForm } from '../lib/submit';

export default function Contact() {
  const [kind, setKind] = useState('Prayer request');
  const onSubmit = (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    const f = new FormData(e.currentTarget);
    submitForm(`${kind} from the website`, {
      Name: String(f.get('name') ?? ''),
      Email: String(f.get('email') ?? ''),
      Phone: String(f.get('phone') ?? ''),
      Message: String(f.get('message') ?? ''),
      'OK to share with the prayer team': f.get('share') ? 'Yes' : 'No'
    });
  };

  return (
    <>
      <PageHero eyebrow="Reach out" title={['We’d love to', <em key="e">hear from you.</em>]} lead="Questions, a prayer request, or something to celebrate. Send it our way." />
      <section className="section">
        <div className="wrap contact">
          <Reveal className="contact__info" stagger={0.06}>
            <div data-reveal>
              <p className="eyebrow">Visit</p>
              <p className="contact__big">
                <a href={church.mapsUrl} target="_blank" rel="noopener noreferrer">{church.street}<br />{church.city}</a>
              </p>
            </div>
            <div className="contact__pair" data-reveal>
              <div>
                <p className="eyebrow">Call</p>
                <a href={church.phoneHref}>{church.phone}</a>
              </div>
              <div>
                <p className="eyebrow">Email</p>
                <a href={`mailto:${church.email}`}>{church.email}</a>
              </div>
            </div>
            <div className="contact__pair" data-reveal>
              <div>
                <p className="eyebrow">Office hours</p>
                <p>{church.officeHours}</p>
              </div>
              <div>
                <p className="eyebrow">Mailing</p>
                <p>{church.mailing}</p>
              </div>
            </div>
            <div data-reveal>
              <p className="eyebrow">Service times</p>
              <ul className="times">
                {serviceTimes.map(s => (
                  <li key={s.label}>
                    <span>{s.label}</span>
                    <strong>{s.value}</strong>
                    <small>{s.note}</small>
                  </li>
                ))}
              </ul>
            </div>
          </Reveal>

          <form className="form" onSubmit={onSubmit}>
            <div className="form__tabs" role="radiogroup" aria-label="What is this about?">
              {['Prayer request', 'Praise report', 'General question'].map(k => (
                <button type="button" role="radio" aria-checked={kind === k} className={kind === k ? 'is-on' : ''} onClick={() => setKind(k)} key={k}>
                  {k}
                </button>
              ))}
            </div>
            <label>
              <span>Name</span>
              <input name="name" required autoComplete="name" />
            </label>
            <div className="form__row">
              <label>
                <span>Email</span>
                <input name="email" type="email" autoComplete="email" />
              </label>
              <label>
                <span>Phone</span>
                <input name="phone" type="tel" autoComplete="tel" />
              </label>
            </div>
            <label>
              <span>{kind === 'Prayer request' ? 'How can we pray for you?' : kind === 'Praise report' ? 'What has God done?' : 'Your message'}</span>
              <textarea name="message" rows={6} required />
            </label>
            {kind === 'Prayer request' && (
              <label className="form__check">
                <input type="checkbox" name="share" /> It’s OK to share this with our prayer team
              </label>
            )}
            <button className="btn btn--solid" type="submit">
              <span className="btn__label">Send</span>
            </button>
          </form>
        </div>
      </section>
      <section className="map">
        <iframe src={church.mapsEmbed} title="Map to Pine Valley Church" loading="lazy" referrerPolicy="no-referrer-when-downgrade" />
      </section>
    </>
  );
}
