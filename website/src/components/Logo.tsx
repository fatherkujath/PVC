/** Peaks-and-pines mark. Inherits currentColor so it works on dark and light grounds. */
export function Mark({ size = 34 }: { size?: number }) {
  return (
    <svg width={size} height={size * 0.72} viewBox="0 0 50 36" fill="none" aria-hidden="true">
      <path d="M1 34 L17 9 L24 19 L31 6 L49 34 Z" fill="currentColor" opacity="0.18" />
      <path d="M1 34 L17 9 L24 19 L31 6 L49 34" stroke="currentColor" strokeWidth="2" strokeLinejoin="round" />
      <path d="M27.5 11.5 L31 6 L34.6 11.6 L32.4 10.4 L31 12 L29.6 10.4 Z" fill="currentColor" />
      <g fill="var(--aspen)">
        <path d="M37 34 L40.5 22 L44 34 Z" />
        <path d="M41.5 34 L44 25 L46.5 34 Z" />
        <path d="M8 34 L10.6 26 L13.2 34 Z" />
      </g>
    </svg>
  );
}

export default function Logo() {
  return (
    <span className="logo">
      <Mark />
      <span className="logo__type">
        <span className="logo__name">Pine Valley</span>
        <span className="logo__sub">Church · Bayfield</span>
      </span>
    </span>
  );
}
