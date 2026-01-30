package com.supcon.commonResource;

import javax.net.ssl.*;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
 import java.io.IOException;
import java.net.HttpURLConnection;
 import java.net.URL;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
 
//http、https下载文件工具
public class HttpsDownloadUtils {
 
    /**
     * @param urlStr   https 远程路径
     * @throws Exception
     */
	static byte[] downloadUsingStream(String urlStr)  {

		int timeout=15*1000;
		int readTimeout=6*1000;
		
		//文件地址
		int isuffix= urlStr.lastIndexOf(".");	    	
		if(isuffix == -1) {//无文件的后缀
			return null;
		}
		String requestType="";
		int ipreffix= urlStr.indexOf(":");	    	
		if(ipreffix == -1) {//网址前缀为空
			return null;
		}else {
			requestType= urlStr.substring(0,ipreffix).toLowerCase();
			if( !requestType.equals("http") && !requestType.equals("https")) {
				return null;
			}
		}
		byte[] buffer= null;
		
		try {
			URL url = new URL(urlStr);

			if(requestType.equals("http")) {

				try {
					HttpURLConnection conn = (HttpURLConnection)url.openConnection();

					//设置超时间为15秒
					conn.setConnectTimeout(timeout);
					conn.setReadTimeout(readTimeout);
					BufferedInputStream bis = new BufferedInputStream(conn.getInputStream());

					ByteArrayOutputStream byteArrayOutputStream =new ByteArrayOutputStream();
					int len = 0;
					byte[] buf =new byte[1024];
					while((len = bis.read(buf)) != -1) {
						byteArrayOutputStream.write(buf , 0 , len);
					}
					byteArrayOutputStream.flush();
					buffer= byteArrayOutputStream.toByteArray();
					bis.close();

				} catch (IOException e) {
 					e.printStackTrace();
				}



			}else if(requestType.equals("https")) {

				SSLContext sslcontext = SSLContext.getInstance("SSL", "SunJSSE");
				sslcontext.init(null, new TrustManager[]{new X509TrustUtiil()}, new java.security.SecureRandom());
				HostnameVerifier ignoreHostnameVerifier = new HostnameVerifier() {
					@Override
					public boolean verify(String s, SSLSession sslsession) {
						return true;
					}
				};
				HttpsURLConnection.setDefaultHostnameVerifier(ignoreHostnameVerifier);
				HttpsURLConnection.setDefaultSSLSocketFactory(sslcontext.getSocketFactory());
				HttpsURLConnection urlCon = (HttpsURLConnection) url.openConnection();
				urlCon.setConnectTimeout(timeout);
				urlCon.setReadTimeout(readTimeout);
				int code = urlCon.getResponseCode();
				if (code != HttpURLConnection.HTTP_OK) {
					throw new Exception(LangHelper.getMessage("x_0178"));
				}
				// 读文件流

				BufferedInputStream bis = new BufferedInputStream(urlCon.getInputStream());

				ByteArrayOutputStream byteArrayOutputStream =new ByteArrayOutputStream();
				int len = 0;
				byte[] buf =new byte[1024];
				while((len = bis.read(buf)) != -1) {
					byteArrayOutputStream.write(buf , 0 , len);
				}
				byteArrayOutputStream.flush();
				buffer= byteArrayOutputStream.toByteArray();
				bis.close();	        
			}
			
			//test 写入文件
			/*
			 * int i = urlStr.lastIndexOf("/"); String fileName = urlStr.substring(i+1);
			 * OutputStream out =new BufferedOutputStream(new
			 * FileOutputStream("D://"+fileName,false)); out.write(buffer);
			 */   

		} catch (Exception  e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	   

		return buffer;
	}
 
    /**
     * X509Trust
     */
    static class X509TrustUtiil implements X509TrustManager {
 
        @Override
        public void checkClientTrusted(X509Certificate[] x509Certificates, String s) throws CertificateException {
 
        }
 
        @Override
        public void checkServerTrusted(X509Certificate[] x509Certificates, String s) throws CertificateException {
 
        }
 
        @Override
        public X509Certificate[] getAcceptedIssuers() {
            return null;
        }
 
    }
}