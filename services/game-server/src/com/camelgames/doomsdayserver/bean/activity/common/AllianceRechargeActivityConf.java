package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.dom4j.Element;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.google.common.collect.Maps;

public class AllianceRechargeActivityConf {

    private final String mail_title = "1";
    private final String mail_content = "2";
    
    protected ActivityBaseConf base;

    /**
     * 活动持续时间，单位秒
     */
    protected int validTime;
    protected Map<Integer,TaskRewardConf> tasks;

    public AllianceRechargeActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        parseConstants();
        parseRewardConf(); //不同奖励任务的积分配置
    }

    public long getId() {
        return base.getId();
    }
    private void parseConstants() {
        Element root = base.getXml().getRootElement().element("constants");
        Element child = (Element) root.elements().get(0);
        Row row = new Row(child);
        validTime = row.getInt("time");
        Assertion.isTrue(validTime > 0, "config error! interval must > 0!");
    }

    private void parseRewardConf() {
        Element root = base.getXml().getRootElement().element("task");
        tasks = Maps.newHashMap();
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            TaskRewardConf conf = new TaskRewardConf();
            conf.id = row.getInt("id");
            conf.count = row.getInt("count");
            conf.rewards = ConfUtil.parseRewardStr(row.getString("reward"));
            conf.rewards = Collections.unmodifiableList(conf.rewards);
            tasks.put(conf.count,conf);
        }
    }

    public class TaskRewardConf {
        protected int id;
        protected int count;
        protected List<Reward> rewards;

        public int getId() {
            return id;
        }

        public int getCount() {
            return count;
        }

        public List<Reward> getRewards() {
            return rewards;
        }

    }
    
    public ActivityBaseConf getBase() {
        return base;
    }

    public ActivityExhibitionItem toExhibitonItem(UserInfo user) {
        return null;
    }
    
    public int getValidTime() {
        return validTime;
    }

    public TaskRewardConf getTaskRewardConfByRechargeCount(int count){
        if(tasks.containsKey(count)){
            return tasks.get(count);
        }
        return null;
    }
    
    public void setValidTime(int validTime) {
        this.validTime = validTime;
    }

    public String getMailTitle(GameLanguage language) {
        return this.base.getl10nText(this.mail_title, language);
    }

    public String getMailContent(GameLanguage language,String count) {
        return this.base.getl10nText(this.mail_content, language,count,count);
    }
    public String getText(GameLanguage language) {
        return this.base.getl10nText(ActivityBaseConf.contentTextId, language);
    }

    public Map<Integer, TaskRewardConf> getTasks() {
        return tasks;
    }

}
