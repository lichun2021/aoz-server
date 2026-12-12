alter table payment_order
    add local_currency_type varchar(200) default '' null,
    add local_currency_amount float default 0 null;

alter table payment_record
    add local_currency_type varchar(200) default '' null,
    add local_currency_amount float default 0 null;