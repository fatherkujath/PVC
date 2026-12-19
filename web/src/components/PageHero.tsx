import type { ReactNode } from 'react';
import { img } from '../content';
import SplitHeading from './SplitHeading';
import Ridge from './Ridge';
import { useState } from 'react';

/** Inner-page header: optional photo behind a deep pine wash, eyebrow, big title, lead, and a ridge into the page. */
export default function PageHero({
  eyebrow,
  title,
  lead,
  image,
  children,
  to = 'var(--snow)'
}: {
  eyebrow: string;
  title: ReactNode[];
  lead?: string;
  image?: string;
  children?: ReactNode;
  to?: string;
}) {
  const [failed, setFailed] = useState(false);
  return (
    <section className="phero">
      {image && !failed && (
        <div className="phero__bg" data-parallax>
          <img src={img(image)} alt="" onError={() => setFailed(true)} />
        </div>
      )}
      <div className="phero__contours" aria-hidden="true" />
      <div className="phero__inner wrap">
        <p className="eyebrow eyebrow--light phero__eyebrow">{eyebrow}</p>
        <SplitHeading as="h1" lines={title} className="phero__title" immediate delay={0.15} />
        {lead && <p className="phero__lead">{lead}</p>}
        {children}
      </div>
      <Ridge from="transparent" to={to} />
    </section>
  );
}
