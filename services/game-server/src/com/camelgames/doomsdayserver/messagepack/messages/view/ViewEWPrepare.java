package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewEWPrepare extends MessageBase {

    @MessageField(name = "c_l")
    public Integer currentLevel;

    @MessageField(name = "c_s")
    public Integer currentScore;

    @MessageField(name = "u_t")
    public List<ViewEWPrepareUserTask> userTasks;

    @MessageField(name = "u_s")
    public List<ViewEWPrepareAllianceScore> allianceScores;

    @MessageField(name="u_n")
    public Integer payUserNumber;

    @MessageField(name = "j_t")
    public Integer jumpType;

    @MessageField(name = "j_t_l")
    public String jumpToWebLink;
}
