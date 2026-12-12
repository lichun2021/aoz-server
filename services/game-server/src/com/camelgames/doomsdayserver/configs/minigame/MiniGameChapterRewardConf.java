package com.camelgames.doomsdayserver.configs.minigame;

import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class MiniGameChapterRewardConf extends MessageBase {
    int boxId;
    int chapterId;
    int star;
    List<Reward> rewards = Lists.newArrayList();
    
    public MiniGameChapterRewardConf() {
        
    }

    public void init(Row row) {
        this.boxId = row.getCellByName("boxId").getInt();
        this.chapterId = row.getCellByName("chapterId").getInt();
        this.star = row.getCellByName("star").getInt();
        this.rewards = ConfUtil.parseRewardStr(row.getCellByName("reward").getString(""));
    }
    
    @MessageField(name = "b_i")
    public int getBoxId() {
        return boxId;
    }
    
    @MessageField(name = "c_i")
    public int getChapterId() {
        return chapterId;
    }
    
    @MessageField(name = "s")
    public int getStar() {
        return star;
    }
    
    @MessageField(name = "r")
    public List<Reward> getRewards() {
        return Collections.unmodifiableList(rewards);
    }
}
