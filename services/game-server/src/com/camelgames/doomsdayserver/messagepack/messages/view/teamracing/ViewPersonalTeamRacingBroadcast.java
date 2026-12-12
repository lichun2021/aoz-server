package com.camelgames.doomsdayserver.messagepack.messages.view.teamracing;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewPersonalTeamRacingBroadcast extends MessageBase {


    @MessageField(name = "u_n_l", comments = "用户名列表")
    public List<String> userNameList;

}
