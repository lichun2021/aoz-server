package com.camelgames.slg.gmtools.service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.tools.LoggerService;
import com.camelgames.tools.TextTemplateWrapper;
import commontools.UcloudMailSender;

public class CatGameService {
    public static CatGameService instance;
    JdbcTemplate jdbcTemplate;

    private Map<Integer, String> deadMessage = new HashMap<Integer, String>();

    private Map<Integer, String> killMessage = new HashMap<Integer, String>();
    private Map<Integer,Map<Integer,String[]>>answerMap = new HashMap<Integer,Map<Integer,String[]>>();

    public CatGameService() {
        instance = this;
        deadMessage.put(1, "根据你的回应，{0}选择离开了。<p>{0}留下了孤独的你，在风暴中继续绝望着。<p>不知过了多久……<p>终于，你放弃了绝望。");
        deadMessage.put(2, "你被{0}的僚机运回了地球，而你却已然不再是你自己了……<p>实验室刺鼻的药水气味灼烧着你的身体。<p>也可能是你那艘飞船的身体……<p>剧烈的疼痛……随着每一次你被切割开来……<p>就快结束了……你鼓励着自己。");
        deadMessage.put(3, "{0}将你从风暴中救了出来，然后不及你反应便光速逃离了。<p>你愣在原地……<p>你并不能控制“自己”，也就是不能动。<p>那么现在该做什么呢？<p>你思考着，并没有注意到你的身体和飞船正在缓缓复原着……");
        deadMessage.put(4, "{0}不由分说把你炸了个粉碎……<p>“望”着扑来的毁灭热浪，你“轻笑了一声”，“说道”：<p>这才是人类。");
        killMessage.put(1, "根据{0}的回应，你选择离开了。<p>你留下了孤独的{0}，在风暴中继续绝望着。<p>不知过了多久……<p>终于，{0}放弃了绝望。");
        killMessage.put(2, "{0}被你的僚机运回了地球，而{0}却已然不再是{0}自己了……<p>实验室刺鼻的药水气味灼烧着{0}的身体。<p>也可能是{0}那艘飞船的身体……<p>剧烈的疼痛……随着每一次{0}被切割开来……<p>就快结束了……{0}鼓励着自己。");
        killMessage.put(3, "你将{0}从风暴中救了出来，然后不及{0}反应便光速逃离了。<p>{0}愣在原地……<p>{0}并不能控制“自己”，也就是不能动。<p>那么现在该做什么呢？<p>{0}思考着，并没有注意到{0}的身体和飞船正在缓缓复原着……");
        killMessage.put(4, "你不由分说把{0}炸了个粉碎……<p>“望”着扑来的毁灭热浪，{0}“轻笑了一声”，“说道”：<p>这才是人类。");
        Map<Integer,String[]> answer = new HashMap<Integer,String[]>();
        answer.put(1, new String[]{"人类难道还不够孤单吗？请做一个乐观的人吧。","可能是的"});
        answer.put(2, new String[]{"我们早晚能感知到它们的，也许我们正被暗中观察也说不定。","必然是的"});
        answer.put(3, new String[]{"不要做断言，要对未知保持足够的敬畏。","不确定"});
        answerMap.put(1,answer);
        
        answer = new HashMap<Integer,String[]>();
        answer.put(1, new String[]{"很有可能对方和人类的思维方式相近，那么应该可以友善沟通，不会只存在互相伤害的。","可能并不是"});
        answer.put(2, new String[]{"我肯定会第一时间毁灭它们的，“猜疑链”懂不懂？","必然是"});
        answer.put(3, new String[]{"第一时间的印象将会指引你的行为，那怕是下意识的行为。","完全无法判断"});
        answerMap.put(2,answer);
        
        answer = new HashMap<Integer,String[]>();
        answer.put(1, new String[]{"很万一是个“二向铂”，那人类不就灭亡了吗？我当然不会那么冒失，谨慎才是上策，我不会带走它的。","留下"});
        answer.put(2, new String[]{"只要我判断可以做到，我会让这个文明消失，带安全的事物回去研究，这不是残忍，这是对人类种群的负责。","毁掉"});
        answer.put(3, new String[]{"那东西一定有着重大意义，对人类和对方文明都是。我有义务将它带回去，人类值得冒这个险。","带回"});
        answerMap.put(3,answer);
        
        answer = new HashMap<Integer,String[]>();
        answer.put(1, new String[]{"不再与这未知事物做更多的接触，迅速逃离。",""});
        answer.put(2, new String[]{"将它带回地球，解剖并研究。",""});
        answer.put(3, new String[]{"帮它解除束缚，然后迅速逃离。",""});
        answer.put(4, new String[]{"未知因素太多，果断将它炸毁。",""});
        answerMap.put(4,answer);
    }

    public JdbcTemplate getJdbcTemplate() {
        return jdbcTemplate;
    }

    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean addCatGame(String name, String email, int choice1, int choice2, int choice3, int choice_dead, int kill_id) {
        try {

            String sql = "insert cat_game ( `name`,  `email`,  `choice1`,  `choice2`,  `choice3`,  `choice_dead`,  `kill_id`) values (?,?,?,?,?,?,?)";
            jdbcTemplate.update(sql, new Object[] { name, email, choice1, choice2, choice3, choice_dead, kill_id });
           
            if (kill_id > 0) {
              
             //   String killMsg = killMessage.get(choice_dead).replaceAll("\\{0\\}", (String) killMap.get("name"));             

                jdbcTemplate.update("update cat_game set kill_time=?,killer_name=?,kill_type=? where id=?", new Object[] { System.currentTimeMillis() / 1000, name, choice_dead, kill_id });
                String deadMsg = deadMessage.get(choice_dead).replaceAll("\\{0\\}", name);
               // sendDead((String) killMap.get("email"), "死亡结局", deadMsg);
                
                Map latterUser = new HashMap();
                latterUser.put("name", name);
                latterUser.put("email", email);
                latterUser.put("choice1", choice1);
                latterUser.put("choice2", choice2);
                latterUser.put("choice3", choice3);
                latterUser.put("choice_dead", choice_dead);
                latterUser.put("kill_id", kill_id);
                latterUser.put("kill_type", 0);

                setMailData(latterUser);
                Map currentMap = getCatGame(kill_id);
                   currentMap.put("kill_type", choice_dead);
                   setMailData(currentMap);   
                Map preMap = null;
                if(currentMap != null && (Integer)currentMap.get("kill_id")>0){
                    preMap = getCatGame((Integer)currentMap.get("kill_id"));                    
                }
                setMailData(preMap);
                
                Map mailData = new HashMap();
                mailData.put("preUser", preMap);
                mailData.put("currentUser", currentMap);
                mailData.put("latterUser", latterUser);
                sendDead((String)currentMap.get("email"), "游戏结局", mailData);
            }

        } catch (Exception e) {
            LoggerService.error("add system mail template fail", e);
            return false;
        }
        return true;
    }
    
    private void setMailData(Map userMap){
         if(userMap!=null){
             userMap.put("answer1", answerMap.get(1).get(userMap.get("choice1"))[0]);
             userMap.put("answer1_2", answerMap.get(1).get(userMap.get("choice1"))[1]);
             
             userMap.put("answer2", answerMap.get(2).get(userMap.get("choice2"))[0]);
             userMap.put("answer2_2", answerMap.get(2).get(userMap.get("choice2"))[1]);
             
             userMap.put("answer3", answerMap.get(3).get(userMap.get("choice3"))[0]);
             userMap.put("answer3_2", answerMap.get(3).get(userMap.get("choice3"))[1]);
                        
             if(userMap.containsKey("kill_type") &&(Integer)userMap.get("kill_type")>0){
                 userMap.put("dead_type", answerMap.get(4).get(userMap.get("kill_type"))[0]);
                 userMap.put("end", deadMessage.get(userMap.get("kill_type")).replaceAll("\\{0\\}", (String)userMap.get("name")));

             }
         }
        
        
    }

    public Map getCatGameByName(String name) {
        return (Map) jdbcTemplate.query("select * from cat_game where name=?", new Object[] { name }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {

                while (rs.next()) {
                    return fromResultSet(rs);
                }
                return null;
            }
        });
    }

    public Map getCatGame(int id) {
        return (Map) jdbcTemplate.query("select * from cat_game where id=?", new Object[] { id }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {

                while (rs.next()) {
                    return fromResultSet(rs);
                }
                return null;
            }
        });
    }

    private Map fromResultSet(ResultSet rs) throws SQLException {
        Map info = new HashMap();
        info.put("id", rs.getInt("id"));
        info.put("name", rs.getString("name"));
        info.put("email", rs.getString("email"));
        info.put("choice1", rs.getInt("choice1"));
        info.put("choice2", rs.getInt("choice2"));
        info.put("choice3", rs.getInt("choice3"));
        info.put("choice_dead", rs.getInt("choice_dead"));
        info.put("kill_id", rs.getInt("kill_id"));
        info.put("kill_time", rs.getInt("kill_time"));
        info.put("killer_name", rs.getString("killer_name"));
        info.put("kill_type", rs.getInt("kill_type"));
        info.put("lock_time", rs.getInt("lock_time"));
        return info;
    }

    public Map getFirstUnfinished() {
       
        Map userData = (Map) jdbcTemplate.query("select * from cat_game where kill_type=0  and lock_time<? order by id desc limit 1", new Object[] { System.currentTimeMillis()/1000 -60*5}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {

                while (rs.next()) {
                    return fromResultSet(rs);
                }
                return null;
            }
        });
        
        if(userData!=null){
            jdbcTemplate.update("update cat_game set lock_time=? where id=?", new Object[] { System.currentTimeMillis() / 1000, userData.get("id") });
        }
        return userData;
    }

    public static void sendDead(String address, String subject, Map pageData) {
        TextTemplateWrapper templateWrapper = new TextTemplateWrapper();
        templateWrapper.setTemplateDiretoryPath("WEB-INF/template");
        templateWrapper.init();
        try {
            String title = subject;
        
            String html = templateWrapper.transform("catGame_dead.html", pageData);
            if (html == null) {
                throw new Exception("report stat error,trans html is null");

            }
            UcloudMailSender.getInstance().send(address, title, html);

        } catch (Exception e) {
            e.printStackTrace();
            LoggerService.error("sent mail error. ", e);
        }
    }

    
    public static void main(String[] args) {

        // sendOne("lihaiming@camel4u.com", "test", "aaaaa", 20);

    }

}
