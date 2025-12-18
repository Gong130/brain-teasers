package com.example.ainaojin.riddle;

import java.util.List;
import java.util.Optional;
import java.util.Random;

public class RiddleBank {
    private static final List<Riddle> RIDDLES = List.of(
            new Riddle("r1", "什么东西越洗越脏？", "水", "想想：它本身用来洗东西。"),
            new Riddle("r2", "什么门永远关不上？", "球门", "和运动有关。"),
            new Riddle("r3", "什么东西打破了才能用？", "鸡蛋", "厨房里常见。"),
            new Riddle("r4", "什么东西有头无脚？", "钉子", "工具箱里有。"),
            new Riddle("r5", "什么东西越热越爱出来？", "汗", "人体反应。")
    );

    private final Random random = new Random();

    public Riddle randomOne() {
        return RIDDLES.get(random.nextInt(RIDDLES.size()));
    }

    public Optional<Riddle> byId(String id) {
        return RIDDLES.stream().filter(r -> r.id().equals(id)).findFirst();
    }
}
