package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.configs.Row;
import com.google.common.collect.Lists;

public class ActivityDamageRatioCountConf {
    private List<Double> ratios;
    private List<Integer> counts;

    public ActivityDamageRatioCountConf(Element root) {
        ratios = Lists.newArrayList();
        counts = Lists.newArrayList();
        for (Element child : (List<Element>) root.elements()) {
            Row row = new Row(child);
            String s = row.getCellByName("minDamage").getString();
            if (StringUtils.isEmpty(s)) {
                break;
            }
            int damage = Integer.parseInt(s);
            int count = row.getCellByName("rewardCount").getInt(0);
            double damageRatio = damage / 1000.0;
            Assertion.isTrue(damageRatio >= 0 && damageRatio <= 1.0, "damage error!row=%s", row.toString());
            if (ratios.size() > 0) {
                Assertion.isTrue(damageRatio >= ratios.get(ratios.size() - 1), "damage error! lastDamage=%d, currentDamage = %d",
                        ratios.get(ratios.size() - 1), damageRatio);
            }
            ratios.add(damageRatio);
            counts.add(count);
        }
    }

    public int getRewardCount(double ratio) {
        int count = 0;
        for (int i = 0; i < ratios.size(); ++i) {
            if (ratio >= ratios.get(i)) {
                count = counts.get(i);
            } else {
                break;
            }
        }
        return count;
    }
}
