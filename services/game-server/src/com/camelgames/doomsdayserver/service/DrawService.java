package com.camelgames.doomsdayserver.service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Random;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameEnums.DrawType;
import com.camelgames.doomsdayserver.bean.UserDrawInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.DrawLuckyConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewDrawItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class DrawService {

    public static DrawService instance;

    protected GameStorageManager storageManager;

    public DrawService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserDrawInfo userDrawInfo) {
        this.storageManager.create(userDrawInfo);
    }

    public void update(UserDrawInfo userDrawInfo) {
        this.storageManager.update(userDrawInfo);

        CommonResponse.getUpdate(userDrawInfo.getUserId()).drawStatus = this.getDrawStatus(userDrawInfo.getUserId());
    }

    public void delete(UserDrawInfo userDrawInfo) {
        this.storageManager.delete(userDrawInfo);
    }

    public UserDrawInfo findUserDrawInfo(long userId) {
        return this.storageManager.getCross(UserDrawInfo.class, userId);
    }

    public void processLogin(UserInfo user) {
        UserDrawInfo draw = this.findUserDrawInfo(user.getId());
        if (draw == null) {
            draw = new UserDrawInfo();
            draw.setUserId(user.getId());
            draw.refresh();
            this.create(draw);
        } else {
            if (draw.getDrawType() == DrawType.Boom && !Time.isSameDay(Time.nowLong(), draw.getLastRefreshTime())) {
                draw.refresh();
                this.update(draw);
            }
        }
    }

    public void updateLastRefreshTime(long userId, int cityLevel) {
        UserDrawInfo draw = this.findUserDrawInfo(userId);
        if (draw != null && cityLevel == GlobalConf.instance.getDrawCityLevel()) {
            draw.setLastRefreshTime(Time.nowLong());
            this.update(draw);
        }
    }

    public int getDrawStatus(long userId) {
        int status = 0;
        int cityLevel = CityService.instance.getCityLevel(userId);
        if (cityLevel >= GlobalConf.instance.getDrawCityLevel()) {
            UserDrawInfo draw = this.findUserDrawInfo(userId);
            status = draw != null && draw.getLuckyTake().size() > 0 ? 2 : 1;
        }
        return status;
    }

    /**
     * 已经抽取的幸运抽奖
     */
    public List<ViewDrawItem> getLuckyTake(UserDrawInfo draw) {
        List<ViewDrawItem> luckyTake = Lists.newArrayList();
        for (Entry<Integer, Integer> ent : draw.getLuckyTake().entrySet()) {
            DrawLuckyConf conf = ConfigManager.getInstance().getDrawLuckyConfMap().get(ent.getValue());

            ViewDrawItem view = new ViewDrawItem();
            view.id = conf.getId();
            view.gid = conf.getGid();
            view.level = conf.getLevel();
            view.count = conf.getCount();
            view.pos = ent.getKey();
            view.take = draw.hasTakeLucky(conf.getId());

            luckyTake.add(view);
        }
        return luckyTake;
    }

    /**
     * 已经抽取的抽卡抽奖
     */
    public List<ViewDrawItem> getDivineTake(UserDrawInfo draw) {
        Map<Integer, Integer> stepMap = Maps.newHashMap();
        int step = 0;
        for (Entry<Integer, Integer> ent : draw.getDivineTake().entrySet()) {
            step += 1;
            stepMap.put(ent.getValue(), step);
        }

        Map<Integer, Integer> critRateMap = this.getDivineCritRateMap(Lists.newArrayList(draw.getDivineTake().values()));

        List<ViewDrawItem> divineTake = Lists.newArrayList();
        for (Entry<Integer, Integer> ent : draw.getDivineTake().entrySet()) {
            DrawLuckyConf conf = ConfigManager.getInstance().getDrawDivineConfMap().get(ent.getValue());

            ViewDrawItem view = new ViewDrawItem();
            view.id = conf.getId();
            view.gid = conf.getGid();
            view.level = conf.getLevel();
            view.count = conf.getCount();
            view.pos = ent.getKey();
            view.take = draw.hasTakeDivine(conf.getId());
            if (stepMap.containsKey(conf.getId()))
                view.step = stepMap.get(conf.getId());
            if (critRateMap.containsKey(conf.getId()))
                view.critRate = critRateMap.get(conf.getId());

            divineTake.add(view);
        }
        return divineTake;
    }

    private Map<Integer, Integer> getDivineCritRateMap(List<Integer> divineTake) {
        Map<Integer, Integer> critRateMap = Maps.newHashMap();
        List<Integer> divineTakeList = Lists.newArrayList(divineTake);
        for (int index = divineTakeList.size() - 1; index >= 0; index--) {
            int divineId = divineTakeList.get(index);
            DrawLuckyConf divineConf = ConfigManager.getInstance().getDrawDivineConfMap().get(divineId);
            if (GlobalType.isCritRate(divineConf.getGid()))
                continue;
            int critRate = 0;
            for (int j = index - 1; j >= 0; j--) {
                int itemId = divineTakeList.get(j);
                DrawLuckyConf conf = ConfigManager.getInstance().getDrawDivineConfMap().get(itemId);
                if (GlobalType.isCritRate(conf.getGid())) {
                    critRate += GlobalType.getCritRate(conf.getGid());
                } else {
                    break;
                }
            }
            if (critRate > 0)
                critRateMap.put(divineId, critRate);
        }
        return critRateMap;
    }

    /**
     * 所有的抽卡奖励数据
     */
    public List<ViewDrawItem> getDivine(UserDrawInfo draw) {
        Map<Integer, Integer> stepMap = Maps.newHashMap();
        int step = 0;
        for (Entry<Integer, Integer> ent : draw.getDivineTake().entrySet()) {
            step += 1;
            stepMap.put(ent.getValue(), step);
        }

        Map<Integer, Integer> critRateMap = this.getDivineCritRateMap(Lists.newArrayList(draw.getDivineTake().values()));

        List<Integer> divineList = Lists.newArrayList(draw.getDivine());
        Collections.shuffle(divineList, new Random(100L));

        List<ViewDrawItem> divine = Lists.newArrayList();
        for (int id : divineList) {
            DrawLuckyConf conf = ConfigManager.getInstance().getDrawDivineConfMap().get(id);

            ViewDrawItem view = new ViewDrawItem();
            view.id = conf.getId();
            view.gid = conf.getGid();
            view.level = conf.getLevel();
            view.count = conf.getCount();
            view.step = stepMap.containsKey(conf.getId()) ? stepMap.get(conf.getId()) : 0;
            if (critRateMap.containsKey(conf.getId()))
                view.critRate = critRateMap.get(conf.getId());

            divine.add(view);
        }
        return divine;
    }

}
