package com.camelgames.activityserver.configs;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.activityserver.tool.GameUtility;

public class ActivationCodeTypeConf {
    private int codeType;
    private int exchangeCount;
    private List<Integer> serverList;
    private int userMinLevel;
    private int userMaxLevel;
    private int createMinTime;
    private int createMaxTime;
    private List<String> channel;
    private long beginTime;
    private long endTime;
    private int serise;
    private List<Integer> rewards = new ArrayList<Integer>();
    private List<String> subChannel;

    public ActivationCodeTypeConf(ResultSet rs) throws SQLException {
        this.codeType = rs.getInt("code_type");
        this.exchangeCount = rs.getInt("exchange_count");
        String serverStr = rs.getString("servers");
        if (serverStr != null && serverStr.length() > 0) {
            serverList = GameUtility.convertStringArrayToIntegerList(serverStr.split(","));
        } else {
            serverList = new ArrayList<Integer>();
        }
        this.userMinLevel = rs.getInt("min_level");
        this.userMaxLevel = rs.getInt("max_level");
        this.createMinTime = rs.getInt("earlist_create_time");
        this.createMaxTime = rs.getInt("latest_create_time");
        this.channel = new ArrayList<String>();
        String channelStr = rs.getString("channel");
        if (!StringUtils.isEmpty(channelStr)) {
            String[] arg = channelStr.split(";");
            for (String subarg : arg) {
                String[] str = subarg.split(",");
                for (String channelCode : str) {
                    if (!StringUtils.isEmpty(channelCode.trim())) {
                        this.channel.add(channelCode.trim().toLowerCase());
                    }
                }
            }
        }
        this.beginTime = rs.getLong("begin_time");
        this.endTime = rs.getLong("end_time");
        this.serise = rs.getInt("serise");
        String rewardStr = rs.getString("rewards");
        if (rewardStr != null && rewardStr.length() > 0) {
            rewards = GameUtility.convertStringArrayToIntegerList(rewardStr.trim().split(","));
        }
        this.subChannel = new ArrayList<String>();
        String subChannelStr = rs.getString("sub_channel");
        if (!StringUtils.isEmpty(subChannelStr)) {
            String[] arg = subChannelStr.split(";");
            for (String subarg : arg) {
                String[] str = subarg.split(",");
                for (String channelCode : str) {
                    if (!StringUtils.isEmpty(channelCode.trim())) {
                        this.subChannel.add(channelCode.trim().toLowerCase());
                    }
                }
            }
        }
    }

    public int getCodeType() {
        return codeType;
    }

    public int getExchangeCount() {
        return exchangeCount > 10 ? 10 : exchangeCount;
    }

    public int getUserMinLevel() {
        return userMinLevel;
    }

    public int getUserMaxLevel() {
        return userMaxLevel;
    }

    public int getCreateMinTime() {
        return createMinTime;
    }

    public int getCreateMaxTime() {
        return createMaxTime;
    }

    public List<String> getChannel() {
        return channel;
    }

    public List<String> getSubChannel() {
        return subChannel;
    }

    public long getBeginTime() {
        return beginTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public int getSerise() {
        return serise;
    }

    public boolean isValid() {
        long now = System.currentTimeMillis();
        return beginTime <= now && now < endTime;
    }

    public boolean hasChannel() {
        return channel != null && channel.size() > 0;
    }

    public boolean hasServerId(int serverId) {
        if (serverList == null || serverList.size() == 0) {
            return true;
        }
        return serverList.contains(serverId);

    }

    public List<Integer> getRewards() {
        return rewards;
    }

    public String getServers() {
        return StringUtils.join(serverList, ",");
    }

    public boolean hasSubChannel() {
        return subChannel != null && subChannel.size() > 0;
    }

    public boolean isInChannel(String channel) {
        if (this.channel.size() == 0) {
            return true;
        }
        if (channel != null && this.channel.contains(channel.toLowerCase())) {
            return true;
        }
        return false;
    }
    public boolean isInSubChannel(String channel) {
        if (this.subChannel.size() == 0) {
            return true;
        }
        if (channel != null && this.subChannel.contains(channel.toLowerCase())) {
            return true;
        }
        return false;
    }

}
