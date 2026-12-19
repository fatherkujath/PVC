import { Link, useParams } from 'react-router-dom';
import { ministries, smallGroups } from '../content';
import PageHero from '../components/PageHero';
import Blocks from '../components/Blocks';
import Verse from '../components/Verse';
import Reveal from '../components/Reveal';
import NotFound from './NotFound';

export default function Ministry({ slug: fixed }: { slug?: string }) {
  const { slug = fixed } = useParams();
  const m = ministries.find(x => x.slug === (fixed ?? slug));
  if (!m) return <NotFound />;
  const siblings = ministries.filter(x => x.group === m.group && x.slug !== m.slug);

  return (
    <>
      <PageHero eyebrow={m.eyebrow} title={[m.name]} lead={m.summary} image={m.hero} />
      {m.verse && (
        <section className="section section--tight">
          <div className="wrap wrap--narrow">
            <Verse text={m.verse.text} cite={m.verse.ref} />
          </div>
        </section>
      )}
      <section className={`section ${m.verse ? 'section--flush' : ''}`}>
        <div className="wrap wrap--mid blocks">
          <Blocks blocks={m.blocks} />
          {m.slug === 'small-groups' && (
            <Reveal className="blk" stagger={0.01}>
              <p className="eyebrow" data-reveal>Find your people</p>
              <h2 className="h2" data-reveal>Our groups</h2>
              <ul className="chips">
                {smallGroups.map(g => (
                  <li key={g} data-reveal>{g}</li>
                ))}
              </ul>
              <p className="muted" data-reveal>
                Browse details and join on <a href="https://pinevalleychurch.churchcenter.com/groups" target="_blank" rel="noopener noreferrer">Church Center</a>.
              </p>
            </Reveal>
          )}
        </div>
      </section>
      {siblings.length > 0 && (
        <section className="section section--stone section--tight">
          <div className="wrap">
            <p className="eyebrow">More in {m.group.toLowerCase()}</p>
            <div className="sibs">
              {siblings.map(s => (
                <Link to={`/ministries/${s.slug}`} className="sib" key={s.slug}>
                  <span>{s.name}</span>
                  <small>{s.summary}</small>
                </Link>
              ))}
              <Link to="/ministries/get-involved" className="sib sib--all">
                <span>All ministries →</span>
              </Link>
            </div>
          </div>
        </section>
      )}
    </>
  );
}
