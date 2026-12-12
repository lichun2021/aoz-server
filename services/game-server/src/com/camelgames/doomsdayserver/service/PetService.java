package com.camelgames.doomsdayserver.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.BuildingStatus;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.PetSkillType;
import com.camelgames.doomsdayserver.GameEnums.PetStatus;
import com.camelgames.doomsdayserver.GameEnums.WarriorType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.Pet;
import com.camelgames.doomsdayserver.bean.PetSkill;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.PassiveSpellConf;
import com.camelgames.doomsdayserver.configs.PetAdvanceConf;
import com.camelgames.doomsdayserver.configs.PetConf;
import com.camelgames.doomsdayserver.configs.PetConfManager;
import com.camelgames.doomsdayserver.configs.PetPassiveSpellConf;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewPet;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewPetSkill;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.FinishedPetIncubateEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.ServerUtility;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class PetService {
    public static PetService instance;
    protected GameStorageManager storageManager;

    public PetService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createPet(Pet pet) {
        this.storageManager.create(pet);
        CommonResponse.getMessage(pet.getUserId()).getCreate().pet = ViewService.instance.createPetView(pet);
    }

    public void updatePet(Pet pet) {
        this.storageManager.update(pet);
        CommonResponse.getMessage(pet.getUserId()).getUpdate().pet = ViewService.instance.createPetView(pet);
    }

    public <T extends EntryObject> T findById(Class<T> clazz, long id) {
        return this.storageManager.getCross(clazz, id);
    }

    public <T extends EntryObject> List<T> findByOwnerId(Class<T> clazz, long userId) {
        return this.storageManager.query(clazz, userId);
    }

    public void createPetSkill(PetSkill skill) {
        this.storageManager.create(skill);
        CommonResponse.getMessage(skill.getUserId()).getCreate().add(ViewService.instance.createPetSkillView(skill));
        UserStatisticService.instance.refreshPet(skill.getUserId());
    }

    public void createPassivePetSkill(UserInfo user, int gid, int level) {
        Assertion.isTrue(PetConfManager.getInstance().getPetSkillType(gid) == PetSkillType.passive, RPCErrorType.ErrorDataError, "user %d create Passive pet skill type=%d is active skill ", user
                .getId(), gid);
        PetSkill petSkill = new PetSkill();
        petSkill.setUserId(user.getId());
        petSkill.setGid(gid);
        petSkill.setLevel(level);
        petSkill.setXp(0);
        petSkill.setUsed(false);
        this.createPetSkill(petSkill);
    }

    public void updatePetSkill(PetSkill skill) {
        this.storageManager.update(skill);
        CommonResponse.getMessage(skill.getUserId()).getUpdate().add(ViewService.instance.createPetSkillView(skill));
        UserStatisticService.instance.refreshPet(skill.getUserId());
    }

    public void deletePetSkill(PetSkill skill) {
        this.storageManager.delete(skill);
        CommonResponse.getMessage(skill.getUserId()).getDelete().add(ViewPetSkill.class, skill.getId());
        UserStatisticService.instance.refreshPet(skill.getUserId());
    }

    public Pet getPet(long userId) {
        return this.findById(Pet.class, userId);
    }

    public PetSkill getPetSkill(long userId, long id) {
        List<PetSkill> list = queryPetSkills(userId);
        for (PetSkill skill : list) {
            if (skill.getId() == id) {
                return skill;
            }
        }
        return null;
    }

    public List<PetSkill> queryPetSkills(long userId) {
        return this.findByOwnerId(PetSkill.class, userId);
    }

    public List<PetSkill> getActivePetSkills(long userId) {
        List<PetSkill> list = new ArrayList<PetSkill>();
        Pet pet = this.getPet(userId);
        if (pet == null || pet.getStatus() != PetStatus.active) {
            return list;
        } else {
            List<PetSkill> allList = queryPetSkills(userId);
            for (PetSkill skill : allList) {
                if (skill.getType() == PetSkillType.active) {
                    list.add(skill);
                }
            }
            return list;
        }
    }

    public List<PetSkill> getPassivePetSkills(long userId) {
        List<PetSkill> list = new ArrayList<PetSkill>();
        Pet pet = this.getPet(userId);
        if (pet == null || pet.getStatus() != PetStatus.active) {
            return list;
        } else {
            List<PetSkill> allList = queryPetSkills(userId);
            for (PetSkill skill : allList) {
                if (skill.getType() == PetSkillType.passive) {
                    list.add(skill);
                }
            }
        }
        return list;
    }

    public List<PetSkill> getUsePassivePetSkills(long userId) {
        List<PetSkill> list = getPassivePetSkills(userId);
        List<PetSkill> usedList = new ArrayList<PetSkill>();
        for (PetSkill skill : list) {
            if (skill.isUsed()) {
                usedList.add(skill);
            }
        }
        return usedList;
    }

    public void onBootstrap() {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        List<Map> resultList = dbTool.getList("select user_id,finish_time from pet where status=" + PetStatus.incubate.id(), new Object[] {});
        for (Map row : resultList) {
            long user_id = ((Number) row.get("user_id")).longValue();
            int finish_time = ((Number) row.get("finish_time")).intValue();
            ScheduleEventManager.instance.submit(new FinishedPetIncubateEvent(user_id, finish_time));
        }
    }

    public void processLogin(UserInfo user) {
        checkPetStatus(user);
        Pet pet = this.getPet(user.getId());
        if (pet != null && !pet.isIdle()) {
            TroopInfo troop = TroopService.instance.getTroopInfo(user.getId(), pet.getTroopId());
            if (troop == null) {
                pet.setTroopId(0);
                this.updatePet(pet);
            }
        }
    }

    public void checkPetStatus(UserInfo user) {
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        if (CityService.instance.getBuildingCount(user, GlobalType.cityPetDen.getId()) > 0 && cityLevel < GlobalConf.instance.getPetOpenLevel()) {
            // 测试服使用，刷新错的状态
            updatePetDenStatus(user, PetStatus.dormant, 0);
            return;
        }
        if (CityService.instance.getBuildingCount(user, GlobalType.cityPetDen.getId()) == 0 || cityLevel < GlobalConf.instance.getPetOpenLevel()) {
            return;
        }
        Pet pet = this.getPet(user.getId());
        if (pet == null) {
            pet = new Pet();
            pet.setUserId(user.getId());
            pet.setStatus(PetStatus.dormant);
            pet.setName("");
            this.createPet(pet);
        }
        if (pet.getStatus() == PetStatus.incubate && pet.getFinishTime() < Time.nowInt()) {
            finishedIncubatePet(user);
            return;
        }
        updatePetDenStatus(user, pet.getStatus(), pet.getFinishTime());
        if (pet.getStatus() == PetStatus.active && !pet.isIdle()) {
            boolean inBattle = false;
            for (TroopInfo troop : TroopService.instance.getTroopInfoList(user.getId())) {
                Map<Integer, Integer> soldiers = troop.getSoldiers();
                if (this.soldiersConstainsPet(soldiers)) {
                    inBattle = true;
                    break;
                }
            }
            if (!inBattle) {
                pet.setTroopId(0);
                this.updatePet(pet);
            }
        }
        checkUserPetSkill(user);

    }

    public void incubatePet(UserInfo user, int warriorType) {
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        Assertion.isTrue(cityLevel >= GlobalConf.instance.getPetOpenLevel(), RPCErrorType.ErrorDataError, "user %d incubate pet city level %d", user.getId(), cityLevel);
        Pet pet = this.getPet(user.getId());
        Assertion.notNull(pet, RPCErrorType.ErrorDataError, "user %d incubate pet is null", user.getId());
        Assertion.isTrue(pet.getStatus() == PetStatus.dormant, RPCErrorType.ErrorDataError, "user %d incubate pet  status is %s", user.getId(), pet.getStatus().name());
        PetConf conf = PetConfManager.getInstance().getPetLevelConf(IdEnum.get(WarriorType.class, warriorType), 0);
        pet.setGid(conf.getGid());
        pet.setStatus(PetStatus.incubate);
        pet.setFinishTime(Time.nowInt() + GlobalConf.instance.getPetIncubateTime());
        this.updatePet(pet);
        updatePetDenStatus(user, PetStatus.incubate, pet.getFinishTime());
        ScheduleEventManager.instance.submit(new FinishedPetIncubateEvent(pet.getUserId(), pet.getFinishTime()));
//        TutorialService.instance.finishSpecialStep(user.getId(), TutorialService.instance.petStep);
//        UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.ChoosePet, 0);
    }

    public void updatePetDenStatus(UserInfo user, PetStatus status, int time) {
        Building building = CityService.instance.getBuilding(user, GlobalType.cityPetDen.getId());
        switch (status) {
        case dormant:
            if (building != null && building.getStatus() != BuildingStatus.inactive) {
                building.setStatus(BuildingStatus.inactive);
                CityService.instance.update(building);
                CommonResponse.getMessage(user.getId()).getUpdate().add(ViewService.instance.createBuildingView(building));
            }
            break;
        case incubate:
            Assertion.notNull(building, RPCErrorType.ErrorDataError, "user %d incubate pet buding is null", user.getId());
            if (building.getStatus() != BuildingStatus.construct) {
                building.setStatus(BuildingStatus.construct);
                building.setFinishTime(time);
                CityService.instance.update(building);
                CommonResponse.getMessage(user.getId()).getUpdate().add(ViewService.instance.createBuildingView(building));
            }
            break;
        case active:
            Assertion.notNull(building, RPCErrorType.ErrorDataError, "user %d incubate pet buding is null", user.getId());
            if (building.getStatus() != BuildingStatus.idle) {
                building.setStatus(BuildingStatus.idle);
                building.setFinishTime(0);
                CityService.instance.update(building);
                CommonResponse.getMessage(user.getId()).getUpdate().add(ViewService.instance.createBuildingView(building));
            }
            break;
        }

    }

    public void finishedIncubatePet(UserInfo user) {
        if (user == null) {
            return;
        }
        Pet pet = this.getPet(user.getId());
        if (pet == null || pet.getStatus() != PetStatus.incubate) {
            return;
        }
        pet.setStatus(PetStatus.active);
        pet.setStamina(GlobalConf.instance.getPetStaminaMax());
        pet.setLastUpdateStaminaTime(Time.nowInt());
        pet.setFinishTime(0);
        this.updatePet(pet);
        checkUserPetSkill(user);
        updatePetDenStatus(user, PetStatus.active, 0);
        UserStatisticService.instance.refreshPet(user.getId());
        CommonResponse.getMessage(user.getId()).getUpdate().pet = ViewService.instance.createPetView(pet);
//        TutorialService.instance.finishSpecialStep(user.getId(), TutorialService.instance.petStep);
        
//        UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.ChoosePet, 0);
//        UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.PetLevel, 0);
    }

    public void changePet(UserInfo user, int type) {
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        Assertion.isTrue(cityLevel >= GlobalConf.instance.getPetOpenLevel(), RPCErrorType.ErrorDataError, "user %d incubate pet city level %d", user.getId(), cityLevel);
        Pet pet = this.getPet(user.getId());
        Assertion.notNull(pet, RPCErrorType.ErrorDataError, "user %d incubate pet is null", user.getId());
        Assertion.isTrue(pet.isIdle(), RPCErrorType.ErrorPetInUse, "user %d pet is in use troop %d", user.getId(), pet.getTroopId());
        int mojo = GlobalConf.instance.getPetChangeMojo();
        RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), mojo);
        WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(pet.getGid());
        WarriorType targetType = IdEnum.get(WarriorType.class, type);
        PetConf targetPetLevel = PetConfManager.getInstance().getPetLevelConf(targetType, conf.getLevel());
        pet.setGid(targetPetLevel.getGid());
        this.updatePet(pet);
        checkUserPetSkill(user);
        WorldUserManager.getInstance().refreshUser(user.getId());
    }

    public void changePetName(UserInfo user, String name) {
        name = StringUtils.trim(name);
        name = name.replace("%", "");
        name = GameUtility.eraseEmojis(name);
        Assertion.isTrue(name.length() <= 16 && name.length() >= 2, RPCErrorType.ErrorDataError, "user name length must in range [2,16]");
        Assertion.isTrue(ServerUtility.checkInvalidChar(name), RPCErrorType.ErrorSetNameInvalidChar, "user %d invalid name", user.getId());

        int cityLevel = CityService.instance.getCityLevel(user.getId());
        Assertion.isTrue(cityLevel >= GlobalConf.instance.getPetOpenLevel(), RPCErrorType.ErrorDataError, "user %d incubate pet city level %d", user.getId(), cityLevel);
        Pet pet = this.getPet(user.getId());
        Assertion.notNull(pet, RPCErrorType.ErrorDataError, "user %d incubate pet is null", user.getId());
        int mojo = GlobalConf.instance.getPetChangeNameMojo();
        RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), mojo);
        pet.setName(name);
        this.updatePet(pet);
    }

    // 假设主动技能不会重复(不会掉落卷轴)
    public void checkUserPetSkill(UserInfo user) {
        Pet pet = this.getPet(user.getId());
        if (pet == null || pet.getStatus() != PetStatus.active) {
            return;
        }
        List<Integer> skillGids = pet.getPetActiveSkillGids();
        List<PetSkill> actList = this.getActivePetSkills(user.getId());
        Map<Integer, PetSkill> skillMap = new HashMap<Integer, PetSkill>();
        for (int i = 0; i < actList.size(); i++) {
            PetSkill skill = actList.get(i);
            if (skill.getGid() != skillGids.get(skill.getSlot() - 1)) {
                skill.setGid(skillGids.get(skill.getSlot() - 1));
                this.updatePetSkill(skill);
            }
            if (skillMap.containsKey(skill.getGid())) {
                PetSkill oldSkill = skillMap.get(skill.getGid());
                if (skill.getLevel() > oldSkill.getLevel()) {
                    this.deletePetSkill(oldSkill);
                    skillMap.put(skill.getGid(), skill);
                }
            } else {
                skillMap.put(skill.getGid(), skill);
            }
        }
        for (int i = 0; i < skillGids.size(); i++) {
            int gid = skillGids.get(i);
            if (!skillMap.containsKey(gid)) {
                PetSkill skill = new PetSkill();
                skill.setGid(gid);
                skill.setUserId(user.getId());
                skill.setUsed(true);
                skill.setSlot(i + 1);
                this.createPetSkill(skill);
            }
        }

    }

    public ViewPet createPetView(UserInfo user) {
        Pet pet = this.getPet(user.getId());
        if (pet != null) {
            return ViewService.instance.createPetView(pet);
        }
        return null;
    }

    public List<ViewPetSkill> createPetSkillView(UserInfo user) {
        List<ViewPetSkill> skills = new ArrayList<ViewPetSkill>();
        Pet pet = this.getPet(user.getId());
        if (pet == null || pet.getStatus() != PetStatus.active) {
            return skills;
        }
        List<PetSkill> list = queryPetSkills(user.getId());
        for (PetSkill skill : list) {
            skills.add(ViewService.instance.createPetSkillView(skill));
        }
        return skills;
    }

    public void usePetSkill(UserInfo user, long skillId, int slot) {
        PetSkill skill = getPetSkill(user.getId(), skillId);
        List<PetSkill> list = queryPetSkills(user.getId());
        for (PetSkill oldSkill : list) {
            if (oldSkill.getType() == PetSkillType.passive && oldSkill.getSlot() == slot) {
                oldSkill.setSlot(0);
                oldSkill.setUsed(false);
                this.updatePetSkill(oldSkill);
            }
        }
        skill.setSlot(slot);
        skill.setUsed(true);
        this.updatePetSkill(skill);
        CityService.instance.refreshUserEffects(user);
    }

    public void upgradePetSkill(UserInfo user, long skillId, List<Long> targetIds, List<Integer> skillXpCard) {
        PetSkill skill = getPetSkill(user.getId(), skillId);
        int preLevel = skill.getLevel();
        int preXp = skill.getXp();
        Pet pet = this.getPet(user.getId());
        WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(pet.getGid());

        Assertion.isTrue(skill.getLevel() < warriorConf.getLevel(), RPCErrorType.ErrorDataError, "user %d upgrade pet skill %d ,skill level %d >pet level %d ", user.getId(), skill.getId(), skill
                .getLevel(), warriorConf.getLevel());
        int maxLevel = PetConfManager.getInstance().getPetSkillMaxLevel(skill.getGid());
        Assertion.isTrue(skill.getLevel() < maxLevel, RPCErrorType.ErrorDataError, "user %d upgrade pet skill %d ,skill level %d >max level %d ", user.getId(), skill.getId(), skill.getLevel(),
                maxLevel);
        int totalXp = 0;
        for (int i = 0; i < skillXpCard.size() / 2; i++) {
            int level = skillXpCard.get(i * 2);
            int count = skillXpCard.get(i * 2 + 1);
            totalXp = totalXp + PetConfManager.getInstance().getPetSkillXpCardEffect(level) * count;
            RewardService.getInstance().pay(user, GlobalType.itemPetSkillXpCard.getId(), count, level);
        }

        List<PetSkill> list = queryPetSkills(user.getId());
        List<PetSkill> sacrificeList = new ArrayList<PetSkill>();
        List<Long> sacriIdList = new ArrayList<Long>();
        for (PetSkill sSkill : list) {
            if (!sSkill.isUsed() && targetIds.contains(sSkill.getId())) {
                sacrificeList.add(sSkill);
                sacriIdList.add(sSkill.getId());
            }
        }
        Assertion.isTrue(targetIds.size() == sacrificeList.size(), RPCErrorType.ErrorDataError, "user %d upgrade pet skill %d ,targetIds=%s currentids= %s ", user.getId(), skill.getId(), JsonUtils
                .toString(targetIds), JsonUtils.toString(sacriIdList));

        for (PetSkill sSkill : sacrificeList) {
            PetPassiveSpellConf conf = PetConfManager.getInstance().getPetSkill(sSkill.getGid(), sSkill.getLevel());
            totalXp = totalXp + conf.getExp();
        }

        PassiveSpellConf levelConf = PetConfManager.getInstance().getPetSkill(skill.getGid(), skill.getLevel());
        skill.setXp(skill.getXp() + totalXp);
        boolean levelUp = false;
        while (levelConf != null && skill.getLevel() < maxLevel && skill.getLevel() < warriorConf.getLevel() && skill.getXp() >= levelConf.getCostExp()) {
            skill.setLevel(skill.getLevel() + 1);
            if (skill.getLevel() >= maxLevel) {
                skill.setLevel(maxLevel);
                skill.setXp(levelConf.getCostExp());
            } else {
                skill.setXp(skill.getXp() - levelConf.getCostExp());
                levelConf = PetConfManager.getInstance().getPetSkill(skill.getGid(), skill.getLevel());
            }
            levelUp = true;
        }

        this.updatePetSkill(skill);
        for (PetSkill sSkill : sacrificeList) {
            this.deletePetSkill(sSkill);
            RequestContext.addRewardLog(user.getId(), new RewardLog(sSkill.getGid(), -1, String.valueOf(totalXp)));
        }
        if (levelUp) {
            CityService.instance.refreshUserEffects(user);
        }
        RequestContext.addRequestLogExtData("gid", String.valueOf(skill.getGid()));
        RequestContext.addRequestLogExtData("preLevel", String.valueOf(preLevel));
        RequestContext.addRequestLogExtData("cLevel", String.valueOf(skill.getLevel()));
        RequestContext.addRequestLogExtData("cxp", String.valueOf(totalXp));
        RequestContext.addRequestLogExtData("prexp", String.valueOf(preXp));
        RequestContext.addRequestLogExtData("cxp", String.valueOf(skill.getXp()));
    }

    public void increasePetXp(UserInfo user, int increaseXp) {
        Pet pet = this.getPet(user.getId());
        if (pet == null || pet.getStatus() != PetStatus.active) {
            return;
        }
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(pet.getGid());

        int maxLevel = Math.min(PetConfManager.getInstance().getPetMaxLevel(warriorConf.getWtype()), cityLevel);
        if (increaseXp == 0 || maxLevel <= warriorConf.getLevel())
            return;
        int oldLevel = warriorConf.getLevel();

        int xp = pet.getXp() + increaseXp;

        int newLevel = oldLevel;

        List<PetConf> petConfs = PetConfManager.getInstance().getPetLevels(warriorConf.getWtype());

        for (int index = oldLevel; index <= maxLevel; index++) {
            PetConf conf = petConfs.get(index);
            if (index >= maxLevel) {
                index = maxLevel;
                if (index >= PetConfManager.getInstance().getPetMaxLevel(warriorConf.getWtype())) {
                    xp = 0;
                }
                newLevel = index;
                break;
            } else {
                if (xp >= conf.getCostExp()) {
                    xp -= conf.getCostExp();
                } else {
                    newLevel = index;
                    break;
                }
            }
        }

        pet.setXp(xp);
        PetConf pconf = PetConfManager.getInstance().getPetLevelConf(warriorConf.getWtype(), newLevel);

        int oldPetGid = pet.getGid();
        pet.setGid(pconf.getGid());
        this.updatePet(pet);

        if (pet.getGid() != oldPetGid) {
            WorldUserManager.getInstance().refreshUser(user.getId());
        }

        CommonResponse.getUpdate(user.getId()).pet = ViewService.instance.createPetView(pet);
        if (oldLevel != newLevel) {
            UserStatisticService.instance.refreshPet(user.getId());
        }
        
//        UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.PetLevel, 0);
    }

    public void upgradePet(UserInfo user, boolean useMojo, List<Integer> resItems) {
        Pet pet = this.getPet(user.getId());
        if (pet == null || pet.getStatus() != PetStatus.active) {
            return;
        }
        WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(pet.getGid());
        int maxLevel = PetConfManager.getInstance().getPetMaxAdvance(warriorConf.getWtype());
        Assertion.isTrue(pet.getAdvanceLevel() < maxLevel, RPCErrorType.ErrorDataError, "user %d Advance pet %d ,pet Advance level %d >max level %d ", user.getId(), pet.getGid(), pet
                .getAdvanceLevel(), maxLevel);
        PetAdvanceConf nextConf = PetConfManager.getInstance().getPetAdvanceLevelConf(warriorConf.getWtype(), pet.getAdvanceLevel() + 1);
        Assertion.isTrue(warriorConf.getLevel() >= nextConf.getNeedLevel(), RPCErrorType.ErrorDataError, "user %d Advance pet %d ,pet Advance level %d,xp level %d next need level %d ", user.getId(),
                pet.getGid(), pet.getAdvanceLevel(), warriorConf.getLevel(), nextConf.getNeedLevel());
        List<Reward> cost = nextConf.getCost();
        
        ItemService.instance.useItems(user, resItems);
        
        if (useMojo) {
            RewardService.getInstance().payBuyNotEnoughResource(user, cost);
        } else {
            RewardService.getInstance().pay(user, cost);
        }
        pet.setAdvanceLevel(pet.getAdvanceLevel() + 1);
        updatePet(pet);
        this.checkUserPetSkill(user);
        WorldUserManager.getInstance().refreshUser(user.getId());
        CommonResponse.getUpdate(user.getId()).pet = ViewService.instance.createPetView(pet);
        UserStatisticService.instance.refreshPet(user.getId());
    }

    public void refreshStamina(UserInfo user) {
        Pet pet = this.getPet(user.getId());
        if (pet == null || pet.getStatus() != PetStatus.active) {
            return;
        }
        float addSpeed = CityService.instance.getUserEffectValue(user, TechEffectType.petStaminaRecovery) / ConstantConfig.base_percent_value;
        int recoverCD = (int) (GlobalConf.instance.getPetStaminaRecoverCD() / (1 + addSpeed));
        int count = (Time.nowInt() - pet.getLastUpdateStaminaTime()) / recoverCD;
        if (count > 0) {
            if (pet.getStamina() >= GlobalConf.instance.getPetStaminaMax()) {
                pet.setLastUpdateStaminaTime(Time.nowInt());
                this.updatePet(pet);
            } else {
                count = Math.min(count, GlobalConf.instance.getPetStaminaMax() - pet.getStamina());
                RewardService.getInstance().giveReward(user, GlobalType.petStamina.getId(), count);
            }
        }
    }

    public List<Integer> getPetBattleInfo(long userId) {
        Pet pet = this.getPet(userId);
        if (pet == null || pet.getStatus() != PetStatus.active) {
            return null;
        }
        List<Integer> petInfos = new ArrayList<Integer>();
        List<PetSkill> actSkills = this.getActivePetSkills(userId);
        for (PetSkill skill : actSkills) {
            petInfos.add(skill.getGid());
            petInfos.add(skill.getLevel());
        }

        return petInfos;
    }

    public float getTechEffectValue(UserInfo user, TechEffectType effectType) {
        Pet pet = this.getPet(user.getId());
        if (pet == null || pet.getStatus() != PetStatus.active) {
            return 0;
        }
        float effectValue = 0;
        List<PetSkill> skills = getUsePassivePetSkills(user.getId());
        for (PetSkill skill : skills) {
            PetPassiveSpellConf conf = PetConfManager.getInstance().getPetSkill(skill.getGid(), skill.getLevel());
            if (conf.getEffectGid() == effectType.getId()) {
                effectValue = effectValue + conf.getPetEffectValue();
                // LoggerService.debug("-------------------- add pet effect type="
                // + conf.getEffectGid() + "=" + effectValue);
            }

        }

        return effectValue;
    }

    public int getPetPower(UserInfo user) {
        Pet pet = this.getPet(user.getId());
        if (pet == null || pet.getStatus() != PetStatus.active) {
            return 0;
        }
        int power = 0;
        WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(pet.getGid());
        if (conf != null) {
            power = power + ((int) conf.getPower());
            PetAdvanceConf advConf = PetConfManager.getInstance().getPetAdvanceLevelConf(conf.getWtype(), pet.getAdvanceLevel());
            if (advConf != null) {
                power = power + advConf.getFightPower();
            }
        }
        List<PetSkill> skills = this.queryPetSkills(user.getId());
        for (PetSkill skill : skills) {
            PassiveSpellConf skillConf = PetConfManager.getInstance().getPetSkill(skill.getGid(), skill.getLevel());
            if (skillConf != null && skill.isUsed()) {
                power += skillConf.getFightPower();
            }
        }
        return power;
    }

    public void petToBattle(UserInfo user, long troopId) {
        Pet pet = this.getPet(user.getId());
        if (pet == null || pet.getStatus() != PetStatus.active) {
            return;
        }
        if (pet == null || pet.getStatus() != PetStatus.active || !pet.isIdle()) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError, "user %d  pet can not to battle ,pet is null = " + (pet == null) + " pet status =" + (pet == null ? "" : pet.getStatus().name())
                    + " pet is idle=" + pet.isIdle());
        }
        pet.setTroopId(troopId);
        this.updatePet(pet);
    }

    public void petBack(long userId, long troopId) {
        Pet pet = this.getPet(userId);
        if (pet != null && pet.getTroopId() == troopId) {
            pet.setTroopId(0);
            this.updatePet(pet);
        }
    }

    public boolean soldiersConstainsPet(Map<Integer, Integer> soldiers) {
        return false;
    }

    public void checkTroopUsePetStamina(UserInfo user, TroopInfo troopInfo, MarchType marchType, long destNodeId) {
        if (TroopService.instance.isWithdraw(troopInfo))
            return;
        Pet pet = PetService.instance.getPet(user.getId());
        if (pet == null) {
            return;
        }
        MapNode destNode = MapNodeManager.getInstance().getMapNodeRead(destNodeId);
        if (marchType == MarchType.joinRally && troopInfo.getLeaderRallyTroopId() == TroopInfo.NO_TROOP) {
            return;
        }
        boolean needCost = false;
        switch (marchType) {
        case attack:
        case rally:
        case joinRally:
        case remKill:
        case npc:
        case challengeNpc4:
            needCost = destNode.isCity() || destNode.isAllianceNode() || destNode.isNpc1() || destNode.isNpc4();
            break;
        default:
            break;
        }
        if (this.soldiersConstainsPet(troopInfo.getSoldiers())) {
            Assertion.isTrue(pet.isIdle(), RPCErrorType.ErrorDataError, "user %d pet is already in use, troop %d", user.getId(), pet.getTroopId());
            petToBattle(user, troopInfo.getId());
        }
        if (needCost && this.soldiersConstainsPet(troopInfo.getSoldiers())) {
            PetService.instance.refreshStamina(user);
            int stamina = destNode.isNpc1() || destNode.isNpc4() ? GlobalConf.instance.getPetPveAttackStaminaCost() : GlobalConf.instance.getPetAttackStaminaCost();
            troopInfo.setPetStamina(stamina);
            TroopService.instance.update(troopInfo);
            RewardService.getInstance().pay(user, GlobalType.petStamina.id(), stamina);
        }
    }

    public int getTotalPetXp(long userId) {
        int totalXp = 0;
        Pet pet = this.getPet(userId);
        if (pet != null && pet.getStatus() == PetStatus.active) {
            WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(pet.getGid());
            if (warriorConf != null) {
                List<PetConf> petConfs = PetConfManager.getInstance().getPetLevels(warriorConf.getWtype());
                PetConf currentPetConf = null;
                for (PetConf conf : petConfs) {
                    if (conf.getGid() == pet.getGid()) {
                        currentPetConf = conf;
                        break;
                    }
                }
                if (currentPetConf != null) {
                    for (PetConf conf : petConfs) {
                        if (conf.getLevel() < currentPetConf.getLevel()) {
                            totalXp += conf.getCostExp();
                        }
                    }
                }
                totalXp += pet.getXp();
            }
        }
        return totalXp;
    }

    public int addPetXpAfterWar(long userId, int petStamina) {
        if (petStamina > 0) {
            UserInfo user = AccountService.instance.getUserInfo(userId);
            if (user != null) {
                int oldXp = PetService.instance.getTotalPetXp(userId);
                RewardService.getInstance().giveReward(user, GlobalType.petXp.getId(), (int) (petStamina * GlobalConf.instance.getPetXPStaminaRate()));
                int newXp = PetService.instance.getTotalPetXp(userId);
                return newXp - oldXp;
            }
        }
        return -1;
    }

    public String getSpyPetName(long userId) {
        Pet pet = this.getPet(userId);
        if (pet != null && pet.getGid() > 0) {
            return pet.getName();
        }
        return "";
    }

    public List<Integer> getSpyPetList(long userId) {
        List<Integer> ret = Lists.newArrayList();
        Pet pet = this.getPet(userId);
        if (pet != null && pet.getGid() > 0) {
            ret.add(pet.getGid());
            ret.add(pet.getAdvanceLevel());
        }
        return ret;
    }

    public List<Integer> getSpyPetSkillList(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        List<Integer> ret = Lists.newArrayList();
        List<ViewPetSkill> skills = this.createPetSkillView(user);
        for (ViewPetSkill skill : skills) {
            if (skill.active) {
                ret.add(skill.gid);
                ret.add(skill.level);
            }
        }
        return ret;
    }

}
