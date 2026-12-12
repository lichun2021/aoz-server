package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class EffectOrderConf extends MessageBase {

    private int effect;
    private int order;
    private String name;

    public void init(Row row) throws Exception {
        this.effect = row.getCellByName("effect").getInt();
        this.name = row.getCellByName("name").getString();
        this.order = row.getCellByName("order").getInt();
    }
    
    @MessageField(name = "eff")
    public int getEffect() {
        return effect;
    }
    
    @MessageField(name = "order")
    public int getOrder() {
        return order;
    }
    
    @MessageField(name = "name")
    public String getName() {
        return name;
    }
   

}
