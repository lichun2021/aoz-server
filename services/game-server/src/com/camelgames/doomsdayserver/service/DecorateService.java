package com.camelgames.doomsdayserver.service;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.AchieveCate;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.Rect;
import com.camelgames.doomsdayserver.bean.DecorateBuilding;
import com.camelgames.doomsdayserver.bean.DecorateDock;
import com.camelgames.doomsdayserver.bean.DecorateItem;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.DecorateConf;
import com.camelgames.doomsdayserver.configs.DecorateConfManager;
import com.camelgames.doomsdayserver.configs.DecorateDockConf;
import com.camelgames.doomsdayserver.configs.DecorateLevelupConf;
import com.camelgames.doomsdayserver.configs.DecoratePatchConf;
import com.camelgames.doomsdayserver.configs.DecorateSuitConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewDecorateItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.Comparator;
import java.util.HashMap;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;

public class DecorateService {
    public static DecorateService instance;
    protected GameStorageManager storageManager;

    public DecorateService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(DecorateBuilding building) {
        this.storageManager.create(building);
    }

    public void update(DecorateBuilding building) {
        this.storageManager.update(building);
    }

    public void delete(DecorateBuilding building) {
        this.storageManager.delete(building);
    }

    public void create(DecorateItem item) {
        this.storageManager.create(item);
        CommonResponse.addCreateView(item.getUserId(), item.toView());
        CommonResponse.getUpdate(item.getUserId()).bDecoCanBuild = this.checkBuilding(item.getUserId());
        CommonResponse.getUpdate(item.getUserId()).bDecoCanUpgrade = this.checkUpgrade(item.getUserId());

    }

    public void update(DecorateItem item) {
        this.storageManager.update(item);
        CommonResponse.addUpdateView(item.getUserId(), item.toView());
        CommonResponse.getUpdate(item.getUserId()).bDecoCanBuild = this.checkBuilding(item.getUserId());
        CommonResponse.getUpdate(item.getUserId()).bDecoCanUpgrade = this.checkUpgrade(item.getUserId());
    }

    public void delete(DecorateItem item) {
        long userId = item.getUserId();
        this.storageManager.delete(item);
        CommonResponse.addDeleteView(item.getUserId(), ViewDecorateItem.class, item.getId());
        CommonResponse.getUpdate(userId).bDecoCanBuild = this.checkBuilding(userId);
        CommonResponse.getUpdate(userId).bDecoCanUpgrade = this.checkUpgrade(userId);
    }

    public void recordLuxury(long userId) {
        int luxury = getDecorateLuxury(userId);
        UserAchieveService.instance.recordAch(userId, AchieveCate.SilverIsland, luxury, null, null);
        UserAchieveService.instance.recordAch(userId, AchieveCate.GoldIsland, luxury, null, null);
    }

    public void processLogin(UserInfo user) {
        recordLuxury(user.getId());
    }

    public void checkInit(UserInfo user) {
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(user.getId());
        if (!ext.isInitDecorate()) {
            List<DecorateBuilding> buildings = getDecorateBuildings(user.getId());
            if (buildings == null || buildings.size() == 0) {
                Map<Integer, Integer> items = GlobalConf.instance.getDecorateInitItems();
                for (Entry<Integer, Integer> entry : items.entrySet()) {
                    RewardService.getInstance().giveReward(user, entry.getKey(), entry.getValue());
                }
                Map<Integer, List<Integer>> initBuildings = GlobalConf.instance.getDecorateInitBuildings();
                for (Entry<Integer, List<Integer>> entry : initBuildings.entrySet()) {
                    int gid = entry.getKey();
                    List<Integer> nodes = entry.getValue();
                    for (int nodeId : nodes) {
                        createBuilding(user.getId(), gid, 0, nodeId);
                    }
                }
            }
            ext.setInitDecorate(true);
            AccountExtService.instance.update(ext);
        }
    }

    public List<ViewDecorateItem> getDecorateItemsView(long userId) {
        List<DecorateItem> items = getDecorateItems(userId);
        List<ViewDecorateItem> views = Lists.newArrayList();
        if (items == null) {
            return views;
        }
        for (DecorateItem item : items) {
            views.add(item.toView());
        }
        return views;
    }

    public DecorateItem getDecorateItem(long userId, int gid, int level) {
        List<DecorateItem> items = getDecorateItems(userId);
        if (items == null) {
            return null;
        }
        for (DecorateItem item : items) {
            if (item.getGid() == gid && item.getLevel() == level) {
                return item;
            }
        }
        return null;
    }
    
    public int getDecorateItemCount(long userId, int gid) {
        int count = 0;
        List<DecorateItem> items = getDecorateItems(userId);
        if (items == null) {
            return count;
        }
        for (DecorateItem item : items) {
            if (item.getGid() == gid) {
                count++;
            }
        }
        return count;
    }
    
    public List<DecorateItem> getDecorateItems(long userId) {
        return this.storageManager.query(DecorateItem.class, userId);
    }

    public List<DecorateBuilding> getDecorateBuildings(long userId) {
        return this.storageManager.query(DecorateBuilding.class, userId);
    }
    
    public void checkOpen() {
        int openTime = ValveManager.instance.getOpenDecorate();
        if (openTime > 0) {
            Assertion.isTrue(Time.nowInt() >= openTime, RPCErrorType.ErrorDataError, "Decoraate lock! openTime {}", openTime);
        }

    }

    public void checkUnlock(long userId) {
        checkOpen();
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        Assertion.isTrue(user != null, RPCErrorType.ErrorDataError, "no worldUser id %d", userId);
        Assertion.isTrue(user.getCityLevel() >= GlobalConf.instance.getDecorateUnlockLv(),
                RPCErrorType.ErrorDataError, "Decorate lock! user %d level %d", userId, user.getCityLevel());
    }

    public DecorateBuilding getDecorateBuilding(long userId, long id) {
        List<DecorateBuilding> buildings = getDecorateBuildings(userId);
        if (buildings == null) {
            return null;
        }
        for (DecorateBuilding building : buildings) {
            if (building.getId() == id) {
                return building;
            }
        }
        return null;
    }
    
    public int getDecorateBuildingCount(long userId, int gid) {
        int count = 0;
        List<DecorateBuilding> buildings = getDecorateBuildings(userId);
        if (buildings == null) {
            return count;
        }
        for (DecorateBuilding building : buildings) {
            if (building.getGid() == gid) {
                count++;
            }
        }
        return count;
    }

    public void checkOverlap(List<DecorateBuilding> buildings, Rect rect) {

        Assertion.isTrue(
                rect.left >= 0 && rect.top <= GlobalConf.instance.getDecorateMapHeight() && rect.bottom >= 0
                        && rect.right <= GlobalConf.instance.getDecorateMapWidth(),
                RPCErrorType.ErrorDecorateBuildingOverlap, "decorate check overlap rect [%s] out map", rect.toString());
        if (buildings == null) {
            return;
        }
        for (DecorateBuilding building : buildings) {
            if (building.isInUnits()) {
                continue;
            }
            int gid = building.getGid();
            DecorateConf conf = DecorateConfManager.getDecorateConf(gid);
            int nodeId = building.getNodeId();
            Rect bRect = new Rect(DecorateBuilding.x(nodeId), DecorateBuilding.y(nodeId) + conf.getHeight(),
                    DecorateBuilding.x(nodeId) + conf.getWidth(), DecorateBuilding.y(nodeId));
            Assertion.isFalse(rect.isIntersect(bRect), RPCErrorType.ErrorDecorateBuildingOverlap,
                    "decorate check overlap rect [%s] building rect [%s]", rect.toString(), bRect.toString());
        }

        List<Integer> decoBlock = ConfigManager.getInstance().getDecoBlockConfList();
        for (int i = 0; i < decoBlock.size(); i = i + 2) {
            int left = decoBlock.get(i);
            int bottom = decoBlock.get(i + 1);
            Rect bRect = new Rect(left, bottom + 1, left + 1, bottom);
            Assertion.isFalse(rect.isIntersect(bRect), RPCErrorType.ErrorDecorateBuildingOverlap,
                    "decorate check overlap rect [%s] block [%d, %d]", rect.toString(), left, bottom);
        }
    }

    public DecorateBuilding createBuilding(long userId, int gid, int level, int nodeId) {
        DecorateBuilding building = new DecorateBuilding();
        building.setUserId(userId);
        building.setGid(gid);
        building.setLevel(level);
        building.setNodeId(nodeId);
        this.create(building);
        return building;
    }

    public int getDecoratePower(long userId) {
        List<DecorateBuilding> buildings = getDecorateBuildings(userId);
        Map<Integer, List<Integer>> powerMap = Maps.newHashMap();
        if (buildings != null) {
            for (DecorateBuilding building : buildings) {
                int gid = building.getGid();
                if (!powerMap.containsKey(gid)) {
                    powerMap.put(gid, Lists.newArrayList());
                }
                DecorateConf conf = DecorateConfManager.getDecorateConf(gid);
                if (conf.getLevels() == null || conf.getLevels().size() == 0) {
                    continue;
                }
                List<Integer> powers = powerMap.get(gid);
                DecorateLevelupConf lvConf = DecorateConfManager.getDecorateLevelupConf(gid, building.getLevel());
                powers.add(lvConf.getPower());
            }
        }
        int power = 0;
        for (Entry<Integer, List<Integer>> entry : powerMap.entrySet()) {
            int gid = entry.getKey();
            List<Integer> powers = entry.getValue();
            powers.sort(Comparator.reverseOrder());
            DecorateConf conf = DecorateConfManager.getDecorateConf(gid);
            int index = 0;
            while (index < powers.size()) {
                if (index == conf.getLimit()) {
                    break;
                }
                power += powers.get(index);
                index++;
            }
        }
        List<DecorateDock> docks = getDecorateDocks(userId);
        for (DecorateDock d : docks) {
            DecorateDockConf conf = DecorateConfManager.getDecorateDockConf(d.getGid(), d.getLevel());
            power += conf.getPower();
        }
        return power;
    }

    public int getDecorateLuxury(List<DecorateBuilding> buildings) {
        if (buildings == null) {
            return 0;
        }
        Map<Integer, List<Integer>> luxuryMap = Maps.newHashMap();
        for (DecorateBuilding building : buildings) {
            int gid = building.getGid();
            if (!luxuryMap.containsKey(gid)) {
                luxuryMap.put(gid, Lists.newArrayList());
            }
            DecorateConf conf = DecorateConfManager.getDecorateConf(gid);
            if (conf.getLevels() == null || conf.getLevels().size() == 0) {
                continue;
            }
            List<Integer> luxuries = luxuryMap.get(gid);
            DecorateLevelupConf lvConf = DecorateConfManager.getDecorateLevelupConf(gid, building.getLevel());
            luxuries.add(lvConf.getLuxury());
        }
        int luxury = 0;
        for (Entry<Integer, List<Integer>> entry : luxuryMap.entrySet()) {
            int gid = entry.getKey();
            List<Integer> luxuries = entry.getValue();
            luxuries.sort(Comparator.reverseOrder());
            DecorateConf conf = DecorateConfManager.getDecorateConf(gid);
            int index = 0;
            while (index < luxuries.size()) {
                if (index == conf.getLimit()) {
                    break;
                }
                luxury += luxuries.get(index);
                index++;
            }
        }
        return luxury;
    }
    
    public int getDecorateDockLuxury(List<DecorateDock> docks) {
        if (docks == null) {
            return 0;
        }
        int luxury = 0;
        for (DecorateDock d : docks) {
            DecorateDockConf conf = DecorateConfManager.getDecorateDockConf(d.getGid(), d.getLevel());
            luxury += conf.getLuxury();
        }
        return luxury;
    }

    public int getDecorateLuxury(long userId) {
        List<DecorateBuilding> buildings = getDecorateBuildings(userId);
        List<DecorateDock> docks = getDecorateDocks(userId);
        return getDecorateLuxury(buildings) + getDecorateDockLuxury(docks);
    }

    public List<Integer> getDecorateLevel(long userId) {
        Map<Integer, Integer> levelMap = Maps.newHashMap();
        List<DecorateBuilding> buildings = getDecorateBuildings(userId);
        for (DecorateBuilding b : buildings) {
            levelMap.put(b.getGid(), Math.max(levelMap.getOrDefault(b.getGid(), 0), b.getLevel()));
        }
        List<DecorateItem> items = getDecorateItems(userId);
        for (DecorateItem i : items) {
            levelMap.put(i.getGid(), Math.max(levelMap.getOrDefault(i.getGid(), 0), i.getLevel()));
        }
        return GameUtility.convertMapToIntList(levelMap);
    }

    public Map<Integer, Integer> getDecorateEffect(UserInfo user) {
        Map<Integer, Integer> effects = new HashMap<Integer, Integer>();
        List<DecorateBuilding> buildings = getDecorateBuildings(user.getId());
        Map<Integer, List<Integer>> levelMap = Maps.newHashMap();
        Map<Integer, Integer> baseDecoLevel = Maps.newHashMap();
        Map<Integer, Integer> unitsDecoLevel = Maps.newHashMap();
        for (DecorateBuilding building : buildings) {
            int gid = building.getGid();
            if (!levelMap.containsKey(gid)) {
                levelMap.put(gid, Lists.newArrayList());
            }
            List<Integer> levels = levelMap.get(gid);
            levels.add(building.getLevel());
            DecorateConf conf = DecorateConfManager.getDecorateConf(gid);
            if (conf.isSuit()) {
                if (conf.isSuitBase()) {
                    int level = baseDecoLevel.getOrDefault(gid, 0);
                    baseDecoLevel.put(gid, Math.max(level, building.getLevel()));
                } else {
                    int level = unitsDecoLevel.getOrDefault(gid, 0);
                    unitsDecoLevel.put(gid, Math.max(level, building.getLevel()));
                }
            }
        }
        List<DecorateItem> items = getDecorateItems(user.getId());
        for (DecorateItem item : items) {
            int gid = item.getGid();
            if (!levelMap.containsKey(gid)) {
                levelMap.put(gid, Lists.newArrayList());
            }
            List<Integer> levels = levelMap.get(gid);
            for (int i = 0; i < item.getCount(); i++) {
                levels.add(item.getLevel());
            }
            DecorateConf conf = DecorateConfManager.getDecorateConf(gid);
            if (conf.isSuit()) {
                if (conf.isSuitBase()) {
                    int level = baseDecoLevel.getOrDefault(gid, 0);
                    baseDecoLevel.put(gid, Math.max(level, item.getLevel()));
                } else {
                    int level = unitsDecoLevel.getOrDefault(gid, 0);
                    unitsDecoLevel.put(gid, Math.max(level, item.getLevel()));
                }
            }
        }
        for (Entry<Integer, List<Integer>> entry : levelMap.entrySet()) {
            int gid = entry.getKey();
            List<Integer> levels = entry.getValue();
            levels.sort(Comparator.reverseOrder());
            DecorateConf conf = DecorateConfManager.getDecorateConf(gid);
            if (conf.getLevels() == null || conf.getLevels().size() == 0) {
                continue;
            }
            int index = 0;
            while (index < levels.size()) {
                if (index == conf.getLimit()) {
                    break;
                }
                int level = levels.get(index);
                for (DecorateLevelupConf lvConf : conf.getLevels()) {
                    if (level < lvConf.getLevel()) {
                        break;
                    }
                    if (lvConf.getLevel() == level) {
                        effects = GameUtility.add(effects, GameUtility.convertIntListToMap(lvConf.getEffect()));
                    }
                    if (lvConf.getEffect1() != null) {
                        effects = GameUtility.add(effects, GameUtility.convertIntListToMap(lvConf.getEffect1()));
                    }
                }
                index++;
            }
        }
        for (int gid : baseDecoLevel.keySet()) {
            int level = baseDecoLevel.get(gid);
            DecorateConf conf = DecorateConfManager.getDecorateConf(gid);
            List<Integer> units = conf.getUnits();
            boolean bComplete = true;
            for (int uid : units) {
                if (!unitsDecoLevel.containsKey(uid)) {
                    bComplete = false;
                    break;
                }
                level = Math.min(level, unitsDecoLevel.get(uid));
            }
            if (!bComplete) {
                continue;
            }
            DecorateSuitConf suitConf = DecorateConfManager.getDecorateSuitConf(gid, level);
            if (suitConf != null) {
                effects = GameUtility.add(effects, GameUtility.convertIntListToMap(suitConf.getEffect()));
            }
        }

        List<DecorateDock> docks = getDecorateDocks(user.getId());
        for (DecorateDock d : docks) {
            List<DecorateDockConf> confs = ConfigManager.getInstance().getDecorateDockConf().get(d.getGid());
            for (int i = 0; i < confs.size(); i++) {
                DecorateDockConf conf = confs.get(i);
                if (d.getLevel() < conf.getLevel()) {
                    break;
                }
                if (d.getLevel() == conf.getLevel()) {
                    effects = GameUtility.add(effects, GameUtility.convertIntListToMap(conf.getEffect()));
                }
                if (conf.getEffect1() != null) {
                    effects = GameUtility.add(effects, GameUtility.convertIntListToMap(conf.getEffect1()));
                }
            }
        }
        return effects;
    }

    public boolean checkBuilding(long userId) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        if (user.getCityLevel() < GlobalConf.instance.getDecorateUnlockLv()) {
            return false;
        }
        List<DecorateItem> items = getDecorateItems(userId);
        if (items == null || items.size() == 0) {
            return false;
        }
        Map<Integer, List<DecorateItem>> itemMap = items.stream().collect(Collectors.groupingBy(DecorateItem::getGid));
        List<DecorateBuilding> buildings = getEffectBuildings(userId);
        Map<Integer, List<DecorateBuilding>> buildingMap = buildings.stream()
                .collect(Collectors.groupingBy(DecorateBuilding::getGid));
        for (Integer gid : itemMap.keySet()) {
            DecorateConf conf = DecorateConfManager.getDecorateConf(gid);
            if (conf.canLevelup()) {
                int limit = conf.getLimit();
                List<DecorateBuilding> bs = buildingMap.get(gid);
                if (bs == null || bs.size() < limit) {
                    return true;
                }
                List<DecorateItem> is = itemMap.get(gid);
                IntSummaryStatistics stats = is.stream().mapToInt(DecorateItem::getLevel).summaryStatistics();
                for (DecorateBuilding b : bs) {
                    if (stats.getMax() > b.getLevel()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public List<DecorateBuilding> getEffectBuildings(long userId) {
        List<DecorateBuilding> effectBuildings = Lists.newArrayList();
        List<DecorateBuilding> buildings = getDecorateBuildings(userId);
        Map<Integer, List<DecorateBuilding>> buildingMap = buildings.stream()
                .collect(Collectors.groupingBy(DecorateBuilding::getGid));
        for (int gid : buildingMap.keySet()) {
            DecorateConf conf = DecorateConfManager.getDecorateConf(gid);
            if (!conf.canLevelup()) {
                continue;
            }
            List<DecorateBuilding> bs = buildingMap.get(gid);
            bs.sort(new Comparator<DecorateBuilding>() {
                @Override
                public int compare(DecorateBuilding o1, DecorateBuilding o2) {
                    return o1.getLevel() == o2.getLevel() ? 0 : o1.getLevel() < o2.getLevel() ? 1 : -1;
                }
            });
            int index = 0;
            while (index < bs.size()) {
                if (index == conf.getLimit()) {
                    break;
                }
                DecorateBuilding b = bs.get(index);
                effectBuildings.add(b);
                index++;
            }
        }
        return effectBuildings;
    }

    public List<Integer> checkPatchCompose(long userId) {
        List<Integer> lst = Lists.newArrayList();
        List<ItemInfo> items = ItemService.instance.findByOwnerId(ItemInfo.class, userId);
        for (ItemInfo item : items) {
            if (DecorateConfManager.isDecoratePatch(item.getGid())) {
                DecoratePatchConf conf = DecorateConfManager.getDecoratePatchConf(item.getGid());
                if (item.getCount() >= conf.getQuantity()) {
                    lst.add(conf.getGid());
                }
            }
        }
        return lst;
    }
    
    public boolean checkUpgrade(long userId) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        if (user.getCityLevel() < GlobalConf.instance.getDecorateUnlockLv()) {
            return false;
        }
        List<DecorateItem> items = getDecorateItems(userId);
        if (items != null) {
            List<DecorateBuilding> buildings = getEffectBuildings(userId);
            for (DecorateBuilding building : buildings) {
                DecorateConf conf = DecorateConfManager.getDecorateConf(building.getGid());
                if (!conf.canLevelup() || building.getLevel() == conf.getMaxLevel()) {
                    continue;
                }
                DecorateLevelupConf lvConf = DecorateConfManager.getDecorateLevelupConf(building.getGid(),
                        building.getLevel());
                DecorateItem need = null;
                for (DecorateItem item : items) {
                    if (item.getGid() == building.getGid() && item.getLevel() == 0) {
                        need = item;
                        break;
                    }
                }
                if (need != null && need.getCount() >= lvConf.getCost()) {
                    LoggerService.debug("checkUpgrade user {} gid {} level {}", userId, building.getGid(), building.getLevel());
                    return true;
                }
            }
        }

        List<DecorateDock> docks = getDecorateDocks(userId);
        if (docks == null || docks.size() == 0) {
            int gid = GlobalType.decorateDock.id();
            int level = 0;
            DecorateDockConf conf = DecorateConfManager.getDecorateDockConf(gid, level);
            if (conf != null && ItemService.instance.hasEnoughItem(userId, conf.getCost(),false)) {
                LoggerService.debug("checkUpgrade dock user {} gid {} level {}", userId, conf.getGid(), 0);
                return true;
            }
        } else {
            for (DecorateDock dock : docks) {
                int level = dock.getLevel() + 1;
                DecorateDockConf conf = DecorateConfManager.getDecorateDockConf(dock.getGid(), level);
                if (conf != null && ItemService.instance.hasEnoughItem(userId, conf.getCost(), false)) {
                    LoggerService.debug("checkUpgrade dock user {} gid {} level {}", userId, conf.getGid(), dock.getLevel());
                    return true;
                }
            }
        }

        return false;
    }
    
    public List<DecorateDock> getDecorateDocks(long userId) {
        return this.storageManager.query(DecorateDock.class, userId);
    }
    
    public DecorateDock getDecorateDock(long userId, int gid) {
        List<DecorateDock> docks = this.getDecorateDocks(userId);
        for (DecorateDock d : docks) {
            if (d.getGid() == gid) {
                return d;
            }
        }
        return null;
    }

    public void create(DecorateDock dock) {
        this.storageManager.create(dock);
    }
    
    public void update(DecorateDock dock) {
        this.storageManager.update(dock);
    }

    public void delete(DecorateDock dock) {
        this.storageManager.delete(dock);
    }

    public void checkInvalidBuilding(UserInfo user, List<DecorateBuilding> buildings) {
        List<Long> bid = buildings.stream().map(b -> b.getId()).collect(Collectors.toList());
        Map<Integer, DecorateBuilding> invalidBuildings = Maps.newHashMap();
        Map<Integer, Map<Long, DecorateBuilding>> invalidUnitBuildings = Maps.newHashMap();
        for (DecorateBuilding building : buildings) {
            DecorateConf conf = DecorateConfManager.getDecorateConf(building.getGid());
            if (conf.isSuitBase() && building.isBase()) {
                boolean valid = true;
                for (long id : building.getUnits()) {
                    if (!bid.contains(id)) {
                        valid = false;
                        break;
                    }
                }
                if (!valid) {
                    invalidBuildings.put(building.getGid(), building);
                }
            }
        }
        for (DecorateBuilding building : buildings) {
            if (building.isInUnits()) {
                DecorateConf conf = DecorateConfManager.getDecorateConf(building.getGid());
                if (invalidBuildings.containsKey(conf.getSuitBaseGid())) {
                    Map<Long, DecorateBuilding> units = invalidUnitBuildings.computeIfAbsent(conf.getSuitBaseGid(), u -> Maps.newHashMap());
                    units.put(building.getId(), building);
                }
            }
        }

        for (Entry<Integer, DecorateBuilding> entrySet : invalidBuildings.entrySet()) {
            int gid = entrySet.getKey();
            DecorateBuilding baseBuilding = entrySet.getValue();
            baseBuilding.getUnits().clear();
            Map<Long, DecorateBuilding> units = invalidUnitBuildings.get(gid);
            baseBuilding.getUnits().addAll(units.keySet());
            this.update(baseBuilding);
            for (DecorateBuilding unit : units.values()) {
                unit.setBaseId(baseBuilding.getId());
                this.update(unit);
            }
        }
    }
}
