package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAnnalsItem;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import org.apache.commons.lang.StringUtils;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;

@CacheAnnotation(prefix = "u_f_a_a_")
public class UserFourthAnniversaryAnnals extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -1170191620148247131L;

    public static final String EntryTableName = "user_fourth_anniversary_annals";

    private long id;
    private long userId;
    private long activityId;
    private int repoId;
    private String textIdSuffix;
    private String v0;
    private String v1;
    private String v2;
    private String v3;
    private String v4;
    private String v5;
    private String ext;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.activityId = rs.getLong("activity_id");
        this.repoId = rs.getInt("repo_id");
        this.textIdSuffix = rs.getString("text_id_suffix");
        this.v0 = rs.getString("v0");
        this.v1 = rs.getString("v1");
        this.v2 = rs.getString("v2");
        this.v3 = rs.getString("v3");
        this.v4 = rs.getString("v4");
        this.v5 = rs.getString("v5");
        this.ext = rs.getString("ext");
    }

    public ViewAnnalsItem toView() {
        ViewAnnalsItem view = new ViewAnnalsItem();
        view.id = repoId;
        if (this.v0 != null) {
            view.v0 = v0;
        }
        if (this.v1 != null) {
            view.v1 = v1;
        }
        if (this.v2 != null) {
            view.v2 = v2;
        }
        if (this.v3 != null) {
            view.v3 = v3;
        }
        if (this.v4 != null) {
            view.v4 = v4;
        }
        if (this.v5 != null) {
            view.v5 = v5;
        }
        if (StringUtils.isNotBlank(this.ext)) {
            String[] extArr = this.ext.split(";");
            if (extArr.length > 0) {
                view.ext0 = extArr[0];
                if (StringUtils.isBlank(view.v0)) {
                    view.v0 = ""; // 客户端要空字符串
                }
            }
            if (extArr.length > 1) {
                view.ext1 = extArr[1];
                if (StringUtils.isBlank(view.v1)) {
                    view.v1 = "";
                }
            }
            if (extArr.length > 2) {
                view.ext2 = extArr[2];
                if (StringUtils.isBlank(view.v2)) {
                    view.v2 = "";
                }
            }
        }
        return view;
    }

    @Override
    public String toString() {
        return "UserForthAnniversaryAnnals{" +
                "id=" + id +
                ", userId=" + userId +
                ", activityId=" + activityId +
                ", repoId=" + repoId +
                ", textIdSuffix=" + textIdSuffix +
                ", v0='" + v0 + '\'' +
                ", v1='" + v1 + '\'' +
                ", v2='" + v2 + '\'' +
                ", v3='" + v3 + '\'' +
                ", v4='" + v4 + '\'' +
                ", v5='" + v5 + '\'' +
                '}';
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"id", "user_id", "activity_id", "repo_id", "text_id_suffix", "v0", "v1", "v2", "v3", "v4", "v5", "ext"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{this.id, this.userId, this.activityId, this.repoId, this.textIdSuffix, this.v0, this.v1, this.v2, this.v3, this.v4, this.v5, this.ext};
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
        return new String[]{"user_id"};
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[]{userId};
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getRepoId() {
        return repoId;
    }

    public void setRepoId(int repoId) {
        this.repoId = repoId;
    }

    public String getTextIdSuffix() {
        return textIdSuffix;
    }

    public void setTextIdSuffix(String textIdSuffix) {
        this.textIdSuffix = textIdSuffix;
    }

    public void setVars(Object[] vars) {
        if (vars == null) {
            return;
        }
        if (vars.length > 0) {
            this.v0 = vars[0].toString();
        }
        if (vars.length > 1) {
            this.v1 = vars[1].toString();
        }
        if (vars.length > 2) {
            this.v2 = vars[2].toString();
        }
        if (vars.length > 3) {
            this.v3 = vars[3].toString();
        }
        if (vars.length > 4) {
            this.v4 = vars[4].toString();
        }
        if (vars.length > 5) {
            this.v5 = vars[5].toString();
        }
    }

    public void testClearVars() {
        if (StringUtils.isNotBlank(this.v0)) this.v0 = "";
        if (StringUtils.isNotBlank(this.v1)) this.v1 = "";
        if (StringUtils.isNotBlank(this.v2)) this.v2 = "";
        if (StringUtils.isNotBlank(this.v3)) this.v3 = "";
        if (StringUtils.isNotBlank(this.v4)) this.v4 = "";
        if (StringUtils.isNotBlank(this.v5)) this.v5 = "";
        this.ext = "";
    }

    public String getV0() {
        return v0;
    }

    public void setV0(String v0) {
        this.v0 = v0;
    }

    public String getV1() {
        return v1;
    }

    public void setV1(String v1) {
        this.v1 = v1;
    }

    public String getV2() {
        return v2;
    }

    public void setV2(String v2) {
        this.v2 = v2;
    }

    public String getV3() {
        return v3;
    }

    public void setV3(String v3) {
        this.v3 = v3;
    }

    public String getV4() {
        return v4;
    }

    public void setV4(String v4) {
        this.v4 = v4;
    }

    public String getV5() {
        return v5;
    }

    public void setV5(String v5) {
        this.v5 = v5;
    }

    public String getExt() {
        return ext;
    }

    public void setExt(String[] ext) {
        Optional<String> any = Arrays.stream(ext).filter(Objects::nonNull).findAny();
        if (any.isPresent()) {
            this.ext = StringUtils.join(ext, ";");
        }
    }

}