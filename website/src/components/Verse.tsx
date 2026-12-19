import Reveal from './Reveal';

export default function Verse({ text, cite, dark = false }: { text: string; cite: string; dark?: boolean }) {
  return (
    <Reveal className={`verse ${dark ? 'verse--dark' : ''}`}>
      <span className="verse__mark" data-reveal aria-hidden="true">“</span>
      <blockquote data-reveal>{text}</blockquote>
      <cite data-reveal>{cite}</cite>
    </Reveal>
  );
}
