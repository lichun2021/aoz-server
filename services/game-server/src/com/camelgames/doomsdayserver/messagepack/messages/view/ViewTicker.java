package com.camelgames.doomsdayserver.messagepack.messages.view;

import org.apache.commons.lang.math.RandomUtils;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewTicker extends MessageBase implements ArrayView,Comparable<ViewTicker> {

    public ViewTicker() {
        this.id = RandomUtils.nextInt();
    }
    /**
     * ID
     */
    @MessageField(name = "id")
    public int id;

    /**
     * 通知类型
     */
    @MessageField(name = "t")
    public int type;
    
    @MessageField(name = "time")
    public int time;

    @MessageField(name = "v1")
    public String value1;

    @MessageField(name = "v2")
    public String value2;

    @MessageField(name = "v3")
    public String value3;

    @MessageField(name = "v4")
    public String value4;
    
    @MessageField(name = "v5")
    public String value5;

    @MessageField(name = "v6")
    public String value6;

    @Override
    public Object getUniqueKey() {
        return this.type;
    }

    @Override
    public int compareTo(ViewTicker o) {
        return new Integer(type).compareTo(new Integer(o.type));
    }

}