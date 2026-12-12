package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.msgpack.annotation.Message;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class DefenceTowerSpellConf extends MessageBase {

    int gid;
    List<DefenceTowerSpellLevelConf> levelConfs = new ArrayList<DefenceTowerSpellLevelConf>();

    @Message
    public static class DefenceTowerSpellLevelConf extends MessageBase {
        int level;
        String icon;
        float initCD;
        float cd;
        float range;
        int damage;
        int pveRatio;
        List<Integer> restrainType = Lists.newArrayList();
        int restrainRatio;
        float doTime;

        @MessageField(name = "lv")
        public int getLevel() {
            return level;
        }

        @MessageField(name = "cd")
        public float getCd() {
            return cd;
        }

        @MessageField(name = "i_cd")
        public float getInitCD() {
            return initCD;
        }

        @MessageField(name = "ran")
        public float getRange() {
            return range;
        }

        @MessageField(name = "p_ratio")
        public int getPveRatio() {
            return pveRatio;
        }

        @MessageField(name = "r_types")
        public List<Integer> getRestrainType() {
            return restrainType;
        }

        @MessageField(name = "r_ratio")
        public int getRestrainRatio() {
            return restrainRatio;
        }

        @MessageField(name = "d")
        public int getDamage() {
            return damage;
        }

        @MessageField(name = "d_t")
        public float getDoTime() {
            return doTime;
        }

        public DefenceTowerSpellLevelConf() {

        }

        public DefenceTowerSpellLevelConf(Row row) {
            level = ConfUtil.getDataLevel(row.getInt("level"));
            icon = row.getString("icon");
            initCD = row.getFloat("initCD");
            cd = row.getFloat("cd");
            range = row.getFloat("range");
            damage = row.getInt("damage");
            pveRatio = row.getInt("pveRatio");
            String restrainTypeStr = row.getString("restrainType");
            if (!StringUtils.isEmpty(restrainTypeStr)) {
                restrainType = GameUtility.splitAsIntegerList(restrainTypeStr, ",");
            }
            restrainRatio = row.getInt("restrainRatio");
            doTime = row.getFloat("doTime");
        }
    }

    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
    }

    public void addLevelConf(Row row) {
        DefenceTowerSpellLevelConf lvConf = new DefenceTowerSpellLevelConf(row);
        Assertion.isTrue(lvConf.getLevel() == this.levelConfs.size(), "add defence tower spell config level error!gid=%d, level=%d", gid, lvConf.getLevel());
        levelConfs.add(lvConf);
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "lvs")
    public List<DefenceTowerSpellLevelConf> getLevelConfs() {
        return levelConfs;
    }
}
