
import { useState, useEffect, useRef } from 'react';
import { X, Film, Tv, LoaderCircle } from 'lucide-react';
import { getTitleBackground } from '../utils/titleImages';
import titleService from '../services/titleService';

export default function TitleDetails({ title, onClose }) {
    const [details, setDetails] = useState(title);
    const [genres, setGenres] = useState([]);
    const [qualities, setQualities] = useState([]);
    const [guidelines, setGuidelines] = useState([]);

    const [seasons, setSeasons] = useState([]);
    const [episodes, setEpisodes] = useState([]);
    const [selectedSeason, setSelectedSeason] = useState('');

    const [loading, setLoading] = useState(true);
    const [episodesLoading, setEpisodesLoading] = useState(false);

    const [error, setError] = useState('');
    const [episodesError, setEpisodesError] = useState('');

    const dialogRef = useRef(null);
    const background = getTitleBackground(details);
    useEffect(() => {
        let cancelled = false;

        async function loadDetails() {
            setLoading(true);
            setError('');

            try {
                const [
                    titleData,
                    genresData,
                    qualitiesData,
                    guidelinesData,
                    seasonsData
                ] = await Promise.all([
                    titleService.getTitle(title.id),
                    titleService.getGenres(title.id),
                    titleService.getQualities(title.id),
                    titleService.getViewingGuidelines(title.id),

                    title.type === 'SERIES'
                        ? titleService.getSeasons(title.id)
                        : Promise.resolve([])
                ]);

                if (cancelled) return;

                const sortedSeasons = [...seasonsData].sort(
                    (a, b) => a.seasonNumber - b.seasonNumber
                );

                setDetails(titleData);
                setGenres(genresData);
                setQualities(qualitiesData);
                setGuidelines(guidelinesData);
                setSeasons(sortedSeasons);

                setSelectedSeason(
                    sortedSeasons.length
                        ? String(sortedSeasons[0].id)
                        : ''
                );

            } catch {
                if (!cancelled) {
                    setError(
                        'Unable to load title information.'
                    );
                }
            } finally {
                if (!cancelled) {
                    setLoading(false);
                }
            }
        }

        loadDetails();

        return () => {
            cancelled = true;
        };
    }, [title.id, title.type]);

    useEffect(() => {
        if (!selectedSeason) {
            setEpisodes([]);
            return;
        }

        let cancelled = false;

        async function loadEpisodes() {
            setEpisodesLoading(true);
            setEpisodesError('');
            setEpisodes([]);

            try {
                const data = await titleService.getEpisodes(
                    selectedSeason
                );

                if (!cancelled) {
                    setEpisodes(
                        [...data].sort(
                            (a, b) =>
                                a.episodeNumber - b.episodeNumber
                        )
                    );
                }

            } catch {
                if (!cancelled) {
                    setEpisodesError(
                        'Unable to load episodes.'
                    );
                }
            } finally {
                if (!cancelled) {
                    setEpisodesLoading(false);
                }
            }
        }

        loadEpisodes();

        return () => {
            cancelled = true;
        };
    }, [selectedSeason]);

    useEffect(() => {
        const dialog = dialogRef.current;
        const previousOverflow = document.body.style.overflow;

        document.body.style.overflow = 'hidden';

        dialog.showModal();

        return () => {
            dialog.close();
            document.body.style.overflow = previousOverflow;
        };
    }, []);

    return (
        <dialog
            ref={dialogRef}
            className="title-details-dialog"
            aria-labelledby="title-details-heading"
            onCancel={(event) => {
                event.preventDefault();
                onClose();
            }}
            onClick={(event) => {
                if (event.target === event.currentTarget) {
                    onClose();
                }
            }}
        >
            <section className="title-details">

                <div
                    className={
                        `title-details-hero poster-theme-${details.id % 6}`
                    }
                >
                    <button
                        className="details-close"
                        onClick={onClose}
                        aria-label="Close details"
                        autoFocus
                    >
                        <X size={25} />
                    </button>

                    
                    {background ? (
                        <img
                            src={background}
                            alt=""
                            className="details-background-image"
                            onError={(event) => {
                                event.currentTarget.style.display = 'none';
                            }}
                        />
                    ) : (
                        <div className="details-hero-icon">
                            {details.type === 'SERIES'
                                ? <Tv size={180} strokeWidth={0.7} />
                                : <Film size={180} strokeWidth={0.7} />}
                        </div>
                    )}


                    <div className="details-hero-content">

                        <div className="hero-label">
                            <span>S</span>

                            {details.type === 'SERIES'
                                ? 'S E R I E S'
                                : 'F I L M'}
                        </div>

                        <h1 id="title-details-heading">
                            {details.name}
                        </h1>

                    </div>
                </div>

                <div className="title-details-body">

                    {loading ? (
                        <div className="details-loading">
                            <LoaderCircle
                                size={32}
                                className="loading-spinner"
                            />
                            <p>Loading information...</p>
                        </div>

                    ) : error ? (
                        <div className="auth-error" role="alert">
                            {error}
                        </div>

                    ) : (
                        <>
                            <div className="details-metadata">

                                <span className="featured-label">
                                    {details.type === 'SERIES'
                                        ? 'TV Series'
                                        : 'Movie'}
                                </span>

                                <span className="age-badge">
                                    {details.minimumAge}+
                                </span>

                                {details.durationMinutes != null && (
                                    <span>
                                        {details.durationMinutes} min
                                    </span>
                                )}

                                {qualities.map((quality) => (
                                    <span
                                        className="quality-badge"
                                        key={quality.id}
                                    >
                                        {quality.name}
                                    </span>
                                ))}

                            </div>

                            <div className="details-information">

                                <p>
                                    <span>Genres: </span>

                                    {genres.length
                                        ? genres.map(
                                            (genre) => genre.name
                                        ).join(', ')
                                        : 'Not specified'}
                                </p>

                                <p>
                                    <span>Content warnings: </span>

                                    {guidelines.length
                                        ? guidelines.map(
                                            (guideline) => guideline.name
                                        ).join(', ')
                                        : 'None listed'}
                                </p>

                                <p>
                                    <span>Available quality: </span>

                                    {qualities.length
                                        ? qualities.map(
                                            (quality) => quality.name
                                        ).join(', ')
                                        : 'Not specified'}
                                </p>

                            </div>

                            {details.type === 'SERIES' && (
                                <section className="episodes-section">

                                    <div className="episodes-header">

                                        <h2>Episodes</h2>

                                        {seasons.length > 0 && (
                                            <select
                                                className="season-select"
                                                value={selectedSeason}
                                                aria-label="Select season"
                                                onChange={(event) =>
                                                    setSelectedSeason(
                                                        event.target.value
                                                    )
                                                }
                                            >
                                                {seasons.map((season) => (
                                                    <option
                                                        key={season.id}
                                                        value={season.id}
                                                    >
                                                        Season {season.seasonNumber}
                                                    </option>
                                                ))}
                                            </select>
                                        )}

                                    </div>

                                    {episodesLoading ? (
                                        <div className="details-loading">
                                            <LoaderCircle
                                                size={28}
                                                className="loading-spinner"
                                            />
                                            <p>Loading episodes...</p>
                                        </div>

                                    ) : episodesError ? (
                                        <p className="auth-error">
                                            {episodesError}
                                        </p>

                                    ) : episodes.length === 0 ? (
                                        <p className="empty-episodes">
                                            No episodes available.
                                        </p>

                                    ) : (
                                        <div className="episodes-list">

                                            {episodes.map((episode) => (
                                                <article
                                                    className="episode-item"
                                                    key={episode.id}
                                                >
                                                    <span
                                                        className="episode-number"
                                                    >
                                                        {episode.episodeNumber}
                                                    </span>

                                                    <div
                                                        className="episode-thumbnail"
                                                    >
                                                        <Film size={32} />
                                                    </div>

                                                    <div
                                                        className="episode-information"
                                                    >
                                                        <h3>
                                                            {episode.name}
                                                        </h3>

                                                        <p>
                                                            Episode {episode.episodeNumber}
                                                        </p>
                                                    </div>

                                                    <span
                                                        className="episode-duration"
                                                    >
                                                        {episode.durationMinutes} min
                                                    </span>

                                                </article>
                                            ))}

                                        </div>
                                    )}

                                </section>
                            )}

                        </>
                    )}

                </div>

            </section>
        </dialog>
    );
}
