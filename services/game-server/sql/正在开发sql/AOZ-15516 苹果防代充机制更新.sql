alter table payment_order
    add game_uuid varchar(100) null, ALGORITHM=INPLACE, LOCK=NONE;

create index game_uuid
    on payment_order (game_uuid);