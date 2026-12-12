package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageAlias;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

@MessageAlias(name = "MapCityData")
public class ViewMapCity extends MessageBase {
    @MessageField(name = "id")
    public Long id;
    @MessageField(name = "name")
    public String name;
    @MessageField(name = "lv")
    public Integer level;
    @MessageField(name = "aid")
    public Long allianceId;
    @MessageField(name = "an")
    public String allianceName;
    @MessageField(name = "asn")
    public String allianceShortName;
    @MessageField(name = "sig")
    public String signature;
    @MessageField(name = "kmg")
    public Integer kingdomMemberGid;
    @MessageField(name = "queen")
    public Boolean kingdomQueen;
    @MessageField(name = "i")
    public Integer isOtherServer;
    @MessageField(name = "v_c_c_g")
    public Integer viceCityChiefGid;
    @MessageField(name = "w")
    public Integer winNum;
    @MessageField(name = "fs")
    public Integer fireworkSkin;
}
