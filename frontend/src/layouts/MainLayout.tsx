import { NavLink, Outlet } from 'react-router-dom';

const links = [
  ['/', 'Home'],
  ['/map', 'Live Map'],
  ['/search', 'Train Search'],
  ['/simulation', 'Journey Simulator'],
  ['/report', 'Submit Report'],
  ['/analytics', 'Analytics'],
  ['/admin', 'Admin'],
  ['/towers', 'Towers'],
  ['/reports', 'Reports'],
] as const;

export default function MainLayout() {
  return (
    <div className="min-h-screen">
      <header className="sticky top-0 z-30 border-b border-white/10 bg-[#050b16]/70 backdrop-blur-xl">
        <div className="mx-auto flex max-w-[1400px] flex-wrap items-center justify-between gap-3 px-4 py-3 md:px-6">
          <div>
            <p className="text-xs font-semibold uppercase tracking-[0.2em] text-cyan-300">SignalTrail</p>
            <p className="text-sm text-slate-300">Train Running + Network Intelligence</p>
          </div>
          <nav className="flex flex-wrap gap-2">
            {links.map(([to, label]) => (
              <NavLink
                key={to}
                to={to}
                className={({ isActive }) =>
                  `rounded-xl border px-3 py-1.5 text-xs md:text-sm ${
                    isActive
                      ? 'border-cyan-300/70 bg-cyan-400/20 text-cyan-100'
                      : 'border-white/10 bg-white/5 text-slate-300 hover:bg-white/10'
                  }`
                }
              >
                {label}
              </NavLink>
            ))}
          </nav>
        </div>
      </header>
      <main className="mx-auto max-w-[1400px] px-3 py-5 md:px-6">
        <Outlet />
      </main>
    </div>
  );
}
