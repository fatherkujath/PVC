import type { ReactNode } from 'react';
import { Link } from 'react-router-dom';

type Props = { to?: string; href?: string; children: ReactNode; variant?: 'solid' | 'ghost' | 'light' | 'line'; className?: string };

const Arrow = () => (
  <svg className="btn__arrow" width="14" height="14" viewBox="0 0 14 14" aria-hidden="true">
    <path d="M1 7h11M8 2.5 12.5 7 8 11.5" stroke="currentColor" strokeWidth="1.6" fill="none" strokeLinecap="round" strokeLinejoin="round" />
  </svg>
);

/** Pill button: a router Link for internal paths, an <a> for everything else (new tab if off-site). */
export default function Btn({ to, href, children, variant = 'solid', className = '' }: Props) {
  const cls = `btn btn--${variant} ${className}`;
  const inner = (
    <>
      <span className="btn__label">{children}</span>
      <Arrow />
    </>
  );
  if (to) return <Link to={to} className={cls}>{inner}</Link>;
  const external = href?.startsWith('http');
  return (
    <a href={href} className={cls} {...(external ? { target: '_blank', rel: 'noopener noreferrer' } : {})}>
      {inner}
    </a>
  );
}
