package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.HashMap;
import java.util.Map;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewSuperAttribute extends MessageBase implements Comparable<ViewSuperAttribute> {
    @MessageField(name="id", comments="超凡属性在xml配置中的id")
    public int id;
    
    @MessageField(name="last", comments="上一次重铸到的超凡属性的id，0表示没有上一次重铸")
    public int lastId;
    
    @MessageField(name="lv", comments="超凡属性的等级")
    public int level;
    
    @MessageField(name="exp", comments="超凡属性当前等级的经验值")
    public int exp;
    
    public ViewSuperAttribute() {}
    public ViewSuperAttribute(int id, int lastId, int level, int exp) {
        this.id = id;
        this.lastId = lastId;
        this.level = level;
        this.exp = exp;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public void setLastId(int lastId) {
        this.lastId = lastId;
    }
    
    public void setLevel(int level) {
        this.level = level;
    }
    
    public void setExp(int exp) {
        this.exp = exp;
    }
    
    public String toString() {
        Map<String, Object> map = new HashMap<>();
        map.put("id", id);
        map.put("last", lastId);
        map.put("lv", level);
        map.put("exp", exp);
        return JSON.toJSONString(map);
    }
    
    public void extractFromJSONString(String s) {
        JSONObject  jsonObject = JSONObject.parseObject(s);
        this.id = jsonObject.getInteger("id");
        this.lastId = jsonObject.getInteger("last");
        this.level = jsonObject.getInteger("lv");
        this.exp = jsonObject.getInteger("exp");
    }

    @Override
    public int compareTo(ViewSuperAttribute o) {
        return this.id - o.id;
    }


}
