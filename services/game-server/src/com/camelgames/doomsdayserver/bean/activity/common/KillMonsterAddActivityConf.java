package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.List;

import org.dom4j.Element;

import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.tools.Time;

public class KillMonsterAddActivityConf extends CommonActivityConf {

    protected float addValue;

    public void init() {
        Element root = base.getXml().getRootElement().element("task");
        @SuppressWarnings("unchecked")
        List<Element> childElements = root.elements();
        Element child = childElements.get(0);
        Row row = new Row(child);
        addValue = row.getCellByName("exp_extra").getFloat();

    }

    public boolean isFinished() {
        return Time.nowInt() > base.getEndTime();
    }

    public float getAddValue() {
        return addValue;
    }
}
