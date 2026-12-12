package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.TypeCount;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;
import org.msgpack.annotation.Message;

import java.util.List;

/**
 * 注意UserTechConf表中只有同一个gid,不同的level中只有effect不同
 */
public class UserTechConf extends MessageBase {

    int gid;
    String name;
    int techType;
    List<UserTechLevelConf> levelConfs = Lists.newArrayList();
    int pos;
    String icon;
    List<Reward> preTechData = Lists.newArrayList();

    @Message
    public class UserTechLevelConf extends MessageBase {

        int level;
        List<Integer> effect = Lists.newArrayList();

        public UserTechLevelConf() {

        }

        public UserTechLevelConf(Row row) {
            this.level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());

            List<Integer> effList = GameUtility.convertStringToList(row.getCellByName("effect").getString(), Integer.class);
            if (effList.size() > 0 && effList.get(0) != 0)
                this.effect.addAll(effList);
        }

        @MessageField(name = "lvl")
        public int getLevel() {
            return level;
        }

        @MessageField(name = "effs")
        public List<Integer> getEffect() {
            return effect;
        }

        public TypeCount getTypeCount() {
            TypeCount tc = null;
            if (this.effect.size() == 2) {
                tc = new TypeCount();
                tc.type = this.effect.get(0);
                tc.count = this.effect.get(1);
            }
            return tc;
        }

    }

    public void init(Row row) {
        this.gid = row.getCellByName("gid").getInt();
        this.name = row.getCellByName("name").getString();
        this.techType = row.getCellByName("techType").getInt();

        this.pos = row.getCellByName("pos").getInt();
        icon = row.getCellByName("icon").getString();

        String preTechDataStr = row.getCellByName("preTech").getString();
        if (! StringUtil.isNullOrTrimEmpty(preTechDataStr) && !preTechDataStr.startsWith("0")) {
            if (preTechDataStr.contains("|")) {
                List<Reward> rewards = Lists.newArrayList();
                ConfUtil.parseRewardWithLevel(preTechDataStr.replace('|', ';'), rewards);
                preTechData.addAll(rewards);
            } else {
                List<Reward> rewards = Lists.newArrayList();
                ConfUtil.parseRewardWithLevel(preTechDataStr, rewards);
                preTechData.addAll(rewards);
            }
        }
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "name")
    public String getName() {
        return name;
    }

    @MessageField(name = "tech_type")
    public int getTechType() {
        return techType;
    }

    @MessageField(name = "lvs")
    public List<UserTechLevelConf> getLevelConfs() {
        return levelConfs;
    }

    @MessageField(name = "pos")
    public int getPos() {
        return pos;
    }

    @MessageField(name = "pre_tech")
    public List<Integer> getPreTech() {
        return GameUtility.convertRewardTypeLevelList(preTechData);
    }

    @MessageField(name = "icon")
    public String getIcon() {
        return icon;
    }

    public List<Reward> getPreTechData() {
        return this.preTechData;
    }

    public void addUserTechLvlConf(Row row) {
        UserTechLevelConf lvlConf = new UserTechLevelConf(row);
        this.levelConfs.add(lvlConf);
    }

    public int getMaxLevel() {
        int maxLvl = Integer.MIN_VALUE;
        for (UserTechLevelConf temp : this.levelConfs) {
            maxLvl = Math.max(maxLvl, temp.level);
        }
        return maxLvl;
    }

    public UserTechLevelConf getUserTechLevelConf(int level) {
        for (UserTechLevelConf temp : this.levelConfs) {
            if (temp.level == level)
                return temp;
        }
        return null;
    }

}
