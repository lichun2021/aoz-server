package com.camelgames.doomsdayserver.configs.fourthanniversary;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public class FourthAnniversaryAnnalsConf extends CommonActivityConf {

    // 文本描述
    private static final String idx_text = "text";
    // 背景图等通用配置
    private static final String idx_base_image = "base_image";
    // 年报内容项目
    private static final String idx_task = "task";
    // 分享年报后给玩家奖励
    private List<Reward> shareAnnalsRewards = Lists.newArrayList();
    // 年报内容
    private Map<Integer, AnnalsItemConf> annalsItemConfMap = Maps.newTreeMap();
    // 主城等级限制
    private int cityLvLimit;
    // 注册天数限制
    private long userCreateDay;
    // 分享年报可获得的积分
    private int shareScore;

    @Override
    public void init() {
        parseBaseConf();
        parseTaskConf();
    }

    private void parseBaseConf() {
        elements(idx_base_image).forEach(e -> {
            Row row = new Row(e);
            this.shareAnnalsRewards = ConfUtil.parseRewardStr(row.getCellByName("rewards").getString());
            this.userCreateDay = row.getCellByName("createTime").getInt();
            this.cityLvLimit = row.getCellByName("cityLevel").getInt();
            this.shareScore = row.getCellByName("shareScore").getInt();
        });
    }

    private void parseTaskConf() {
        Map<Integer, AnnalsItemConf> itemConfMap = Maps.newTreeMap();
        elements(idx_task).forEach( e -> {
            AnnalsItemConf conf = new AnnalsItemConf(new Row(e));
            itemConfMap.put(conf.id, conf);
        });
        this.annalsItemConfMap = itemConfMap;
    }

    public List<Reward> getShareAnnalsRewards() {
        return shareAnnalsRewards;
    }

    public Map<Integer, AnnalsItemConf> getAnnalsItemConfMap() {
        return annalsItemConfMap;
    }

    public Collection<AnnalsItemConf> getAnnalsItemConfList() {
        return annalsItemConfMap.values();
    }

    public int getCityLvLimit() {
        return cityLvLimit;
    }

    public long getUserCreateDay() {
        return userCreateDay;
    }

    public int getShareScore() {
        return shareScore;
    }

    // 年报内容项
    public static class AnnalsItemConf {
        private final int id;
        private final int order;

        public AnnalsItemConf(Row row) {
            this.id = row.getCellByName("id").getInt();
            this.order = row.getCellByName("orderId").getInt();
        }

        public int getId() {
            return id;
        }

        public int getOrder() {
            return order;
        }
    }
}
