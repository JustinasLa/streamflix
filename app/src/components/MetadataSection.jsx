
import { useState } from 'react';
import { Plus, X } from 'lucide-react';

export default function MetadataSection({
    heading,
    itemLabel,
    icon: Icon,
    items,
    onAdd,
    onRemove,
}) {
    const [itemId, setItemId] = useState('');
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');

    async function handleAdd(event) {
        event.preventDefault();
        setError('');

        const id = Number(itemId);

        if (!Number.isInteger(id) || id < 1) {
            setError('Please enter a valid ID.');
            return;
        }

        if (items.some((item) => item.id === id)) {
            setError('This item is already linked.');
            return;
        }

        setLoading(true);

        try {
            await onAdd(id);
            setItemId('');
        } catch (err) {
            setError(
                err.response?.data?.detail
                || err.message
                || 'Unable to add this item.'
            );
        } finally {
            setLoading(false);
        }
    }

    async function handleRemove(item) {
        setError('');

        const confirmed = window.confirm(
            `Remove "${item.name}" from this title?`
        );

        if (!confirmed) return;

        setLoading(true);

        try {
            await onRemove(item.id);
        } catch (err) {
            setError(
                err.response?.data?.detail
                || err.message
                || 'Unable to remove this item.'
            );
        } finally {
            setLoading(false);
        }
    }

    return (
        <section className="admin-panel metadata-panel">

            <div className="admin-panel-header">

                <div className="metadata-heading">
                    <Icon size={22} />
                    <h2>{heading}</h2>

                    <span className="metadata-count">
                        {items.length}
                    </span>
                </div>

            </div>

            <div className="metadata-body">

                {error && (
                    <div className="admin-form-error" role="alert">
                        {error}
                    </div>
                )}

                <div className="metadata-items">

                    {items.length === 0 && (
                        <p className="metadata-empty">
                            No items linked to this title.
                        </p>
                    )}

                    {items.map((item) => (
                        <div
                            className="metadata-chip"
                            key={item.id}
                        >
                            <div>
                                <span>{item.name}</span>

                                <small>ID: {item.id}</small>
                            </div>

                            <button
                                type="button"
                                className="metadata-remove"
                                disabled={loading}
                                onClick={() => handleRemove(item)}
                                aria-label={`Remove ${item.name}`}
                            >
                                <X size={17} />
                            </button>

                        </div>
                    ))}

                </div>

                <form
                    className="metadata-add-form"
                    onSubmit={handleAdd}
                >

                    <label className="admin-field">

                        {itemLabel} ID

                        <input
                            type="number"
                            min="1"
                            step="1"
                            value={itemId}
                            onChange={(event) =>
                                setItemId(event.target.value)
                            }
                            placeholder="Enter ID"
                            disabled={loading}
                            required
                        />

                    </label>

                    <button
                        type="submit"
                        className="admin-primary-button"
                        disabled={loading}
                    >
                        <Plus size={18} />

                        {loading
                            ? 'Please wait...'
                            : `Add ${itemLabel}`}
                    </button>

                </form>

            </div>

        </section>
    );
}
