import PageHero from '../components/PageHero';
import Btn from '../components/Btn';

export default function NotFound() {
  return (
    <PageHero eyebrow="404 · Off trail" title={['This trail doesn’t', <em key="e">go anywhere.</em>]} lead="The page you were looking for has moved or never existed.">
      <div className="row" style={{ marginTop: '2rem' }}>
        <Btn to="/" variant="light">Back to home</Btn>
      </div>
    </PageHero>
  );
}
