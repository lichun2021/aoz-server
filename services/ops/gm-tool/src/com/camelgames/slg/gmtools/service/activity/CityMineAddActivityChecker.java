package com.camelgames.slg.gmtools.service.activity;

import org.apache.commons.lang.StringUtils;
import org.dom4j.Document;
import org.dom4j.Element;

import com.camelgames.slg.gmtools.bean.Activity.ActivityInfo;
import com.camelgames.superkingserver.configs.Row;
import com.camelgames.superkingserver.configs.Sheet;

public class CityMineAddActivityChecker implements ActivityChecker {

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
            String field = row.getCellByName("field").getString("");
            if (StringUtils.isEmpty(field)) {
                throw new Exception("parse packs error: row " + (i + 1) + " field is empty");
            }  
            String output_extra = row.getCellByName("output_extra").getString("");
            if (StringUtils.isEmpty(output_extra)) {
                throw new Exception("parse packs error: row " + (i + 1) + " output_extra is empty");
            }           
        }

    }

}