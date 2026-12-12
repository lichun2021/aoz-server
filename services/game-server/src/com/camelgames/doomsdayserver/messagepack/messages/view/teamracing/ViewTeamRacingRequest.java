package com.camelgames.doomsdayserver.messagepack.messages.view.teamracing;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

/**
 * @Title: ViewTeamRacingRequest
 * @ClassName: com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamRacingRequest.java
 * @Description: 申请数据条目对象
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-07-16
 */
public class ViewTeamRacingRequest extends MessageBase {

    @MessageField(name = "id", comments = "数据id")
    public long id;

    @MessageField(name = "t_id", comments = "队伍id")
    public long teamId;

    @MessageField(name = "a_id", comments = "活动id")
    public long activityId;


    @MessageField(name = "u_id", comments = "用户id")

    public long userId;

    @MessageField(name = "t_t", comments = "请求时间戳:毫秒")
    public long reqTime;

}
