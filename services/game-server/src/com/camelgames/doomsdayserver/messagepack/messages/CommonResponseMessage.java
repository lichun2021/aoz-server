package com.camelgames.doomsdayserver.messagepack.messages;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.conf.Conf;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCreate;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewDelete;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUpdate;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUser;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.tools.Time;

public class CommonResponseMessage extends MessageBase {

    @MessageField(name = "srv_t")
    public Integer serverTimestamp;
    @MessageField(name = "all")
    public ViewUser all;
    @MessageField(name = "update")
    public ViewUpdate update;
    @MessageField(name = "create")
    public ViewCreate create;
    @MessageField(name = "delete")
    public ViewDelete delete;
    @MessageField(name = "harvest")
    public List<Long> harvestData;

    @MessageField(name = "harvest_l", comments = "玩家收获的资源矿数据，支持多个建筑, id,gid,count,id,gid,count,......")
    public List<Long> harvestDataList;

    @MessageField(name = "rewards")
    public List<Reward> rewards;
    @MessageField(name = "conf")
    public Conf conf;
    
    

    public CommonResponseMessage() {
        serverTimestamp = (int) (Time.nowLong() / 1000);
    }

    public boolean isAllSpecified() {
        return all != null;
    }

    public ViewUser getAll() {
        if (all == null) {
            all = new ViewUser();
        }
        return all;
    }

    public ViewUpdate getUpdate() {
        if (update == null) {
            update = new ViewUpdate();
        }
        return update;
    }

    public ViewCreate getCreate() {
        if (create == null) {
            create = new ViewCreate();
        }
        return create;
    }

    public ViewDelete getDelete() {
        if (delete == null) {
            delete = new ViewDelete();
        }
        return delete;
    }

    public Conf getConf() {
        if (conf == null) {
            conf = new Conf();
        }
        return conf;
    }

    public void setAll(ViewUser all) {
        this.all = all;
    }

    public void setUpdate(ViewUpdate update) {
        this.update = update;
    }

    public void setCreate(ViewCreate create) {
        this.create = create;
    }

    public void setDelete(ViewDelete delete) {
        this.delete = delete;
    }

    public boolean isConfSpecified() {
        return conf != null;
    }

    public void setConf(Conf conf) {
        this.conf = conf;
    }

    public void setHarvestData(long buildingId, List<Integer> productions) {
        harvestData = new ArrayList<Long>();
        harvestData.add(buildingId);
        for (int data : productions) {
            harvestData.add((long) data);
        }
    }

    public void addHarvestResourceData(long buildingId, int productGid, int productCount) {
        if (this.harvestDataList == null) {
            this.harvestDataList = new ArrayList<>();
        }
        this.harvestDataList.add(buildingId);
        this.harvestDataList.add((long) productGid);
        this.harvestDataList.add((long)productCount);
    }

    public void setHarvestData(long buildingId, Map<Integer, Integer> productions) {
        harvestData = new ArrayList<Long>();
        harvestData.add(buildingId);
        for (Entry<Integer, Integer> data : productions.entrySet()) {
            harvestData.add((long) data.getKey());
            harvestData.add((long) data.getValue());
        }
    }

    public List<Reward> getRewards() {
        if (rewards == null) {
            rewards = new ArrayList<Reward>();
        }
        return rewards;
    }

    public void addRewards(List<Reward> rewards) {
        if (rewards != null) {
            this.getRewards().addAll(rewards);
        }

    }
}
