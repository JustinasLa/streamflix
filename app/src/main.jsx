import { StrictMode, useEffect, useState } from 'react';
import { createRoot } from 'react-dom/client';

function App() {
  const [apiStatus, setApiStatus] = useState('Checking…');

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

    checkApi();
    return () => request.abort();
  }, []);

  return (
    <main>
      <h1>StreamFlix</h1>
      <p>API status: <output>{apiStatus}</output></p>
    </main>
  );
}

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <App />
  </StrictMode>,
);
