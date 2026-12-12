package com.camelgames.royalwarserver.world;

import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWatchBattle;

public class WorldRoyalBattleManager extends WorldRoyalEntityProcessor<RoyalBattle> {
    ConcurrentHashMap<Long, RoyalBattle> battles = new ConcurrentHashMap<Long, RoyalBattle>();

    private long warId;
    private int battleField;

    public WorldRoyalBattleManager(long warId,int battleField) {
        this.warId = warId;
        this.battleField = battleField;
    }

    public RoyalBattle getBattle(long id,int battleField, boolean readOnly) {
        RoyalBattle battle = WorldRoyalEntityManager.instance.getEntity(RoyalBattle.class, id, this.warId,battleField);
        if (battle == null) {
            return null;
        }
        return battle.begin(readOnly);
    }

    public RoyalBattle getBattleRead(long warId,int battleField) {
        return getBattle(warId,battleField, true);
    }

    public RoyalBattle getBattleWrite(long warId,int battleField) {
        return getBattle(warId, battleField, false);
    }

    @Override
    protected void add(RoyalBattle battle) {
        battles.put(battle.getId(), battle);
    }

    @Override
    protected void update(RoyalBattle battle) {
        battle.getSource().copyFrom(battle);
    }

    @Override
    protected void delete(RoyalBattle battle) {
        battles.remove(battle.getId());
    }

    @Override
    protected RoyalBattle get(long id) {
        return battles.get(id);
    }

    // 优化，不走transaction，防止watchbattle修改battle的其它数据， 这里客户端有容错
    public void addWatcher(long battleId, long userId) {
        RoyalBattle battle = battles.get(battleId);
        if (battle != null) {
            battle.addWatcher(userId);
        }
    }

    // 优化，不走transaction，防止watchbattle修改battle的其它数据， 这里客户端有容错
    public void removeWatcher(long battleId, long userId) {
        RoyalBattle battle = battles.get(battleId);
        if (battle != null) {
            battle.removeWatcher(userId);
        }
    }

    public void setWatchBattleCache(long battleId, RPCWatchBattle.Response watchBattleCache) {
        RoyalBattle battle = battles.get(battleId);
        if (battle != null) {
            battle.setWatchBattleCache(watchBattleCache);
        }
    }

    public RPCWatchBattle.Response getWatchBattleCache(long battleId) {
        RoyalBattle battle = battles.get(battleId);
        if (battle != null) {
            return battle.getWatchBattleCache();
        } else {
            return null;
        }
    }

    public static WorldRoyalBattleManager getInstance(long warId,int battleField) {
        return WorldRoyalEntityManager.instance.getProcessor(RoyalBattle.class, warId,battleField);
    }

    @Override
    protected long getWarId() {
        return warId;
    }

	@Override
	protected int getBattleField() {
		return battleField;
	}

}
