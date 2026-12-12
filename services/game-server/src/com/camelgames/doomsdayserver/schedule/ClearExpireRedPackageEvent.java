package com.camelgames.doomsdayserver.schedule;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.chat.AllianceRedPackage;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AllianceRedPackageService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.tools.Time;

public class ClearExpireRedPackageEvent extends ScheduleEvent {

    public ClearExpireRedPackageEvent() {
        super();
    }

    @Override
    public void exec() {
        List<Long> redPackages = (List<Long>) GameStorageManager.getInstance().getDbTool().getJdbcTemplate().query(
                "select id from " + AllianceRedPackage.EntryTableName + " where invalid=0 and  finish_time<?  ", new Object[] { Time.nowInt() + 60 }, new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        List<Long> ret = new ArrayList<Long>();
                        if (rs.next()) {
                            ret.add(rs.getLong("id"));
                        }
                        return ret;
                    }
                });
        for (long id : redPackages) {
            AllianceRedPackage redPackage = AllianceRedPackageService.instance.getAllianceRedPackage(id);
            int leftCount = redPackage.getLeftCount();
            int mojo = redPackage.getAndClearLeftMojo();
            if (mojo > 0) {
                Mails.sendReturnLeftRedPackageMail(redPackage.getUserId(), mojo, leftCount);
                RewardLog log = new RewardLog(GlobalType.freeMojo.id(), mojo, String.valueOf(redPackage.getId()), String.valueOf(leftCount));
                log.setLogName("return_red_package");
                RequestContext.addRewardLog(redPackage.getUserId(), log);
            }
            redPackage.setInvalid(true);
            AllianceRedPackageService.instance.update(redPackage);
        }
    }
}
