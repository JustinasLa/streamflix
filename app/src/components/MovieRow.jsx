
import { useRef } from 'react';
import { ChevronLeft, ChevronRight } from 'lucide-react';

import MovieCard from './MovieCard';

export default function MovieRow({
    heading,
    titles,
    onDetails,
}) {
    const rowRef = useRef(null);

    function scroll(direction) {
        rowRef.current?.scrollBy({
            left: direction * rowRef.current.clientWidth * 0.8,
            behavior: 'smooth',
        });
    }

    if (!titles.length) {
        return null;
    }

    return (
        <section className="movie-section">

            <h2>{heading}</h2>

            <div className="movie-row-wrapper">

                <button
                    className="row-arrow row-arrow-left"
                    onClick={() => scroll(-1)}
                    aria-label="Scroll left"
                >
                    <ChevronLeft size={32} />
                </button>

                <div className="movie-row" ref={rowRef}>

                    {titles.map((title) => (
                        <MovieCard
                            key={title.id}
                            title={title}
                            onDetails={onDetails}
                        />
                    ))}

                </div>

                <button
                    className="row-arrow row-arrow-right"
                    onClick={() => scroll(1)}
                    aria-label="Scroll right"
                >
                    <ChevronRight size={32} />
                </button>

            </div>

        </section>
    );
}
