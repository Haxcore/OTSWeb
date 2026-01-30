package com.supcon.commonResource;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

/**
 * 加签/解签
 * @author lijiaxin
 * @date 2025年7月9日
 */
public class SignUtil {
    public static final Logger LOGGER = LogManager.getLogger(SignUtil.class);
    private static final String ALGORITHM = "HmacSHA256";
    private static final Charset CHARSET = StandardCharsets.UTF_8;

    /**
     * 加签
     * @param data   原始数据
     * @param secret 密文
     * @param salt   盐
     * @return 签名
     */
    public static String generateSignature(String data, String secret, String salt) {
        String fullKey = secret + salt;
        byte[] signature = null;
        try {
            Mac hmac = Mac.getInstance(ALGORITHM);
            hmac.init(new SecretKeySpec(fullKey.getBytes(CHARSET), ALGORITHM));
            signature = hmac.doFinal(data.getBytes(CHARSET));
        } catch (NoSuchAlgorithmException noSuchAlgorithmException) {
            LOGGER.error("NoSuchAlgorithmException: " + noSuchAlgorithmException.getMessage());
            noSuchAlgorithmException.printStackTrace();
        } catch (InvalidKeyException invalidKeyException) {
            LOGGER.error("InvalidKeyException: " + invalidKeyException.getMessage());
            invalidKeyException.printStackTrace();
        } catch (Exception e) {
            LOGGER.error("Generate signature failed: " + e.getMessage());
            e.printStackTrace();
        }

        return Base64.getUrlEncoder().withoutPadding().encodeToString(signature);
    }

    /**
     * 验签
     * @param receivedSignature 要对比的签名
     * @param data              原始数据
     * @param secret            密文
     * @param salt              盐
     * @return 验签结果
     */
    public static boolean verifySignature(String receivedSignature, String data, String secret, String salt) {
        String computedSig = generateSignature(data, secret, salt);

        return computedSig.equals(receivedSignature);
    }
}
