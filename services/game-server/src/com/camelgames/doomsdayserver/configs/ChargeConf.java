package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ChargeConf extends MessageBase {

    private int gid;
    private String name;
    private int type;
    private int channels;
    private String channelsId;
    private int mojo;
    private int firstTimeMojo;
    private int eachTimeMojo;
    private float usdPrice;
    private int rmbPrice;
    private int oneDayMojo;

    public ChargeConf() {

    }

    public void init(Row row) {
        this.gid = row.getCellByName("gId").getInt(0);
        this.name = row.getCellByName("name").getString();
        this.type = row.getCellByName("type").getInt(0);
        this.channels = row.getCellByName("channels").getInt(0);
        this.channelsId = row.getCellByName("channelsId").getString();
        this.mojo = row.getCellByName("mojo").getInt(0);
        this.firstTimeMojo = row.getCellByName("firstTimeMojo").getInt(0);
        this.eachTimeMojo = row.getCellByName("eachTimeMojo").getInt(0);
        this.usdPrice = row.getCellByName("UsdPrice").getFloat();
        this.rmbPrice = row.getCellByName("rmbPrice").getInt(0);
        this.oneDayMojo = row.getCellByName("oneDayMojo").getInt(0);
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "n")
    public String getName() {
        return name;
    }

    @MessageField(name = "t")
    public int getType() {
        return type;
    }

    @MessageField(name = "c")
    public int getChannels() {
        return channels;
    }

    @MessageField(name = "cid")
    public String getChannelsId() {
        return channelsId;
    }

    @MessageField(name = "mojo")
    public int getMojo() {
        return mojo;
    }

    @MessageField(name = "ftm")
    public int getFirstTimeMojo() {
        return firstTimeMojo;
    }

    @MessageField(name = "etm")
    public int getEachTimeMojo() {
        return eachTimeMojo;
    }

    @MessageField(name = "usd")
    public float getUsdPrice() {
        return usdPrice;
    }

    @MessageField(name = "rmb")
    public int getRmbPrice() {
        return rmbPrice;
    }

    @MessageField(name = "odm")
    public int getOneDayMojo() {
        return oneDayMojo;
    }

}
