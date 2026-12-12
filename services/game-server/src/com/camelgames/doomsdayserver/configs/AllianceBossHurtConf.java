package com.camelgames.doomsdayserver.configs;

import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class AllianceBossHurtConf extends MessageBase {
    int score;
    List<Reward> resource;

    public void init(Row row) {
        score = row.getInt("score");
        resource = Collections.unmodifiableList(ConfUtil.parseRewardStr(row.getString("resources")));
    }

    @MessageField(name = "rs")
    public List<Reward> getResource() {
        return resource;
    }

    @MessageField(name = "s")
    public int getScore() {
        return score;
    }

}
