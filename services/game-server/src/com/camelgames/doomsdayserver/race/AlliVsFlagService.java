package com.camelgames.doomsdayserver.race;

import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.race.bean.AlliVs;
import com.camelgames.doomsdayserver.race.bean.AlliVsFlag;
import com.camelgames.doomsdayserver.race.bean.AlliVsFlagAlliance;
import com.camelgames.doomsdayserver.race.bean.AlliVsFlagBet;
import com.camelgames.doomsdayserver.race.bean.AlliVsFlagUser;
import com.camelgames.doomsdayserver.race.bean.AlliVsFlagWar;

public class AlliVsFlagService {

    public static AlliVsFlagService instance;

    protected GameStorageManager storageManager;

    public AlliVsFlagService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public <T extends AlliVsFlag> void createFlag(T flag) {
        this.storageManager.create(flag);
    }

    public <T extends AlliVsFlag> void updateFlag(T flag) {
        this.storageManager.update(flag);
    }

    public <T extends AlliVsFlag> List<T> findByWarId(Class<T> clazz, long warId) {
        return this.storageManager.query(clazz, warId);
    }

    public AlliVsFlagUser findUser(long warId, long userId) {
        List<AlliVsFlagUser> flags = this.findByWarId(AlliVsFlagUser.class, warId);
        for (AlliVsFlagUser f : flags) {
            if (f.getUserId() == userId) {
                return f;
            }
        }
        return null;
    }

    public AlliVsFlagAlliance findAlliance(long warId, long allianceId) {
        List<AlliVsFlagAlliance> flags = this.findByWarId(AlliVsFlagAlliance.class, warId);
        for (AlliVsFlagAlliance f : flags) {
            if (f.getAllianceId() == allianceId) {
                return f;
            }
        }
        return null;
    }

    private AlliVsFlagWar findWar(long warId) {
        List<AlliVsFlagWar> flags = this.findByWarId(AlliVsFlagWar.class, warId);
        for (AlliVsFlagWar f : flags) {
            if (f.getWarId() == warId) {
                return f;
            }
        }
        return null;
    }

    public AlliVsFlagWar tryCreateFlagWar(long warId) {
        AlliVsFlagWar flag = null;
        AlliVs war = AlliVsDataManager.instance.getAllivsMap().get(warId);
        if (war != null && war.openInServer(ConstantConfig.server_id)) {
            flag = this.findWar(war.getId());
            if (flag == null) {
                flag = new AlliVsFlagWar();
                flag.setWarId(war.getId());
                this.createFlag(flag);
            }
        }
        return flag;
    }

    public AlliVsFlagUser tryCreateFlagUser(long warId, long userId, long allianceId) {
        AlliVsFlagUser flag = this.findUser(warId, userId);
        if (flag == null) {
            flag = new AlliVsFlagUser();
            flag.setUserId(userId);
            flag.setWarId(warId);
            flag.setAllianceId(allianceId);
            this.createFlag(flag);
        }
        return flag;
    }

    public AlliVsFlagAlliance tryCreateFlagAlliance(long warId, long allianceId) {
        AlliVsFlagAlliance flag = this.findAlliance(warId, allianceId);
        if (flag == null) {
            flag = new AlliVsFlagAlliance();
            flag.setWarId(warId);
            flag.setAllianceId(allianceId);
            this.createFlag(flag);
        }
        return flag;
    }

    public boolean updateBet(AlliVsFlagBet bet, int retMojo) {
        if (bet != null && !bet.isSettle()) {
            bet.setRetMojo(retMojo);
            bet.setSettle(true);
            this.updateFlag(bet);
            return true;
        }
        return false;
    }

}
