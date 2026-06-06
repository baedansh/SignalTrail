import { BrowserRouter, Routes, Route } from 'react-router-dom';
import MainLayout from './layouts/MainLayout';
import { useState } from 'react';
import LandingPage from './pages/LandingPage';
import MapPage from './pages/MapPage';
import LoginPage from './pages/LoginPage';
import RegisterPage from './pages/RegisterPage';
import SearchPage from './pages/SearchPage';
import SimulationPage from './pages/SimulationPage';
import ReportPage from './pages/ReportPage';
import AnalyticsPage from './pages/AnalyticsPage';
import AdminPage from './pages/AdminPage';
import TowersPage from './pages/TowersPage';
import ReportsPage from './pages/ReportsPage';

export default function App(){
  const [carrier,setCarrier]=useState<'JIO'|'AIRTEL'|'VI'|'BSNL'>('JIO');
  return <BrowserRouter><Routes><Route path='/' element={<MainLayout/>}><Route index element={<LandingPage carrier={carrier} setCarrier={setCarrier}/>} /><Route path='map' element={<MapPage carrier={carrier} setCarrier={setCarrier}/>} /><Route path='search' element={<SearchPage/>}/><Route path='simulation' element={<SimulationPage carrier={carrier} setCarrier={setCarrier}/>} /><Route path='report' element={<ReportPage carrier={carrier}/>} /><Route path='analytics' element={<AnalyticsPage/>}/><Route path='admin' element={<AdminPage/>}/><Route path='towers' element={<TowersPage carrier={carrier}/>} /><Route path='reports' element={<ReportsPage/>}/><Route path='login' element={<LoginPage/>}/><Route path='register' element={<RegisterPage/>}/></Route></Routes></BrowserRouter>
}
