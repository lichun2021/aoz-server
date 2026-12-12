package com.camelgames.doomsdayserver.service;

import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.bean.allibattle.AlliBattleAppointment;
import com.camelgames.doomsdayserver.bean.mail.AlliBattleAppointmentMail;
import com.camelgames.tools.Time;

public class AlliBattleLiveService {

    public static AlliBattleLiveService instance;

    protected GameStorageManager storageManager;

    public AlliBattleLiveService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(AlliBattleAppointment app) {
        this.storageManager.create(app);
    }

    public void update(AlliBattleAppointment app) {
        this.storageManager.update(app);
    }

    public void delete(AlliBattleAppointment app) {
        this.storageManager.delete(app);
    }

    public List<AlliBattleAppointment> findAppointments(long userId) {
        return this.storageManager.query(AlliBattleAppointment.class, userId);
    }

    public AlliBattleAppointment find(long userId, long warId) {
        List<AlliBattleAppointment> list = findAppointments(userId);
        for (AlliBattleAppointment l : list) {
            if (l.getWarId() == warId) {
                return l;
            }
        }
        return null;
    }

    public void checkAppointment() {
        long now = Time.nowLong();
        List<AlliBattleAppointment> list = this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + AlliBattleAppointment.EntryTableName
                + " where start_time<=? and start_time>=? and send=0", AlliBattleAppointment.class, new Object[] { now + Time.Minute * 6, now });
        for (AlliBattleAppointment app : list) {
            app.setSend(true);
            this.update(app);

            AlliBattleAppointmentMail mail = new AlliBattleAppointmentMail();
            mail.setUserId(app.getUserId());
            mail.setReceiver(app.getUserId());
            mail.setMailType(MailType.AlliBattleAppointment);
            mail.setWarId(app.getWarId());
            mail.setAtk(app.getAtk());
            mail.setDef(app.getDef());
            MailService.instance.createNewMail(mail);

            OfflineMsgService.instance.recordMessage(app.getUserId(), NoticeType.AlliBattleAppointment, app.getAtk(), app.getDef());
        }
    }

    public void deleteAppointment() {
        this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().execute("delete from " + AlliBattleAppointment.EntryTableName + " where start_time<" + (Time.nowLong()
                - Time.Week));
    }

}
