import { Clock, AlertTriangle, AlertCircle, Info, Activity } from 'lucide-react';
import { formatDistanceToNow } from 'date-fns';

interface ErrorCardProps {
  error: any;
  onClick?: () => void;
}

export default function ErrorCard({ error, onClick }: ErrorCardProps) {
  const getLevelIcon = (level: string) => {
    switch (level?.toUpperCase()) {
      case 'CRITICAL': return <AlertTriangle className="w-5 h-5 text-red-500" />;
      case 'ERROR': return <AlertCircle className="w-5 h-5 text-orange-500" />;
      case 'WARN': return <AlertTriangle className="w-5 h-5 text-yellow-500" />;
      default: return <Info className="w-5 h-5 text-blue-500" />;
    }
  };

  const getLevelColor = (level: string) => {
    switch (level?.toUpperCase()) {
      case 'CRITICAL': return 'bg-red-500/10 text-red-500 border-red-500/20';
      case 'ERROR': return 'bg-orange-500/10 text-orange-500 border-orange-500/20';
      case 'WARN': return 'bg-yellow-500/10 text-yellow-500 border-yellow-500/20';
      default: return 'bg-blue-500/10 text-blue-500 border-blue-500/20';
    }
  };

  const exceptionName = error.exceptionType?.split('.').pop() || 'UnknownError';
  const timeAgo = error.createdAt ? formatDistanceToNow(new Date(error.createdAt), { addSuffix: true }) : 'Just now';

  return (
    <div 
      onClick={onClick}
      className="bg-[#1A1A1A] border border-[#2A2A2A] rounded-xl p-5 hover:border-[#444] transition-all cursor-pointer group hover:shadow-lg hover:shadow-black/20"
    >
      <div className="flex items-start justify-between mb-3">
        <div className="flex items-center gap-3">
          <div className={`p-2 rounded-lg border ${getLevelColor(error.level)}`}>
            {getLevelIcon(error.level)}
          </div>
          <div>
            <h3 className="font-semibold text-white text-lg group-hover:text-indigo-400 transition-colors">
              {exceptionName}
            </h3>
            <div className="flex items-center gap-2 text-xs text-gray-500 mt-0.5">
              <Clock className="w-3.5 h-3.5" />
              <span>{timeAgo}</span>
            </div>
          </div>
        </div>
        
        {error.isResolved ? (
          <span className="px-2.5 py-1 rounded-full text-xs font-medium bg-green-500/10 text-green-400 border border-green-500/20">
            Resolved
          </span>
        ) : (
          <span className="px-2.5 py-1 rounded-full text-xs font-medium bg-[#222] text-gray-400 border border-[#333]">
            Unresolved
          </span>
        )}
      </div>

      <div className="mb-4 pl-12">
        <p className="text-sm text-gray-300 line-clamp-2 leading-relaxed">
          {error.message || 'No additional message provided.'}
        </p>
      </div>

      <div className="pt-4 border-t border-[#2A2A2A] flex items-center justify-between pl-12">
        <div className="flex items-center gap-4 text-xs font-mono text-gray-400">
          {error.requestUrl && (
            <div className="flex items-center gap-1.5 bg-[#111] px-2 py-1 rounded-md border border-[#222]">
              <span className={`font-bold ${
                error.requestMethod === 'GET' ? 'text-green-400' : 
                error.requestMethod === 'POST' ? 'text-blue-400' : 
                error.requestMethod === 'DELETE' ? 'text-red-400' : 'text-yellow-400'
              }`}>
                {error.requestMethod || 'REQ'}
              </span>
              <span className="truncate max-w-[200px]">{error.requestUrl}</span>
            </div>
          )}
          
          {error.threadName && (
            <div className="flex items-center gap-1.5 text-gray-500">
              <Activity className="w-3.5 h-3.5" />
              <span>{error.threadName}</span>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
