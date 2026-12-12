package com.camelgames.doomsdayserver.service.teamracing;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.RowCallbackHandler;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.activity.teamracing.UserTeamRacingMotor;
import com.camelgames.doomsdayserver.configs.teamracing.TeamRacingActivityConf;
import com.camelgames.doomsdayserver.configs.teamracing.TeamRacingCarLvlConf;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

/**
 * @ClassName TeamRacingMotorService
 * @BelongPackage com.camelgames.doomsdayserver.service.teamracing
 * @Description: 赛车服务类
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2021/6/21
 * @Version V1.1.0
 */
public class TeamRacingMotorService {
    public static TeamRacingMotorService instance = new TeamRacingMotorService();

    public GameStorageManager getStorageManager() {
        return AccountService.instance.getStorageManager();
    }

    public void createMotor(UserTeamRacingMotor motor) {
        this.getStorageManager().create(motor);
    }

    public void updateMotor(UserTeamRacingMotor motor) {
        this.getStorageManager().update(motor);
    }

    public void deleteMotor(UserTeamRacingMotor motor) {
        this.getStorageManager().delete(motor);
    }


    public List<UserTeamRacingMotor> getMotorListByUidAndActid(long userId, long actId) {
        List<UserTeamRacingMotor> sllMoyors = this.getStorageManager().query(UserTeamRacingMotor.class, userId);

        List<UserTeamRacingMotor> ret = Lists.newArrayList();
        for (UserTeamRacingMotor utm : sllMoyors) {
            if (utm.getActivityId() == actId) {
                ret.add(utm);
            }
        }

        return ret;
    }

    public UserTeamRacingMotor getOneMotorByUidActIdAndId(long userId, long actId, long id) {
        List<UserTeamRacingMotor> list = this.getMotorListByUidAndActid(userId, actId);
        for (UserTeamRacingMotor motor : list) {
            if (motor.getId() == id && motor.getActivityId() == actId) {
                return motor;
            }
        }
        return null;
    }

    public UserTeamRacingMotor getMotorInUse(long userId, long actId) {
        List<UserTeamRacingMotor> list = this.getMotorListByUidAndActid(userId, actId);
        for (UserTeamRacingMotor motor : list) {
            if (motor.isUsed() && motor.getActivityId() == actId) {
                return motor;
            }
        }
        return null;
    }

    public UserTeamRacingMotor createMotor(long userId, TeamRacingActivityConf conf, int level, int confId, boolean used, boolean isNewCar) {
        UserTeamRacingMotor userMotor = new UserTeamRacingMotor();
        userMotor.setUserId(userId);
        userMotor.setLevel(level);
        userMotor.setConfId(confId);
        userMotor.setXp(0);
        conf.changeMotor(userMotor);
        //LoggerService.debug("team racing trap motor used state :{}", used);
        userMotor.setUsed(used);
        userMotor.setActivityId(conf.getId());
        userMotor.setNew(isNewCar);
        this.createMotor(userMotor);

        return userMotor;
    }

    public int getUserMotorMaxLvl(long userId, long actId) {
        int max = -1;
        List<UserTeamRacingMotor> list = this.getMotorListByUidAndActid(userId, actId);
        for (UserTeamRacingMotor l : list) {
            max = Math.max(max, l.getLevel());
        }
        return max;
    }

    public Map<Long, Integer> getUidMaxMotorLvMap(long actId) {
        Map<Long, Integer> uidMaxMotorLvMap = Maps.newHashMap();
        String sql = "select user_id, max(level) as level from " + UserTeamRacingMotor.EntryTableName + " where activity_id = " + actId + " group by user_id";

        this.getStorageManager().getDbTool().getJdbcTemplate().query(sql,
                new RowCallbackHandler() {

                    @Override
                    public void processRow(ResultSet rs) throws SQLException {
                        long uid = rs.getLong("user_id");
                        int maxLevel = rs.getInt("level");

                        uidMaxMotorLvMap.put(uid, maxLevel);
                    }
                });

        return uidMaxMotorLvMap;
    }


    public int updateMotor(TeamRacingActivityConf conf, int cnt, int crit, UserTeamRacingMotor motor) {
        int addXp = cnt * crit * conf.getExpCnt();
        motor.setXp(motor.getXp() + addXp);
        for (int i = 0; i < 10000; i++) {
            TeamRacingCarLvlConf nextLvl = conf.getLevelConf(motor.getLevel() + 1);
            if (nextLvl == null) {
                break;
            }
            if (motor.getXp() >= nextLvl.getCostItem()) {
                motor.setXp(motor.getXp() - nextLvl.getCostItem());
                motor.setLevel(nextLvl.getLvl());
            } else {
                LoggerService.debug("team racing jump out motor level :{}", i);
                break;
            }
        }
        conf.changeMotor(motor);
        TeamRacingMotorService.instance.updateMotor(motor);
        return motor.getLevel();
    }
}
