import { useState, useEffect } from 'react';
import { Search, Filter, Server } from 'lucide-react';
import api from '../../services/api';
import ErrorCard from '../../components/errors/ErrorCard';
import toast from 'react-hot-toast';

export default function ErrorListPage() {
  const [errors, setErrors] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);
  const [apps, setApps] = useState<any[]>([]);
  const [selectedApp, setSelectedApp] = useState<string>('');

  useEffect(() => {
    fetchApps();
  }, []);

  useEffect(() => {
    if (selectedApp) {
      fetchErrors(selectedApp);
    } else {
      setErrors([]);
      setLoading(false);
    }
  }, [selectedApp]);

  const fetchApps = async () => {
    try {
      const res = await api.get('/apps');
      if (res.data.success && res.data.data.length > 0) {
        setApps(res.data.data);
        setSelectedApp(res.data.data[0].id); // Select first app by default
      }
    } catch (err) {
      toast.error('Failed to load applications');
    }
  };

  const fetchErrors = async (appId: string) => {
    setLoading(true);
    try {
      const res = await api.get(`/apps/${appId}/errors`);
      if (res.data.success) {
        // Assuming pagination format from backend: data.content
        setErrors(res.data.data.content || []);
      }
    } catch (err) {
      toast.error('Failed to load errors');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="max-w-6xl mx-auto h-full flex flex-col">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 mb-8">
        <div>
          <h1 className="text-3xl font-bold mb-2">Error Events</h1>
          <p className="text-gray-400 text-sm">Monitor and resolve application crashes</p>
        </div>

        <div className="flex items-center gap-3 bg-[#1A1A1A] p-1.5 rounded-xl border border-[#2A2A2A]">
          <div className="pl-3 text-gray-500">
            <Server className="w-4 h-4" />
          </div>
          <select 
            className="bg-transparent border-none text-sm font-medium text-white focus:ring-0 py-1.5 pr-8 outline-none cursor-pointer"
            value={selectedApp}
            onChange={(e) => setSelectedApp(e.target.value)}
          >
            {apps.length === 0 && <option value="">No projects found</option>}
            {apps.map(app => (
              <option key={app.id} value={app.id} className="bg-[#1A1A1A] text-white">
                {app.name}
              </option>
            ))}
          </select>
        </div>
      </div>

      <div className="flex items-center gap-4 mb-6">
        <div className="flex-1 relative">
          <Search className="w-5 h-5 text-gray-500 absolute left-3 top-1/2 -translate-y-1/2" />
          <input 
            type="text" 
            placeholder="Search by exception type, message, or URL..." 
            className="w-full bg-[#1A1A1A] border border-[#2A2A2A] rounded-lg pl-10 pr-4 py-2.5 text-sm text-white focus:border-indigo-500 focus:ring-1 focus:ring-indigo-500 outline-none transition-all"
          />
        </div>
        <button className="flex items-center gap-2 px-4 py-2.5 bg-[#1A1A1A] border border-[#2A2A2A] rounded-lg text-sm font-medium text-gray-300 hover:text-white hover:border-[#444] transition-all">
          <Filter className="w-4 h-4" />
          Filters
        </button>
      </div>

      <div className="flex-1 overflow-y-auto min-h-0 pr-2 space-y-4 pb-12">
        {loading ? (
          <div className="text-center py-12 text-gray-400">Loading errors...</div>
        ) : !selectedApp ? (
          <div className="text-center py-12 text-gray-500 bg-[#151515] rounded-xl border border-dashed border-[#333]">
            Please select or create a project first.
          </div>
        ) : errors.length === 0 ? (
          <div className="text-center py-16 text-gray-400 bg-[#151515] rounded-xl border border-dashed border-[#333]">
            <div className="w-16 h-16 bg-green-500/10 text-green-500 rounded-full flex items-center justify-center mx-auto mb-4">
              <svg className="w-8 h-8" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 13l4 4L19 7" />
              </svg>
            </div>
            <h3 className="text-lg font-medium text-white mb-1">No errors found</h3>
            <p className="text-sm">Your application is running smoothly!</p>
          </div>
        ) : (
          errors.map(error => (
            <ErrorCard key={error.id} error={error} onClick={() => console.log('Navigate to detail', error.id)} />
          ))
        )}
      </div>
    </div>
  );
}
