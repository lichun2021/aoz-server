package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;

import org.dom4j.Element;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserFollowCamelActivity;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.FollowCamelService;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class FollowCamelActivityConf {

    protected ActivityBaseConf base;
    protected String wechatUrl = "";
    protected String vkUrl = "";
    protected String fbUrl = "";
    protected List<FollowRewardConf> rewardConf = Lists.newArrayList();

    public FollowCamelActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        parseRewardConf();
        parseConstants();
    }

    private void parseRewardConf() {
        Element root = base.getXml().getRootElement().element("follow_reward");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            FollowRewardConf conf = new FollowRewardConf();
            conf.init(row);
            rewardConf.add(conf);
        }
    }

    private void parseConstants() {
        Element root = base.getXml().getRootElement().element("base_image");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            this.wechatUrl = row.getCellByName("wechat").getString();
            this.vkUrl = row.getCellByName("vk").getString();
            this.fbUrl = row.getCellByName("fb").getString();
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

    public class FollowRewardConf {

        int minLvl;
        int maxLvl;
        List<Reward> rewards = Lists.newArrayList();

        public void init(Row row) {
            minLvl = ConfUtil.getDataLevel(row.getCellByName("minLvl").getInt());
            maxLvl = ConfUtil.getDataLevel(row.getCellByName("maxLvl").getInt());
            rewards = ConfUtil.parseRewardStr(row.getCellByName("rewards").getString());
        }

        public int getMinLvl() {
            return minLvl;
        }

        public int getMaxLvl() {
            return maxLvl;
        }

        public List<Reward> getRewards() {
            return rewards;
        }

    }

    public ActivityExhibitionItem toExhibitonItem(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        UserFollowCamelActivity follow = FollowCamelService.instance.findFollow(user.getId(), this.getId());
        if (follow == null || follow.isReward()) {
            return null;
        }
        ActivityExhibitionItem view = this.base.toExhibitonItem(user.getLanguage());
        if (view == null) {
            return null;
        }
        return view;
    }

    public List<Reward> getReward(int cityLvl) {
        for (FollowRewardConf conf : this.rewardConf) {
            if (conf.getMinLvl() <= cityLvl && cityLvl <= conf.getMaxLvl()) {
                return conf.getRewards();
            }
        }
        return new ArrayList<Reward>();
    }

    public String getUrl(GameLanguage lang) {
        if (lang == GameLanguage.ru) {
            return this.vkUrl;
        } else if (lang == GameLanguage.zh_CN) {
            return this.wechatUrl;
        } else {
            return this.fbUrl;
        }
    }

}
