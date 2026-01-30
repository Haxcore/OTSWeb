package com.supcon.commonResource;


import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;

import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.HttpStatus;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpDelete;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.conn.ssl.TrustSelfSignedStrategy;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicHeader;
import org.apache.http.ssl.SSLContexts;
import org.apache.http.util.EntityUtils;

import javax.net.ssl.SSLContext;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URL;
import java.net.URLDecoder;
import java.util.Map;
 
  
/** 
 * Http请求工具类,发送json返回json 
 *  
 * 除了要导入json-lib-2.1.jar之外，还必须有其它几个依赖包： 
 * commons-beanutils.jar 
 * commons-httpclient.jar 
 * commons-lang.jar 
 * ezmorph.jar 
 * morph-1.0.1.jar 
 * 另外，commons-collections.jar也需要导入 
 */  
 
public class HttpRequestUtil {  
      
   
  
    /** 
     * 发送get请求 
     * @param url 路径 
     * @return 
     */  
    public static JSONObject httpGet(String url){  
          
        //get请求返回结果  
        JSONObject jsonResult = null;  
        
        if(!isUrlAccessible(url)){
        	   return jsonResult;  
        }
        
        try {  
         //   DefaultHttpClient client = new DefaultHttpClient();
        	
        	HttpClient client = HttpClientBuilder.create().build();
            //发送get请求  
            HttpGet request = new HttpGet(url);  
            HttpResponse response = client.execute(request);  
  
            /**请求发送成功，并得到响应**/  
            if (response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {  
                /**读取服务器返回过来的json字符串数据**/  
                String strResult = EntityUtils.toString(response.getEntity());  
                /**把json字符串转换成json对象**/  
                 
                Object temp =JSONObject.parse(strResult); 
             
                jsonResult = (JSONObject) JSONObject.parse(temp.toString());  
                url = URLDecoder.decode(url, "UTF-8");  
            } else {  
              //  logger.error("get"+LangHelper.getMessage("auto_673")+":" + url);  
            }  
        } catch (IOException e) {  
          //  logger.error("get"+LangHelper.getMessage("auto_673")+":" + url, e);  
        }  
        return jsonResult;  
    }  
      
    /** 
     * httpPost 
     * @param url  路径 
     * @param jsonParam 参数 
     * @return 
     */  
    public static JSONObject httpPost(String url,JSONObject jsonParam){  
        return httpPost(url, jsonParam, false);  
    }  
  
    /** 
     * post请求 
     * @param url         url地址 
     * @param jsonParam     参数 
     * @param noNeedResponse    不需要返回结果 
     * @return 
     */  
    public static JSONObject httpPost(String url,JSONObject jsonParam, boolean noNeedResponse){  
          
        //post请求返回结果  
    	HttpClient httpClient = HttpClientBuilder.create().build();
        JSONObject jsonResult = null;  
        
        if(!isUrlAccessible(url)){
        	return jsonResult;  
        }
        
        HttpPost method = new HttpPost(url);  
        try {  
            if (null != jsonParam) {  
                //解决中文乱码问题  
                StringEntity entity = new StringEntity(jsonParam.toString(), "utf-8");  
                entity.setContentEncoding("UTF-8");  
                entity.setContentType("application/json");  //json格式，form-data格式设置 "multipart/form-data"
                method.setEntity(entity);  
            }  
            HttpResponse result = httpClient.execute(method);  
            url = URLDecoder.decode(url, "UTF-8");  
            /**请求发送成功，并得到响应**/  
            if (result.getStatusLine().getStatusCode() == 200) {  
                String str = "";  
                try {  
                    /**读取服务器返回过来的json字符串数据**/  
                 //   str = EntityUtils.toString(result.getEntity());  
                    str=convertStreamToString(result.getEntity().getContent());
                    if (noNeedResponse) {  
                        return null;  
                    }  
                    Object temp =JSONObject.parse(str); 
                    
                    jsonResult = (JSONObject) JSONObject.parse(temp.toString());  
                } catch (Exception e) {  
                    //logger.error("post"+LangHelper.getMessage("auto_673")+":" + url, e);  
                }  
            }  
        } catch (IOException e) {  
            e.printStackTrace();
        }  
        return jsonResult;  
    }  
    
    public static String httpPostReturnStr(String url,JSONObject jsonParam, boolean noNeedResponse){
        //post请求返回结果  
    	HttpClient httpClient = HttpClientBuilder.create().build();
        String jsonResult = null;  
        
        if(!isUrlAccessible(url)){
        	return jsonResult;  
        }
        
        HttpPost method = new HttpPost(url);  
        try {  
            if (null != jsonParam) {  
                //解决中文乱码问题  
                StringEntity entity = new StringEntity(jsonParam.toString(), "utf-8");  
                entity.setContentEncoding("UTF-8");  
                entity.setContentType("application/json");  //json格式，form-data格式设置 "multipart/form-data"
                method.setEntity(entity);  
            }  
            HttpResponse result = httpClient.execute(method);  
            url = URLDecoder.decode(url, "UTF-8");  
            /**请求发送成功，并得到响应**/  
            if (result.getStatusLine().getStatusCode() == 200) {  
                String str = "";  
                try {  
                    /**读取服务器返回过来的json字符串数据**/  
                 //   str = EntityUtils.toString(result.getEntity());  
                    str=convertStreamToString(result.getEntity().getContent());
                    if (noNeedResponse) {  
                        return null;  
                    }  
                    jsonResult = str;  
                } catch (Exception e) {  
                    //logger.error("post"+LangHelper.getMessage("auto_673")+":" + url, e);  
                }  
            }  
        } catch (IOException e) {  
            e.printStackTrace();
        }  
        return jsonResult;  
    }  
    
    
    
    /** 
     * post请求 
     * @param url         url地址 
     * @param jsonParam     参数 
     * @param noNeedResponse    不需要返回结果 
     * @return 
     */  
    public static JSONObject httpGet(String url,JSONObject jsonParam, boolean noNeedResponse,boolean paramsInHeader){  
    	
    	JSONObject jsonResult = new JSONObject();
    	
    	if(!isUrlAccessible(url)){
    		return jsonResult;  
    	}
    	
    	try {
            // 创建HttpClient对象
            CloseableHttpClient httpClient = HttpClientBuilder.create().build();

            // 创建HttpGet对象，并设置URL
            HttpGet httpGet = new HttpGet(url);

            if (paramsInHeader && null != jsonParam) {  
                // 添加header参数
                for(String key : jsonParam.keySet()) {
                    httpGet.setHeader(key, jsonParam.getString(key));
                }
            } else {
                if (null != jsonParam) {
                    StringBuilder queryParams = new StringBuilder();
                    for (String key : jsonParam.keySet()) {
                        queryParams.append(key).append("=").append(jsonParam.getString(key)).append("&");
                    }
                    url += "?" + queryParams.toString();
                }
            }
 
            // 发送请求并获取响应
            HttpResponse response = httpClient.execute(httpGet);

            // 读取响应内容
            BufferedReader reader = new BufferedReader(new InputStreamReader(response.getEntity().getContent()));
            String line;
            StringBuilder responseBody = new StringBuilder();
            while ((line = reader.readLine()) != null) {
                responseBody.append(line);
            }
            try {
            	jsonResult =JSONObject.parseObject(responseBody.toString());
             } catch (JSONException e) {
                e.printStackTrace();
            }
            
            reader.close();
            // 关闭HttpClient
            httpClient.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
          
       
        return jsonResult;  
    }  
    
    public static JSONArray httpPostForArray(String url,JSONObject jsonParam, boolean noNeedResponse){  
        
        //post请求返回结果  
       
    	HttpClient httpClient = HttpClientBuilder.create().build();
    	JSONArray jsonResult = null;  
    	if(!isUrlAccessible(url)){
    		return jsonResult;  
    	}
    	
        HttpPost method = new HttpPost(url);  
        try {  
            if (null != jsonParam) {  
                //解决中文乱码问题  
                StringEntity entity = new StringEntity(jsonParam.toString(), "utf-8");  
                entity.setContentEncoding("UTF-8");  
                entity.setContentType("application/json");  
                method.setEntity(entity);  
            }  
            HttpResponse result = httpClient.execute(method);  
            url = URLDecoder.decode(url, "UTF-8");  
            /**请求发送成功，并得到响应**/  
            if (result.getStatusLine().getStatusCode() == 200) {  
                String str = "";  
                try {  
                    /**读取服务器返回过来的json字符串数据**/  
                    str = EntityUtils.toString(result.getEntity());  
                    if (noNeedResponse) {  
                        return null;  
                    }  
                    Object temp =JSONObject.parse(str); 
                    
                    jsonResult = (JSONArray) JSONObject.parseArray(temp.toString());  
                } catch (Exception e) {  
                    //logger.error("post"+LangHelper.getMessage("auto_673")+":" + url, e);  
                }  
            }  
        } catch (IOException e) {  
           // logger.error("post"+LangHelper.getMessage("auto_673")+":" + url, e);  
        }  
        return jsonResult;  
    }  

    //解决中文乱码问题
    public static String convertStreamToString(InputStream is) {    
        StringBuilder sb1 = new StringBuilder();    
        byte[] bytes = new byte[4096];  
        int size = 0;  
        
        try {    
         while ((size = is.read(bytes)) > 0) {  
                String str = new String(bytes, 0, size, "UTF-8");  
                sb1.append(str);  
            }  
        } catch (IOException e) {    
            e.printStackTrace();    
        } finally {    
            try {    
                is.close();    
            } catch (IOException e) {    
               e.printStackTrace();    
            }    
        }    
        return sb1.toString();    
    }
    
    /** 
     * post https请求 
     * @param url         url地址 
     * @param jsonParam     参数 
     * @param noNeedResponse    不需要返回结果 
     * @return 
     */  
    public static JSONObject httpsPost(String url,JSONObject jsonParam, boolean noNeedResponse){  
    	HttpClient httpClient = null;
    	HttpPost httpPost = null;
    	JSONObject jsonResult = null;  
    	
    	if(!isUrlAccessible(url)){
    		return jsonResult;  
    	}
    	  
    	try{
    		httpClient = new SSLClient();
    		httpPost = new HttpPost(url);
    		httpPost.addHeader("Content-Type", "application/json");
    		if (null != jsonParam) { 
    			StringEntity entity = new StringEntity(jsonParam.toString(), "utf-8");  
    			entity.setContentType("text/json");
    			entity.setContentEncoding(new BasicHeader("Content-Type", "application/json"));
    			httpPost.setEntity(entity);
    		}  

    		
    		try {  
    			/**读取服务器返回过来的json字符串数据**/  
    			HttpResponse response = httpClient.execute(httpPost);
    			String  str=convertStreamToString(response.getEntity().getContent());
    			if (noNeedResponse) {  
    				return null;  
    			}  
    			Object temp =JSONObject.parse(str); 

    			jsonResult = (JSONObject) JSONObject.parse(temp.toString());  
    		} catch (Exception e) {  
    		}  


    	}catch(Exception ex){
    		ex.printStackTrace();
    	}
    	return jsonResult;
    }
    
    public static JSONObject httpDelete(String url , JSONObject param) {  
        JSONObject jsonResult =  new JSONObject();  
        
        if(!isUrlAccessible(url)){
        	return jsonResult;  
        }
        
        try {  

        	CloseableHttpClient httpClient = HttpClients.createDefault();
        	HttpUriRequest request = new HttpDelete(url);
        	request.setHeader("Authorization",param.getString("Authorization"));

        	HttpResponse result = httpClient.execute(request);

        	/**请求发送成功，并得到响应**/  
        	if (result.getStatusLine().getStatusCode() == 200) {  
        		String str = "";  
        		try {  
        			/**读取服务器返回过来的json字符串数据**/  
        			str=convertStreamToString(result.getEntity().getContent());

        			Object temp =JSONObject.parse(str); 

        			jsonResult = (JSONObject) JSONObject.parse(temp.toString());  
        		} catch (Exception e) {  
        		}  
        	}  
        	httpClient.close();

        } catch (IOException e) {  
            e.printStackTrace();
        }  
        return jsonResult;  
    
    	
    }
    
    
    /** 
     * GET https请求 
     * @param url         url地址 
     * @param jsonParam     参数 
     * @param noNeedResponse    不需要返回结果 
     * @return 
     */  
    public static JSONObject httpsGet(String url,JSONObject jsonParam, boolean noNeedResponse,boolean paramsInHeader){ 
    	HttpClient httpClient = null;
    	HttpGet httpGet = null;
    	JSONObject result = null;
    	
    	if(!isUrlAccessible(url)){
    		return result;  
    	}

    	try {
    		SSLContext sslContext = SSLContexts.custom().loadTrustMaterial(new TrustSelfSignedStrategy()).build();
    		SSLConnectionSocketFactory csf = new SSLConnectionSocketFactory(sslContext, NoopHostnameVerifier.INSTANCE);
    		httpClient = HttpClients.custom().setSSLSocketFactory(csf).build();

    		if (paramsInHeader) {
                httpGet = new HttpGet(url);
                if (jsonParam != null && jsonParam.size() > 0) {
                    for (String key : jsonParam.keySet()) {
                        httpGet.addHeader(key, jsonParam.getString(key));
                    }
                }
            } else {
                if (jsonParam != null && jsonParam.size() > 0) {
                    StringBuilder params = new StringBuilder();
                    params.append("?");
                    for (String key : jsonParam.keySet()) {
                        params.append(key);
                        params.append("=");
                        params.append(jsonParam.getString(key));
                        params.append("&");
                    }
                    url += params.toString();
                }
                httpGet = new HttpGet(url);
            }
            httpGet.addHeader("Content-Type", "application/json; charset=UTF-8"); // 设置请求字符编码

            HttpResponse response = httpClient.execute(httpGet);
    		HttpEntity entity = response.getEntity();
            // 设置响应字符编码
            BufferedReader rd = new BufferedReader(new InputStreamReader(entity.getContent(), "UTF-8")); // 指定字符编码为UTF-8
    		StringBuilder resultStr = new StringBuilder();
    		String line;
    		while ((line = rd.readLine()) != null) {
    			resultStr.append(line);
    		}

    		if (!noNeedResponse) {
    			result = JSONObject.parseObject(resultStr.toString());
    		}
    	} catch (Exception e) {
    		e.printStackTrace();
    	} finally {
    		if (httpClient != null) {
    			httpClient.getConnectionManager().shutdown();
    		}
    	}
    	return result;
    }   
    
    
    public static boolean isUrlAccessible(String urlString) {
    	try (Socket socket = new Socket()){
    		if(StringUtils.isBlank(urlString) || !urlString.startsWith("http") && !urlString.startsWith("HTTP")){
    			return false;
    		}
    		URL url = new URL(urlString);
    		String host = url.getHost();
    		int port = url.getPort();
    		 // 如果没有指定端口，使用默认值
            if (port == -1) {
                // 根据协议决定使用哪个默认端口
                port = url.getProtocol().equals("https") ? 443 : 80;
            }
    		return isPortAccessible(host,port);
    	} catch (Exception e) {
    		return false;
    	}
    }

    public static boolean isPortAccessible(String host, int port) {
    	try (Socket socket = new Socket()){
    		socket.connect(new InetSocketAddress(host, port), 3*1000);
    		return true;
    	} catch (IOException e) {
    		return false;
    	}
    }
    
    //请求带请求头
    public static JSONObject httpPost(String url, JSONObject jsonParam, Map<String, String> headers,boolean noNeedResponse) {
        HttpClient httpClient = HttpClientBuilder.create().build();
        JSONObject jsonResult = null;

        if (!isUrlAccessible(url)) {
            return jsonResult;
        }

        HttpPost method = new HttpPost(url);
        try {
            if (jsonParam != null) {
                // 解决中文乱码问题
                StringEntity entity = new StringEntity(jsonParam.toString(), "utf-8");
                entity.setContentEncoding("UTF-8");
                entity.setContentType("application/json");
                method.setEntity(entity);
            }
         // 设置请求头
            if (headers != null) {
                for (Map.Entry<String, String> entry : headers.entrySet()) {
                    method.setHeader(entry.getKey(), entry.getValue());
                }
            }

            HttpResponse result = httpClient.execute(method);
            url = URLDecoder.decode(url, "UTF-8");

            /** 请求发送成功，并得到响应 **/
            if (result.getStatusLine().getStatusCode() == 200) {
                String str = EntityUtils.toString(result.getEntity());
                if (noNeedResponse) {
                    return null;
                }
                jsonResult = JSONObject.parseObject(str);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return jsonResult;
    }

}  
