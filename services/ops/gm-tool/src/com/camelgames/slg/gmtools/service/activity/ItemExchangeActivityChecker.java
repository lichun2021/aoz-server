package com.camelgames.slg.gmtools.service.activity;

import org.dom4j.Document;
import org.dom4j.Element;

import com.camelgames.slg.gmtools.bean.Activity.ActivityInfo;
import com.camelgames.superkingserver.configs.Row;
import com.camelgames.superkingserver.configs.Sheet;

public class ItemExchangeActivityChecker extends ActivityItmebaseChecker{

    @Override
    public void check(int groupId, ActivityInfo activity, Document document) throws Exception {
        checkData(document);
         super.check(groupId, activity, document);
    }
    
    private void checkData(Document document) throws Exception{
        Element root = document.getRootElement().element("exchange");

        if (root == null) {
            throw new Exception("not fount exchange table");
        }
        Sheet sheet = null;
        try {
            sheet = Sheet.create(root);
        } catch (Exception e) {

            throw new Exception("parse packs error:" + e.getMessage(), e);
        }
        for (int i = 0; i < sheet.rows.size(); i++) {
            Row row = sheet.rows.get(i);
            int id = row.getCellByName("ID").getInt();
            String product = row.getCellByName("ProductID").getString();
            String[] reward = product.split(",");

        }
        
        
    }

}
