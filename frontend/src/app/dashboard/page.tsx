"use client";

import { useState, useEffect, useCallback, useRef } from "react";
import Sidebar from "@/components/dashboard/Sidebar";
import ChatArea from "@/components/chat/ChatArea";
import ProtectedRoute from "@/components/layout/ProtectedRoute";
import { User } from "@/types/auth";
import { Message, TypingStatusRequest } from "@/types";
import { useWebSocket } from "@/hooks/useWebSocket";
import * as userService from "@/services/user.service";
import * as messageService from "@/services/message.service";
import toast from "react-hot-toast";

export default function DashboardPage() {
  const [selectedUser, setSelectedUser] = useState<User | null>(null);
  const [users, setUsers] = useState<User[]>([]);
  const [usersLoading, setUsersLoading] = useState(true);
  const [messages, setMessages] = useState<Message[]>([]);
  const [messagesLoading, setMessagesLoading] = useState(false);
  const [isTyping, setIsTyping] = useState(false);

  const selectedUserRef = useRef<User | null>(null);
  const usersRef = useRef<User[]>([]);
  const typingTimeoutRef = useRef<NodeJS.Timeout | null>(null);

  useEffect(() => {
    selectedUserRef.current = selectedUser;
  }, [selectedUser]);

  useEffect(() => {
    usersRef.current = users;
  }, [users]);

  useEffect(() => {
    let isMounted = true;
    async function fetchUsers() {
      try {
        const data = await userService.getAllUsers();
        if (isMounted) {
          setUsers(prev => {
            if (JSON.stringify(prev) !== JSON.stringify(data)) {
              return data;
            }
            return prev;
          });
        }
      } catch (err) {
        console.error("Failed to fetch users", err);
      } finally {
        if (isMounted) setUsersLoading(false);
      }
    }

    fetchUsers();

    const intervalId = setInterval(fetchUsers, 3000);

    return () => {
      isMounted = false;
      clearInterval(intervalId);
    };
  }, []);

  useEffect(() => {
    if (!selectedUser) return;
    let isMounted = true;

    async function fetchMessages(showLoading: boolean) {
      if (showLoading && isMounted) setMessagesLoading(true);
      if (showLoading && isMounted) setIsTyping(false);

      try {
        const data = await messageService.getConversation(selectedUser!.id);
        if (isMounted) {
          setMessages(prev => {
            if (prev.length !== data.length ||
              (prev.length > 0 && prev[prev.length - 1].id !== data[data.length - 1].id) ||
              JSON.stringify(prev) !== JSON.stringify(data)) {
              return data;
            }
            return prev;
          });

          if (data.some((m) => !m.isRead && m.senderId === selectedUser!.id)) {
            messageService.markAsRead(selectedUser!.id).catch(console.error);
          }
        }
      } catch (err) {
        console.error("Failed to load messages", err);
      } finally {
        if (showLoading && isMounted) setMessagesLoading(false);
      }
    }

    fetchMessages(true);

    const intervalId = setInterval(() => {
      fetchMessages(false);
    }, 2000);

    return () => {
      isMounted = false;
      clearInterval(intervalId);
    };
  }, [selectedUser?.id]);

  const handleMessageReceived = useCallback((message: Message) => {
    const current = selectedUserRef.current;
    const isActiveConversation =
      current &&
      (message.senderId === current.id || message.recipientId === current.id);

    if (isActiveConversation) {
      setMessages((prev) => [...prev, message]);
      if (message.senderId === current!.id) {
        messageService.markAsRead(current!.id).catch(console.error);
      }
    } else {
      const sender = usersRef.current.find((u) => u.id === message.senderId);
      const senderName = sender?.username ?? "Someone";
      const preview =
        message.content.length > 40
          ? message.content.substring(0, 40) + "…"
          : message.content;

      toast(`New message from ${senderName}: ${preview}`, { duration: 4000 });

      setUsers((prev) =>
        prev.map((u) =>
          u.id === message.senderId
            ? { ...u, unreadMessageCount: u.unreadMessageCount + 1 }
            : u
        )
      );
    }
  }, []);

  const handleTypingReceived = useCallback((status: TypingStatusRequest) => {
    setIsTyping(status.typing);
    if (status.typing) {
      if (typingTimeoutRef.current) clearTimeout(typingTimeoutRef.current);
      typingTimeoutRef.current = setTimeout(() => setIsTyping(false), 3000);
    }
  }, []);

  const { isConnected, sendMessage, sendTypingStatus } = useWebSocket(
    handleMessageReceived,
    handleTypingReceived
  );

  const handleSelectUser = useCallback((user: User) => {
    setSelectedUser(user);
    setIsTyping(false);
    setMessages([]);
    setUsers((prev) =>
      prev.map((u) =>
        u.id === user.id ? { ...u, unreadMessageCount: 0 } : u
      )
    );
  }, []);

  return (
    <ProtectedRoute>
      <div className="flex h-screen overflow-hidden bg-white">
        <Sidebar
          selectedUser={selectedUser}
          onSelectUser={handleSelectUser}
          users={users}
          loading={usersLoading}
        />
        <div className="flex flex-1 flex-col shadow-sm border-l border-gray-200">
          {selectedUser ? (
            <ChatArea
              selectedUser={selectedUser}
              messages={messages}
              loading={messagesLoading}
              isTyping={isTyping}
              isConnected={isConnected}
              sendMessage={sendMessage}
              sendTypingStatus={sendTypingStatus}
            />
          ) : (
            <div className="flex h-full items-center justify-center bg-gray-50 flex-col space-y-4">
              <div className="rounded-full bg-blue-100 p-6">
                <svg
                  className="w-12 h-12 text-blue-600"
                  fill="none"
                  stroke="currentColor"
                  viewBox="0 0 24 24"
                >
                  <path
                    strokeLinecap="round"
                    strokeLinejoin="round"
                    strokeWidth={2}
                    d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z"
                  />
                </svg>
              </div>
              <h2 className="text-2xl font-semibold text-gray-700">
                Welcome to Sync
              </h2>
              <p className="text-gray-500">Select a user to start messaging</p>
            </div>
          )}
        </div>
      </div>
    </ProtectedRoute>
  );
}