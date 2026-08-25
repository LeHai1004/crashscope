import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuthStore } from '../../store/authStore';
import { LogOut, Plus, Activity, Server, Code, Trash2 } from 'lucide-react';
import api from '../../services/api';
import toast from 'react-hot-toast';

interface Application {
  id: string;
  name: string;
  slug: string;
  dsnKey: string;
  platform: string;
  environment: string;
  isActive: boolean;
  createdAt: string;
}

export default function DashboardPage() {
  const { user, logout } = useAuthStore();
  const navigate = useNavigate();
  const [apps, setApps] = useState<Application[]>([]);
  const [loading, setLoading] = useState(true);
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [newAppName, setNewAppName] = useState('');

  useEffect(() => {
    if (!user) {
      navigate('/login');
      return;
    }
    fetchApps();
  }, [user, navigate]);

  const fetchApps = async () => {
    try {
      const res = await api.get('/apps');
      if (res.data.success) {
        setApps(res.data.data);
      }
    } catch (err) {
      toast.error('Failed to load applications');
    } finally {
      setLoading(false);
    }
  };

  const handleCreateApp = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const res = await api.post('/apps', { name: newAppName, platform: 'java', environment: 'production' });
      if (res.data.success) {
        toast.success('Application created successfully');
        setShowCreateModal(false);
        setNewAppName('');
        fetchApps();
      }
    } catch (err) {
      toast.error('Failed to create application');
    }
  };

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  if (loading) {
    return <div className="min-h-screen bg-[#0F0F0F] flex items-center justify-center text-white">Loading...</div>;
  }

  return (
    <div className="min-h-screen bg-[#0F0F0F] text-white font-sans">
      {/* Navbar */}
      <nav className="border-b border-[#222] bg-[#1A1A1A] px-6 py-4 flex items-center justify-between sticky top-0 z-10">
        <div className="flex items-center gap-3">
          <div className="w-8 h-8 rounded-lg bg-indigo-600 flex items-center justify-center">
            <Activity className="w-5 h-5 text-white" />
          </div>
          <span className="text-xl font-bold tracking-tight">CrashScope</span>
        </div>
        <div className="flex items-center gap-6">
          <div className="flex items-center gap-2">
            <div className="w-8 h-8 rounded-full bg-[#333] flex items-center justify-center text-sm font-medium">
              {user?.fullName?.charAt(0).toUpperCase()}
            </div>
            <span className="text-sm text-gray-300">{user?.fullName}</span>
          </div>
          <button onClick={handleLogout} className="text-gray-400 hover:text-white transition-colors flex items-center gap-2 text-sm">
            <LogOut className="w-4 h-4" />
            Logout
          </button>
        </div>
      </nav>

      {/* Main Content */}
      <main className="max-w-7xl mx-auto px-6 py-12">
        <div className="flex items-center justify-between mb-8">
          <div>
            <h1 className="text-3xl font-bold mb-2">Projects</h1>
            <p className="text-gray-400 text-sm">Manage your monitored applications</p>
          </div>
          <button
            onClick={() => setShowCreateModal(true)}
            className="bg-indigo-600 hover:bg-indigo-500 text-white px-4 py-2 rounded-lg font-medium flex items-center gap-2 transition-all shadow-lg shadow-indigo-500/20"
          >
            <Plus className="w-5 h-5" />
            New Project
          </button>
        </div>

        {apps.length === 0 ? (
          <div className="border border-dashed border-[#333] rounded-2xl p-12 flex flex-col items-center justify-center text-center bg-[#151515]">
            <Server className="w-12 h-12 text-gray-600 mb-4" />
            <h3 className="text-lg font-medium text-white mb-2">No projects found</h3>
            <p className="text-gray-400 mb-6 max-w-sm">You haven't created any projects yet. Create your first project to start monitoring errors.</p>
            <button onClick={() => setShowCreateModal(true)} className="bg-[#222] hover:bg-[#333] text-white px-4 py-2 rounded-lg font-medium transition-colors">
              Create Project
            </button>
          </div>
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            {apps.map(app => (
              <div key={app.id} className="bg-[#1A1A1A] border border-[#2A2A2A] rounded-xl p-6 hover:border-indigo-500/50 transition-colors group cursor-pointer relative overflow-hidden">
                <div className="absolute top-0 right-0 w-24 h-24 bg-indigo-500/5 rounded-bl-full -z-10 group-hover:bg-indigo-500/10 transition-colors"></div>
                <div className="flex items-start justify-between mb-4">
                  <div className="flex items-center gap-3">
                    <div className="p-2 bg-[#222] rounded-lg">
                      <Code className="w-5 h-5 text-indigo-400" />
                    </div>
                    <div>
                      <h3 className="font-semibold text-lg text-white group-hover:text-indigo-400 transition-colors">{app.name}</h3>
                      <p className="text-xs text-gray-500">{app.platform} • {app.environment}</p>
                    </div>
                  </div>
                  <div className={`px-2 py-1 rounded text-[10px] font-bold uppercase tracking-wider ${app.isActive ? 'bg-green-500/10 text-green-400' : 'bg-red-500/10 text-red-400'}`}>
                    {app.isActive ? 'Active' : 'Inactive'}
                  </div>
                </div>
                
                <div className="mt-6 pt-4 border-t border-[#2A2A2A]">
                  <p className="text-xs font-mono text-gray-400 truncate bg-[#111] p-2 rounded">
                    DSN: {app.dsnKey}
                  </p>
                </div>
              </div>
            ))}
          </div>
        )}
      </main>

      {/* Create App Modal */}
      {showCreateModal && (
        <div className="fixed inset-0 bg-black/60 backdrop-blur-sm flex items-center justify-center z-50 px-4">
          <div className="bg-[#1A1A1A] border border-[#333] rounded-2xl w-full max-w-md overflow-hidden shadow-2xl">
            <div className="p-6 border-b border-[#333]">
              <h2 className="text-xl font-bold">Create New Project</h2>
              <p className="text-sm text-gray-400 mt-1">Set up a new application to monitor</p>
            </div>
            <form onSubmit={handleCreateApp} className="p-6">
              <div className="space-y-4">
                <div>
                  <label className="block text-sm font-medium text-gray-300 mb-2">Project Name</label>
                  <input
                    type="text"
                    value={newAppName}
                    onChange={(e) => setNewAppName(e.target.value)}
                    placeholder="e.g. Production API"
                    className="w-full bg-[#222] border border-[#333] rounded-lg px-4 py-2.5 text-white placeholder-gray-500 focus:outline-none focus:border-indigo-500 focus:ring-1 focus:ring-indigo-500"
                    required
                  />
                </div>
              </div>
              <div className="mt-8 flex gap-3 justify-end">
                <button
                  type="button"
                  onClick={() => setShowCreateModal(false)}
                  className="px-4 py-2 text-sm font-medium text-gray-300 hover:text-white transition-colors"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 bg-indigo-600 hover:bg-indigo-500 text-white text-sm font-medium rounded-lg transition-colors"
                >
                  Create Project
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
