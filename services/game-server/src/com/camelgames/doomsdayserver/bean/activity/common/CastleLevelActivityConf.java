package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.List;
import java.util.Map;

import org.dom4j.Element;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserCastleUpgradeActivity;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.schedule.DeleteActivityViewEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CastleUpgradeActivityService;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class CastleLevelActivityConf {

    protected ActivityBaseConf base;
    protected long openServerTimeOffset = Time.Day * 7; // 开服七天内建号的玩家,才有数据
    protected long createTimeOffset = Time.Day * 7; // 活动上线时,7天内创建账号的玩家才有数据
    protected long durationOffset = Time.Day * 15;
    protected Map<Integer, CastleRewardConf> castleMap = Maps.newHashMap();

    public CastleLevelActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        parseRewardConf();
        parseConstants();
    }

    private void parseRewardConf() {
        Element root = base.getXml().getRootElement().element("castle_level");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            CastleRewardConf conf = new CastleRewardConf();
            conf.init(row);
            castleMap.put(conf.getLevel(), conf);
        }
    }

    private void parseConstants() {
        Element root = base.getXml().getRootElement().element("base_image");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            String s = row.getCellByName("createTimeOffset").getString();
            if (Strings.isNullOrEmpty(s))
                return;
            openServerTimeOffset = row.getCellByName("openServerTimeOffset").getInt() * Time.Day;
            createTimeOffset = row.getCellByName("createTimeOffset").getInt() * Time.Day;
            durationOffset = row.getCellByName("durationOffset").getInt() * Time.Day;
        }
    }

    public long getId() {
        return this.base.getId();
    }

    public boolean isFinished() {
        return Time.nowInt() > this.base.getEndTime();
    }

    public boolean isStarted() {
        return Time.nowInt() > this.base.getBeginTime();
    }

    public ActivityBaseConf getBase() {
        return this.base;
    }

    public class CastleRewardConf {

        int level;
        List<Reward> rewards = Lists.newArrayList();

        public void init(Row row) {
            level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
            rewards = ConfUtil.parseRewardStr(row.getCellByName("rewards").getString());
        }

        public int getLevel() {
            return level;
        }

        public List<Reward> getRewards() {
            return rewards;
        }

    }

    public long getCreateTimeOffset() {
        return createTimeOffset;
    }

    public long getOpenServerTimeOffset() {
        return openServerTimeOffset;
    }

    public long getDurationOffset() {
        return durationOffset;
    }

    public Map<Integer, CastleRewardConf> getCastleMap() {
        return castleMap;
    }

    public ActivityExhibitionItem toExhibitonItem(long userId) {
        if (!CastleUpgradeActivityService.instance.hasValidInfo(userId, this.getId())) {
            return null;
        }
        UserCastleUpgradeActivity info = CastleUpgradeActivityService.instance.findInfos(userId, this.getId()).get(0);

        UserInfo user = AccountService.instance.getUserInfo(userId);
        ActivityExhibitionItem view = this.base.toExhibitonItem(user.getLanguage());
        if (view == null) {
            return null;
        }
        view.startTime = this.getBase().getBeginTime();
        view.endTime = info.getEndTime() / Time.Second;
        ScheduleEventManager.instance.submit(new DeleteActivityViewEvent(userId, this.getId(), info.getEndTime()));
        return view;
    }

    public String getTitle(GameLanguage lan) {
        return this.getBase().getContent3("100", lan);
    }

    public String getContent(GameLanguage lan) {
        return this.getBase().getContent3("101", lan);
    }

}
