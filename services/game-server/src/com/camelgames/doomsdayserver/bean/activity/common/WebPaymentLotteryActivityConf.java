package com.camelgames.doomsdayserver.bean.activity.common;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.google.common.collect.Maps;
import org.dom4j.Element;

import java.util.List;
import java.util.Map;

public class WebPaymentLotteryActivityConf extends CommonActivityConf {

    private int point;
    private int jackPotPoint;
    private int drawPerPurchase;
    private Reward specialReward;
    private Map<Integer, SubItemConf> subItemConfs = Maps.newHashMap();
    private Map<Integer, Integer> mustGetGid = Maps.newHashMap();

    @Override
    public void init() {
        parseLotteryReward();
        parseConstant();
    }

    private void parseLotteryReward() {
        Element root = base.getXml().getRootElement().element("task");
        if (root == null) return;
        List<Element> childElements = root.elements();
        for (Element element : childElements) {
            Row row = new Row(element);
            SubItemConf subItemConf = new SubItemConf(row);
            subItemConfs.put(subItemConf.getGid(), subItemConf);
            if (subItemConf.isJackPot == 1) {
                specialReward = subItemConf.bonusRewards.get(0);
            }
            if (subItemConf.getMustGetNum() > 0) {
                mustGetGid.put(subItemConf.getMustGetNum() - 1, subItemConf.getGid());
            }
        }
    }

    private void parseConstant() {
        Element root = base.getXml().getRootElement().element("constant");
        if (root == null) return;
        List<Element> childElements = root.elements();
        for (Element element : childElements) {
            Row row = new Row(element);
            this.point = row.getInt("point");
            this.jackPotPoint = row.getInt("jackpot_pint");
            this.drawPerPurchase = row.getInt("moneyisgood");
        }
    }

    public class SubItemConf {
        public int gid;
        public List<Reward> bonusRewards;
        public int weight;
        public int joinRewardNum;
        public int maxNum;
        public int mustGetNum;
        public int isJackPot;

        public SubItemConf(Row row) {
            this.gid = row.getInt("GID");
            this.bonusRewards = ConfUtil.parseRewardStr(row.getString("bonus_reward"));
            this.weight = row.getInt("weight");
            this.joinRewardNum = row.getInt("joinreward_num");
            this.maxNum = row.getInt("getmax_num");
            this.mustGetNum = row.getInt("mustget_num");
            this.isJackPot = row.getInt("ISjackpot");
        }

        public int getGid() {
            return gid;
        }

        public List<Reward> getBonusRewards() {
            return bonusRewards;
        }

        public int getWeight() {
            return weight;
        }

        public int getJoinRewardNum() {
            return joinRewardNum;
        }

        public int getMaxNum() {
            return maxNum;
        }

        public int getMustGetNum() {
            return mustGetNum;
        }

        public int getIsJackPot() {
            return isJackPot;
        }
    }

    public int getPoint() {
        return point;
    }

    public int getJackPotPoint() {
        return jackPotPoint;
    }

    public int getDrawPerPurchase() {
        return drawPerPurchase;
    }


    public Reward getSpecialReward() {
        return specialReward;
    }

    public void setSpecialReward(Reward specialReward) {
        this.specialReward = specialReward;
    }


    public boolean isJackPot(int gid) {
        return gid == specialReward.getId();
    }

    public Map<Integer, SubItemConf> getSubItemConfs() {
        return subItemConfs;
    }

    public Map<Integer, Integer> getMustGetGid() {
        return mustGetGid;
    }
}
