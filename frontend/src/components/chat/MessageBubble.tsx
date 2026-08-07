import { Message } from "@/types";
import { useAuth } from "@/contexts/AuthContext";
import clsx from "clsx";

interface MessageBubbleProps {
  message: Message;
}

export default function MessageBubble({ message }: MessageBubbleProps) {
  const { user } = useAuth();
  const isOwn = message.senderId === user?.id;

  const timeString = new Date(message.createdAt).toLocaleTimeString([], {
    hour: "2-digit",
    minute: "2-digit",
  });

  return (
    <div className={clsx("flex w-full mb-4", isOwn ? "justify-end" : "justify-start")}>
      <div
        className={clsx(
          "max-w-[70%] rounded-2xl px-4 py-2 shadow-sm",
          isOwn ? "bg-blue-600 text-white rounded-br-none" : "bg-white text-gray-800 rounded-bl-none border border-gray-100"
        )}
      >
        <p className="text-sm">{message.content}</p>
        <div
          suppressHydrationWarning
          className={clsx(
            "mt-1 text-[10px] text-right",
            isOwn ? "text-blue-100" : "text-gray-400"
          )}
        >
          {timeString}
        </div>
      </div>
    </div>
  );
}
