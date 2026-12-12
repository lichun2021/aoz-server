package com.camelgames.doomsdayserver.bean.activity.common;

import org.dom4j.Element;

import com.camelgames.doomsdayserver.configs.Row;

public class FestivalOrnamentActivityConf extends CommonActivityConf {

    private int theme;
    
    @Override
    public void init() {
        parseConstants();
    }
    
    private void parseConstants() {
        Element root = base.getXml().getRootElement().element("constants");
        if (root == null) return;
        
        Row row = new Row((Element) root.elements().get(0));
        theme = row.getCellByName("theme").getInt();
    }

    public int getTheme() {
        return theme;
    }
    
}
