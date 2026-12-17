import { Link } from 'react-router-dom';

export default function LandingPage({ carrier, setCarrier }: { carrier: string; setCarrier: (v: 'JIO' | 'AIRTEL' | 'VI' | 'BSNL') => void }) {
  return (
    <div className="space-y-6">
      <section className="card card-pad card-strong">
        <p className="text-xs uppercase tracking-[0.2em] text-cyan-300">Network-Aware Train Tracking</p>
        <h1 className="mt-2 text-3xl font-bold md:text-5xl">Track your train. Know when your network dies.</h1>
        <p className="mt-3 max-w-3xl text-slate-300">
          SignalTrail combines train running status with carrier-specific network intelligence, so you can anticipate dead zones before they happen.
        </p>

        <div className="mt-5 flex flex-wrap gap-3">
          <Link className="btn btn-primary" to="/map">Open Live Dashboard</Link>
          <Link className="btn btn-muted" to="/search">Search Trains</Link>
        </div>

        <div className="mt-6 flex flex-wrap items-center gap-2">
          {(['JIO', 'AIRTEL', 'VI', 'BSNL'] as const).map((c) => (
            <button
              key={c}
              className={`rounded-2xl border px-4 py-2 text-sm ${carrier === c ? 'border-cyan-300 bg-cyan-400/20 text-cyan-100' : 'border-white/10 bg-white/5 text-slate-300'}`}
              onClick={() => setCarrier(c)}
            >
              {c}
            </button>
          ))}
          <span className="badge bg-cyan-500/15 text-cyan-200">Selected carrier: {carrier}</span>
        </div>
      </section>
    </div>
  );
}
