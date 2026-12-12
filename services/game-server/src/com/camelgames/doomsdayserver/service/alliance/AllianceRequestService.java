package com.camelgames.doomsdayserver.service.alliance;

import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameEnums.AllianceRequestStatus;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.AllianceMemberRequest;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class AllianceRequestService {
    public static AllianceRequestService instance;
    GameStorageManager storageManager;

    public AllianceRequestService() {
        instance = this;
    }

    public void create(AllianceMemberRequest request) {
        storageManager.create(request);
        updateAllianceMemberRequestCount(request.getAllianceId());
    }

    public void delete(AllianceMemberRequest request) {
        storageManager.delete(request);
        updateAllianceMemberRequestCount(request.getAllianceId());
    }

    public void processLogin(UserInfo user) {
        if (user.hasAlliance() && AllianceService.instance.isAllianceManager(user.getId())) {
            List<AllianceMemberRequest> requests = AllianceRequestService.instance.getAllianceMemberRequestList(user.getAllianceId());
            for (AllianceMemberRequest request : requests) {
                if (!WorldUserManager.getInstance().isLocalUser(request.getUserId())) {
                    this.storageManager.delete(request);
                    continue;
                }
                WorldUser requestUser = WorldUserManager.getInstance().getUserRead(request.getUserId());
                if (requestUser == null || requestUser.hasAlliance()) {
                    this.storageManager.delete(request);
                }
            }
        }
    }

    private void updateAllianceMemberRequestCount(long allianceId) {
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
        for (AllianceMember member : members) {
            if (AllianceService.instance.isAllianceManager(member.getUserId())) {
                WorldUser user = WorldUserManager.getInstance().getUserRead(member.getUserId());
                int count = this.getAllianceMemberRequestList(allianceId).size();
                CommonResponse.getUpdate(user.getId()).memberRequestCount = count;
            }
        }
    }

    public List<AllianceMemberRequest> getAllianceMemberRequestList(long allianceId) {
        List<AllianceMemberRequest> reqs = storageManager.query(AllianceMemberRequest.class, allianceId);
        List<AllianceMemberRequest> ret = Lists.newArrayList();
        for (AllianceMemberRequest req : reqs) {
            if (WorldUserManager.getInstance().isLocalUser(req.getUserId()) && WorldAllianceManager.getInstance().hasAlliance(req.getAllianceId())) {
                ret.add(req);
            }
        }
        return reqs;
    }

    public AllianceRequestStatus getAllianceRequestStatus(long userId, long allianceId) {
        AllianceRequestStatus status = AllianceRequestStatus.canJoin;
        AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(allianceId);
        AllianceMember member = AllianceService.instance.getAllianceMember(allianceId, userId);

        if (member == null) {
            if (allianceInfo.isNeedVerify()) {
                AllianceMemberRequest memberRequest = getAllianceMemberRequest(allianceId, userId);
                if (memberRequest == null) {
                    status = AllianceRequestStatus.canRequest;
                } else {
                    status = AllianceRequestStatus.requesting;
                }
            } else {
                status = AllianceRequestStatus.canJoin;
            }
        } else {
            status = AllianceRequestStatus.selfAlliance;
        }

        return status;
    }

    public AllianceMemberRequest getAllianceMemberRequest(long allianceId, long userId) {
        List<AllianceMemberRequest> requests = getAllianceMemberRequestList(allianceId);
        for (AllianceMemberRequest request : requests) {
            if (request.getUserId() == userId) {
                return request;
            }
        }
        return null;
    }

    public void apply(long userId, long allianceId) {
        if (AllianceService.instance.isAllianceMemberFull(allianceId)) {
            throw RPCExceptions.error(RPCErrorType.ErrorAllianceMaxNum);
        }
        AllianceService.instance.checkAlliUserSameSvr(userId, allianceId);
        AllianceMemberRequest request = this.getAllianceMemberRequest(allianceId, userId);
        if (request != null) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        request = new AllianceMemberRequest();
        request.setTime(Time.nowInt());
        request.setAllianceId(allianceId);
        request.setUserId(userId);
        create(request);
    }

    public void rejectApply(AllianceMemberRequest request) {
        if (request == null) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        delete(request);
    }

    public void rejectAll(long allianceId) {
        for (AllianceMemberRequest request : this.getAllianceMemberRequestList(allianceId)) {
            rejectApply(request);
        }
    }

    public void allowApply(long allianceId, long userId, String leader) {
        AllianceMemberRequest request = this.getAllianceMemberRequest(allianceId, userId);
        if (request == null) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        AllianceService.instance.checkAlliUserSameSvr(userId, allianceId);

        AllianceMember mem = AllianceService.instance.getAllianceMember(allianceId, userId);
        if (mem == null || mem.getAllianceId() == AllianceInfo.NO_ALLIANCE)
            AllianceService.instance.joinAlliance(userId, allianceId, leader);
        this.delete(request);
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }
}
