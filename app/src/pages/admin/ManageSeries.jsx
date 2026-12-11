
import { useState, useEffect } from 'react';
import { Link, useParams } from 'react-router-dom';

import {
    ArrowLeft,
    Plus,
    Pencil,
    Trash2,
    Layers,
    MonitorPlay,
    LoaderCircle,
    CheckCircle,
    X,
} from 'lucide-react';

import titleService from '../../services/titleService';

import SeasonForm from '../../components/SeasonForm';
import EpisodeForm from '../../components/EpisodeForm';
import SeriesDeleteConfirmation from '../../components/SeriesDeleteConfirmation';

export default function ManageSeries() {
    const { titleId } = useParams();

    const [title, setTitle] = useState(null);
    const [seasons, setSeasons] = useState([]);
    const [episodes, setEpisodes] = useState([]);

    const [selectedSeasonId, setSelectedSeasonId] = useState(null);
    const [totalEpisodes, setTotalEpisodes] = useState(0);

    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');
    const [success, setSuccess] = useState('');

    const [seasonFormOpen, setSeasonFormOpen] = useState(false);
    const [editingSeason, setEditingSeason] = useState(null);

    const [episodeFormOpen, setEpisodeFormOpen] = useState(false);
    const [editingEpisode, setEditingEpisode] = useState(null);

    const [deletingItem, setDeletingItem] = useState(null);

    const [reloadVersion, setReloadVersion] = useState(0);

    useEffect(() => {
        let cancelled = false;

        async function loadSeries() {
            setLoading(true);
            setError('');

            try {
                const titleData =
                    await titleService.getTitle(titleId);

                if (cancelled) return;

                if (titleData.type !== 'SERIES') {
                    setTitle(titleData);
                    setError('This title is not a TV series.');
                    return;
                }

                const seasonsData =
                    await titleService.getSeasons(titleId);

                const sortedSeasons = [...seasonsData].sort(
                    (a, b) => a.seasonNumber - b.seasonNumber
                );

                const episodeLists = await Promise.all(
                    sortedSeasons.map((season) =>
                        titleService.getEpisodes(season.id)
                    )
                );

                if (cancelled) return;

                setTitle(titleData);
                setSeasons(sortedSeasons);
                setEpisodes(episodeLists.flat());

                setTotalEpisodes(
                    episodeLists.flat().length
                );

                setSelectedSeasonId((previous) => {
                    const exists = sortedSeasons.some(
                        (season) => season.id === previous
                    );

                    return exists
                        ? previous
                        : sortedSeasons[0]?.id ?? null;
                });

            } catch (err) {
                if (!cancelled) {
                    setError(
                        err.response?.data?.detail
                        || 'Unable to load series information.'
                    );
                }
            } finally {
                if (!cancelled) {
                    setLoading(false);
                }
            }
        }

        loadSeries();

        return () => {
            cancelled = true;
        };

    }, [titleId, reloadVersion]);

    const selectedSeason = seasons.find(
        (season) => season.id === selectedSeasonId
    );

    const selectedEpisodes = episodes
        .filter(
            (episode) => episode.seasonId === selectedSeasonId
        )
        .sort(
            (a, b) => a.episodeNumber - b.episodeNumber
        );

    function refresh(message) {
        setSuccess(message);
        setReloadVersion((previous) => previous + 1);
    }

    function openSeasonForm(season = null) {
        setSuccess('');
        setEditingSeason(season);
        setSeasonFormOpen(true);
    }

    function openEpisodeForm(episode = null) {
        setSuccess('');
        setEditingEpisode(episode);
        setEpisodeFormOpen(true);
    }

    function handleSeasonSaved() {
        setSeasonFormOpen(false);

        refresh(
            editingSeason
                ? 'Season successfully updated.'
                : 'Season successfully created.'
        );
    }

    function handleEpisodeSaved() {
        setEpisodeFormOpen(false);

        refresh(
            editingEpisode
                ? 'Episode successfully updated.'
                : 'Episode successfully created.'
        );
    }

    function handleDeleted() {
        const message = deletingItem.type === 'season'
            ? 'Season successfully deleted.'
            : 'Episode successfully deleted.';

        setDeletingItem(null);
        refresh(message);
    }

    return (
        <div className="admin-manage-series">

            <Link
                to="/admin/titles"
                className="admin-back-link"
            >
                <ArrowLeft size={18} />
                Back to Manage Titles
            </Link>

            <header className="admin-page-header">

                <div>
                    <span className="admin-eyebrow">
                        SERIES MANAGEMENT
                    </span>

                    <h1>{title?.name ?? 'Manage Series'}</h1>

                    <p>Manage seasons and episodes.</p>
                </div>

            </header>

            {success && (
                <div
                    className="admin-success-message"
                    role="status"
                >
                    <CheckCircle size={20} />

                    <span>{success}</span>

                    <button
                        className="admin-icon-button"
                        onClick={() => setSuccess('')}
                        aria-label="Dismiss message"
                    >
                        <X size={18} />
                    </button>
                </div>
            )}

            {loading ? (
                <div className="admin-status">

                    <LoaderCircle
                        className="loading-spinner"
                        size={36}
                    />

                    <p>Loading series...</p>

                </div>

            ) : error ? (
                <div className="admin-error" role="alert">
                    {error}
                </div>

            ) : (
                <>
                    <div className="series-stats">

                        <article className="admin-stat-card">

                            <div className="admin-stat-icon">
                                <Layers size={24} />
                            </div>

                            <p>Total Seasons</p>

                            <strong>{seasons.length}</strong>

                        </article>

                        <article className="admin-stat-card">

                            <div className="admin-stat-icon">
                                <MonitorPlay size={24} />
                            </div>

                            <p>Total Episodes</p>

                            <strong>{totalEpisodes}</strong>

                        </article>

                    </div>

                    <section className="admin-panel series-panel">

                        <div className="admin-panel-header">

                            <h2>Seasons</h2>

                            <button
                                className="admin-primary-button"
                                onClick={() => openSeasonForm()}
                            >
                                <Plus size={18} />
                                Add Season
                            </button>

                        </div>

                        <div className="admin-season-list">

                            {seasons.length === 0 && (
                                <p className="series-empty">
                                    No seasons available.
                                    Create your first season.
                                </p>
                            )}

                            {seasons.map((season) => (
                                <div
                                    key={season.id}
                                    className={
                                        `admin-season-item ${
                                            selectedSeasonId === season.id
                                                ? 'selected'
                                                : ''
                                        }`
                                    }
                                >

                                    <button
                                        className="admin-season-select"
                                        onClick={() =>
                                            setSelectedSeasonId(season.id)
                                        }
                                        aria-pressed={
                                            selectedSeasonId === season.id
                                        }
                                    >

                                        <Layers size={22} />

                                        <div>
                                            <strong>
                                                Season {season.seasonNumber}
                                            </strong>

                                            <span>
                                                {episodes.filter(
                                                    (episode) =>
                                                        episode.seasonId === season.id
                                                ).length}
                                                {' '}episodes
                                            </span>
                                        </div>

                                    </button>

                                    <div className="admin-row-actions">
                                        
                                        {title.type === 'SERIES' && (
                                            <Link
                                                to={`/admin/titles/${title.id}/series`}
                                                className="admin-icon-button admin-series-button"
                                                aria-label={`Manage seasons of ${title.name}`}
                                                title="Manage Seasons and Episodes"
                                            >
                                                <Layers size={18} />
                                            </Link>
                                        )}

                                        <button
                                            className="admin-icon-button"
                                            aria-label={
                                                `Edit season ${season.seasonNumber}`
                                            }
                                            onClick={() =>
                                                openSeasonForm(season)
                                            }
                                        >
                                            <Pencil size={18} />
                                        </button>

                                        <button
                                            className="admin-icon-button admin-danger-button"
                                            aria-label={
                                                `Delete season ${season.seasonNumber}`
                                            }
                                            onClick={() =>
                                                setDeletingItem({
                                                    type: 'season',
                                                    item: season,
                                                })
                                            }
                                        >
                                            <Trash2 size={18} />
                                        </button>

                                    </div>

                                </div>
                            ))}

                        </div>

                    </section>

                    {selectedSeason && (
                        <section className="admin-panel series-panel">

                            <div className="admin-panel-header">

                                <h2>
                                    Season {selectedSeason.seasonNumber}
                                    {' — Episodes'}
                                </h2>

                                <button
                                    className="admin-primary-button"
                                    onClick={() => openEpisodeForm()}
                                >
                                    <Plus size={18} />
                                    Add Episode
                                </button>

                            </div>

                            <div className="admin-table-wrapper">

                                <table className="admin-table">

                                    <thead>
                                        <tr>
                                            <th>Episode No.</th>
                                            <th>Name</th>
                                            <th>Duration</th>
                                            <th>Actions</th>
                                        </tr>
                                    </thead>

                                    <tbody>

                                        {selectedEpisodes.map((episode) => (
                                            <tr key={episode.id}>

                                                <td>
                                                    {episode.episodeNumber}
                                                </td>

                                                <td className="admin-title-name">
                                                    {episode.name}
                                                </td>

                                                <td>
                                                    {episode.durationMinutes} min
                                                </td>

                                                <td>
                                                    <div className="admin-row-actions">

                                                        <button
                                                            className="admin-icon-button"
                                                            aria-label={
                                                                `Edit ${episode.name}`
                                                            }
                                                            onClick={() =>
                                                                openEpisodeForm(episode)
                                                            }
                                                        >
                                                            <Pencil size={18} />
                                                        </button>

                                                        <button
                                                            className="admin-icon-button admin-danger-button"
                                                            aria-label={
                                                                `Delete ${episode.name}`
                                                            }
                                                            onClick={() =>
                                                                setDeletingItem({
                                                                    type: 'episode',
                                                                    item: episode,
                                                                })
                                                            }
                                                        >
                                                            <Trash2 size={18} />
                                                        </button>

                                                    </div>
                                                </td>

                                            </tr>
                                        ))}

                                        {selectedEpisodes.length === 0 && (
                                            <tr>
                                                <td
                                                    colSpan={4}
                                                    className="admin-empty"
                                                >
                                                    No episodes in this season.
                                                </td>
                                            </tr>
                                        )}

                                    </tbody>

                                </table>

                            </div>

                        </section>
                    )}
                </>
            )}

            {seasonFormOpen && (
                <SeasonForm
                    key={editingSeason?.id ?? 'new'}
                    titleId={titleId}
                    season={editingSeason}
                    onClose={() => setSeasonFormOpen(false)}
                    onSaved={handleSeasonSaved}
                />
            )}

            {episodeFormOpen && selectedSeason && (
                <EpisodeForm
                    key={editingEpisode?.id ?? 'new'}
                    seasonId={selectedSeason.id}
                    episode={editingEpisode}
                    onClose={() => setEpisodeFormOpen(false)}
                    onSaved={handleEpisodeSaved}
                />
            )}

            {deletingItem && (
                <SeriesDeleteConfirmation
                    item={deletingItem.item}
                    type={deletingItem.type}
                    onClose={() => setDeletingItem(null)}
                    onDeleted={handleDeleted}
                />
            )}

        </div>
    );
}
