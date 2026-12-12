package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAlliVsHistoryInfo extends MessageBase {

    @MessageField(name = "wi")
    public Integer warIndex; // 第N赛季

    @MessageField(name = "a")
    public ViewAlliance alliance; // 冠军联盟的数据

    @MessageField(name = "ws")
    public Integer warStage; // 0:初赛，32：32强 16:16强 8:8强 4:4强 2:2强 1:冠军

    @MessageField(name = "wg")
    public Integer warGroup;

    @MessageField(name = "min_s")
    public Integer minServer;

    @MessageField(name = "max_s")
    public Integer maxServer;

}
