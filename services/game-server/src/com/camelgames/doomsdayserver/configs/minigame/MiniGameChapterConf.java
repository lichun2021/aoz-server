package com.camelgames.doomsdayserver.configs.minigame;

import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class MiniGameChapterConf extends MessageBase {
    int type;
    int chapterId;
    int sceneId;
    String chapterName;
    int unlock;
    int frontLevel;
    int order;

    public MiniGameChapterConf() {

    }

    public void init(Row row) {
        this.type = row.getCellByName("type").getInt();
        this.chapterId = row.getCellByName("chapterId").getInt();
        this.sceneId = row.getCellByName("sceneId").getInt();
        this.chapterName = row.getCellByName("chapterName").getString();
        this.unlock = ConfUtil.getDataLevel(row.getCellByName("unLock").getInt());
        this.frontLevel = row.getCellByName("frontLevel").getInt();
        this.order = row.getCellByName("order").getInt();
    }

    @MessageField(name = "t")
    public int getType() {
        return type;
    }

    @MessageField(name = "c_i")
    public int getChapterId() {
        return chapterId;
    }

    @MessageField(name = "s_i")
    public int getSceneId() {
        return sceneId;
    }

    @MessageField(name = "u")
    public int getUnlock() {
        return unlock;
    }

    @MessageField(name = "f_l")
    public int getFrontLevel() {
        return frontLevel;
    }

    @MessageField(name = "o")
    public int getOrder() {
        return order;
    }

    @MessageField(name = "c_n")
    public String getChapterName() {
        return chapterName;
    }
}
