
import { useState, useEffect } from 'react';
import { Link, useParams } from 'react-router-dom';

import {
    ArrowLeft,
    Tags,
    Monitor,
    ShieldAlert,
    LoaderCircle,
    CheckCircle,
    X,
} from 'lucide-react';

import titleService from '../../services/titleService';
import MetadataSection from '../../components/MetadataSection';

export default function ManageTitleSettings() {
    const { titleId } = useParams();

    const [title, setTitle] = useState(null);

    const [genres, setGenres] = useState([]);
    const [qualities, setQualities] = useState([]);
    const [guidelines, setGuidelines] = useState([]);

    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');
    const [success, setSuccess] = useState('');

    useEffect(() => {
        let cancelled = false;

        async function loadData() {
            setLoading(true);
            setError('');

            try {
                const [
                    titleData,
                    genresData,
                    qualitiesData,
                    guidelinesData,
                ] = await Promise.all([
                    titleService.getTitle(titleId),
                    titleService.getGenres(titleId),
                    titleService.getQualities(titleId),
                    titleService.getViewingGuidelines(titleId),
                ]);

                if (cancelled) return;

                setTitle(titleData);
                setGenres(genresData);
                setQualities(qualitiesData);
                setGuidelines(guidelinesData);

            } catch (err) {
                if (!cancelled) {
                    setError(
                        err.response?.data?.detail
                        || 'Unable to load title settings.'
                    );
                }
            } finally {
                if (!cancelled) {
                    setLoading(false);
                }
            }
        }

        loadData();

        return () => {
            cancelled = true;
        };

    }, [titleId]);

    async function changeMetadata(
        action,
        getItems,
        setItems,
        message
    ) {
        setSuccess('');

        await action();

        try {
            const updatedItems = await getItems(titleId);
            setItems(updatedItems);
            setSuccess(message);
        } catch {
            throw new Error(
                'Change saved, but the list could not be refreshed. Reload the page.'
            );
        }
    }

    function addGenre(id) {
        return changeMetadata(
            () => titleService.addGenre(titleId, id),
            titleService.getGenres,
            setGenres,
            'Genre successfully added.'
        );
    }

    function removeGenre(id) {
        return changeMetadata(
            () => titleService.removeGenre(titleId, id),
            titleService.getGenres,
            setGenres,
            'Genre successfully removed.'
        );
    }

    function addQuality(id) {
        return changeMetadata(
            () => titleService.addQuality(titleId, id),
            titleService.getQualities,
            setQualities,
            'Quality successfully added.'
        );
    }

    function removeQuality(id) {
        return changeMetadata(
            () => titleService.removeQuality(titleId, id),
            titleService.getQualities,
            setQualities,
            'Quality successfully removed.'
        );
    }

    function addGuideline(id) {
        return changeMetadata(
            () => titleService.addViewingGuideline(titleId, id),
            titleService.getViewingGuidelines,
            setGuidelines,
            'Viewing guideline successfully added.'
        );
    }

    function removeGuideline(id) {
        return changeMetadata(
            () => titleService.removeViewingGuideline(titleId, id),
            titleService.getViewingGuidelines,
            setGuidelines,
            'Viewing guideline successfully removed.'
        );
    }

    return (
        <div className="admin-title-settings">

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
                        CONTENT SETTINGS
                    </span>

                    <h1>
                        {title?.name ?? 'Title Settings'}
                    </h1>

                    <p>
                        Manage genres, streaming qualities
                        and viewing guidelines.
                    </p>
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

                    <p>Loading title settings...</p>

                </div>

            ) : error ? (
                <div className="admin-error" role="alert">
                    {error}
                </div>

            ) : (
                <div className="metadata-grid">

                    <MetadataSection
                        heading="Genres"
                        itemLabel="Genre"
                        icon={Tags}
                        items={genres}
                        onAdd={addGenre}
                        onRemove={removeGenre}
                    />

                    <MetadataSection
                        heading="Available Qualities"
                        itemLabel="Quality"
                        icon={Monitor}
                        items={qualities}
                        onAdd={addQuality}
                        onRemove={removeQuality}
                    />

                    <MetadataSection
                        heading="Viewing Guidelines"
                        itemLabel="Guideline"
                        icon={ShieldAlert}
                        items={guidelines}
                        onAdd={addGuideline}
                        onRemove={removeGuideline}
                    />

                </div>
            )}

        </div>
    );
}
