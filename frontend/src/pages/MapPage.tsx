import { useEffect, useState } from 'react';
import { api } from '../api/client';
import { MapContainer, TileLayer, CircleMarker, Popup, Polyline, Circle, Marker, useMap } from 'react-leaflet';
import type { Bubble, Carrier, RouteAlerts, RouteHeatmapSegment, RoutePoint, Tower, TrainProfile, TrainRunningStatus, TrainSearchResult } from '../types';
import L from 'leaflet';
import 'leaflet/dist/leaflet.css';
import { useSearchParams } from 'react-router-dom';

const MapContainerAny: any = MapContainer;
const TileLayerAny: any = TileLayer;
const CircleMarkerAny: any = CircleMarker;
const PopupAny: any = Popup;
const PolylineAny: any = Polyline;
const CircleAny: any = Circle;
const MarkerAny: any = Marker;

const trainIcon = L.divIcon({
  className: '',
  html: '<div style="width:18px;height:18px;border-radius:50%;background:#22d3ee;box-shadow:0 0 0 6px rgba(34,211,238,0.2),0 0 20px rgba(34,211,238,0.65)"></div>',
  iconSize: [18, 18],
  iconAnchor: [9, 9],
});

const sampleChips = ['11055', '12103', '12533', '14163', '12229', '12034'];

function FitToRoute({ route }: { route: RoutePoint[] }) {
  const map = useMap();
  useEffect(() => {
    if (route.length > 1) {
      map.fitBounds(route.map((p) => [p.latitude, p.longitude]), { padding: [40, 40] });
    }
  }, [route, map]);
  return null;
}

export default function MapPage({ carrier, setCarrier }: { carrier: Carrier; setCarrier: (c: Carrier) => void }) {
  const [searchParams] = useSearchParams();
  const [query, setQuery] = useState('11055');
  const [trainNumber, setTrainNumber] = useState('11055');

  const [profile, setProfile] = useState<TrainProfile | null>(null);
  const [route, setRoute] = useState<RoutePoint[]>([]);
  const [status, setStatus] = useState<TrainRunningStatus | null>(null);
  const [alerts, setAlerts] = useState<RouteAlerts | null>(null);
  const [heatmap, setHeatmap] = useState<RouteHeatmapSegment[]>([]);
  const [bubbles, setBubbles] = useState<Bubble[]>([]);
  const [towers, setTowers] = useState<Tower[]>([]);
  const [searchResults, setSearchResults] = useState<TrainSearchResult[]>([]);

  const [showTowers, setShowTowers] = useState(true);
  const [showCoverage, setShowCoverage] = useState(false);
  const [showBubbles, setShowBubbles] = useState(false);
  const [showStations, setShowStations] = useState(true);

  const [simProgress, setSimProgress] = useState<number | null>(null);

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const segmentColor = (s: string) => {
    if (s === 'GOOD') return '#22c55e';
    if (s === 'WEAK') return '#f59e0b';
    if (s === 'NO_NETWORK') return '#ef4444';
    return '#64748b';
  };

  const loadDashboard = async (tn: string, c: Carrier, progressOverride: number | null = simProgress) => {
    setLoading(true);
    setError(null);
    try {
      const [profileRes, routeRes, statusRes, heatmapRes, towerRes, bubbleRes] = await Promise.all([
        api.get(`/trains/${tn}`),
        api.get(`/trains/${tn}/route`),
        api.get(`/trains/${tn}/status${progressOverride == null ? '' : `?progressPercent=${progressOverride}`}`),
        api.get(`/network/route-heatmap?trainNumber=${tn}&carrier=${c}`),
        api.get(`/towers?carrier=${c}`),
        api.get(`/reports/aggregated?trainNumber=${tn}&carrier=${c}`),
      ]);

      setProfile(profileRes.data);
      setRoute(routeRes.data);
      setStatus(statusRes.data);
      setHeatmap(heatmapRes.data);
      setTowers(towerRes.data);
      setBubbles(bubbleRes.data);

      const alertsRes = await api.get(`/predictions/route-alerts?trainNumber=${tn}&carrier=${c}&currentSegmentIndex=${statusRes.data.currentSegmentIndex}&speedKmph=${statusRes.data.speedKmph}`);
      setAlerts(alertsRes.data);
    } catch {
      setError('Unable to load train dashboard. Try another train number or check backend status.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    const trainFromQuery = searchParams.get('train');
    if (trainFromQuery) {
      setQuery(trainFromQuery);
      setTrainNumber(trainFromQuery);
    }
  }, [searchParams]);

  useEffect(() => {
    loadDashboard(trainNumber, carrier);
  }, [trainNumber, carrier]);

  const searchTrain = async () => {
    try {
      const res = await api.get(`/trains/search?q=${encodeURIComponent(query)}`);
      setSearchResults(res.data || []);
      const exact = (res.data || []).find((x: TrainSearchResult) => x.trainNumber === query.trim());
      if (exact) setTrainNumber(exact.trainNumber);
      else if (res.data?.length) setTrainNumber(res.data[0].trainNumber);
      else setError('No train found for this query.');
    } catch {
      setError('Search failed.');
    }
  };

  const currentMarker: [number, number] | null = status ? [status.currentLat, status.currentLng] : null;

  return (
    <div className='grid gap-4 lg:grid-cols-[350px_1fr]'>
      <aside className='space-y-4'>
        <section className='card card-pad'>
          <p className='text-xs uppercase tracking-[0.2em] text-cyan-300'>Train Search</p>
          <div className='mt-2 flex gap-2'>
            <input className='input' placeholder='Enter train number or train name' value={query} onChange={(e) => setQuery(e.target.value)} onKeyDown={(e) => e.key === 'Enter' && searchTrain()} />
            <button className='btn btn-primary' onClick={searchTrain}>Find</button>
          </div>
          <div className='mt-3 flex flex-wrap gap-2'>
            {sampleChips.map((chip) => (
              <button key={chip} className='rounded-2xl border border-white/10 bg-white/5 px-3 py-1 text-xs text-slate-200' onClick={() => { setQuery(chip); setTrainNumber(chip); }}>{chip}</button>
            ))}
          </div>
          {searchResults.length > 0 && (
            <div className='mt-3 max-h-36 overflow-auto rounded-2xl border border-white/10 p-2'>
              {searchResults.slice(0, 6).map((r) => (
                <button key={r.trainNumber} className='mb-1 w-full rounded-xl bg-white/5 p-2 text-left text-xs hover:bg-white/10' onClick={() => setTrainNumber(r.trainNumber)}>
                  <div className='font-semibold text-cyan-200'>{r.trainNumber} - {r.trainName}</div>
                  <div className='text-slate-300'>{`${r.sourceStation} -> ${r.destinationStation}`}</div>
                </button>
              ))}
            </div>
          )}
        </section>

        <section className='card card-pad'>
          <p className='text-xs uppercase tracking-[0.2em] text-cyan-300'>Carrier</p>
          <div className='mt-2 grid grid-cols-2 gap-2'>
            {(['JIO', 'AIRTEL', 'VI', 'BSNL'] as Carrier[]).map((c) => (
              <button key={c} className={`rounded-2xl border px-3 py-2 text-sm ${carrier === c ? 'border-cyan-300 bg-cyan-400/20 text-cyan-100' : 'border-white/10 bg-white/5 text-slate-300'}`} onClick={() => setCarrier(c)}>{c}</button>
            ))}
          </div>
        </section>

        <section className='card card-pad'>
          <p className='text-xs uppercase tracking-[0.2em] text-cyan-300'>Journey Simulator</p>
          <input className='mt-3 w-full accent-cyan-400' type='range' min={0} max={100} step={1} value={simProgress ?? status?.journeyProgressPercent ?? 0} onChange={(e) => setSimProgress(+e.target.value)} />
          <div className='mt-2 flex gap-2'>
            <button className='btn btn-muted flex-1' onClick={() => setSimProgress(null)}>Live</button>
            <button className='btn btn-primary flex-1' onClick={() => loadDashboard(trainNumber, carrier, simProgress)}>Apply</button>
          </div>
        </section>

        <section className='card card-pad space-y-2'>
          <p className='text-xs uppercase tracking-[0.2em] text-cyan-300'>Overlays</p>
          {[
            ['Show towers', showTowers, setShowTowers],
            ['Show tower coverage', showCoverage, setShowCoverage],
            ['Show signal bubbles', showBubbles, setShowBubbles],
            ['Show station markers', showStations, setShowStations],
          ].map(([label, value, setter]) => (
            <label key={label as string} className='flex items-center justify-between rounded-xl bg-white/5 px-3 py-2 text-sm'>
              <span>{label as string}</span>
              <input type='checkbox' checked={value as boolean} onChange={(e) => (setter as any)(e.target.checked)} />
            </label>
          ))}
        </section>
      </aside>

      <section className='space-y-4'>
        <div className='grid gap-3 sm:grid-cols-2 lg:grid-cols-4'>
          {loading ? Array.from({ length: 8 }).map((_, i) => <div key={i} className='card card-pad skeleton h-24' />) : (
            <>
              <div className='card card-pad'><p className='text-xs text-slate-400'>Selected Train</p><p className='mt-1 text-sm font-semibold'>{profile?.trainNumber} - {profile?.trainName}</p></div>
              <div className='card card-pad'><p className='text-xs text-slate-400'>Current Location</p><p className='mt-1 text-sm font-semibold'>{status ? `${status.lastStation} -> ${status.nextStation}` : '-'}</p></div>
              <div className='card card-pad'><p className='text-xs text-slate-400'>Delay / Status</p><p className='mt-1 text-sm font-semibold'>{status?.statusText}</p></div>
              <div className='card card-pad'><p className='text-xs text-slate-400'>Next Station ETA</p><p className='mt-1 text-sm font-semibold'>{status?.etaToNextStationMinutes ?? '-'} min</p></div>
              <div className='card card-pad'><p className='text-xs text-slate-400'>Upcoming Dead Zone</p><p className='mt-1 text-sm font-semibold'>{alerts?.nextDeadZoneDistanceKm == null ? 'None soon' : `${alerts.nextDeadZoneDistanceKm} km`}</p></div>
              <div className='card card-pad'><p className='text-xs text-slate-400'>Network Return</p><p className='mt-1 text-sm font-semibold'>{alerts?.networkReturnDistanceKm == null ? '-' : `${alerts.networkReturnDistanceKm} km`}</p></div>
              <div className='card card-pad'><p className='text-xs text-slate-400'>Carrier</p><p className='mt-1 text-sm font-semibold'>{carrier}</p></div>
              <div className='card card-pad'><p className='text-xs text-slate-400'>Coverage Score</p><p className='mt-1 text-sm font-semibold'>{Math.round((heatmap.filter((s) => s.status === 'GOOD').length / Math.max(1, heatmap.length)) * 100)}%</p></div>
            </>
          )}
        </div>

        {error && <div className='card card-pad text-sm text-red-300'>{error}</div>}

        <div className='grid gap-4 xl:grid-cols-[1fr_340px]'>
          <section className='card overflow-hidden'>
            <MapContainerAny center={[22.5, 80.0]} zoom={5} style={{ height: '72vh', minHeight: '460px' }}>
              <TileLayerAny url='https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png' />
              <FitToRoute route={route} />

              {heatmap.map((seg) => (
                <PolylineAny
                  key={`seg-${seg.segmentIndex}`}
                  positions={[[seg.fromLat, seg.fromLng], [seg.toLat, seg.toLng]]}
                  pathOptions={{ color: segmentColor(seg.status), weight: 7, opacity: 0.9 }}
                >
                  <PopupAny>
                    <div className='space-y-1 text-xs'>
                      <div><b>{carrier}</b> segment #{seg.segmentIndex}</div>
                      <div>Status: {seg.status}</div>
                      <div>Avg signal: {seg.avgSignalDbm} dBm</div>
                      <div>Reports: {seg.reportCount}</div>
                      <div>Confidence: {seg.confidence}</div>
                      <div>Distance: {seg.distanceFromSourceKm} km</div>
                      <div>Nearest station: {seg.nearestStation}</div>
                    </div>
                  </PopupAny>
                </PolylineAny>
              ))}

              {showStations && route.map((p) => (
                <CircleMarkerAny key={`st-${p.pointOrder}`} center={[p.latitude, p.longitude]} radius={4} pathOptions={{ color: '#cbd5e1', fillOpacity: 0.7 }}>
                  <PopupAny>{p.stationCode} - {p.stationName}<br />Day {p.dayNumber} | {p.scheduledArrival}</PopupAny>
                </CircleMarkerAny>
              ))}

              {currentMarker && (
                <MarkerAny position={currentMarker} icon={trainIcon}>
                  <PopupAny>
                    <div className='text-xs'>
                      <div><b>{profile?.trainNumber} running</b></div>
                      <div>{status ? `${status.lastStation} -> ${status.nextStation}` : '-'}</div>
                      <div>{status?.speedKmph} km/h</div>
                      <div>{status?.delayMinutes} min delay</div>
                    </div>
                  </PopupAny>
                </MarkerAny>
              )}

              {showBubbles && bubbles.map((b, i) => (
                <CircleMarkerAny key={`b-${i}`} center={[b.latitude, b.longitude]} radius={4 + Math.min(9, b.reportCount)} pathOptions={{ color: segmentColor(b.signalStatus), fillOpacity: 0.3 }}>
                  <PopupAny>{b.signalStatus} | {b.averageSignalStrength.toFixed(1)} dBm | {b.reportCount} reports</PopupAny>
                </CircleMarkerAny>
              ))}

              {showTowers && towers.map((t) => (
                <div key={`t-${t.id}`}>
                  <CircleMarkerAny center={[t.latitude, t.longitude]} radius={5} pathOptions={{ color: '#60a5fa' }}>
                    <PopupAny>
                      {t.towerCode}<br />{t.carrier} {t.technology}<br />Range: {t.rangeKm} km
                    </PopupAny>
                  </CircleMarkerAny>
                  {showCoverage && <CircleAny center={[t.latitude, t.longitude]} radius={t.rangeKm * 1000} pathOptions={{ color: '#3b82f6', fillOpacity: 0.06, opacity: 0.4 }} />}
                </div>
              ))}
            </MapContainerAny>
          </section>

          <aside className='card card-pad'>
            <p className='text-xs uppercase tracking-[0.2em] text-cyan-300'>Station Timeline</p>
            <div className='mt-3 max-h-[65vh] space-y-2 overflow-auto pr-1'>
              {route.map((p, idx) => (
                <div key={p.pointOrder} className={`rounded-2xl border px-3 py-2 text-sm ${status && idx === status.currentSegmentIndex + 1 ? 'border-cyan-300/60 bg-cyan-400/15' : 'border-white/10 bg-white/5'}`}>
                  <div className='font-semibold text-slate-100'>{p.stationCode} - {p.stationName}</div>
                  <div className='text-xs text-slate-400'>Day {p.dayNumber} | Arr {p.scheduledArrival} | Dist {p.distanceFromSourceKm} km</div>
                </div>
              ))}
            </div>

            <div className='mt-4 rounded-2xl border border-cyan-300/20 bg-cyan-400/10 p-3 text-sm text-cyan-100'>
              {alerts?.message || 'Route alert data not available yet.'}
            </div>
          </aside>
        </div>
      </section>
    </div>
  );
}

