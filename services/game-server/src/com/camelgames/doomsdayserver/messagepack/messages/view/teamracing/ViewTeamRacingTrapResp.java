package com.camelgames.doomsdayserver.messagepack.messages.view.teamracing;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

/**
 * @ClassName ViewTeamRacingTrapResp
 * @BelongPackage com.camelgames.doomsdayserver.messagepack.messages.view.teamracing
 * @Description: 抽车返回对象
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2021/7/6
 * @Version V1.1.0
 */
public class ViewTeamRacingTrapResp extends MessageBase {
    @MessageField(name = "f_rwds", comments = "失败补偿道具列表")
    public List<Reward> failRwds = Lists.newArrayList();

    @MessageField(name = "s_rwds", comments = "抽到的车辆信息")
    public ViewTeamRacingMotor succRwds;
}
