package com.camelgames.doomsdayserver.expeditionwar.bean;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.LoggerService;
import com.google.common.collect.Lists;
import org.msgpack.util.json.JSONUnpacker;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@CacheAnnotation(prefix = "expedition_star_")
public class ExpeditionStar extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "expedition_star";

    private int id;
    private long seasonIdx;
    private int winServer;
    private String starName = "";
    private String vertifyName = "";
    private ViewUserSimple winUser;
    private long vertifyUser;
    private List<Integer> top16 = Lists.newArrayList();
    private long activityId; 

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getInt("id");
        this.seasonIdx = rs.getLong("season_idx");
        this.winServer = rs.getInt("win_server");
        try {
            this.starName = URLDecoder.decode(rs.getString("star_name"), "utf-8");
        } catch (Exception e) {
        }
        try {
            this.vertifyName = URLDecoder.decode(rs.getString("vertify_name"), "utf-8");
        } catch (Exception e) {
        }
        try {
            String tempStr = rs.getString("win_user");
            if (! StringUtil.isNullOrTrimEmpty(tempStr)) {
                JSONUnpacker unpacker = new JSONUnpacker(new ByteArrayInputStream(tempStr.getBytes()));
                this.winUser = unpacker.read(ViewUserSimple.class);
            }
        } catch (IOException e) {
            LoggerService.error("parse star failed", e);
        }
        this.vertifyUser = rs.getLong("vertify_user");
        this.top16 = GameUtility.convertStringToList(rs.getString("top16"), Integer.class);
        this.activityId = rs.getLong("activity_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "season_idx", "win_server", "star_name", "vertify_name", "win_user", "vertify_user", "top16","activity_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        String text1 = "";
        try {
            text1 = URLEncoder.encode(this.starName, "utf8");
        } catch (Exception e) {

        }
        String text2 = "";
        try {
            text2 = URLEncoder.encode(this.vertifyName, "utf8");
        } catch (Exception e) {

        }
        return new Object[] { this.id, this.seasonIdx, this.winServer, text1, text2, winUser == null ? null : winUser.toString(), this.vertifyUser, GameUtility.convertListToString(this.top16),this.activityId };
    }

    @Override
    public Object[] getOldColumnValue() {
        return oldColumnValue;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.id };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = (int) id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public long getSeasonIdx() {
        return seasonIdx;
    }

    public void setSeasonIdx(long seasonIdx) {
        this.seasonIdx = seasonIdx;
    }

    public String getStarName() {
        return starName;
    }

    public void setStarName(String starName) {
        this.starName = starName;
    }

    public int getWinServer() {
        return winServer;
    }

    public void setWinServer(int winServer) {
        this.winServer = winServer;
    }

    public String getVertifyName() {
        return vertifyName;
    }

    public void setVertifyName(String vertifyName) {
        this.vertifyName = vertifyName;
    }

    public ViewUserSimple getWinUser() {
        return winUser;
    }

    public void setWinUser(ViewUserSimple winUser) {
        this.winUser = winUser;
    }

    public long getVertifyUser() {
        return vertifyUser;
    }

    public void setVertifyUser(long vertifyUser) {
        this.vertifyUser = vertifyUser;
    }

    public List<Integer> getTop16() {
        return top16;
    }

    public void setTop16(List<Integer> top16) {
        this.top16 = top16;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }
}
