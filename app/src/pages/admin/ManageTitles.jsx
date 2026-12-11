
import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';

import {
    Search,
    Film,
    Tv,
    LoaderCircle,
    Plus,
    Pencil,
    Trash2,
    CheckCircle,
    X,
    Layers,
    Settings,
} from 'lucide-react';

import titleService from '../../services/titleService';

import TitleForm from '../../components/TitleForm';
import DeleteConfirmation from '../../components/DeleteConfirmation';


export default function ManageTitles() {
    const [titles, setTitles] = useState([]);
    const [search, setSearch] = useState('');
    const [filter, setFilter] = useState('ALL');

    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');
    const [success, setSuccess] = useState('');

    const [formOpen, setFormOpen] = useState(false);
    const [editingTitle, setEditingTitle] = useState(null);
    const [deletingTitle, setDeletingTitle] = useState(null);

    async function loadTitles() {
        setLoading(true);
        setError('');

        try {
            const data = await titleService.getAllTitles();

            setTitles(data);
        } catch {
            setError('Unable to load titles.');
        } finally {
            setLoading(false);
        }
    }

    useEffect(() => {
        loadTitles();
    }, []);

    function openCreateForm() {
        setSuccess('');
        setEditingTitle(null);
        setFormOpen(true);
    }

    function openEditForm(title) {
        setSuccess('');
        setEditingTitle(title);
        setFormOpen(true);
    }

    function openDeleteForm(title) {
        setSuccess('');
        setDeletingTitle(title);
    }

    function closeForm() {
        setFormOpen(false);
        setEditingTitle(null);
    }

    function handleSaved() {
        const message = editingTitle
            ? 'Title successfully updated.'
            : 'Title successfully created.';

        closeForm();
        setSuccess(message);
        loadTitles();
    }

    function handleDeleted() {
        setDeletingTitle(null);
        setSuccess('Title successfully deleted.');
        loadTitles();
    }

    const filteredTitles = titles.filter((title) => {
        const matchesSearch = title.name
            .toLowerCase()
            .includes(search.trim().toLowerCase());

        const matchesType =
            filter === 'ALL' || title.type === filter;

        return matchesSearch && matchesType;
    });

    return (
        <div className="admin-manage-titles">

            <header className="admin-page-header">

                <div>
                    <span className="admin-eyebrow">
                        CATALOGUE
                    </span>

                    <h1>Manage Titles</h1>

                    <p>
                        Manage movies and TV shows
                        available on StreamFlix.
                    </p>
                </div>

                <button
                    className="admin-primary-button"
                    onClick={openCreateForm}
                >
                    <Plus size={20} />
                    Add Title
                </button>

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

            <section className="admin-panel">

                <div className="admin-toolbar">

                    <div className="admin-search">

                        <Search size={20} />

                        <input
                            type="search"
                            placeholder="Search titles..."
                            aria-label="Search titles"
                            value={search}
                            onChange={(event) =>
                                setSearch(event.target.value)
                            }
                        />

                    </div>

                    <select
                        className="admin-select"
                        value={filter}
                        aria-label="Filter by title type"
                        onChange={(event) =>
                            setFilter(event.target.value)
                        }
                    >
                        <option value="ALL">
                            All Types
                        </option>

                        <option value="FILM">
                            Movies
                        </option>

                        <option value="SERIES">
                            TV Shows
                        </option>
                    </select>

                </div>

                {loading ? (
                    <div className="admin-status">

                        <LoaderCircle
                            className="loading-spinner"
                            size={32}
                        />

                        <p>Loading titles...</p>

                    </div>

                ) : error ? (
                    <div className="admin-error" role="alert">
                        {error}
                    </div>

                ) : (
                    <>
                        <div className="admin-table-wrapper">

                            <table className="admin-table">

                                <thead>
                                    <tr>
                                        <th>ID</th>
                                        <th>Title</th>
                                        <th>Type</th>
                                        <th>Age Rating</th>
                                        <th>Duration</th>
                                        <th>TVMaze ID</th>
                                        <th>Actions</th>
                                    </tr>
                                </thead>

                                <tbody>

                                    {filteredTitles.map((title) => (
                                        <tr key={title.id}>

                                            <td>{title.id}</td>

                                            <td>
                                                <div className="admin-title-cell">

                                                    <div className="admin-title-icon">
                                                        {title.type === 'FILM'
                                                            ? <Film size={20} />
                                                            : <Tv size={20} />}
                                                    </div>

                                                    <span>
                                                        {title.name}
                                                    </span>

                                                </div>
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

                                            <td>
                                                {title.tvmazeId ?? '—'}
                                            </td>

                                            <td>                                                
                                                
                                                <div className="admin-row-actions">

                                                    <Link
                                                        to={`/admin/titles/${title.id}/settings`}
                                                        className="admin-icon-button admin-settings-button"
                                                        aria-label={`Manage settings of ${title.name}`}
                                                        title="Manage Title Settings"
                                                    >
                                                        <Settings size={18} />
                                                    </Link>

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
                                                        onClick={() => openEditForm(title)}
                                                        aria-label={`Edit ${title.name}`}
                                                        title="Edit title"
                                                    >
                                                        <Pencil size={18} />
                                                    </button>

                                                    <button
                                                        className="admin-icon-button admin-danger-button"
                                                        onClick={() => openDeleteForm(title)}
                                                        aria-label={`Delete ${title.name}`}
                                                        title="Delete title"
                                                    >
                                                        <Trash2 size={18} />
                                                    </button>

                                                </div>

                                            </td>

                                        </tr>
                                    ))}

                                    {filteredTitles.length === 0 && (
                                        <tr>
                                            <td
                                                colSpan={7}
                                                className="admin-empty"
                                            >
                                                No titles found.
                                            </td>
                                        </tr>
                                    )}

                                </tbody>

                            </table>

                        </div>

                        <div className="admin-table-footer">
                            Showing {filteredTitles.length} of{' '}
                            {titles.length} titles
                        </div>
                    </>
                )}

            </section>

            {formOpen && (
                <TitleForm
                    key={editingTitle?.id ?? 'new'}
                    title={editingTitle}
                    onClose={closeForm}
                    onSaved={handleSaved}
                />
            )}

            {deletingTitle && (
                <DeleteConfirmation
                    title={deletingTitle}
                    onClose={() => setDeletingTitle(null)}
                    onDeleted={handleDeleted}
                />
            )}

        </div>
    );
}
