package com.camelgames.doomsdayserver.schedule;

import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.BanService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.InvalidCityNodeManager;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.storage.mysql.JdbcDBTool;

public class ClearInvalidCityNodeEvent extends ScheduleEvent {

    @SuppressWarnings("rawtypes")
    @Override
    public void exec() {
        try {

            InvalidCityNodeManager.instance.clearInvalidCity();
            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
            clearBanUsers(dbTool);
        } catch (Exception e) {
            LoggerService.error(this.getClass() + " error!", e);
        }
    }
    private void clearBanUsers(JdbcDBTool dbTool) {
        List<Long> banIds = BanService.instance.getBanUserIdList();
        if (banIds.size() > 0) {
            String idStr = StringUtils.join(banIds, ",");
            List<Map> resultMap = dbTool.getList(
                    "select a.id, a.city_node, c.level from user_info a, user_info_ext b, user_building c where a.id=c.user_id and c.gid=16842755 and b.ban=0 and a.id=b.id and a.id in(" + idStr
                            + ") ", new Object[] {});
            for (Map row : resultMap) {
                long id = ((Number) row.get("id")).longValue();
                long cityNodeId = ((Number) row.get("city_node")).longValue();
                if (MapNodeManager.getInstance().isCityNode(id, cityNodeId)) {
                    MapNode node = MapNodeManager.getInstance().getMapNodeWrite(cityNodeId);
                    node.delete();
                    LoggerService.debug("clear ban user node {}");
                }
                UserInfoExt ext = AccountExtService.instance.findUserInfoExt(id);
                ext.setBanned(true);
                AccountExtService.instance.update(ext);
            }

            resultMap = dbTool.getList("select id from user_info_ext where ban=1 and id not in(" + idStr + ")", new Object[] {});
            for (Map row : resultMap) {
                long id = ((Number) row.get("id")).longValue();
                UserInfoExt ext = AccountExtService.instance.findUserInfoExt(id);
                ext.setBanned(false);
                AccountExtService.instance.update(ext);
            }
        }
    }

}
