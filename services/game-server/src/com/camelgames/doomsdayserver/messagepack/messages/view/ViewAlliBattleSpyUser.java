package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewAlliBattleSpyUser extends MessageBase {

    @MessageField(name = "user")
    public ViewUserSimple user;

    @MessageField(name = "soliders")
    public List<Integer> soliders;

}
