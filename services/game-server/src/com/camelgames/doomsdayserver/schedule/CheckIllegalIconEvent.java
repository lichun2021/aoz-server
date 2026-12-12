package com.camelgames.doomsdayserver.schedule;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.MailTextType;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserIcon;
import com.camelgames.doomsdayserver.bean.UserIllegalIcon;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.bean.mail.SysMail;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.TextService;
import com.camelgames.doomsdayserver.service.UserIconService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class CheckIllegalIconEvent extends ScheduleEvent {

    public CheckIllegalIconEvent() {
        super(0);
    }

    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        List<Map> rows = GameStorageManager.getInstance().getActivityDBTool().getList("select icon_id as i, ret_mojo as m from illegal_icon", new Object[] {});
        Map<Long, Boolean> iconMap = Maps.newHashMap();
        for (Map row : rows) {
            long iconId = ((Number) row.get("i")).longValue();
            boolean retMojo = ((Number) row.get("m")).longValue() == 1;
            iconMap.put(iconId, retMojo);
        }
        if (iconMap.isEmpty()) {
            return;
        }

        String ids = GameUtility.convertListToString(iconMap.keySet());
        Map<Long, UserIllegalIcon> illegalMap = UserIconService.instance.getIllegalMap(ids);

        // 检查用户头像
        List<Long> uids = GameStorageManager.getInstance().getDbTool().getJdbcTemplate().queryForList("select user_id from " + UserIcon.EntryTableName + " where cus_icon in (" + ids
                + ") or approve_icon in (" + ids + ")", Long.class);
        for (long uid : uids) {
            UserInfo user = AccountService.instance.getUserInfo(uid);
            if (user == null || !user.isLocalUser()) {
                continue;
            }
            UserIcon icon = UserIconService.instance.findUserIcon(uid);

            long retUser = icon.getUserId();

            long illegalIconId = icon.getCustomIcon();
            LoggerService.debug("illegal_icon cus_icon :{} {} start", icon.getUserId(), illegalIconId);
            if (iconMap.containsKey(illegalIconId) && illegalIconId != UserIcon.NO_ICON && illegalIconId != UserIcon.SYS_ICON) {
                List<Reward> rwds = Lists.newArrayList();
                if (iconMap.get(illegalIconId)) {
                    rwds.add(new Reward(GlobalType.itemChangeUserAvatar.id(), 0, 1));
                }

                icon.setCustomIcon(UserIcon.NO_ICON);
                UserIconService.instance.update(icon);

                sendMail(retUser, rwds, illegalIconId, "illegal_icon_title", "illegal_icon_content");
                LoggerService.debug("illegal_icon cus_icon :{} {} end", icon.getUserId(), illegalIconId);
            }

            illegalIconId = icon.getApproveIcon();
            LoggerService.debug("illegal_icon approve_icon :{} {} start", icon.getUserId(), illegalIconId);
            if (iconMap.containsKey(illegalIconId) && illegalIconId != UserIcon.NO_ICON && illegalIconId != UserIcon.SYS_ICON) {
                List<Reward> rwds = Lists.newArrayList();
                if (iconMap.get(illegalIconId)) {
                    rwds.add(new Reward(GlobalType.itemChangeUserAvatar.id(), 0, 1));
                }

                icon.setApproveIcon(UserIcon.NO_ICON);
                icon.setNeedApprove(false);
                UserIconService.instance.update(icon);

                sendMail(retUser, rwds, illegalIconId, "illegal_icon_title", "illegal_icon_content");
                LoggerService.debug("illegal_icon approve_icon :{} {} end", icon.getUserId(), illegalIconId);
            }
            WorldUserManager.getInstance().refreshUser(retUser);
        }

        // 检查旗帜
        List<Long> alliIds = GameStorageManager.getInstance().getDbTool().getJdbcTemplate().queryForList("select id from " + AllianceInfo.EntryTableName + " where custom_flag in (" + ids
                + ") or approve_flag in (" + ids + ")", Long.class);
        for (long aid : alliIds) {
            AllianceInfo flag = AllianceService.instance.getAllianceInfo(aid);
            if (flag == null || !flag.isLocalAlliance()) {
                continue;
            }
            long retUser = UserInfo.NO_USER;
            AllianceMember chiefMember = AllianceService.instance.getAllianceChief(flag.getId());
            if (chiefMember != null) {
                retUser = chiefMember.getUserId();
            }

            long illegalIconId = flag.getCustomFlag();
            LoggerService.debug("illegal_icon custom_flag :{} {} start", flag.getId(), illegalIconId);
            if (iconMap.containsKey(illegalIconId) && illegalIconId != AllianceInfo.NoCustomFlag) {
                List<Reward> rwds = Lists.newArrayList();
                if (iconMap.get(illegalIconId)) {
                    rwds.add(new Reward(GlobalType.freeMojo.id(), 0, GlobalConf.instance.getSetCustomFlagCost()));
                }
                if (illegalMap.containsKey(illegalIconId)) {
                    retUser = illegalMap.get(illegalIconId).getUserId();
                }

                flag.setCustomFlag(AllianceInfo.NoCustomFlag);
                AllianceService.instance.update(flag);

                this.sendMail(retUser, rwds, illegalIconId, "illegal_flag_title", "illegal_flag_content");
                LoggerService.debug("illegal_icon custom_flag :{} {} end", flag.getId(), illegalIconId);
            }

            illegalIconId = flag.getApproveFlag();
            LoggerService.debug("illegal_icon approve_flag :{} {} start", flag.getId(), illegalIconId);
            if (iconMap.containsKey(illegalIconId) && illegalIconId != AllianceInfo.NoCustomFlag) {
                List<Reward> rwds = Lists.newArrayList();
                if (iconMap.get(illegalIconId)) {
                    rwds.add(new Reward(GlobalType.freeMojo.id(), 0, GlobalConf.instance.getSetCustomFlagCost()));
                }
                if (illegalMap.containsKey(illegalIconId)) {
                    retUser = illegalMap.get(illegalIconId).getUserId();
                }

                flag.setApproveFlag(AllianceInfo.NoCustomFlag);
                flag.setNeedApprove(false);
                flag.setUploadUser(UserInfo.NO_USER);
                AllianceService.instance.update(flag);

                this.sendMail(retUser, rwds, illegalIconId, "illegal_flag_title", "illegal_flag_content");
                LoggerService.debug("illegal_icon approve_flag :{} {} end", flag.getId(), illegalIconId);
            }
        }

    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    public void sendMail(long userId, List<Reward> rwds, long illegalIconId, String titleId, String contentId) {
        if (userId == UserInfo.NO_USER) {
            return;
        }
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user == null || !user.isLocalUser()) {
            return;
        }
        SysMail mail = new SysMail();
        mail.setReceiver(user.getId());
        mail.setUserId(user.getId());
        mail.setMailType(MailType.SysAnno);

        String title = ConfigManager.getInstance().getMultiLangTextConfMap().get(titleId).getText(user.getLanguage());
        String content = ConfigManager.getInstance().getMultiLangTextConfMap().get(contentId).getText(user.getLanguage());

        MailText titleText = TextService.instance.createMailText(MailTextType.Title, user.getLanguage(), title);
        mail.setTitle(titleText.getId());

        MailText contentText = TextService.instance.createMailText(MailTextType.Content, user.getLanguage(), content);
        mail.setContent(contentText.getId());

        mail.setStart(0);
        mail.setEnd(0);
        if (rwds.size() > 0) {
            mail.setReward(RewardUtil.toList(rwds));
            MailService.instance.createRewardMail(mail);
            for (Reward rwd : rwds) {
                log(userId, rwd, illegalIconId, titleId);
            }
        } else {
            MailService.instance.createNewMail(mail);
            log(userId, null, illegalIconId, titleId);
        }
    }

    private void log(long userId, Reward rwd, long illegalIconId, String titleId) {
        try {
            RewardLog log = new RewardLog(rwd == null ? 0 : rwd.getId(), rwd == null ? 0 : rwd.getLevel(), rwd == null ? 0 : rwd.getCount(), String.valueOf(illegalIconId), titleId);
            log.setLogName("illegal_icon");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add illegal_icon log error");
        }
    }

}
