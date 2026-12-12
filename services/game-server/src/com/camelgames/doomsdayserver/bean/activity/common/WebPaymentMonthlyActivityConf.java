package com.camelgames.doomsdayserver.bean.activity.common;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.dom4j.Element;

import java.util.List;
import java.util.Map;

public class WebPaymentMonthlyActivityConf extends CommonActivityConf {

    private static final String LOGIN = "1000";
    private static final String PURCHASE = "2000";

    private List<Reward> loginReward = Lists.newArrayList();
    private Map<String, List<Reward>> purchaseRewardMap = Maps.newHashMap();

    @Override
    public void init() {
        parseTask();
    }

    private void parseTask() {
        Element root = base.getXml().getRootElement().element("task");
        if (root == null) return;

        List<Element> elements = root.elements();
        for (Element element : elements) {
            Row row = new Row(element);
            String order = row.getString("order");
            List<Reward> rewards = ConfUtil.parseRewardStr(row.getString("bonus_reward"));
            if (order.equals(LOGIN)) {
                loginReward = rewards;
            } else if (order.equals(PURCHASE)) {
                String[] channels = row.getCellByName("channel").getString().split(";");
                for (int index = 0; index < channels.length; index++) {
                    String channel = channels[index];
                    purchaseRewardMap.put(channel, rewards);
                }
            }
        }
    }

    public List<Reward> getLoginReward() {
        return loginReward;
    }

    public Map<String, List<Reward>> getPurchaseRewardMap() {
        return purchaseRewardMap;
    }
}
