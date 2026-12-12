delete from broadcast_mail where sys_mail_id = 1899 or sys_mail_id = 1901;
delete from mail_co where id in (select id from mail_sys where reward = '67240050,2,1,67240078,2,1,67698707,0,2');
delete from mail_sys where reward='67240050,2,1,67240078,2,1,67698707,0,2';