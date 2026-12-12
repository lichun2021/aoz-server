package com.camelgames.doomsdayserver.bean.activity.common.actcollectionfoenewuser;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameEnums.ActCollectionRwdState;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.actcollectionfornewuser.UserActCollectionData;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.ActCollectionService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import org.dom4j.Element;

public class ActCollectionActivityConf extends CommonActivityConf {
    
    private Map<Integer, ActCollectionSubActConf> subActTypeConfMap = Maps.newHashMap();

    List<Reward> finalRewards = Lists.newArrayList();
    int actDurationSecs;
    int serverOpenLoopDuration;
    int minCityLevel ;
    int popMinCityLv;
    
    @Override
    public void init() {

        parseBase();
        parseRwdAndOther();
    }
    
    void parseBase() {
        Element root = base.getXml().getRootElement().element("base_image");
        if (root == null) return;
        

        subActTypeConfMap = new HashMap<>();

        List<Element> childElements = root.elements();
        for (int i = 0; i < childElements.size(); i++) {
            Row row = new Row(childElements.get(i));
            int durationDays = row.getCellByName("actDuration").getInt();
            actDurationSecs = durationDays > 0? (int) (durationDays * 24 * 3600) :-1;
            int serverDurationDays = row.getCellByName("serverOpenDuration").getInt();
            serverOpenLoopDuration = serverDurationDays > 0 ? serverDurationDays*24*3600:Integer.MAX_VALUE;
            minCityLevel = ConfUtil.getDataLevel(row.getCellByName("minCityLevel").getInt(4));
            finalRewards = ConfUtil.parseRewardStr(row.getCellByName("rewards").getString());
            popMinCityLv = ConfUtil.getDataLevel(row.getCellByName("popMinCityLv").getInt(4));

        }
    }

    private void parseRwdAndOther(){
        Element root = base.getXml().getRootElement().element("tasks");
        if (root == null) return;
        List<Element> childElements = root.elements();
        for (int i = 0; i < childElements.size(); i++) {
            Row row = new Row(childElements.get(i));

            ActCollectionSubActConf conf = new ActCollectionSubActConf(row);
            if (conf.getEnable() == 1) { // 启用当前子活动
                subActTypeConfMap.put(conf.getType(), conf);
            }
        }
    }

    @Override
    public ActivityExhibitionItem toExhibitonItem(long userId) {
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
        if (worldUser != null) {
            int serverOpenLoop = ActivityConfManager.instance.getServerLoopOpenTime();
            int serverOpenEndSeconds = serverOpenLoop + this.getServerOpenLoopDuration();
            if (Time.nowInt() <= serverOpenEndSeconds && worldUser.getCityLevel() >= this.getMinCityLevel()) {
                ActivityExhibitionItem item = super.toExhibitonItem(userId);
                if (item != null) {
                    UserActCollectionData userActCollectionData = ActCollectionService.instance.queryUserActByUid(userId);
                    if(userActCollectionData!=null&&userActCollectionData.getEndTime()>Time.nowInt()){
                        item.startTime = userActCollectionData.getEnterTime();
                        item.endTime = userActCollectionData.getEndTime();

                        LoggerService.debug("XXXXXX -- act collection send act collection act,uid:{}, end time:{}",userId, item.endTime);
                        boolean actCollectShowMain = true;

                        if(userActCollectionData.getFinalRwdState()== ActCollectionRwdState.Complete.id()){
                            actCollectShowMain = false;
                        }
                        item.actCollectShowMain = actCollectShowMain;

                        return item;
                    }
                }
            }
        }
        return null;
    }
    


    public List<Reward> getFinalRewards() {
        return finalRewards;
    }

    public int getActDurationSecs() {
        return actDurationSecs;
    }

    public int getServerOpenLoopDuration() {
        return serverOpenLoopDuration;
    }

    public int getMinCityLevel() {
        return minCityLevel;
    }

    public Map<Integer, ActCollectionSubActConf> getSubActTypeConfMap() {
        return subActTypeConfMap;
    }

    public int getPopMinCityLv() {
        return popMinCityLv;
    }
}
