CREATE TABLE `appstore_receipt_detail` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `uuid` varchar(100) DEFAULT '',
  `original_purchase_date` varchar(100) DEFAULT '',
  `quantity` varchar(100) DEFAULT '',
  `original_purchase_date_pst` varchar(100) DEFAULT '',
  `purchase_date_ms` varchar(100) DEFAULT '',
  `purchase_date` varchar(100) DEFAULT '',
  `original_transaction_id` varchar(100) DEFAULT '',
  `in_app_ownership_type` varchar(100) DEFAULT '',
  `unique_identifier` varchar(100) DEFAULT '',
  `original_purchase_date_ms` varchar(100) DEFAULT '',
  `transaction_id` varchar(100) DEFAULT '',
  `unique_vendor_identifier` varchar(100) DEFAULT '',
  `version_external_identifier` varchar(100) DEFAULT '',
  `item_id` varchar(100) DEFAULT '',
  `app_item_id` varchar(100) DEFAULT '',
  `purchase_date_pst` varchar(100) DEFAULT '',
  `bvrs` varchar(100) DEFAULT '',
  `is_trial_period` varchar(100) DEFAULT '',
  `bid` varchar(100) DEFAULT '',
  `is_in_intro_offer_period` varchar(100) DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `uuid` (`uuid`),
  KEY `transaction_id` (`transaction_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

alter table user_jail_break_log_payment
    add uuid varchar(100) default '' null;
