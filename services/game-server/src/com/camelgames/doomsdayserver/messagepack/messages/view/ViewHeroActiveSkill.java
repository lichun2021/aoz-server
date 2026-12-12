package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.HashMap;
import java.util.Map;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewHeroActiveSkill extends MessageBase implements ArrayView {
    
    @MessageField(name = "id")
    public Long id;
    
    @MessageField(name = "hero_id")
    public Long heroId;

    @MessageField(name = "gid")
    public Integer gid;

    @MessageField(name = "s")
    public Integer status;

    @MessageField(name = "st")
    public Integer startTime;

    @MessageField(name = "ft")
    public Integer finishTime;
    
    @MessageField(name = "c_u_t")
    public Integer canUseTime;
    
    @MessageField(name = "lv")
    public Integer level;

    @Override
    public Object getUniqueKey() {
        return this.id;
    }
    
    public String toString() {
        Map<String, Object> map = new HashMap<>();
        map.put("id", id);
        map.put("hero_id", heroId);
        map.put("gid", gid);
        map.put("s", status);
        map.put("st", startTime);
        map.put("ft", finishTime);
        map.put("c_u_t", canUseTime);
        map.put("lv", level);
        return JSON.toJSONString(map);
    }
    
    public void extractFromJSONString(String s) {
        JSONObject  jsonObject = JSONObject.parseObject(s);
        this.id = jsonObject.getLong("id");
        this.heroId = jsonObject.getLong("hero_id");
        this.gid = jsonObject.getInteger("gid");
        this.status = jsonObject.getInteger("s");
        this.startTime = jsonObject.getInteger("st");
        this.finishTime = jsonObject.getInteger("ft");
        this.canUseTime = jsonObject.getInteger("c_u_t");
        this.level = jsonObject.getInteger("lv");
    }
}
