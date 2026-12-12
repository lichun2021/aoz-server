package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ReportAllianceInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleReplayLevelInfo;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.google.common.collect.Lists;

public class ViewCrossWarShareReportSnap extends MessageBase {

    @MessageField(name = "info")
    public ReportAllianceInfo info;

    @MessageField(name = "users")
    public List<ViewUserSimple> users = Lists.newArrayList();

    @MessageField(name = "levels")
    public List<ViewAlliBattleReplayLevelInfo> levels = Lists.newArrayList();

    @MessageField(name = "frameTime")
    public Float frameTime;

    @MessageField(name = "tot")
    public Integer totalTime;

    @MessageField(name = "wt")
    public Integer warType; // 0跨服战,1联盟副本

}
