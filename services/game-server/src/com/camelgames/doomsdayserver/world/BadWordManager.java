package com.camelgames.doomsdayserver.world;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GeoIp;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.RamCache;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BadWordManager {

    public static BadWordManager instance = new BadWordManager();

    private Map<String, String> badwords = Maps.newHashMap();
    private Map<String, String> banshus = Maps.newHashMap();
    private Map<String, String> badwordsName = Maps.newHashMap();
    private Map<String, String> banshuVN = Maps.newHashMap();

    private Set<String> whiteListWords = Sets.newHashSet();
    
    private RamCache cache = new RamCache("badword");

    private BadWordManager() {

    }

    public void loadFromWhiteListWords() {
        try {
            final Set<String> newWhiteListWords = Sets.newHashSet();
            JdbcDBTool dbTool = GameStorageManager.getInstance().getActivityDBTool();
            dbTool.getJdbcTemplate().query("select * from white_list_word", new Object[] {}, new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    while (rs.next()) {
                        try {
                            String word = rs.getString("word").toLowerCase().trim();
                            if (!word.isEmpty())
                                newWhiteListWords.add(word);
                        } catch (Exception exp) {
                            LoggerService.error("load white_list_word error.", exp);
                        }
                    }
                    return null;
                }
            });
            if (whiteListWords.size() != newWhiteListWords.size()) {
                cache.invalidCache();
            }
            whiteListWords = newWhiteListWords;
        } catch (Exception exp) {
            LoggerService.error("load bad words error");
        }
    }
    
    public void loadFromBadWord() {
        try {
            final Map<String, String> newBadWords = Maps.newHashMap();
            JdbcDBTool dbTool = GameStorageManager.getInstance().getActivityDBTool();
            dbTool.getJdbcTemplate().query("select * from bad_word", new Object[] {}, new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    while (rs.next()) {
                        try {
                            String badword = rs.getString("word").toLowerCase().trim();
                            String varchar = "";
                            for (int i = 0; i < badword.length(); i++) {
                                varchar += "*";
                            }
                            if (!badword.isEmpty())
                                newBadWords.put(badword, varchar);
                        } catch (Exception exp) {
                            LoggerService.error("load bad_word error.", exp);
                        }
                    }
                    return null;
                }
            });
            if (badwords.size() != newBadWords.size()) {
                cache.invalidCache();
            }
            badwords = newBadWords;
        } catch (Exception exp) {
            LoggerService.error("load bad words error");
        }
    }

    public void loadFromBanshu() {
        try {
            final Map<String, String> newBanshu = Maps.newHashMap();
            JdbcDBTool dbTool = GameStorageManager.getInstance().getActivityDBTool();
            dbTool.getJdbcTemplate().query("select * from ban_shu", new Object[] {}, new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    while (rs.next()) {
                        try {
                            String badword = rs.getString("word").trim();
                            String varchar = "";
                            for (int i = 0; i < badword.length(); i++) {
                                varchar += "*";
                            }
                            if (!badword.isEmpty())
                                newBanshu.put(badword, varchar);
                        } catch (Exception exp) {
                            LoggerService.error("load ban_shu error.", exp);
                        }
                    }
                    return null;
                }
            });
            banshus = newBanshu;
            if (banshus.size() != newBanshu.size()) {
                cache.invalidCache();
            }
        } catch (Exception exp) {
            LoggerService.error("load ban shu error");
        }
    }

    public void loadFromBadWordName() {
        try {
            final Map<String, String> newBadWordName = Maps.newHashMap();
            JdbcDBTool dbTool = GameStorageManager.getInstance().getActivityDBTool();
            dbTool.getJdbcTemplate().query("select * from bad_word_name", new Object[] {}, new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    while (rs.next()) {
                        try {
                            String badword = rs.getString("word").toLowerCase().trim();
                            String varchar = "";
                            for (int i = 0; i < badword.length(); i++) {
                                varchar += "*";
                            }
                            if (!badword.isEmpty())
                                newBadWordName.put(badword, varchar);
                        } catch (Exception exp) {
                            LoggerService.error("load bad_word_name error.", exp);
                        }
                    }
                    return null;
                }
            });
            if (badwordsName.size() != newBadWordName.size()) {
                cache.invalidCache();
            }
            badwordsName = newBadWordName;
        } catch (Exception exp) {
            LoggerService.error("load ban shu error");
        }
    }
    
    public void loadFromBanshuVN() {
        try {
            final Map<String, String> newBanshuVN = Maps.newHashMap();
            JdbcDBTool dbTool = GameStorageManager.getInstance().getActivityDBTool();
            dbTool.getJdbcTemplate().query("select * from ban_shu_vn", new Object[] {}, new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    while (rs.next()) {
                        try {
                            String badword = rs.getString("word").toLowerCase().trim();
                            String varchar = "";
                            for (int i = 0; i < badword.length(); i++) {
                                varchar += "*";
                            }
                            if (!badword.isEmpty())
                                newBanshuVN.put(badword, varchar);
                        } catch (Exception exp) {
                            LoggerService.error("load ban_shu_vn error.", exp);
                        }
                    }
                    return null;
                }
            });
            banshuVN = newBanshuVN;
        } catch (Exception exp) {
            LoggerService.error("load ban shu error");
        }
    }

    public Map<String, String> getBadwords() {
        return badwords;
    }

    public Map<String, String> getBanshus() {
        return banshus;
    }

    public void checkInvalidName(long userId, String str) {
        List<String> invalids = this.getInvalidWords(userId, str);
        Assertion.isTrue(invalids.size() == 0, RPCErrorType.ErrorSignatureInvalid, str + " is valid");

        for (String invalidName : this.badwordsName.keySet()) {
            Assertion.isFalse(str.contains(invalidName), RPCErrorType.ErrorSignatureInvalid, str + " is valid");
        }
    }

    public String removeInvalidWorldsWithCache(String oldStr) {
        if (StringUtils.isEmpty(oldStr)) {
            return oldStr;
        }
        if (oldStr.matches("Lord[0-9]*") || oldStr.matches("Commander[0-9]*")) {
            return oldStr;
        }
        Object cacheStr = cache.get(oldStr);
        if (cacheStr != null) {
            return cacheStr.toString();
        }
        String newStr = removeInvalidWords(oldStr);
        cache.set(oldStr, newStr, 8 * Time.Hour);
        return newStr;
    }
    
    public static void main(String[] args) {
        String str = "What is wh isis";
        Set<String> wl = Sets.newHashSet("what");
        Map<String, String> b = Maps.newHashMap();
        b.put("wh", "**");
        Map<String, String> bad = Maps.newHashMap();
        bad.put("is", "**");
        List<String> newList = Lists.newArrayList();
        List<String> oldList = Lists.newArrayList(StringUtils.split(str, ' '));
        Map<Integer, String> wlList = Maps.newHashMap();
        for (int i = 0; i < oldList.size(); i++) {
            String s = oldList.get(i);
            if (wl.contains(s) || wl.contains(s.toLowerCase())) {
                wlList.put(i, s);
            }
        }
        for (Entry<String, String> ent : b.entrySet()) {
            if (str.contains(ent.getKey())) {
                str = str.replace(ent.getKey(), ent.getValue());
            }
        }
        oldList = Lists.newArrayList(StringUtils.split(str, ' '));
        for (int i = 0; i < oldList.size(); i++) {
            if (wlList.containsKey(i)) {
                newList.add(wlList.get(i));
            } else {
                String tmp = oldList.get(i).toLowerCase().trim();
                if (bad.containsKey(tmp)) {
                    newList.add(bad.get(tmp));
                } else {
                    newList.add(tmp);
                }
            }
        }
        str = StringUtils.join(newList, ' ');
        
        System.out.println(str);

        System.out.println(BadWordManager.instance.isChinese(" 國 呵呵 馬物語 i am chi"));
    }
    
    // 默认在版署用户情况下的字符串替换
    public Map<String, Collection<String>> replaceInvalidWords(String oldStr) {
        return replaceInvalidWords(oldStr, this.banshus);
    }
    
    public Map<String, Collection<String>> replaceInvalidWords(String oldStr, Map<String, String> banshus) {
        Map<String, Collection<String>> ret = Maps.newHashMap();
        List<String> oldList = Lists.newArrayList(StringUtils.split(oldStr, ' '));
        ret.put("ori", oldList); // 原始字符串集
        Map<Integer, String> wlList = Maps.newHashMap();
        Set<String> banshuSet = Sets.newHashSet();
        if (banshus != null) {
            for (int i = 0; i < oldList.size(); i++) {
                String s = oldList.get(i);
                if (whiteListWords.contains(s) || whiteListWords.contains(s.toLowerCase())) {
                    wlList.put(i, s);
                }
            }
            for (Entry<String, String> ent : banshus.entrySet()) {
                if (oldStr.contains(ent.getKey())) {
                    banshuSet.add(ent.getKey());
                    oldStr = oldStr.replace(ent.getKey(), ent.getValue());
                }
            }
        }
        ret.put("whitelist", Sets.newHashSet(wlList.values())); // 使用到的白名单子串
        ret.put("banshu", banshuSet); // 使用到的版署子串
        oldList = Lists.newArrayList(StringUtils.split(oldStr, ' '));
        List<String> newList = Lists.newArrayList();
        Set<String> badset = Sets.newHashSet();
        for (int i = 0; i < oldList.size(); i++) {
            if (wlList.containsKey(i)) {
                newList.add(wlList.get(i));
            } else {
                String s = oldList.get(i);
                String key = s.toLowerCase().trim();
                if (this.badwords.containsKey(key)) {
                    badset.add(key);
                    newList.add(this.badwords.get(key));
                } else {
                    newList.add(s);
                }
            }
        }
        ret.put("bad", badset); // 使用到的屏蔽字子串
        ret.put("newList", newList);
        return ret;
    }

    private boolean isChinese(String str) {
        if (isJapaneseFake(str)) {
            return false;
        }
        Pattern p = Pattern.compile("[\u4e00-\u9fa5]");
        Matcher m = p.matcher(str);
        return m.find();
    }

    private boolean isJapaneseFake(String str) {
        // 这里有个小修改，日文字库本来应该有一部分和中文字库重叠，这里先去掉重叠部分的判断，不能用这个方法真正的来判断日文文本
        Pattern p = Pattern.compile("[\u30a1-\u30f6\u3041-\u3093\uFF00-\uFFFF]");
        Matcher m = p.matcher(str);
        return m.find();
    }

    /**
     * 去掉字符串中的标点符号、空格和数字
     *
     * @param input
     * @return
     */
    public static String removePunctuation(String input) {
        return input.replaceAll(" +", "").replaceAll("[\\pP\\p{Punct}]", "").replaceAll("\\d+", "");
    }

    public String removeInvalidWords(long userId, String oldStr) {
        List<String> newList = Lists.newArrayList();
        if (!Strings.isNullOrEmpty(oldStr)) {

            boolean needBanshu = needBanshu(userId) || isChinese(oldStr);
            if (needBanshu) {
                newList.addAll(replaceInvalidWords(oldStr).get("newList"));
            } else {
                if (isBanShuVN(userId)) {
                    for (Entry<String, String> ent : this.banshuVN.entrySet()) {
                        if (oldStr.contains(ent.getKey())) {
                            oldStr = oldStr.replace(ent.getKey(), ent.getValue());
                        }
                    }
                }
                List<String> oldList = Lists.newArrayList(StringUtils.split(oldStr, ' '));
//                List<String> oldList = NLP4jUtil.nlp(oldStr);
                for (String s : oldList) {
                    String key = s.toLowerCase().trim();
                    if (this.badwords.containsKey(key)) {
                        newList.add(this.badwords.get(key));
                    } else {
                        newList.add(s);
                    }
                }
            }
        }
        return StringUtils.join(newList, ' ');
    }

    public String removeInvalidWords(String oldStr) {
        List<String> newList = Lists.newArrayList();
        if (!Strings.isNullOrEmpty(oldStr)) {
            for (Entry<String, String> ent : this.banshus.entrySet()) {
                if (oldStr.contains(ent.getKey())) {
                    oldStr = oldStr.replace(ent.getKey(), ent.getValue());
                }
            }

            List<String> oldList = Lists.newArrayList(StringUtils.split(oldStr, ' '));
            for (String s : oldList) {
                String key = s.toLowerCase().trim();
                if (this.badwords.containsKey(key)) {
                    newList.add(this.badwords.get(key));
                } else {
                    newList.add(s);
                }
            }
        }
        return StringUtils.join(newList, ' ');
    }

    public List<String> getInvalidWords(long userId, String signature) {
        List<String> invalidWords = Lists.newArrayList();
        if (!Strings.isNullOrEmpty(signature)) {
            boolean needBanshu = needBanshu(userId) || isChinese(signature);
            if (needBanshu) {
                for (Entry<String, String> ent : this.banshus.entrySet()) {
                    if (signature.contains(ent.getKey())) {
                        invalidWords.add(signature);
                    }
                }
            }
            if (isBanShuVN(userId)) {
                for (Entry<String, String> ent : this.banshuVN.entrySet()) {
                    if (signature.contains(ent.getKey())) {
                        invalidWords.add(signature);
                    }
                }
            }
            List<String> oldList = Lists.newArrayList(StringUtils.split(signature, ' '));
            for (String s : oldList) {
                if (this.badwords.containsKey(s.toLowerCase().trim()) && !invalidWords.contains(s)) {
                    invalidWords.add(s);
                }
            }
        }

        return invalidWords;
    }

    public boolean needBanshu(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user.getLanguage() == GameLanguage.zh_CN) {
            return true;
        }
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(userId);
        return ext == null ? false : GeoIp.instance.isFromCountry(ext.getIp(), "CN");
    }
    
    public boolean isBanShuVN(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        return user.getRegisterChannel().equals("camel_banshu_vn");
    }

    public Map<String, String> getBadwordsName() {
        return Collections.unmodifiableMap(badwordsName);
    }

}
