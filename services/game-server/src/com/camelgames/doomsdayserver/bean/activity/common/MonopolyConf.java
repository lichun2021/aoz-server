package com.camelgames.doomsdayserver.bean.activity.common;

import com.camelgames.GameEnum;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import org.dom4j.Element;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class MonopolyConf extends CommonActivityConf {

    private int normalDiceScore;
    private int seniorDiceScore;
    private String grandPrizeRes;
    private int grandPrizeGid;
    private Map<Integer, List<MonopolyMapNode>> monopolyMap = Maps.newHashMap();
    private Map<Integer, MonopolyTask> tasks = Maps.newHashMap();
    private Map<Integer, List<Reward>> circleRewards = Maps.newHashMap();

    private Map<Integer, List<Reward>> pointRewards = Maps.newHashMap();
    private Set<Integer> newTipsSet = Sets.newHashSet();
    private boolean showNewTip;

    @Override
    public void init() {
        parseBase();
        parseMap();
        parseCircleRewards();
        parsePointRewards();
    }

    public String getGrandPrizeRes() {
        return grandPrizeRes;
    }

    public int getGrandPrizeGid() {
        return grandPrizeGid;
    }

    public int getNormalDiceScore() {
        return normalDiceScore;
    }

    public int getSeniorDiceScore() {
        return seniorDiceScore;
    }

    public Map<Integer, List<MonopolyMapNode>> getMonopolyMap() {
        return monopolyMap;
    }

    public List<MonopolyMapNode> getMonopolyMap(int turn) {
        return monopolyMap.get(getRealTurn(turn));
    }

    public int getMaxTurn() {
        return monopolyMap.size();
    }

    public int getRealTurn(int turn) {
        return Math.min(getMaxTurn(), turn);
    }

    public Map<Integer, List<Reward>> getCircleRewards() {
        return circleRewards;
    }

    public Map<Integer, MonopolyTask> getTasks() {
        return tasks;
    }

    public Map<Integer, List<Reward>> getPointRewards() {
        return pointRewards;
    }

    public Set<Integer> getNewTipsSet() {
        return newTipsSet;
    }

    public boolean isShowNewTip() {
        return showNewTip;
    }

    private void parseBase() {
        Element root = base.getXml().getRootElement().element("base_image");
        if (root == null) return;
        List<Element> childElements = root.elements();
        for (Element element : childElements) {
            Row row = new Row(element);
            normalDiceScore = row.getInt("itemScore1");
            seniorDiceScore = row.getInt("itemScore2");
            grandPrizeRes = row.getString("res");
            grandPrizeGid = row.getInt("GID");
            showNewTip = row.getInt("new", 0) == 1;
        }
    }

    private void parseMap() {
        Element root = base.getXml().getRootElement().element("monopoly_map");
        if (root == null) return;
        List<Element> childElements = root.elements();
        for (Element element : childElements) {
            Row row = new Row(element);
            int cid = row.getInt("circleId");
            List<MonopolyMapNode> list = monopolyMap.get(cid);
            if (list == null) {
                list = Lists.newArrayList();
                monopolyMap.put(cid, list);
            }
            MonopolyMapNode node = new MonopolyMapNode();
            node.setCid(cid);
            node.setNid(row.getInt("nodeId"));
            node.setType(IdEnum.get(MonopolyNodeType.class, row.getInt("nodeType")));
            String rewardStr = row.getString("nodeReward");
            node.setRewards(ConfUtil.parseRewardStr(row.getString("nodeReward")));
            node.setWeight(row.getInt("nodeWeight"));
            if (node.getType() == MonopolyNodeType.Task) {
                MonopolyTask task = new MonopolyTask(row.getInt("taskType"), row.getInt("taskReq"),
                        row.getInt("taskJump", 0), node.getRewards());
                tasks.put(node.getNodeId(), task);
            }
            list.add(node);
        }
    }

    private void parsePointRewards() {
        Element root = base.getXml().getRootElement().element("points_rewards");
        if (root == null) return;
        List<Element> childElements = root.elements();
        for (Element element : childElements) {
            Row row = new Row(element);
            int point = row.getInt("points");
            List<Reward> rewards = ConfUtil.parseRewardStr(row.getString("rewards"));
            pointRewards.put(point, rewards);
            boolean isNew = row.getInt("new", 0) == 1;
            if (isNew) {
                newTipsSet.add(point);
            }
        }
    }


    private void parseCircleRewards() {
        Element root = base.getXml().getRootElement().element("circle_reward");
        if (root == null) return;
        List<Element> childElements = root.elements();
        for (Element element : childElements) {
            Row row = new Row(element);
            int cid = row.getInt("circleId");
            List<Reward> rewards = ConfUtil.parseRewardStr(row.getString("circleReward"));
            circleRewards.put(cid, rewards);
        }
    }

    public static enum MonopolyNodeType implements GameEnum {
        Start(1), Task(2), Reward(3), Event(4)
        ;

        final private int id;
        MonopolyNodeType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    public static enum MonopolyTaskStatus implements GameEnum {
        notFinish(0), finish(1), giveUp(2)
        ;

        final private int id;
        MonopolyTaskStatus(int id) {
            this.id = id;
        }
        @Override
        public int id() {
            return id;
        }
    }

    public static class MonopolyTask {
        private int type;
        private int target;
        private int jump;
        private List<Reward> rewards;

        public MonopolyTask(int type, int target, int jump, List<Reward> rewards) {
            this.type = type;
            this.target = target;
            this.jump = jump;
            this.rewards = rewards;
        }

        public int getType() {
            return type;
        }

        public int getTarget() {
            return target;
        }

        public int getJump() {
            return jump;
        }

        public List<Reward> getRewards() {
            return rewards;
        }
    }

    public static class MonopolyMapNode {
        private int cid;
        private int nid;
        private MonopolyNodeType type;
        private List<Reward> rewards;
        private int weight;

        public int getCid() {
            return cid;
        }

        public void setCid(int cid) {
            this.cid = cid;
        }

        public int getNid() {
            return nid;
        }

        public void setNid(int nid) {
            this.nid = nid;
        }

        public MonopolyNodeType getType() {
            return type;
        }

        public void setType(MonopolyNodeType type) {
            this.type = type;
        }

        public List<Reward> getRewards() {
            return rewards;
        }

        public void setRewards(List<Reward> rewards) {
            this.rewards = rewards;
        }

        public int getWeight() {
            return weight;
        }

        public void setWeight(int weight) {
            this.weight = weight;
        }

        public int getNodeId() {
            return cid * 100 + nid;
        }

        public static int getCid(int nodeId) {
            return nodeId / 100;
        }

        public static int getNid(int nodeId) {
            return nodeId % 100;
        }
    }

    public static class MonopolyShop {
        private int id;
        private Reward wares;
        private int limit;
        private Reward cost;
        private int unlockBuy;
        private int unlockPage;
        private boolean isNew;

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public Reward getWares() {
            return wares;
        }

        public void setWares(Reward wares) {
            this.wares = wares;
        }

        public int getLimit() {
            return limit;
        }

        public void setLimit(int limit) {
            this.limit = limit;
        }

        public Reward getCost() {
            return cost;
        }

        public void setCost(Reward cost) {
            this.cost = cost;
        }

        public int getUnlockBuy() {
            return unlockBuy;
        }

        public void setUnlockBuy(int unlockBuy) {
            this.unlockBuy = unlockBuy;
        }

        public int getUnlockPage() {
            return unlockPage;
        }

        public void setUnlockPage(int unlockPage) {
            this.unlockPage = unlockPage;
        }

        public boolean isNew() {
            return isNew;
        }

        public void setNew(boolean aNew) {
            isNew = aNew;
        }
    }
}
