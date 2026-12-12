package com.camelgames.slg.gmtools.service.activity;

import org.apache.commons.lang.StringUtils;
import org.dom4j.Document;
import org.dom4j.Element;

import com.camelgames.slg.gmtools.bean.Activity.ActivityInfo;
import com.camelgames.superkingserver.configs.Row;
import com.camelgames.superkingserver.configs.Sheet;

public class CityMineExtraActivityChecker implements ActivityChecker {

    @Override
    public void check(int groupId, ActivityInfo activity, Document document) throws Exception {

        Element root = document.getRootElement().element("task");

        if (root == null) {
            throw new Exception("not fount task table");
        }
        Sheet sheet = null;
        try {
            sheet = Sheet.create(root);
        } catch (Exception e) {

            throw new Exception("parse packs error:" + e.getMessage(), e);
        }
        
        for (int i = 0; i < sheet.rows.size(); i++) {
            Row row = sheet.rows.get(i);
            String castle_lv = row.getCellByName("castle_lv").getString("");
            if (StringUtils.isEmpty(castle_lv)) {
                throw new Exception("parse packs error: row " + (i + 1) + " castle_lv is empty");
            }  
            String time_extra = row.getCellByName("time_extra").getString("");
            if (StringUtils.isEmpty(time_extra)) {
                throw new Exception("parse packs error: row " + (i + 1) + " time_extra is empty");
            } 
            String reward_extra = row.getCellByName("reward_extra").getString("");
            if (StringUtils.isEmpty(reward_extra)) {
                throw new Exception("parse packs error: row " + (i + 1) + " reward_extra is empty");
            }           
        }

    }

}