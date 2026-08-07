import { useEffect, useRef, useState, useCallback } from "react";
import { Client } from "@stomp/stompjs";
import SockJS from "sockjs-client";
import { Message, SendMessageRequest, TypingStatusRequest } from "@/types";
import { useAuth } from "@/contexts/AuthContext";

export function useWebSocket(
  onMessageReceived: (message: Message) => void,
  onTypingReceived: (typingStatus: TypingStatusRequest) => void
) {
  const { user } = useAuth();
  const stompClient = useRef<Client | null>(null);
  const [isConnected, setIsConnected] = useState(false);

  useEffect(() => {
    if (!user) return;

    const token = localStorage.getItem("token");
    if (!token) return;

    const wsUrl = process.env.NEXT_PUBLIC_WS_URL || "http://localhost:8080/ws";

    const client = new Client({
      webSocketFactory: () => new SockJS(wsUrl),
      connectHeaders: {
        Authorization: `Bearer ${token}`,
      },
      debug: function (str) {
        // console.log(str);
      },
      reconnectDelay: 5000,
      heartbeatIncoming: 4000,
      heartbeatOutgoing: 4000,
    });

    client.onConnect = (frame) => {
      setIsConnected(true);

      client.subscribe("/user/queue/messages", (message) => {
        const receivedMessage: Message = JSON.parse(message.body);
        onMessageReceived(receivedMessage);
      });

      client.subscribe("/user/queue/typing", (message) => {
        const typingStatus: TypingStatusRequest = JSON.parse(message.body);
        onTypingReceived(typingStatus);
      });
    };

    client.onStompError = (frame) => {
      console.error("Broker reported error: " + frame.headers["message"]);
      console.error("Additional details: " + frame.body);
    };

    client.activate();
    stompClient.current = client;

    return () => {
      if (stompClient.current) {
        stompClient.current.deactivate();
      }
    };
  }, [user, onMessageReceived, onTypingReceived]);

  const sendMessage = useCallback((recipientId: string, content: string) => {
    if (stompClient.current && stompClient.current.connected) {
      const request: SendMessageRequest = {
        recipientId,
        content,
      };
      stompClient.current.publish({
        destination: "/app/chat.send",
        body: JSON.stringify(request),
      });
    }
  }, []);

  const sendTypingStatus = useCallback((recipientId: string, typing: boolean) => {
    if (stompClient.current && stompClient.current.connected) {
      const request: TypingStatusRequest = {
        recipientId,
        typing,
      };
      stompClient.current.publish({
        destination: "/app/chat.typing",
        body: JSON.stringify(request),
      });
    }
  }, []);

  return { isConnected, sendMessage, sendTypingStatus };
}
