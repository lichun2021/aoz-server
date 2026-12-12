package com.camelgames.doomsdayserver.service.chat;

import java.util.List;
import java.util.concurrent.ConcurrentSkipListSet;

import com.camelgames.doomsdayserver.SortComparator;
import com.camelgames.doomsdayserver.bean.chat.ChatBasic;
import com.camelgames.doomsdayserver.service.ChatService;
import com.google.common.collect.Lists;

public class ChatLogger {

    private final Class<? extends ChatBasic> clazz;

    private ConcurrentSkipListSet<Long> msgIds = new ConcurrentSkipListSet<Long>(SortComparator.desc(Long.class));// 降序排序

    public ChatLogger(Class<? extends ChatBasic> clazz) {
        this.clazz = clazz;
    }

    public void addMessage(long chatId) {
        msgIds.add(chatId);
    }

    public void remove(Long id) {
        this.msgIds.remove(id);
    }

    @SuppressWarnings("unchecked")
    public <T extends ChatBasic> List<T> queryTop(long startId, int count) {
        List<Long> ids = getIds(startId, count);
        List<T> entrys = Lists.newArrayList();
        for (long id : ids) {
            T obj = (T) ChatService.instance.findById(this.clazz, id);
            if (obj != null)
                entrys.add(obj);
        }
        return entrys;
    }

    private List<Long> getIds(long startId, int count) {
        if (startId == 0)
            startId = Long.MAX_VALUE;

        List<Long> ret = Lists.newArrayList();
        for (long id : msgIds) {
            if (count <= 0)
                break;
            if (id < startId) {
                ret.add(id);
                count--;
            }
        }
        return ret;
    }

}
