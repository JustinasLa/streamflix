
import { useState, useEffect, useRef } from 'react';
import { X } from 'lucide-react';

import titleService from '../services/titleService';

export default function SeasonForm({
    titleId,
    season,
    onClose,
    onSaved,
}) {
    const dialogRef = useRef(null);
    const isEditing = Boolean(season);

    const [seasonNumber, setSeasonNumber] = useState(
        season?.seasonNumber ?? ''
    );

    const [saving, setSaving] = useState(false);
    const [error, setError] = useState('');

    useEffect(() => {
        const dialog = dialogRef.current;

        dialog.showModal();

        return () => dialog.close();
    }, []);

    async function handleSubmit(event) {
        event.preventDefault();
        setError('');

        const number = Number(seasonNumber);

        if (!Number.isInteger(number) || number < 1) {
            setError('Enter a valid season number.');
            return;
        }

        setSaving(true);

        try {
            const data = {
                seasonNumber: number,
            };

            if (isEditing) {
                await titleService.updateSeason(
                    season.id,
                    data
                );
            } else {
                await titleService.createSeason(
                    titleId,
                    data
                );
            }

            onSaved();

        } catch (err) {
            setError(
                err.response?.data?.detail
                || 'Unable to save the season.'
            );
        } finally {
            setSaving(false);
        }
    }

    return (
        <dialog
            ref={dialogRef}
            className="admin-dialog"
            aria-labelledby="season-form-heading"
            onCancel={(event) => {
                event.preventDefault();
                if (!saving) onClose();
            }}
        >
            <div className="admin-dialog-header">

                <div>
                    <h2 id="season-form-heading">
                        {isEditing
                            ? 'Edit Season'
                            : 'Add Season'}
                    </h2>

                    <p>Manage the season number.</p>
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

                    Season number

                    <input
                        type="number"
                        min="1"
                        step="1"
                        value={seasonNumber}
                        onChange={(event) =>
                            setSeasonNumber(event.target.value)
                        }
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
                                : 'Create Season'}
                    </button>

                </div>

            </form>

        </dialog>
    );
}
