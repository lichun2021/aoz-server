package com.camelgames.doomsdayserver.service;

import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserBadgeItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewBadgeItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.google.common.collect.Lists;

public class UserBadgeItemService {

    public static UserBadgeItemService instance;

    private GameStorageManager storageManager;

    public UserBadgeItemService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserBadgeItem buff) {
        this.storageManager.create(buff);
        CommonResponse.addCreateView(buff.getUserId(), buff.toViewBadgeItem());
    }

    public void update(UserBadgeItem buff) {
        this.storageManager.update(buff);
        CommonResponse.addUpdateView(buff.getUserId(), buff.toViewBadgeItem());
    }

    public void delete(UserBadgeItem buff) {
        this.storageManager.delete(buff);
        CommonResponse.addDeleteView(buff.getUserId(), ViewBadgeItem.class, buff.getId());
    }

    public List<UserBadgeItem> getAllBadgeItems(long userId) {
        return this.storageManager.query(UserBadgeItem.class, userId);
    }

    public UserBadgeItem getUserBadgeItem(long userId, int gid, int level) {
        List<UserBadgeItem> items = this.getAllBadgeItems(userId);
        for (UserBadgeItem item : items) {
            if (item.getGid() == gid && item.getLevel() == level) {
                return item;
            }
        }
        return null;
    }

    public List<ViewBadgeItem> getBadgeItemViews(long userId) {
        List<ViewBadgeItem> list = Lists.newArrayList();
        List<UserBadgeItem> badges = this.getAllBadgeItems(userId);
        for (UserBadgeItem temp : badges) {
            list.add(temp.toViewBadgeItem());
        }
        return list;
    }

}
