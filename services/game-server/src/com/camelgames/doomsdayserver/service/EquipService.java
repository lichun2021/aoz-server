package com.camelgames.doomsdayserver.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Matrix;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.UserTech;
import com.camelgames.doomsdayserver.bean.items.DiamondInfo;
import com.camelgames.doomsdayserver.bean.items.EquipInfo;
import com.camelgames.doomsdayserver.bean.mail.SpyEquip;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.DiamondConf;
import com.camelgames.doomsdayserver.configs.EquipConf;
import com.camelgames.doomsdayserver.configs.EquipConf.EquipLevelConf;
import com.camelgames.doomsdayserver.configs.EquipConfManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewDiamond;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEquip;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

public class EquipService {

    public static EquipService instance;

    private GameStorageManager storageManager;

    public EquipService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(EquipInfo equip) {
        this.storageManager.create(equip);
        CommonResponse.addCreateView(equip.getUserId(), equip.toView());
    }
    
    public void createDiamond(DiamondInfo diamond){
        this.storageManager.create(diamond);
        CommonResponse.addCreateView(diamond.getUserId(), diamond.toView());
    }

    public void update(EquipInfo equip) {
        this.storageManager.update(equip);
        CommonResponse.addUpdateView(equip.getUserId(), equip.toView());
    }
    
    public void updateDiamond(DiamondInfo diamond) {
        this.storageManager.update(diamond);
        CommonResponse.addUpdateView(diamond.getUserId(), diamond.toView());
    }

    public void delete(EquipInfo equip) {
        this.storageManager.delete(equip);
        CommonResponse.addDeleteView(equip.getUserId(), ViewEquip.class, equip.getId());
    }
    
    public void deleteDiamond(DiamondInfo diamond) {
        this.storageManager.delete(diamond);
        CommonResponse.addDeleteView(diamond.getUserId(), ViewDiamond.class, diamond.getId());
    }

    public EquipInfo findById(long userId, long id) {
        return this.storageManager.get(EquipInfo.class, userId, id);
    }
    
    public DiamondInfo findDiamondById(long userId,long id){
        return this.storageManager.get(DiamondInfo.class, userId, id);
    }
    
    public DiamondInfo findDiamond(long userId,int gid,int level){
        List<DiamondInfo> diamonds = findDiamondsByOwnerId(userId);
        for (DiamondInfo diamond : diamonds) {
            if (diamond.getGid() == gid && diamond.getLevel() == level) {
                return diamond;
            }
        }
        return null;
    }
    
    public List<DiamondInfo> findDiamondsByOwnerId(long userId){
        return this.storageManager.query(DiamondInfo.class, userId);
    }

    public List<EquipInfo> findEquipList(long userId) {
        return this.storageManager.query(EquipInfo.class, userId);
    }

    public void processLogin(UserInfo user) {
        UserTech tech = UserTechService.instance.findById(user.getId());
        List<Long> wearIds = tech.getWears();
        for (long id : wearIds) {
            EquipInfo e = this.findById(user.getId(), id);
            if (e != null) {
                e.setWear(true);
                EquipService.instance.update(e);
            }
        }
        tech.clearEquip();
        UserTechService.instance.update(tech);

        List<EquipInfo> oldEquipList = this.findEquipList(user.getId());
        for (EquipInfo oldEquip : oldEquipList) {
            if (oldEquip.getCount() == 1) {
                continue;
            }
            for (int idx = 0; idx < oldEquip.getCount() - 1; idx++) {
                EquipInfo newEquip = new EquipInfo();
                newEquip.setUserId(oldEquip.getUserId());
                newEquip.setGid(oldEquip.getGid());
                newEquip.setLevel(oldEquip.getLevel());
                newEquip.setCount(1);
                this.create(newEquip);
            }
            oldEquip.setCount(1);
            this.update(oldEquip);
        }
        UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(user.getId());
        if(CityService.instance.getCityLevel(user.getId()) >= 14 && userInfoExt != null && userInfoExt.getSendEquipDiamondOpen() == 0){
            Mails.sendEquipDiamondOpen(user.getId(), RewardUtil.from(GlobalConf.instance.getPeripheralOpenMailReward()));
            userInfoExt.setSendEquipDiamondOpen(1);
            AccountExtService.instance.update(userInfoExt);
        }
        
        List<EquipInfo> equipList = this.findEquipList(user.getId());
        for(EquipInfo equip : equipList){
            EquipConf equipConf = ConfigManager.getInstance().getEquipConfMap().get(equip.getGid());
            EquipLevelConf equipLevelConf = equipConf.getEquipLevelConf(equip.getLevel());
            if(equipLevelConf.getPeripheralType().get(2) == 4){
                int diamond1 = equip.getDiamond1();
                int diamond2 = equip.getDiamond2();
                
                if(diamond1 == 0 && diamond2 == 0){
                    continue;
                }
                DiamondConf conf1 = ConfigManager.getInstance().getDiamondConfMap().get(diamond1);
                DiamondConf conf2 = ConfigManager.getInstance().getDiamondConfMap().get(diamond2);
                boolean changed = false;
                if(diamond2 > 0 && conf2 != null && conf2.getType() != 4 && !changed){
                    int temp = diamond2;
                    equip.setDiamond2(equip.getDiamond1());
                    equip.setDiamond1(temp);
                    this.update(equip);
                    changed = true;
                }
                if(diamond1 > 0 && conf1 != null && conf1.getType() == 4 && !changed){
                    int temp = diamond2;
                    equip.setDiamond2(equip.getDiamond1());
                    equip.setDiamond1(temp);
                    this.update(equip);
                }
                
            }
        }
    }

    public EquipInfo findEquip(long userId, int gid, int level) {
        List<EquipInfo> materials = EquipService.instance.findEquipList(userId);
        for (EquipInfo material : materials) {
            if (material.getGid() == gid && material.getLevel() == level) {
                return material;
            }
        }
        return null;
    }

    public void hasEnough(long userId, int gid, int level, int num) {
        EquipInfo equip = findEquip(userId, gid, level);
        Assertion.notNull(equip, "user %d has no material %d, %d", userId, gid, level);
        Assertion.isTrue(equip.getCount() >= num, "user %d material %d , %d, %d count not enough %d", userId, gid, level, equip.getCount(), num);
    }

    public List<ViewEquip> getEquips(long userId) {
        List<ViewEquip> list = Lists.newArrayList();
        List<EquipInfo> equips = EquipService.instance.findEquipList(userId);
        for (EquipInfo temp : equips) {
            list.add(temp.toView());
        }
        return list;
    }

    public List<Integer> toWearList(UserInfo user) {
        List<Integer> result = Lists.newArrayList();
        List<Long> wears = getWearEquipIds(user.getId());
        List<EquipInfo> equips = EquipService.instance.findEquipList(user.getId());
        for (EquipInfo equip : equips) {
            if (wears.contains(equip.getId()) || equip.isWear()) {
                result.add(equip.getGid());
                result.add(equip.getLevel());
            }
        }
        return result;
    }

    public void wear(UserInfo user, long equipId) {
        EquipInfo equip = EquipService.instance.findById(user.getId(), equipId);
        Assertion.notNull(equip, RPCErrorType.ErrorDataError, "user %d has no equip %d", user.getId(), equipId);
        Assertion.isTrue(equip.getUserId() == user.getId(), RPCErrorType.ErrorDataError, "user %d cann't wear equip %d that belongs to user %d", user.getId(), equip.getId(), equip.getUserId());
        int wearSlot = EquipConfManager.getInstance().getEquipSlot(equip.getGid());
        List<EquipInfo> equips = this.findEquipList(user.getId());
        for (EquipInfo temp : equips) {
            int curSlot = EquipConfManager.getInstance().getEquipSlot(temp.getGid());
            if (wearSlot == curSlot) {
                this.unwear(user, temp.getId());
            }
        }
        equip.setWear(true);
        EquipService.instance.update(equip);
    }

    public void unwear(UserInfo user, long equipId) {
        EquipInfo equip = EquipService.instance.findById(user.getId(), equipId);
        Assertion.notNull(equip, RPCErrorType.ErrorDataError, "user %d has no equip %d", user.getId(), equipId);
        Assertion.isTrue(equip.getUserId() == user.getId(), RPCErrorType.ErrorDataError, "user %d cann't unwear equip %d that belongs to user %d", user.getId(), equip.getId(), equip.getUserId());
        equip.setWear(false);
        EquipService.instance.update(equip);
    }

    public List<Long> getWearEquipIds(long userId) {
        Set<Long> wearIds = Sets.newHashSet();
        UserTech tech = UserTechService.instance.findById(userId);
        if (tech != null) {
            wearIds.addAll(tech.getWears());
        }
        List<EquipInfo> equips = this.findEquipList(userId);
        for (EquipInfo equip : equips) {
            if (equip.isWear()) {
                wearIds.add(equip.getId());
            }
        }
        return Lists.newArrayList(wearIds);
    }

    public void updateWearEquipIds(long userId) {
        CommonResponse.getMessage(userId).getUpdate().wears = EquipService.instance.getWearEquipIds(userId);
    }

    public Map<Integer, Integer> getTechEffectMap(UserInfo user) {
        Map<Integer, Integer> map = new HashMap<Integer, Integer>();
        List<Long> wearEquipIds = EquipService.instance.getWearEquipIds(user.getId());
        for (long equipId : wearEquipIds) {
            EquipInfo equip = EquipService.instance.findById(user.getId(), equipId);
            if (equip != null) {
                GameUtility.addAnyValue(map, EquipConfManager.getInstance().getEquipEffects(equip.getGid(), equip.getLevel()));
                if (equip.getDiamond0() > 0) {
                    GameUtility.addAnyValue(map, EquipConfManager.getInstance().getDiamondEffects(equip.getDiamond0()));
                }
                if (equip.getDiamond1() > 0) {
                    GameUtility.addAnyValue(map, EquipConfManager.getInstance().getDiamondEffects(equip.getDiamond1()));
                }
                if (equip.getDiamond2() > 0) {
                    GameUtility.addAnyValue(map, EquipConfManager.getInstance().getDiamondEffects(equip.getDiamond2()));
                }
            }
        }
        Matrix matrix = MatrixService.instance.findById(user.getId());
        if (matrix != null) {
            for (int i = 0; i < matrix.getLevels().size(); i++) {
                int level = matrix.getLevels().get(i);
                if (level >= Matrix.MATRIX_ACTIVE) {
                    GameUtility.addAnyValue(map, EquipConfManager.getInstance().getMatrixEffects(i, level));
                }
            }
        }
        return map;
    }
    
    /**
     * 侦察用 只有矩阵
     * @param userInfo
     * @return
     */
    public Map<Integer, Integer> getSpyMatrixEffect(UserInfo user) {
        Map<Integer, Integer> map = new HashMap<Integer, Integer>();
        Matrix matrix = MatrixService.instance.findById(user.getId());
        if (matrix != null) {
            for (int i = 0; i < matrix.getLevels().size(); i++) {
                int level = matrix.getLevels().get(i);
                if (level >= Matrix.MATRIX_ACTIVE) {
                    GameUtility.addAnyValue(map, EquipConfManager.getInstance().getMatrixEffects(i, level));
                }
            }
        }
        return map;
    }
    
    /**
     * 侦察用 不带外设
     * @param userInfo
     * @return
     */
    public Map<Integer, Integer> getSpyEquipEffect(UserInfo user){
    	 Map<Integer, Integer> map = new HashMap<Integer, Integer>();
         List<Long> wearEquipIds = EquipService.instance.getWearEquipIds(user.getId());
         for (long equipId : wearEquipIds) {
             EquipInfo equip = EquipService.instance.findById(user.getId(), equipId);
             if (equip != null) {
                 GameUtility.addAnyValue(map, EquipConfManager.getInstance().getEquipEffects(equip.getGid(), equip.getLevel()));
             }
         }
         return map;
    }
    
    /**
      * 侦察用 只有外设
     * @param userInfo
     * @return
     */
    public Map<Integer, Integer> getSpyDiamondEffect(UserInfo user){
    	 Map<Integer, Integer> map = new HashMap<Integer, Integer>();
         List<Long> wearEquipIds = EquipService.instance.getWearEquipIds(user.getId());
         for (long equipId : wearEquipIds) {
             EquipInfo equip = EquipService.instance.findById(user.getId(), equipId);
             if (equip != null) {
            	 if (equip.getDiamond0() > 0) {
                     GameUtility.addAnyValue(map, EquipConfManager.getInstance().getDiamondEffects(equip.getDiamond0()));
                 }
                 if (equip.getDiamond1() > 0) {
                     GameUtility.addAnyValue(map, EquipConfManager.getInstance().getDiamondEffects(equip.getDiamond1()));
                 }
                 if (equip.getDiamond2() > 0) {
                     GameUtility.addAnyValue(map, EquipConfManager.getInstance().getDiamondEffects(equip.getDiamond2()));
                 }
             }
         }
         return map;
    }

    public int getTechEffectValue(UserInfo user, TechEffectType type) {
        int count = 0;
        List<Long> wearEquipIds = EquipService.instance.getWearEquipIds(user.getId());
        for (long equipId : wearEquipIds) {
            EquipInfo equip = EquipService.instance.findById(user.getId(), equipId);
            if (equip != null) {
                count += EquipConfManager.getInstance().getEquipEffectValue(equip.getGid(), equip.getLevel(), type);
                if(equip.getDiamond0() > 0){
                   count += EquipConfManager.getInstance().getDiamondEffectValue(equip.getDiamond0(), type);
                }
                if(equip.getDiamond1() > 0){
                    count += EquipConfManager.getInstance().getDiamondEffectValue(equip.getDiamond1(), type);
                }
                if(equip.getDiamond2() > 0){
                    count += EquipConfManager.getInstance().getDiamondEffectValue(equip.getDiamond2(), type);
                }
            }
        }
        Matrix matrix = MatrixService.instance.findById(user.getId());
        if (matrix != null) {
            for (int i = 0; i < matrix.getLevels().size(); i++) {
                int level = matrix.getLevels().get(i);
                if (level >= Matrix.MATRIX_ACTIVE) {
                    count += EquipConfManager.getInstance().getMatrixEffects(i, level, type);
                }
            }
        }
        return count;
    }
    
    public void wearDiamond(UserInfo user, long equipId,long diamondId, int pos) {
        EquipInfo equip = EquipService.instance.findById(user.getId(), equipId);
        DiamondInfo diamond = EquipService.instance.findDiamondById(user.getId(),diamondId);
        Assertion.notNull(equip, RPCErrorType.ErrorDataError, "user %d has no equip %d", user.getId(), equipId);
        Assertion.notNull(diamond, RPCErrorType.ErrorDataError, "user %d has no diamond %d", user.getId(), diamondId);
        Assertion.isTrue(equip.getUserId() == user.getId(), RPCErrorType.ErrorDataError, "user %d cann't wear equip %d that belongs to user %d", user.getId(), equip.getId(), equip.getUserId());
        int diamondType = getEquipPosType(equip, pos);
        DiamondConf diamondConf = ConfigManager.getInstance().getDiamondConfMap().get(diamond.getGid());
        Assertion.isTrue(diamondType != -1 && diamondType == diamondConf.getType(), RPCErrorType.ErrorDataError, "user %d pos not valid %d",user.getId(), pos);
        int wearedDiamond = getWearedDiamondByPos(equip, pos);
//        Assertion.isTrue(wearedDiamond == 0, RPCErrorType.ErrorDataError, "pos not empty user %d diamond %d",user.getId(), wearedDiamond);
        if(wearedDiamond > 0){
            DiamondConf wearedDiamondConf = ConfigManager.getInstance().getDiamondConfMap().get(wearedDiamond);
            Assertion.notNull(wearedDiamondConf, RPCErrorType.ErrorDataError, "user %d wearedDiamondConf null gid %d",user.getId(), wearedDiamond);
            RewardService.getInstance().giveReward(user, wearedDiamond, 1, wearedDiamondConf.getLevel());
        }
      
        RewardService.getInstance().pay(user, diamond.getGid(), 1, diamond.getLevel());
        if(pos == 0){
            equip.setDiamond0(diamond.getGid());
        }else if(pos == 1){
            equip.setDiamond1(diamond.getGid());
        }else if(pos == 2){
            equip.setDiamond2(diamond.getGid());
        }
        EquipService.instance.update(equip);
    }
    
    
    public void unwearDiamond(UserInfo user, long equipId,int pos) {
        EquipInfo equip = EquipService.instance.findById(user.getId(), equipId);
        Assertion.notNull(equip, RPCErrorType.ErrorDataError, "user %d has no equip %d", user.getId(), equipId);
        Assertion.isTrue(equip.getUserId() == user.getId(), RPCErrorType.ErrorDataError, "user %d cann't wear equip %d that belongs to user %d", user.getId(), equip.getId(), equip.getUserId());
        int wearedDiamond = getWearedDiamondByPos(equip, pos);
        
        if(pos == 0){
            equip.setDiamond0(0);
        }else if(pos == 1){
            equip.setDiamond1(0);
        }else if(pos == 2){
            equip.setDiamond2(0);
        }
        DiamondConf diamondConf = ConfigManager.getInstance().getDiamondConfMap().get(wearedDiamond);
        Assertion.notNull(diamondConf, RPCErrorType.ErrorDataError, "pos %d diamondGid %d error",pos, wearedDiamond);
        RewardService.getInstance().giveReward(user, wearedDiamond, 1, diamondConf.getLevel());
        EquipService.instance.update(equip);
    }
    
    public int getEquipPosType(EquipInfo equipInfo, int pos){
        EquipConf equipConf = ConfigManager.getInstance().getEquipConfMap().get(equipInfo.getGid());
        EquipLevelConf equipLevelConf = equipConf.getEquipLevelConf(equipInfo.getLevel());
        List<Integer> diamondTypes = equipLevelConf.getPeripheralType();
        if(pos < 0 || pos >= diamondTypes.size()){
            return -1;
        }
        
        return diamondTypes.get(pos);
    }
    
    
    public int getWearedDiamondByPos(EquipInfo equipInfo, int pos){
        int diamondGid = 0;
        if(pos == 0){
            diamondGid = equipInfo.getDiamond0();
        }else if(pos == 1) {
            diamondGid = equipInfo.getDiamond1();
        }else if(pos == 2){
            diamondGid = equipInfo.getDiamond2();
        }
        
        return diamondGid;
    }
    
    public List<ViewDiamond> getDiamondViews(long userId) {
        List<ViewDiamond> list = Lists.newArrayList();
        List<DiamondInfo> diamonds = findDiamondsByOwnerId(userId);
        for (DiamondInfo temp : diamonds) {
            list.add(temp.toView());
        }
        return list;
    }
    
    
    public List<SpyEquip> getSpyEquips(long userId) {
        List<SpyEquip> spyEquips = Lists.newArrayList();
        List<Long> wearEquipIds = getWearEquipIds(userId);
        for (long equipId : wearEquipIds) {
            EquipInfo equip = EquipService.instance.findById(userId, equipId);
            if (equip != null) {
                SpyEquip spyEquip = new SpyEquip();
                
                spyEquip.gid = equip.getGid();
                spyEquip.level = equip.getLevel();
                
                if (equip.getDiamond0() > 0) {
                    spyEquip.diamondList.add(equip.getDiamond0());
                }
                if (equip.getDiamond1() > 0) {
                    spyEquip.diamondList.add(equip.getDiamond1());
                }
                if (equip.getDiamond2() > 0) {
                    spyEquip.diamondList.add(equip.getDiamond2());
                }
                
                spyEquips.add(spyEquip);
            }
        }
        return spyEquips;
    }
    
    public void addDecomposeEquipLog(EquipInfo equip) {
        try {
            RewardLog log = new RewardLog(equip.getGid(), equip.getLevel(), 1, String.valueOf(equip.getId()));
            log.setLogName("decompose_equip");
            RequestContext.addRewardLog(equip.getUserId(), log);
        } catch (Exception e) {
            LoggerService.error("add building timeleft log error");
        }
    }
    
    /**
     * 获取穿戴在身上的装备已连接上的x阶级宝石的个数
     * @param rank
     * @param calcGreater 是否包含以上等级
     * @return
     */
    public int getWearEquipDiamondCountByRank(long userId, int rank, boolean calcGreater) {
        int count = 0;
        List<EquipInfo> equips = EquipService.instance.findEquipList(userId);
        for (EquipInfo equip : equips) {
            if (equip.getDiamond0() > 0) {
                DiamondConf diamondConf = ConfigManager.getInstance().getDiamondConfMap().get(equip.getDiamond0());
                if (calcGreater) {
                    if (diamondConf.getRank() >= rank) {
                        count++;
                    }
                } else {
                    if (rank == diamondConf.getRank()) {
                        count++;
                    }
                }
            }
            if (equip.getDiamond1() > 0) {
                DiamondConf diamondConf = ConfigManager.getInstance().getDiamondConfMap().get(equip.getDiamond1());
                if (calcGreater) {
                    if (diamondConf.getRank() >= rank) {
                        count++;
                    }
                } else {
                    if (rank == diamondConf.getRank()) {
                        count++;
                    }
                }
            }
            if (equip.getDiamond2() > 0) {
                DiamondConf diamondConf = ConfigManager.getInstance().getDiamondConfMap().get(equip.getDiamond2());
                if (calcGreater) {
                    if (diamondConf.getRank() >= rank) {
                        count++;
                    }
                } else {
                    if (rank == diamondConf.getRank()) {
                        count++;
                    }
                }
            }
        }
        return count;
    }
    
    /**
     * 获取x阶级宝石的个数
     * @param rank
     * @param calcGreater 是否包含以上等级
     * @return
     */
    public int getDiamondCountByRank(long userId, int rank, boolean calcGreater) {
        int count = getWearEquipDiamondCountByRank(userId, rank, calcGreater);
        List<DiamondInfo> diamonds = findDiamondsByOwnerId(userId);
        for (DiamondInfo diamond : diamonds) {
            DiamondConf diamondConf = ConfigManager.getInstance().getDiamondConfMap().get(diamond.getGid());
            if (calcGreater) {
                if (diamondConf.getRank() >= rank) {
                    count += diamond.getCount();
                }
            } else {
                if (rank == diamondConf.getRank()) {
                    count += diamond.getCount();
                }
            }
        }
        return count;
    }

}
