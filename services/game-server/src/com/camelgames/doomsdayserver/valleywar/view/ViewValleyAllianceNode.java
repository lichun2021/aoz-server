package com.camelgames.doomsdayserver.valleywar.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewValleyAllianceNode extends MessageBase {

    @MessageField(name = "n", comments = "node的位置标识")
    public Integer nodeId;

    @MessageField(name = "score")
    public Integer score;

}
