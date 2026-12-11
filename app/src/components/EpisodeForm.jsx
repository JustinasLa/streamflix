
import { useState, useEffect, useRef } from 'react';
import { X } from 'lucide-react';

import titleService from '../services/titleService';

export default function EpisodeForm({
    seasonId,
    episode,
    onClose,
    onSaved,
}) {
    const dialogRef = useRef(null);
    const isEditing = Boolean(episode);

    const [form, setForm] = useState({
        episodeNumber: episode?.episodeNumber ?? '',
        name: episode?.name ?? '',
        durationMinutes: episode?.durationMinutes ?? '',
    });

    const [saving, setSaving] = useState(false);
    const [error, setError] = useState('');

    useEffect(() => {
        const dialog = dialogRef.current;

        dialog.showModal();

        return () => dialog.close();
    }, []);

    function updateField(event) {
        const { name, value } = event.target;

        setForm((previous) => ({
            ...previous,
            [name]: value,
        }));
    }

    async function handleSubmit(event) {
        event.preventDefault();
        setError('');

        const episodeNumber = Number(form.episodeNumber);
        const durationMinutes = Number(form.durationMinutes);

        if (
            !Number.isInteger(episodeNumber) ||
            episodeNumber < 1 ||
            !Number.isInteger(durationMinutes) ||
            durationMinutes < 1 ||
            !form.name.trim()
        ) {
            setError('Please enter valid episode information.');
            return;
        }

        const data = {
            episodeNumber,
            name: form.name.trim(),
            durationMinutes,
        };

        setSaving(true);

        try {
            if (isEditing) {
                await titleService.updateEpisode(
                    episode.id,
                    data
                );
            } else {
                await titleService.createEpisode(
                    seasonId,
                    data
                );
            }

            onSaved();

        } catch (err) {
            setError(
                err.response?.data?.detail
                || 'Unable to save the episode.'
            );
        } finally {
            setSaving(false);
        }
    }

    return (
        <dialog
            ref={dialogRef}
            className="admin-dialog"
            aria-labelledby="episode-form-heading"
            onCancel={(event) => {
                event.preventDefault();
                if (!saving) onClose();
            }}
        >
            <div className="admin-dialog-header">

                <div>
                    <h2 id="episode-form-heading">
                        {isEditing
                            ? 'Edit Episode'
                            : 'Add Episode'}
                    </h2>

                    <p>Manage episode information.</p>
                </div>

                <button
                    className="admin-icon-button"
                    onClick={onClose}
                    disabled={saving}
                    aria-label="Close form"
                >
                    <X size={22} />
                </button>

            </div>

            <form
                className="admin-form"
                onSubmit={handleSubmit}
            >

                {error && (
                    <div className="admin-form-error" role="alert">
                        {error}
                    </div>
                )}

                <label className="admin-field">

                    Episode number

                    <input
                        type="number"
                        name="episodeNumber"
                        value={form.episodeNumber}
                        onChange={updateField}
                        min="1"
                        step="1"
                        required
                    />

                </label>

                <label className="admin-field">

                    Episode name

                    <input
                        name="name"
                        value={form.name}
                        onChange={updateField}
                        maxLength={200}
                        placeholder="Enter episode name"
                        required
                    />

                </label>

                <label className="admin-field">

                    Duration (minutes)

                    <input
                        type="number"
                        name="durationMinutes"
                        value={form.durationMinutes}
                        onChange={updateField}
                        min="1"
                        step="1"
                        required
                    />

                </label>

                <div className="admin-dialog-actions">

                    <button
                        type="button"
                        className="admin-secondary-button"
                        onClick={onClose}
                        disabled={saving}
                    >
                        Cancel
                    </button>

                    <button
                        type="submit"
                        className="admin-primary-button"
                        disabled={saving}
                    >
                        {saving
                            ? 'Saving...'
                            : isEditing
                                ? 'Save Changes'
                                : 'Create Episode'}
                    </button>

                </div>

            </form>

        </dialog>
    );
}
