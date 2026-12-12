package com.camelgames.doomsdayserver.service;

import java.util.List;
import java.util.Set;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AllianceGroup;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

public class AllianceGroupService {

    public static AllianceGroupService instance;

    private GameStorageManager storageManager;

    public AllianceGroupService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(AllianceGroup allianceGroup) {
        this.storageManager.create(allianceGroup);
    }

    public void update(AllianceGroup allianceGroup) {
        this.storageManager.update(allianceGroup);
    }

    public void delete(AllianceGroup allianceGroup) {
        this.storageManager.delete(allianceGroup);
    }

    public AllianceGroup findById(long allianceId, long id) {
        return this.storageManager.get(AllianceGroup.class, allianceId, id);
    }

    public List<AllianceGroup> findByAllianceId(long allianceId) {
        return this.storageManager.query(AllianceGroup.class, allianceId);
    }

    public void leaveAlliance(long allianceId, long userId) {
        List<AllianceGroup> groups = this.findByAllianceId(allianceId);
        for (AllianceGroup group : groups) {
            group.removeMember(userId);
            if (group.getMembers().size() <= 1) {
                this.delete(group);
            } else {
                this.update(group);
            }
        }

        CommonResponse.getUpdate(userId).groups = this.getJoinedGroupList(userId);
    }

    public void dismissAlliance(long allianceId) {
        List<AllianceGroup> groups = this.findByAllianceId(allianceId);
        for (AllianceGroup group : groups) {
            this.delete(group);
        }
    }

    public void leaveGroup(long groupId, long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        AllianceGroup group = this.findById(user.getAllianceId(), groupId);
        if (group != null) {
            group.removeMember(userId);
            this.update(group);

            Mails.sendAllianceGroupMailLeave(group, userId);
        }

        CommonResponse.getUpdate(userId).groups = this.getJoinedGroupList(userId);
    }

    public List<Long> getJoinedGroupList(long userId) {
        List<Long> list = Lists.newArrayList();
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user.hasAlliance()) {
            List<AllianceGroup> groups = this.findByAllianceId(user.getAllianceId());
            for (AllianceGroup group : groups) {
                if (group.getMembers().contains(userId) && group.getMembers().size() >= 2) {
                    list.add(group.getId());
                }
            }
        }
        return list;
    }

    public void joinGroup(long groupId, long createUser, List<Long> joinUsers) {
        Set<Long> groupMembers = Sets.newHashSet();
        groupMembers.add(createUser);
        groupMembers.addAll(joinUsers);
        UserInfo user = AccountService.instance.getUserInfo(createUser);
        AllianceGroup group = this.findById(user.getAllianceId(), groupId);
        if (group != null) {
            group.addMember(Lists.newArrayList(groupMembers));
            group.setLastTime(Time.nowLong());
            this.update(group);

            Mails.sendAllianceGroupMailJoin(group, createUser, joinUsers);
        }

        for (long userId : groupMembers)
            CommonResponse.getUpdate(userId).groups = this.getJoinedGroupList(userId);
    }

}
