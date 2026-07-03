package com.stack.api.utils;


import org.apache.commons.lang3.RandomUtils;
import org.apache.commons.lang3.StringUtils;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;


public class CommonUtil {


    /**
     * 使用 MD5 算法对输入字符串进行哈希处理。
     *
     * @param input 需要哈希的原始字符串
     * @return MD5 哈希值的十六进制字符串表示，如果发生错误则返回 null
     */
    public static String getMD5Hash(String input) {
        if (input == null || input.isEmpty()) {
            return null; // 或抛出异常
        }
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] inputBytes = input.getBytes(StandardCharsets.UTF_8);
            byte[] digestBytes = md.digest(inputBytes);

            // 将字节数组转换为十六进制字符串
            BigInteger bigInt = new BigInteger(1, digestBytes);
            StringBuilder hashText = new StringBuilder(bigInt.toString(16));

            // 补齐前导零 (确保输出是32位)
            while (hashText.length() < 32) {
                hashText.insert(0, "0");
            }

            return hashText.toString();

        } catch (NoSuchAlgorithmException e) {
            // 在实际应用中，你可能想记录日志并抛出运行时异常
            return null;
        }
    }


    public static String outString(String keyword, List<String> list1) {

        // 查找第一个包含 keyword 的元素
        Optional<String> found = list1.stream()
                .filter(s -> s.contains(keyword))
                .findFirst();
        return found.orElse("");
    }




    public static List<String> splitByLengthSafe(String str, int length) {
        if (StringUtils.isEmpty(str) || length <= 0) {
            return new ArrayList<>();
        }
        List<String> list = new ArrayList<>();
        for (int i = 0; i < str.length(); i += length) {
            list.add(StringUtils.substring(str, i, i + length));
        }
        return list;
    }

    /**
     * 获取时间戳
     */
    public static String getTimestamp() {
        return String.valueOf(System.currentTimeMillis() / 1000);
    }


    /**
     * 对所有待签名参数按照字段名的ASCII 码从小到大排序
     */
    public static String sort(String url, String timestamp, String ticket, String noncestr) {
        return "jsapi_ticket=" + ticket + "&noncestr=" + noncestr + "&timestamp=" + timestamp + "&url=" + url;
    }


    /**
     * 将字符串进行sha1加密
     */
    public static String sha1(String str) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-1");
            digest.update(str.getBytes());
            byte[] messageDigest = digest.digest();
            // 创建 16进制字符串
            StringBuilder hexString = new StringBuilder();
            // 字节数组转换为 十六进制 数
            for (byte b : messageDigest) {
                String shaHex = Integer.toHexString(b & 0xFF);
                if (shaHex.length() < 2) {
                    hexString.append(0);
                }
                hexString.append(shaHex);
            }
            return hexString.toString();

        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
        return "";
    }


    public static String generateRandomString() {
        String ALPHA_NUMERIC_STRING = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        Random random = new Random();
        StringBuilder builder = new StringBuilder();

        // Generate the first uppercase letter
        char firstChar = ALPHA_NUMERIC_STRING.charAt(random.nextInt(26));
        builder.append(Character.toUpperCase(firstChar));

        // Add two more random letters (not necessarily uppercase)
        for (int i = 0; i < 2; i++) {
            int index = random.nextInt(26); // Only letters, not numbers
            builder.append(ALPHA_NUMERIC_STRING.charAt(index));
        }

        // Add ***
        builder.append("***");

        // Add three more random alphanumeric characters
        for (int i = 0; i < 3; i++) {
            int index = random.nextInt(ALPHA_NUMERIC_STRING.length());
            builder.append(ALPHA_NUMERIC_STRING.charAt(index));
        }

        return builder.toString();
    }

    public static int generateRandomNum() {
        Random random = new Random();
        return random.nextInt(101) + 9900;
    }

    public static long generateRandomTime(long time) {
        long min = time - 1000;
        long max = time - 820;
        return RandomUtils.nextLong(min, max);
    }
}

