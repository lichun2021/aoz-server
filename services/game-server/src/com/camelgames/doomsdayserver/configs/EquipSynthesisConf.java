package com.camelgames.doomsdayserver.configs;

import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class EquipSynthesisConf extends MessageBase {

    int gid;
    List<Integer> materials = Lists.newArrayList();
    List<Reward> preBuildingData = Lists.newArrayList();
    int time;
    int type = 0;
    int resourceCost;
    int resourceReturn;

    public void init(Row row) {
        this.gid = row.getCellByName("gid").getInt();
        for (int i = 1; i <= 6; i++) {
            int id = row.getCellByName("material" + i).getInt(0);
            if (id != 0)
                this.materials.add(id);
            
            int count = row.getCellByName("count" + i).getInt(0);
            if (count != 0) {
                this.materials.add(count);
            }
        }

        String preBuildStr = row.getCellByName("preBuilding").getString();
        if (StringUtil.isNullOrTrimEmpty(preBuildStr)) {
            this.preBuildingData = Lists.newArrayList();
        } else {
            ConfUtil.parseRewardWithLevel(preBuildStr, preBuildingData);
            preBuildingData = Collections.unmodifiableList(preBuildingData);
        }
        this.time = row.getCellByName("time").getInt(0);
        Cell typeCell = row.getCellByName("type");
        if (typeCell != Cell.Null) {
            type = typeCell.getInt(0);
        }
        this.resourceCost = row.getCellByName("resourceCost").getInt(0);
        this.resourceReturn = row.getCellByName("resourceReturn").getInt(0);
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "materials")
    public List<Integer> getMaterials() {
        return materials;
    }

    @MessageField(name = "preBuildings")
    public List<Integer> getPreBuilding() {
        return GameUtility.convertRewardTypeLevelList(preBuildingData);
    }

    public List<Reward> getPreBuildingData() {
        return preBuildingData;
    }

    @MessageField(name = "time")
    public int getTime() {
        return time;
    }

    @MessageField(name = "t")
    public int getType() {
        return type;
    }
    
    @MessageField(name = "r_c")
    public int getResourceCost(){
        return resourceCost;
    }
    
    @MessageField(name = "r_r")
    public int getResourceReturn(){
        return resourceReturn;
    }

    
    public int getMaterialCount(int gid) {
        for (int idx = 0; idx < this.materials.size(); idx += 2) {
            if (this.materials.get(idx) == gid) {
                return this.materials.get(idx + 1);
            }
        }
        return 1;
    }
}
