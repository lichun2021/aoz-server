package com.camelgames.doomsdayserver.service.alliance;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameEnums.AllianceRelationType;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.AllianceRelation;
import com.camelgames.doomsdayserver.bean.AllianceRelationRequest;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.world.AllianceRelationManager;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

public class AllianceRelationRequestService {

    public static AllianceRelationRequestService instance;

    protected GameStorageManager storageManager;

    public AllianceRelationRequestService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(AllianceRelationRequest allianceRelationRequest) {
        this.storageManager.create(allianceRelationRequest);

        this.pushAllianceRequestAuditNum(allianceRelationRequest.getAllianceId());
        this.pushAllianceRequestAuditNum(allianceRelationRequest.getTargetAllianceId());
    }

    public void delete(AllianceRelationRequest allianceRelationRequest) {
        this.storageManager.delete(allianceRelationRequest);

        this.pushAllianceRequestAuditNum(allianceRelationRequest.getAllianceId());
        this.pushAllianceRequestAuditNum(allianceRelationRequest.getTargetAllianceId());
    }

    public void update(AllianceRelationRequest allianceRelationRequest) {
        this.storageManager.update(allianceRelationRequest);

        this.pushAllianceRequestAuditNum(allianceRelationRequest.getAllianceId());
        this.pushAllianceRequestAuditNum(allianceRelationRequest.getTargetAllianceId());
    }

    public AllianceRelationRequest findById(long allianceId, long id) {
        return this.storageManager.get(AllianceRelationRequest.class, allianceId, id);
    }

    public List<AllianceRelationRequest> findApplyList(long allianceId) {
        return this.storageManager.query(AllianceRelationRequest.class, allianceId);
    }

    @SuppressWarnings("rawtypes")
    public List<AllianceRelationRequest> findAuditList(long targetAllianceId) {
        List<AllianceRelationRequest> list = Lists.newArrayList();

        List<Map> rows = this.storageManager.getMysqlStorageProvider().getDbTool().getList(
                "select id from " + AllianceRelationRequest.EntryTableName + " where target_alliance_id=" + targetAllianceId, new Object[] {});
        for (Map row : rows) {
            long id = ((Number) row.get("id")).longValue();

            AllianceRelationRequest request = this.findById(targetAllianceId, id);
            if (request != null) {
                list.add(request);
            }
        }
        return list;
    }

    public AllianceRelationRequest find(long allianceId, long targetAllianceId) {
        List<AllianceRelationRequest> list = this.findApplyList(allianceId);
        for (AllianceRelationRequest request : list) {
            if (request.getTargetAllianceId() == targetAllianceId)
                return request;
        }
        return null;
    }

    public void apply(long userId, long allianceId, long targetAllianceId) {
        Assertion.isTrue(GlobalConf.instance.getFamilyNum() > AllianceRelationService.instance.getAllianceFamilyNum(targetAllianceId), RPCErrorType.ErrorAllianceFamilyMaxNum,
                "alliance %d has max family num", targetAllianceId);
        Assertion.isTrue(GlobalConf.instance.getFamilyNum() > AllianceRelationService.instance.getAllianceFamilyNum(allianceId), RPCErrorType.ErrorAllianceFamilyMaxNum,
                "alliance %d has max family num", allianceId);
        Assertion.isFalse(AllianceRelationManager.instance.isReject(allianceId, targetAllianceId), RPCErrorType.ErrorAllianceRelationRequest1, "");

        AllianceRelationRequest temp = this.find(allianceId, targetAllianceId);
        if (temp != null)
            return;

        AllianceRelation relation = AllianceRelationService.instance.findRelationship(allianceId, targetAllianceId);
        if (relation != null && relation.getRelation() == AllianceRelationType.family)
            return;

        AllianceRelationRequest request = new AllianceRelationRequest();
        request.setUserId(userId);
        request.setAllianceId(allianceId);
        request.setTargetAllianceId(targetAllianceId);
        request.setRelation(AllianceRelationType.family);

        this.create(request);

        // 检查两个联盟的审核列表，如果大于5个，直接删除多余的5个的申请
        clearTooMuchAuditRequest(allianceId);
        clearTooMuchAuditRequest(targetAllianceId);
    }

    public void ingoreAll(long allianceId) {
        List<AllianceRelationRequest> requests = this.findApplyList(allianceId);
        for (AllianceRelationRequest request : requests) {
            this.delete(request);
        }
    }

    public void allowApply(long allianceId, long requestId) {
        AllianceRelationRequest request = this.findById(allianceId, requestId);
        if (request != null) {
            Assertion.isTrue(request.getTargetAllianceId() == allianceId, RPCErrorType.ErrorDataError, "alliance id %d is not the audit alliance", allianceId);
            this.delete(request);

            Assertion.isTrue(AllianceRelationService.instance.getAllianceFamilyNum(request.getAllianceId()) < GlobalConf.instance.getFamilyNum(), RPCErrorType.ErrorAllianceFamilyMaxNum,
                    "alliance %d family num too much", request.getAllianceId());
            Assertion.isTrue(AllianceRelationService.instance.getAllianceFamilyNum(request.getTargetAllianceId()) < GlobalConf.instance.getFamilyNum(), RPCErrorType.ErrorAllianceFamilyMaxNum,
                    "alliance %d family num too much", request.getTargetAllianceId());

            AllianceRelation old1 = AllianceRelationService.instance.findRelationship(request.getAllianceId(), request.getTargetAllianceId());
            if (old1 != null)
                AllianceRelationService.instance.delete(old1);
            AllianceRelation old2 = AllianceRelationService.instance.findRelationship(request.getTargetAllianceId(), request.getAllianceId());
            if (old2 != null)
                AllianceRelationService.instance.delete(old2);

            AllianceRelation r1 = new AllianceRelation();
            r1.setAllianceId(request.getAllianceId());
            r1.setRelation(request.getRelation());
            r1.setTargetAllianceId(request.getTargetAllianceId());
            AllianceRelationService.instance.create(r1);

            AllianceRelation r2 = new AllianceRelation();
            r2.setAllianceId(request.getTargetAllianceId());
            r2.setRelation(request.getRelation());
            r2.setTargetAllianceId(request.getAllianceId());
            AllianceRelationService.instance.create(r2);

            List<Long> updateAllianceLists = Lists.newArrayList(request.getAllianceId(), request.getTargetAllianceId());
            AllianceRelationService.instance.pushAllianceRelationList(updateAllianceLists);
            AllianceRelationService.instance.syncMapData(updateAllianceLists);

            Mails.sendRelationMail(request.getAllianceId(), request.getTargetAllianceId(), AllianceRelationType.family);
        }
    }

    public void rejectApply(long allianceId, long requestId) {
        AllianceRelationRequest request = this.findById(allianceId, requestId);
        if (request != null) {
            AllianceRelationManager.instance.reject(request.getAllianceId(), request.getTargetAllianceId());
            this.delete(request);
        }
    }

    public void rejectAll(long allianceId) {
        List<AllianceRelationRequest> requests = this.findAuditList(allianceId);
        for (AllianceRelationRequest request : requests) {
            this.rejectApply(allianceId, request.getId());
        }
    }

    public void abort(long allianceId, long requestId) {
        AllianceRelationRequest request = this.findById(allianceId, requestId);
        if (request != null) {
            Assertion.isTrue(request.getAllianceId() == allianceId, RPCErrorType.ErrorDataError, "alliance id %d is not the audit alliance", allianceId);
            this.delete(request);
        }
    }

    @SuppressWarnings("unchecked")
    public void dismissAlliance(long allianceId) {
        List<Long> ids = this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList(
                "select id from " + AllianceRelationRequest.EntryTableName + " where alliance_id=" + allianceId + " or target_alliance_id=" + allianceId, Long.class);
        for (long id : ids) {
            AllianceRelationRequest relation = this.findById(allianceId, id);
            if (relation != null)
                this.delete(relation);
        }
    }

    public int getAuditNum(long userId) {
        int size = 0;
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
        if (worldUser.hasAlliance()) {
            AllianceMember member = AllianceService.instance.getAllianceMember(worldUser.getAllianceId(), worldUser.getId());
            if (member != null && member.getRank() >= ConstantConfig.alliance_member_rank4) {
                List<AllianceRelationRequest> request = this.findAuditList(worldUser.getAllianceId());
                for (AllianceRelationRequest req : request) {
                    WorldAlliance worldAlliance1 = WorldAllianceManager.getInstance().getAllianceRead(req.getAllianceId());
                    WorldAlliance worldAlliance2 = WorldAllianceManager.getInstance().getAllianceRead(req.getTargetAllianceId());
                    if (worldAlliance1 != null && worldAlliance2 != null) {
                        size += 1;
                    }
                }
            }
        }
        return size;
    }

    public void pushAllianceRequestAuditNum(long allianceId) {
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
        for (AllianceMember mem : members) {
            if (mem.getRank() >= ConstantConfig.alliance_member_rank4 && WorldUserManager.getInstance().isOnline(mem.getUserId()))
                CommonResponse.getUpdate(mem.getUserId()).auditFamilyNum = this.getAuditNum(mem.getUserId());
        }
    }

    public void clearTooMuchAuditRequest(long allianceId) {
        Set<Long> allianceIds = Sets.newHashSet();
        List<AllianceRelationRequest> auditList = this.findAuditList(allianceId);
        if (auditList.size() > GlobalConf.instance.getMaxAllianceRelationRequestNum()) {
            Collections.sort(auditList, new Comparator<AllianceRelationRequest>() {
                @Override
                public int compare(AllianceRelationRequest o1, AllianceRelationRequest o2) {
                    if (o1.getId() == o2.getId())
                        return 0;
                    return o2.getId() > o1.getId() ? 1 : -1;
                }
            });
            List<AllianceRelationRequest> temp = auditList.subList(GlobalConf.instance.getMaxAllianceRelationRequestNum(), auditList.size());
            for (AllianceRelationRequest req : temp) {
                this.delete(req);

                allianceIds.add(req.getAllianceId());
                allianceIds.add(req.getTargetAllianceId());
            }
        }

        List<AllianceRelationRequest> applyList = this.findApplyList(allianceId);
        if (applyList.size() > GlobalConf.instance.getMaxAllianceRelationRequestNum()) {
            Collections.sort(applyList, new Comparator<AllianceRelationRequest>() {
                @Override
                public int compare(AllianceRelationRequest o1, AllianceRelationRequest o2) {
                    if (o1.getId() == o2.getId())
                        return 0;
                    return o2.getId() > o1.getId() ? 1 : -1;
                }
            });
            List<AllianceRelationRequest> temp = applyList.subList(GlobalConf.instance.getMaxAllianceRelationRequestNum(), applyList.size());
            for (AllianceRelationRequest req : temp) {
                this.delete(req);
                allianceIds.add(req.getAllianceId());
                allianceIds.add(req.getTargetAllianceId());
            }
        }

        for (long temp : allianceIds)
            pushAllianceRequestAuditNum(temp);
    }

    @SuppressWarnings("rawtypes")
    public void deleteAllianceRelationRequest(long allianceId, long allianceId2) {
        List<Map> rows = this.storageManager.getMysqlStorageProvider().getDbTool().getList(
                "select id from " + AllianceRelationRequest.EntryTableName + " where (alliance_id=" + allianceId + " and target_alliance_id=" + allianceId2 + ") or (alliance_id=" + allianceId2
                        + " and target_alliance_id=" + allianceId + ")", new Object[] {});
        for (Map row : rows) {
            long id = ((Number) row.get("id")).longValue();

            AllianceRelationRequest request = this.findById(allianceId, id);
            if (request != null)
                this.delete(request);
        }
    }

}
