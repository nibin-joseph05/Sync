import api from "@/lib/axios";
import { Message } from "@/types";

export async function getConversation(otherUserId: string): Promise<Message[]> {
  const response = await api.get(`/messages/${otherUserId}`);
  return response.data;
}

export async function markAsRead(otherUserId: string): Promise<void> {
  await api.patch(`/messages/${otherUserId}/read`);
}
