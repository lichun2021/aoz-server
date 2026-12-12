CREATE TABLE user_popularity_reward20230505 LIKE user_popularity_reward;
CREATE TABLE alliance_popularity_reward20230505 LIKE alliance_popularity_reward;

INSERT INTO user_popularity_reward20230505
SELECT * FROM user_popularity_reward WHERE season_id = 2;
INSERT INTO alliance_popularity_reward20230505
SELECT * FROM alliance_popularity_reward WHERE season_id = 2;

DELETE FROM user_popularity_reward WHERE season_id = 2;
DELETE FROM alliance_popularity_reward WHERE season_id = 2;

-- 重置联盟旗帜特效过期时间, 改为9月1日0点
CREATE TABLE alliance_buff230505 LIKE alliance_buff;

INSERT INTO alliance_buff230505
SELECT * FROM alliance_buff WHERE gid IN(68419592,68419593,68419594,68419595) AND expire_time > 1693497600000;

UPDATE alliance_buff SET expire_time = 1693526400000 WHERE gid IN(68419592,68419593,68419594,68419595) AND expire_time > 1693526400000;