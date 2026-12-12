package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.ActivityStatus;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.RealmTaskType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserRealmTaskIdx;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.service.UserRealmTaskService;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class RealmTaskActivityConf {

    protected ActivityBaseConf base;
    protected Map<Integer, RealmTaskRewardConf> confMap = Maps.newHashMap();

    public RealmTaskActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        this.parseRewardConf();
    }

    private void parseRewardConf() {
        Element root = base.getXml().getRootElement().element("task");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            RealmTaskRewardConf conf = new RealmTaskRewardConf();
            conf.init(new Row(child));
            this.confMap.put(conf.getIdx(), conf);
        }
    }

    public class RealmTaskRewardConf {

        int idx;
        int minLvl;
        int maxLvl;
        RealmTaskType targetType;
        int targetLvl;
        int targetCount;
        List<Reward> rewards = Lists.newArrayList();
        int minDays;
        int maxDays;
        int resetCD;
        String image;
        int taskJumpId;

        public void init(Row row) {
            idx = row.getCellByName("idx").getInt();
            minLvl = ConfUtil.getDataLevel(row.getCellByName("min_lvl").getInt());
            maxLvl = ConfUtil.getDataLevel(row.getCellByName("max_lvl").getInt());
            targetType = IdEnum.get(RealmTaskType.class, row.getCellByName("target_type").getInt(0));
            targetLvl = row.getCellByName("target_lvl").getInt(0);
            targetCount = row.getCellByName("target_count").getInt(0);
            rewards = ConfUtil.parseRewardStr(row.getCellByName("reward").getString());
            minDays = row.getCellByName("min_days").getInt(0);
            maxDays = row.getCellByName("max_days").getInt(0);
            resetCD = row.getCellByName("reset_cd").getInt(0);
            image = row.getCellByName("image").getString();
            taskJumpId = row.getCellByName("taskJumpID").getInt(0);
        }

        public int getIdx() {
            return idx;
        }

        public int getMinLvl() {
            return minLvl;
        }

        public int getMaxLvl() {
            return maxLvl;
        }

        public RealmTaskType getTargetType() {
            return targetType;
        }

        public int getTargetLvl() {
            return targetLvl;
        }

        public int getTargetCount() {
            return targetCount;
        }

        public List<Reward> getRewards() {
            return rewards;
        }

        public int getMinDays() {
            return minDays;
        }

        public int getMaxDays() {
            return maxDays;
        }

        public int getResetCD() {
            return resetCD;
        }

        public String getImage() {
            return image;
        }

        public int getTaskJumpId() {
            return taskJumpId;
        }

    }

    public ActivityBaseConf getBase() {
        return base;
    }

    public Map<Integer, RealmTaskRewardConf> getConfMap() {
        return confMap;
    }

    public long getId() {
        return base.getId();
    }

    public boolean isFinished() {
        return Time.nowInt() > this.base.getEndTime();
    }

    public boolean isStarted() {
        return Time.nowInt() > this.base.getBeginTime();
    }

    public String getTaskDesc(RealmTaskType taskType, GameLanguage language) {
        return base.getl10nText("" + taskType.id(), language);
    }

    public ActivityExhibitionItem toExhibitonItem(UserInfo user) {
        List<UserRealmTaskIdx> tasks = UserRealmTaskService.instance.findOrCreateTaskIdxs(user.getId(), this.base.getId());
        if (tasks.isEmpty())
            return null;
        if (this.isStarted() && !this.isFinished() && this.base.isEnable() && this.base.getStatus() == ActivityStatus.Valid) {
            if (!StringUtils.isEmpty(this.base.getIcon()) && !StringUtils.isEmpty(this.base.getTitle(user.getLanguage())) && !StringUtils.isEmpty(this.base.getDesc(user.getLanguage()))) {
                ActivityExhibitionItem item = new ActivityExhibitionItem();
                item.background = this.base.getBackGround();
                item.icon = this.base.getIcon();
                item.id = this.base.getId();
                item.startTime = this.base.getBeginTime();
                item.endTime = this.base.getEndTime();
                item.desc = this.base.getDesc(user.getLanguage());
                item.title = this.base.getTitle(user.getLanguage());
                item.type = this.base.getType().id();
                return item;
            }
        }
        return null;
    }

}
