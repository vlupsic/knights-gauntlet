import { useEffect, useState } from 'react';

export default function App() {
  const [status, setStatus] = useState<string>('loading');
  useEffect(() => {
    fetch('/api/health').then(r => r.json()).then(d => setStatus(d.status)).catch(() => setStatus('down'));
  }, []);
  return (
    <div className="h-full flex items-center justify-center">
      <div className="text-3xl font-bold">Knight's Gauntlet — backend: {status}</div>
    </div>
  );
}
