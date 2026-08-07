export interface User {
  id: string;
  username: string;
  email: string;
  unreadMessageCount: number;
}

export interface AuthResponse {
  token: string;
  user: User;
}

export interface Message {
  id: string;
  senderId: string;
  recipientId: string;
  content: string;
  isRead: boolean;
  createdAt: string;
}

export interface SendMessageRequest {
  recipientId: string;
  content: string;
}

export interface TypingStatusRequest {
  recipientId: string;
  typing: boolean;
}
