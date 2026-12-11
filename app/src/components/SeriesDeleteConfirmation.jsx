
import { useState, useEffect, useRef } from 'react';
import { Trash2 } from 'lucide-react';

import titleService from '../services/titleService';

export default function SeriesDeleteConfirmation({
    item,
    type,
    onClose,
    onDeleted,
}) {
    const dialogRef = useRef(null);

    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');

    const isSeason = type === 'season';

    const label = isSeason
        ? 'Season'
        : 'Episode';

    const name = isSeason
        ? `Season ${item.seasonNumber}`
        : item.name;

    useEffect(() => {
        const dialog = dialogRef.current;

        dialog.showModal();

        return () => dialog.close();
    }, []);

    async function handleDelete() {
        setLoading(true);
        setError('');

        try {
            if (isSeason) {
                await titleService.deleteSeason(item.id);
            } else {
                await titleService.deleteEpisode(item.id);
            }

            onDeleted();

        } catch (err) {
            setError(
                err.response?.data?.detail
                || `Unable to delete this ${type}.`
            );
        } finally {
            setLoading(false);
        }
    }

    return (
        <dialog
            ref={dialogRef}
            className="admin-dialog admin-delete-dialog"
            aria-labelledby="series-delete-heading"
            onCancel={(event) => {
                event.preventDefault();
                if (!loading) onClose();
            }}
        >
            <div className="admin-delete-content">

                <div className="admin-delete-icon">
                    <Trash2 size={26} />
                </div>

                <h2 id="series-delete-heading">
                    Delete {label}?
                </h2>

                <p>
                    Are you sure you want to delete
                    <strong> {name}</strong>?
                </p>

                <p>
                    This action cannot be undone.

                    {isSeason &&
                        ' All episodes in this season will also be deleted.'}
                </p>

                {error && (
                    <div className="admin-form-error" role="alert">
                        {error}
                    </div>
                )}

                <div className="admin-dialog-actions">

                    <button
                        className="admin-secondary-button"
                        onClick={onClose}
                        disabled={loading}
                        autoFocus
                    >
                        Cancel
                    </button>

                    <button
                        className="admin-primary-button"
                        onClick={handleDelete}
                        disabled={loading}
                    >
                        {loading
                            ? 'Deleting...'
                            : `Delete ${label}`}
                    </button>

                </div>

            </div>
        </dialog>
    );
}
