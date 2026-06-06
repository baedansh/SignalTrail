import { useState } from 'react';
import { api } from '../api/client';
import type { Carrier } from '../types';

export default function ReportPage({ carrier }: { carrier: Carrier }) {
  const [trainNumber, setTrain] = useState('11055');
  const [deviceModel, setDevice] = useState('');
  const [signalStatus, setStatus] = useState('WEAK');
  const [signalStrengthDbm, setDbm] = useState(-100);
  const [networkType, setNet] = useState('FOUR_G');
  const [latitude, setLat] = useState(26.8467);
  const [longitude, setLng] = useState(80.9462);
  const [remarks, setRemarks] = useState('');
  const [statusMsg, setStatusMsg] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  const useCurrentLocation = () => {
    if (!navigator.geolocation) {
      setError('Geolocation is not available in this browser.');
      return;
    }
    navigator.geolocation.getCurrentPosition(
      (pos) => {
        setLat(Number(pos.coords.latitude.toFixed(6)));
        setLng(Number(pos.coords.longitude.toFixed(6)));
        setError(null);
      },
      () => setError('Location permission denied or unavailable.')
    );
  };

  return (
    <section className='card card-pad'>
      <h2 className='text-2xl font-semibold'>Submit Network Report</h2>
      <p className='mt-1 text-sm text-slate-300'>Mobile-first reporting. Carrier selected: <span className='font-semibold text-cyan-200'>{carrier}</span></p>

      <form className='mt-4 grid gap-3 md:grid-cols-2' onSubmit={async (e) => {
        e.preventDefault();
        setLoading(true); setError(null); setStatusMsg(null);
        try {
          await api.post('/reports', { carrier, deviceModel, signalStatus, signalStrengthDbm, networkType, latitude, longitude, trainNumber, remarks });
          setStatusMsg('Report submitted successfully. Thanks for improving route intelligence.');
        } catch {
          setError('Could not submit report. Check values and try again.');
        } finally { setLoading(false); }
      }}>
        <input className='input' value={trainNumber} onChange={(e) => setTrain(e.target.value)} placeholder='Train number' required />
        <input className='input' value={deviceModel} onChange={(e) => setDevice(e.target.value)} placeholder='Device model' required />

        <select className='input' value={signalStatus} onChange={(e) => setStatus(e.target.value)}>
          {['GOOD', 'WEAK', 'NO_NETWORK'].map((s) => <option key={s}>{s}</option>)}
        </select>
        <input className='input' type='number' value={signalStrengthDbm} onChange={(e) => setDbm(+e.target.value)} placeholder='Signal dBm' />

        <select className='input' value={networkType} onChange={(e) => setNet(e.target.value)}>
          {['NONE', 'TWO_G', 'THREE_G', 'FOUR_G', 'FIVE_G'].map((n) => <option key={n}>{n}</option>)}
        </select>
        <button type='button' className='btn btn-muted' onClick={useCurrentLocation}>Use Current Location</button>

        <input className='input' type='number' value={latitude} onChange={(e) => setLat(+e.target.value)} placeholder='Latitude' />
        <input className='input' type='number' value={longitude} onChange={(e) => setLng(+e.target.value)} placeholder='Longitude' />

        <input className='input md:col-span-2' value={remarks} onChange={(e) => setRemarks(e.target.value)} placeholder='Remarks (optional)' />
        <button className='btn btn-primary md:col-span-2' disabled={loading}>{loading ? 'Submitting...' : 'Submit Report'}</button>
      </form>

      {statusMsg && <div className='mt-3 rounded-2xl bg-emerald-400/15 p-3 text-sm text-emerald-200'>{statusMsg}</div>}
      {error && <div className='mt-3 rounded-2xl bg-red-400/15 p-3 text-sm text-red-200'>{error}</div>}
    </section>
  );
}
