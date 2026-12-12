package com.camelgames.doomsdayserver.service.chat;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.chat.TopicInfo;
import com.camelgames.doomsdayserver.service.ChatService;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.world.BlackListManager;
import com.google.common.collect.Lists;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ConcurrentSkipListSet;

public class WorldTopicLogger {

    private ConcurrentSkipListMap<Long, RankUnit> unitMap = new ConcurrentSkipListMap<Long, RankUnit>();

    private ConcurrentSkipListSet<RankUnit> sortSet = new ConcurrentSkipListSet<RankUnit>(new Comparator<RankUnit>() {
        @Override
        public int compare(RankUnit l1, RankUnit l2) {
            if (l1.getScore() == l2.getScore()) {
                if (l1.getId() == l2.getId())
                    return 0;
                return l1.getId() > l2.getId() ? -1 : 1;
            }
            return l1.getScore() > l2.getScore() ? -1 : 1;
        }
    });

    public synchronized void recordTopic(long id, int time) {
        RankUnit unit = unitMap.get(id);
        if (unit != null) {
            this.sortSet.remove(unit);
            this.unitMap.remove(id);
        }

        RankUnit ru = new RankUnit().setId(id).setScore(time);
        this.unitMap.put(id, ru);
        this.sortSet.add(ru);
    }

    public synchronized void remove(long id) {
        RankUnit ru = this.unitMap.get(id);
        if (ru != null) {
            this.sortSet.remove(ru);
            this.unitMap.remove(id);
        }
    }

    public List<TopicInfo> queryTop(UserInfo requestUser,  long startTime, int count) {
        int time = startTime == 0 ? Integer.MAX_VALUE : (int) startTime;

        List<TopicInfo> list = Lists.newArrayList();
        for (RankUnit ru : this.sortSet) {
            if (ru.getScore() > time)
                continue;
            if (list.size() >= count)
                break;

            TopicInfo obj = ChatService.instance.findById(TopicInfo.class, ru.getId());
            if (obj == null || BlackListManager.instance.inBlackList(requestUser.getId(), obj.getUserId())) {
                continue;
            }
            list.add(obj);
        }

        return list;
    }

}
