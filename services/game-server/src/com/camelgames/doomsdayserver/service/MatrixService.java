package com.camelgames.doomsdayserver.service;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.Matrix;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.EnergyConf;
import com.camelgames.doomsdayserver.configs.EnergyConf.EnergyLevelConf;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;

public class MatrixService {
    public static MatrixService instance;
    
    public MatrixService() {
        instance = this;
    }
    
    private GameStorageManager storageManager;
    
    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }
    
    public Matrix findById(long id) {
        return this.storageManager.getCross(Matrix.class, id);
    }
    
    public void create(Matrix matrix) {
        this.storageManager.create(matrix);
    }
    
    public void update(Matrix matrix) {
        this.storageManager.update(matrix);
        CommonResponse.getUpdate(matrix.getUserId()).matrix = matrix.getLevels();
    }

    public void initMatrix(UserInfo user) {
        Matrix matrix = new Matrix();
        matrix.setUserId(user.getId());
        List<EnergyConf> conf = ConfigManager.getInstance().getEnergyConfList();
        List<Integer> levels = new ArrayList<Integer>();
        for (int i = 0; i < conf.size(); i++) {
            levels.add(Matrix.MATRIX_INIT);
        }
        matrix.setLevels(levels);
        create(matrix);
    }
    
    public void processLogin(UserInfo user) {
        Matrix matrix = findById(user.getId());
        if (matrix == null) {
            initMatrix(user);
        } else {
            List<EnergyConf> conf = ConfigManager.getInstance().getEnergyConfList();
            List<Integer> levels = matrix.getLevels();
            if (levels.size() < conf.size()) {
                int start = levels.size();
                for (int i = start; i < conf.size(); i++) {
                    levels.add(Matrix.MATRIX_INIT);
                }
                matrix.setLevels(levels);
                update(matrix);
            }
        }
    }
    
    public List<Integer> getUserMatrixLevel(long userId) {
        Matrix matrix = findById(userId);
        return matrix != null ? matrix.getLevels() : new ArrayList<>();
    }
    
    public int activeMatrix(UserInfo user, int id) {
        Matrix matrix = findById(user.getId());
        Assertion.notNull(matrix, RPCErrorType.ErrorDataError, "user %d matrix null", user.getId());
        Assertion.isFalse(id > matrix.getLevels().size() || id <= 0, RPCErrorType.ErrorMatrixID, "user %d matrix overflow %s", user.getId(), matrix.getLevels().toString());
        int level = matrix.getLevel(id - 1);
        Assertion.isTrue(level == Matrix.MATRIX_INIT, RPCErrorType.ErrorMatrixActived, "user %d matrix id %d actived", user.getId(), id);
        EnergyConf conf = ConfigManager.getInstance().getEnergyConfList().get(id - 1);
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "energy config error %d", id);
        WorldUser wu = WorldUserManager.getInstance().getUserRead(user.getId());
        Assertion.isTrue(wu.getCityLevel() + 1 >= conf.getUnlockCityLevel(), RPCErrorType.ErrorMatrixActiveCityLevelLimit, 
                "user %d unlock matrix %d citylevel %d need %d", user.getId(), id, wu.getCityLevel(), conf.getUnlockCityLevel());
        if (conf.getUnlockPeripheral() != null && conf.getUnlockPeripheral().size() > 0) {
            int rank = conf.getUnlockPeripheral().get(0);
            int need = conf.getUnlockPeripheral().get(1);
            int count = EquipService.instance.getDiamondCountByRank(user.getId(), rank - 1, true);
            Assertion.isTrue(count >= need, RPCErrorType.ErrorMatrixActiveDiamondLimit, "user %d matrix id %d diamond rank %d need %d wear %d", user.getId(), id, rank, need, count);
        }
        RewardService.getInstance().pay(user, conf.getUnlockCost());
        level++;
        matrix.setLevel(id - 1, level);
        update(matrix);
        CityService.instance.refreshUserEffects(user);
        UserStatisticService.instance.refreshEquip(user);
        return level; 
    }
    
    public int upgradeMatrix(UserInfo user, int id) {
        Matrix matrix = findById(user.getId());
        Assertion.notNull(matrix, RPCErrorType.ErrorDataError, "user %d matrix null", user.getId());
        Assertion.isFalse(id > matrix.getLevels().size() || id <= 0, RPCErrorType.ErrorMatrixID, "user %d matrix overflow %s", user.getId(), matrix.getLevels().toString());
        int level = matrix.getLevel(id - 1);
        Assertion.isTrue(level != Matrix.MATRIX_INIT, RPCErrorType.ErrorMatrixUpgradeInactive, "user %d matrix id %d is not actived", user.getId(), id);
        EnergyConf conf = ConfigManager.getInstance().getEnergyConfList().get(id - 1);
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "energy config error %d", id);
        level++;
        Assertion.isTrue(level < conf.getLevelConf().size(), RPCErrorType.ErrorMatrixUpgradeLevelMax, "user %d matrix id %d level max", user.getId(), id);
        EnergyLevelConf levelConf = conf.getLevelConf().get(level);
        RewardService.getInstance().pay(user, levelConf.getCost());
        matrix.setLevel(id - 1, level);
        update(matrix);
        CityService.instance.refreshUserEffects(user);
        UserStatisticService.instance.refreshEquip(user);
        return level;
    }
    
}
