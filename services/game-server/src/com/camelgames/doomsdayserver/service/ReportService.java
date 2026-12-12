package com.camelgames.doomsdayserver.service;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.camelgames.doomsdayserver.GameEnums.BanChatType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerEnums.ReportType;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.ReportBan;
import com.camelgames.doomsdayserver.bean.ReportInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.world.ReportManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.EntryObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

public class ReportService {

    public static ReportService instance;

    protected GameStorageManager storageManager;

    public ReportService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(ReportInfo reportInfo) {
        this.storageManager.create(reportInfo);
    }

    public void delete(ReportInfo reportInfo) {
        this.storageManager.delete(reportInfo);
    }

    public void update(ReportInfo reportInfo) {
        this.storageManager.update(reportInfo);
    }

    public <T extends EntryObject> T findById(Class<T> clazz, long id) {
        return this.storageManager.get(clazz, id);
    }

    public <T extends EntryObject> List<T> findByOwnerId(Class<T> clazz, long userId) {
        return this.storageManager.query(clazz, userId);
    }

    @SuppressWarnings("rawtypes")
    public List<ReportInfo> findReportList(ReportType reportType, long reportId) {
        List<ReportInfo> list = Lists.newArrayList();

        List<Map> resultMap = this.storageManager.getMysqlStorageProvider().getDbTool().getList(
                "select id from " + ReportBan.EntryTableName + " where report_id=" + reportId + " and report_type=" + reportType.id(), new Object[] {});
        for (Map row : resultMap) {
            long id = ((Number) row.get("id")).longValue();

            ReportInfo reportInfo = this.findById(ReportInfo.class, id);
            if (reportInfo != null)
                list.add(reportInfo);
        }

        return list;
    }

    public void createReportBan(ReportType reportType, long reportId) {
        ReportBan reportBan = new ReportBan();
        reportBan.setReportId(reportId);
        reportBan.setReportType(reportType);
        ReportService.instance.create(reportBan);
    }

    public void create(ReportBan reportBan) {
        this.storageManager.create(reportBan);

        ReportManager.instance.addReport(reportBan.getReportType(), reportBan.getReportId());
    }

    public void update(ReportBan reportBan) {
        this.storageManager.create(reportBan);

        ReportManager.instance.addReport(reportBan.getReportType(), reportBan.getReportId());
    }

    public void delete(ReportBan reportBan) {
        this.storageManager.create(reportBan);

        ReportManager.instance.removeReport(reportBan.getReportType(), reportBan.getReportId());
    }

    public ReportBan findReportBan(ReportType reportType, long reportId) {
        List<ReportBan> list = this.storageManager.query(ReportBan.class, reportId);
        for (ReportBan temp : list) {
            if (temp.getReportType() == reportType)
                return temp;
        }
        return null;
    }

    public void checkOverLimit(ReportType reportType, long reportId, long reportedUserId) {
        try {
            boolean limit1 = limitRule1(reportType, reportId, reportedUserId);
            boolean limit2 = limitRule2(reportType, reportId, reportedUserId);

            if (!limit1 && !limit2)
                return;

            boolean bannedSuccess = false;

            Set<Long> users = Sets.newHashSet();
            if (reportType == ReportType.Topic || reportType == ReportType.TopicComment || reportType == ReportType.UserIcon || reportType == ReportType.AllianceFlag) {
                ReportBan ban = findReportBan(reportType, reportId);
                if (ban != null)
                    return;
                ban = new ReportBan();
                ban.setReportId(reportId);
                ban.setReportType(reportType);
                this.create(ban);

                if (reportType == ReportType.Topic || reportType == ReportType.TopicComment) {
                    bannedSuccess = true;

                    BanService.instance.SystemBanChat(reportedUserId, 0, BanChatType.All);
                } else if (reportType == ReportType.UserIcon) {
                    UserInfo user = AccountService.instance.getUserInfo(reportedUserId);
                    if (user != null) {
                        users.add(reportedUserId);
                        bannedSuccess = true;
                        OperateLogService.instance.recordIconLog(reportedUserId, 8, reportId, 0, 0);
                    }
                } else if (reportType == ReportType.AllianceFlag) {
                    AllianceInfo alliance = AllianceService.instance.getAllianceInfo(reportedUserId);
                    if (alliance != null) {
                        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(alliance.getId());
                        for (AllianceMember mem : members) {
                            if (mem.getRank() >= ConstantConfig.alliance_member_rank4) {
                                users.add(mem.getUserId());
                            }
                        }

                        bannedSuccess = true;
                    }
                }
            } else if (reportType == ReportType.UserName || reportType == ReportType.UserSignature) {
                // UserInfo user =
                // AccountService.instance.getUserInfo(reportedUserId);
                // if (user != null) {
                // users.add(user.getId());
                //
                // if (reportType == ReportType.UserName) {
                // AccountService.instance.setName(user, "Lord" +
                // reportedUserId);// 修改玩家名字
                // } else {
                // AccountExtService.instance.updateSignature(user, ""); //
                // 修改玩家签名
                // }
                //
                // bannedSuccess = true;
                // }
            }

            for (long userId : users) {
                Mails.sendReportBadMail(userId, reportType);
            }

            if (bannedSuccess) {// 清理玩家被举报的数据
                List<ReportInfo> reports = this.findReportList(reportType, reportId);
                for (ReportInfo report : reports) {
                    this.delete(report);
                }
            }

        } catch (Exception exp) {
            LoggerService.error(this.getClass().getSimpleName() + "  log error : " + reportType.name() + "  " + reportId + "  " + exp.getMessage());
        }
    }

    public boolean limitRule1(ReportType reportType, long reportId, long reportedUserId) {
        Set<Long> alliances = Sets.newHashSet();
        List<Map> resultMap = this.storageManager.getMysqlStorageProvider().getDbTool().getList(
                "select user_id from " + ReportInfo.EntryTableName + " where report_id=" + reportId + " and report_type=" + reportType.id(), new Object[] {});
        for (Map row : resultMap) {
            long userId = ((Number) row.get("user_id")).longValue();
            if (userId == UserInfo.ADMIN_USER)
                continue;
            WorldUser temp = WorldUserManager.getInstance().getUserRead(userId);
            if (temp != null) {
                alliances.add(temp.getAllianceId());
            }
        }
        alliances.remove(AllianceInfo.NO_ALLIANCE);
        return alliances.size() >= GlobalConf.instance.getMaxReportAllianceTimes();
    }

    public boolean limitRule2(ReportType reportType, long reportId, long reportedUserId) {
        int limitNum = this.storageManager.getMysqlStorageProvider().getDbTool().getList(
                "select id from " + ReportInfo.EntryTableName + " where report_id=" + reportId + " and report_type=" + reportType.id(), new Object[] {}).size();

        return limitNum >= GlobalConf.instance.getMaxReportTimes();
    }

}
