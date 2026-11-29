import { StrictMode, useEffect, useState } from 'react';
import { createRoot } from 'react-dom/client';

function App() {
  const [apiStatus, setApiStatus] = useState('Checking…');
  const [titles, setTitles] = useState([]);
  const [catalogueMessage, setCatalogueMessage] = useState('Loading titles…');

  useEffect(() => {
    const request = new AbortController();

    async function checkApi() {
      try {
        const response = await fetch('/api/health', { signal: request.signal });
        if (response.ok) {
          setApiStatus('Available');
        } else {
          setApiStatus('Unavailable');
        }
      } catch {
        if (!request.signal.aborted) {
          setApiStatus('Unavailable');
        }
      }
    }

    async function loadTitles() {
      try {
        const response = await fetch('/v1/titles', {
          headers: { Accept: 'application/json' },
          signal: request.signal,
        });

        if (!response.ok) {
          setCatalogueMessage('Could not load the catalogue.');
          return;
        }

        const catalogue = await response.json();
        setTitles(catalogue.titles);

        if (catalogue.titles.length === 0) {
          setCatalogueMessage('No titles are available.');
        } else {
          setCatalogueMessage('');
        }
      } catch {
        if (!request.signal.aborted) {
          setCatalogueMessage('Could not load the catalogue.');
        }
      }
    }

    checkApi();
    loadTitles();
    return () => request.abort();
  }, []);

  let catalogueContent = <p role="status">{catalogueMessage}</p>;

  if (titles.length > 0) {
    catalogueContent = (
      <ul>
        {titles.map((title) => (
          <li key={title.id}>
            {title.name} ({title.type}, age {title.minimumAge}+)
          </li>
        ))}
      </ul>
    );
  }

  return (
    <main>
      <h1>StreamFlix</h1>
      <p>API status: <output>{apiStatus}</output></p>
      <h2>Catalogue</h2>
      {catalogueContent}
    </main>
  );
}

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <App />
  </StrictMode>,
);
