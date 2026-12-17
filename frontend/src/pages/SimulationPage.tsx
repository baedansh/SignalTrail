import { useEffectEvent, useEffect, useState } from 'react';
import { api } from '../api/client';
import type { Carrier, RouteAlerts, TrainRunningStatus } from '../types';

export default function SimulationPage({ carrier, setCarrier }: { carrier: Carrier; setCarrier: (c: Carrier) => void }) {
  const [train, setTrain] = useState('11055');
  const [progress, setProgress] = useState(35);
  const [status, setStatus] = useState<TrainRunningStatus | null>(null);
  const [alerts, setAlerts] = useState<RouteAlerts | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const simulate = async () => {
    setLoading(true);
    setError(null);
    try {
      const statusRes = await api.get(`/trains/${train}/status?progressPercent=${progress}`);
      setStatus(statusRes.data);
      const alertsRes = await api.get(`/predictions/route-alerts?trainNumber=${train}&carrier=${carrier}&currentSegmentIndex=${statusRes.data.currentSegmentIndex}&progressPercent=${statusRes.data.journeyProgressPercent}&speedKmph=${statusRes.data.speedKmph}`);
      setAlerts(alertsRes.data);
    } catch {
      setError('Simulation failed. Check train number and backend status.');
    } finally {
      setLoading(false);
    }
  };

  const runLatest = useEffectEvent(simulate);
  useEffect(() => {
    const timer = setTimeout(runLatest, 200);
    return () => clearTimeout(timer);
  }, [train, carrier, progress]);

  return (
    <div className='space-y-4'>
      <section className='card card-pad'>
        <h2 className='text-2xl font-semibold'>Journey Simulator</h2>
        <p className='mt-1 text-sm text-slate-300'>Simulate train progress and preview upcoming connectivity conditions.</p>
        <div className='mt-4 grid gap-3 md:grid-cols-4'>
          <input className='input' value={train} onChange={(e) => setTrain(e.target.value)} placeholder='Train Number' />
          <div className='md:col-span-2 rounded-2xl border border-white/10 bg-white/5 px-4 py-2'>
            <div className='flex items-center justify-between text-xs text-slate-300'><span>Journey Progress</span><span>{progress}%</span></div>
            <input type='range' className='mt-1 w-full accent-cyan-400' min={0} max={100} value={progress} onChange={(e) => setProgress(+e.target.value)} />
          </div>
          <button className='btn btn-primary' onClick={simulate} disabled={loading}>{loading ? 'Simulating...' : 'Run Simulation'}</button>
        </div>

        <div className='mt-3 flex flex-wrap gap-2'>
          {(['JIO', 'AIRTEL', 'VI', 'BSNL'] as Carrier[]).map((c) => (
            <button key={c} className={`rounded-2xl border px-4 py-2 text-sm ${carrier === c ? 'border-cyan-300 bg-cyan-400/20 text-cyan-100' : 'border-white/10 bg-white/5 text-slate-300'}`} onClick={() => setCarrier(c)}>{c}</button>
          ))}
        </div>
      </section>

      {error && <div className='card card-pad text-sm text-red-300'>{error}</div>}

      <section className='grid gap-3 md:grid-cols-2 lg:grid-cols-4'>
        {[
          ['Current train location', status ? `${status.lastStation} -> ${status.nextStation}` : '-'],
          ['Current status', alerts?.currentStatus || '-'],
          ['Dead zone ahead', alerts?.nextDeadZoneDistanceKm == null ? 'No immediate dead zone' : `${alerts.nextDeadZoneDistanceKm} km / ${alerts.nextDeadZoneEtaMinutes} min`],
          ['Network return', alerts?.networkReturnDistanceKm == null ? '-' : `${alerts.networkReturnDistanceKm} km / ${alerts.networkReturnEtaMinutes} min`],
        ].map(([title, value]) => (
          <div key={title} className='card card-pad'>
            <p className='text-xs text-slate-400'>{title}</p>
            <p className='mt-1 text-sm font-semibold'>{value}</p>
          </div>
        ))}
      </section>

      <section className='card card-pad'>
        <p className='text-sm text-cyan-100'>{alerts?.message || 'Run simulation to get alert details.'}</p>
      </section>
    </div>
  );
}
