package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.camelgames.tools.ServerUtility;

@CacheAnnotation(prefix = "uspe")
public class UserPackagePaymentActivity extends UserActivityBasic {
    private static final long serialVersionUID = -884017624233230059L;
    private List<Integer> sendList = new ArrayList<Integer>();

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        String countStr = rs.getString("send_list");
        sendList = ServerUtility.splitAsIntegerList(countStr, ",");

    }

    public boolean isSend(int id) {
        return sendList.contains(id);
    }

    public void addSendId(int id) {
        if (!sendList.contains(id)) {
            sendList.add(id);
        }
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "send_list" };
    }

    @Override
    protected Object[] getExtraValues() {

        return new Object[] { StringUtils.join(sendList, ",") };
    }

    @Override
    public String getEntryTableName() {
        return "user_package_payment_act";
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }
}
