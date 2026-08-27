package org.example.entity;

import org.json.JSONObject;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.Random;

public class Captcha {
    private static final String ALGORITHM = "AES";
    //AES 算法支持的密钥长度通常是 128 位（16 字节）、192 位（24 字节）或 256 位（32 字节）。
    private static final int KEY_SIZE = 128;
    private static final String SECRET_KEY = "MyBlogMyBlogMyBlogMyBlog";
    //public static final SecretKey SECRET_KEY = generateKey();

    //暂时不知道怎么生成一个一直固定的密钥，使用密钥生成方法generateKey每次调用会生成不一样的密钥
    //上述问题已有解决思路，但是暂时不使用密钥生成方法生成密钥
    public static SecretKey generateKey() {
        // 获取AES密钥生成器实例
        KeyGenerator keyGen = null;
        try {
            keyGen = KeyGenerator.getInstance("AES");
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
        // 初始化密钥生成器，设置密钥长度
        keyGen.init(KEY_SIZE);
        // 生成密钥
        SecretKey secretKey = keyGen.generateKey();
        return secretKey;
    }


    public static String generateCaptcha(int length) {
        // 定义验证码字符集，包括大小写字母和数字
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        // 使用SecureRandom生成安全的随机数
        Random random = new SecureRandom();
        // 构建验证码字符串
        StringBuilder captcha = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            // 从字符集中随机选择一个字符添加到验证码字符串中
            captcha.append(chars.charAt(random.nextInt(chars.length())));
        }
        return captcha.toString();
    }

    /**
     * 使用AES算法加密数据
     *
     * @param data 要加密的数据
     * @return 加密后的数据（Base64编码）
     * @throws Exception 如果加密过程中发生异常，则抛出Exception
     */
    public static String encrypt(Map<String,Object> data) throws Exception {
        // 将密钥字符串转换为密钥对象SecretKeySpec，指定加密算法为AES
        //.getBytes(Charset charset) 是 String 类的一个方法，用于将字符串按照指定的字符集（Charset）编码为字节序列（byte[]）。
        //StandardCharsets.UTF_8 作为参数传递给 .getBytes() 方法，指定了编码字符串时要使用的字符集是 UTF-8。
        SecretKeySpec secretKeySpec = new SecretKeySpec(SECRET_KEY.getBytes(StandardCharsets.UTF_8), ALGORITHM);
        // 创建Cipher对象，设置加密算法为AES
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        // 初始化cipher，设置模式为加密，设置密钥
        cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec);
        // 将Map类型数据转为String
        JSONObject jsonObject = new JSONObject(data);
        String stringData = jsonObject.toString();
        System.out.println("mapData:" + stringData);
        // 对数据进行加密，并返回Base64编码后的加密字符串
        byte[] encryptedBytes = cipher.doFinal(stringData.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(encryptedBytes);
    }

    /**
     * 使用AES算法加密数据
     *
     * @param encryptedData 要解密的数据
     * @return 解密后的数据（String）
     * @throws Exception 如果加密过程中发生异常，则抛出Exception
     */
    public static JSONObject decrypt(String encryptedData) throws Exception {
        // 将密钥字符串转换为SecretKeySpec对象，指定加密算法为AES
        SecretKeySpec secretKeySpec = new SecretKeySpec(SECRET_KEY.getBytes(StandardCharsets.UTF_8), ALGORITHM);
        // 创建Cipher对象，并初始化为解密模式
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, secretKeySpec);
        // 对Base64编码后的加密数据进行解码，并解密
        byte[] decodedBytes = Base64.getDecoder().decode(encryptedData);
        byte[] decryptedBytes = cipher.doFinal(decodedBytes);
        // 返回解密后的字符串,对应上面方法的stringData,并将其转为json对象
        String stringData = new String(decryptedBytes, StandardCharsets.UTF_8);
        return new JSONObject(stringData);
    }

//    public static void main(String[] args) throws Exception {
//        String captcha = generateCaptcha(6);
//        System.out.println("验证码：" + captcha);
//        String encrypt = encrypt(captcha);
//        System.out.println("加密后的验证码：" + encrypt);
//        String decrypt = decrypt(encrypt);
//        System.out.println("解密后的验证码：" + decrypt);
//    }
}
