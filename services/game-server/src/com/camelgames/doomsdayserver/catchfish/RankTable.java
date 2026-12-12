package com.camelgames.doomsdayserver.catchfish;

import java.util.List;

import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

/**
 * 排行榜
 * 
 * 
 * @author liming
 * @date   2022-06-08 15:48
 */
public class RankTable<T> {

    private List<T> crossRankList = Lists.newArrayList();
    private T myCrossRank;
    private long refreshTime;
    private long timeout = 10 * Time.Second;
    
    public boolean timeout(long now) {
        return now >= refreshTime + timeout;
    }
    
    public List<T> getCrossRankList() {
        return crossRankList;
    }

    public void setCrossRankList(List<T> crossRankList) {
        this.crossRankList = crossRankList;
    }

    public T getMyCrossRank() {
        return myCrossRank;
    }

    public void setMyCrossRank(T myCrossRank) {
        this.myCrossRank = myCrossRank;
    }

    public long getRefreshTime() {
        return refreshTime;
    }

    public void setRefreshTime(long refreshTime) {
        this.refreshTime = refreshTime;
    }

    public long getTimeout() {
        return timeout;
    }

    public void setTimeout(long timeout) {
        this.timeout = timeout;
    }
}
