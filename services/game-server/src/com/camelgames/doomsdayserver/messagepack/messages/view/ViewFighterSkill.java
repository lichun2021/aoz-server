package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.HashMap;
import java.util.Map;

public class ViewFighterSkill extends MessageBase implements ArrayView {
    @MessageField(name = "gid")
    public int gid;
    @MessageField(name = "level")
    public int level;
    @MessageField(name = "valid")
    public boolean valid;

    @Override
    public Object getUniqueKey() {
        return gid;
    }

    public String toString() {
        Map<String, Object> map = new HashMap<>();
        map.put("gid", gid);
        map.put("lv", level);
        map.put("va", valid);
        return JSON.toJSONString(map);
    }

    public void extractFromJSONString(String s) {
        JSONObject jsonObject = JSONObject.parseObject(s);
        this.gid = jsonObject.getInteger("gid");
        this.level = jsonObject.getInteger("lv");
        this.valid = jsonObject.getBoolean("va");
    }
}
