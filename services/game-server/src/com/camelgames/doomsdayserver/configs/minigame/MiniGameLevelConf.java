package com.camelgames.doomsdayserver.configs.minigame;

import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class MiniGameLevelConf extends MessageBase {
    int type;
    int chapterId;
    int levelId;
    int frontLevel;
    List<Integer> position = Lists.newArrayList();
    int miniLevel;
    String levelName;
    String levelIcon;
    String banner;
    int unlock;
    List<Reward> rewards = Lists.newArrayList();

    public MiniGameLevelConf() {

    }

    public void init(Row row) {
        this.type = row.getCellByName("type").getInt();
        this.chapterId = row.getCellByName("chapterId").getInt();
        this.levelId = row.getCellByName("levelId").getInt();
        this.frontLevel = row.getCellByName("frontLevel").getInt();
        this.position = GameUtility.convertStringToList(row.getCellByName("position").getString(""), Integer.class);
        this.miniLevel = row.getCellByName("miniLevel").getInt();
        this.levelName = row.getCellByName("levelName").getString();
        this.levelIcon = row.getCellByName("levelIcon").getString();
        this.banner = row.getCellByName("banner").getString();
        this.unlock = ConfUtil.getDataLevel(row.getCellByName("unlock").getInt());
        this.rewards = ConfUtil.parseRewardStr(row.getCellByName("reward").getString(""));
    }

    @MessageField(name = "t")
    public int getType() {
        return type;
    }

    @MessageField(name = "c_i")
    public int getChapterId() {
        return chapterId;
    }

    @MessageField(name = "l_i")
    public int getLevelId() {
        return levelId;
    }

    @MessageField(name = "p")
    public List<Integer> getPosition() {
        return position;
    }

    @MessageField(name = "l_icon")
    public String getLevelIcon() {
        return levelIcon;
    }

    @MessageField(name = "b")
    public String getBanner() {
        return banner;
    }

    @MessageField(name = "u")
    public int getUnlock() {
        return unlock;
    }

    @MessageField(name = "r")
    public List<Reward> getRewards() {
        return Collections.unmodifiableList(rewards);
    }

    @MessageField(name = "f_level")
    public int getFrontLevel() {
        return frontLevel;
    }

    @MessageField(name = "mini_l")
    public int getMiniLevel() {
        return miniLevel;
    }

    @MessageField(name = "l_name")
    public String getLevelName() {
        return levelName;
    }
}
