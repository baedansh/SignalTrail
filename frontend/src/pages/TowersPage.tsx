import { useEffectEvent, useEffect, useState } from 'react';
import { api } from '../api/client';
import type { Carrier, Tower } from '../types';
import { getTokenRole } from '../utils/auth';

type TowerForm = {
  id?: number;
  carrier: Carrier;
  technology: string;
  latitude: number;
  longitude: number;
  rangeKm: number;
  towerCode: string;
};

const initialForm: TowerForm = {
  carrier: 'JIO',
  technology: 'FOUR_G',
  latitude: 26.8467,
  longitude: 80.9462,
  rangeKm: 4,
  towerCode: '',
};

export default function TowersPage({ carrier }: { carrier: Carrier }) {
  const role = getTokenRole();
  const [towers, setTowers] = useState<Tower[]>([]);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [form, setForm] = useState<TowerForm>({ ...initialForm, carrier });
  const [editingId, setEditingId] = useState<number | null>(null);

  const load = async () => {
    try {
      const r = await api.get('/towers');
      setError(null);
      setTowers(r.data || []);
    } catch {
      setError('Could not load towers.');
    } finally {
      setLoading(false);
    }
  };

  const fetchTowers = useEffectEvent(load);
  useEffect(() => {
    if (role !== 'ADMIN') return;
    const timer = setTimeout(fetchTowers, 0);
    return () => clearTimeout(timer);
  }, [carrier, role]);

  if (role !== 'ADMIN') {
    return <section className='card card-pad'><h2 className='text-xl font-semibold'>Tower Management</h2><p className='mt-3 text-sm text-red-300'>Admin access required.</p></section>;
  }

  const resetForm = () => {
    setEditingId(null);
    setForm({ ...initialForm, carrier });
  };

  const submit = async () => {
    setSaving(true);
    setError(null);
    try {
      if (editingId) {
        await api.put(`/admin/towers/${editingId}`, form);
      } else {
        await api.post('/admin/towers', form);
      }
      resetForm();
      await load();
    } catch {
      setError('Failed to save tower.');
    } finally {
      setSaving(false);
    }
  };

  const remove = async (id: number) => {
    try {
      await api.delete(`/admin/towers/${id}`);
      await load();
    } catch {
      setError('Failed to delete tower.');
    }
  };

  return <section className='card card-pad space-y-4'>
    <h2 className='text-xl font-semibold'>Tower Management</h2>

    <div className='grid gap-2 md:grid-cols-3'>
      <select className='input' value={form.carrier} onChange={(e) => setForm({ ...form, carrier: e.target.value as Carrier })}>
        {(['JIO', 'AIRTEL', 'VI', 'BSNL'] as Carrier[]).map((c) => <option key={c}>{c}</option>)}
      </select>
      <select className='input' value={form.technology} onChange={(e) => setForm({ ...form, technology: e.target.value })}>
        {['TWO_G', 'THREE_G', 'FOUR_G', 'FIVE_G'].map((t) => <option key={t}>{t}</option>)}
      </select>
      <input className='input' placeholder='Tower code' value={form.towerCode} onChange={(e) => setForm({ ...form, towerCode: e.target.value })} />
      <input className='input' type='number' placeholder='Latitude' value={form.latitude} onChange={(e) => setForm({ ...form, latitude: +e.target.value })} />
      <input className='input' type='number' placeholder='Longitude' value={form.longitude} onChange={(e) => setForm({ ...form, longitude: +e.target.value })} />
      <input className='input' type='number' placeholder='Range km' value={form.rangeKm} onChange={(e) => setForm({ ...form, rangeKm: +e.target.value })} />
      <div className='md:col-span-3 flex gap-2'>
        <button className='btn btn-primary' disabled={saving || !form.towerCode.trim()} onClick={submit}>{saving ? 'Saving...' : editingId ? 'Update Tower' : 'Add Tower'}</button>
        {editingId && <button className='btn btn-muted' onClick={resetForm}>Cancel Edit</button>}
      </div>
    </div>

    {loading && <p className='text-sm text-slate-300'>Loading towers...</p>}
    {error && <p className='text-sm text-red-300'>{error}</p>}
    {!loading && !error && towers.length === 0 && <p className='text-sm text-slate-400'>No tower records for this carrier.</p>}
    {!loading && !error && towers.length > 0 && <div className='overflow-x-auto'><table className='w-full text-sm'><thead><tr className='text-left text-slate-400'><th className='py-2'>Tower</th><th>Carrier</th><th>Tech</th><th>Range</th><th>Lat</th><th>Lng</th><th>Actions</th></tr></thead><tbody>{towers.map(t => <tr key={t.id} className='border-t border-white/10'><td className='py-2 font-medium'>{t.towerCode}</td><td>{t.carrier}</td><td>{t.technology}</td><td>{t.rangeKm} km</td><td>{t.latitude}</td><td>{t.longitude}</td><td className='space-x-2'><button className='btn btn-muted' onClick={() => { setEditingId(t.id); setForm({ id: t.id, carrier: t.carrier, technology: t.technology, latitude: t.latitude, longitude: t.longitude, rangeKm: t.rangeKm, towerCode: t.towerCode }); }}>Edit</button><button className='btn btn-muted text-red-200 hover:text-red-100' onClick={() => remove(t.id)}>Delete</button></td></tr>)}</tbody></table></div>}
  </section>;
}
