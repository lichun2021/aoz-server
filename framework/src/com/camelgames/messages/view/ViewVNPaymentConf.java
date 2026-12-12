package com.camelgames.messages.view;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewVNPaymentConf   extends MessageBase implements Serializable {
    /**
     * 
     */
    private static final long serialVersionUID = -7226370151232021982L;
    @MessageField(name = "gid")
    public int gid;
    public String paymentChannel;
    @MessageField(name = "pid")
    public String productId;
    @MessageField(name = "p")
    public float price;
    @MessageField(name = "rp")
    public float rmbPrice;
    @MessageField(name = "t")
    public int type;
    @MessageField(name = "name")
    public String name;
    @MessageField(name = "icon")
    public String icon;
    
    @MessageField(name = "mojo")
    public int mojo;
    
    @MessageField(name = "rwd")
    public List<Map<String,Integer>> rewards;
    
    public Map<String,Object> toMap(){
        Map<String,Object> rmap = new HashMap<String,Object>();
        rmap.put("sku", String.valueOf(gid));
        rmap.put("price", String.valueOf(price));
        if(StringUtils.isEmpty(name)) {
            rmap.put("name", String.valueOf("$"+ price));   
        }else {
            rmap.put("name", name);   
        }       
        rmap.put("rwd", rewards);
        return rmap;
    }
    }
