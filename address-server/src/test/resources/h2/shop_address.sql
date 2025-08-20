CREATE TABLE `shop_address`
(
    `id`             bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `shop_id`        bigint(20) NOT NULL DEFAULT '0' COMMENT '商家id',
    `address_name`   varchar(200) NOT NULL DEFAULT '' COMMENT '商家地址',
    `second_city_id` int(11) NOT NULL DEFAULT '0' COMMENT '二级城市id',
    `third_city_id`  int(11) NOT NULL DEFAULT '0' COMMENT '三级城市id',
    `latitude`       varchar(30)  NOT NULL DEFAULT '' COMMENT '纬度',
    `longitude`      varchar(30)  NOT NULL DEFAULT '' COMMENT '经度',
    `extra`          varchar(300)  DEFAULT NULL COMMENT '扩展信息,json串',
    `ctime`          bigint(20) NOT NULL DEFAULT '0' COMMENT '创建时间',
    `utime`          bigint(20) NOT NULL DEFAULT '0' COMMENT '更新时间',
    `valid`          tinyint(1) NOT NULL DEFAULT '1' COMMENT '有效性: 0: 无效,1: 有效',
    `first_city_id` int(11) NOT NULL DEFAULT '0' COMMENT '一级城市id',
    `source` tinyint(3) DEFAULT '1' COMMENT '地址更新来源, 1-BD, 2-坐标纠错',
    `region` varchar(32) NOT NULL DEFAULT '' COMMENT '地址所属region',
    `post_code` varchar(64) NOT NULL DEFAULT '' COMMENT '地址postCode',
    PRIMARY KEY (`id`)
);
CREATE INDEX `idx_shop_id` ON `shop_address` (`shop_id`);