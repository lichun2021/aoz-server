package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.List;
import java.util.Map;

import org.dom4j.Element;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class AuctionActivityConf {

    protected ActivityBaseConf base;
    protected Map<Integer, AuctionItemConf> auctionConfs = Maps.newHashMap();
    private int openLevel;

    public AuctionActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        this.parseItemConf();
        this.parseConstantConf();
    }

    @SuppressWarnings("unchecked")
    private void parseItemConf() {
        Element root = base.getXml().getRootElement().element("sell");
        if (root == null){
            return;
        }
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            AuctionItemConf conf = new AuctionItemConf();
            conf.init(row);
            this.auctionConfs.put(conf.gid, conf);
        }
    }
    
    private void parseConstantConf() {
        Element root = base.getXml().getRootElement().element("base_image");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            openLevel = row.getCellByName("openLevel").getInt();
        }
    }


    public class AuctionItemConf {
        int gid;
        String name;
        List<Reward> reward = Lists.newArrayList();
        int floorPrice;
        int buyoutPrice;
        int minAdd;
        int turn;//售卖轮次
        int turnTime;//每轮次持续分钟数

        public void init(Row row) {
            gid = row.getCellByName("gid").getInt();
            name = row.getCellByName("name").getString();
            ConfUtil.parseReward(row.getCellByName("item").getString().trim(), reward);
            floorPrice = row.getCellByName("floorPrice").getInt();
            buyoutPrice = row.getCellByName("buyoutPrice").getInt();
            minAdd = row.getCellByName("minAdd").getInt();
            turn = row.getCellByName("turn").getInt();
            turnTime = row.getCellByName("turnTime").getInt();
        }
        
        public int getGid() {
            return gid;
        }

        public void setGid(int gid) {
            this.gid = gid;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public List<Reward> getReward() {
            return reward;
        }

        public void setReward(List<Reward> reward) {
            this.reward = reward;
        }

        public int getFloorPrice() {
            return floorPrice;
        }

        public void setFloorPrice(int floorPrice) {
            this.floorPrice = floorPrice;
        }

        public int getBuyoutPrice() {
            return buyoutPrice;
        }

        public void setBuyoutPrice(int buyoutPrice) {
            this.buyoutPrice = buyoutPrice;
        }

        public int getMinAdd() {
            return minAdd;
        }

        public void setMinAdd(int minAdd) {
            this.minAdd = minAdd;
        }

        public int getTrun() {
            return turn;
        }

        public void setTrun(int trun) {
            this.turn = trun;
        }

        public int getTurnTime() {
            return turnTime;
        }

        public void setTurnTime(int turnTime) {
            this.turnTime = turnTime;
        }

    }

    public long getId() {
        return this.base.getId();
    }

    public boolean isFinished() {
        return Time.nowInt() > this.base.getEndTime();
    }

    public boolean isStarted() {
        return Time.nowInt() > this.base.getBeginTime();
    }

    public int getStartTime() {
        return this.base.getBeginTime();
    }
    
    public int getEndTime(){
        return this.base.getEndTime();
    }

    public ActivityBaseConf getBase() {
        return this.base;
    }
    
    public boolean isValid() {
        return this.getBase().isValid();
    }

    public Map<Integer, AuctionItemConf> getAuctionItemConfs() {
        return auctionConfs;
    }
    
    public AuctionItemConf getItemByGid(int gid){
        return auctionConfs.get(gid);
    }
    
    public int getOpenLevel() {
        return openLevel;
    }

    public void setOpenLevel(int openLevel) {
        this.openLevel = openLevel;
    }
}
