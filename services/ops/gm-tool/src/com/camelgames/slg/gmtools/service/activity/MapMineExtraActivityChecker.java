package com.camelgames.slg.gmtools.service.activity;

import org.apache.commons.lang.StringUtils;
import org.dom4j.Document;
import org.dom4j.Element;

import com.camelgames.slg.gmtools.bean.Activity.ActivityInfo;
import com.camelgames.superkingserver.configs.Row;
import com.camelgames.superkingserver.configs.Sheet;

public class MapMineExtraActivityChecker  implements ActivityChecker {

    @Override
    public void check(int groupId, ActivityInfo activity, Document document) throws Exception {
        Element root = document.getRootElement().element("task");

        if (root == null) {
            throw new Exception("not fount text table");
        }
        Sheet sheet = null;
        try {
            sheet = Sheet.create(root);
        } catch (Exception e) {

            throw new Exception("parse packs error:" + e.getMessage(), e);
        }

        for (int i = 0; i < sheet.rows.size(); i++) {
            int totalPoint = 0;
            Row row = sheet.rows.get(i);
            String probability = row.getCellByName("probability").getString("");
            if (StringUtils.isEmpty(probability)) {
                throw new Exception("parse packs error: row " + (i + 1) + " probability is empty");
            }
            checkRewardPools(i, row.getCellByName("bonus_reward").getString(""));
            checkRewardPoolCount(i, row.getCellByName("probability").getString(""));
        }
    }
    
    
    private void checkRewardPools(int num, String rewardPoolStr) throws Exception {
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
                throw new Exception("parse packs error: row: "+num+" reward pool rewards not 4 error: " + rewards);
            }
            totalPoint = totalPoint + Integer.parseInt(str[3]);

        }
        if (totalPoint != 10000) {
            throw new Exception("parse packs error: row: "+num+" reward  pool  error: the total point !=10000");
        }

    }

    private void checkRewardPoolCount(int num, String countStr) throws Exception {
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
                throw new Exception("parse packs error: row: "+num+" reward count  error: " + rewards);
            }
            totalPoint = totalPoint + Integer.parseInt(str[1]);

        }
        if (totalPoint != 10000) {
            throw new Exception("parse packs error: row: "+num+" reward count  error: the total point !=10000");
        }

    }
}
