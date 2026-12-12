package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

import com.camelgames.doomsdayserver.GameEnums.ActivityStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWStatus;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class LegendWarActivityConf {

    protected ActivityBaseConf base;
    protected List<LegendWarActivityGroupConf> groups = Lists.newArrayList();

    public LegendWarActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        this.parseGroup();
    }

    private void parseGroup() {
        Element root = base.getXml().getRootElement().element("group");
        if (root == null) {
            return;
        }
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            int groupId = row.getCellByName("groupId").getInt(0);
            if (groupId == 0)
                return;
            List<Integer> servers = GameUtility.convertStringToList(row.getCellByName("servers").getString(), Integer.class);
            int num = row.getCellByName("num").getInt();
            int day = row.getCellByName("day").getInt(1);
            int battleServerId = row.getCellByName("serverID").getInt(0);
            groups.add(new LegendWarActivityGroupConf(groupId, servers, num, day, battleServerId));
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

    public ActivityExhibitionItem toExhibitonItem(long userId) {
        WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
        if (wu == null) {
            return null;
        }
        ViewLWStatus lw = LegendWarService.instance.getLWStatus(userId);
        if (this.base.isEnable() && this.base.getStatus() == ActivityStatus.Valid && lw != null && lw.activityId.equals(this.base.getId())) {
            if (!StringUtils.isEmpty(this.base.getIcon()) && !StringUtils.isEmpty(this.base.getTitle(wu.getLanguage())) && !StringUtils.isEmpty(this.base.getDesc(wu.getLanguage()))) {
                String desc = this.base.getDesc(wu.getLanguage());
                String title = this.base.getTitle(wu.getLanguage());
                ActivityExhibitionItem item = new ActivityExhibitionItem();
                item.background = this.base.getBackGround();
                item.icon = this.base.getIcon();
                item.id = this.base.getId();
                item.startTime = this.base.getBeginTime();
                item.endTime = this.base.getEndTime();
                item.desc = desc;
                item.title = title;
                item.type = this.base.getType().id();
                item.lwStatus = lw.status;
                item.startTime = 1;
                item.endTime = lw.endTime;
                item.actEndTime = this.base.getEndTime();
                return item;
            }
        }
        return null;
    }

    public class LegendWarActivityGroupConf {
        protected int group;
        protected List<Integer> servers = Lists.newArrayList();
        protected int num;
        protected int day = 1;
        protected int battleServerId;

        public LegendWarActivityGroupConf(int group, List<Integer> servers, int num, int day, int battleServerId) {
            this.group = group;
            this.servers = servers;
            this.num = num;
            this.day = day;
            this.battleServerId = battleServerId;
        }

        public int getGroup() {
            return group;
        }

        public List<Integer> getServers() {
            return servers;
        }

        public int getNum() {
            return num;
        }

        public int getDay() {
            return day;
        }

        public int getBattleServerId() {
            return battleServerId;
        }

    }

    public List<LegendWarActivityGroupConf> getGroups() {
        return groups;
    }

}
