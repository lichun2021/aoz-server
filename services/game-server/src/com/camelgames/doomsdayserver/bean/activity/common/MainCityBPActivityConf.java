package com.camelgames.doomsdayserver.bean.activity.common;

import com.camelgames.doomsdayserver.GameEnums.ActivityStatus;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.user.UserMainCityBPActInfo;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.schedule.DeleteActivityViewEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.MainCityBPActivityService;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

import java.util.List;
import java.util.Map;

public class MainCityBPActivityConf extends CommonActivityConf {

    private int duration;
    private List<Reward> showRewards;
    private Map<Integer, MainCityBPReward> rewards = Maps.newHashMap();

    @Override
    public void init() {
        parseBase();
        parseRewards();
    }

    private void parseRewards() {
        Element root = base.getXml().getRootElement().element("daily_task_score");
        if (root == null) return;
        List<Element> childElements = root.elements();
        for (Element element : childElements) {
            Row row = new Row(element);
            int level = row.getInt("lv");
            boolean special = row.getInt("special") == 1;
            boolean bNormal = row.getInt("rank") == 0;
            List<Reward> rewards = ConfUtil.parseRewardStr(row.getString("reward"));
            MainCityBPReward reward = this.rewards.get(level);
            if (reward == null) {
                reward = new MainCityBPReward();
                reward.setLevel(level);
                this.rewards.put(level, reward);
            }
            if (bNormal) {
                reward.setNormalRewards(rewards);
                reward.setNormalSpecial(special);
            } else {
                reward.setPayRewards(rewards);
                reward.setPaySpecial(special);
            }
        }
    }

    public static class MainCityBPReward {
        private int level;
        private boolean normalSpecial;
        private boolean paySpecial;
        private List<Reward> normalRewards;
        private List<Reward> payRewards;

        public MainCityBPReward() {}

        public int getLevel() {
            return level;
        }

        public void setLevel(int level) {
            this.level = level;
        }

        public boolean isNormalSpecial() {
            return normalSpecial;
        }

        public void setNormalSpecial(boolean normalSpecial) {
            this.normalSpecial = normalSpecial;
        }

        public boolean isPaySpecial() {
            return paySpecial;
        }

        public void setPaySpecial(boolean paySpecial) {
            this.paySpecial = paySpecial;
        }

        public List<Reward> getNormalRewards() {
            return normalRewards;
        }

        public void setNormalRewards(List<Reward> normalRewards) {
            this.normalRewards = normalRewards;
        }

        public List<Reward> getPayRewards() {
            return payRewards;
        }

        public void setPayRewards(List<Reward> payRewards) {
            this.payRewards = payRewards;
        }
    }

    private void parseBase() {
        Element root = base.getXml().getRootElement().element("base_image");
        if (root == null) return;
        List<Element> childElements = root.elements();
        for (Element element : childElements) {
            Row row = new Row(element);
            duration = row.getInt("duration");
            showRewards = ConfUtil.parseRewardStr(row.getString("specialshow_icon"));
        }
    }



    public int getDuration() {
        return duration;
    }

    public List<Reward> getShowRewards() {
        return showRewards;
    }

    public Map<Integer, MainCityBPReward> getRewards() {
        return rewards;
    }

    public ActivityExhibitionItem toExhibitonItem(long userId) {
        UserMainCityBPActInfo info = MainCityBPActivityService.instance.findActInfo(userId);
        if (info == null || (info.getNormalRewardLevel() == getRewards().size() && info.getPaidRewardLevel() == getRewards().size())) {
            return null;
        }
        long startTime = info.getEnterTime();
        long endTime = info.getEnterTime() + this.getDuration() * Time.Day;
        WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
        if (this.base.isEnable() && this.base.getStatus() == ActivityStatus.Valid) {
            if (!StringUtils.isEmpty(this.base.getIcon()) && !StringUtils.isEmpty(this.base.getTitle(wu.getLanguage()))
                    && !StringUtils.isEmpty(this.base.getDesc(wu.getLanguage()))) {
                String desc = this.base.getDesc(wu.getLanguage());
                String title = this.base.getTitle(wu.getLanguage());
                ActivityExhibitionItem item = new ActivityExhibitionItem();
                item.background = this.base.getBackGround();
                item.icon = this.base.getIcon();
                item.id = this.base.getId();
                item.startTime = startTime / Time.Second;
                item.endTime = endTime / Time.Second;
                item.desc = desc;
                item.title = title;
                item.type = this.base.getType().id();
                item.banner = this.base.getBanner();
                ScheduleEventManager.instance
                        .submit(new DeleteActivityViewEvent(userId, this.base.getId(), endTime));
                return item;
            }
        }
        return null;
    }
}
