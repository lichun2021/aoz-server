package com.camelgames.doomsdayserver.messagepack.messages.activity.cumulativelogin;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

import java.util.List;

/**
 * @Title: ActivityCumulativeLoginRuleMessage
 * @ClassName: com.camelgames.doomsdayserver.messagepack.messages.activity.cumulativelogin.ActivityCumulativeLoginRuleMessage.java
 * @Description: 累积登录活动规则消息
 *
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date:  20-06-30
 */
public class ActivityCumulativeLoginRuleMessage extends MessageBase {
    @MessageField(name = "d", comments = "对应的天数：从1开始")
    public int days;

    @MessageField(name = "rwd",comments = "奖励")
    public List<Reward> rewards = Lists.newArrayList();

    @MessageField(name="i1", comments = "道具底图")
    public String image1;

    @MessageField(name="i2",comments ="大背景图")
    public String image2;

    @MessageField(name="h",comments = "3d人物")
    public int hero;

    @MessageField(name="k1",comments = "标题关键字1")
    public int keyWords1;

    @MessageField(name="k2",comments = " 标题关键字2")
    public int keyWords2;

}
