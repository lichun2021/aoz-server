package com.camelgames.doomsdayserver.configs.minigame;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class MiniGameConf extends MessageBase {
    private String md5;
    private Map<Integer, MiniGameChapterConf> miniGameChapterConfMap = Maps.newHashMap();
    private Map<Integer, MiniGameLevelConf> miniGameLevelConfMap = Maps.newHashMap();
    private Map<Integer, MiniGameChapterRewardConf> miniGameChapterRewardConfMap = Maps.newHashMap();

    public MiniGameConf() {

    }

    public void init(String md5, Map<Integer, MiniGameChapterConf> miniGameChapterConfMap, Map<Integer, MiniGameLevelConf> miniGameLevelConfMap,
            Map<Integer, MiniGameChapterRewardConf> miniGameChapterRewardConfMap) {
        this.md5 = md5;
        this.miniGameChapterConfMap = miniGameChapterConfMap;
        this.miniGameLevelConfMap = miniGameLevelConfMap;
        this.miniGameChapterRewardConfMap = miniGameChapterRewardConfMap;
    }

    @MessageField(name = "chapter")
    public List<MiniGameChapterConf> getChapterConfList() {
        List<MiniGameChapterConf> list = Lists.newArrayList(this.miniGameChapterConfMap.values());
        Collections.sort(list, new Comparator<MiniGameChapterConf>() {
            @Override
            public int compare(MiniGameChapterConf o1, MiniGameChapterConf o2) {
                return Integer.compare(o1.getChapterId(), o2.getChapterId());
            }
        });
        return list;
    }

    @MessageField(name = "level")
    public List<MiniGameLevelConf> getLevelConfList() {
        List<MiniGameLevelConf> list = Lists.newArrayList(this.miniGameLevelConfMap.values());
        Collections.sort(list, new Comparator<MiniGameLevelConf>() {
            @Override
            public int compare(MiniGameLevelConf o1, MiniGameLevelConf o2) {
                return Integer.compare(o1.getLevelId(), o2.getLevelId());
            }
        });
        return list;
    }

    @MessageField(name = "reward")
    public List<MiniGameChapterRewardConf> getRewardConfList() {
        List<MiniGameChapterRewardConf> list = Lists.newArrayList(this.miniGameChapterRewardConfMap.values());
        Collections.sort(list, new Comparator<MiniGameChapterRewardConf>() {
            @Override
            public int compare(MiniGameChapterRewardConf o1, MiniGameChapterRewardConf o2) {
                return Integer.compare(o1.getBoxId(), o2.getBoxId());
            }
        });
        return list;
    }

    public String getMd5() {
        return md5;
    }

    public void setMd5(String md5) {
        this.md5 = md5;
    }

    public MiniGameChapterRewardConf getMiniGameChapterRewardConf(int boxId) {
        return this.miniGameChapterRewardConfMap.get(boxId);
    }

    public MiniGameLevelConf getChapterConf(int levelId) {
        return miniGameLevelConfMap.get(levelId);
    }
}
