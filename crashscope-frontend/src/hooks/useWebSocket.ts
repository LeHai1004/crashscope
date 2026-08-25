import { useEffect, useState } from 'react';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';

export interface WsMessage {
  type: string;
  data: any;
}

export const useWebSocket = (appId: string | null) => {
  const [lastMessage, setLastMessage] = useState<WsMessage | null>(null);
  const [connected, setConnected] = useState(false);

  useEffect(() => {
    if (!appId) return;

    // Use environment variable or default to localhost
    const serverUrl = 'http://localhost:8080/ws';

    const client = new Client({
      webSocketFactory: () => new SockJS(serverUrl),
      reconnectDelay: 5000,
      heartbeatIncoming: 4000,
      heartbeatOutgoing: 4000,
    });

    client.onConnect = () => {
      setConnected(true);
      
      client.subscribe(`/topic/errors/${appId}`, (message) => {
        if (message.body) {
          const parsedMessage = JSON.parse(message.body);
          setLastMessage(parsedMessage);
        }
      });
    };

    client.onStompError = (frame) => {
      console.error('Broker reported error: ' + frame.headers['message']);
      console.error('Additional details: ' + frame.body);
    };
    
    client.onWebSocketClose = () => {
      setConnected(false);
    };

    client.activate();

    return () => {
      client.deactivate();
    };
  }, [appId]);

  return { lastMessage, connected };
};
