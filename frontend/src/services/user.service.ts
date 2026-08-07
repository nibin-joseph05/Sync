import api from "@/lib/axios";
import { User } from "@/types/auth";

export async function getAllUsers(): Promise<User[]> {
  const response = await api.get("/users");
  return response.data;
}
