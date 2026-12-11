
import { useState, useEffect, useRef } from 'react';
import { Trash2 } from 'lucide-react';

import titleService from '../services/titleService';

export default function DeleteConfirmation({
    title,
    onClose,
    onDeleted,
}) {
    const dialogRef = useRef(null);

    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');

    useEffect(() => {
        const dialog = dialogRef.current;

        dialog.showModal();

        return () => dialog.close();
    }, []);

    async function handleDelete() {
        setLoading(true);
        setError('');

        try {
            await titleService.deleteTitle(title.id);

            onDeleted();

        } catch (err) {
            setError(
                err.response?.data?.detail
                || 'Unable to delete this title.'
            );
        } finally {
            setLoading(false);
        }
    }

    return (
        <dialog
            ref={dialogRef}
            className="admin-dialog admin-delete-dialog"
            aria-labelledby="delete-title-heading"
            onCancel={(event) => {
                event.preventDefault();

                if (!loading) onClose();
            }}
        >
            <div className="admin-delete-content">

                <div className="admin-delete-icon">
                    <Trash2 size={26} />
                </div>

                <h2 id="delete-title-heading">
                    Delete Title?
                </h2>

                <p>
                    Are you sure you want to delete
                    <strong> {title.name}</strong>?
                </p>

                <p>
                    This action cannot be undone.
                    Associated seasons and episodes
                    may also be deleted.
                </p>

                {error && (
                    <div
                        className="admin-form-error"
                        role="alert"
                    >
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
                            : 'Delete Title'}
                    </button>

                </div>

            </div>
        </dialog>
    );
}
