package com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle;

import java.util.List;

import com.camelgames.doomsdayserver.configs.AllianceWarMapConf;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAlliBattleReplayLevelInfo extends MessageBase {
    @MessageField(name = "config")
    public AllianceWarMapConf configs;

    @MessageField(name = "revert")
    public Boolean revert;

    @MessageField(name = "initialData")
    public ViewAlliBattleNodeContainer initialData;

    @MessageField(name = "updates")
    public List<ViewAlliBattleUpdateDataReplayRecord> upates;

    @MessageField(name = "stf")
    public int startFrame;

    @MessageField(name = "etf")
    public int endFrame;

}
