package com.camelgames.robot.fsm2.model.fsm.event;

import com.camelgames.doomsdayserver.GameEnums.BuildingOperationType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBuildingOperation;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewBuilding;
import com.camelgames.robot.configs.BuildingConf;
import com.camelgames.robot.configs.ConfigManager;
import com.camelgames.robot.configs.LandBlockConf;
import com.camelgames.robot.fsm2.model.fsm.data.Reply;
import com.camelgames.robot.fsm2.model.fsm.data.user.UserData;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class UserBuildingOperation extends UserCommand {

    private final int targetLevel = 25;
    private final int majorityCityGid = GlobalType.cityMajorCity.id();

    List<RequestMessage> requestList = Lists.newArrayList();
    Map<Integer, BuildingConf> buildingConfMap = ConfigManager.getInstance().getBuildingConfMap();
    // 本次自动所升的等级级
    Multimap<Integer, Building> buildLevelMap = ArrayListMultimap.create();
    Multimap<Integer, ViewBuilding> userBuildingMap = ArrayListMultimap.create();
    Set<Integer> usedLandIds = Sets.newHashSet();
    // public UserBuildingOperation(long id, int gid, BuildingOperationType type, int position) {
    //     this.id = id;
    //     this.gid = gid;
    //     this.type = type;
    //     this.position = position;
    // }

    @Override
    public void exec() {

    }

    @Override
    public String id() {
        return null;
    }

    @Override
    public void exec(UserData user) {
        for (ViewBuilding viewBuilding : user.getViewUser().buildings) {
            this.buildLevelMap.put(viewBuilding.gid, new Building(viewBuilding.id, viewBuilding.gid, viewBuilding.level, viewBuilding.position));
            this.userBuildingMap.put(viewBuilding.gid, viewBuilding);
            this.usedLandIds.add(viewBuilding.position);
        }
        generateRequest();
        user.addRequests(this.requestList);
    }

    private Building getBuilding(int gid) {
        return getBuildings(gid).get(0);
    }

    private List<Building> getBuildings(int gid) {
        return (List<Building>) this.buildLevelMap.get(gid);
    }

    private ViewBuilding getUserBuilding(int gid) {
        return getUserBuildings(gid).get(0);
    }

    private List<ViewBuilding> getUserBuildings(int gid) {
        return (List<ViewBuilding>) this.userBuildingMap.get(gid);
    }

    private void generateRequest() {
        if (getBuilding(majorityCityGid).level >= this.targetLevel) {
            return;
        }
        ViewBuilding viewMajorCity = getUserBuilding(majorityCityGid);
        BuildingConf majorityCityConf = buildingConfMap.get(viewMajorCity.gid);
        List<BuildingConf.BuildingLevelConf> levelConfs = majorityCityConf.getLevelConfs().subList(viewMajorCity.level + 1, this.targetLevel + 1);
        try {
            for (BuildingConf.BuildingLevelConf conf : levelConfs) {
                dealPreBuilding(conf.getPreBuilding());
                addRequest(viewMajorCity.id, viewMajorCity.gid, BuildingOperationType.upgrade, viewMajorCity.position, true);
            }
        } catch (Exception e) {
            System.err.println(requestList);
        }
    }

    private void dealPreBuilding(List<Reward> needPreBuilding) {
        for (Reward needBuilding : needPreBuilding) {
            // 处理前置条件
            int needBuildingGid = needBuilding.getId();
            if (needBuildingGid == majorityCityGid) {
                continue;
            }
            List<Building> preBuildings = getBuildings(needBuildingGid);
            if (preBuildings.isEmpty()) {
                // 之前没有建造此建筑
                List<ViewBuilding> userBuildings = getUserBuildings(needBuildingGid);
                ViewBuilding viewBuilding = new ViewBuilding();
                viewBuilding.id = 0;
                viewBuilding.gid = needBuildingGid;
                viewBuilding.level = -1;
                viewBuilding.position = 0;
                Set<Integer> buildingLandIds = getBuildingLandIds(needBuildingGid);
                for (Integer landId : buildingLandIds) {
                    if (usedLandIds.contains(landId)) {
                        continue;
                    }
                    viewBuilding.position = landId;
                    usedLandIds.add(landId);
                    break;
                }
                userBuildings.add(viewBuilding);
                preBuildings.add(new Building(viewBuilding.id, needBuildingGid, viewBuilding.level, viewBuilding.position));
            }
            Building preBuilding = preBuildings.get(0);
            int needBuildingLevel = needBuilding.getLevel();
            if (needBuildingLevel <= preBuilding.level) {
                continue;
            }
            if (preBuilding.level == -1) {
                // 新建前置建筑
                addRequest(0, needBuildingGid, BuildingOperationType.create, preBuilding.position, true);
            }
            List<BuildingConf.BuildingLevelConf> levelConfs = buildingConfMap.get(needBuildingGid).getLevelConfs().subList(Math.max(preBuilding.level, 0) + 1, needBuildingLevel + 1);
            for (BuildingConf.BuildingLevelConf conf : levelConfs) {
                dealPreBuilding(conf.getPreBuilding());
                // 升级前置建筑
                ViewBuilding preUserBuilding = getUserBuildings(needBuildingGid).get(0);
                addRequest(preUserBuilding.id, preUserBuilding.gid, BuildingOperationType.upgrade, preUserBuilding.position, true);
                preBuilding.setLevel(conf.getBuildLv());
            }
        }
    }

    private boolean isResourceBuilding(int gid) {
        return Sets.newHashSet(GlobalType.cityOilMine.id(), GlobalType.cityIronMine.id(), GlobalType.cityRareEarthMine.id(), GlobalType.cityFoodMine.id(), GlobalType.cityTrainField.id(), GlobalType.cityFirstAid.id()).contains(gid);
    }

    private void addRequest(long id, int gid, BuildingOperationType type, int position, boolean directComplete) {
        RPCBuildingOperation.Request request = new RPCBuildingOperation.Request();
        request.id = id;
        request.gid = gid;
        request.type = type;
        request.position = position;
        request.directComplete = directComplete;
        request.useMojo = false;
        requestList.add(request);
    }

    private List<Integer> getBlockLand(int buildingGid) {
        Map<Integer, LandBlockConf> landBlockConfs = ConfigManager.getInstance().getLandBlockConfs();
        List<Integer> landGidList = Lists.newArrayList();
        for (LandBlockConf landBlockConf : landBlockConfs.values()) {
            if (landBlockConf.getCheckPoint() > 0) {
                continue;
            }
            if (!landBlockConf.getBuildingList().isEmpty()) {
                if (landBlockConf.getBuildingList().contains(buildingGid)) {
                    landGidList.add(landBlockConf.getGid());
                    return landGidList;
                }
            } else {
                if (isResourceBuilding(buildingGid)) {
                    landGidList.add(landBlockConf.getGid());
                }
            }
        }
        return landGidList;
    }

    private Set<Integer> getBuildingLandIds(int buildingGid) {
        List<Integer> blockLand = getBlockLand(buildingGid);
        Set<Integer> landId = Sets.newHashSet();
        Map<Integer, LandBlockConf> landBlockConfs = ConfigManager.getInstance().getLandBlockConfs();
        for (Integer gid : blockLand) {
            landId.addAll(landBlockConfs.get(gid).getPosList());
        }
        return landId;
    }

    private static class Building {
        private final long id;
        private final int gid;
        private int level;
        private final int position;

        public Building(long id, int gid, int level, int position) {
            this.id = id;
            this.gid = gid;
            this.level = level;
            this.position = position;
        }

        public long getId() {
            return id;
        }

        public int getGid() {
            return gid;
        }

        public void setLevel(int level) {
            this.level = level;
        }

        public int getLevel() {
            return level;
        }

        public int getPosition() {
            return position;
        }
    }

    public Reply reply(String message, Class extraCommand) {
        return new Reply(this.getClass(), extraCommand, message);
    }
}
