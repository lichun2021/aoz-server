package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

import java.util.List;

public class FighterSkinConf extends MessageBase {

    int gid;
    int type;
    List<FighterSkinLevelConf> skinLevelConfs = Lists.newArrayList();

    public static class FighterSkinLevelConf extends MessageBase {
        int starLevel;
        int itemGid;
        int itemNum;
        List<Integer> attributeEffect;
        List<Integer> starEffect;
        String text;
        int power;
        int skinShow;

        public FighterSkinLevelConf() {

        }

        public FighterSkinLevelConf(Row row) {
            this.starLevel = row.getInt("starLv");
            this.itemGid = row.getInt("itemGid");
            this.itemNum = row.getInt("itemNum");
            this.attributeEffect = GameUtility.convertStringToList(row.getString("attributeEffect"), Integer.class);
            this.starEffect = GameUtility.convertStringToList(row.getString("starEffect"), Integer.class);
            this.text = row.getString("text");
            this.power = row.getInt("power");
            this.skinShow = row.getCellByName("skinShow").getInt(0);
        }

        @MessageField(name = "s_l")
        public int getStarLevel() {
            return starLevel;
        }

        @MessageField(name = "i_g")
        public int getItemGid() {
            return itemGid;
        }

        @MessageField(name = "i_n")
        public int getItemNum() {
            return itemNum;
        }

        @MessageField(name = "at_e")
        public List<Integer> getAttributeEffect() {
            return attributeEffect;
        }

        @MessageField(name = "s_e")
        public List<Integer> getStarEffect() {
            return starEffect;
        }

        @MessageField(name = "te")
        public String getText() {
            return text;
        }

        @MessageField(name = "po")
        public int getPower() {
            return power;
        }

        @MessageField(name = "s_s")
        public int getSkinShow() {
            return skinShow;
        }
    }

    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        type = row.getCellByName("type").getInt();
    }

    public void addSkinLevelConf(Row row) {
        FighterSkinLevelConf conf = new FighterSkinLevelConf(row);
        skinLevelConfs.add(conf);
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "ty")
    public int getType() {
        return type;
    }

    @MessageField(name = "lv_conf")
    public List<FighterSkinLevelConf> getSkinLevelConfs() {
        return skinLevelConfs;
    }
}
