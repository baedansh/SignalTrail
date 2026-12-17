import { useEffectEvent, useEffect, useState } from 'react';
import { api } from '../api/client';
import { getTokenRole } from '../utils/auth';

type Report = {
  id: number;
  trainNumber: string;
  carrier: 'JIO' | 'AIRTEL' | 'VI' | 'BSNL';
  signalStatus: 'GOOD' | 'WEAK' | 'NO_NETWORK';
  signalStrengthDbm: number;
  deviceModel: string;
  verified: boolean;
  createdAt: string;
};

export default function ReportsPage() {
  const role = getTokenRole();
  const [reports, setReports] = useState<Report[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [carrierFilter, setCarrierFilter] = useState<string>('ALL');
  const [statusFilter, setStatusFilter] = useState<string>('ALL');
  const [trainFilter, setTrainFilter] = useState('');

  const load = async () => {
    try {
      const x = await api.get('/reports');
      setError(null);
      setReports(x.data || []);
    } catch {
      setError('Could not load reports.');
    } finally {
      setLoading(false);
    }
  };

  const fetchReports = useEffectEvent(load);
  useEffect(() => {
    if (role !== 'ADMIN') return;
    const timer = setTimeout(fetchReports, 0);
    return () => clearTimeout(timer);
  }, [role]);

  if (role !== 'ADMIN') {
    return <section className='card card-pad'><h2 className='text-xl font-semibold'>Reports Management</h2><p className='mt-3 text-sm text-red-300'>Admin access required.</p></section>;
  }

  const filtered = reports.filter((r) => {
      if (carrierFilter !== 'ALL' && r.carrier !== carrierFilter) return false;
      if (statusFilter !== 'ALL' && r.signalStatus !== statusFilter) return false;
      if (trainFilter.trim() && !r.trainNumber.toLowerCase().includes(trainFilter.trim().toLowerCase())) return false;
      return true;
    });

  const toggleVerify = async (report: Report) => {
    try {
      await api.put(`/admin/reports/${report.id}/verify?verified=${(!report.verified).toString()}`);
      await load();
    } catch {
      setError('Failed to update verification status.');
    }
  };

  const remove = async (report: Report) => {
    try {
      await api.delete(`/admin/reports/${report.id}`);
      await load();
    } catch {
      setError('Failed to delete report.');
    }
  };

  return <section className='card card-pad'>
    <h2 className='text-xl font-semibold'>Reports Management</h2>
    <div className='mt-3 grid gap-2 md:grid-cols-3'>
      <select className='input' value={carrierFilter} onChange={(e) => setCarrierFilter(e.target.value)}>
        {['ALL', 'JIO', 'AIRTEL', 'VI', 'BSNL'].map((v) => <option key={v}>{v}</option>)}
      </select>
      <select className='input' value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}>
        {['ALL', 'GOOD', 'WEAK', 'NO_NETWORK'].map((v) => <option key={v}>{v}</option>)}
      </select>
      <input className='input' placeholder='Filter by train number' value={trainFilter} onChange={(e) => setTrainFilter(e.target.value)} />
    </div>

    {loading && <p className='mt-3 text-sm text-slate-300'>Loading reports...</p>}
    {error && <p className='mt-3 text-sm text-red-300'>{error}</p>}
    {!loading && !error && filtered.length === 0 && <p className='mt-3 text-sm text-slate-400'>No reports available for the selected filters.</p>}
    {!loading && !error && filtered.length > 0 && <div className='mt-4 overflow-x-auto'><table className='w-full text-sm'><thead><tr className='text-left text-slate-400'><th className='py-2'>Train</th><th>Carrier</th><th>Status</th><th>dBm</th><th>Device</th><th>Verified</th><th>Time</th><th>Actions</th></tr></thead><tbody>{filtered.map(r => <tr key={r.id} className='border-t border-white/10'><td className='py-2'>{r.trainNumber}</td><td>{r.carrier}</td><td>{r.signalStatus}</td><td>{r.signalStrengthDbm}</td><td>{r.deviceModel}</td><td>{r.verified ? 'Yes' : 'No'}</td><td>{new Date(r.createdAt).toLocaleString()}</td><td className='space-x-2'><button className='btn btn-muted' onClick={() => toggleVerify(r)}>{r.verified ? 'Unverify' : 'Verify'}</button><button className='btn btn-muted text-red-200 hover:text-red-100' onClick={() => remove(r)}>Delete</button></td></tr>)}</tbody></table></div>}
  </section>;
}
