package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerEnums.MailTextType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.mail.BroadcastMail;
import com.camelgames.doomsdayserver.bean.mail.BroadcastMail.UpdateObject;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.bean.mail.SysMail;
import com.camelgames.doomsdayserver.bean.mail.SystemMailConf;
import com.camelgames.doomsdayserver.bean.mail.SystemMailL10nConf;
import com.camelgames.doomsdayserver.bean.mail.SystemMailSync;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.giveflower.GiveFlowerService;
import com.camelgames.doomsdayserver.grouppurchasing.GroupPurchasingService;
import com.camelgames.doomsdayserver.service.teamracing.TeamRacingService;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarMailManager;
import com.camelgames.doomsdayserver.unrivaledMonthly.UnrivaledMonthlyService;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

public class SystemMailManager {
    public static SystemMailManager instance = new SystemMailManager();
    JdbcDBTool dbTool = GameStorageManager.getInstance().getActivityDBTool();
    CopyOnWriteArrayList<BroadcastMail> broadcasts = new CopyOnWriteArrayList<BroadcastMail>();

    public synchronized void syncSystemMail() {
        int maxTime = SystemConfigService.instance.getSystemMailSyncMaxTime();
        String sql = "select * from broadcast_mail where is_send=true and  is_valid=0 and begin_time >= (select open_time from server_loop_open_time where server_id=?) and end_time >=? and begin_time> ?";
        @SuppressWarnings("unchecked")
        List<SystemMailConf> list = (List<SystemMailConf>) dbTool.getJdbcTemplate().query(sql, new Object[] { ConstantConfig.server_id, System.currentTimeMillis(), maxTime * 1000 },
                new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        List<SystemMailConf> resList = new ArrayList<SystemMailConf>();
                        while (rs.next()) {
                            SystemMailConf conf = new SystemMailConf(rs);
                            resList.add(conf);
                        }
                        return resList;
                    }
                });
        List<Integer> mailId = new ArrayList<Integer>();
        for (SystemMailConf mailConf : list) {
            mailId.add(mailConf.getId());
        }
        List<SystemMailConf> newList = new ArrayList<SystemMailConf>();
        if (mailId.size() > 0) {
            String l10nSql = "select * from system_mail_l10n where mail_id in (" + StringUtils.join(mailId, ",") + ")";
            @SuppressWarnings("unchecked")
            List<SystemMailL10nConf> l10nMailList = (List<SystemMailL10nConf>) dbTool.getJdbcTemplate().query(l10nSql, new Object[] {}, new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    List<SystemMailL10nConf> resList = new ArrayList<SystemMailL10nConf>();
                    while (rs.next()) {
                        SystemMailL10nConf conf = new SystemMailL10nConf(rs);
                        resList.add(conf);
                    }
                    return resList;
                }
            });

            for (SystemMailConf conf : list) {
                if (!conf.hasServerId(ConstantConfig.server_id)) {
                    continue;
                }
                List<SystemMailL10nConf> l10nList = new ArrayList<SystemMailL10nConf>();
                for (SystemMailL10nConf l10nConf : l10nMailList) {
                    if (l10nConf.getMailId() == conf.getId()) {
                        l10nList.add(l10nConf);
                    }
                }
                conf.setL10nList(l10nList);
                newList.add(conf);
            }
        }
        int currentMaxTime = maxTime;
        for (SystemMailConf conf : newList) {
            if (conf.getBeginTime() > maxTime) {
                addBroadcastMail(conf);
                if (conf.getBeginTime() > currentMaxTime) {
                    currentMaxTime = conf.getBeginTime();
                }
            }
        }
        if (currentMaxTime != maxTime) {
            SystemConfigService.instance.setSystemMailSyncTime(currentMaxTime);
        }
        LoggerService.debug("load system mail count={}", newList.size());

        loadBroadcast();
    }

    private void addBroadcastMail(SystemMailConf conf) {
        MailText titleText = new MailText();
        titleText.setType(MailTextType.Title);
        titleText.setDefaultLan(GameLanguage.en_US);
        MailText contentText = new MailText();
        contentText.setDefaultLan(GameLanguage.en_US);
        contentText.setType(MailTextType.Content);
        TextService.instance.create(titleText);
        TextService.instance.create(contentText);
        Map<String, String> linkUrls = new HashMap<String, String>();
        for (GameLanguage lan : GameLanguage.values()) {
            SystemMailL10nConf nconf = conf.getL10nNullConfByLanguage(lan);
            if (nconf != null) {
                TextService.instance.addMailLanguageText(titleText, lan, nconf.getTitle());
                TextService.instance.addMailLanguageText(contentText, lan, nconf.getContent());
                linkUrls.put(lan.name(), nconf.getLinkUrl());
            }
        }
        TextService.instance.loadMailLanguageTextList(UserInfo.ADMIN_USER, titleText);
        TextService.instance.loadMailLanguageTextList(UserInfo.ADMIN_USER, contentText);
        BroadcastMail broadcast = new BroadcastMail();
        broadcast.setTitleId(titleText.getId());
        broadcast.setContentId(contentText.getId());
        broadcast.setSendTime(conf.getBeginTime());
        broadcast.setStart(Time.nowInt());
        broadcast.setEnd(conf.getEndTime());
        broadcast.setMailType(conf.getMailType());
        broadcast.setSystemMailId(conf.getId());
        broadcast.setUpgradeUrlStr(conf.getUpdateUrls());
        broadcast.initLinkUrls(linkUrls);
        broadcast.initTargetChannels(conf.getTargetChannels());
        broadcast.initTargetCountry(conf.getTargetCountry());
        broadcast.setLevelRewards(conf.getLevelRewards());
        broadcast.initSubChannels(conf.getSubChannels());
        broadcast.setForever(conf.isForever());
        broadcast.setRegistDay(conf.getRegistDay());
        broadcast.setPhotoBanner(conf.getPhotoBanner());
        broadcast.setPhotoContent(conf.getPhotoContent());
        broadcast.setCityMinLevel(conf.getCityMinLevel());
        broadcast.setCityMaxLevel(conf.getCityMaxLevel());
        MailService.instance.create(broadcast);
    }

    public void loadBroadcast() {
        LoggerService.debug("load Broadcast start。。。");
        List<BroadcastMail> newList = new ArrayList<BroadcastMail>();
        List<BroadcastMail> list = MailService.instance.queryBroadcast();
        for (BroadcastMail broadcast : list) {
            if (broadcast.canRemove()) {
                MailService.instance.deleteLocalBroadcast(broadcast);
            } else if (broadcast.isValid()) {
                newList.add(broadcast);
            }
        }
        broadcasts = new CopyOnWriteArrayList<BroadcastMail>(newList);
        LoggerService.debug("load Broadcast finished size=" + newList.size());
    }

    public void checkAndSendSystemMail(UserInfo user) {
        try {
            SystemMailSync sync = MailService.instance.getSystemSync(user.getId());
            int maxTime = sync.getSyncTime();
            int cityLevel = CityService.instance.getCityLevel(user.getId());
            for (BroadcastMail conf : broadcasts) {
                if (!conf.isForever() && user.getCreateTime() > conf.getStart()) {
                    continue;
                }
                if (conf.getSystemMailId() >= 331 && conf.getSystemMailId() <= 342 && ConfigManager.getInstance().sysmailBlackList.contains(user.getId())) {
                    if (conf.getStart() > sync.getSyncTime()) {
                        LoggerService.debug("special system mail blacklist! sysid={}, user={}", conf.getSystemMailId(), user.getId());
                    }
                    continue;
                }
                if (conf.getRegistDay() > 0) {

                    if ((Time.nowInt() - user.getCreateTime()) / (3600 * 24) > conf.getRegistDay()) {
                        continue;
                    }
                }
                if (cityLevel+1 < conf.getCityMinLevel() || cityLevel+1 > conf.getCityMaxLevel()) {
                    continue;
                }
                if (conf.getStart() > sync.getSyncTime()) {
                    if (conf.isSystemMail()) {
                        if (conf.getSystemMailId() > sync.getMaxSysMailId()) {
                            sendBroadcast(user, conf);
                            sync.setMaxSysMailId(conf.getSystemMailId());
                            MailService.instance.update(sync);
                        }
                    } else {
                        switch (conf.getMailType()) {
                            case WorldMissionFinishedWithReward:
                                WorldStageService.instance.processWorldMissionBroadcastMail(user, conf.getExtData());
                                break;
                            case WorldStageFinish:
                                WorldStageService.instance.processWorldStageFinishBroadcastMail(user, conf.getExtData());
                                break;
                            case AllianceBountyTop10Mail:
                                AllianceBountyActivityService.instance.sendTop10Mail(user, conf.getExtData());
                                break;
                            case TeamRacingTop10Mail:
                                TeamRacingService.sendRankMail(user, conf.getExtData());
                                break;
                            case OpenPowerImproveTop10Mail:
                                OpenPowerImproveActivityService.instance.sendTop10Mail(user, conf.getExtData());
                                break;
                            case newLotteryTop10Mail:
                                NewLotteryActivityService.instance.sendTop10Mail(user, conf);
                                break;
                            case GroupPurchasingBroadcast:
                                GroupPurchasingService.instance.sendServerRankMail(user, conf.getExtData());
                                break;
                            case GroupPurchasingBuffBroadcast:
                                GroupPurchasingService.instance.sendServerBuffMail(user, conf.getExtData());
                                break;
                            case UserTeamRacingTop10Mail:
                                TeamRacingService.sendUserGlobalTop10Mail(user, conf.getExtData());
                                break;
                            case CatchFishTop10:
                                CatchFishActivityService.instance.sendTop10Mail(user, conf);
                                break;
                            case InCityWarActivityTop10:
                                InCityWarActivityService.instance.sendTop10Mail(user, conf);
                                break;
                            case FifthAnniversaryFlowerTop10:
                                GiveFlowerService.instance.sendTop10Mail(user, conf);
                                break;
                            case SurvivalWarSeasonStartBroadcast:
                                SurvivalWarMailManager.sendSeasonStartMail(user.getId(), conf);
                                break;
                            case UnrivaledMonthlyActivityTop10:
                                UnrivaledMonthlyService.instance.sendTop10Mail(user, conf);
                                break;
                            default:
                                sendBroadcast(user, conf);
                                break;
                        }
                    }
                    if (conf.getStart() > maxTime) {
                        maxTime = conf.getStart();
                    }
                }
            }
            if (maxTime != sync.getSyncTime()) {
                sync.setSyncTime(maxTime);
                MailService.instance.update(sync);
            }
        } catch (Exception e) {
            LoggerService.error("sync check and send  System mail error.", e);

        }

    }

    private void sendBroadcast(UserInfo user, BroadcastMail conf) {
        try {
            //            if (Time.nowLong() < new SimpleDateFormat("yyyy-MM-dd").parse("2020-04-10").getTime()) { //2020.04.04公祭日临时加的代码，满足任何一个条件即可发送邮件
            //                if (!conf.isChannelMatch(user.getLoginChannel()) && !conf.isContryMatch(user.getCountryCode()) && !conf.isContryMatch(user.getIpCountry())) {
            //                    return;
            //                }
            //            } else {
            //                if (!conf.isChannelMatch(user.getLoginChannel()) || !conf.isContryMatch(user.getCountryCode())) {
            //                    return;
            //                }
            //            }

            if (!conf.isChannelMatch(user.getLoginChannel()) || !conf.isContryMatch(user.getCountryCode())) {
                return;
            }

            if (conf.getSubChannels().size() > 0) {
                UserInfoExt userExt = AccountExtService.instance.findUserInfoExt(user.getId());
                if (userExt == null || !conf.isSubChannelMatch(userExt.getSubChannel())) {
                    return;
                }

            }
            SysMail mail = new SysMail();
            mail.setMailType(conf.getMailType());
            mail.setSender(UserInfo.ADMIN_USER);
            mail.setReceiver(user.getId());
            mail.setUserId(user.getId());
            mail.setTitle(conf.getTitleId());
            mail.setContent(conf.getContentId());
            mail.setStart(conf.getStart());
            mail.setEnd(conf.getEnd());
            mail.setActivityId(conf.getActivityId());
            mail.setPhotoBanner(getUrlSuffix(conf.getPhotoBanner()));
            mail.setPhotoContent(getUrlSuffix(conf.getPhotoContent()));
            if (conf.getMailType()== MailType.UpdateAnno || conf.getMailType() == MailType.Comment || conf.isClientUpgradeUrl()) {
                String clientChannel = user.getLoginChannel();
                UpdateObject uobj = conf.getClientUpgradeUrl(clientChannel);
                if (uobj != null) {
                    mail.setVersion(uobj.version);
                    if (!StringUtils.isEmpty(uobj.url)) {
                        mail.setUrl(uobj.url);
                    }
                } else {
                    return;
                }
            } else {              
                String url = conf.getlinkUrl(user.getLanguage().name());
                if (!StringUtils.isEmpty(url)) {
                    mail.setUrl(url);
                }
            }

            List<Integer> reward = conf.getReward(CityService.instance.getCityLevel(user.getId()));
            if (reward != null && reward.size() > 0) {
                mail.setReward(reward);
                MailService.instance.createRewardMail(mail);
            } else {
                MailService.instance.createNewMail(mail);
            }

        } catch (Exception e) {
            LoggerService.error("check send Broadcast mail error user :" + user.getId() + " broadcast:" + conf.getId() + " mailId=" + conf.getSystemMailId(), e);
        }
    }

    public synchronized void syncGlobalSystemMail() {
        int maxTime = SystemConfigService.instance.getGlobalSystemMailSyncMaxTime();
        String sql = "select * from broadcast_mail where is_send=true and is_valid=1 and (select open_time from server_loop_open_time where server_id=?) is not null and end_time >=? and begin_time> ?";
        @SuppressWarnings("unchecked")
        List<SystemMailConf> list = (List<SystemMailConf>) dbTool.getJdbcTemplate().query(sql, new Object[] { ConstantConfig.server_id, System.currentTimeMillis(), maxTime * 1000 },
                new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        List<SystemMailConf> resList = new ArrayList<SystemMailConf>();
                        while (rs.next()) {
                            SystemMailConf conf = new SystemMailConf(rs);
                            resList.add(conf);
                        }
                        return resList;
                    }
                });
        List<Integer> mailId = new ArrayList<Integer>();
        for (SystemMailConf mailConf : list) {
            mailId.add(mailConf.getId());
        }
        List<SystemMailConf> newList = new ArrayList<SystemMailConf>();
        if (mailId.size() > 0) {
            String l10nSql = "select * from system_mail_l10n where mail_id in (" + StringUtils.join(mailId, ",") + ")";
            @SuppressWarnings("unchecked")
            List<SystemMailL10nConf> l10nMailList = (List<SystemMailL10nConf>) dbTool.getJdbcTemplate().query(l10nSql, new Object[] {}, new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    List<SystemMailL10nConf> resList = new ArrayList<SystemMailL10nConf>();
                    while (rs.next()) {
                        SystemMailL10nConf conf = new SystemMailL10nConf(rs);
                        resList.add(conf);
                    }
                    return resList;
                }
            });

            for (SystemMailConf conf : list) {

                List<SystemMailL10nConf> l10nList = new ArrayList<SystemMailL10nConf>();
                for (SystemMailL10nConf l10nConf : l10nMailList) {
                    if (l10nConf.getMailId() == conf.getId()) {
                        l10nList.add(l10nConf);
                    }
                }
                conf.setL10nList(l10nList);
                newList.add(conf);
            }
        }
        int currentMaxTime = maxTime;
        for (SystemMailConf conf : newList) {
            if (conf.getBeginTime() > maxTime) {
                addBroadcastMail(conf);
                if (conf.getBeginTime() > currentMaxTime) {
                    currentMaxTime = conf.getBeginTime();
                }
            }
        }
        if (currentMaxTime != maxTime) {
            SystemConfigService.instance.setGlobalSystemMailSyncTime(currentMaxTime);
        }
        LoggerService.debug("load global system mail count={}", newList.size());

        loadBroadcast();
    }
    
    private String getUrlSuffix(String url) {
        if (url == null || url.isEmpty()) {
            return url;
        }
        String proto = "http://";
        int pos = url.indexOf(proto);
        if (pos == -1) {
            return url;
        }
        int endPos = url.lastIndexOf('.') != -1 ?  url.lastIndexOf('.') : url.length();
        int startPos = Math.max(url.indexOf('/', pos+proto.length())+1, pos+proto.length());
        return url.substring(startPos, endPos);
    }
}
