package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Set;

import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.service.CityService;
import com.google.common.collect.Sets;

import org.dom4j.Element;

public class ThirdAnniversaryActivityConf extends CommonActivityConf {
    
    private List<ThirdAnniversarySubActConf> subActs;
    private HashMap<Long, ThirdAnniversarySubActConf> subActTypeConfMap;
    private final Set<Long> actTypeSet = Sets.newHashSet();
    private int popTimes;
    
    @Override
    public void init() {
        parseConst();
        parseBase();
    }

    private void parseConst() {
        elements("base_image").forEach(e -> {
            Row row = new Row(e);
            this.popTimes = row.getInt("pop_times", 0);
        });
    }

    void parseBase() {
        Element root = base.getXml().getRootElement().element("subtasks");
        if (root == null) return;
        
        subActs = new ArrayList<>();
        subActTypeConfMap = new HashMap<>();
        @SuppressWarnings("unchecked")
        List<Element> childElements = root.elements();
        for (int i = 0; i < childElements.size(); i++) {
            Row row = new Row(childElements.get(i));
            ThirdAnniversarySubActConf conf = new ThirdAnniversarySubActConf(row);
            subActs.add(conf);
            if (conf.getType() == 1) { // 跳转类型=1.jumpId是活动的typeId
                setSubActTypeMap(conf.getJumpId(), conf);
                actTypeSet.add(conf.getJumpId());
            }
        }
    }

    @Override
    public ActivityExhibitionItem toExhibitonItem(long userId) {
        return CityService.instance.getCityLevel(userId) > GlobalConf.instance.getTransferServerLevelLimit() ? super.toExhibitonItem(userId) : null;
    }
    
    public List<ThirdAnniversarySubActConf> getSubActs() {
        return subActs;
    }
    
    public void setSubActTypeMap(long type, ThirdAnniversarySubActConf conf) {
        subActTypeConfMap.put(type, conf);
    }

    public boolean isSubActValid(long type, int now) {
        if (subActTypeConfMap.containsKey(type)) {
            ThirdAnniversarySubActConf subConf = subActTypeConfMap.get(type);
            return subConf.getStartTime() <= now && subConf.getEndTime() >= now;
        }
        return false;
    }

    public Set<Long> getActTypeSet() {
        return actTypeSet;
    }

    public int getPopTimes() {
        return popTimes;
    }
}
