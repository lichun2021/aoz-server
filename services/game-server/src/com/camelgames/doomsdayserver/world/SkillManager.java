package com.camelgames.doomsdayserver.world;

import java.util.List;
import java.util.Map;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameEnums.SkillStatus;
import com.camelgames.doomsdayserver.bean.UserSkill;
import com.camelgames.doomsdayserver.service.skills.SkillService;
import com.camelgames.storage.mysql.JdbcDBTool;

public class SkillManager {

    public static SkillManager instance = new SkillManager();

    private SkillManager() {

    }

    @SuppressWarnings("rawtypes")
    public void onBootstrap() {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        List<Map> resultMap = dbTool.getList("select user_id, gid, state, finish_time from " + UserSkill.EntryTableName + " where state=" + SkillStatus.inBuff.id() + " or state="
                + SkillStatus.inCD.id(), new Object[] {});
        for (Map row : resultMap) {
            long userId = ((Number) row.get("user_id")).longValue();
            int gid = ((Number) row.get("gid")).intValue();
            SkillStatus state = IdEnum.get(SkillStatus.class, ((Number) row.get("state")).intValue());
            int finishTime = ((Number) row.get("finish_time")).intValue();
            SkillService.instance.loadSkillEvent(userId, state, gid, finishTime);
        }
    }
}
