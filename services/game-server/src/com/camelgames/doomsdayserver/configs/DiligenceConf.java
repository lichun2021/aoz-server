package com.camelgames.doomsdayserver.configs;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.DiligenceType;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class DiligenceConf extends MessageBase {

    private int id;
    private int type;
    private String icon;
    private float coe;
    private int maxnum;

    public void init(Row row) throws Exception {
        this.id = row.getCellByName("id").getInt();
        this.type = row.getCellByName("type").getInt();
        this.icon = row.getCellByName("icon").getString();
        this.maxnum = row.getCellByName("maxnum").getInt();
        this.coe = row.getCellByName("coe").getFloat();
    }
    
    @MessageField(name = "id")
    public int getId() {
        return id;
    }

    @MessageField(name = "type")
    public int getType() {
        return type;
    }
    
    @MessageField(name = "icon")
    public String getIcon() {
        return icon;
    }
    
    @MessageField(name = "coe")
    public float getCoe() {
        return coe;
    }
    
    @MessageField(name = "maxnum")
    public int getMaxnum() {
        return maxnum;
    }
    

    public DiligenceType getDiligenceType() {
        return IdEnum.get(DiligenceType.class, this.id);
    }

}
