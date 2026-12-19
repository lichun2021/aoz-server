package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class LandBlockConf extends MessageBase {
    int gid;
    List<Integer> posList;
    List<Integer> buildingList;
    int openLevel;

    // buildingList是废墟
    boolean ruin;
    int checkPoint;
    int worldStage;

    BlockCheckPointConf checkPointConf;
    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        openLevel = ConfUtil.getDataLevel(row.getCellByName("blocklevel").getInt());
        posList = GameUtility.splitAsIntegerList(row.getCellByName("blockPosition").getString(), ",");
        buildingList = GameUtility.splitAsIntegerList(row.getCellByName("blockBuild").getString(), ",");
        worldStage = ConfUtil.getDataLevel(row.getCellByName("worldStage").getInt());

        if (isResourcePos()) {
            ruin = false;
        } else {
            Assertion.isTrue(buildingList.size() == posList.size(), "block conf error!gid=%d, pos count & building count not match!", gid);
            for (int buildingGid : buildingList) {
                Assertion.isTrue(GlobalType.isBuilding(buildingGid), "block conf error!gid=%d, building gid %d type error!", gid, buildingGid);
            }
            ruin = true;
        }
        checkPoint = row.getCellByName("checkPoint").getInt(0);
    }

    public static LandBlockConf fromJson(com.alibaba.fastjson.JSONObject obj) {
        LandBlockConf c = new LandBlockConf();
        c.gid = obj.getIntValue("gid");
        c.openLevel = obj.getIntValue("lv");
        c.checkPoint = obj.getIntValue("cp");
        c.worldStage = obj.getIntValue("ws");
        c.posList = new java.util.ArrayList<Integer>();
        com.alibaba.fastjson.JSONArray posArr = obj.getJSONArray("pos");
        if (posArr != null) {
            for (int i = 0; i < posArr.size(); i++) {
                c.posList.add(posArr.getIntValue(i));
            }
        }
        c.buildingList = new java.util.ArrayList<Integer>();
        com.alibaba.fastjson.JSONArray bArr = obj.getJSONArray("b");
        if (bArr != null) {
            for (int i = 0; i < bArr.size(); i++) {
                c.buildingList.add(bArr.getIntValue(i));
            }
        }
        c.ruin = !c.buildingList.isEmpty();
        return c;
    }

    private boolean isResourcePos() {
        int resourceCount = 0;
        for (int pos: posList) {
            if (pos >= 100) {
                resourceCount ++;
            }
        }
        Assertion.isTrue(resourceCount == 0 || resourceCount == posList.size(), "block conf error!gid=%d, not all pos are resourcepos!", gid);
        return resourceCount > 0;
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "pos")
    public List<Integer> getPosList() {
        return posList;
    }

    @MessageField(name = "b")
    public List<Integer> getBuildingList() {
        return buildingList;
    }

    @MessageField(name = "lv")
    public int getOpenLevel() {
        return openLevel;
    }

    public boolean isRuin() {
        return ruin;
    }

    @MessageField(name = "cp")
    public int getCheckPoint() {
        return checkPoint;
    }

    @MessageField(name = "ws")
    public int getWorldStage() {
        return worldStage;
    }

    public BlockCheckPointConf getCheckPointConf() {
        return checkPointConf;
    }

    public void setCheckPointConf(BlockCheckPointConf checkPointConf) {
        this.checkPointConf = checkPointConf;
    }
}
