package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.List;
import java.util.Map;

import org.dom4j.Element;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class ContinuePayActivityConf {

    protected ActivityBaseConf base;
    protected Map<Integer, ContinuePayDayConf> dayConfs = Maps.newHashMap();
    protected List<AccumulatePayConf> accumulateConfs = Lists.newArrayList();
    protected boolean continuePay = false;
    protected boolean closePay = false; // false:保持原有功能，连续充值+累充 true：只保留连续充值
    
    private static final String extraText4Id = "4";
    private static final String extraText6Id = "6";
    
    public ContinuePayActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        this.parseRewardConf();
        this.parseAccumulateRewardConf();
        parseConstants();
    }

    private void parseAccumulateRewardConf() {
        Element root = base.getXml().getRootElement().element("task_2");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            AccumulatePayConf conf = new AccumulatePayConf();
            conf.init(row);
            accumulateConfs.add(conf);
        }
    }

    private void parseRewardConf() {
        Element root = base.getXml().getRootElement().element("task");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            ContinuePayDayConf conf = new ContinuePayDayConf();
            conf.init(row);
            this.dayConfs.put(conf.day, conf);
        }
    }

    private void parseConstants() {
        Element root = base.getXml().getRootElement().element("constants");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            String s = row.getCellByName("ifcontinue").getString();
            if (!Strings.isNullOrEmpty(s)) {
                continuePay = row.getCellByName("ifcontinue").getInt(0) == 1;
            }
            s = row.getCellByName("ifclose").getString();
            if (!Strings.isNullOrEmpty(s)) {
                closePay = row.getCellByName("ifclose").getInt(0) == 1;
            }
        }
    }

    public class ContinuePayDayConf {
        int day;
        int pay;
        List<Reward> reward = Lists.newArrayList();
        String textId;
        int effect;

        public void init(Row row) {
            day = row.getCellByName("day").getInt();
            pay = row.getCellByName("pay").getInt();
            ConfUtil.parseReward(row.getCellByName("reward").getString().trim(), reward);
            textId = row.getCellByName("text_id").getString();
            effect = row.getCellByName("effect").getInt(0);
        }

        public int getDay() {
            return day;
        }

        public int getPay() {
            return pay;
        }

        public List<Reward> getReward() {
            return reward;
        }

        public String getTextId() {
            return textId;
        }
        
        public int getEffect(){
            return effect;
        }

    }

    public class AccumulatePayConf {
        int rank;
        int pay;
        List<Reward> reward = Lists.newArrayList();
        String textId;
        int effect;

        public void init(Row row) {
            rank = row.getCellByName("rank").getInt();
            pay = row.getCellByName("pay").getInt();
            ConfUtil.parseReward(row.getCellByName("reward").getString().trim(), reward);
            textId = row.getCellByName("text_id").getString();
            effect = row.getCellByName("effect").getInt(0);
        }

        public int getRank() {
            return rank;
        }

        public int getPay() {
            return pay;
        }

        public List<Reward> getReward() {
            return reward;
        }

        public String getTextId() {
            return textId;
        }

        public int getEffect() {
            return effect;
        }
        
    }

    public long getId() {
        return this.base.getId();
    }

    public boolean isFinished() {
        return Time.nowInt() > this.base.getEndTime();
    }

    public boolean isStarted() {
        return Time.nowInt() > this.base.getBeginTime();
    }

    public long getStartTime() {
        return this.base.getBeginTime() * Time.Second;
    }
    
    public long getEndTime() {
        return this.base.getEndTime() * Time.Second;
    }

    public ActivityBaseConf getBase() {
        return this.base;
    }

    public Map<Integer, ContinuePayDayConf> getDayConfs() {
        return dayConfs;
    }

    public boolean isContinuePay() {
        return continuePay;
    }

    public boolean isClosePay() {
        return closePay;
    }

    public List<AccumulatePayConf> getAccumulateConfs() {
        return accumulateConfs;
    }

    
    public String getExtraText4Text(GameLanguage language) {
        return base.getl10nText(extraText4Id, language);
    }

    public String getExtraText6Text(GameLanguage language) {
        return base.getl10nText(extraText6Id, language);
    }

}
