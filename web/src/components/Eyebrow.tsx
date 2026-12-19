export default function Eyebrow({ children, light = false }: { children: string; light?: boolean }) {
  return <p className={`eyebrow ${light ? 'eyebrow--light' : ''}`}>{children}</p>;
}
