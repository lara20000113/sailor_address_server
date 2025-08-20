CREATE TABLE `user_address_schema`
(
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `region` varchar(32) NOT NULL COMMENT '地址所属region',
  `schema_json` varchar(2560) DEFAULT NULL COMMENT 'gcc、mega新增结构化字段schema',
  `valid` tinyint(1) DEFAULT '1' COMMENT '有效性: 0: 无效,1: 有效',
  `ctime` bigint(20) DEFAULT '0' COMMENT '创建时间',
  `utime` bigint(20) DEFAULT '0' COMMENT '更新时间',
  PRIMARY KEY (`id`)
);