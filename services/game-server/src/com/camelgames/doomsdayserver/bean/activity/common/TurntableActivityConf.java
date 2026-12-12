package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.TurntableActivityDataMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.TurntableActivityMessage;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class TurntableActivityConf {

    protected ActivityBaseConf base;
    protected Map<Integer, Reward> needMap = Maps.newHashMap();
    protected Map<Integer, ItemTurntable> rewardMap = Maps.newHashMap();

    public TurntableActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        parseItemNeedMap();
        parseItemRewardMap();
    }

    private void parseItemNeedMap() {
        Element root = base.getXml().getRootElement().element("Need");
        if (root == null) {
            return;
        }
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            String needId = row.getCellByName("ID").getString();
            if (StringUtils.isEmpty(needId))
                continue;

            Reward need = null;
            String keyStr = row.getCellByName("Gid").getString();
            if (!StringUtils.isEmpty(keyStr.trim())) {
                String[] rs = keyStr.trim().split(",");
                need = new Reward(Integer.parseInt(rs[0]), ConfUtil.getDataLevel(Integer.parseInt(rs[1])), Integer.parseInt(rs[2]));
            }
            if (need == null)
                continue;
            needMap.put(Integer.parseInt(needId), need);
        }
    }

    private void parseItemRewardMap() {
        Element root = base.getXml().getRootElement().element("Reward");
        if (root == null) {
            return;
        }
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            String needIdStr = row.getCellByName("RewardID").getString();
            if (StringUtils.isEmpty(needIdStr))
                continue;

            Reward need = null;
            String keyStr = row.getCellByName("Reward").getString();
            if (!StringUtils.isEmpty(keyStr.trim())) {
                String[] rs = keyStr.trim().split(",");
                need = new Reward(Integer.parseInt(rs[0]), ConfUtil.getDataLevel(Integer.parseInt(rs[1])), Integer.parseInt(rs[2]));
            }
            if (need == null)
                continue;

            int rate = row.getCellByName("Rate").getInt(0);

            int needId = Integer.parseInt(needIdStr);
            ItemTurntable temp = this.rewardMap.get(needId);
            if (temp == null) {
                temp = new ItemTurntable(needId);
                this.rewardMap.put(needId, temp);
            }
            temp.addReward(need, rate);
        }
    }

    public class ItemTurntable {
        protected int id;
        protected RandomElementFactory<Reward> factory = new RandomElementFactory<Reward>();
        protected List<Reward> allRewards = Lists.newArrayList();

        public ItemTurntable(int id) {
            this.id = id;
        }

        public void addReward(Reward reward, int rate) {
            this.factory.add(reward, rate);
            this.allRewards.add(reward);
        }

        public int getId() {
            return id;
        }

        public RandomElementFactory<Reward> factory() {
            return factory;
        }

        public List<Reward> getAllRewards() {
            return allRewards;
        }

        public Reward random() {
            return factory.get();
        }

    }

    public long getId() {
        return base.getId();
    }

    public boolean isFinished() {
        return Time.nowInt() > this.base.getEndTime();
    }

    public ActivityBaseConf getBase() {
        return base;
    }

    public Map<Integer, Reward> getNeedMap() {
        return needMap;
    }

    public Map<Integer, ItemTurntable> getRewardMap() {
        return rewardMap;
    }

    /**
     * 同一批活动的不同抽奖中，不会存在使用相同的道具进行抽奖的可能（比如抽奖一使用1个A道具，抽奖二使用2个A道具）
     * 服务器或者后台可以做一个判断，有这样的情况则抽奖不生效
     */
    public boolean isValid() {
        for (int needId : needMap.keySet()) {
            for (int tempId : needMap.keySet()) {
                if (needId != tempId) {
                    Reward needReward = needMap.get(needId);
                    Reward tempReward = needMap.get(tempId);
                    if (needReward.getId() == tempReward.getId() && needReward.getLevel() == tempReward.getLevel())
                        return false;
                }
            }
        }
        return true;
    }

    public TurntableActivityMessage toMessage(UserInfo user) {
        TurntableActivityMessage message = new TurntableActivityMessage();
        message.id = base.getId();
        message.type = base.getType().id();
        message.title = base.getTitle(user.getLanguage());
        message.desc = base.getDesc(user.getLanguage());
        message.startTime = base.getBeginTime();
        message.endTime = base.getEndTime();

        List<TurntableActivityDataMessage> dataList = Lists.newArrayList();
        for (int poolId : needMap.keySet()) {
            if (rewardMap.containsKey(poolId)) {
                TurntableActivityDataMessage data = new TurntableActivityDataMessage();
                data.id = poolId;
                data.need = needMap.get(poolId);
                data.rewards = rewardMap.get(poolId).getAllRewards();

                dataList.add(data);
            }
        }

        message.data = dataList;

        return message;
    }

    public boolean isTurntableItem(int gid) {
        for (Reward reward : this.needMap.values()) {
            if (reward.getId() == gid)
                return true;
        }
        return false;
    }

}
