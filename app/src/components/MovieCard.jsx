
import { Film, Tv, Info } from 'lucide-react';

import { getTitleImage } from '../utils/titleImages';

export default function MovieCard({ title, onDetails }) {
    const image = getTitleImage(title);

    return (
        <button
            className="movie-card"
            onClick={() => onDetails(title)}
            aria-label={`More information about ${title.name}`}
        >

            <div
                className={`movie-poster poster-theme-${title.id % 6}`}
            >

                {image && (
                    <img
                        src={image}
                        alt={title.name}
                        className="movie-poster-image"
                        loading="lazy"
                        onError={(event) => {
                            event.currentTarget.style.display = 'none';
                        }}
                    />
                )}

                <span className="poster-brand">S</span>

                <div className="poster-icon">
                    {title.type === 'SERIES'
                        ? <Tv size={48} strokeWidth={1} />
                        : <Film size={48} strokeWidth={1} />}
                </div>

                <span className="poster-title">
                    {title.name}
                </span>

            </div>

            <div className="movie-card-content">

                <h3>{title.name}</h3>

                <div className="movie-card-meta">

                    <span>
                        {title.type === 'SERIES'
                            ? 'TV Series'
                            : 'Movie'}
                    </span>

                    <span className="age-badge">
                        {title.minimumAge}+
                    </span>

                    <Info size={16} />

                </div>

            </div>

        </button>
    );
}
