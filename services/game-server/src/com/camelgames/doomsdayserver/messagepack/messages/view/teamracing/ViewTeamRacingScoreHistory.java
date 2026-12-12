package com.camelgames.doomsdayserver.messagepack.messages.view.teamracing;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

/**
 * @ClassName ViewTeamRacingScoreHistory
 * @BelongPackage com.camelgames.doomsdayserver.messagepack.messages.view.teamracing
 * @Description: 得分历史
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2021/7/6
 * @Version V1.1.0
 */
public class ViewTeamRacingScoreHistory extends MessageBase {

    @MessageField(name = "r_i", comments = "第几次")
    public int runIdx;

    @MessageField(name = "r_s", comments = "本次分值")
    public int runScore;
}
