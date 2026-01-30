package com.supcon.commonResource;


import org.apache.commons.codec.binary.Base64;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

 
/*
 * 加解密工具栏
 * */
public class SMUtil {
	
    private SMUtil(){
    }
         
	 public static final Logger LOGGER = LogManager.getLogger(SMUtil.class);
	 
	  private static final String ALGORITHM_NAME = "AES";//"SM4";
	  private static final String ALGORITHM_ECB_PKCS5PADDING =  "AES/ECB/PKCS5Padding";//"SM4/ECB/PKCS5Padding";
     private static final String SECRET_KEY="SUPCON_OTSWeb_RD";//固定16位长度
 
     private static final String SMENCRYPT_PRE = "OTSSMENCRYPT#";
    /**
     * 将明文字符串加密成密文后，用Base64编码，并加上SMENCRYPT#作为前缀
     * @param plainStr 明文字符串
     * @return Base64编码后的密文,并且加上 SMENCRYPT# 前缀
     */
    public static String smEncrypt(String plainStr){
        if(org.apache.commons.lang3.StringUtils.isEmpty(plainStr) || isEncryptBySMCrypto(plainStr)==true){
            return plainStr;
        }
        String encResult = null;
        try {
            byte[] encBytes = encrypt(plainStr.getBytes("UTF-8"), SECRET_KEY);
            encResult = SMENCRYPT_PRE + Base64.encodeBase64String(encBytes);
        } catch (Exception e) {
        	LOGGER.error(LangHelper.getMessage("x_0179") + "：", e);
        }
        return encResult;
    }


    /**
     * 国密算法解密，要有前缀SMENCRYPT#
     * @param encStr 加密字符串，要有前缀SMENCRYPT#，表示是通过国密算法加密的
     * @return
     */
    public static String smDecrypt(String encStr){
        if(org.apache.commons.lang3.StringUtils.isEmpty(encStr) || isEncryptBySMCrypto(encStr) == false){
            return encStr;
        }
        String decResult = null;
        String removePre = org.apache.commons.lang3.StringUtils.remove(encStr, SMENCRYPT_PRE);
        try {
            byte[] decBytes = decrypt(Base64.decodeBase64(removePre), SECRET_KEY);
            decResult = new String(decBytes, "UTF-8");
        } catch (Exception e) {
        	LOGGER.error(LangHelper.getMessage("x_0179") + "：", e);
        }
        return decResult;
    }


    /**
     * 判断是否用国密算法加密过，通过判断前缀是否有SMENCRYPT#
     * @return 有SMENCRYPT#为true表示用了国密算法加密了
     */
    public static boolean isEncryptBySMCrypto(String encStr){
        return org.apache.commons.lang3.StringUtils.contains(encStr, SMENCRYPT_PRE);
    }
    
    
    /**
     * 加密，SM4-ECB-PKCS5Padding
     *
     * @param data 要加密的明文
     * @return 加密后的密文
     * @throws Exception 加密异常
     */
    public static byte[] encrypt(byte[] data,String SM4_KEY ) throws Exception {
      return sm4(data, SM4_KEY.getBytes(), Cipher.ENCRYPT_MODE);
    }
   
    /**
     * 解密，SM4-ECB-PKCS5Padding
     *
     * @param data 要解密的密文
     * @return 解密后的明文
     * @throws Exception 解密异常
     */
    public static byte[] decrypt(byte[] data,String SM4_KEY) throws Exception {
      return sm4(data, SM4_KEY.getBytes(), Cipher.DECRYPT_MODE);
    }
   
    /**
     * SM4对称加解密
     *
     * @param input 明文（加密模式）或密文（解密模式）
     * @param key   密钥
     * @param mode  Cipher.ENCRYPT_MODE - 加密；Cipher.DECRYPT_MODE - 解密
     * @return 密文（加密模式）或明文（解密模式）
     * @throws Exception 加解密异常
     */
    private static byte[] sm4(byte[] input, byte[] key, int mode)
        throws Exception {
      SecretKeySpec sm4Key = new SecretKeySpec(key, ALGORITHM_NAME);
      Cipher cipher = Cipher .getInstance(ALGORITHM_ECB_PKCS5PADDING);
      cipher.init(mode, sm4Key);      
      return cipher.doFinal(input);
    }
    
    
}

