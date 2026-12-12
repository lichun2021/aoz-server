package com.camelgames.doomsdayserver.bean.mail;

import java.nio.charset.Charset;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;
import java.util.List;

import com.alipay.api.internal.util.StringUtils;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.ManualAuditType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAuditFailed;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.tools.LoggerService;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "a_f_m")
public class AuditFailedMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060533L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();
    
    private ManualAuditType auditType;
    private String contentStr;
    
    static {
        ValidateTypes.add(MailType.AuditFailed);
    }

    public static transient String EntryTableName = "mail_audit_failed";

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.auditType = IdEnum.get(ManualAuditType.class, rs.getInt("audit_type"));
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "audit_type", "content_str" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.auditType.id(), this.contentStr};
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName; 
    }

    @Override
    public MessageBase getExtData() {
        ViewAuditFailed ext = new ViewAuditFailed();
        ext.type = this.auditType.id();
        ext.content = this.getContentStr();
        return ext;
    }
    
    public void setContentStr(String contentStr) {
        this.contentStr = Base64.getEncoder().encodeToString(contentStr.getBytes(Charset.forName("utf-8")));
    }
    
    public String getContentStr() {
        if (StringUtils.isEmpty(contentStr)) {
            return contentStr;
        }
        try {
            return new String(Base64.getDecoder().decode(contentStr), Charset.forName("utf-8"));
        } catch (Exception e) {
            LoggerService.error("decode error! id=" + this.id, e);
            return null;
        }
    }
    
    public ManualAuditType getAuditType() {
        return auditType;
    }
    
    public void setAuditType(ManualAuditType type) {
        this.auditType = type;
    }
}

