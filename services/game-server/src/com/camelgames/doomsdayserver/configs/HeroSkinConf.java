package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;

public class HeroSkinConf extends MessageBase {
    private int gid;
    private int heroGid;
    private int itemGid;
    private List<HeroSkinRankConf> heroSkinRankConfs = Lists.newArrayList();

    public static class HeroSkinRankConf extends MessageBase {
        private int gid;
        private int rank;
        private int itemNum;
        private int power;
        private Map<Integer, Integer> attributeEffect = Maps.newHashMap();
        private Map<Integer, Integer> attributeEffect1 = Maps.newHashMap();
        private int effectLocation;
        private String effectLocationText;
        private int attributeEffectShow; // 是否展示局内战斗效果
        private String text;
        private String attributeEffectName1;
        private String attributeEffectText1;
        private String effecticon;

        public void init(Row row) {
            this.gid = row.getInt("gid");
            this.rank = row.getInt("rank");
            this.itemNum = row.getInt("itemNum");
            this.power = row.getInt("power");
            this.attributeEffect = GameUtility.convertStringToIntMap(row.getString("attributeEffect"));
            this.attributeEffect1 = GameUtility.convertStringToIntMap(row.getString("attributeEffect1"));
            this.effectLocation = row.getInt("effectLocation", 0);
            this.effectLocationText = row.getString("effectLocationText");
            this.attributeEffectShow = row.getInt("attributeEffectShow", 0);
            this.text = row.getString("text");
            this.attributeEffectName1 = row.getString("name1");
            this.attributeEffectText1 = row.getString("text1");
            this.effecticon = row.getString("effecticon");
        }

        @MessageField(name = "gid")
        public int getGid() {
            return gid;
        }

        @MessageField(name = "rank")
        public int getRank() {
            return rank;
        }

        @MessageField(name = "i_num")
        public int getItemNum() {
            return itemNum;
        }

        @MessageField(name = "power")
        public int getPower() {
            return power;
        }

        @MessageField(name = "attr")
        public Map<Integer, Integer> getAttributeEffect() {
            return attributeEffect;
        }

        @MessageField(name = "attr1")
        public Map<Integer, Integer> getAttributeEffect1() {
            return attributeEffect1;
        }

        @MessageField(name = "e_l")
        public int getEffectLocation() {
            return effectLocation;
        }

        @MessageField(name = "e_l_t")
        public String getEffectLocationText() {
            return effectLocationText;
        }

        @MessageField(name = "name1")
        public String getAttributeEffectName1() {
            return attributeEffectName1;
        }

        @MessageField(name = "attr_s")
        public int getAttributeEffectShow() {
            return attributeEffectShow;
        }

        @MessageField(name = "text")
        public String getText() {
            return text;
        }

        @MessageField(name = "text1")
        public String getAttributeEffectText1() {
            return attributeEffectText1;
        }

        @MessageField(name = "eff_icon")
        public String getEffecticon() {
            return effecticon;
        }
    }


    public void init(Row row) {
        this.gid = row.getInt("gid");
        this.heroGid = row.getInt("heroGid");
        this.itemGid = row.getInt("itemGid");
    }

    public void addRankConf(Row row) {
        HeroSkinRankConf heroSkinRankConf = new HeroSkinRankConf();
        heroSkinRankConf.init(row);
        heroSkinRankConfs.add(heroSkinRankConf);
    }

    public HeroSkinRankConf getHeroSkinRankConfs(int rank) {
        for (HeroSkinRankConf heroSkinRankConf : heroSkinRankConfs) {
            if (heroSkinRankConf.rank == rank) {
                return heroSkinRankConf;
            }
        }
        return null;
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "h_gid")
    public int getHeroGid() {
        return heroGid;
    }

    @MessageField(name = "i_gid")
    public int getItemGid() {
        return itemGid;
    }

    @MessageField(name = "h_s_r_conf")
    public List<HeroSkinRankConf> getHeroSkinRankConfs() {
        return heroSkinRankConfs;
    }
}
