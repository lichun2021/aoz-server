package com.camelgames.doomsdayserver.rpc.optimize;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomInfo;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomInfoExpedition;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomInfoMerge;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewKingdomMerge;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewKingdomUser;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomService;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class QueryKingsOptimize {

    public static QueryKingsOptimize instance = new QueryKingsOptimize();

    private List<ViewKingdomUser> kings = Lists.newArrayList();
    private List<ViewKingdomMerge> mergeKings = Lists.newArrayList();

    public void onBootstrap() {
        ScheduleEventManager.instance.submitWithFixedDelay(new QueryKingsOptimizeEvent(), Time.Minute, Time.Minute * 5);
    }

    private void loadData() {
        List<ViewKingdomUser> newKings = Lists.newArrayList();
        List<ViewKingdomMerge> newMergeKings = Lists.newArrayList();
        List<KingdomInfo> kingdomInfos = KingdomService.instance.findKingdomInfos();
        for (KingdomInfo kingInfo : kingdomInfos) {
            ViewKingdomUser kingdomUser = new ViewKingdomUser();
            kingdomUser.user = ViewService.instance.createSimpleUserInfoView(kingInfo.getKingId());
            kingdomUser.kingdomMemberGid = GlobalType.kingdomKing.id();
            kingdomUser.kingdomMemberLeftTime = kingInfo.getKingTime();
            newKings.add(kingdomUser);
        }
        List<KingdomInfoExpedition> kingdomInfoExpeditions = KingdomService.instance.getStorageManager().getDbTool().queryList("select * from " + KingdomInfoExpedition.EntryTableName,
                KingdomInfoExpedition.class, new Object[] {});
        for (KingdomInfoExpedition k : kingdomInfoExpeditions) {
            ViewKingdomUser kingdomUser = new ViewKingdomUser();
            kingdomUser.user = ViewService.instance.createSimpleUserInfoView(k.getKingId());
            kingdomUser.kingdomMemberGid = GlobalType.kingdomKing.id();
            kingdomUser.kingdomMemberLeftTime = k.getKingTime();
            newKings.add(kingdomUser);
        }
        Collections.sort(newKings, new Comparator<ViewKingdomUser>() {
            @Override
            public int compare(ViewKingdomUser arg0, ViewKingdomUser arg1) {
                return Integer.compare(arg1.kingdomMemberLeftTime, arg0.kingdomMemberLeftTime);
            }
        });
        long index = newKings.size();
        for (ViewKingdomUser v : newKings) {
            v.i = index;
            index--;
        }

        // 查询合服的数据
        Map<Integer, ViewKingdomMerge> mergeMap = Maps.newHashMap();
        List<KingdomInfoMerge> mergeKings = KingdomService.instance.findKingdomInfoMerges();
        for (KingdomInfoMerge mk : mergeKings) {
            ViewKingdomMerge merge = mergeMap.get(mk.getMergeServerId());
            if (merge == null) {
                merge = new ViewKingdomMerge();
                merge.serverId = mk.getMergeServerId();
                mergeMap.put(mk.getMergeServerId(), merge);
            }

            ViewKingdomUser kingdomUser = new ViewKingdomUser();
            kingdomUser.user = ViewService.instance.createSimplestUserInfoView(mk.getKingId());
            if (kingdomUser.user != null) {
                kingdomUser.kingdomMemberGid = GlobalType.kingdomKing.id();
                kingdomUser.kingdomMemberLeftTime = mk.getKingTime();
                merge.list.add(kingdomUser);
            }
        }
        newMergeKings.addAll(mergeMap.values());
        for (ViewKingdomMerge mk : newMergeKings) {
            Collections.sort(mk.list, new Comparator<ViewKingdomUser>() {
                @Override
                public int compare(ViewKingdomUser arg0, ViewKingdomUser arg1) {
                    if (arg0.kingdomMemberLeftTime.intValue() == arg1.kingdomMemberLeftTime.intValue()) {
                        return Long.compare(arg0.user.id, arg1.user.id);
                    }
                    return Integer.compare(arg1.kingdomMemberLeftTime, arg0.kingdomMemberLeftTime);
                }
            });
            long idx = mk.list.size();
            for (ViewKingdomUser vku : mk.list) {
                vku.i = idx;
                idx--;
            }
        }

        this.kings = newKings;
        this.mergeKings = newMergeKings;
    }

    public List<ViewKingdomUser> getKings() {
        return kings;
    }

    public List<ViewKingdomMerge> getMergeKings() {
        return mergeKings;
    }

    public static class QueryKingsOptimizeEvent extends ScheduleEvent {

        public QueryKingsOptimizeEvent() {
            super(0);
        }

        @Override
        public void exec() {
            if (Bootstrap.isStarted()) {
                QueryKingsOptimize.instance.loadData();
            }
        }

        @Override
        public String getId() {
            return this.getClass().getSimpleName();
        }

    }

}
