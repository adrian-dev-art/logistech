import React, { useState, useEffect } from 'react';
import { Search, Bell, UserCircle, AlertTriangle, BrainCircuit } from 'lucide-react';
import { Routes, Route, Navigate, useLocation } from 'react-router-dom';

// Import Components
import Sidebar from './components/Sidebar';
import DashboardView from './components/DashboardView';
import ShipmentListView from './components/ShipmentListView';
import FleetGridView from './components/FleetGridView';
import CustomerListView from './components/CustomerListView';
import UserListView from './components/UserListView';
import LocationListView from './components/LocationListView';
import LoginView from './components/LoginView';
import SettingsView from './components/SettingsView';

const API_BASE_URL = 'http://localhost:8080/api';

// --- KOMPONEN UTAMA APLIKASI (WRAPPER AUTH) ---
export default function App() {
  const [user, setUser] = useState(() => {
    const savedUser = localStorage.getItem('logistic_user');
    return savedUser ? JSON.parse(savedUser) : null;
  });

  const handleLogin = (userData) => {
    setUser(userData);
    localStorage.setItem('logistic_user', JSON.stringify(userData));
  };

  const handleUpdateSession = (updatedUser) => {
    const safeUser = { ...user, ...updatedUser };
    setUser(safeUser);
    localStorage.setItem('logistic_user', JSON.stringify(safeUser));
  };

  const handleLogout = () => {
    setUser(null);
    localStorage.removeItem('logistic_user');
  };

  return (
    <Routes>
      <Route
        path="/login"
        element={!user ? <LoginView onLogin={handleLogin} /> : <Navigate to="/dashboard" />}
      />
      <Route
        path="/*"
        element={user ? <MainLayout user={user} onLogout={handleLogout} onUpdateSession={handleUpdateSession} /> : <Navigate to="/login" />}
      />
    </Routes>
  );
}

// --- TATA LETAK UTAMA & LOGIKA BISNIS ---
function MainLayout({ user, onLogout, onUpdateSession }) {
  const [searchQuery, setSearchQuery] = useState('');
  const [statusFilter, setStatusFilter] = useState('ALL'); // State Filter Status

  // State Data
  const [shipments, setShipments] = useState([]);
  const [vehicles, setVehicles] = useState([]);
  const [customers, setCustomers] = useState([]);
  const [appUsers, setAppUsers] = useState([]);
  const [locations, setLocations] = useState([]);
  const [error, setError] = useState(null);

  const location = useLocation();

  // --- 1. DEFINISI FUNGSI FETCH ---
  const fetchShipments = async () => { try { const res = await fetch(`${API_BASE_URL}/shipments`); if(res.ok) setShipments(await res.json()); } catch(e) { setError("Gagal terhubung ke Backend"); } };
  const fetchVehicles = async () => { try { const res = await fetch(`${API_BASE_URL}/fleet`); if(res.ok) setVehicles(await res.json()); } catch(e) {} };
  const fetchCustomers = async () => { try { const res = await fetch(`${API_BASE_URL}/customers`); if(res.ok) setCustomers(await res.json()); } catch(e) {} };
  const fetchAppUsers = async () => { try { const res = await fetch(`${API_BASE_URL}/users`); if(res.ok) setAppUsers(await res.json()); } catch(e) {} };
  const fetchLocations = async () => { try { const res = await fetch(`${API_BASE_URL}/locations`); if(res.ok) setLocations(await res.json()); } catch(e) {} };

  // --- 2. INITIAL LOAD ---
  useEffect(() => {
    fetchShipments();
    fetchVehicles();
    fetchCustomers();

    // Load data sensitif hanya jika role mengizinkan
    if (hasAccess(['ADMIN'])) fetchAppUsers();
    if (hasAccess(['ADMIN', 'MANAGER'])) fetchLocations();
  }, []);

  // --- HELPER RBAC & API ---
  const hasAccess = (allowedRoles) => allowedRoles.includes(user.role);

  const apiCall = async (url, method, body) => {
    try {
      const response = await fetch(url, {
        method,
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify(body)
      });

      if (!response.ok) {
        const errorText = await response.text();
        throw new Error(`[Status ${response.status}] ${errorText.substring(0, 100)}...`);
      }
      return true;
    } catch (e) {
      alert(`Operasi Gagal: ${e.message}`);
      return false;
    }
  };

  // --- HANDLERS (CRUD) ---

  // 1. PENGIRIMAN (Shipments)
  const handleCreateShipment = async (data) => {
    const payload = {
        ...data,
        id: `TRK-${Math.floor(10000 + Math.random() * 90000)}`,
        customer: { name: data.customer },
        fleet: data.fleetId ? { id: data.fleetId } : null, // Kirim ID Armada
        status: 'Pending'
    };

    // PENTING: Setelah buat shipment, refresh juga vehicles karena status armada mungkin berubah jadi 'On Route'
    if (await apiCall(`${API_BASE_URL}/shipments`, 'POST', payload)) {
        fetchShipments();
        fetchVehicles();
    }
  };

  const handleDeleteShipment = async (id) => {
    if(window.confirm("Hapus pengiriman ini?")) {
        await fetch(`${API_BASE_URL}/shipments/${id}`, { method: 'DELETE' });
        setShipments(shipments.filter(s=>s.id!==id));
        fetchVehicles(); // Refresh armada (mungkin jadi Available kembali)
    }
  };

  const handleStatusChange = async (id, status) => {
    try {
        await fetch(`${API_BASE_URL}/shipments/${id}/status`, {
            method: 'PUT',
            headers: {'Content-Type': 'text/plain'},
            body: status
        });
        fetchShipments();
        fetchVehicles(); // Refresh armada saat status kiriman berubah
    } catch(e) {
        alert("Gagal update status: Cek koneksi server.");
    }
  };

  // 2. ARMADA (Fleet)
  const handleCreateVehicle = async (data) => { if(await apiCall(`${API_BASE_URL}/fleet`, 'POST', data)) fetchVehicles(); };
  const handleUpdateVehicle = async (id, data) => { if(await apiCall(`${API_BASE_URL}/fleet/${id}`, 'PUT', data)) fetchVehicles(); };
  const handleDeleteVehicle = async (id) => { if(window.confirm("Hapus armada ini?")) { await fetch(`${API_BASE_URL}/fleet/${id}`, { method: 'DELETE' }); setVehicles(vehicles.filter(v=>v.id!==id)); }};

  // 3. PELANGGAN (Customers)
  const handleCreateCustomer = async (data) => { if(await apiCall(`${API_BASE_URL}/customers`, 'POST', data)) fetchCustomers(); };
  const handleUpdateCustomer = async (id, data) => { if(await apiCall(`${API_BASE_URL}/customers/${id}`, 'PUT', data)) fetchCustomers(); };
  const handleDeleteCustomer = async (id) => { if(window.confirm("Hapus pelanggan ini?")) { await fetch(`${API_BASE_URL}/customers/${id}`, { method: 'DELETE' }); setCustomers(customers.filter(c=>c.id!==id)); }};

  // 4. PENGGUNA (Users)
  const handleCreateUser = async (data) => { if(await apiCall(`${API_BASE_URL}/users`, 'POST', data)) fetchAppUsers(); };
  const handleUpdateUser = async (id, data) => { if(await apiCall(`${API_BASE_URL}/users/${id}`, 'PUT', data)) fetchAppUsers(); };
  const handleDeleteUser = async (id) => { if(window.confirm("Hapus pengguna sistem ini?")) { await fetch(`${API_BASE_URL}/users/${id}`, { method: 'DELETE' }); setAppUsers(appUsers.filter(u=>u.id!==id)); }};

  // 5. LOKASI (Locations)
  const handleCreateLocation = async (data) => { if(await apiCall(`${API_BASE_URL}/locations`, 'POST', data)) fetchLocations(); };
  const handleDeleteLocation = async (id) => { if(window.confirm("Hapus lokasi ini?")) { await fetch(`${API_BASE_URL}/locations/${id}`, { method: 'DELETE' }); setLocations(locations.filter(l=>l.id!==id)); }};

  // --- LOGIKA FILTER & JUDUL ---
  const filteredShipments = shipments.filter(s => {
    const matchesSearch = (s.id?.toLowerCase() || '').includes(searchQuery.toLowerCase()) ||
                          (s.customer?.name?.toLowerCase() || '').includes(searchQuery.toLowerCase());

    const matchesStatus = statusFilter === 'ALL' ||
                          (statusFilter === 'ACTIVE' && (s.status === 'Pending' || s.status === 'In Transit')) ||
                          s.status === statusFilter;

    return matchesSearch && matchesStatus;
  });

  const getPageTitle = (path) => {
    if (path.includes('/dashboard')) return 'Ringkasan Dashboard';
    if (path.includes('/shipments')) return 'Manajemen Pengiriman';
    if (path.includes('/fleet')) return 'Status Armada';
    if (path.includes('/customers')) return 'Manajemen Pelanggan';
    if (path.includes('/users')) return 'Manajemen Pengguna';
    if (path.includes('/locations')) return 'Manajemen Lokasi';
    if (path.includes('/settings')) return 'Pengaturan Akun';
    if (path.includes('/analytics')) return 'Analisis AI';
    return 'Dashboard';
  };

  return (
    <div className="flex min-h-screen bg-slate-50 font-sans text-slate-900">
      <Sidebar user={user} onLogout={onLogout} />

      <div className="flex-1 md:ml-64 transition-all">
        {/* Header */}
        <header className="bg-white h-16 border-b border-slate-200 sticky top-0 z-20 px-6 flex items-center justify-between shadow-sm">
          <div className="flex items-center gap-4 bg-slate-100 rounded-lg px-3 py-2 w-96">
             <Search className="w-5 h-5 text-slate-400" />
             <input type="text" placeholder="Pencarian..." className="bg-transparent border-none focus:outline-none text-sm w-full text-slate-700" value={searchQuery} onChange={(e) => setSearchQuery(e.target.value)} />
          </div>
          <div className="flex items-center gap-4">
             <button className="relative p-2 text-slate-400 hover:text-slate-600"><Bell className="w-6 h-6" /><span className="absolute top-2 right-2 w-2 h-2 bg-red-500 rounded-full border border-white"></span></button>
             <div className="h-8 w-px bg-slate-200 mx-1"></div>
             <div className="flex items-center gap-3"><div className="text-right hidden md:block"><p className="text-sm font-medium text-slate-900">{user.fullName}</p><p className="text-xs text-slate-500">{user.role}</p></div><UserCircle className="w-9 h-9 text-slate-300" /></div>
          </div>
        </header>

        <main className="p-6">
          <div className="mb-6">
            <h2 className="text-2xl font-bold text-slate-900 capitalize">{getPageTitle(location.pathname)}</h2>
            {error && <div className="text-red-500 text-sm mt-1 font-medium flex items-center gap-2"><AlertTriangle size={14}/> {error}</div>}
          </div>

          <Routes>
            <Route path="/" element={<Navigate to="/dashboard" />} />

            <Route path="/dashboard" element={<DashboardView
              shipments={shipments}
              vehicles={vehicles}
              locations={locations} // Data Lokasi dikirim ke Dashboard untuk Peta
            />} />

            <Route path="/shipments" element={
              hasAccess(['ADMIN', 'MANAGER', 'STAFF'])
              ? <ShipmentListView
                  shipments={filteredShipments}
                  customers={customers}
                  locations={locations}
                  vehicles={vehicles}
                  onDelete={handleDeleteShipment}
                  onStatusChange={handleStatusChange}
                  onCreate={handleCreateShipment}
                  statusFilter={statusFilter}
                  onStatusFilterChange={setStatusFilter}
                />
              : <Navigate to="/dashboard" />
            } />

            <Route path="/fleet" element={
              hasAccess(['ADMIN', 'MANAGER', 'DRIVER'])
              ? <FleetGridView vehicles={vehicles} onCreate={handleCreateVehicle} onUpdate={handleUpdateVehicle} onDelete={handleDeleteVehicle} />
              : <Navigate to="/dashboard" />
            } />

            <Route path="/customers" element={
              hasAccess(['ADMIN', 'MANAGER', 'STAFF'])
              ? <CustomerListView customers={customers} onCreate={handleCreateCustomer} onUpdate={handleUpdateCustomer} onDelete={handleDeleteCustomer} />
              : <Navigate to="/dashboard" />
            } />

            <Route path="/users" element={
              hasAccess(['ADMIN'])
              ? <UserListView users={appUsers} onCreate={handleCreateUser} onUpdate={handleUpdateUser} onDelete={handleDeleteUser} />
              : <Navigate to="/dashboard" />
            } />

            <Route path="/locations" element={
              hasAccess(['ADMIN', 'MANAGER'])
              ? <LocationListView locations={locations} onCreate={handleCreateLocation} onDelete={handleDeleteLocation} />
              : <Navigate to="/dashboard" />
            } />

            <Route path="/settings" element={<SettingsView user={user} onUpdateSession={onUpdateSession} />} />

            <Route path="/analytics" element={
              hasAccess(['ADMIN', 'MANAGER'])
              ? <div className="bg-white p-12 rounded-xl border border-slate-200 text-center">
                  <BrainCircuit className="w-16 h-16 text-purple-200 mx-auto mb-4" />
                  <h3 className="text-lg font-medium text-slate-900">Modul Analisis AI</h3>
                  <p className="text-slate-500">Hubungkan Kunci API Gemini untuk mengaktifkan saran optimasi rute.</p>
                </div>
              : <Navigate to="/dashboard" />
            } />

            <Route path="*" element={<Navigate to="/dashboard" />} />
          </Routes>
        </main>
      </div>
    </div>
  );
}