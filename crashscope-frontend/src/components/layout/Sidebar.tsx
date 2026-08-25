import { NavLink, useLocation } from 'react-router-dom';
import { LayoutDashboard, AlertCircle, Server, Settings, Activity } from 'lucide-react';

export default function Sidebar() {
  const location = useLocation();

  const links = [
    { to: '/dashboard', label: 'Dashboard', icon: LayoutDashboard },
    { to: '/errors', label: 'Errors', icon: AlertCircle },
    { to: '/projects', label: 'Projects', icon: Server },
    { to: '/settings', label: 'Settings', icon: Settings },
  ];

  return (
    <aside className="w-64 bg-[#151515] border-r border-[#222] min-h-screen fixed left-0 top-0 flex flex-col z-20">
      <div className="p-6 flex items-center gap-3 border-b border-[#222]">
        <div className="w-8 h-8 rounded-lg bg-indigo-600 flex items-center justify-center shadow-lg shadow-indigo-500/20">
          <Activity className="w-5 h-5 text-white" />
        </div>
        <span className="text-xl font-bold tracking-tight text-white">CrashScope</span>
      </div>

      <nav className="flex-1 py-6 px-4 space-y-2">
        {links.map((link) => {
          const Icon = link.icon;
          const isActive = location.pathname.startsWith(link.to);
          return (
            <NavLink
              key={link.to}
              to={link.to}
              className={`flex items-center gap-3 px-4 py-3 rounded-xl transition-all font-medium ${
                isActive
                  ? 'bg-indigo-500/10 text-indigo-400'
                  : 'text-gray-400 hover:bg-[#222] hover:text-white'
              }`}
            >
              <Icon className="w-5 h-5" />
              {link.label}
            </NavLink>
          );
        })}
      </nav>

      <div className="p-6 border-t border-[#222]">
        <div className="bg-[#1A1A1A] p-4 rounded-xl border border-[#2A2A2A]">
          <p className="text-xs text-gray-400 mb-1">Server Status</p>
          <div className="flex items-center gap-2">
            <span className="w-2 h-2 rounded-full bg-green-500 animate-pulse"></span>
            <span className="text-sm font-medium text-white">Connected</span>
          </div>
        </div>
      </div>
    </aside>
  );
}
