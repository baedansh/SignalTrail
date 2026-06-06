import { Link } from 'react-router-dom';
import { getTokenRole } from '../utils/auth';

export default function AdminPage() {
  const role = getTokenRole();
  if (role !== 'ADMIN') {
    return <section className='card card-pad'><h2 className='text-2xl font-semibold'>Admin Dashboard</h2><p className='mt-2 text-sm text-red-300'>Admin access required. Please login with admin credentials.</p></section>;
  }
  return <section className='card card-pad'><h2 className='text-2xl font-semibold'>Admin Dashboard</h2><p className='mt-2 text-sm text-slate-300'>Manage reports, towers, and route data from the sections below.</p><div className='mt-4 flex flex-wrap gap-2'><Link to='/towers' className='btn btn-primary'>Manage Towers</Link><Link to='/reports' className='btn btn-muted'>Manage Reports</Link></div></section>;
}

