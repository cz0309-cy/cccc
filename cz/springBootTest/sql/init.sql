-- ============================================================
-- 暗区突围认证模块 初始化 SQL
-- 数据库: arena_breakout_db
-- 账号/密码: root / 123456
-- 执行方式: mysql -uroot -p123456 < sql/init.sql
-- 演示账号: admin / 123456, tiga / 123456
-- 密码格式: pbkdf2$迭代次数$salt(Base64)$hash(Base64)
-- ============================================================

CREATE DATABASE IF NOT EXISTS arena_breakout_db
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE arena_breakout_db;

CREATE TABLE IF NOT EXISTS sys_user (
  id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  username    VARCHAR(64)  NOT NULL                COMMENT '登录账号',
  password    VARCHAR(255) NOT NULL                COMMENT '密码(PBKDF2)',
  nickname    VARCHAR(64)  DEFAULT NULL            COMMENT '昵称',
  status      TINYINT      NOT NULL DEFAULT 1      COMMENT '状态: 1-正常 0-禁用',
  create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_sys_user_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

INSERT IGNORE INTO sys_user (username, password, nickname, status) VALUES
('admin', 'pbkdf2$120000$gitglGWArA9pyf7mVBTcJg==$qvAFKxlmVzmhu0FnL2MUEuyH+x7x1Ffitb8m5EpiSwI=', '管理员', 1),
('tiga',  'pbkdf2$120000$gitglGWArA9pyf7mVBTcJg==$qvAFKxlmVzmhu0FnL2MUEuyH+x7x1Ffitb8m5EpiSwI=', '迪迦', 1);

-- ============================================================
-- 首页物资库模块：暗区物资表 + 演示数据
-- 前端首页 /home 的展示与搜索均基于此表
-- 分类: 武器/防具/医疗/弹药/配件/收藏品
-- ============================================================

CREATE TABLE IF NOT EXISTS game_item (
  id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  name        VARCHAR(64)  NOT NULL                COMMENT '物资名称',
  category    VARCHAR(32)  NOT NULL                COMMENT '分类: 武器/防具/医疗/弹药/配件/收藏品',
  rarity      VARCHAR(16)  NOT NULL DEFAULT '普通'  COMMENT '稀有度: 普通/精良/稀有/史诗/传说',
  icon        VARCHAR(16)  DEFAULT NULL            COMMENT '图标(emoji)',
  price       INT          NOT NULL DEFAULT 0      COMMENT '参考价格(柯恩币)',
  stock       INT          NOT NULL DEFAULT 0      COMMENT '库存数量',
  description VARCHAR(255) DEFAULT NULL            COMMENT '描述',
  hot         TINYINT      NOT NULL DEFAULT 0      COMMENT '是否热门: 1-是 0-否',
  create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  KEY idx_game_item_category (category),
  KEY idx_game_item_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='暗区物资表';

INSERT IGNORE INTO game_item (id, name, category, rarity, icon, price, stock, description, hot) VALUES
(1,  'M4A1突击步枪',   '武器',   '史诗', '🔫', 152000, 34,  '全能型突击步枪，稳定性与杀伤力均衡，暗区常青树', 1),
(2,  'AK-74N突击步枪', '武器',   '精良', '🔫',  98000, 52,  '苏制经典，威力强劲，后坐力偏大需压枪技巧', 1),
(3,  'SVD狙击步枪',    '武器',   '传说', '🎯', 320000,  8,  '半自动狙击步枪，远距离一击致命，稀世珍品', 0),
(4,  'MP5冲锋枪',      '武器',   '精良', '🔫',  76000, 88,  '近距离压制利器，射速极高，适合狭小空间作战', 0),
(5,  '沙漠之鹰',       '武器',   '稀有', '🔫',  64000, 41,  '大口径手枪，停止力极强，副武器首选', 0),
(6,  '6B43重型防弹衣', '防具',   '史诗', '🦺', 128000, 19,  '六级重型护甲，防护面积大，扛得住连续射击', 1),
(7,  'Altyn战术头盔',  '防具',   '稀有', '🪖',  45000, 60,  '全包裹头盔，面罩可有效抵挡破片与流弹', 0),
(8,  '军用急救包',     '医疗',   '稀有', '🩹',  12000, 200, '恢复大量生命值，战地急救必备物资', 1),
(9,  '止血带',         '医疗',   '普通', '🩸',   3200, 500, '快速止血，防止失血过多导致休克', 0),
(10, '7.62×39mm BT弹', '弹药',   '史诗', '🎯',    890, 999, '高穿透弹药，破甲能力强，专治重甲目标', 1),
(11, '5.56×45mm弹',   '弹药',   '精良', '🎯',    520, 800, '通用步枪弹，精度与伤害均衡，补给量大', 0),
(12, '4倍光学瞄准镜',  '配件',   '稀有', '🔭',  21000, 33,  '中远距离瞄准镜，视野清晰，提升命中率', 0),
(13, '战术消音器',     '配件',   '史诗', '🔧',  34000, 22,  '降低开火噪音与枪口焰，隐蔽作战利器', 0),
(14, '金条',           '收藏品', '传说', '🏆', 680000,  3,  '高价值收藏品，暗区硬通货，极其稀有', 1),
(15, '古典怀表',       '收藏品', '史诗', '⌚',  96000, 12,  '做工精美的古董怀表，收藏家眼中的珍品', 0),
(16, '机密文件',       '收藏品', '传说', '📄', 420000,  5,  '标注机密等级的档案文件，来历不明价值不菲', 0);

-- ============================================================
-- 交易行模块：交易订单表
-- 玩家在交易行购买物资后生成订单记录
-- ============================================================

CREATE TABLE IF NOT EXISTS trade_order (
  id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  order_no    VARCHAR(64) NOT NULL                COMMENT '订单号',
  item_id     BIGINT      NOT NULL                COMMENT '物资ID',
  item_name   VARCHAR(64) NOT NULL                COMMENT '物资名称(快照)',
  buyer       VARCHAR(64) NOT NULL                COMMENT '买家账号',
  quantity    INT         NOT NULL DEFAULT 1      COMMENT '购买数量',
  unit_price  INT         NOT NULL DEFAULT 0      COMMENT '单价(柯恩币)',
  total_price INT         NOT NULL DEFAULT 0      COMMENT '总价(柯恩币)',
  create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_trade_order_no (order_no),
  KEY idx_trade_order_buyer (buyer)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='交易订单表';
