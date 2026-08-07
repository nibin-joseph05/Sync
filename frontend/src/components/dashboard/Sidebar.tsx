"use client";

import { User } from "@/types/auth";
import { useAuth } from "@/contexts/AuthContext";
import { LogOut, User as UserIcon } from "lucide-react";

interface SidebarProps {
  selectedUser: User | null;
  onSelectUser: (user: User) => void;
  users: User[];
  loading: boolean;
}

export default function Sidebar({
  selectedUser,
  onSelectUser,
  users,
  loading,
}: SidebarProps) {
  const { user: currentUser, logout } = useAuth();

  return (
    <div className="w-80 flex flex-col bg-gray-50 border-r border-gray-200">
      <div className="p-4 border-b border-gray-200 flex items-center justify-between bg-white">
        <div className="flex items-center space-x-3">
          <div className="bg-blue-600 text-white rounded-full p-2">
            <UserIcon size={20} />
          </div>
          <div>
            <h3 className="font-semibold text-gray-800">
              {currentUser?.username}
            </h3>
            <p className="text-xs text-green-500 font-medium">Online</p>
          </div>
        </div>
        <button
          onClick={logout}
          className="p-2 text-gray-500 hover:bg-gray-100 rounded-full transition"
          title="Logout"
        >
          <LogOut size={20} />
        </button>
      </div>

      <div className="flex-1 overflow-y-auto">
        <h2 className="px-4 pt-4 pb-2 text-xs font-semibold text-gray-500 uppercase tracking-wider">
          Conversations
        </h2>

        {loading ? (
          <div className="flex justify-center p-4">
            <div className="h-6 w-6 animate-spin rounded-full border-b-2 border-blue-600"></div>
          </div>
        ) : users.length === 0 ? (
          <p className="px-4 text-sm text-gray-500">No other users found.</p>
        ) : (
          <ul className="space-y-1 p-2">
            {users.map((u) => (
              <li key={u.id}>
                <button
                  onClick={() => onSelectUser(u)}
                  className={`w-full flex items-center px-3 py-3 rounded-lg transition ${
                    selectedUser?.id === u.id
                      ? "bg-blue-50 text-blue-700"
                      : "hover:bg-gray-100 text-gray-700"
                  }`}
                >
                  <div className="h-10 w-10 rounded-full bg-gray-200 flex items-center justify-center text-gray-600 font-semibold mr-3 shrink-0">
                    {u.username.charAt(0).toUpperCase()}
                  </div>
                  <div className="flex-1 text-left">
                    <h4 className="font-medium">{u.username}</h4>
                  </div>
                  {u.unreadMessageCount > 0 && (
                    <span className="bg-blue-600 text-white text-xs font-bold px-2 py-0.5 rounded-full ml-2">
                      {u.unreadMessageCount}
                    </span>
                  )}
                </button>
              </li>
            ))}
          </ul>
        )}
      </div>
    </div>
  );
}
