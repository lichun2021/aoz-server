package com.camelgames.doomsdayserver.bean.activity.common;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserCumulativeLoginActivity;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.cumulativelogin.CumulativeLoginService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.dom4j.Element;

import java.util.List;
import java.util.Map;

/**
 * @ClassName CumulativeLoginConf
 * @BelongPackage com.camelgames.doomsdayserver.configs.cumulativelogin
 * @Description: 累积登录的配置类
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2020/6/29
 * @Version V1.1.0
 */
public class CumulativeLoginActivityConf {
    protected ActivityBaseConf base;
    private Map<Integer, CumulativeLoginRuleConf> ruleConfMap;

    public Map<Integer, CumulativeLoginRuleConf> getRuleConfMap() {
        return ruleConfMap;
    }

    public class CumulativeLoginRuleConf {
        private int day;
        private List<Reward> rewards = Lists.newArrayList();
        private String image1;
        private String image2;
        private int hero;
        private int keyWords1;
        private int keyWords2;

        public String getImage1() {
            return image1;
        }

        public void setImage1(String image1) {
            this.image1 = image1;
        }

        public String getImage2() {
            return image2;
        }

        public void setImage2(String image2) {
            this.image2 = image2;
        }

        public int getHero() {
            return hero;
        }

        public void setHero(int hero) {
            this.hero = hero;
        }

        public int getKeyWords1() {
            return keyWords1;
        }

        public void setKeyWords1(int keyWords1) {
            this.keyWords1 = keyWords1;
        }

        public int getKeyWords2() {
            return keyWords2;
        }

        public void setKeyWords2(int keyWords2) {
            this.keyWords2 = keyWords2;
        }

        public int getDay() {
            return day;
        }

        public void setDay(int day) {
            this.day = day;
        }

        public List<Reward> getRewards() {
            return rewards;
        }

        public void setRewards(List<Reward> rewards) {
            this.rewards = rewards;
        }
    }

    public CumulativeLoginActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        parseConf();
    }

    private void parseConf() {
        Element root = base.getXml().getRootElement().element("data");
        ruleConfMap = Maps.newHashMap();
        List<Element> childElements = root.elements();
        CumulativeLoginRuleConf ruleConf;
        Row row;
        for (Element child : childElements) {
            ruleConf = new CumulativeLoginRuleConf();
            row = new Row(child);
            ruleConf.day = row.getInt("days");
            ruleConf.hero = row.getInt("hero");
            ruleConf.image1 = row.getString("image1");
            ruleConf.image2 = row.getString("image2");
            ruleConf.keyWords1 = row.getInt("keyWords1");
            ruleConf.keyWords2 = row.getInt("keyWords2");

            String rewardStr = row.getString("rewards");
            ruleConf.rewards = ConfUtil.parseRewardStr(rewardStr);
            ruleConfMap.put(ruleConf.day, ruleConf);
        }
    }

    public ActivityExhibitionItem toExhibitonItem(long userId){
        UserInfo user = AccountService.instance.getUserInfo(userId);
        UserCumulativeLoginActivity userCumulativeLoginActivity = CumulativeLoginService.instance.getUserCumulativeLoginActivity(userId, this.getId());
        if(userCumulativeLoginActivity == null){
            return null;
        }
        /*
        if(userCumulativeLoginActivity.getCumulativeDays() == this.getRuleConfMap().values().size() && !userCumulativeLoginActivity.getRewardState()){
            return null;
        }
        */
        ActivityExhibitionItem item = this.base.toExhibitonItem(user.getLanguage());
        if (item == null) {
            return null;
        }
        return item;

    }

    public long getId() {
        return base.getId();
    }

    public ActivityBaseConf getBase() {
        return base;
    }
}
