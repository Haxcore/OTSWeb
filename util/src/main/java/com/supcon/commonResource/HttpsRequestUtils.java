package com.supcon.commonResource;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.util.Map;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.config.Registry;
import org.apache.http.config.RegistryBuilder;
import org.apache.http.conn.socket.ConnectionSocketFactory;
import org.apache.http.conn.socket.PlainConnectionSocketFactory;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;

import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;

public class HttpsRequestUtils {
	/**
	 * 绕过SSL验证
	 *
	 * @return
	 * @throws NoSuchAlgorithmException
	 * @throws KeyManagementException
	 */
	public static SSLContext createIgnoreVerifySSL() throws NoSuchAlgorithmException, KeyManagementException {
		SSLContext sslContext = SSLContext.getInstance("SSLv3");

		// 实现一个X509TrustManager接口，用于绕过验证，不用修改里面的方法
		X509TrustManager trustManager = new X509TrustManager() {
			@Override
			public void checkClientTrusted(
					java.security.cert.X509Certificate[] paramArrayOfX509Certificate,
					String paramString) throws CertificateException {
			}

			@Override
			public void checkServerTrusted(
					java.security.cert.X509Certificate[] paramArrayOfX509Certificate,
					String paramString) throws CertificateException {
			}

			@Override
			public java.security.cert.X509Certificate[] getAcceptedIssuers() {
				return null;
			}
		};

		sslContext.init(null, new TrustManager[] { trustManager }, null);
		return sslContext;
	}

	/**
	 * 绕过SSL证书，发送Get请求
	 * @param url
	 * @param params
	 * @return
	 * @throws IOException
	 * @throws KeyManagementException
	 * @throws NoSuchAlgorithmException
	 */
	public static String doIgnoreVerifySSLGet(String url, Map<String,Object> params){
		String result = null;
		try {
			//采用绕过验证的方式处理https请求
			SSLContext sslContext = createIgnoreVerifySSL();
			final SSLConnectionSocketFactory sslsf;
			//设置协议http和https对应的处理socket链接工厂的对象
			sslsf = new SSLConnectionSocketFactory(sslContext, NoopHostnameVerifier.INSTANCE);
			final Registry<ConnectionSocketFactory> registry = RegistryBuilder.<ConnectionSocketFactory>create()
					.register("http", new PlainConnectionSocketFactory())
					.register("https", sslsf)
					.build();

			final PoolingHttpClientConnectionManager cm = new PoolingHttpClientConnectionManager(registry);
			cm.setMaxTotal(100);

			//创建自定义的httpclient对象
			CloseableHttpClient httpClient = HttpClients.custom()
					.setSSLSocketFactory(sslsf)
					.setConnectionManager(cm)
					.build();

			//装填参数
			StringBuffer param = new StringBuffer();
			if (params != null && !params.isEmpty()) {
				int i = 0;
				for (String key : params.keySet()) {
					if (i == 0) {
						param.append("?");
					} else {
						param.append("&");
					}
					param.append(key).append("=").append(params.get(key));
					i++;
				}
				url += param;
			}
			//创建get方式请求对象
			HttpGet httpGet = new HttpGet(url);
			//执行请求操作，并拿到结果（同步阻塞）
			CloseableHttpResponse response = httpClient.execute(httpGet);
			if (response.getStatusLine().getStatusCode() == 200){
				//获取结果实体
				HttpEntity httpEntity = response.getEntity();
				//按指定编码转换结果实体为String类型
				result = org.apache.http.util.EntityUtils.toString(httpEntity,"UTF-8");
			}

			//释放链接
			response.close();
		}catch (KeyManagementException | NoSuchAlgorithmException | IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return result;
	}

	/**
	 * 绕过SSL证书，发送Post请求（Json形式）
	 * @param url
	 * @param param
	 * @return
	 * @throws IOException
	 * @throws KeyManagementException
	 * @throws NoSuchAlgorithmException
	 */
	public static String doIgnoreVerifySSLPost(String url, JSONObject param) {
		String result = null;
		try {
			//采用绕过验证的方式处理https请求
			SSLContext sslContext = createIgnoreVerifySSL();
			final SSLConnectionSocketFactory sslsf;

			//设置协议http和https对应的处理socket链接工厂的对象
			sslsf = new SSLConnectionSocketFactory(sslContext, NoopHostnameVerifier.INSTANCE);
			final Registry<ConnectionSocketFactory> registry = RegistryBuilder.<ConnectionSocketFactory>create()
					.register("http", new PlainConnectionSocketFactory())
					.register("https", sslsf)
					.build();

			final PoolingHttpClientConnectionManager cm = new PoolingHttpClientConnectionManager(registry);
			cm.setMaxTotal(100);

			//创建自定义的httpclient对象
			CloseableHttpClient httpClient = HttpClients.custom()
					.setSSLSocketFactory(sslsf)
					.setConnectionManager(cm)
					.build();

			//创建post方式请求对象
			HttpPost httpPost = new HttpPost(url);
			//装填参数
			StringEntity entity = new StringEntity(param.toString(),"utf-8");
			entity.setContentEncoding("UTF-8");
			entity.setContentType("application/json");
			//设置参数到请求对象中
			httpPost.setEntity(entity);

			//执行请求操作，并拿到结果（同步阻塞）
			CloseableHttpResponse response = httpClient.execute(httpPost);
			if (response.getStatusLine().getStatusCode() == 200){
				//获取结果实体
				HttpEntity httpEntity = response.getEntity();
				//按指定编码转换结果实体为String类型
				result =org.apache.http.util.EntityUtils.toString(httpEntity,"UTF-8");

			}

			//释放链接
			response.close();
		}catch (KeyManagementException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (NoSuchAlgorithmException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return result;
	}

	/**
	 * 绕过SSL证书，发送GET请求（Json形式）
	 * @param url
	 * @param param
	 * @return
	 * @throws IOException
	 * @throws KeyManagementException
	 * @throws NoSuchAlgorithmException
	 */
	public static String doIgnoreVerifySSLGET(String url, JSONObject param) {
		String result = null;
		try {
			//采用绕过验证的方式处理https请求
			SSLContext sslContext = createIgnoreVerifySSL();
			final SSLConnectionSocketFactory sslsf;

			//设置协议http和https对应的处理socket链接工厂的对象
			sslsf = new SSLConnectionSocketFactory(sslContext, NoopHostnameVerifier.INSTANCE);
			final Registry<ConnectionSocketFactory> registry = RegistryBuilder.<ConnectionSocketFactory>create()
					.register("http", new PlainConnectionSocketFactory())
					.register("https", sslsf)
					.build();

			final PoolingHttpClientConnectionManager cm = new PoolingHttpClientConnectionManager(registry);
			cm.setMaxTotal(100);

			//创建自定义的httpclient对象
			CloseableHttpClient httpClient = HttpClients.custom()
					.setSSLSocketFactory(sslsf)
					.setConnectionManager(cm)
					.build();

			//创建post方式请求对象
			HttpGet httpGet = new HttpGet(url);

            // 设置请求头
			httpGet.setHeader("Content-Type", "application/json");
            
			if (null != param) {  

				for(String key :param.keySet()) {
					httpGet.setHeader(key, param.getString(key));
				}

			}  

			//执行请求操作，并拿到结果（同步阻塞）
			CloseableHttpResponse response = httpClient.execute(httpGet);
			if (response.getStatusLine().getStatusCode() == 200){
				//获取结果实体
				HttpEntity httpEntity = response.getEntity();
				//按指定编码转换结果实体为String类型
				result =org.apache.http.util.EntityUtils.toString(httpEntity,"UTF-8");

			}

			//释放链接
			response.close();
		}catch (KeyManagementException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (NoSuchAlgorithmException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return result;
	}
	

	public static JSONObject doIgnoreVerifySSLDelete(String url , 	JSONObject param) {
		JSONObject jsonResult = new JSONObject();

		try {
			// 创建信任所有证书的 TrustManager
			TrustManager[] trustAllCerts = new TrustManager[] {
					new X509TrustManager() {

						@Override
						public void checkClientTrusted(java.security.cert.X509Certificate[] arg0, String arg1)
								throws CertificateException {
							// TODO Auto-generated method stub

						}
						@Override
						public void checkServerTrusted(java.security.cert.X509Certificate[] arg0, String arg1)
								throws CertificateException {
							// TODO Auto-generated method stub

						}
						@Override
						public java.security.cert.X509Certificate[] getAcceptedIssuers() {
							// TODO Auto-generated method stub
							return null;
						}
					}
			};

			// 创建 SSL 上下文并初始化
			SSLContext sslContext = SSLContext.getInstance("TLS");
			sslContext.init(null, trustAllCerts, new java.security.SecureRandom());

			// 应用 SSL 上下文到 HttpsURLConnection
			HttpsURLConnection.setDefaultSSLSocketFactory(sslContext.getSocketFactory());

			// 创建 URL 对象
			URL obj = new URL(url);

			// 打开连接
			HttpURLConnection conn = (HttpURLConnection) obj.openConnection();

			// 设置请求方法为 DELETE
			conn.setRequestMethod("DELETE");
			
			String authorizationToken= param.getString("Authorization");
			// 添加 Authorization 请求头
			conn.setRequestProperty("Authorization", authorizationToken);

			//	            int responseCode = conn.getResponseCode();

			BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
			String inputLine;
			StringBuilder response = new StringBuilder();

			while ((inputLine = in.readLine()) != null) {
				response.append(inputLine);
			}
			in.close();

			try {
				jsonResult =JSONObject.parseObject(response.toString());
			} catch (JSONException e) {
				e.printStackTrace();
			}
		} catch (IOException e) {
			e.printStackTrace();
		} catch (Exception ex) {
			ex.printStackTrace();
		}

		return jsonResult;
	}


}
