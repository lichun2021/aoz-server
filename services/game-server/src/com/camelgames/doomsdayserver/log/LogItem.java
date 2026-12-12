package com.camelgames.doomsdayserver.log;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;
import java.util.Map;

public class LogItem extends MessageBase {
    @MessageField(name = "id")
    public long id;
    @MessageField(name = "ty")
    public int type;
    @MessageField(name = "uid")
    public Long userId;
    @MessageField(name = "ts")
    public long timestamp;
    @MessageField(name = "t")
    public int time;
    @MessageField(name = "name")
    public String name;
    @MessageField(name = "params")
    public Map<String, String> params;
    @MessageField(name = "rew_exts")
    public Map<String, String> rewardExts;
    @MessageField(name = "rewards")
    public Map<Long, List<RewardLog>> rewards;
    @MessageField(name = "httpRequest")
    public boolean isHttpRequest;
}
