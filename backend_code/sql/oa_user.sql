/*
 Navicat Premium Data Transfer - OA Project

 Target Database       : oadata
Target Server Type    : MySQL
 Target Server Version : 50744

 Date: 09/02/2026 14:25:45
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for oa_user
-- ----------------------------
DROP TABLE IF EXISTS `oa_user`;
CREATE TABLE `oa_user`  (
  `uid` int(10) UNSIGNED NOT NULL AUTO_INCREMENT,
  `nickname` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '',
  `username` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '',
  `password` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '',
  `phone` varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `create_time` bigint(20) NULL DEFAULT 0,
  PRIMARY KEY (`uid`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Compact;

-- ----------------------------
-- Records of oa_user
-- ----------------------------
INSERT INTO `oa_user` VALUES (1, '管理员', 'admin', '46f94c8de14fb36680850768ff1b7f2a', '18812123030', 1754006460);
INSERT INTO `oa_user` VALUES (2, '张明', 'zhang', '46f94c8de14fb36680850768ff1b7f2a', '18812123031', 1754006460);
INSERT INTO `oa_user` VALUES (3, '王闯', 'wang', '46f94c8de14fb36680850768ff1b7f2a', '18812123032', 1754006464);

SET FOREIGN_KEY_CHECKS = 1;
