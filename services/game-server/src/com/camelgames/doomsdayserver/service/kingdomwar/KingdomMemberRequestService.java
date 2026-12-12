package com.camelgames.doomsdayserver.service.kingdomwar;

import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomMemberRequest;

public class KingdomMemberRequestService {

    public static KingdomMemberRequestService instance;

    protected GameStorageManager storageManager;

    public KingdomMemberRequestService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(KingdomMemberRequest req) {
        this.storageManager.create(req);
    }

    public void update(KingdomMemberRequest req) {
        this.storageManager.update(req);
    }

    public void delete(KingdomMemberRequest req) {
        this.storageManager.delete(req);
    }

    public List<KingdomMemberRequest> getMemberRequestList(long warId) {
        return this.storageManager.query(KingdomMemberRequest.class, warId);
    }

    public KingdomMemberRequest getMemberRequestByGid(long warId, int gid) {
        List<KingdomMemberRequest> list = this.getMemberRequestList(warId);
        for (KingdomMemberRequest req : list) {
            tryResetKingdomMemberRequest(req);
            if (req.getGid() == gid)
                return req;
        }
        return null;
    }

    public void tryResetKingdomMemberRequest(KingdomMemberRequest req) {
        if (req.needReset()) {
            req.reset();
            this.update(req);
        }
    }

    public boolean hasMemberReq(long warId) {
        return this.getMemberRequestList(warId).size() > 0;
    }
    
    public void removeAllReq(long warId, long userId) {
        List<KingdomMemberRequest> list = this.getMemberRequestList(warId);
        for (KingdomMemberRequest req : list) {
            if(req.getCandidateList().contains(userId)) {
                req.removeCandidate(userId);
                this.update(req);
            }
        }
    }

}
