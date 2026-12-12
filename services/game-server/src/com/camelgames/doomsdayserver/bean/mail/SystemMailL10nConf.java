package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;

public class SystemMailL10nConf {

    final long id;
    final long mailId;
    final GameLanguage language;
    final String title;
    final String content;
    final String senderName;
    final String linkUrl;
    public SystemMailL10nConf(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.mailId = rs.getLong("mail_id");
        this.language = getLanage(rs.getString("language_code"));
        this.title = rs.getString("title");
        this.content = rs.getString("content");
        this.linkUrl = rs.getString("url");
        this.senderName = rs.getString("sender_name");
    }

    public long getId() {
        return id;
    }

    public long getMailId() {
        return mailId;
    }

    public GameLanguage getLanguage() {
        return language;
    }

    public String getTitle() {
        return title;
    }

    private GameLanguage getLanage(String languageCode) {
        if (languageCode == null) {
            return GameLanguage.en_US;
        }
        if (StringUtils.equals(languageCode, "en")) {
            return GameLanguage.en_US;
        } else if (StringUtils.equals(languageCode.toLowerCase(), "ja_jp")) {
            return GameLanguage.jp_JP;
        } else {
            for (GameLanguage lan : GameLanguage.values()) {
                if (StringUtils.equals(lan.toString(), languageCode)) {
                    return lan;
                }
            }
        }
        return GameLanguage.en_US;
    }

    public String getContent() {
        if (content != null) {
            return content.replaceAll("\\r", "\n").replaceAll("\\n", "\n");
        }
        return content;
    }

    public String getLinkUrl() {
        return linkUrl;
    }

    public String getSenderName() {
        return senderName;
    }

}
