import { useEffect } from 'react';
import toast from 'react-hot-toast';
import { AlertTriangle, Clock, X } from 'lucide-react';
import { useWebSocket } from '../../hooks/useWebSocket';

export default function LiveErrorFeed() {
  // In a real app, you would pass the actively selected Project ID here
  // We'll leave it null initially until we have a real ID from the API
  const { lastMessage } = useWebSocket(null); 

  useEffect(() => {
    if (lastMessage && lastMessage.type === 'NEW_ERROR') {
      const error = lastMessage.data;
      
      toast.custom((t) => (
        <div
          className={`${
            t.visible ? 'animate-enter' : 'animate-leave'
          } max-w-md w-full bg-[#1A1A1A] shadow-2xl rounded-xl pointer-events-auto flex ring-1 ring-red-500/30 border border-[#2A2A2A] overflow-hidden`}
        >
          <div className="flex-1 w-0 p-4">
            <div className="flex items-start">
              <div className="flex-shrink-0 pt-0.5">
                <div className="w-10 h-10 rounded-full bg-red-500/10 flex items-center justify-center">
                  <AlertTriangle className="h-5 w-5 text-red-500" />
                </div>
              </div>
              <div className="ml-3 flex-1">
                <p className="text-sm font-semibold text-white truncate group-hover:text-red-400 transition-colors">
                  {error.exceptionType.split('.').pop()}
                </p>
                <p className="mt-1 text-xs text-gray-400 truncate max-w-[250px]">
                  {error.message || 'No message provided'}
                </p>
                <div className="mt-2 flex items-center gap-1 text-[10px] text-gray-500">
                  <Clock className="w-3 h-3" />
                  <span>Just now</span>
                  <span className="mx-1">•</span>
                  <span className="font-mono bg-[#222] px-1 rounded">{error.requestUrl || 'Background'}</span>
                </div>
              </div>
            </div>
          </div>
          <div className="flex border-l border-[#2A2A2A]">
            <button
              onClick={() => toast.dismiss(t.id)}
              className="w-full border border-transparent rounded-none rounded-r-xl p-4 flex items-center justify-center text-sm font-medium text-gray-400 hover:text-white hover:bg-[#222] focus:outline-none transition-colors"
            >
              <X className="w-4 h-4" />
            </button>
          </div>
        </div>
      ), { duration: 5000, position: 'bottom-right' });
    }
  }, [lastMessage]);

  return null; // This component just renders toasts, no actual DOM elements
}
