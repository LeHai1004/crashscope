import { Outlet } from 'react-router-dom';
import Sidebar from './Sidebar';
import { useAuthStore } from '../../store/authStore';
import { LogOut } from 'lucide-react';
import LiveErrorFeed from '../errors/LiveErrorFeed';

export default function AppLayout() {
  const { user, logout } = useAuthStore();

  return (
    <div className="min-h-screen bg-[#0F0F0F] text-white flex">
      <Sidebar />
      
      <div className="flex-1 ml-64 flex flex-col min-h-screen relative">
        <header className="h-20 border-b border-[#222] bg-[#151515]/80 backdrop-blur-md sticky top-0 z-10 flex items-center justify-end px-8">
          <div className="flex items-center gap-6">
            <div className="flex items-center gap-3">
              <div className="w-9 h-9 rounded-full bg-[#333] flex items-center justify-center text-sm font-medium border border-[#444]">
                {user?.fullName?.charAt(0).toUpperCase() || 'U'}
              </div>
              <div className="flex flex-col">
                <span className="text-sm font-medium text-white leading-tight">{user?.fullName || 'User'}</span>
                <span className="text-xs text-gray-500 leading-tight">{user?.role || 'Developer'}</span>
              </div>
            </div>
            <button 
              onClick={() => logout()}
              className="p-2 text-gray-400 hover:text-white hover:bg-[#222] rounded-lg transition-colors"
              title="Logout"
            >
              <LogOut className="w-5 h-5" />
            </button>
          </div>
        </header>

        <main className="flex-1 p-8">
          <Outlet />
        </main>
        
        {/* Realtime Toast Notifications for Errors */}
        <LiveErrorFeed />
      </div>
    </div>
  );
}
