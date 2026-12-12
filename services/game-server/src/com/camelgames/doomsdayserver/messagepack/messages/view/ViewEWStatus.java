package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewEWStatus extends MessageBase {

    @MessageField(name = "w", client = false)
    public Long warId;

    @MessageField(name = "s", client = false)
    public Integer warStatus; // 0:等待第一阶段战斗 1:第一阶段战斗中 2:等待第二阶段战斗 3:第二阶段战斗中
                              // 4:等待第三阶段战斗 5:第三阶段战斗中 6:第三阶段战斗结束

    @MessageField(name = "t")
    public Integer timeLeft;

    @MessageField(name = "j", client = false)
    public Integer join; // 0:不在战场 1:在战场

    @MessageField(name = "et", client = false)
    public Integer endTime;

    @MessageField(name = "sv", client = false)
    public Integer serverId;

    @MessageField(name = "fj")
    public Integer freeJoin;

    @MessageField(name = "ai", client = false)
    public Long activityId;

    @MessageField(name = "ait", client = false)
    public Integer activityFinishTime;

    @MessageField(name = "wt", client = false)
    public Integer warType; // 0:充能中 1:季前赛 2:初赛 3:决赛

    @MessageField(name = "si")
    public Long seasonIdx; // 第N赛季

    @MessageField(name = "li")
    public Long loopIdx; // 第N轮比赛

    @MessageField(name = "bi")
    public Integer battleIdx; // 第N场比赛

}
