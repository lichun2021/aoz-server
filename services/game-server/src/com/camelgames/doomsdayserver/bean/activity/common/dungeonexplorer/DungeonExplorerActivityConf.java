package com.camelgames.doomsdayserver.bean.activity.common.dungeonexplorer;

import java.util.List;
import java.util.Map;

import org.dom4j.Element;

import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.DungeonExplorerActivityState;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.dungeonexplorer.DungeonExplorerActivityManager;
import com.camelgames.doomsdayserver.service.dungeonexplorer.DungeonExplorerService;
import com.google.common.collect.Maps;

/**
 * @Title: DungeonExplorerActivityConf
 * @ClassName: com.camelgames.doomsdayserver.bean.activity.common.dungeonexplorer.DungeonExplorerActivityConf.java
 * @Description: 地宫探索配置文件
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 20-07-21
 */
public class DungeonExplorerActivityConf extends CommonActivityConf {
    private int protectDay = 7;
    private int lastHour = 24;
    private int eventDay = 1;

    private int needMainCityLevel = 10;
    //用于到期的活动过程中直接使用此默认值，如果活动尚未开始，已经生成了服务器分组时会更新为-1
    private int groupId = -1;

    private int confServerIdSize = 0;

    Map<Integer, AiGroupItem> aiGroupItemMap = Maps.newHashMap();

    private AiGroupItem lastAiGroup;

    public static class AiGroupItem {
        private int id;
        private int poolSize;
        private int eachGroupNum;

        public int getId() {
            return id;
        }

        public int getPoolSize() {
            return poolSize;
        }

        public int getEachGroupNum() {
            return eachGroupNum;
        }

        public void setId(int id) {
            this.id = id;
        }

        public void setPoolSize(int poolSize) {
            this.poolSize = poolSize;
        }

        public void setEachGroupNum(int eachGroupNum) {
            this.eachGroupNum = eachGroupNum;
        }

        @Override
        public String toString() {
            return "AiGroupItem{" +
                    "id=" + id +
                    ", poolSize=" + poolSize +
                    ", eachGroupNum=" + eachGroupNum +
                    '}';
        }
    }

    public DungeonExplorerActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        this.parseConstants();
        this.parseAutoGroup();
        this.setGroupIdWhenRebootServer();
    }

    private void setGroupIdWhenRebootServer() {
        if (ConstantConfig.server_id == 9999) {
            groupId = -999;
            LoggerService.debug("Dungeon explorer server restart in monday set activity conf group is :{}", -999);
            return;
        }
        //非0服的设置，只要是0服就设置groupId为-999
        if (ConstantConfig.server_id != 0) {
            int targetPeriod = DungeonExplorerActivityManager.instance.getMaxPeriodFromGroupServer(this.getId());
            int groupIdFromCrossMineDB = DungeonExplorerActivityManager.instance.queryCurGroupIdFromCrossMineDB(this.getId(), targetPeriod);
            LoggerService.debug("Dungeon explorer server restart in monday set activity conf group is :{}", groupIdFromCrossMineDB);
            groupId = groupIdFromCrossMineDB;

            setPeriodIntoMem(targetPeriod);
        } else {
            groupId = -999;
            LoggerService.debug("Dungeon explorer server restart in monday set activity conf group is :{}", -999);

        }
    }


    private void parseConstants() {
        Element root = base.getXml().getRootElement().element("data");
        if (root == null) {
            return;
        }
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            protectDay = row.getCellByName("protect_time").getInt();
            lastHour = row.getCellByName("last_time").getInt();
            eventDay = row.getCellByName("event_time").getInt();
            needMainCityLevel = ConfUtil.getDataLevel(row.getInt("join_level", 10));
        }
    }

    public boolean parseAutoGroup() {
        Element root = base.getXml().getRootElement().element("auto_group");
        List<Element> childElements = root.elements();
        int curIndex = 0;
        int sidNum = 0;
        for (Element element : childElements) {
            Row row = new Row(element);
            AiGroupItem aiGroupItem = new AiGroupItem();
            aiGroupItem.setId(row.getInt("pondNum"));
            aiGroupItem.setPoolSize(row.getInt("pondSeverCount"));
            aiGroupItem.setEachGroupNum(row.getInt("groupServerCount"));
            if (aiGroupItem.getPoolSize() % aiGroupItem.getEachGroupNum() != 0) {
                throw new IllegalArgumentException("the server pondNum config error" + aiGroupItem.toString());
            }
            if (childElements.size() - 1 == curIndex) {
                lastAiGroup = aiGroupItem;
            }

            sidNum += aiGroupItem.getPoolSize();

            curIndex++;
            aiGroupItemMap.put(aiGroupItem.getId(), aiGroupItem);
        }

        confServerIdSize = sidNum;

        return true;
    }

    /**
     * 仅在活动勾选了地牢活动的服务器执行定时调度时执行更新设置的操作
     */
    public void updateGroup() {
        if (ConstantConfig.server_id == 9999) {
            //针对0服设置的Id
            groupId = -999;
            LoggerService.debug("Set 0 server's groupId = -999");
            return;
        }
        if (ConstantConfig.server_id != 0) {
            int targetPeriod = DungeonExplorerActivityManager.instance.getMaxPeriodFromGroupServer(this.getId());
            int groupIdFromCrossMineDB = DungeonExplorerActivityManager.instance.queryCurGroupIdFromCrossMineDB(this.getId(), targetPeriod);
            LoggerService.debug("Dungeon explorer set activity conf group is :{}", groupIdFromCrossMineDB);
            groupId = groupIdFromCrossMineDB;

            setPeriodIntoMem(targetPeriod);
        } else {
            //针对0服设置的Id
            groupId = -999;
            LoggerService.debug("Set 0 server's groupId = -999");
        }
    }

    public void setPeriodIntoMem(int targetPeriod) {
        DungeonExplorerActivityState activityState = DungeonExplorerService.instance.getActivityState(this.getId());
        if (activityState == null) {
            LoggerService.debug("This server {} , Dungeon Activity not open or in protect day actId :{}", ConstantConfig.server_id, this.getId());
            return;
        }
        int oldPeriod = activityState.getPeriod();
        activityState.setPeriod(targetPeriod);
        LoggerService.debug("Dungeon explorer set activity state period start, oldPeriod :{}", oldPeriod);
        // 更新DB
        DungeonExplorerService.instance.updateDungeonExplorerState(activityState);
        // 更新内存
        DungeonExplorerActivityManager.instance.setCurActivityState(activityState);
        LoggerService.debug("Dungeon explorer set activity state period new:{}", activityState.getPeriod());
    }


    @Override
    public ActivityExhibitionItem toExhibitonItem(long userId) {
        return null;

    }

    public int getLastHour() {
        return lastHour;
    }

    public int getEventDay() {
        return eventDay;
    }

    public long getId() {
        return base.getId();
    }

    @Override
    public void init() {

    }

    @Override
    public ActivityBaseConf getBase() {
        return base;
    }

    public int getProtectDay() {
        return protectDay;
    }

    @Override
    public void setBase(ActivityBaseConf base) {
        this.base = base;
    }

    public int getNeedMainCityLevel() {
        return needMainCityLevel;
    }

    public int getGroupId() {
        return groupId;
    }

    public int getProtectTime() {
        return protectDay * 24 * 3600;
    }

    public Map<Integer, AiGroupItem> getAiGroupItemMap() {
        return aiGroupItemMap;
    }

    public AiGroupItem getLastAiGroup() {
        return lastAiGroup;
    }

    public int getConfServerIdSize() {
        return confServerIdSize;
    }
}
