package com.camelgames.doomsdayserver.service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.alibaba.fastjson.JSON;
import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.mail.AllianceInviteMail;
import com.camelgames.doomsdayserver.bean.mail.BroadcastMail;
import com.camelgames.doomsdayserver.bean.mail.GroupChatMail;
import com.camelgames.doomsdayserver.bean.mail.MailBasic;
import com.camelgames.doomsdayserver.bean.mail.MailCo;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.bean.mail.NewLotteryTop10Mail;
import com.camelgames.doomsdayserver.bean.mail.SysMail;
import com.camelgames.doomsdayserver.bean.mail.SystemMailSync;
import com.camelgames.doomsdayserver.bean.trans.TransBasic;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar.RPCCrossKingdomWarMailSync;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMail;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.MailManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.SqlObject;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.storage.mysql.MysqlStorageProvider;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

/**
 * 邮件清除规则:
 * 
 * 1. 带礼包的邮件，且未领取的一个都不删除
 * 
 * 2. 登录的时候, 检查是否超过三百封邮件，如果超过，则清除多余的邮件, (聊天邮件100封, 其他类型邮件总共300封)
 * 
 * 3. 开启一个线程检查,对一个月没上线的玩家删除超过一个月的老邮件
 * 
 */
public class MailService {

    public static MailService instance;

    protected GameStorageManager storageManager;

    public MailService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    private <T extends EntryObject> void create(T t) {
        this.storageManager.create(t);
    }

    public <T extends EntryObject> void update(T t) {
        this.storageManager.update(t);
    }

    public <T extends EntryObject> void delete(T t) {
        this.storageManager.delete(t);
    }

    public <T extends EntryObject> T findById(Class<T> clazz, long userId, long id) {
        return this.storageManager.get(clazz, userId, id);
    }

    public <T extends EntryObject> List<T> findByOwnerId(Class<T> clazz, long ownerId) {
        return this.storageManager.query(clazz, ownerId);
    }

    public void deleteMail(MailBasic mailBasic) {
        if (!(mailBasic instanceof GroupChatMail) && !(mailBasic instanceof SysMail) && !(mailBasic instanceof NewLotteryTop10Mail)) {
            if (mailBasic.getTitle() != TransBasic.NO_TEXT)
                TextService.instance.delete(MailText.class, mailBasic.getUserId(), mailBasic.getTitle());
            if (mailBasic.getContent() != TransBasic.NO_TEXT)
                TextService.instance.delete(MailText.class, mailBasic.getUserId(), mailBasic.getContent());
        }
        this.storageManager.delete(mailBasic);
    }

    public void createUser(UserInfo user) {

    }

    public void rewardUserAllMails(UserInfo user) {
        List<MailCo> mailCos = MailService.instance.findByOwnerId(MailCo.class, user.getId());
        for (MailCo co : mailCos) {
            if (co.isCanReward()) {
                MailBasic m = MailService.instance.findById(MailManager.MailTypeCo.get(co.getMailType()), user.getId(), co.getId());
                if (m != null) {
                    List<Reward> rewards = RewardUtil.fromList(m.getReward());
                    RewardService.getInstance().giveRewards(user, rewards);

                    co.setCanReward(false);
                    MailService.instance.update(co);

                    MailService.instance.tryPush(m);
                }
            }
        }
    }

    public void clearUserAllMails(UserInfo user) {
        Set<Long> deletes = Sets.newHashSet();
        for (Class<? extends MailBasic> clazz : MailManager.MailClazzCo) {
            List<? extends MailBasic> mails = MailService.instance.findByOwnerId(clazz, user.getId());
            for (MailBasic m : mails) {
                deletes.add(m.getId());
                MailService.instance.delete(m);
            }
        }

        List<MailCo> mailCos = MailService.instance.findByOwnerId(MailCo.class, user.getId());
        for (MailCo co : mailCos) {
            deletes.add(co.getId());
            MailService.instance.delete(co);
        }

        for (long mailId : deletes) {
            CommonResponse.addDeleteView(user.getId(), ViewMail.class, mailId);
        }
    }

    public List<ViewMail> getValidMailViewList(UserInfo user, long minMailId, List<Long> exceptIds) {
        if (exceptIds == null) {
            exceptIds = new ArrayList<Long>();
        }
        JdbcDBTool dbTool = storageManager.getMysqlStorageProvider().getDbTool();
        String sql = null;
        if (exceptIds != null && exceptIds.size() > 0) {
            sql = "select * from mail_co where id>? and user_id=? and id not in(" + StringUtils.join(exceptIds, ",") + ") order by id desc";
        } else {
            sql = "select * from mail_co where id>? and user_id=? order by id desc";
        }
        List<MailCo> mailCos = dbTool.getList(sql, new Object[] { minMailId, user.getId() }, MailCo.class);

        int inviteMailCount = 0;
        Map<Class<? extends MailBasic>, List<Long>> mails = new HashMap<Class<? extends MailBasic>, List<Long>>();
        for (MailCo co : mailCos) {
            Class<? extends MailBasic> clazz = MailManager.MailTypeCo.get(co.getMailType());
            if (clazz == AllianceInviteMail.class) {
                if (inviteMailCount >= 3) {
                    continue;
                } else {
                    inviteMailCount++;
                }
            }
            if (clazz == null) {
                LoggerService.error("mail can not find class! user={}, mailId={}, mailType={}", user.getId(), co.getId(), co.getMailType());
            } else {
                List<Long> mailList = mails.get(clazz);
                if (mailList == null) {
                    mailList = new ArrayList<Long>();
                    mails.put(clazz, mailList);
                }
                mailList.add(co.getId());
            }
        }
        List<ViewMail> ret = new ArrayList<ViewMail>();
        for (final Class<? extends MailBasic> clazz : mails.keySet()) {
            List<Long> ids = mails.get(clazz);
            sql = MysqlStorageProvider.getPreparedSqlGet(clazz);
            sql = sql.substring(0, sql.indexOf(" where ")) + " where id in(" + StringUtils.join(ids, ",") + ")";

            List<MailBasic> mailList = (List<MailBasic>) dbTool.getJdbcTemplate().query(sql, new Object[] {}, new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    List<MailBasic> list = new ArrayList<MailBasic>();
                    while (rs.next()) {
                        try {
                            MailBasic entryObj = clazz.getConstructor(new Class[] {}).newInstance(new Object[] {});
                            ((SqlObject) entryObj).processRow(rs);
                            list.add(entryObj);
                        } catch (Exception e) {
                            LoggerService.error("get mail " + rs.getLong("id") + " failed", e);
                        }
                    }
                    return list;
                }
            });
            for (MailBasic mail : mailList) {
                ViewMail vm = mail.toViewMail();
                if (vm != null) {
                    ret.add(vm);
                }
            }
        }
        return ret;
    }

    public void createRewardMail(MailBasic mail) {
        MailCo mailCo = new MailCo();
        mailCo.setUserId(mail.getUserId());
        mailCo.setMailType(mail.getMailType());
        mailCo.setCanReward(true);
        create(mailCo);
        mail.setId(mailCo.getId());
        create(mail);
        LoggerService.debug("create mail : user :{} , mail_id : {} , mail_type :{},mailReward:{}", mail.getUserId() ,mail.getId(), mail.getMailType().id() ,mail.getReward());
        if (mail.getReward().size() == 0) {
            LoggerService.error("find reward mail without reward!user={}, type={}", mail.getUserId(), mail.getMailType());
        }
        tryPush(mail);
    }

    public void createNewMail(MailBasic mail) {
        MailCo mailCo = new MailCo();
        mailCo.setUserId(mail.getUserId());
        mailCo.setMailType(mail.getMailType());
        create(mailCo);
        mail.setId(mailCo.getId());
        create(mail);
        LoggerService.debug("create mail : user [" + mail.getUserId() + "] , mail_id [" + mail.getId() + "] , mail_type [ " + mail.getMailType().id() + "]");
        tryPush(mail);
    }

    public long prepareNewMail(MailBasic mail) {
        MailCo mailCo = new MailCo();
        mailCo.setUserId(mail.getUserId());
        mailCo.setMailType(mail.getMailType());
        create(mailCo);
        mail.setId(mailCo.getId());
        create(mail);
        LoggerService.debug("create mail : user [" + mail.getUserId() + "] , mail_id [" + mail.getId() + "] , mail_type [ " + mail.getMailType().id() + "]");
        return mail.getId();
    }
    
    public void sendPreparedMail(MailBasic mail) {
        tryPush(mail);
    }
    
    public <T extends MailBasic> void tryPush(final T t) {
        final WorldUser receiver = WorldUserManager.getInstance().getUserRead(t.getUserId());
        ViewMail vm = t.toViewMail();
        if (vm != null) {
            CommonResponse.addCreateView(receiver.getId(), vm);
            LoggerService.debug("push mail : user [" + receiver.getId() + "] " + " , mail_id [" + vm.id + "] , mail_type [ " + vm.type + "]");
        }
    }

    public SystemMailSync getSystemSync(long userId) {
        SystemMailSync sync = this.storageManager.get(SystemMailSync.class, userId, userId);
        if (sync == null) {
            sync = new SystemMailSync();
            sync.setId(userId);
            sync.setSyncTime(0);
            this.storageManager.create(sync);
        }
        return sync;
    }

    public void update(SystemMailSync sync) {
        this.storageManager.update(sync);
    }

    public void deleteLocalBroadcast(BroadcastMail broadcast) {
        this.storageManager.delete(broadcast);
    }

    public void create(BroadcastMail broadcast) {
        this.storageManager.create(broadcast);
    }

    public List<BroadcastMail> queryBroadcast() {
        return this.storageManager.query(BroadcastMail.class, ConstantConfig.default_admin_id);
    }

    public void syncMail(final long userId, long clientMaxMailId, final List<Long> clientExistedMailIds) {
        if (clientMaxMailId == 0 && (clientExistedMailIds == null || clientExistedMailIds.size() == 0)) {
            return;
        }
        final long syncStartId = clientMaxMailId;
        ScheduleEventManager.instance.submit(new ScheduleEvent() {
            @Override
            public void exec() {
                UserInfo user = AccountService.instance.getUserInfo(userId);
                Set<Long> pushs = Sets.newHashSet();
                if (clientExistedMailIds != null) {
                    clientExistedMailIds.removeAll(Collections.singleton(null));
                }
                List<ViewMail> views = getValidMailViewList(user, syncStartId, clientExistedMailIds);

                for (ViewMail view : views) {
                    CommonResponse.addCreateView(user.getId(), view);
                    pushs.add(view.id);
                }
                LoggerService.debug("push mail : user [" + user.getId() + "] , mailList [" + JSON.toJSONString(pushs) + "]");
            }
        });
    }

    public void createLocalMails(List<MailBasic> mails, boolean reward) {
        for (MailBasic mail : mails) {
            Assertion.isTrue(WorldUserManager.getInstance().isLocalUser(mail.getUserId()), "mail_co cross error");

            MailCo mailCo = new MailCo();
            mailCo.setUserId(mail.getUserId());
            mailCo.setMailType(mail.getMailType());
            mailCo.setCanReward(reward);
            create(mailCo);
            mail.setId(mailCo.getId());
            create(mail);
            LoggerService.debug("create mail local: user [" + mail.getUserId() + "] , mail_id [" + mail.getId() + "] , mail_type [ " + mail.getMailType().id() + "]");
            tryPush(mail);
        }
    }

    public void createCrossMails(List<MailBasic> mails, boolean reward, int serverId) {
        List<Long> mailIds = Lists.newArrayList();
        for (MailBasic mail : mails) {
            if (WorldUserManager.getInstance().isLocalUser(mail.getUserId())) {
                LoggerService.error("user" + mail.getUserId() + " is not cross user, exists in server " + ConstantConfig.server_id);
                continue;
            }

            MailCo mailCo = new MailCo();
            mailCo.setUserId(mail.getUserId());
            mailCo.setMailType(mail.getMailType());
            mailCo.setCanReward(reward);
            create(mailCo);
            mail.setId(mailCo.getId());
            create(mail);
			LoggerService.debug("create mail cross: user [" + mail.getUserId() + "] , mail_id [" + mail.getId() + "] , mail_type [ " + mail.getMailType().id() + "]");
            mailIds.add(mailCo.getUserId());
            mailIds.add(mailCo.getId());
        }

        if (mailIds.size() > 0) {
            RPCCrossKingdomWarMailSync.Request request = new RPCCrossKingdomWarMailSync.Request();
            request.fromServerId = ConstantConfig.server_id;
            request.toServerId = serverId;
            request.mailIds = mailIds;
            GSService.instance.sendCrossRequest(request);
        }
    }

}
