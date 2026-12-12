package com.camelgames.doomsdayserver.messagepack.messages.view.teamracing;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewTeamRacingTeamLog extends MessageBase {

    @MessageField(name = "ty", comments = "日志类型, 1:创建队伍 2:加入队伍 3:离开队伍")
    public int type;

    @MessageField(name = "t", comments = "时间")
    public int time;

    @MessageField(name = "v1")
    public String v1;

    @MessageField(name = "v2")
    public String v2;

    @MessageField(name = "v3")
    public String v3;

}
