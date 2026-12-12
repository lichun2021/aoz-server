package com.camelgames.doomsdayserver.rpc;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.alibaba.fastjson.annotation.JSONField;
import com.camelgames.tools.Time;
import com.camelgames.tools.tuple.Tuple2;
import com.camelgames.tools.tuple.Tuples;
import com.google.common.collect.Maps;

public class StackMonitor implements Serializable {

    private static final long serialVersionUID = -6046335111944522785L;

    @JSONField(name = "u")
    private long userId;

    /**
     * Map<StackName, Tuple2<Stack执行时间, Stack执行次数>>
     */
    @JSONField(name = "s")
    private Map<String, Tuple2<Long, Integer>> times = Maps.newHashMap();

    @JSONField(serialize = false, deserialize = false)
    private long beginTime; // 统计的开始时间

    @JSONField(serialize = false, deserialize = false)
    private long endTime;// 统计的结束时间

    public static StackMonitor of(long userId) {
        StackMonitor s = new StackMonitor();
        s.userId = userId;
        s.beginTime = Time.nowLong();
        s.endTime = Time.nowLong();
        return s;
    }

    private StackMonitor() {

    }

    public void log(String stackKey) {
        long useTime = Time.nowLong() - this.endTime;
        Tuple2<Long, Integer> t = this.times.get(stackKey);
        if (t == null) {
            this.times.put(stackKey, Tuples.of(useTime, 1));
        } else {
            this.times.put(stackKey, Tuples.of(t.getV1() + useTime, t.getV2() + 1));
        }

        this.endTime = Time.nowLong();
    }

    public void end() {
        this.endTime = Time.nowLong();

        List<String> less100ms = this.times.entrySet().stream().filter(l -> l.getValue().getV1() <= 100).map(l -> l.getKey()).collect(Collectors.toList());
        less100ms.forEach(l -> this.times.remove(l));
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public Map<String, Tuple2<Long, Integer>> getTimes() {
        return times;
    }

    public void setTimes(Map<String, Tuple2<Long, Integer>> times) {
        this.times = times;
    }

    public long getBeginTime() {
        return beginTime;
    }

    public void setBeginTime(long beginTime) {
        this.beginTime = beginTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    @JSONField(name = "t")
    public long getStackTime() {
        return this.endTime - this.beginTime;
    }

}
