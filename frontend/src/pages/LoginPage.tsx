import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { api } from '../api/client';

export default function LoginPage() {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  return <section className='card card-pad max-w-md'><h2 className='text-xl font-semibold'>Login</h2><form className='mt-4 space-y-3' onSubmit={async e=>{e.preventDefault(); setLoading(true); setError(null); try{ const r=await api.post('/auth/login',{email,password}); localStorage.setItem('token',r.data.token); navigate('/map'); } catch{ setError('Invalid credentials'); } finally {setLoading(false);} }}><input className='input' placeholder='Email' value={email} onChange={e=>setEmail(e.target.value)}/><input type='password' className='input' placeholder='Password' value={password} onChange={e=>setPassword(e.target.value)}/><button className='btn btn-primary w-full'>{loading?'Signing in...':'Login'}</button>{error&&<p className='text-sm text-red-300'>{error}</p>}</form></section>;
}

