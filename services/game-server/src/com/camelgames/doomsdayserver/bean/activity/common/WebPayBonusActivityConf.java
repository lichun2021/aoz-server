package com.camelgames.doomsdayserver.bean.activity.common;

import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.google.common.collect.Maps;
import org.dom4j.Element;

import java.util.List;
import java.util.Map;

public class WebPayBonusActivityConf extends CommonActivityConf {

    private Map<Integer, BonusConf> bonuses = Maps.newHashMap();

    @Override
    public void init() {
        parseSetting();
    }

    private void parseSetting() {
        Element root = base.getXml().getRootElement().element("setting");
        if (root == null) return;
        List<Element> childElements = root.elements();
        for (Element element : childElements) {
            Row row = new Row(element);
            boolean valid = row.getInt("switch") == 1;
            if (valid) {
                int gid = row.getInt("gid");
                String channel = row.getString("channel");
                int bouns = row.getInt("first_purchase");
                BonusConf conf = new BonusConf(gid, channel, bouns);
                bonuses.put(gid, conf);
            }
        }
    }

    public static class BonusConf {
        private int gid;
        private String channel;
        private int bonus;

        public BonusConf(int gid, String channel, int bonus) {
            this.gid = gid;
            this.channel = channel;
            this.bonus = bonus;
        }

        public int getGid() {
            return gid;
        }

        public String getChannel() {
            return channel;
        }

        public int getBonus() {
            return bonus;
        }
    }

    public Map<Integer, BonusConf> getBonuses() {
        return bonuses;
    }

    @Override
    public ActivityExhibitionItem toExhibitonItem(long userId) {
        return null;
    }
}
