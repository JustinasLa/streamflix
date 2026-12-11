
import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';

import {
    Film,
    Tv,
    Library,
    Layers,
    MonitorPlay,
    LoaderCircle,
    ArrowRight,
} from 'lucide-react';

import { useAuth } from '../../context/AuthContext';
import titleService from '../../services/titleService';

export default function Dashboard() {
    const { email } = useAuth();

    const [stats, setStats] = useState({
        titles: 0,
        movies: 0,
        series: 0,
        seasons: 0,
        episodes: 0,
    });

    const [titles, setTitles] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');

    useEffect(() => {
        let cancelled = false;

        async function loadDashboard() {
            try {
                const allTitles =
                    await titleService.getAllTitles();

                const movies = allTitles.filter(
                    (title) => title.type === 'FILM'
                );

                const series = allTitles.filter(
                    (title) => title.type === 'SERIES'
                );

                const seasonLists = await Promise.all(
                    series.map((title) =>
                        titleService.getSeasons(title.id)
                    )
                );

                const allSeasons = seasonLists.flat();

                const episodeLists = await Promise.all(
                    allSeasons.map((season) =>
                        titleService.getEpisodes(season.id)
                    )
                );

                const allEpisodes = episodeLists.flat();

                if (!cancelled) {
                    setTitles(allTitles);

                    setStats({
                        titles: allTitles.length,
                        movies: movies.length,
                        series: series.length,
                        seasons: allSeasons.length,
                        episodes: allEpisodes.length,
                    });
                }

            } catch {
                if (!cancelled) {
                    setError(
                        'Unable to load dashboard statistics.'
                    );
                }
            } finally {
                if (!cancelled) {
                    setLoading(false);
                }
            }
        }

        loadDashboard();

        return () => {
            cancelled = true;
        };
    }, []);

    const statCards = [
        {
            label: 'Total Titles',
            value: stats.titles,
            icon: Library,
        },
        {
            label: 'Movies',
            value: stats.movies,
            icon: Film,
        },
        {
            label: 'TV Shows',
            value: stats.series,
            icon: Tv,
        },
        {
            label: 'Seasons',
            value: stats.seasons,
            icon: Layers,
        },
        {
            label: 'Episodes',
            value: stats.episodes,
            icon: MonitorPlay,
        },
    ];

    return (
        <div className="admin-dashboard">

            <header className="admin-page-header">

                <div>
                    <span className="admin-eyebrow">
                        CONTENT MANAGEMENT
                    </span>

                    <h1>Dashboard</h1>

                    <p>Welcome back, {email}</p>
                </div>

                <Link
                    to="/admin/titles"
                    className="admin-primary-button"
                >
                    Manage Titles
                    <ArrowRight size={18} />
                </Link>

            </header>

            {loading ? (
                <div className="admin-status">
                    <LoaderCircle
                        className="loading-spinner"
                        size={36}
                    />
                    <p>Loading dashboard...</p>
                </div>

            ) : error ? (
                <div className="admin-error" role="alert">
                    {error}
                </div>

            ) : (
                <>
                    <div className="admin-stats-grid">

                        {statCards.map((card) => {
                            const Icon = card.icon;

                            return (
                                <article
                                    key={card.label}
                                    className="admin-stat-card"
                                >

                                    <div className="admin-stat-icon">
                                        <Icon size={24} />
                                    </div>

                                    <p>{card.label}</p>

                                    <strong>{card.value}</strong>

                                </article>
                            );
                        })}

                    </div>

                    <section className="admin-panel">

                        <div className="admin-panel-header">

                            <h2>Catalogue Overview</h2>

                            <Link
                                to="/admin/titles"
                                className="admin-text-link"
                            >
                                View all
                                <ArrowRight size={16} />
                            </Link>

                        </div>

                        <div className="admin-table-wrapper">

                            <table className="admin-table">

                                <thead>
                                    <tr>
                                        <th>ID</th>
                                        <th>Title</th>
                                        <th>Type</th>
                                        <th>Age</th>
                                        <th>Duration</th>
                                    </tr>
                                </thead>

                                <tbody>

                                    {titles.slice(0, 5).map((title) => (
                                        <tr key={title.id}>
                                            <td>{title.id}</td>

                                            <td className="admin-title-name">
                                                {title.name}
                                            </td>

                                            <td>
                                                <span className="admin-type-badge">
                                                    {title.type === 'FILM'
                                                        ? 'Movie'
                                                        : 'TV Series'}
                                                </span>
                                            </td>

                                            <td>
                                                {title.minimumAge}+
                                            </td>

                                            <td>
                                                {title.durationMinutes != null
                                                    ? `${title.durationMinutes} min`
                                                    : '—'}
                                            </td>
                                        </tr>
                                    ))}

                                    {titles.length === 0 && (
                                        <tr>
                                            <td colSpan={5}>
                                                No titles available.
                                            </td>
                                        </tr>
                                    )}

                                </tbody>

                            </table>

                        </div>

                    </section>
                </>
            )}

        </div>
    );
}
