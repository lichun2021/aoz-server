package com.camelgames.nppaserver.world;

import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.nppa.bean.NppaPi;
import com.camelgames.nppaserver.service.LoggerService;
import com.camelgames.nppaserver.service.NppaService;

public class WorldNppaUserManager extends WorldNppaEntityProcessor<WorldNppaUser> {

    private ConcurrentHashMap<Long, WorldNppaUser> users = new ConcurrentHashMap<Long, WorldNppaUser>();

    private WorldNppaUser getUser(long id, boolean readOnly) {
        if (id == UserInfo.ADMIN_USER || id == UserInfo.NO_USER || id == UserInfo.NPC_USER) {
            return null;
        }
        WorldNppaUser user = WorldNppaEntityManager.instance.getEntity(WorldNppaUser.class, id, WorldNppaEntity.NoWar);
        if (user == null) {
            return null;
        }
        return user.begin(readOnly);
    }

    public WorldNppaUser getUserRead(long id) {
        return getUser(id, true);
    }

    public WorldNppaUser getUserWrite(long id) {
        return getUser(id, false);
    }

    public WorldNppaUser loadWorldUser(long userId) {
        WorldNppaUser worldUser = null;
        try {
            NppaPi userInfo = NppaService.instance.findPi(userId);
            if (userInfo != null) {
                worldUser = new WorldNppaUser(userId);
                worldUser.create();
                fillData(worldUser);
            }
        } catch (Exception e) {
            LoggerService.error("load user " + userId + "error ", e);
        }
        return worldUser;
    }

    @Override
    public void add(WorldNppaUser t) {
        users.put(t.getId(), t);
    }

    @Override
    public void update(WorldNppaUser t) {
        t.getSource().copyFrom(t);
    }

    @Override
    public void delete(WorldNppaUser t) {
        users.remove(t.getId());
    }

    @Override
    public WorldNppaUser get(long id) {
        WorldNppaUser worldUser = this.users.get(id);
        if (worldUser == null) {
            worldUser = loadWorldUser(id);
        }
        return worldUser;
    }

    public void fillData(WorldNppaUser user) {
        NppaPi lu = NppaService.instance.findPi(user.getId());
        user.setName(lu.getName());
        user.setNumber(lu.getNumber());
        user.setPi(lu.getPi());
        user.setPiStatus(lu.getPiStatus());
        user.setPiTime(lu.getPiTime());
        user.setServerId(lu.getServerId());
    }

    public void refreshUser(long userId) {
        WorldNppaUser user = getUserWrite(userId);
        fillData(user);
        user.update();
    }

    public static WorldNppaUserManager getInstance() {
        return WorldNppaEntityManager.instance.getProcessor(WorldNppaUser.class, WorldNppaEntity.NoWar);
    }

    public boolean hasUser(long userId) {
        return this.users.containsKey(userId);
    }

    @Override
    protected long getWarId() {
        return WorldNppaEntity.NoWar;
    }

}
