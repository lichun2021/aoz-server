package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.ViceCityWarStatus;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewViceCityWar extends MessageBase {
    @MessageField(name = "n_infos")
    public List<Long> nodeInfos;
    @MessageField(name = "s")
    public ViceCityWarStatus status;
    @MessageField(name = "tf")
    public int timeLeft;
    @MessageField(name = "occ_alls")
    public List<String> occupiedAlliances;//cityNodeid,allianceid,allianceFullname,allianceshortname,allianceFlag,cityNodeid.....
}
