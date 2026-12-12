package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class PacksGiftConf extends MessageBase{
    String productId;
    float price;
    int alligiftType;
    int zcoin;
    
    public void init(Row row) {
        productId = row.getCellByName("productId").getString();
        price = row.getCellByName("price").getFloat();
        alligiftType = row.getCellByName("alligift_type").getInt();
        zcoin = row.getCellByName("alligift_Zcoin").getInt();
    }
    
    @MessageField(name = "p_id")
    public String getProductId() {
        return productId;
    }
    
    @MessageField(name = "pri")
    public float getPrice() {
        return price;
    }
    
    @MessageField(name = "all_g_t")
    public int getAlligiftType() {
        return alligiftType;
    }
    
    @MessageField(name = "zcoin")
    public int getZcoin() {
        return zcoin;
    }
}
