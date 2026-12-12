package com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle;

import com.camelgames.doomsdayserver.configs.AllianceWarMapConf;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewEnterAlliBattleNextConfig extends MessageBase {
    @MessageField(name = "m_cnf")
    public AllianceWarMapConf mapConf;

    @MessageField(name = "revert")
    public Boolean revert;
}
