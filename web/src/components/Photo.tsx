import { useState, type ImgHTMLAttributes } from 'react';
import { img } from '../content';

/** An <img> from public/images that falls back to a contour-lined panel (with initials, if given) when the file is missing. */
export default function Photo({ name, alt, className = '', initials, ...rest }: { name: string; initials?: string } & ImgHTMLAttributes<HTMLImageElement>) {
  const [failed, setFailed] = useState(false);
  return (
    <div className={`photo ${failed ? 'photo--empty' : ''} ${className}`} data-initials={initials}>
      {!failed && <img src={img(name)} alt={alt} loading="lazy" onError={() => setFailed(true)} {...rest} />}
    </div>
  );
}
