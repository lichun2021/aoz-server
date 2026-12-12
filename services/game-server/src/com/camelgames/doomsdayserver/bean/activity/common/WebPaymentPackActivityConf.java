package com.camelgames.doomsdayserver.bean.activity.common;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.google.common.collect.Maps;
import org.dom4j.Element;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public class WebPaymentPackActivityConf extends CommonActivityConf {

    private Map<Integer, SubRewardConf> subRewardConfMap = Maps.newHashMap();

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
            SubRewardConf subRewardConf = new SubRewardConf(row);
            subRewardConfMap.put(subRewardConf.getPaymentGid(), subRewardConf);
        }
    }

    public class SubRewardConf {
        private int order;
        private int giftId;
        private List<Reward> bonusReward;
        private int paymentGid;
        private int limit;
        private String name;
        private String channel;

        public SubRewardConf(Row row) {
            this.order = row.getInt("order");
            this.giftId = row.getInt("giftID");
            this.bonusReward = Collections.unmodifiableList(ConfUtil.parseRewardStr(row.getString("bonus_reward")));
            this.paymentGid = row.getInt("gId");
            this.name = row.getString("giftname");
            this.limit = row.getInt("limit");
            this.channel = row.getString("channel");
        }

        public int getOrder() {
            return order;
        }

        public int getGiftId() {
            return giftId;
        }

        public List<Reward> getBonusReward() {
            return bonusReward;
        }

        public int getPaymentGid() {
            return paymentGid;
        }

        public int getLimit() {
            return limit;
        }

        public String getChannel() {
            return channel;
        }
    }

    public Map<Integer, SubRewardConf> getSubRewardConfMap() {
        return subRewardConfMap;
    }
}
