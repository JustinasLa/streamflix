
import { useState, useEffect } from 'react';
import { LoaderCircle } from 'lucide-react';
import TitleDetails from '../../components/TitleDetails';

import Navbar from '../../components/Navbar';
import HeroBanner from '../../components/HeroBanner';
import MovieRow from '../../components/MovieRow';

import titleService from '../../services/titleService';

import '../../styles/catalogue.css';

export default function Home() {
    const [titles, setTitles] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');

    const [search, setSearch] = useState('');
    const [category, setCategory] = useState('ALL');
    const [selectedTitle, setSelectedTitle] = useState(null);

    useEffect(() => {
        let cancelled = false;

        async function loadTitles() {
            try {
                const data = await titleService.getAllTitles();

                if (!cancelled) {
                    setTitles(data);
                }
            } catch {
                if (!cancelled) {
                    setError('Unable to load the catalogue.');
                }
            } finally {
                if (!cancelled) {
                    setLoading(false);
                }
            }
        }

        loadTitles();

        return () => {
            cancelled = true;
        };
    }, []);

    const movies = titles.filter(
        (title) => title.type === 'FILM'
    );

    const series = titles.filter(
        (title) => title.type === 'SERIES'
    );

    const filteredTitles = titles.filter((title) => {
        const matchesSearch = title.name
            .toLowerCase()
            .includes(search.trim().toLowerCase());

        const matchesCategory =
            category === 'ALL' || title.type === category;

        return matchesSearch && matchesCategory;
    });

    const featuredTitle =
        titles.find((title) => title.name === 'Breaking Bad')
        ?? titles[0];

    const showDefaultHome =
        category === 'ALL' && search.trim() === '';

    return (
        <div className="catalogue-page">

            <Navbar
                search={search}
                setSearch={setSearch}
                category={category}
                setCategory={setCategory}
            />

            {loading ? (

                <div className="catalogue-status">
                    <LoaderCircle
                        className="loading-spinner"
                        size={42}
                    />
                    <p>Loading catalogue...</p>
                </div>

            ) : error ? (

                <div className="catalogue-status">
                    <p>{error}</p>

                    <button
                        className="hero-info-button"
                        onClick={() => window.location.reload()}
                    >
                        Try Again
                    </button>
                </div>

            ) : showDefaultHome ? (

                <>
                    <HeroBanner
                        title={featuredTitle}
                        onDetails={setSelectedTitle}
                    />

                    <main className="catalogue-content">

                        <MovieRow
                            heading="Popular on StreamFlix"
                            titles={titles}
                            onDetails={setSelectedTitle}
                        />

                        <MovieRow
                            heading="Movies"
                            titles={movies}
                            onDetails={setSelectedTitle}
                        />

                        <MovieRow
                            heading="TV Shows"
                            titles={series}
                            onDetails={setSelectedTitle}
                        />

                    </main>
                </>

            ) : (

                <main className="catalogue-search-results">

                    <h1>
                        {search.trim()
                            ? 'Search Results'
                            : category === 'FILM'
                                ? 'Movies'
                                : 'TV Shows'}
                    </h1>

                    {filteredTitles.length === 0 ? (
                        <p className="empty-catalogue">
                            No titles found.
                        </p>
                    ) : (
                        <MovieRow
                            heading={`${filteredTitles.length} titles`}
                            titles={filteredTitles}
                            onDetails={setSelectedTitle}
                        />
                    )}

                </main>

            )}

            {selectedTitle && (
                <TitleDetails
                    key={selectedTitle.id}
                    title={selectedTitle}
                    onClose={() => setSelectedTitle(null)}
                />
            )}

            <footer className="catalogue-footer">
                © 2026 StreamFlix
            </footer>

        </div>
    );
}
