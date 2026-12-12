package com.camelgames.doomsdayserver.service;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.Rect;
import com.camelgames.doomsdayserver.GameEnums.PveBoxStatus;
import com.camelgames.doomsdayserver.bean.PveChapterNodeInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.UserPveChapter;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.PveConf;
import com.camelgames.doomsdayserver.configs.PveConf.PveLevelConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewPve;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.PveChapterNode;
import com.camelgames.doomsdayserver.world.WorldMapManager;
import com.camelgames.doomsdayserver.world.WorldMapRegion;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class UserPveChapterService {

    public static UserPveChapterService instance;

    protected GameStorageManager storageManager;

    public UserPveChapterService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createPveChapter(UserPveChapter chapter) {
        this.storageManager.create(chapter);
    }

    public void updatePveChapter(UserPveChapter chapter) {
        this.storageManager.update(chapter);
        CommonResponse.getUpdate(chapter.getUserId()).pve = this.findCurrentPveChapters(chapter.getUserId());
    }

    public List<UserPveChapter> findPveChapters(long userId) {
        return this.storageManager.query(UserPveChapter.class, userId);
    }

    public UserPveChapter findPveChapter(long userId, int gid) {
        List<UserPveChapter> chapters = this.findPveChapters(userId);
        for (UserPveChapter chapter : chapters) {
            if (chapter.getGid() == gid)
                return chapter;
        }
        return null;
    }

    public void createPveNode(PveChapterNodeInfo info) {
        this.storageManager.create(info);
    }

    public void updatePveNode(PveChapterNodeInfo info) {
        this.storageManager.update(info);
    }

    public void deletePveNode(PveChapterNodeInfo info) {
        this.storageManager.delete(info);
    }

    public PveChapterNodeInfo findPveNode(long id) {
        return this.storageManager.get(PveChapterNodeInfo.class, id);
    }

    public void deletePveNode(PveChapterNode node) {
        PveChapterNodeInfo npc = this.findPveNode(node.getInfoId());
        if (npc != null)
            this.deletePveNode(npc);
        node.delete();
    }

    public PveChapterNodeInfo createPveNode(long nodeId, int gid, int level, long userId) {
        PveChapterNodeInfo info = new PveChapterNodeInfo();
        info.setGid(gid);
        info.setLevel(level);
        info.setNodeId(nodeId);
        info.setUserId(userId);
        this.createPveNode(info);
        return info;
    }

    public void processLogin(UserInfo user) {
        checkOpenPveChaters(user.getId());
    }

    public void checkOpenPveChaters(long userId) {
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(userId);
        if (ext == null)
            return;

        Map<Integer, PveConf> confMap = ConfigManager.getInstance().getPveConfMap();
        for (PveConf conf : confMap.values()) {
            for (PveLevelConf lvlConf : conf.getLevelConfs()) {
                UserPveChapter chapter = this.findPveChapter(userId, lvlConf.getGid());
                if (chapter == null) {
                    chapter = new UserPveChapter();
                    chapter.setUserId(userId);
                    chapter.setGid(lvlConf.getGid());
                    if (ext.getPveChapters().contains(conf.getLevel())) {
                        chapter.setRewardTime(Time.nowInt());
                    }
                    this.createPveChapter(chapter);
                }
            }
        }

        boolean open = ActivityConfManager.instance.getServerLoopOpenTime() * Time.Second + GlobalConf.instance.getPveCloseTime() * Time.Day > Time.nowLong();
        int cityLevel = CityService.instance.getCityLevel(userId);
        if (cityLevel >= GlobalConf.instance.getPveOpenLevel() && open && !ext.isOpenPve()) {
            ext.setOpenPve(true);
            AccountExtService.instance.update(ext);
        }
    }

    public void tryUpdatePveChaptersData(long userId) {
        checkOpenPveChaters(userId);
        CommonResponse.getUpdate(userId).pve = this.findCurrentPveChapters(userId);
    }

    public ViewPve findCurrentPveChapters(long userId) {
        ViewPve pve = new ViewPve();
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(userId);
        if (ext != null && ext.isOpenPve()) {
            Map<Integer, PveConf> confMap = ConfigManager.getInstance().getPveConfMap();

            for (PveConf pveConf : confMap.values()) {
                if (ext.getPveChapters().contains(pveConf.getLevel()))
                    continue;
                List<Integer> list = Lists.newArrayList();
                for (PveLevelConf lvlConf : pveConf.getLevelConfs()) {
                    UserPveChapter chapter = this.findPveChapter(userId, lvlConf.getGid());
                    list.add(lvlConf.getGid());
                    list.add(chapter.isReward() ? PveBoxStatus.Finish.id() : PveBoxStatus.Wait.id());
                }
                for (int index = 0; index < list.size(); index += 2) {
                    if (list.get(index + 1) == PveBoxStatus.Wait.id()) {
                        list.set(index + 1, PveBoxStatus.Fight.id());
                        break;
                    }
                }
                pve.data = list;
                break;
            }
        }
        if (getPveTip(userId)) {
            pve.pveTip = 1;
        }
        return pve;
    }

    public int attackGid(long userId) {
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(userId);
        if (ext != null && ext.isOpenPve()) {
            Map<Integer, PveConf> confMap = ConfigManager.getInstance().getPveConfMap();
            for (PveConf conf : confMap.values()) {
                if (ext.getPveChapters().contains(conf.getLevel()))
                    continue;
                for (PveLevelConf lvlConf : conf.getLevelConfs()) {
                    UserPveChapter chapter = this.findPveChapter(userId, lvlConf.getGid());
                    if (chapter.isReward())
                        continue;
                    return lvlConf.getGid();
                }
                return 0;
            }
        }
        return 0;
    }

    public long findPve(UserInfo user) {
        int maxdistince = 30;

        final long cityNode = user.getCityNodeId();
        int x = MapNode.idToX(cityNode);
        int y = MapNode.idToY(cityNode);

        List<Long> distance6 = Lists.newArrayList();
        List<Long> distance4 = Lists.newArrayList();
        List<Long> pves = Lists.newArrayList();
        for (int newX = Math.max(1, x - maxdistince); newX < Math.min(x + maxdistince, WorldMapManager.instance.getMapWidth()); newX++) {
            for (int newY = Math.max(1, y - maxdistince); newY < Math.min(y + maxdistince, WorldMapManager.instance.getMapHeight()); newY++) {
                long nodeId = MapNode.toId(newX, newY);
                MapNode node = MapNodeManager.getInstance().getMapNodeRead(nodeId);
                if (node != null && node.isPveChapterNode()) {
                    pves.add(node.getId());
                }
                Rect rect = WorldMapManager.instance.getRectInt(GlobalType.mapNpc8.id(), 0, nodeId);
                if (WorldMapManager.instance.isClearRect(rect) && !rect.isIntersect(WorldMapManager.instance.getBlacklandRect())) {
                    if (MapNode.distance(nodeId, cityNode) >= 5) {
                        distance6.add(nodeId);
                    } else {
                        distance4.add(nodeId);
                    }
                }
            }
        }

        long destNodeId = -1;
        if (destNodeId < 0 && pves.size() > 0) {
            Collections.sort(pves, new Comparator<Long>() {
                @Override
                public int compare(Long o1, Long o2) {
                    double d1 = MapNode.distance(o1, cityNode);
                    double d2 = MapNode.distance(o2, cityNode);
                    return Double.compare(d1, d2);
                }
            });
            destNodeId = pves.get(0);
        }
        if (destNodeId < 0 && distance6.size() > 0) {
            Collections.sort(distance6, new Comparator<Long>() {
                @Override
                public int compare(Long o1, Long o2) {
                    double d1 = MapNode.distance(o1, cityNode);
                    double d2 = MapNode.distance(o2, cityNode);
                    return Double.compare(d1, d2);
                }
            });
            destNodeId = distance6.get(0);
            WorldMapRegion.createPveChapterNode(destNodeId, GlobalType.mapNpc8.id(), 0, user.getId());
        }
        if (destNodeId < 0 && distance4.size() > 0) {
            Collections.sort(distance4, new Comparator<Long>() {
                @Override
                public int compare(Long o1, Long o2) {
                    double d1 = MapNode.distance(o1, cityNode);
                    double d2 = MapNode.distance(o2, cityNode);
                    return Double.compare(d1, d2);
                }
            });
            destNodeId = distance4.get(0);
            WorldMapRegion.createPveChapterNode(destNodeId, GlobalType.mapNpc8.id(), 0, user.getId());
        }
        return destNodeId;
    }

    public boolean getPveTip(long userId) {
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(userId);
        if (ext == null || ext.isPveTip())
            return false;
        return true;
    }

}
