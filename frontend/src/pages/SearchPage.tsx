import { useState } from 'react';
import { api } from '../api/client';
import type { TrainSearchResult } from '../types';
import { Link } from 'react-router-dom';

export default function SearchPage() {
  const [q, setQ] = useState('Lucknow');
  const [rows, setRows] = useState<TrainSearchResult[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const run = async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await api.get(`/trains/search?q=${encodeURIComponent(q)}`);
      setRows(res.data || []);
    } catch {
      setError('Could not fetch trains.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className='space-y-4'>
      <section className='card card-pad'>
        <h2 className='text-2xl font-semibold'>Train Running Status Search</h2>
        <p className='mt-1 text-sm text-slate-300'>Search by train number or name to open route + network intelligence dashboard.</p>
        <div className='mt-3 flex gap-2'>
          <input className='input' value={q} onChange={(e) => setQ(e.target.value)} placeholder='Enter train number or name' onKeyDown={(e) => e.key === 'Enter' && run()} />
          <button className='btn btn-primary' onClick={run}>Search</button>
        </div>
      </section>

      {loading && <div className='card card-pad skeleton h-24' />}
      {error && <div className='card card-pad text-sm text-red-300'>{error}</div>}
      {!loading && rows.length === 0 && <div className='card card-pad text-sm text-slate-400'>No trains loaded yet. Try a corridor keyword such as Lucknow, Kanpur, Mumbai, Pune, Delhi.</div>}

      <div className='grid gap-3 md:grid-cols-2'>
        {rows.map((r) => (
          <div key={r.trainNumber} className='card card-pad'>
            <p className='text-sm font-semibold text-cyan-200'>{r.trainNumber} - {r.trainName}</p>
            <p className='mt-1 text-sm text-slate-300'>{`${r.sourceStation} -> ${r.destinationStation}`}</p>
            <p className='mt-1 text-xs text-slate-400'>Distance: {r.totalDistanceKm} km | Duration: {r.scheduledDurationMinutes} min</p>
            <Link className='btn btn-muted mt-3' to={`/map?train=${r.trainNumber}`}>Open in Map Dashboard</Link>
          </div>
        ))}
      </div>
    </div>
  );
}
