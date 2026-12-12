package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.GameEnums.AllianceLogType;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAllianceLog extends MessageBase {
    @MessageField(name = "id")
    public Long id;
    @MessageField(name = "ty")
    public AllianceLogType type;
    @MessageField(name = "ti")
    public Integer time;
    @MessageField(name = "i1")
    public Integer intValue1;
    @MessageField(name = "i2")
    public Integer intValue2;
    @MessageField(name = "i3")
    public Integer intValue3;
    @MessageField(name = "i4")
    public Integer intValue4;
    @MessageField(name = "l1")
    public Long longValue1;
    @MessageField(name = "l2")
    public Long longValue2;
    @MessageField(name = "s1")
    public String stringValue1;
    @MessageField(name = "s2")
    public String stringValue2;
    @MessageField(name = "s3")
    public String stringValue3;
    @MessageField(name = "s4")
    public String stringValue4;
    @MessageField(name = "b1")
    public Boolean boolValue1;
    @MessageField(name = "pbi")
    public Long playBackId;
}
