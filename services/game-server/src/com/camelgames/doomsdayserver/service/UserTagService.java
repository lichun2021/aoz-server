package com.camelgames.doomsdayserver.service;

import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserTag;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUserTag;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.google.common.collect.Lists;

public class UserTagService {

    public static UserTagService instance;

    protected GameStorageManager storageManager;

    public UserTagService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserTag userTag) {
        this.storageManager.create(userTag);

        CommonResponse.getUpdate(userTag.getUserId()).add(ViewService.instance.createViewUserTag(userTag));
    }

    public void delete(UserTag userTag) {
        this.storageManager.delete(userTag);
    }

    public void update(UserTag userTag) {
        this.storageManager.update(userTag);

        CommonResponse.getUpdate(userTag.getUserId()).add(ViewService.instance.createViewUserTag(userTag));
    }

    public List<UserTag> findUserTags(long userId) {
        return this.storageManager.query(UserTag.class, userId);
    }

    public List<ViewUserTag> getViewUserTags(long userId) {
        List<ViewUserTag> tagList = Lists.newArrayList();
        List<UserTag> tags = UserTagService.instance.findUserTags(userId);
        for (UserTag tag : tags) {
            tagList.add(ViewService.instance.createViewUserTag(tag));
        }
        return tagList;
    }

}
