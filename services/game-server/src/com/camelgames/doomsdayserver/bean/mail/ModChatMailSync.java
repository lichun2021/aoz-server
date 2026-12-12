package com.camelgames.doomsdayserver.bean.mail;

import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mod_c_m_s")
public class ModChatMailSync extends ModChatMail {

    private static final long serialVersionUID = -1433505224407142048L;
    public static transient String EntryTableName = "mod_chat_mail_sync";

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.ModChatSync);
    }

    public ModChatMailSync(ModChatMail mail) {
        super(mail);
        this.id = mail.id;
    }

    public ModChatMailSync() {

    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

}
