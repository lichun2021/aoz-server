package com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAlliBattleNodeContainer extends MessageBase {
    @MessageField(name = "nds")
    public List<ViewAlliBattleNodeReplayRecord> nodeList;

    @MessageField(name = "aid")
    public long allianceId;

    @MessageField(name = "wid")
    public long warId;

    @MessageField(name = "uid")
    public long userId;

    @MessageField(name = "wt")
    public Integer warType; // 0跨服战,1联盟副本

    @MessageField(name = "c_s")
    public Integer currentStage; // 当前关

    @MessageField(name = "t_s")
    public Integer totalStage; // 总关

    @MessageField(name = "mas")
    public List<ViewAlliBattleMarchReplayRecord> marches;

    // 这个镜像数据对应的帧数,也就是处理的最后一条回放的frame
    @MessageField(name = "frc")
    public int frameTime;

}
