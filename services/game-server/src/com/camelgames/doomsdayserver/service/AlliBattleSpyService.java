package com.camelgames.doomsdayserver.service;

import java.util.List;
import java.util.Map.Entry;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.allibattle.AlliBattleSpy;
import com.camelgames.doomsdayserver.cross.AlliBattleDataManager;
import com.camelgames.doomsdayserver.cross.bean.CrossUser;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMail;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailReinforceUser;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailSpyActive;
import com.camelgames.messages.view.ViewUserSimple;
import com.google.common.collect.Lists;

public class AlliBattleSpyService {

    public static AlliBattleSpyService instance;

    protected GameStorageManager storageManager;

    public AlliBattleSpyService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(AlliBattleSpy spy) {
        this.storageManager.create(spy);
    }

    public void update(AlliBattleSpy spy) {
        this.storageManager.update(spy);
    }

    public void delete(AlliBattleSpy spy) {
        this.storageManager.delete(spy);
    }

    public AlliBattleSpy findById(long id) {
        return this.storageManager.get(AlliBattleSpy.class, id);
    }

    public ViewMail createSpyMail(AlliBattleSpy spy) {
        ViewMail mail = new ViewMail();
        mail.id = spy.getId();
        mail.userId = spy.getUserId();
        mail.type = MailType.SpyActive.id();
        mail.sendTime = spy.getSpyTime();
        mail.canReward = false;
        mail.sender = new ViewUserSimple();
        mail.sender.id = UserInfo.ADMIN_USER;

        ViewMailSpyActive ext = new ViewMailSpyActive();
        ext.activeSpyLvl = 29;
        ext.alliBattleNodeId = (int) (spy.getNodeId() % 100);
        ext.spySuccess = true;

        ext.alliance = AlliBattleService.instance.createViewAlliance(spy.getEnemyAlliance());
        if (ext.alliance == null)
            return null;
        ext.troopUser = Lists.newArrayList();
        for (Entry<Long, List<Integer>> ent : spy.getEnemy().entrySet()) {
            CrossUser cu = AlliBattleDataManager.instance.findCrossUser(ent.getKey());
            if (cu == null)
                continue;
            ViewMailReinforceUser rein = new ViewMailReinforceUser();
            rein.id = cu.getId();
            rein.icon = cu.getSystemIcon();
            rein.customIcon = cu.getCustomIcon();
            rein.name = cu.getName();
            rein.soliders = ent.getValue();

            ext.troopUser.add(rein);
        }

        mail.extData = ext;
        return mail;
    }

}
