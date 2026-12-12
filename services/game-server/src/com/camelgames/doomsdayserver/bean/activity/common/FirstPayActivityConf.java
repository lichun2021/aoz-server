package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.List;

import org.dom4j.Element;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserFirstPayActivity;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.service.UserFirstPayService;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;

public class FirstPayActivityConf {

    protected ActivityBaseConf base;
    private int showMojo = 999;
    private List<Reward> firstPayRewards = Lists.newArrayList();
    private int minServer = -1;
    private List<Reward> monthCardRewards = Lists.newArrayList();
    private List<Reward> fadeCardRewards = Lists.newArrayList();
    private int monthCardShowMojo;
    private int fadeCardShowMojo;

    public FirstPayActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        this.parseConstants();
    }

    private void parseConstants() {
        Element root = base.getXml().getRootElement().element("rewards");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            String s = row.getCellByName("showMojo").getString();
            if (Strings.isNullOrEmpty(s))
                return;
            showMojo = row.getCellByName("showMojo").getInt(0);

            s = row.getCellByName("reward").getString();
            if (Strings.isNullOrEmpty(s))
                return;
            ConfUtil.parseReward(s, this.firstPayRewards);
            minServer = row.getCellByName("minServer").getInt(0);
            ConfUtil.parseReward(row.getCellByName("month_card").getString(), this.monthCardRewards);
            ConfUtil.parseReward(row.getCellByName("fade_card").getString(), this.fadeCardRewards);
            
            monthCardShowMojo = row.getCellByName("month_card_showMojo").getInt(0);
            fadeCardShowMojo = row.getCellByName("fade_card_showMojo").getInt(0);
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

    public ActivityBaseConf getBase() {
        return this.base;
    }

    public int getShowMojo() {
        return showMojo;
    }

    public List<Reward> getFirstPayRewards() {
        return firstPayRewards;
    }

    public boolean isHideFirstPayAct() {
        return this.minServer > ConstantConfig.server_id;
    }

    public List<Reward> getMonthCardRewards() {
        return monthCardRewards;
    }

    public List<Reward> getFadeCardRewards() {
        return fadeCardRewards;
    }
    
    public int getMonthCardShowMojo() {
        return monthCardShowMojo;
    }

    public int getFadeCardShowMojo() {
        return fadeCardShowMojo;
    }

    public ActivityExhibitionItem toExhibitonItem(UserInfo user) {
        if (!this.base.isExhibition(user.getLanguage())) {
            return null;
        }
        UserFirstPayActivity firstPay = UserFirstPayService.instance.findFirstPay(user.getId(), this.getId());
        if (firstPay == null) {
            return null;
        }
        if (this.isHideFirstPayAct()) {
            if (firstPay.hasRewardMonthCard() && firstPay.hasRewardFadeCard()) {
                return null;
            }
        } else {
            if (firstPay.hasRewardFirstPay() && firstPay.hasRewardMonthCard() && firstPay.hasRewardFadeCard()) {
                return null;
            }
        }
        String desc = this.base.getDesc(user.getLanguage());
        String title = this.base.getTitle(user.getLanguage());
        ActivityExhibitionItem item = new ActivityExhibitionItem();
        item.background = this.base.getBackGround();
        item.icon = this.base.getIcon();
        item.id = this.getId();
        item.startTime = this.base.getBeginTime();
        item.endTime = this.base.getEndTime();
        item.desc = desc;
        item.title = title;
        item.type = this.base.getType().id();
        return item;
    }

}
