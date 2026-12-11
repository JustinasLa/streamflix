
import { Info, Film, Tv } from 'lucide-react';

import { getTitleBackground } from '../utils/titleImages';

export default function HeroBanner({ title, onDetails }) {
    if (!title) {
        return null;
    }

    const background = getTitleBackground(title);

    return (
        <section className="hero-banner">

            {background ? (
                <img
                    src={background}
                    alt=""
                    className="hero-background-image"
                    onError={(event) => {
                        event.currentTarget.style.display = 'none';
                    }}
                />
            ) : (
                <div className="hero-art">
                    {title.type === 'SERIES'
                        ? <Tv size={260} strokeWidth={0.7} />
                        : <Film size={260} strokeWidth={0.7} />}
                </div>
            )}

            <div className="hero-overlay" />

            <div className="hero-content">

                <div className="hero-label">
                    <span>S</span>

                    {title.type === 'SERIES'
                        ? 'S E R I E S'
                        : 'F I L M'}
                </div>

                <h1>{title.name}</h1>

                <div className="hero-meta">

                    <span className="featured-label">
                        Featured on StreamFlix
                    </span>

                    <span className="age-badge">
                        {title.minimumAge}+
                    </span>

                    {title.durationMinutes && (
                        <span>
                            {title.durationMinutes} min
                        </span>
                    )}

                </div>

                <p className="hero-description">
                    Discover movies and series on StreamFlix.
                    Explore our catalogue and find your next
                    favourite title.
                </p>

                <div className="hero-buttons">

                    <button
                        className="hero-info-button"
                        onClick={() => onDetails(title)}
                    >
                        <Info size={24} />
                        More Info
                    </button>

                </div>

            </div>

        </section>
    );
}
