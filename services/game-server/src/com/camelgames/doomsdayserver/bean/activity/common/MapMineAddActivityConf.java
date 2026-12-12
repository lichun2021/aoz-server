package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.dom4j.Element;

import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.service.LoggerService;

public class MapMineAddActivityConf extends CommonActivityConf {
    protected Map<GlobalType, Float> addValues = new HashMap<GlobalType, Float>();

    public void init() {
        Element root = base.getXml().getRootElement().element("task");
        @SuppressWarnings("unchecked")
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            int ind = row.getCellByName("mine").getInt();
            GlobalType type = getGlobalTypeByIndex(ind);
            if (type == null) {
                LoggerService.error("load activity map mining augment the type={} not exist conf", ind);
            }
            float rate = row.getCellByName("output_extra").getFloat();
            addValues.put(type, rate);
        }
    }

    private GlobalType getGlobalTypeByIndex(int ind) {
        switch (ind) {
        case 1:
            return GlobalType.food;
        case 2:
            return GlobalType.oil;
        case 3:
            return GlobalType.iron;
        case 4:
            return GlobalType.rareEarth;
        case 5:
            return GlobalType.freeMojo;
        default:
            return null;
        }
    }

    public float getAddValue(GlobalType type) {
        Float value = this.addValues.get(type);
        return value == null ? 0 : value;

    }

}
