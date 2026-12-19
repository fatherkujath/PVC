import type { Block } from '../content';
import Reveal from './Reveal';
import Btn from './Btn';
import CountUp from '../bits/CountUp';

/** Renders the content blocks that make up a ministry page. */
export default function Blocks({ blocks }: { blocks: Block[] }) {
  return (
    <>
      {blocks.map((b, i) => {
        switch (b.type) {
          case 'text':
            return (
              <Reveal className="blk blk--text" key={i}>
                {b.eyebrow && <p className="eyebrow" data-reveal>{b.eyebrow}</p>}
                {b.title && <h2 className="h2" data-reveal>{b.title}</h2>}
                {b.body.map((p, j) => (
                  <p className={j === 0 && !b.title ? 'lead' : ''} key={j} data-reveal>{p}</p>
                ))}
              </Reveal>
            );
          case 'list':
            return (
              <Reveal className="blk" key={i}>
                {b.eyebrow && <p className="eyebrow" data-reveal>{b.eyebrow}</p>}
                <h2 className="h2" data-reveal>{b.title}</h2>
                <ul className={`ticks ${b.numbered ? 'ticks--num' : ''}`}>
                  {b.items.map((t, j) => (
                    <li key={t} data-reveal>
                      {b.numbered && <span>{String(j + 1).padStart(2, '0')}</span>}
                      {t}
                    </li>
                  ))}
                </ul>
              </Reveal>
            );
          case 'cards':
            return (
              <Reveal className="blk" key={i} stagger={0.06}>
                {b.eyebrow && <p className="eyebrow" data-reveal>{b.eyebrow}</p>}
                <h2 className="h2" data-reveal>{b.title}</h2>
                <div className="cards">
                  {b.items.map(c => (
                    <div className="card" key={c.title} data-reveal>
                      {c.meta && <p className="card__meta">{c.meta}</p>}
                      <h3>{c.title}</h3>
                      {c.body && <p>{c.body}</p>}
                    </div>
                  ))}
                </div>
              </Reveal>
            );
          case 'facts':
            return (
              <Reveal as="dl" className="blk facts" key={i}>
                {b.items.map(f => (
                  <div key={f.label} data-reveal>
                    <dt>{f.label}</dt>
                    <dd>{f.value}</dd>
                  </div>
                ))}
              </Reveal>
            );
          case 'stats':
            return (
              <div className="blk minstats" key={i}>
                {b.items.map(s => (
                  <div key={s.label}>
                    <p className="stat__n">
                      <CountUp to={s.value} separator="," suffix={s.suffix ?? ''} duration={2} />
                    </p>
                    <p className="stat__label">{s.label}</p>
                  </div>
                ))}
              </div>
            );
          case 'verses':
            return (
              <Reveal className="blk verses" key={i} stagger={0.1}>
                {b.items.map(v => (
                  <figure key={v.ref} data-reveal>
                    <blockquote>“{v.text}”</blockquote>
                    <figcaption>{v.ref} (NKJV)</figcaption>
                  </figure>
                ))}
              </Reveal>
            );
          case 'cta':
            return (
              <Reveal className="blk cta" key={i}>
                <div data-reveal>
                  <h2 className="h2">{b.title}</h2>
                  <p>{b.body}</p>
                </div>
                <div data-reveal>
                  <Btn href={b.href} variant="light">{b.label}</Btn>
                </div>
              </Reveal>
            );
        }
      })}
    </>
  );
}
