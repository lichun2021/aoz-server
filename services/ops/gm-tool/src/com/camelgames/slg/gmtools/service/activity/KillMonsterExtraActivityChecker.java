package com.camelgames.slg.gmtools.service.activity;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.dom4j.Document;
import org.dom4j.Element;

import com.camelgames.slg.gmtools.bean.Activity.ActivityInfo;
import com.camelgames.superkingserver.configs.Row;
import com.camelgames.superkingserver.configs.Sheet;

public class KillMonsterExtraActivityChecker implements ActivityChecker {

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
        List<Integer> levelList = new ArrayList<Integer>();
        for (int i = 0; i < sheet.rows.size(); i++) {
            Row row = sheet.rows.get(i);
            int minLevel = row.getCellByName("min_lv").getInt(0);
            int maxLevel =row.getCellByName("max_lv").getInt(0);
            
            for (int j = 1; j <= 3; j++) {
                if (!StringUtils.isEmpty(row.getCellByName("Reward" + j).getString("")) && !StringUtils.isEmpty(row.getCellByName("Count" + j).getString())) {
                    checkRewardPools(i+1, j, row.getCellByName("Reward" + j).getString(""));
                    checkRewardPoolCount(i+1, j, row.getCellByName("Count" + j).getString(""));
                }
            }            
          
        }

    }
    
    private void checkRewardPools(int row,int num, String rewardPoolStr) throws Exception {
        if (StringUtils.isEmpty(rewardPoolStr)) {
            return;
        }
        String[] rewardsP = rewardPoolStr.split(";");
        int totalPoint = 0;
        for (String rewards : rewardsP) {
            if (StringUtils.isEmpty(rewards)) {
                continue;
            }
            String[] str = rewards.split(",");
            if (str.length != 4) {
                throw new Exception("parse packs error: row =" + row + " reward pool " + num + " error: " + rewards);
            }
            totalPoint = totalPoint + Integer.parseInt(str[3]);

        }
        if (totalPoint != 10000) {
            throw new Exception("parse packs error: id =" + row + " reward pool  " + num + "  error: the total point !=10000");
        }

    }
    private void checkRewardPoolCount(int row, int num, String countStr) throws Exception {
        if (StringUtils.isEmpty(countStr)) {
            return;
        }
        String[] rewardsP = countStr.split(";");
        int totalPoint = 0;
        for (String rewards : rewardsP) {
            if (StringUtils.isEmpty(rewards)) {
                continue;
            }
            String[] str = rewards.split(",");
            if (str.length != 2) {
                throw new Exception("parse packs error: row =" + row + " reward count " + num + " error: " + rewards);
            }
            totalPoint = totalPoint + Integer.parseInt(str[1]);

        }
        if (totalPoint != 10000) {
            throw new Exception("parse packs error: row =" + row + " reward count " + num + "  error: the total point !=10000");
        }

    }
}
