import { useEffect, useMemo, useState } from 'react';
import { api } from '../api/client';
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, PieChart, Pie, Cell, CartesianGrid, LineChart, Line } from 'recharts';

type Summary = {
  totalReports: number;
  reportsByCarrier: Record<string, number>;
  avgSignalByCarrier: Record<string, number>;
  deadZonesByRoute: Record<string, number>;
};

type CarrierComparison = {
  carrier: string;
  totalReports: number;
  noNetworkReports: number;
  noNetworkPercent: number;
  averageSignalStrength: number;
  uniqueDevices: number;
};

type RouteDeadZone = {
  trainNumber: string;
  totalReports: number;
  deadZoneReports: number;
  deadZonePercent: number;
  severity: 'LOW' | 'MEDIUM' | 'HIGH';
};

export default function AnalyticsPage() {
  const [summary, setSummary] = useState<Summary | null>(null);
  const [carrierComparison, setCarrierComparison] = useState<CarrierComparison[]>([]);
  const [routeDeadZones, setRouteDeadZones] = useState<RouteDeadZone[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const load = async () => {
      setLoading(true);
      setError(null);
      try {
        const [summaryRes, carrierRes, routeRes] = await Promise.all([
          api.get('/analytics/summary'),
          api.get('/analytics/carrier-comparison'),
          api.get('/analytics/route-dead-zones'),
        ]);
        setSummary(summaryRes.data);
        setCarrierComparison(carrierRes.data);
        setRouteDeadZones(routeRes.data);
      } catch {
        setError('Unable to load analytics. Please verify backend availability.');
      } finally {
        setLoading(false);
      }
    };

    load();
  }, []);

  const carrierBarData = useMemo(() => carrierComparison.map((c) => ({ carrier: c.carrier, reports: c.totalReports, avgSignal: c.averageSignalStrength })), [carrierComparison]);
  const deadZonePieData = useMemo(() => carrierComparison.map((c) => ({ name: c.carrier, value: c.noNetworkReports })), [carrierComparison]);

  return (
    <div className='space-y-4'>
      <section className='card card-pad'>
        <h2 className='text-2xl font-semibold'>Network Analytics Dashboard</h2>
        <p className='mt-1 text-sm text-slate-300'>Carrier coverage scorecards, dead-zone corridors, and signal strength trends.</p>
      </section>

      {loading && <div className='card card-pad skeleton h-24' />}
      {error && <div className='card card-pad text-sm text-red-300'>{error}</div>}

      {!loading && !error && summary && (
        <>
          <section className='grid gap-4 sm:grid-cols-2 lg:grid-cols-4'>
            <div className='card card-pad'><p className='text-xs text-slate-400'>Total Reports</p><p className='mt-1 text-2xl font-bold'>{summary.totalReports}</p></div>
            <div className='card card-pad'><p className='text-xs text-slate-400'>Carriers Covered</p><p className='mt-1 text-2xl font-bold'>{Object.keys(summary.reportsByCarrier || {}).length}</p></div>
            <div className='card card-pad'><p className='text-xs text-slate-400'>Routes Observed</p><p className='mt-1 text-2xl font-bold'>{routeDeadZones.length}</p></div>
            <div className='card card-pad'><p className='text-xs text-slate-400'>Worst Corridor</p><p className='mt-1 text-xl font-bold'>{routeDeadZones[0]?.trainNumber || '-'}</p></div>
          </section>

          <section className='grid gap-4 lg:grid-cols-2'>
            <div className='card card-pad'>
              <h3 className='mb-3 text-sm font-semibold text-slate-200'>Reports by Carrier</h3>
              <div className='h-72'>
                <ResponsiveContainer>
                  <BarChart data={carrierBarData}>
                    <CartesianGrid strokeDasharray='3 3' stroke='#334155' />
                    <XAxis dataKey='carrier' stroke='#94a3b8' />
                    <YAxis stroke='#94a3b8' />
                    <Tooltip />
                    <Bar dataKey='reports' fill='#22d3ee' radius={[8, 8, 0, 0]} />
                  </BarChart>
                </ResponsiveContainer>
              </div>
            </div>

            <div className='card card-pad'>
              <h3 className='mb-3 text-sm font-semibold text-slate-200'>No-Network Distribution</h3>
              <div className='h-72'>
                <ResponsiveContainer>
                  <PieChart>
                    <Pie data={deadZonePieData} dataKey='value' nameKey='name' outerRadius={100} label>
                      {deadZonePieData.map((_, i) => <Cell key={i} fill={['#22d3ee', '#0ea5e9', '#f59e0b', '#ef4444'][i % 4]} />)}
                    </Pie>
                    <Tooltip />
                  </PieChart>
                </ResponsiveContainer>
              </div>
            </div>
          </section>

          <section className='card card-pad'>
            <h3 className='mb-3 text-sm font-semibold text-slate-200'>Signal Strength Trend by Carrier</h3>
            <div className='h-72'>
              <ResponsiveContainer>
                <LineChart data={carrierBarData}>
                  <CartesianGrid strokeDasharray='3 3' stroke='#334155' />
                  <XAxis dataKey='carrier' stroke='#94a3b8' />
                  <YAxis stroke='#94a3b8' />
                  <Tooltip />
                  <Line dataKey='avgSignal' stroke='#34d399' strokeWidth={3} />
                </LineChart>
              </ResponsiveContainer>
            </div>
          </section>

          <section className='card card-pad'>
            <h3 className='mb-3 text-sm font-semibold text-slate-200'>Worst Dead-Zone Corridors</h3>
            <div className='overflow-x-auto'>
              <table className='w-full text-sm'>
                <thead>
                  <tr className='text-left text-slate-400'>
                    <th className='py-2'>Train</th>
                    <th>Total Reports</th>
                    <th>Dead-Zone Reports</th>
                    <th>Dead-Zone %</th>
                    <th>Severity</th>
                  </tr>
                </thead>
                <tbody>
                  {routeDeadZones.map((r) => (
                    <tr key={r.trainNumber} className='border-t border-white/10'>
                      <td className='py-2 font-medium'>{r.trainNumber}</td>
                      <td>{r.totalReports}</td>
                      <td>{r.deadZoneReports}</td>
                      <td>{r.deadZonePercent}%</td>
                      <td>
                        <span className={`badge ${r.severity === 'HIGH' ? 'bg-red-500/15 text-red-200' : r.severity === 'MEDIUM' ? 'bg-amber-500/15 text-amber-200' : 'bg-emerald-500/15 text-emerald-200'}`}>{r.severity}</span>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </section>
        </>
      )}
    </div>
  );
}
