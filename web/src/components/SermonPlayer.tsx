import { useState } from 'react';
import { ytThumb } from '../content';

/** A YouTube poster that swaps itself for the player on click, so nothing loads from YouTube until asked. */
export default function SermonPlayer({ id, title, date, big = false }: { id: string; title: string; date: string; big?: boolean }) {
  const [playing, setPlaying] = useState(false);
  return (
    <div className={`player ${big ? 'player--big' : ''}`}>
      <div className="player__frame">
        {playing ? (
          <iframe
            src={`https://www.youtube-nocookie.com/embed/${id}?autoplay=1&rel=0`}
            title={title}
            allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture"
            allowFullScreen
          />
        ) : (
          <button className="player__poster" onClick={() => setPlaying(true)} aria-label={`Play ${title}`}>
            <img src={ytThumb(id)} alt="" loading="lazy" />
            <span className="player__play" aria-hidden="true">
              <svg width="18" height="20" viewBox="0 0 18 20"><path d="M1 1.5v17L17 10z" fill="currentColor" /></svg>
            </span>
          </button>
        )}
      </div>
      <div className="player__meta">
        <p className="player__date">{date}</p>
        <p className="player__title">{title}</p>
      </div>
    </div>
  );
}
