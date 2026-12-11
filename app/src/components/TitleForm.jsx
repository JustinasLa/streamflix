
import { useState, useEffect, useRef } from 'react';
import { X } from 'lucide-react';

import titleService from '../services/titleService';

export default function TitleForm({
    title,
    onClose,
    onSaved,
}) {
    const isEditing = Boolean(title);
    const dialogRef = useRef(null);

    const [form, setForm] = useState({
        name: title?.name ?? '',
        type: title?.type ?? 'FILM',
        ageClassificationId:
            title?.ageClassificationId ?? '',
        durationMinutes:
            title?.durationMinutes ?? '',
        tvmazeId: title?.tvmazeId ?? '',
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

        if (!form.name.trim()) {
            setError('Title name is required.');
            return;
        }

        if (
            form.type === 'FILM' &&
            Number(form.durationMinutes) <= 0
        ) {
            setError('Please enter a valid movie duration.');
            return;
        }

        const data = {
            name: form.name.trim(),

            ageClassificationId:
                Number(form.ageClassificationId),

            durationMinutes:
                form.type === 'FILM'
                    ? Number(form.durationMinutes)
                    : null,

            tvmazeId:
                form.tvmazeId
                    ? Number(form.tvmazeId)
                    : null,
        };

        setSaving(true);

        try {
            if (isEditing) {
                await titleService.updateTitle(
                    title.id,
                    data
                );
            } else {
                await titleService.createTitle({
                    ...data,
                    type: form.type,
                });
            }

            onSaved();

        } catch (err) {
            setError(
                err.response?.data?.detail
                || 'Unable to save the title.'
            );
        } finally {
            setSaving(false);
        }
    }

    return (
        <dialog
            ref={dialogRef}
            className="admin-dialog"
            aria-labelledby="title-form-heading"
            onCancel={(event) => {
                event.preventDefault();

                if (!saving) onClose();
            }}
        >
            <div className="admin-dialog-header">

                <div>
                    <h2 id="title-form-heading">
                        {isEditing ? 'Edit Title' : 'Add Title'}
                    </h2>

                    <p>
                        {isEditing
                            ? 'Update title information.'
                            : 'Create a new movie or TV show.'}
                    </p>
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
                    Title name

                    <input
                        name="name"
                        value={form.name}
                        onChange={updateField}
                        placeholder="Enter title name"
                        maxLength={200}
                        required
                    />
                </label>

                <label className="admin-field">
                    Content type

                    <select
                        name="type"
                        value={form.type}
                        onChange={updateField}
                        disabled={isEditing}
                    >
                        <option value="FILM">
                            Movie
                        </option>

                        <option value="SERIES">
                            TV Show
                        </option>
                    </select>
                </label>

                <label className="admin-field">
                    Age classification ID

                    <input
                        type="number"
                        name="ageClassificationId"
                        value={form.ageClassificationId}
                        onChange={updateField}
                        min="1"
                        step="1"
                        required
                    />
                </label>

                {form.type === 'FILM' && (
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
                )}

                <label className="admin-field">
                    TVMaze ID (optional)

                    <input
                        type="number"
                        name="tvmazeId"
                        value={form.tvmazeId}
                        onChange={updateField}
                        placeholder="Optional"
                        min="1"
                        step="1"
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
                                : 'Create Title'}
                    </button>

                </div>

            </form>
        </dialog>
    );
}
