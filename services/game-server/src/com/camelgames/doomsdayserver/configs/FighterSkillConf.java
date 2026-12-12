package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.List;

public class FighterSkillConf extends MessageBase {

    int gid;
    int type;
    List<FighterSkillLevelConf> fighterSkillLevelConfs = Lists.newArrayList();

    public static class FighterSkillLevelConf extends MessageBase {
        int level;
        List<Reward> cost;
        int fightPower;
        List<Double> castData;
        List<Integer> attributeEffect;
        List<Integer> attributeEffectShow;
        String text;
        String preview;

        @MessageField(name = "lv")
        public int getLevel() {
            return level;
        }

        @MessageField(name = "co")
        public List<Reward> getCost() {
            return cost;
        }

        @MessageField(name = "fp")
        public int getFightPower() {
            return fightPower;
        }

        @MessageField(name = "ca_d")
        public List<Double> getCastData() {
            return castData;
        }

        @MessageField(name = "at_e")
        public List<Integer> getAttributeEffect() {
            return attributeEffect;
        }

        @MessageField(name = "at_e_s")
        public List<Integer> getAttributeEffectShow() {
            return attributeEffectShow;
        }

        @MessageField(name = "te")
        public String getText() { return text; }

        @MessageField(name = "pr")
        public String getPreview() { return preview; }

        public FighterSkillLevelConf() {}

        public FighterSkillLevelConf(Row row) {
            level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
            String rewdStr = row.getCellByName("costItem").getString();

            List<Reward> rewards = Lists.newArrayList();
            if (!StringUtil.isNullOrTrimEmpty(rewdStr)) {
                ConfUtil.parseReward(rewdStr.trim(), rewards);
            }
            cost = rewards;

            fightPower = row.getCellByName("fightPower").getInt();
            castData = GameUtility.convertStringToList(row.getString("castData"), Double.class);
            attributeEffect = GameUtility.convertStringToList(row.getString("attributeEffect"), Integer.class);
            attributeEffectShow = GameUtility.convertStringToList(row.getString("attributeEffectShow"), Integer.class);
            preview = row.getString("battleSpellPreview");
            text = row.getString("text");
        }
    }

    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        type = row.getCellByName("type").getInt();
    }

    @MessageField(name = "lv_conf")
    public List<FighterSkillLevelConf> getFighterSkillLevelConfs() {
        return fighterSkillLevelConfs;
    }

    public void addSkillLevelConf(Row row) {
        FighterSkillLevelConf fighterSkillLevelConf = new FighterSkillLevelConf(row);
        if (fighterSkillLevelConfs == null) {
            fighterSkillLevelConfs = new ArrayList<FighterSkillLevelConf>();
        }
        fighterSkillLevelConfs.add(fighterSkillLevelConf);
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "ty")
    public int getType() {
        return type;
    }

}
