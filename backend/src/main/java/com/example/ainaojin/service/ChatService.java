package com.example.ainaojin.service;

import com.example.ainaojin.model.ChatRoom;
import com.example.ainaojin.model.ChatRoomSummary;
import com.example.ainaojin.riddle.Riddle;
import com.example.ainaojin.riddle.RiddleBank;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ChatService {

    private final Map<Long, ChatRoom> rooms = new ConcurrentHashMap<>();
    private final RiddleBank bank = new RiddleBank();

    public List<ChatRoomSummary> getChatRoomList() {
        return rooms.values().stream()
                .sorted(Comparator.comparing(ChatRoom::getCreatedAt).reversed())
                .map(r -> new ChatRoomSummary(r.getRoomId(), r.isStarted(), r.isEnded(), r.getCreatedAt()))
                .toList();
    }

    public ChatRoom getHistory(long roomId) {
        return rooms.computeIfAbsent(roomId, ChatRoom::new);
    }

    public String doChat(long roomId, String userPrompt) {
        ChatRoom room = rooms.computeIfAbsent(roomId, ChatRoom::new);

        String prompt = (userPrompt == null ? "" : userPrompt.trim());

        // 结束
        if (room.isEnded()) {
            return "【游戏已结束】本局已结束。如需重新开始，请更换房间号后点击开始。";
        }

        // 开始（按钮或输入“开始”）
        if (!room.isStarted() && (prompt.equals("开始") || prompt.equalsIgnoreCase("start"))) {
            room.setStarted(true);
            Riddle r = bank.randomOne();
            room.setCurrentRiddleId(r.id());
            room.addMessage("user", prompt);
            String host = "主持人：欢迎来到 AI 脑筋急转弯！\n"
                    + "本题： " + r.question() + "\n"
                    + "你可以直接猜答案，或输入“提示”。输入“结束”可结束游戏。";
            room.addMessage("host", host);
            return host;
        }

        // 未开始但用户乱发
        if (!room.isStarted()) {
            return "请先点击【开始】或输入“开始”开始游戏。";
        }

        // 记录用户消息
        room.addMessage("user", prompt);

        // 提示
        if (prompt.equals("提示") || prompt.equalsIgnoreCase("hint")) {
            Riddle r = bank.byId(room.getCurrentRiddleId()).orElse(bank.randomOne());
            String host = "主持人提示：" + r.hint();
            room.addMessage("host", host);
            return host;
        }

        // 主动结束
        if (prompt.equals("结束") || prompt.equalsIgnoreCase("end") || prompt.equalsIgnoreCase("stop")) {
            room.setEnded(true);
            String host = "【游戏已结束】感谢参与！本题答案是：" + bank.byId(room.getCurrentRiddleId()).map(Riddle::answer).orElse("（未知）");
            room.addMessage("host", host);
            return host;
        }

        // 判断是否猜对（简单包含匹配）
        Riddle r = bank.byId(room.getCurrentRiddleId()).orElse(bank.randomOne());
        String ans = r.answer().trim();
        if (!ans.isEmpty() && prompt.replaceAll("\\s+", "").contains(ans)) {
            room.setEnded(true);
            String host = "答对啦！答案就是【" + r.answer() + "】。\n【游戏已结束】欢迎再来一局（换个房间号）。";
            room.addMessage("host", host);
            return host;
        }

        // 默认回应
        String host = "主持人：我听到了～继续猜！你也可以输入“提示”。";
        room.addMessage("host", host);
        return host;
    }
}
