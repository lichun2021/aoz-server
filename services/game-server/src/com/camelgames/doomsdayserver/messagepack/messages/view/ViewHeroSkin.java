package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.HashMap;
import java.util.Map;

public class ViewHeroSkin extends MessageBase implements ArrayView {

    @MessageField(name = "gid")
    public Integer gid;

    @MessageField(name = "h_gid")
    public Integer heroGid;

    @MessageField(name = "r")
    public Integer rank;

    public ViewHeroSkin() {}

    public String toString() {
        Map<String, Object> map = new HashMap<>();
        map.put("gid", gid);
        map.put("hgid", heroGid);
        map.put("r", rank);
        return JSON.toJSONString(map);
    }

    public void extractFromJSONString(String s) {
        JSONObject jsonObject = JSONObject.parseObject(s);
        this.gid = jsonObject.getInteger("gid");
        this.heroGid = jsonObject.getInteger("hgid");
        this.rank = jsonObject.getInteger("r");
    }

    @Override
    public Object getUniqueKey() {
        return gid;
    }
}
