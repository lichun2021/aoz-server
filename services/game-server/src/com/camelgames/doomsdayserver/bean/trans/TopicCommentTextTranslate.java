package com.camelgames.doomsdayserver.bean.trans;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "TopicCommentTextTranslate_")
public class TopicCommentTextTranslate extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "topic_comment_text_translate";

    private long id;
    private long commentId;
    private int tranLan;
    private String tranText = "";
    private boolean fromClient = false;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        this.commentId = rs.getLong("comment_id");
        this.tranLan = rs.getInt("tran_lan");
        try {
            this.tranText = URLDecoder.decode(rs.getString("tran_text"), "utf-8");
        } catch (Exception e) {
        }
        this.fromClient = rs.getBoolean("from_client");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "comment_id", "tran_lan", "tran_text", "from_client" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        String text1 = "";
        try {
            text1 = URLEncoder.encode(this.tranText, "utf8");
        } catch (Exception e) {

        }
        return new Object[] { id, this.commentId, this.tranLan, text1, fromClient };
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
        return new String[] { "comment_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;

    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.commentId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getCommentId() {
        return commentId;
    }

    public void setCommentId(long commentId) {
        this.commentId = commentId;
    }

    public int getTranLan() {
        return tranLan;
    }

    public void setTranLan(int tranLan) {
        this.tranLan = tranLan;
    }

    public String getTranText() {
        return tranText;
    }

    public void setTranText(String tranText) {
        this.tranText = tranText;
    }

    public boolean isFromClient() {
        return fromClient;
    }

    public void setFromClient(boolean fromClient) {
        this.fromClient = fromClient;
    }

}
