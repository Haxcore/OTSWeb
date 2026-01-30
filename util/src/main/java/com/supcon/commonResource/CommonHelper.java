package com.supcon.commonResource;

import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.symmetric.AES;
import cn.hutool.crypto.symmetric.DES;
import cn.hutool.crypto.symmetric.SymmetricAlgorithm;
import cn.hutool.crypto.symmetric.SymmetricCrypto;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.supcon.Mediator.IMediator;
import com.supcon.authorityObj.Entity.Authority;
import com.supcon.authorityObj.Entity.AuthorityGroup;
import com.supcon.authorityObj.Entity.AuthorityItem;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.Dao.DistributionBase;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.BizException;
import com.supcon.commonResource.Entity.CommonCode;
import com.supcon.commonResource.Entity.DataDictionaryClass;
import com.supcon.commonResource.Entity.DataDictionaryItem;
import com.supcon.commonResource.Entity.EmailEntity;
import com.supcon.commonResource.Entity.MyTransactionSynchronizationAdapter;
import com.supcon.commonResource.Entity.RequestResultMap;
import com.supcon.commonResource.Entity.SystemSetting;
import com.supcon.commonResource.Entity.enumClass.SystemCodeType_Enum;
import com.supcon.commonResource.Entity.enumClass.TrainTypePublicDesc_Enum;
import com.supcon.commonResource.JobTask.mail.SendEmailJobTask;
import com.supcon.commonResource.excel.ExportImageExcel;
import com.supcon.commonResource.util.DistributionBaseMgr;
import com.supcon.commonResource.util.RedisKeyFactory;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.commonResource.util.RedisUtilBase;
import com.supcon.commonResource.util.XmlParser;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.dom4j.Element;
import org.hibernate.Session;
import org.jsoup.Jsoup;
import org.jsoup.nodes.TextNode;
import org.quartz.CronExpression;
import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.net.InetAddress;
import java.net.URLEncoder;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.EnumMap;
import java.util.Enumeration;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class CommonHelper {

	static public boolean checkToken(RedisStringUtil redisStringUtil, HttpServletRequest request) {
		String ret = redisStringUtil.get(request.getParameter("token"));

		if (ret != null) {
			JSONObject param = JSONObject.parseObject(ret);
			GlobalInfo.updateThreadLocal(param);
			return true;
		} else {

			return false;

		}

	}

	static public JSONObject combineJson(JSONObject srcObj, JSONObject addObj) {

		if(srcObj == null) {
			return addObj;
		}else if(addObj == null) {
			return srcObj;
		}
		
		Set<String> itKeys1 = addObj.keySet();

		for (String key : itKeys1) {
			srcObj.put(key, addObj.get(key));
		}

		return srcObj;
	}

	static public String createParamStr(HttpServletRequest request) {

		String ret = "";
		for (Map.Entry<String, String[]> iter : request.getParameterMap().entrySet()) {
			if (iter.getKey().equals("token") || iter.getKey().equals("nd")) {
				continue;
			}
			if (iter.getValue() == null || iter.getValue().length == 0) {
				continue;
			}
			ret += iter.getKey();
			for (String piter : iter.getValue()) {

				ret += piter;

			}

		}
		ret += request.getServletPath();
		return ret;
	}

	static public void createResult(String key, String strError) {

		RequestResultMap.createtResult(key);

		TransactionSynchronizationManager
				.registerSynchronization(new MyTransactionSynchronizationAdapter(key, strError) {

					@Override
					public void afterCompletion(int status) {

						if (status == TransactionSynchronization.STATUS_COMMITTED) {

							RequestResultMap.updateResult(key, OperResult.CreateResult(OperResult.Success).toString());
						} else {
							RequestResultMap.updateResult(key,
									OperResult.CreateResult(OperResult.Failed, error).toString());
						}

					}
				});

	}

	public static JSONObject createAuthorityFilterByCode(String authcode, IMediator mediator, String employFieldName) {
		JSONObject ret = new JSONObject();

		Set<String> employeeIDSet = new HashSet<String>();
		Set<String> depIDSet = new HashSet<String>();
		Boolean isAll = mediator.getAuthorityRangeInfo(authcode, employeeIDSet, depIDSet);

		List<String> fitlerOrLister = new ArrayList<String>();

		if (!isAll) {

			String strFilterEmployee = CommonHelper.joinSetToString(employeeIDSet, ",");
			String strFilterDep = CommonHelper.joinSetToString(depIDSet, ",");
			if (!strFilterEmployee.isEmpty()) {
				strFilterEmployee = employFieldName + ".id in (" + strFilterEmployee + ")";

				fitlerOrLister.add(strFilterEmployee);

			}
			if (!strFilterDep.isEmpty()) {
				strFilterDep = employFieldName + ".department.id  in (" + strFilterDep + ")";
				fitlerOrLister.add(strFilterDep);
			}

			String strTemp = TableHelper.buildOrfilter(fitlerOrLister);
			if (!strTemp.isEmpty()) {
				ret.put("cmd", strTemp);
			}else {
				ret.put("cmd", "");
			}
		} else {
			ret.put(Authority.isaddmin, "true");
		}

		return ret;
	}

	public static String joinSetToString(Set<String> set, String join) {
		String strTemp = "";
		for (String iter : set) {

			if (strTemp.isEmpty()) {
				strTemp = "\'" + iter + "\'";
			} else {
				strTemp = strTemp + join + "\'" + iter + "\'";
			}
		}
		return strTemp;
	}

	public static String getParam(Map<String, String[]> param, String key) {

		if (param.containsKey(key)) {
			return param.get(key)[0];
		}
		return null;
	}

	public static List<String> splitToArry(String strMemID, String Guard) {
		List<String> oList = new ArrayList<String>();

		if (strMemID == null) {
			return oList;
		}
		int nStartIndex = 0;
		int nEndIndex = 0;

		while ((nEndIndex = strMemID.indexOf(Guard, nStartIndex)) > -1) {
			oList.add(strMemID.substring(nStartIndex, nEndIndex));
			nStartIndex = nEndIndex + 1;
		}

		if (nStartIndex < strMemID.length()) {
			oList.add(strMemID.substring(nStartIndex));
		}

		return oList;
	}

	public static Timestamp getNew() {

		return new Timestamp(System.currentTimeMillis());
	}

	public static String formatData(Date data, String strFormat) {
		if (data == null) {
			return "";
		}
		return ((new java.text.SimpleDateFormat(strFormat)).format(data));
	}

	public static String formatTimestamp(Timestamp data, String strFormat) throws ParseException {
		if (data == null) {
			return "";
		}
		if(StringUtils.isBlank(strFormat)) {
			strFormat = "yyyy-MM-dd HH:mm:ss";
		}
		
		return ((new java.text.SimpleDateFormat(strFormat)).format(getDate(data,strFormat)));
	}

	public static String formatTimestampToDate(Timestamp data, String strFormat) throws ParseException {
		if (data == null) {
			return "";
		}
		return ((new java.text.SimpleDateFormat(strFormat)).format(data));
	}

	public static Date addDayforDate(Date time, int days) throws ParseException {
		Calendar calendar = new GregorianCalendar();
		calendar.setTime(time);
		calendar.add(calendar.DATE, 1);
		return calendar.getTime();
	}

	// 获取日期
	public static Date getDate(Timestamp time) throws ParseException {
		if (time == null) {
			return null;
		}
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
		String date = format.format(time);
		return format.parse(date);
	}

	// 获取日期
	public static Date getDate(Timestamp time, String formatStr) throws ParseException {
		if (time == null) {
			return null;
		}
		SimpleDateFormat format = new SimpleDateFormat(formatStr);
		String date = format.format(time);
		return format.parse(date);
	}

	// 获取日期的字符串
	public static String getDateStrFormat(String dateString, String formatStr) throws ParseException {
		if (StringUtils.isEmpty(dateString)) {
			return null;
		}
		SimpleDateFormat originalFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        SimpleDateFormat targetFormat = new SimpleDateFormat(formatStr);
        String formattedDate = null;
		  try {
	            // 解析原始字符串为Date对象
	            Date date = originalFormat.parse(dateString);
	            // 格式化为目标格式字符串
	            formattedDate = targetFormat.format(date);
 	        } catch (ParseException e) {
	            e.printStackTrace();
	        } 
		return formattedDate;
	}
	
	public static Date Paser(String data, String strformat) throws java.text.ParseException {
		SimpleDateFormat format = new SimpleDateFormat(strformat);
		Date date = null;

		date = format.parse(data);

		return date;
	}

	public static Timestamp PaserToTimestammp(String data, String strformat) throws java.text.ParseException {
		if(StringUtils.isNotBlank(data)) {
			return new Timestamp(Paser(data, strformat).getTime());
		}
		return null;
	}

	public static Calendar PaserToCalendar(String data, String strformat) throws java.text.ParseException {

		SimpleDateFormat format = new SimpleDateFormat(strformat);
		Date date = format.parse(data);
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(date);
		return calendar;
	}

	public static void deleteFolder(File file) {
		File[] fs = file.listFiles(); // 遍历path下的文件和目录，放在File数组中
		if (fs != null) {
			for (File f : fs) { // 遍历File[]数组

				if (f.isDirectory()) {
					deleteFolder(f);
					f.delete();
				} else {
					f.delete();
				}
			}
		}
	}

	public static void getAllFile(ArrayList oList, String destDirPath, String scormType) {

		File file = new File(destDirPath); // 获取其file对象
		File[] fs = file.listFiles(); // 遍历path下的文件和目录，放在File数组中
		if (fs == null) {
			return;
		}
		for (File f : fs) { // 遍历File[]数组

			if (f.getName().equals("imsmanifest.xml")) {
				// 读取imsmanifest.xml文件获取htm页面路径
				Element rootElement = XmlParser.getRootNode(f.getAbsolutePath());

				List<Element> resElement = XmlParser.getNameElement(rootElement, "resources");

				for (Element e : resElement) {

					List<Element> reElement = XmlParser.getNameElement(e, "resource");
					for (Element ec : reElement) {

						// 获取文件相对路径名称
						if (ec.attribute("href") == null) {
							// 不是sco类型不添加到数据库
							continue;
						}
						String fileName = destDirPath + "/" + ec.attribute("href").getValue();

						oList.add(fileName);
					}
				}
			}
		}

	}

	public static void getAllFile(ArrayList oList, String destDirPath) {

		File file = new File(destDirPath); // 获取其file对象
		File[] fs = file.listFiles(); // 遍历path下的文件和目录，放在File数组中
		for (File f : fs) { // 遍历File[]数组
			if (!f.isDirectory()) // 若非目录(即文件)，则打印
			{
				String fileName = f.getPath();

				String fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());

				if (fileSuffix.equals(".html") || fileSuffix.equals(".htm")) {
					oList.add(fileName);
				}
			}
		}

	}

	public static void unZip(File srcFile, String destDirPath) throws RuntimeException {

		long start = System.currentTimeMillis();

		// 判断源文件是否存在

		if (!srcFile.exists()) {

//			throw new RuntimeException(srcFile.getPath() + "" + LangHelper.getMessage("auto_647") + "");
			return;
		}

		// 开始解压

		ZipFile zipFile = null;

		try {

			zipFile = new ZipFile(srcFile);

			Enumeration<?> entries = zipFile.entries();

			while (entries.hasMoreElements()) {

				ZipEntry entry = (ZipEntry) entries.nextElement();

				System.out.println("" + LangHelper.getMessage("auto_648") + "" + entry.getName());

				// 如果是文件夹，就创建个文件夹

				if (entry.isDirectory()) {

					String dirPath = destDirPath + "/" + entry.getName();

					File dir = new File(dirPath);

					dir.mkdirs();

				} else {

					// 如果是文件，就先创建一个文件，然后用io流把内容copy过去

					File targetFile = new File(destDirPath + "/" + entry.getName());

					// 保证这个文件的父文件夹必须要存在

					if (!targetFile.getParentFile().exists()) {

						targetFile.getParentFile().mkdirs();

					}

					targetFile.createNewFile();

					// 将压缩文件内容写入到这个文件中

					InputStream is = zipFile.getInputStream(entry);
					FileOutputStream fos = new FileOutputStream(targetFile);

					int len = 0;

					byte[] buf = new byte[1024 * 1024 * 10];

					while ((len = is.read(buf)) != -1) {

						fos.write(buf, 0, len);

					}

					// 关流顺序，先打开的后关闭

					fos.close();

					is.close();

				}

			}

			long end = System.currentTimeMillis();

			System.out.println("" + LangHelper.getMessage("auto_649") + "" + (end - start) + " ms");

		} catch (Exception e) {

			throw new BizException("-1", LangHelper.getMessage("auto_1357"));// RuntimeException("unzip error from
																				// ZipUtils", e);

		} finally {

			if (zipFile != null) {

				try {

					zipFile.close();

				} catch (IOException e) {

					e.printStackTrace();

				}

			}

		}

	}

	public static String joinJSONArray(JSONArray ary, String guid) {
		String temp = "";
		for (int i = 0; i < ary.size(); ++i) {

			if (temp.isEmpty()) {
				temp = ary.getString(i);
			} else {
				temp += ";" + ary.getString(i);
			}
		}
		return temp;
	}

	public static Set<String> copySet(Set<String> set) {
		Set<String> tempSet = new HashSet<String>();

		for (String iter : set) {
			tempSet.add(iter);
		}
		return tempSet;
	}

	/**
	 * @param 需要克隆的对象
	 * @return 克隆对象
	 * @throws Exception
	 */
	public static Object CloneObject(Object object) throws Exception {

		// 加载类
		Class c = object.getClass();
		// 获取类中的构造方法
		Constructor ct = c.getConstructor(new Class[] {});
		// 在构造方法中传值
		Object obj = ct.newInstance(new Object[] {});

		// 获取所有 属性 返回数组
		// 包括父类信息，递归赋值
		List<Field> f = new ArrayList<>();

		Class tempClass = object.getClass();

		while (tempClass != null) {

			f.addAll(Arrays.asList(tempClass.getDeclaredFields()));

			tempClass = tempClass.getSuperclass();// 赋值为父类

		}
		for (Field field : f) {

			String name = field.getName();
			// System.out.println("a"+name);
			// 截取
			String firstLetter = name.substring(0, 1).toUpperCase();

			String getMethodName = "get" + firstLetter + name.substring(1);

			String setMethodName = "set" + firstLetter + name.substring(1);

			// 获取无参构造方法
			Method getMethod = c.getMethod(getMethodName, new Class[] {});

			Method setMethod = c.getMethod(setMethodName, new Class[] { field.getType() });
			if (getMethod != null) {
				Object value = getMethod.invoke(object, new Object[] {});

				if (setMethod != null) {

					setMethod.invoke(obj, new Object[] { value });

				}

			}
		}

		return obj;
	}

	/**
	 * 将整型数字转换成时分秒的格式数据
	 *
	 * @param time int类型的数据
	 * @return HH:mm:ss
	 * @author liyiwei
	 */
	public static String msecToTime(int time) {
		String timeStr = null;
		int hour = 0;
		int minute = 0;
		int second = 0;
		if (time <= 0)
			return "00:00:00";
		else {
			second = time / 1000;
			minute = second / 60;
			if (second < 60) {
				timeStr = "00:00:" + unitFormat(second);
			} else if (minute < 60) {
				second = second % 60;
				timeStr = "00:" + unitFormat(minute) + ":" + unitFormat(second);
			} else {// 数字>=3600 000的时候
				hour = minute / 60;
				minute = minute % 60;
				second = second - hour * 3600 - minute * 60;
				timeStr = unitFormat(hour) + ":" + unitFormat(minute) + ":" + unitFormat(second);
			}
		}
		return timeStr;
	}

	public static String unitFormat(int i) {// 时分秒的格式转换
		String retStr = null;
		if (i >= 0 && i < 10)
			retStr = "0" + Integer.toString(i);
		else
			retStr = "" + i;
		return retStr;
	}

	public static void inputStreamToFile(InputStream ins, File file) {
		try {
			OutputStream os = new FileOutputStream(file);
			int bytesRead = 0;
			byte[] buffer = new byte[8192];
			while ((bytesRead = ins.read(buffer, 0, 8192)) != -1) {
				os.write(buffer, 0, bytesRead);
			}
			os.close();
			ins.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	// 将目标文件复制到指定目录下
	public static String copyFile(File source, String dest) throws IOException {
		if (source.getPath().contains(dest)) {// 目标目标和源目录是同一个，则不作复制操作
			return source.getPath();
		}

		// 创建目的地文件夹
		File destfile = new File(dest);
		if (!destfile.exists()) {
			destfile.mkdir();
		}
		// source是文件，则用字节输入输出流复制文件
		FileInputStream fis = new FileInputStream(source);
		// 创建新的文件，保存复制内容，文件名称与源文件名称一致
		File dfile = new File(dest, source.getName());
		if (!dfile.exists()) {
			dfile.createNewFile();
		}

		FileOutputStream fos = new FileOutputStream(dfile);
		// 读写数据
		// 定义数组
		byte[] b = new byte[1024];
		// 定义长度
		int len;
		// 循环读取
		while ((len = fis.read(b)) != -1) {
			// 写出数据
			fos.write(b, 0, len);
		}
		// 关闭资源
		fos.close();
		fis.close();

		source.delete();// 删除源文件

		DistributionBaseMgr.distributionBase.uploadFile(dfile.getPath());

		return dfile.getPath();
	}
	
	public static String getDictionItemNameByID(HttpServletRequest request, BaseDaoNoGenericsImp dao, String id) {
		return getDictionItemNameByID(request, dao,dao.getSession(), id);
	}

	public static String getDictionItemNameByID(HttpServletRequest request, BaseDaoNoGenericsImp dao,Session session, String id) {
		DataDictionaryItem item = dao.findById(session, id, DataDictionaryItem.class);
		if (item == null) {
			return "";
		}
		if (LangHelper.getMessage(request, item.getName()).equals(item.getName())) {
			return item.getName();
		} else {
			return LangHelper.getMessage(request, item.getName());
		}
	}
	
	public static String getDictionClassNameById(HttpServletRequest request, BaseDaoNoGenericsImp dao, String id) {
		return getDictionClassNameById(request, dao, dao.getSession(), id);
	}
	
	public static String getDictionClassNameById(HttpServletRequest request, BaseDaoNoGenericsImp dao,Session session, String id) {
		DataDictionaryClass dataDictionary = dao.findById(session, id, DataDictionaryClass.class);
		if (dataDictionary == null) {
			return "";
		}
		if (LangHelper.getMessage(request, dataDictionary.getName()).equals(dataDictionary.getName())) {
			return dataDictionary.getName();
		} else {
			return LangHelper.getMessage(request, dataDictionary.getName());
		}
	}
	
	public static String getAdaptPath(String str1) {

		if (GlobalInfo.getPublicNet()) {

			return "http://view.officeapps.live.com/op/view.aspx?src=" + str1;
		} else {

			str1 = str1.replace("\\", "/");
			return str1;
		}
	}

	// 在目标文件目录下复制该文件
	public static String copyFileInSameDir(File source) throws IOException {

		if (source == null || !source.exists()) {
			return "";
		}
		// source是文件，则用字节输入输出流复制文件
		FileInputStream fis = new FileInputStream(source);
		// 创建新的文件，保存复制内容，文件后缀与源文件后缀一致
		// 获取文件后缀
		String fileSuffix = source.getPath().substring(source.getPath().lastIndexOf("."), source.getPath().length());
		// 设置文件上传路径
		String fileName = UUID.randomUUID().toString() + fileSuffix;// 相对路径

		File dfile = new File(source.getParent(), fileName);
		if (!dfile.exists()) {
			dfile.createNewFile();
		}

		FileOutputStream fos = new FileOutputStream(dfile);
		// 读写数据
		// 定义数组
		byte[] b = new byte[1024];
		// 定义长度
		int len;
		// 循环读取
		while ((len = fis.read(b)) != -1) {
			// 写出数据
			fos.write(b, 0, len);
		}
		// 关闭资源
		fos.close();
		fis.close();

		return dfile.getPath();
	}

	// 在目标文件目录下复制该文件
	public static String copyFileInSameDir(File source ,String destFileName) throws IOException {

		if (source == null || !source.exists()) {
			return "";
		}
		// source是文件，则用字节输入输出流复制文件
		FileInputStream fis = new FileInputStream(source);
		// 创建新的文件，保存复制内容，文件后缀与源文件后缀一致
 
		File dfile = new File(source.getParent(), destFileName);
		if (!dfile.exists()) {
			dfile.createNewFile();
		}

		FileOutputStream fos = new FileOutputStream(dfile);
		// 读写数据
		// 定义数组
		byte[] b = new byte[1024];
		// 定义长度
		int len;
		// 循环读取
		while ((len = fis.read(b)) != -1) {
			// 写出数据
			fos.write(b, 0, len);
		}
		// 关闭资源
		fos.close();
		fis.close();

		return dfile.getPath();
	}
	
	// 获取map中第一个等于value的key
	public static Object getMapFirstKeyByValue(Map map, Object value) {
		Object obj = null;
		for (Object key : map.keySet()) {
			if (map.get(key) == null) {
				continue;
			}
			if (map.get(key).equals(value)) {
				obj = key;
				break;
			}
		}
		return obj;
	}

	/*
	 * 获取最近day天（包含当天）的零点零分零分时间戳* 0表示当天，6表示一周前，29表示30天前
	 */
	public static Timestamp getZeroTimeStamp(int day) {
		/*
		 * String tz ="GMT+8";//东八区 TimeZone curTimeZone = TimeZone.getTimeZone(tz);
		 */
		TimeZone curTimeZone = TimeZone.getTimeZone(TimeZone.getDefault().getID());
		Calendar ca = Calendar.getInstance(curTimeZone);
		ca.add(Calendar.DATE, -day);
		// Timestamp time=new
		// Timestamp(ca.getTime().getTime()/(1000*3600*24)*(1000*3600*24)-TimeZone.getDefault().getRawOffset());
		ca.set(Calendar.HOUR_OF_DAY, 0);
		ca.set(Calendar.MINUTE, 0);
		ca.set(Calendar.SECOND, 0);
		ca.set(Calendar.MILLISECOND, 0);
		return new Timestamp(ca.getTimeInMillis());
	}

	public static void sendMsg2Email(Set<String> goalMailAddress, String subject, String htmlText) throws Exception {
		/*
		 * Thread t = new Thread(new Runnable(){ public void run(){ for(String address :
		 * goalMailAddress){ ApplicationContext ctx = new
		 * ClassPathXmlApplicationContext("account-email.xml"); AccountEmailService
		 * accountEmailService = (AccountEmailService)
		 * ctx.getBean("accountEmailService"); try {
		 * accountEmailService.sendMail(address,subject,htmlText); } catch (Exception e)
		 * { // TODO Auto-generated catch block e.printStackTrace(); } } }}); t.start();
		 */
		ApplicationContext ctx = new ClassPathXmlApplicationContext("account-email.xml");
		EmailEntity to = (EmailEntity) ctx.getBean("emailEntity");
		to.setTitle(subject);
		to.setContent(htmlText);
		String[] toAdress = new String[goalMailAddress.size()];
		goalMailAddress.toArray(toAdress);// Set-->数组
		to.setToAdress(toAdress);
		// to.setProtocol(protocol);
		SendEmailJobTask.getInstance().addEmailEntity(to);
	}

	// 判断邮箱格式
	public static boolean isEmail(String string) {
		if (string == null) {
			return false;
		}
		// 定义要匹配的Email地址的正则表达式
		// 其中\w代表可用作标识符的字符,不包括$. \w+表示多个
		// \\.\\w表示点.后面有\w 括号{2,3}代表这个\w有2至3个
		// 牵扯到有些邮箱类似com.cn结尾 所以(\\.\\w{2,3})*后面表示可能有另一个2至3位的域名结尾
		// *表示重复0次或更多次
		String regex = "\\w+@\\w+(\\.\\w{2,3})*\\.\\w{2,3}";
		Pattern p;
		Matcher m;
		p = Pattern.compile(regex);
		m = p.matcher(string.trim());
		if (m.matches()) {
			return true;
		} else {
			return false;
		}
	}

	// 获取给定时间的前day天的零点零分零秒时间戳
	public static Timestamp getZeroTimeStamp(Timestamp otime, int day) {
		/*
		 * String tz ="GMT+8";//东八区 TimeZone curTimeZone = TimeZone.getTimeZone(tz);
		 */
		TimeZone curTimeZone = TimeZone.getTimeZone(TimeZone.getDefault().getID());
		Calendar ca = Calendar.getInstance(curTimeZone);
		ca.setTimeInMillis(otime.getTime());
		ca.add(Calendar.DATE, -day);
		// Timestamp time=new
		// Timestamp(ca.getTime().getTime()/(1000*3600*24)*(1000*3600*24)-TimeZone.getDefault().getRawOffset());
		ca.set(Calendar.HOUR_OF_DAY, 0);
		ca.set(Calendar.MINUTE, 0);
		ca.set(Calendar.SECOND, 0);
		ca.set(Calendar.MILLISECOND, 0);
		return new Timestamp(ca.getTimeInMillis());
	}

	// 获取给定时间的month个月day天的零点零分零秒时间戳
	public static Timestamp getMonthZeroTimeStamp(Timestamp otime, int month, int day) {

		TimeZone curTimeZone = TimeZone.getTimeZone(TimeZone.getDefault().getID());
		Calendar ca = Calendar.getInstance(curTimeZone);
		ca.setTimeInMillis(otime.getTime());
		ca.add(Calendar.MONTH, month);
		ca.add(Calendar.DATE, day);
		ca.set(Calendar.HOUR_OF_DAY, 0);
		ca.set(Calendar.MINUTE, 0);
		ca.set(Calendar.SECOND, 0);
		ca.set(Calendar.MILLISECOND, 0);
		return new Timestamp(ca.getTimeInMillis());
	}

	/**
	 * 判断字符串是否可以转化为JSON数组
	 * 
	 * @param content
	 * @return
	 */
	public static boolean isJsonArray(String content) {
		if (content == null || content.trim().isEmpty()) {
			return false;
		}
		try {
			JSONArray jsonStr = JSONArray.parseArray(content);
			return true;
		} catch (Exception e) {
			return false;
		}
	}
	
	/*
	 * 判断是否可以转化为JSON对象
	 * */
	public static boolean isJSONValid(String content) {
		try {
			JSONObject jsonStr = JSONObject.parseObject(content);
			return true;
		} catch (Exception ex) {
			return false;
		}
	}



	/**
	 * 导出
	 * 
	 * @param tempPath   模板路径
	 * @param list       数据列表
	 * @param customName 导出文件名称
	 * @return
	 * @throws IOException
	 */
	public static ResponseEntity<byte[]> exportFile(String tempPath, List<List<Object>> list, String customName)
			throws IOException {
		// 3:读取文件模板，并写入数据，保存到指定位置
		String exfilePath = GlobalInfo.getExportEmployeesFilePath();// 获取文件的导出目录
		// 设置文件后缀
		String exfileSuffix = ".xlsx";
		// 判断并创建保存用的文件夹
		File exfile = new File(exfilePath);
		if (!exfile.exists()) {
			exfile.mkdirs();
		}
		// 重新设置文件名为 UUID，以确保唯一
		String exfileName = UUID.randomUUID() + exfileSuffix;// 重新设置文件名

		String destPath = new File(exfilePath, exfileName).getAbsolutePath();

		ExportExcelUtil.readTempleAndSave(tempPath, list, destPath);

		// 4:读取指定位置的文件流到本地
		HttpHeaders headers = new HttpHeaders();
		File file = new File(exfilePath, exfileName);
		headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
		headers.setContentDispositionFormData("attachment",
				URLEncoder.encode(LangHelper.getMessage(customName), "utf-8"));
		ResponseEntity<byte[]> response = new ResponseEntity<byte[]>(FileUtils.readFileToByteArray(file), headers,
				HttpStatus.CREATED);

		// 5:删除文件
		try {
			File destFile = new File(exfilePath, exfileName);
			destFile.delete();
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
		return response;
	}

	public static ResponseEntity<byte[]> exportFile(String tempPath, Map<Integer, List<List<Object>>> listmap,
			String customName) throws IOException {
		// 3:读取文件模板，并写入数据，保存到指定位置
		String exfilePath = GlobalInfo.getExportEmployeesFilePath();// 获取文件的导出目录
		// 设置文件后缀
		String exfileSuffix = ".xlsx";
		// 判断并创建保存用的文件夹
		File exfile = new File(exfilePath);
		if (!exfile.exists()) {
			exfile.mkdirs();
		}
		// 重新设置文件名为 UUID，以确保唯一
		String exfileName = UUID.randomUUID() + exfileSuffix;// 重新设置文件名

		String destPath = new File(exfilePath, exfileName).getAbsolutePath();

		ExportExcelUtil.readTempleAndSave(tempPath, listmap, destPath);

		// 4:读取指定位置的文件流到本地
		HttpHeaders headers = new HttpHeaders();
		File file = new File(exfilePath, exfileName);
		headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
		headers.setContentDispositionFormData("attachment",
				URLEncoder.encode(LangHelper.getMessage(customName), "utf-8"));
		ResponseEntity<byte[]> response = new ResponseEntity<byte[]>(FileUtils.readFileToByteArray(file), headers,
				HttpStatus.CREATED);

		// 5:删除文件
		try {
			File destFile = new File(exfilePath, exfileName);
			destFile.delete();
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
		return response;
	}

	/**
	 * 导出指定开始行
	 * 
	 * @param tempPath   模板路径
	 * @param list       数据列表
	 * @param customName 导出文件名称
	 * @return
	 * @throws IOException
	 */
	public static ResponseEntity<byte[]> exportFile(String tempPath, List<List<Object>> list, String customName,
			int rowIndex) throws IOException {
		// 3:读取文件模板，并写入数据，保存到指定位置
		String exfilePath = GlobalInfo.getExportEmployeesFilePath();// 获取文件的导出目录
		// 设置文件后缀
		String exfileSuffix = ".xlsx";
		// 判断并创建保存用的文件夹
		File exfile = new File(exfilePath);
		if (!exfile.exists()) {
			exfile.mkdirs();
		}
		// 重新设置文件名为 UUID，以确保唯一
		String exfileName = UUID.randomUUID() + exfileSuffix;// 重新设置文件名

		String destPath = new File(exfilePath, exfileName).getAbsolutePath();

		ExportExcelUtil.readTempleAndSave(tempPath, list, destPath, rowIndex);

		// 4:读取指定位置的文件流到本地
		HttpHeaders headers = new HttpHeaders();
		File file = new File(exfilePath, exfileName);
		headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
		headers.setContentDispositionFormData("attachment", customName);
		ResponseEntity<byte[]> response = new ResponseEntity<byte[]>(FileUtils.readFileToByteArray(file), headers,
				HttpStatus.CREATED);

		// 5:删除文件
		try {
			File destFile = new File(exfilePath, exfileName);
			destFile.delete();
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
		return response;
	}

	/**
	 * 导出word文件
	 * 
	 * @param map             数据列表
	 * @param templateFileDes 模板文件目录
	 * @param xmlName         xml模板文件名
	 * @param docxName        docx模板文件名
	 * @param customName      前端导出文件名
	 * @param needConvertPDF  是否需要转化pdf
	 * @param pdfFilePath     pdf文件路径
	 * @param needReplaceDocx 是否替换模板docx中的document.xml
	 * 
	 * @return
	 * @throws IOException
	 */
	public static ResponseEntity<byte[]> exportFile(Map<String, Object> map, String templateFileDes, String xmlName,
			String docxName, String customName, boolean needConvertPDF, String pdfFilePath,
			DistributionBase distributionBase, boolean needReplaceDocx) throws IOException {
		return exportFilePostfix(map, templateFileDes, xmlName, docxName, customName, needConvertPDF, pdfFilePath,
				distributionBase, needReplaceDocx, ".doc",false,null);
	}
	
	/**
	 * 导出word文件
	 * 
	 * @param map             数据列表
	 * @param templateFileDes 模板文件目录
	 * @param xmlName         xml模板文件名
	 * @param docxName        docx模板文件名
	 * @param customName      前端导出文件名
	 * @param needConvertPDF  是否需要转化pdf
	 * @param pdfFilePath     pdf文件路径
	 * @param needReplaceDocx 是否替换模板docx中的document.xml
	 * 
	 * @return
	 * @throws IOException
	 */
	public static ResponseEntity<byte[]> exportFile(Map<String, Object> map, String templateFileDes, String xmlName,
			String docxName, String customName, boolean needConvertPDF, String pdfFilePath,
			DistributionBase distributionBase, boolean needReplaceDocx, boolean needFilePath, JSONObject filePathList) throws IOException {
		return exportFilePostfix(map, templateFileDes, xmlName, docxName, customName, needConvertPDF, pdfFilePath,
				distributionBase, needReplaceDocx, ".doc",needFilePath,filePathList);
	}

	/**
	 * 导出word/excel 文件
	 * 
	 * @param map             数据列表
	 * @param templateFileDes 模板文件目录
	 * @param xmlName         xml模板文件名
	 * @param docxName        docx模板文件名
	 * @param customName      前端导出文件名
	 * @param needConvertPDF  是否需要转化pdf
	 * @param pdfFilePath     pdf文件路径
	 * @param needReplaceDocx 是否替换模板docx中的document.xml
	 * @param postfix         : 后缀，.doc或.xlsx
	 * @param needFilePath  是否需要返回文件路径
	 * @param filePathList     返回文件路径

	 * @return
	 * @throws IOException
	 */
	public static ResponseEntity<byte[]> exportFilePostfix(Map<String, Object> map, String templateFileDes,
			String xmlName, String docxName, String customName, boolean needConvertPDF, String pdfFilePath,
			DistributionBase distributionBase, boolean needReplaceDocx, String postfix , boolean needFilePath, JSONObject filePathList) throws IOException {
		// 3:读取文件模板，并写入数据，保存到指定位置
		String exfilePath = GlobalInfo.getUploadPath();// GlobalInfo.getExportEmployeesFilePath();//获取文件的导出目录
		// 设置文件后缀
		String exfileSuffix = postfix;// docx转化成pdf表格显示乱序
		// 判断并创建保存用的文件夹
		File exfile = new File(exfilePath);
		if (!exfile.exists()) {
			exfile.mkdirs();
		}
		// 重新设置文件名为 UUID，以确保唯一
		String exfileName = "/TableExportTemp/" + UUID.randomUUID() + exfileSuffix;// 重新设置导出文件名
		String xmlTempName = "/TableExportTemp/" + UUID.randomUUID() + ".xml";// 设置中间的xml文件名

		if (!needReplaceDocx) {// 不替换docx文件
			xmlTempName = exfileName;
		}

		String tempPath = new File(exfilePath, xmlTempName).getAbsolutePath();
		String destPath = new File(exfilePath, exfileName).getAbsolutePath();

		ExportWordUtil.createDoc(map, templateFileDes, xmlName, docxName, tempPath, destPath, needReplaceDocx);

		if (!needConvertPDF) {

			if(!needFilePath) {

				// 4:读取指定位置的文件流到本地
				HttpHeaders headers = new HttpHeaders();
				File file = new File(exfilePath, exfileName);
				headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
				headers.setContentDispositionFormData("attachment",
						URLEncoder.encode(LangHelper.getMessage(customName), "utf-8"));
				ResponseEntity<byte[]> response = new ResponseEntity<byte[]>(FileUtils.readFileToByteArray(file), headers,
						HttpStatus.CREATED);

				// 5:删除文件
				try {
					File destFile = new File(exfilePath, exfileName);
					destFile.delete();

					File xmlTempFile = new File(exfilePath, xmlTempName);
					xmlTempFile.delete();

				} catch (Exception e) {
					e.printStackTrace();
					return null;
				}
				return response;
			}else {
				filePathList.put("path", destPath);
				return null;
			}
		} else {// 转化文件格式

			// 5:删除文件
			try {
				
				//					if (needReplaceDocx) {
				//
				//					}
				distributionBase.wordToPdf(exfileName, pdfFilePath);

				File xmlTempFile = new File(exfilePath, xmlTempName);
				if (xmlTempFile.exists()) {
					xmlTempFile.delete();
				}

				distributionBase.deleteFile(exfileName);
				
				if(needFilePath) {
					String pdfDestPath = new File(exfilePath, pdfFilePath).getAbsolutePath();
					filePathList.put("path",pdfDestPath);
				}
			 
			} catch (Exception e) {
				e.printStackTrace();
				return null;
			}
			return null;
		}
	}

	/**
	 * freemarker +poi 导出带有图片的 excel 文件
	 * 
	 * @param dataMap       数据列表
	 * @param anchorListMap 各个sheet页中的图片集合
	 * @param xmlTempDir    xml模板目录
	 * @param tempFileName  xml模板文件名
	 * @param customName    前端导出文件名
	 * @return
	 * @throws IOException
	 */
	public static ResponseEntity<byte[]> exportImageExcelFile(Map<String, Object> dataMap,
			Map<Integer, List<Map<String, String>>> anchorListMap, String xmlTempDir, String tempFileName,
			String customName) throws IOException {

		// 1:读取文件模板，并写入数据，保存到指定位置
		String exfilePath = GlobalInfo.getUploadPath();// GlobalInfo.getExportEmployeesFilePath();//获取文件的导出目录
		// 判断并创建保存用的文件夹
		File exfile = new File(exfilePath);
		if (!exfile.exists()) {
			exfile.mkdirs();
		}

		// 重新设置文件名为 UUID，以确保唯一
		String exfileName = "/TableExportTemp/" + UUID.randomUUID() + ".xlsx";// 重新设置导出文件名
		String destPath = new File(exfilePath, exfileName).getAbsolutePath();

		String xmlTempName = "export_excel_" + UUID.randomUUID();// 设置中间的xml文件名
		ExportImageExcel.export2007(dataMap, anchorListMap, xmlTempDir, tempFileName, xmlTempName, destPath);

		// 4:读取指定位置的文件流到本地
		HttpHeaders headers = new HttpHeaders();
		File file = new File(exfilePath, exfileName);
		headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
		headers.setContentDispositionFormData("attachment",
				URLEncoder.encode(LangHelper.getMessage(customName), "utf-8"));
		ResponseEntity<byte[]> response = new ResponseEntity<byte[]>(FileUtils.readFileToByteArray(file), headers,
				HttpStatus.CREATED);

		// 5:删除文件
		try {
			File destFile = new File(exfilePath, exfileName);
			if (destFile.exists()) {
				destFile.delete();
			}

		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
		return response;

	}

	public static ResponseEntity<byte[]> exportFileWithAttach(Map<String, Object> map, String templateFileDes,
			String xmlName, String docxName, String customName, boolean needConvertPDF, String pdfFilePath,
			DistributionBase distributionBase, Map<String, String> paths) throws IOException {
		// 3:读取文件模板，并写入数据，保存到指定位置
		String exfilePath = GlobalInfo.getUploadPath();// GlobalInfo.getExportEmployeesFilePath();//获取文件的导出目录
		// 设置文件后缀
		String exfileSuffix = ".doc";// docx转化成pdf表格显示乱序
		// 判断并创建保存用的文件夹
		File exfile = new File(exfilePath);
		if (!exfile.exists()) {
			exfile.mkdirs();
		}
		// 重新设置文件名为 UUID，以确保唯一
		String exfileName = "/TableExportTemp/" + UUID.randomUUID() + exfileSuffix;// 重新设置导出文件名
		String xmlTempName = "/TableExportTemp/" + UUID.randomUUID() + ".xml";// 设置中间的xml文件名
		String tempPath = new File(exfilePath, xmlTempName).getAbsolutePath();
		String destPath = new File(exfilePath, exfileName).getAbsolutePath();

		ExportWordUtil.createDoc(map, templateFileDes, xmlName, docxName, tempPath, destPath, paths);

		if (!needConvertPDF) {

			// 4:读取指定位置的文件流到本地
			HttpHeaders headers = new HttpHeaders();
			File file = new File(exfilePath, exfileName);
			headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
			headers.setContentDispositionFormData("attachment",
					URLEncoder.encode(LangHelper.getMessage(customName), "utf-8"));
			ResponseEntity<byte[]> response = new ResponseEntity<byte[]>(FileUtils.readFileToByteArray(file), headers,
					HttpStatus.CREATED);

			// 5:删除文件
			try {
				File destFile = new File(exfilePath, exfileName);
				destFile.delete();

				File xmlTempFile = new File(exfilePath, xmlTempName);
				xmlTempFile.delete();

			} catch (Exception e) {
				e.printStackTrace();
				return null;
			}
			return response;
		} else {// 转化文件格式

			// 5:删除文件
			try {
				File xmlTempFile = new File(exfilePath, xmlTempName);
				xmlTempFile.delete();

				distributionBase.wordToPdf(exfileName, pdfFilePath);

				distributionBase.deleteFile(exfileName);

			} catch (Exception e) {
				e.printStackTrace();
				return null;
			}
			return null;
		}
	}

	public String splitSuffAndPre(String name, String suff, String pre) {

		name = name.substring(0, name.lastIndexOf(suff)).substring(name.indexOf(pre) + 1);

		return name;
	}

	public String collectSuffAndPre(String name, String suff, String pre) {

		return suff + name + pre;
	}

	// 从html中提取纯文本
	public static String Html2Text(String inputString) {
		String htmlStr = inputString; // 含html标签的字符串
		String textStr = "";
		Pattern p_script;
		java.util.regex.Matcher m_script;
		Pattern p_style;
		java.util.regex.Matcher m_style;
		Pattern p_html;
		java.util.regex.Matcher m_html;
		Pattern p_bank;
		java.util.regex.Matcher m_bank;
		try {
			String regEx_script = "<[\\s]*?script[^>]*?>[\\s\\S]*?<[\\s]*?\\/[\\s]*?script[\\s]*?>"; // 定义script的正则表达式{或<script[^>]*?>[\\s\\S]*?<\\/script>
			String regEx_style = "<[\\s]*?style[^>]*?>[\\s\\S]*?<[\\s]*?\\/[\\s]*?style[\\s]*?>"; // 定义style的正则表达式{或<style[^>]*?>[\\s\\S]*?<\\/style>
			String regEx_html = "<[^>]+>"; // 定义HTML标签的正则表达式
			String regEx_bank = "\\s*|\t|\r|\n";// 去掉字符串中的空格 回车 换行符 制表符

			p_script = Pattern.compile(regEx_script, Pattern.CASE_INSENSITIVE);
			m_script = p_script.matcher(htmlStr);
			htmlStr = m_script.replaceAll(""); // 过滤script标签
			p_style = Pattern.compile(regEx_style, Pattern.CASE_INSENSITIVE);
			m_style = p_style.matcher(htmlStr);
			htmlStr = m_style.replaceAll(""); // 过滤style标签
			p_html = Pattern.compile(regEx_html, Pattern.CASE_INSENSITIVE);
			m_html = p_html.matcher(htmlStr);
			htmlStr = m_html.replaceAll(""); // 过滤html标签

			p_bank = Pattern.compile(regEx_bank, Pattern.CASE_INSENSITIVE);
			m_bank = p_bank.matcher(htmlStr);
			htmlStr = m_bank.replaceAll(""); // 过滤html标签

			textStr = htmlStr;
		} catch (Exception e) {
			System.err.println("Html2Text: " + e.getMessage());
		}
		// 剔除空格行
		textStr = textStr.replaceAll("[ ]+", "");
		textStr = textStr.replaceAll("(?m)^\\s*$(\\n|\\r\\n)", "");
		textStr = textStr.replaceAll(" ", "");
		return textStr;// 返回文本字符串
	}

	public static boolean comparamIsSameDay(Date o1, Date o2) {
		Calendar c1 = Calendar.getInstance();
		Calendar c2 = Calendar.getInstance();
		c1.setTime(o1);
		c2.setTime(o2);
		int y1 = c1.get(Calendar.YEAR);
		int y2 = c2.get(Calendar.YEAR);
		int d1 = c1.get(Calendar.DAY_OF_YEAR);
		int d2 = c2.get(Calendar.DAY_OF_YEAR);
		if (y1 == y2 && d1 == d2) {
			return true;
		}
		return false;
	}

	public static String parseDateTime(Date o1) {
		Calendar c1 = Calendar.getInstance();

		c1.setTime(o1);

		return c1.get(Calendar.YEAR) + "-" + (c1.get(Calendar.MONTH) + 1) + "-" + c1.get(Calendar.DAY_OF_MONTH);
	}

	// 获取给定网页中的所有包含answerplugin,answerlistplugin,answerCheckBoxplugin的input标签并将其中的属性转化为Jsonarray返回
	public static JSONArray getJsonArrFromHTML(String html) {
		JSONArray jsonArray = new JSONArray();
		org.jsoup.nodes.Document doc = Jsoup.parseBodyFragment(html);// 解析HTML字符串返回一个Document实现
		org.jsoup.select.Elements elements = doc.select(".answerplugin,.answerlistplugin,.answerCheckBoxplugin");// 获取填空项
																													// 列表项
																													// 复选框项

		for (org.jsoup.nodes.Element element : elements) {
			JSONObject object = new JSONObject();
			org.jsoup.nodes.Attributes attrs = element.attributes();

			for (org.jsoup.nodes.Attribute attr : attrs) {// 获取所有标签上的所有属性
				object.put(attr.getKey(), attr.getValue());
			}
			jsonArray.add(object);

		}

		return jsonArray;

	}

	// 通过给定的input标签id，重新设置其中的属性
	public static String setHTMLAttrFromJSON(String html, JSONArray array) {

		org.jsoup.nodes.Document doc = Jsoup.parseBodyFragment(html);// 解析HTML字符串返回一个Document实现

		for (int i = 0; i < array.size(); i++) {
			JSONObject object = array.getJSONObject(i);
			org.jsoup.nodes.Element element = doc.select("input#" + object.getString("preid")).first();
			String content = "";
			for (String key : object.keySet()) {
				element.attr(key, object.getString(key));
			}
		}
		return doc.body().html();

	}

	// 构造培训计划预警通知网页内容
	public static String setTrainPlanWarnHtmlContent(List<JSONObject> descArr) {
		String htmlStr = " <table style='font-size: 12px;width:100%;'><tbody><tr><td>"
				+ LangHelper.getLanguageByKey("auto_650") + "<br><br>" + LangHelper.getLanguageByKey("auto_651")
				+ "</td>"
				+ "</tr></tbody></table><br><br><div style='font-size: 12px;'></div><br><table style='font-size: 12px;border-collapse:collapse;table-layout: fixed;word-wrap:break-word;'><tbody><tr>"
				+ "<th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("auto_652")
				+ "</th><th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("2001_12") + "</th>"
				+ "<th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("2001_13")
				+ "</th><th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("auto_653") + "</th>"
				+ "<th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("auto_654")
				+ "</th><th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("auto_655") + "</th></tr>" + getTrainPlanWarnTableHtml(descArr)
				+ "</tbody></table><br><br><table style='font-size: 12px;width:100%;'><tbody><tr><td>= = = = = = = = = = = = = = = = = = = = = = = = =</td></tr>"
				+ "<tr><td>" + LangHelper.getLanguageByKey("auto_656")
				+ "</td></tr><tr><td>= = = = = = = = = = = = = = = = = = = = = = = = =</td></tr></tbody></table><div style='clear: both; display: block;'></div>";
		return htmlStr;
	}

	// 构造培训计划预警通知网页内容中的每行信息
	public static String getTrainPlanWarnTableHtml(List<JSONObject> descArr) {
		String htmlStr = "";
		for (JSONObject obj : descArr) {
			htmlStr += "<tr>" + "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ obj.getString("planName") + "&nbsp;</td>"
					+ "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ obj.getString("start") + "&nbsp;</td>"
					+ "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ obj.getString("end") + "&nbsp;</td>"
					+ "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ obj.getString("overTime") + "&nbsp;</td>"
					+ "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ obj.getString("state") + "&nbsp;</td>"
					+ "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ obj.getString("detail") + "&nbsp;</td>" + "</tr>";
		}
		return htmlStr;
	}

	// 构造工作流待办通知网页内容
	public static String setWorkFlowPendingHtmlContent(List<JSONObject> descArr) {
		String htmlStr = " <table style='font-size: 12px;width:100%;'><tbody><tr><td>"
				+ LangHelper.getLanguageByKey("auto_650") + "<br><br>" + LangHelper.getLanguageByKey("auto_657")
				+ "</td>"
				+ "</tr></tbody></table><br><br><div style='font-size: 12px;'></div><br><table style='font-size: 12px;border-collapse:collapse;table-layout: fixed;word-wrap:break-word;'><tbody><tr>"
				+ "<th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("auto_658")
				+ "</th><th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("auto_659") + "</th>"
				+ "<th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("auto_660")
				+ "</th><th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("auto_661") + "</th></tr>" + getWorkFlowPendingTableHtml(descArr)
				+ "</tbody></table><br><br><table style='font-size: 12px;width:100%;'><tbody><tr><td>= = = = = = = = = = = = = = = = = = = = = = = = =</td></tr>"
				+ "<tr><td>" + LangHelper.getLanguageByKey("auto_656")
				+ "</td></tr><tr><td>= = = = = = = = = = = = = = = = = = = = = = = = =</td></tr></tbody></table><div style='clear: both; display: block;'></div>";
		return htmlStr;
	}

	// 构造工作流待办通知网页中的每行信息
	public static String getWorkFlowPendingTableHtml(List<JSONObject> descArr) {
		String htmlStr = "";
		for (JSONObject obj : descArr) {
			htmlStr += "<tr>" + "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ obj.getString("workflowName") + "&nbsp;</td>"
					+ "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ obj.getString("tableId") + "&nbsp;</td>"
					+ "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ obj.getString("type") + "&nbsp;</td>"
					+ "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ obj.getString("achieveTime") + "&nbsp;</td>" + "</tr>";
		}
		return htmlStr;
	}

	// 构造学习待办通知网页内容（课程班级问卷考试）
	public static String setStudyItemsHtmlContent(List<JSONObject> descArr) {
		String htmlStr = " <table style='font-size: 12px;width:100%;'><tbody><tr><td>"
				+ LangHelper.getLanguageByKey("auto_650") + "<br><br>" + LangHelper.getLanguageByKey("auto_662")
				+ "</td>"
				+ "</tr></tbody></table><br><br><div style='font-size: 12px;'></div><br><table style='font-size: 12px;border-collapse:collapse;table-layout: fixed;word-wrap:break-word;'><tbody><tr>"
				+ "<th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("auto_660")
				+ "</th><th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("4000_42") + "</th>"
				+ "<th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("4000_05")
				+ "</th><th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("0000_starttime") + "</th>"
				+ "<th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("0000_endtime")
				+ "</th><th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("auto_663") + "</th>"
				+ "<th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("auto_664")
				+ "</th><th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("4000_44") + "</th></tr>" + getStudyItemsTableHtml(descArr)
				+ "</tbody></table><br><br><table style='font-size: 12px;width:100%;'><tbody><tr><td>= = = = = = = = = = = = = = = = = = = = = = = = =</td></tr>"
				+ "<tr><td>" + LangHelper.getLanguageByKey("auto_665")
				+ "</td></tr><tr><td>= = = = = = = = = = = = = = = = = = = = = = = = =</td></tr></tbody></table><div style='clear: both; display: block;'></div>";
		return htmlStr;
	}
	
	//构造到期通知网页内容（课程班级问卷考试）
	public static String setExpireStudyItemsHtmlContent(List<JSONObject> descArr) {
		String htmlStr = " <table style='font-size: 12px;width:100%;'><tbody><tr><td>"
				+ LangHelper.getLanguageByKey("auto_650") + "<br><br>" + LangHelper.getLanguageByKey("z_0411")
				+ "</td>"
				+ "</tr></tbody></table><br><br><div style='font-size: 12px;'></div><br><table style='font-size: 12px;border-collapse:collapse;table-layout: fixed;word-wrap:break-word;'><tbody><tr>"
				+ "<th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("auto_660")
				+ "</th><th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("4000_42") + "</th>"
				+ "<th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("4000_05")
				+ "</th><th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("0000_starttime") + "</th>"
				+ "<th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("0000_endtime")
				+ "</th><th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("auto_663") + "</th>"
				+ "<th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("4000_44") + "</th></tr>" + getExpireStudyItemsTableHtml(descArr)
				+ "</tbody></table><br><br><table style='font-size: 12px;width:100%;'><tbody><tr><td>= = = = = = = = = = = = = = = = = = = = = = = = =</td></tr>"
				+ "<tr><td>" + LangHelper.getLanguageByKey("auto_665")
				+ "</td></tr><tr><td>= = = = = = = = = = = = = = = = = = = = = = = = =</td></tr></tbody></table><div style='clear: both; display: block;'></div>";
		return htmlStr;
	}

	// 构造学习待办通知网页中的每行信息（课程班级问卷考试）
	public static String getStudyItemsTableHtml(List<JSONObject> descArr) {
		String htmlStr = "";
		for (JSONObject obj : descArr) {
			htmlStr += "<tr>" + "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ obj.getString("type") + "&nbsp;</td>"
					+ "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ obj.getString("name") + "&nbsp;</td>"
					+ "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ obj.getString("createTime") + "&nbsp;</td>"
					+ "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ obj.getString("startTime") + "&nbsp;</td>"
					+ "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ obj.getString("endTime") + "&nbsp;</td>"
					+ "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ obj.getString("targetType") + "&nbsp;</td>"
					+ "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ obj.getString("preDays") + "&nbsp;</td>"
					+ "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ obj.getString("remark") + "&nbsp;</td>" + "</tr>";
		}
		return htmlStr;
	}
	
	// 构造到期通知网页中的每行信息（课程班级问卷考试）
	public static String getExpireStudyItemsTableHtml(List<JSONObject> descArr) {
		String htmlStr = "";
		for (JSONObject obj : descArr) {
			htmlStr += "<tr>" + "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ obj.getString("type") + "&nbsp;</td>"
					+ "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ obj.getString("name") + "&nbsp;</td>"
					+ "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ obj.getString("createTime") + "&nbsp;</td>"
					+ "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ obj.getString("startTime") + "&nbsp;</td>"
					+ "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ obj.getString("endTime") + "&nbsp;</td>"
					+ "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ obj.getString("targetType") + "&nbsp;</td>"
					+ "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ obj.getString("remark") + "&nbsp;</td>" + "</tr>";
		}
		return htmlStr;
	}

	// 判断当前request的语言类型，返回空表示中文文件的后缀，返回_en代表中文中文的路径
	public static String getModuleFileLanguageType(HttpServletRequest request) {
		//		return request.getLocale().equals(Locale.CHINA) ? "" : "_en";

		String still=GlobalInfo.getLocal();
		if(StringUtils.isNotBlank(still) && !still.equals("null")){
			still =  still.equals("CN") ||  still.equals("zh")  ? "zh": "en";
		}else {
			String languageType=GlobalInfo.getLanguageType();
			still = "zh";
			if(StringUtils.isNotBlank(languageType) ) {
				if(languageType.equalsIgnoreCase("CN")) {
					still = "zh";
				}else {
					still = "en";
				}
			}			
		}	 
		return  still.equals("zh") ? "" : "_en";		
	}

	// 培训计划培训类型对应的语言（0:线上培训，1：线下培训，2：线上线下培训，导出时使用)
	public static String getTrainPlanTypeLang(String traintype) {
		if (traintype == null || traintype.isEmpty()) {
			return "";
		}
		if (traintype.equals("0")) {
			return LangHelper.getMessage("auto_1928");
		} else if (traintype.equals("1")) {
			return LangHelper.getMessage("auto_1929");
		} else if (traintype.equals("2")) {
			return LangHelper.getMessage("auto_1930");
		}
		return "";
	}

	// 培训计划培训类型对应的内外训语言（0:内训，1：外训，导出时使用)
	public static String getTrainPlanInterOrExterLang(String interOrExter) {
		if (interOrExter == null || interOrExter.isEmpty()) {
			return "";
		}
		if (interOrExter.equals("0")) {
			return LangHelper.getMessage("auto_1931");
		} else if (interOrExter.equals("1")) {
			return LangHelper.getMessage("auto_1932");
		}
		return "";
	}

	// 培训计划计划类型对应的语言（0:年度，1：季度，2：月度)
	public static String getTrainPlanClassificationLang(String classif) {
		if (classif == null || classif.isEmpty()) {
			return "";
		}
		if (classif.equals("0")) {
			return LangHelper.getMessage("z_0106");
		} else if (classif.equals("1")) {
			return LangHelper.getMessage("z_0107");
		} else if (classif.equals("2")) {
			return LangHelper.getMessage("z_0108");
		}
		return "";
	}

	// 培训计划培训类型序列（0:线上培训，1：线下培训，2：线上线下培训）,导入时使用
	public static String getTrainPlanTypeIndex(String index) {
		if (index == null || index.isEmpty()) {
			return "";
		}
		if (index.equals(LangHelper.getMessage("auto_1928"))) {
			return "0";
		} else if (index.equals(LangHelper.getMessage("auto_1929"))) {
			return "1";
		} else if (index.equals(LangHelper.getMessage("auto_1930"))) {
			return "2";
		}
		return "";
	}

	// 培训计划培训内外训类型序列（0:内训，1：外训）,导入时使用
	public static String getTrainPlanInterOrExterIndex(String index) {
		if (index == null || index.isEmpty()) {
			return "";
		}
		if (index.equals(LangHelper.getMessage("auto_1931"))) {
			return "0";
		} else if (index.equals(LangHelper.getMessage("auto_1932"))) {
			return "1";
		}
		return "";
	}

	// 培训计划培训计划类型（0:年度，1：季度，2：月度）,导入时使用
	public static String getTrainPlanClassificationIndex(String index) {
		if (index == null || index.isEmpty()) {
			return "";
		}
		if (index.equals(LangHelper.getMessage("z_0106"))) {
			return "0";
		} else if (index.equals(LangHelper.getMessage("z_0107"))) {
			return "1";
		} else if (index.equals(LangHelper.getMessage("z_0108"))) {
			return "2";
		}
		return "";
	}

	public static ReentrantLock lock = new ReentrantLock();

	public static String[] illegalArray = new String[] { ">", ">=", "=", "!=", "<", "<=", "(", ")", "&&", "||", "+",
			"-", "*", "/", "#like" };

	// 判断给定参数是否包含非法字符
	public static boolean containllegalCharacters(String target) {
		boolean exist = false;
		for (String el : illegalArray) {
			if (target.contains(el)) {
				exist = true;
				break;
			}
		}
		return exist;
	}

	// 四舍五入保留double，精度scale
	public static String roundNoOf(Double str, int scale) {
		// 输入精度小于0则抛出异常
		if (scale < 0) {
			throw new IllegalArgumentException("The scale must be a positive integer or zero");
		}

		BigDecimal number = new BigDecimal(str);
		BigDecimal result = number.setScale(scale, RoundingMode.HALF_UP);

		return String.valueOf(result);

	}

//	private static Set<String> showMenuIDSet = new HashSet<String>();// 记录显示的菜单项
//	private static int memuStatus = 0;// 0:大金；1:建德

	/**
	 * 获取配置文件中配置显示的菜单配置项
	 */
	public static void initShowMenuCodes() {
		/*ResourceBundle bundle = ResourceBundle.getBundle("dictionnary");// 配置文件名
 
		memuStatus = bundle.containsKey("menuStatus")  && bundle.getString("menuStatus").equals("JD") ? 1 : 0;// DJ:大金、JD:建德
		if(memuStatus == 1 &&  bundle.containsKey("menuIDs") ) {
			String menuIDs =bundle.getString("menuIDs");
			String[] menuIDsArray = menuIDs.split(";");
			for (String menuid : menuIDsArray) {
				if (menuid != null && !menuid.trim().equals("")) {
					showMenuIDSet.add(menuid);
				}
			}
		}*/
	}

	/***
	 * 判断隐藏项是否包含制定的id
	 * 
	 * @return
	 */
	public static boolean containShowMenuCode(String paramID) {

		switch (GlobalInfo.getMenuStatus()) {
		case 0: {// 大金
			return true;// 大金菜单全显示
		}
		case 1: {// 建德
			return GlobalInfo.getMenuIDs().contains(paramID);// 建德菜单显示部分
		}
		default: {// 默认全部
			return true;
		}
		}
	}
	
	/***
	 * 判断是否包含默认显示页制定的id
	 * 
	 * @return
	 */
	public static boolean containDefaultShowMenuCode(String paramID) {

		return GlobalInfo.getDefaultMenuIDs().contains(paramID);// 建德菜单显示部分
	}
	
	// 格式化秒为**天**:**:**.**格式
	public static String formatSeconds(Object seconds) {
		
		if(seconds == null){
			return "";
		}
		int totalSeconds =0;

		if (seconds instanceof Long) {
			totalSeconds = ((Long) seconds).intValue();
		} else if (seconds instanceof Integer) {
			totalSeconds = (Integer) seconds;
		} else  if (seconds instanceof Double){
			totalSeconds = (Integer) seconds;
 		}else  if (seconds instanceof String && ((String) seconds).matches("^\\+?\\d+(\\.\\d+)?$") ){
 			try {
				totalSeconds= (int)Math.round(Double.parseDouble((String)seconds));
			}catch(Exception e) {
				e.printStackTrace();
				totalSeconds = 0;
			}
			
 		}

		int days = totalSeconds / (24 * 60 * 60);
		int hours = (totalSeconds % (24 * 60 * 60)) / (60 * 60);
		int minutes = (totalSeconds % (60 * 60)) / 60;
		int remainingSeconds = totalSeconds % 60;

		StringBuilder formattedTime = new StringBuilder();

		if (days > 0) {
			formattedTime.append(days).append(LangHelper.getMessage("auto_2706"));
		}

		if (hours < 10) {
			formattedTime.append("0");
		}
		formattedTime.append(hours).append(":");

		if (minutes < 10) {
			formattedTime.append("0");
		}
		formattedTime.append(minutes).append(":");

		if (remainingSeconds < 10) {
			formattedTime.append("0");
		}
		formattedTime.append(remainingSeconds).append("");

		return formattedTime.toString();
	}
	
	 

	public static boolean lockLogin(RedisStringUtil redisStringUtil, JSONObject jsonObject, String requestAddr) {

		if (GlobalInfo.getLoginmodel().equals("2")) {
			//登陆成功则删除用户心跳时间，防止登陆成功后,又被退出
			String strUserHeartTime = RedisKeyFactory.createKey(RedisKeyFactory.ORGANIZE, "login",GlobalInfo.getUserInfo()+"_heartTime" );
		    redisStringUtil.delete(strUserHeartTime);
			return true;
		}
		String strAddresskey = RedisKeyFactory.createKey(RedisKeyFactory.ORGANIZE, "login", requestAddr);

		String strUserkey = RedisKeyFactory.createKey(RedisKeyFactory.ORGANIZE, "login", GlobalInfo.getUserInfo());

		if (redisStringUtil.get(strAddresskey) != null && redisStringUtil.get(strUserkey) != null) {

		} else {

			if (redisStringUtil.get(
					RedisKeyFactory.createKey(RedisKeyFactory.ORGANIZE, "login", GlobalInfo.getUserInfo())) != null) {
				jsonObject.put("error", "false");
				jsonObject.put("msg", LangHelper.getMessage("x_0175"));
				return false;
			}

			if (redisStringUtil
					.get(RedisKeyFactory.createKey(RedisKeyFactory.ORGANIZE, "login", requestAddr)) != null) {
				jsonObject.put("error", "false");
				jsonObject.put("msg", LangHelper.getMessage("x_0176"));
				return false;
			}
		}
		
		//登陆成功则删除用户心跳时间，防止登陆成功后,又被退出
		String strUserHeartTime = RedisKeyFactory.createKey(RedisKeyFactory.ORGANIZE, "login",GlobalInfo.getUserInfo()+"_heartTime" );
	    redisStringUtil.delete(strUserHeartTime);
	    
		updataLockLogin(redisStringUtil, requestAddr);
		
	
	     
		return true;
	}

	public static String getIpAddr(HttpServletRequest request) {
		String ipAddress = null;
		try {
			ipAddress = request.getHeader("x-forwarded-for");
			if (ipAddress == null || ipAddress.length() == 0 || "unknown".equalsIgnoreCase(ipAddress)) {
				ipAddress = request.getHeader("Proxy-Client-IP");
			}
			if (ipAddress == null || ipAddress.length() == 0 || "unknown".equalsIgnoreCase(ipAddress)) {
				ipAddress = request.getHeader("WL-Proxy-Client-IP");
			}
			if (ipAddress == null || ipAddress.length() == 0 || "unknown".equalsIgnoreCase(ipAddress)) {
				ipAddress = request.getRemoteAddr();
				if (ipAddress.equals("127.0.0.1")) { // 根据网卡取本机配置的IP
					InetAddress inet = null;
					try {
						inet = InetAddress.getLocalHost();
					} catch (UnknownHostException e) {
						e.printStackTrace();
					}
					ipAddress = inet.getHostAddress();
				}
			} // 对于通过多个代理的情况，第一个IP为客户端真实IP,多个IP按照','分割
			if (ipAddress != null && ipAddress.length() > 15) { // "***.***.***.***".length() // = 15
				if (ipAddress.indexOf(",") > 0) {
					ipAddress = ipAddress.substring(0, ipAddress.indexOf(","));
				}
			}
		} catch (Exception e) {
			ipAddress = "";
		} // ipAddress = this.getRequest().getRemoteAddr();
		return ipAddress;
	}

	public static boolean updataLockLogin(RedisStringUtil redisStringUtil, String requestAddr) {
		
		//检测心跳时间间隔是否超过间隔，如果超过这个间隔，则认为用户状态不在线，需要重新登录
		int count=1000*60*60*6;//6小时
		
		String strUserHeartTime = RedisKeyFactory.createKey(RedisKeyFactory.ORGANIZE, "login",GlobalInfo.getUserInfo()+"_heartTime" );
		//检测登录时间是否失效
		Long currentTime =CommonHelper.getNew().getTime();
		Long lastTime = redisStringUtil.get(strUserHeartTime) != null ? Long.valueOf(redisStringUtil.get(strUserHeartTime)) : currentTime;
		if ( currentTime -  lastTime > count) {
			String token=GlobalInfo.getToken();
			redisStringUtil.delete(strUserHeartTime);
			redisStringUtil.delete(token);
			return false;
		}
		redisStringUtil.set(strUserHeartTime, String.valueOf(CommonHelper.getNew().getTime()), redisStringUtil.ONEWEEK);

		String sessionManageKey = RedisKeyFactory.createKey(RedisKeyFactory.ORGANIZE, "sessionManage");
		redisStringUtil.createRefKey(sessionManageKey, strUserHeartTime);    // 保存人员id的话查询时拼接成key再去查时间

		// 随意登录
		if (GlobalInfo.getLoginmodel().equals("2")) {
			return true;
		}
		String strAddresskey = RedisKeyFactory.createKey(RedisKeyFactory.ORGANIZE, "login", requestAddr);

		String strUserkey = RedisKeyFactory.createKey(RedisKeyFactory.ORGANIZE, "login", GlobalInfo.getUserInfo());
		

		//检测用户登录多个终端
		if (redisStringUtil.get(strAddresskey) == null && redisStringUtil.get(strUserkey) != null) {
			return false;
		}
		redisStringUtil.set(strAddresskey, "1", 10 * 1000);

		// LoggerFactory.getLogger(CommonHelper.class).error("updataLockLogin" +
		// strAddresskey);
		// LoggerFactory.getLogger(CommonHelper.class).error("updataLockLogin" +
		// strUserkey);

		redisStringUtil.set(strUserkey, "1", 10 * 1000);


		return true;
	}

	public static void unlockLogin(RedisStringUtil redisStringUtil, String requestAddr) {
		{
			String strkey = RedisKeyFactory.createKey(RedisKeyFactory.ORGANIZE, "login", requestAddr);
			redisStringUtil.delete(strkey);
			// LoggerFactory.getLogger(CommonHelper.class).error("deletekey" + strkey);

		}
		{
			String strkey = RedisKeyFactory.createKey(RedisKeyFactory.ORGANIZE, "login", GlobalInfo.getUserInfo());
			redisStringUtil.delete(strkey);
			// LoggerFactory.getLogger(CommonHelper.class).error("deletekey" + strkey);
		}
	}

	public static void getDepartChangeInfo(JSONObject dyDepChange, String[] oldPath, String[] newPath) {
		boolean _1Change = false;
		boolean _2Change = false;
		boolean _3Change = false;
		boolean _4Change = false;
		boolean _5Change = false;

		int i = 1;

		for (i = 1; i < oldPath.length && i < newPath.length; ++i) {
			if (!oldPath[i].equals(newPath[i])) {

				if (i == 1) {
					_1Change = true;
					_2Change = true;
					_3Change = true;
					_4Change = true;
					_5Change = true;
				}

				if (i == 2) {
					_2Change = true;
					_3Change = true;
					_4Change = true;
					_5Change = true;
				}
				if (i == 3) {
					_3Change = true;

					_4Change = true;
					_5Change = true;
				}
				if (i == 4) {
					_4Change = true;
					_5Change = true;
				}
				if (i == 5) {
					_5Change = true;
				}
			}
		}

		if (newPath.length != oldPath.length) {
			if (i == 2) {
				_2Change = true;
				_3Change = true;
				_4Change = true;
				_5Change = true;
			}
			if (i == 3) {
				_3Change = true;

				_4Change = true;
				_5Change = true;
			}
			if (i == 4) {
				_4Change = true;
				_5Change = true;
			}
			if (i == 5) {
				_5Change = true;
			}
		}

		dyDepChange.put("_2Change", _2Change);
		dyDepChange.put("_3Change", _3Change);
		dyDepChange.put("_4Change", _4Change);
		dyDepChange.put("_5Change", _5Change);
	}

	// 获取数组中出去首字母外最大的数字
	public static int getMaxNumFromList(List<String> list) {
		int maxNumber = 0;
		if (list == null) {
			return 0;
		}
		for (String item : list) {
			if (item == null) {
				continue;
			}

			String sub = item.substring(1);// 除去首字母后的字符串
			if (sub.matches("^\\+?[1-9][0-9]*$")) {// 判断是否为数字
				int codeNun = Integer.parseInt(sub);
				maxNumber = maxNumber < codeNun ? codeNun : maxNumber;
			}

		}
		return maxNumber;
	}

	// 替换JSONObject中的所有key对应的value值
	public static void viewJSONObject(JSONObject obj, String targetKey, String targetValue) {
		for (Object key : obj.keySet()) {
			Object value = obj.get(key);
			String keyStr = (String) key;
			if (keyStr.equals(targetKey)) {
				obj.put(keyStr, targetValue);
			}
			if (value instanceof JSONObject) {
				viewJSONObject((JSONObject) value, targetKey, targetValue);
			} else if (value instanceof JSONArray) {
				for (Object arr : (JSONArray) value) {
					if (arr instanceof JSONObject) {
						viewJSONObject((JSONObject) arr, targetKey, targetValue);
					}
				}
			}
		}
	}

	/**
	 * 校验指定的时间是否满足cron表达式的时间规则
	 * 
	 * @param express
	 * @param time
	 * @return
	 */
	public static boolean filterWithCronTime(String express, Timestamp time) {

		try {

			if (express == null || express.isEmpty()) {
				return false;
			}

			boolean isValid = CronExpression.isValidExpression(express);

			if (!isValid) {
				return false;
			}

			CronExpression expression = new CronExpression(express);

			SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			boolean isSaf = expression.isSatisfiedBy(format.parse(format.format(time)));
			return isSaf;

		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			return false;
		}

	}
	
	/**
	 * 校验当前的时间是否满足cron表达式的时间规则
	 * 
	 * @param express
	 * @param time
	 * @return
	 */
	public static boolean filterWithCronTime(String express) {
		 return filterWithCronTime(express , new Timestamp(System.currentTimeMillis()));
	}
	
	

	/**
	 * 二维码生成
	 * 
	 * @param content
	 * @param path
	 * @return
	 */
	public static boolean orCode(String content, String path, String logoFilePath, DistributionBase distribute) {
		/*
		 * 图片的宽度和高度
		 */
		int width = 300;
		int height = 300;
		// 图片的格式
		String format = "png";

		// 定义二维码的参数
		HashMap<EncodeHintType, Object> hints = new HashMap<EncodeHintType, Object>();
		// 定义字符集编码格式
		hints.put(EncodeHintType.CHARACTER_SET, "utf-8");
		// 纠错的等级 L > M > Q > H 纠错的能力越高可存储的越少，一般使用M
		hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
		// 设置图片边距
		hints.put(EncodeHintType.MARGIN, 2);

		try {
			// 最终生成 参数列表 （1.内容 2.格式 3.宽度 4.高度 5.二维码参数）
			BitMatrix bitMatrix = new MultiFormatWriter().encode(content, BarcodeFormat.QR_CODE, width, height, hints);
			// 写入到本地
			// Path file = new File(path).toPath();
			// MatrixToImageWriter.writeToPath(bitMatrix, format, file);

			BufferedImage image = toBufferedImage(bitMatrix);

			if (StringUtils.isNotBlank(logoFilePath)) {
				// 设置logo图标
				LogoConfig logoConfig = new LogoConfig();
				image = logoConfig.LogoMatrix(image, new File(logoFilePath));
			}
			ByteArrayOutputStream os = new ByteArrayOutputStream();
			ImageIO.write(image, format, os);

			if (os != null) {
				os.close();

				byte[] imageStream = os.toByteArray();
				distribute.upload(imageStream, path, format);
			}

			return true;
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}

	}

	public static BufferedImage toBufferedImage(BitMatrix matrix) {
		int width = matrix.getWidth();
		int height = matrix.getHeight();
		BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
		final int BLACK = 0xFF000000;// 用于设置图案的颜色
		final int WHITE = 0xFFFFFFFF; // 用于背景色
		for (int x = 0; x < width; x++) {
			for (int y = 0; y < height; y++) {
				image.setRGB(x, y, (matrix.get(x, y) ? BLACK : WHITE));
//	              image.setRGB(x, y,  (matrix.get(x, y) ? Color.YELLOW.getRGB() : Color.CYAN.getRGB()));  
			}
		}
		return image;
	}
	
	// 构造安全资质审核结果通知网页内容
	public static String setSafetyQualityReviewHtmlContent(boolean compliant, JSONObject reviewResult) {
		String htmlStr = LangHelper.getMessage("x_0051") + "<br>" + 
				LangHelper.getMessage("x_0024") + "：" + (compliant ? LangHelper.getMessage("x_0048") : LangHelper.getMessage("x_0049")) + "<br>";
		if (!compliant) {    // 未达标
			htmlStr += LangHelper.getMessage("z_0570") + "：" + reviewResult.getString("reviewer") + "<br>" + 		
					LangHelper.getMessage("z_0571") + "：" + reviewResult.getString("reviewTime") + "<br>" + 
					LangHelper.getMessage("x_0026") + "：" + reviewResult.getString("planCompliantTime") + "<br>" + 
					LangHelper.getMessage("x_0025") + "：" + reviewResult.getString("improveMethod") + "<br>";
		}
		
		return htmlStr;
	}
	
	// 构造职业资格证书到期通知网页内容
	public static String setProCefEmailHtmlContent(JSONArray jsonArray) {
		String htmlStr = "<table style='font-size: 12px;width:100%;'><tbody><tr><td>"
				+ LangHelper.getLanguageByKey("auto_650") + "<br><br>" + LangHelper.getLanguageByKey("x_0052") + "</td>"
				+ "</tr></tbody></table><br><br><div style='font-size: 12px;'></div><br><table style='font-size: 12px;border-collapse:collapse;table-layout: fixed;word-wrap:break-word;'><tbody><tr>"
				+ "<th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("4000_16") + "</th>"
				+ "<th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("auto_1667") + "</th>"
				+ "<th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("z_0058") + "</th>"
				+ "<th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("x_0053") + "</th>"
				+ "<th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("x_0054") + "</th>"
				+ "<th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("x_0055") + "</th>" 
				+ "<th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("x_0056") + "</th>" 
				+ "<th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("x_0057") + "</th>" 
				+ "<th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("x_0058") + "</th>" 
				+ "</tr>" + getProCefEmailHtml(jsonArray)
				+ "</tbody></table><br><br><table style='font-size: 12px;width:100%;'><tbody><tr><td>= = = = = = = = = = = = = = = = = = = = = = = = =</td></tr>"
				+ "<tr><td>" + LangHelper.getLanguageByKey("auto_665")
				+ "</td></tr><tr><td>= = = = = = = = = = = = = = = = = = = = = = = = =</td></tr>"
				+ "</tbody></table><div style='clear: both; display: block;'></div>";
		return htmlStr;
	}
	
	// 构造职业资格证书到期通知网页中的每行信息
	public static String getProCefEmailHtml(JSONArray jsonArray) {
		String htmlStr = "";
		for (int i = 0; i < jsonArray.size(); i++) {
			JSONObject jsonObject = jsonArray.getJSONObject(i);
			htmlStr += "<tr>" + "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ jsonObject.getString("name") + "&nbsp;</td>"
					+ "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ jsonObject.getString("category") + "&nbsp;</td>"
					+ "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ jsonObject.getString("grade") + "&nbsp;</td>"
					+ "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ jsonObject.getString("highestLevel") + "&nbsp;</td>"
					+ "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ jsonObject.getString("certificateName") + "&nbsp;</td>"
					+ "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ jsonObject.getString("issuanceDate") + "&nbsp;</td>"
					+ "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ jsonObject.getString("issuanceUnit") + "&nbsp;</td>"
					+ "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ jsonObject.getString("certificateNumber") + "&nbsp;</td>"
					+ "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ jsonObject.getString("expirationDate") + "&nbsp;</td>" + "</tr>";
		}
		
		return htmlStr;
	}

	// 构造培训实施计划通知网页内容
	public static String setImplementPlanItemsHtmlContent(List<JSONObject> descArr) {
		String htmlStr = " <table style='font-size: 12px;width:100%;'><tbody><tr><td>"
				+ LangHelper.getLanguageByKey("auto_650") + "<br><br>" + LangHelper.getLanguageByKey("z_0178") + "</td>"
				+ "</tr></tbody></table><br><br><div style='font-size: 12px;'></div><br><table style='font-size: 12px;border-collapse:collapse;table-layout: fixed;word-wrap:break-word;'><tbody><tr>"
				+ "<th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("auto_1520") + "</th>"
				+ "<th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("z_0119") + "</th>"
				+ "<th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("z_0118") + "</th>"
				+ "<th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("z_0120") + "</th>"
				+ "<th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("4000_28") + "</th>"
				+ "<th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("4000_44") + "</th>" + "</tr>" + getImplementPlanHtml(descArr)
				+ "</tbody></table><br><br><table style='font-size: 12px;width:100%;'><tbody><tr><td>= = = = = = = = = = = = = = = = = = = = = = = = =</td></tr>"
				+ "<tr><td>" + LangHelper.getLanguageByKey("auto_665")
				+ "</td></tr><tr><td>= = = = = = = = = = = = = = = = = = = = = = = = =</td></tr>"
				+ "</tbody></table><div style='clear: both; display: block;'></div>";
		return htmlStr;
	}

	// 构造培训实施计划通知网页中的每行信息
	public static String getImplementPlanHtml(List<JSONObject> descArr) {
		String htmlStr = "";
		for (JSONObject obj : descArr) {
			htmlStr += "<tr>" + "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ obj.getString("tableCode") + "&nbsp;</td>"
					+ "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ obj.getString("project") + "&nbsp;</td>"
					+ "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ obj.getString("plan") + "&nbsp;</td>"
					+ "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ obj.getString("item") + "&nbsp;</td>"
					+ "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ obj.getString("state") + "&nbsp;</td>"
					+ "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
					+ obj.getString("remark") + "&nbsp;</td>" + "</tr>";
		}
		return htmlStr;
	}

	/**
	 * * 获得图片的Base64编码
	 * 
	 * @param imgFile
	 * @return *
	 */
	public static String getImageBase64Str(String imgFile) {
		InputStream in = null;
		byte[] data = null;
		String encode = null; // 返回Base64编码过的字节数组字符串
		// 对字节数组Base64编码

		try {
			// 读取图片字节数组
			if (!new File(imgFile).exists()) {
				return "";
			}
			in = new FileInputStream(imgFile);
			data = new byte[in.available()];
			in.read(data);
			encode = Base64.encodeBase64String(data);
		} catch (IOException e) {
			e.printStackTrace();
		} finally {
			try {
				if (in != null) {
					in.close();
				}
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		return encode;
	}

	public static String getTemplateDir(String strFileName) {
		return getTemplateDirType(strFileName, "word");
	}

	public static String getTemplateDirType(String strFileName, String dir) {
		String catalinaPath = System.getProperty("catalina.home");
		List<String> list = new ArrayList<String>();
		if (catalinaPath != null) {
			list.add(catalinaPath + "/conf/template/trainWeb/template/" + dir);
		}

		list.add(CommonHelper.getTomcatTemplateRealPath("/trainWeb/template/" + dir));

		list.add(GlobalInfo.getRequest().getServletContext().getRealPath("/trainWeb/template/" + dir));

		for (String iter : list) {
			File file = new File(iter + "//" + strFileName);
			if (file.exists()) {
				return iter;
			}
		}
		return null;
	}

	// 获取服务器中文件的绝对路径
	public static String getTomcatTemplateRealPath(String childDir) {
		// 获取tomcat的安装目录
		String catalinaPath = System.getProperty("catalina.home");
		if (catalinaPath == null || catalinaPath.isEmpty()) {// 获取不到值，设置默认路径
			catalinaPath = "D:\\OTSWeb\\apache-tomcat-9.0.12";
		}
		return catalinaPath + "/conf/template" + childDir;

	}

	/**
	 * 获取真实IP
	 * 
	 * @param request 请求体
	 * @return 真实IP
	 */
	public static String getRealIp(HttpServletRequest request) {
		// 这个一般是Nginx反向代理设置的参数		
		// 获取请求主机IP地址,如果通过代理进来，则透过防火墙获取真实IP地址
        String headerName = "x-forwarded-for";
        String ip = request.getHeader(headerName);
        if (null != ip && ip.length() != 0 && !"unknown".equalsIgnoreCase(ip)) {
            // 多次反向代理后会有多个IP值，第一个IP才是真实IP,它们按照英文逗号','分割
            if (ip.indexOf(",") != -1) {
                ip = ip.split(",")[0];
            }
        }
        if (checkIp(ip)) {
            headerName = "Proxy-Client-IP";
            ip = request.getHeader(headerName);
        }
        if (checkIp(ip)) {
            headerName = "WL-Proxy-Client-IP";
            ip = request.getHeader(headerName);
        }
        if (checkIp(ip)) {
            headerName = "HTTP_CLIENT_IP";
            ip = request.getHeader(headerName);
        }
        if (checkIp(ip)) {
            headerName = "HTTP_X_FORWARDED_FOR";
            ip = request.getHeader(headerName);
        }
        if (checkIp(ip)) {
            headerName = "X-Real-IP";
            ip = request.getHeader(headerName);
        }
        if (checkIp(ip)) {
            headerName = "remote addr";
            ip = request.getRemoteAddr();
            // 127.0.0.1 ipv4, 0:0:0:0:0:0:0:1 ipv6
            if ("127.0.0.1".equals(ip) || "0:0:0:0:0:0:0:1".equals(ip)) {
                //根据网卡取本机配置的IP
                InetAddress inet = null;
                try {
                    inet = InetAddress.getLocalHost();
                } catch (UnknownHostException e) {
                    e.printStackTrace();
                }
                ip = inet.getHostAddress();
            }
        }
        if(StringUtils.isBlank(ip)){
        	ip = "127.0.0.1";
        }
        return ip;
	}
	private static boolean checkIp(String ip) {
		if (null == ip || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
			return true;
		}
		return false;
	}

	/**
	 * 从给定字符串中、开始字符串、结束字符串中获取，题干的开始位置、结束位置、答案的集合 String targetStr:目标字符串 String
	 * startStr:开始字符串 String endStr:结束字符串
	 */
	public static void getTagsPositionsFromStr(List<Map<String, String>> dataArr, String targetStr, String startStr,
			String endStr) {

		String newStr = targetStr;

		int endPosition = 0;

		while (true) {// 循环替换
			StringBuffer sb = new StringBuffer(newStr);
			int start = sb.indexOf(startStr);
			int pos = start != -1 && start + startStr.length() < sb.length()
					? sb.substring(start + startStr.length()).indexOf(endStr)
					: -1;
			int end = (start == -1 || pos == -1) ? -1 : start + startStr.length() + pos;

			if (start == -1 || end == -1) {// 不包含
				break;
			}

			String answer = sb.substring(start + startStr.length(), end);// 获取列表项

			Map<String, String> currentMap = new HashMap<String, String>();
			currentMap.put("start", String.valueOf(start + endPosition));
			currentMap.put("end", String.valueOf(end + endPosition));
			currentMap.put("answer", answer);

			dataArr.add(currentMap);

			endPosition += end + endStr.length();
			newStr = sb.substring(end + endStr.length());
		}

	}

	// 获取课程评分的配置信息
	public static JSONObject getCourseFilterEvaluateCfgMap() {

		JSONObject dataMap = GlobalInfo.getCourseEvaluateConfiguration();

		if (dataMap == null) {
			String initStr = "{\"courseContent\":{\"weight\":1,\"necessity\":1,\"pertinence\":1,\"increase\":1},\"teacher\":{\"weight\":1,\"specially\":1,\"attitude\":1,\"interactive\":1,\"flexibility\":1,\"clarity\":1},\"management\":{\"weight\":1,\"rationality\":1,\"service\":1,\"complete\":1,\"facilities\":1,\"organization\":1,\"help\":1,\"strictness\":1,\"recommentdability\":1}}";
			dataMap = JSONObject.parseObject(initStr);
		}

		return dataMap;
	}
	
	// 获取班级评分的配置信息
	public static JSONObject getTrainClassFilterEvaluateCfgMap() {
		JSONObject dataMap = GlobalInfo.getTrainClassEvaluateConfiguration();

		if (dataMap == null) {
			String initStr = "{\"classContent\":{\"weight\":1,\"necessity\":1,\"pertinence\":1,\"increase\":1},\"management\":{\"weight\":1,\"rationality\":1,\"service\":1,\"complete\":1,\"facilities\":1,\"organization\":1,\"help\":1,\"strictness\":1,\"recommentdability\":1}}";
			dataMap = JSONObject.parseObject(initStr);
		}

		return dataMap;
	}

	public static Timestamp getMonthBegin() {

		Calendar carMon = Calendar.getInstance();
		carMon.set(Calendar.DAY_OF_MONTH, 1);
		carMon.set(Calendar.HOUR_OF_DAY, 0);
		carMon.set(Calendar.MINUTE, 0);
		carMon.set(Calendar.SECOND, 0);
		Timestamp mtime = new Timestamp(carMon.getTimeInMillis());
		return mtime;
	}

	public static Timestamp getMonthEnd() {

		Calendar carMon = Calendar.getInstance();
		carMon.set(Calendar.DAY_OF_MONTH, carMon.getMaximum(Calendar.DAY_OF_MONTH));
		carMon.set(Calendar.HOUR_OF_DAY, 23);
		carMon.set(Calendar.MINUTE, 59);
		carMon.set(Calendar.SECOND, 59);
		Timestamp mtime = new Timestamp(carMon.getTimeInMillis());
		return mtime;
	}

	public static Timestamp getYearBegin() {

		Calendar carYear = Calendar.getInstance();
		carYear.set(Calendar.MONTH, 1);
		carYear.set(Calendar.DAY_OF_MONTH, 1);
		carYear.set(Calendar.HOUR_OF_DAY, 0);
		carYear.set(Calendar.MINUTE, 0);
		carYear.set(Calendar.SECOND, 0);
		Timestamp ytime = new Timestamp(carYear.getTimeInMillis());
		return ytime;
	}

	public static Timestamp getYearEnd() {

		Calendar carYear = Calendar.getInstance();
		carYear.set(Calendar.MONTH, 11);
		carYear.set(Calendar.DAY_OF_MONTH, carYear.getMaximum(Calendar.DAY_OF_MONTH));
		carYear.set(Calendar.HOUR_OF_DAY, 23);
		carYear.set(Calendar.MINUTE, 59);
		carYear.set(Calendar.SECOND, 59);
		Timestamp ytime = new Timestamp(carYear.getTimeInMillis());
		return ytime;
	}

	/**
	 * 从给定字符串中的开始字符串、结束字符串中填充网页标签集合 String targetStr:目标字符串 String startStr:开始字符串
	 * String endStr:结束字符串 String score:分数 int answerSize:答案项个数
	 */
	public static String createAnswerPlugsInTargetPositions(String targetStr, String startStr, String endStr,
			String lscoreStr, int answerSize) {

		// 每个答案项的分值设定有三种可能：
		// 1：分值只有一个，采用均分的方式
		// 2：分值有多个，各个分值对应各个位置上的答案项得分

		String[] strArray = lscoreStr.trim().split("#");

		for (String str : strArray) {
			if (!str.matches("^\\+?\\d+(\\.\\d+)?$")) {// 不属于数字格式则直接返回当前字符串
				return targetStr;
			}
		}

		if (answerSize == 0 || strArray.length == 0) {
			return targetStr;
		}

		if (strArray.length != answerSize && strArray.length != 1) {
			return targetStr;
		}

		Double[] scoreArr = new Double[answerSize > strArray.length ? answerSize : strArray.length];

		if (strArray.length == 1) {// 均分答案分值

			Double perScore = Double.valueOf(lscoreStr) / answerSize;
			for (int i = 0; i < scoreArr.length; i++) {
				scoreArr[i] = perScore;
			}
		} else {
			for (int i = 0; i < scoreArr.length; i++) {
				scoreArr[i] = Double.parseDouble(strArray[i]);
			}
		}

		String newTiltle = "";

		String newStr = targetStr;

		int codeIndex = 1;

		while (true) {// 循环替换
			StringBuffer sb = new StringBuffer(newStr);
			int start = sb.indexOf(startStr);
			int pos = start != -1 && start + startStr.length() < sb.length()
					? sb.substring(start + startStr.length()).indexOf(endStr)
					: -1;
			int end = (start == -1 || pos == -1) ? -1 : start + startStr.length() + pos;

			if (start == -1 || end == -1) {// 不包含

				newTiltle += newStr;
				break;
			}

			String answer = sb.substring(start + startStr.length(), end);// 获取列表项

			String createAnswerStr = createAnswerpluginInputPlugs(answer, codeIndex, scoreArr[codeIndex - 1]);

			newTiltle += sb.substring(0, start) + createAnswerStr;

			newStr = sb.substring(end + endStr.length());
			codeIndex++;
		}

		return newTiltle;
	}

	/**
	 * 转换TPT填空题题干
	 * @param questionTitle 原始题干
	 * @param correctAnswer 正确答案数组
	 * @param score 题目分数
	 * @param startTag 开始标签
	 * @param endTag 结束标签
	 */
	public static String getFillQuestionForTPT(String questionTitle, JSONArray correctAnswer, Double score,
											 String startTag, String endTag) {
		if (correctAnswer.isEmpty()) {
			return questionTitle;
		}
		Double[] scoreArray = new Double[correctAnswer.size()];
		Double perScore = correctAnswer.isEmpty() ? 0 : score / correctAnswer.size();
		for (int i = 0; i < scoreArray.length; i++) {
			scoreArray[i] = perScore;
		}
		String newTitle = "";
		String tempTitle = questionTitle;
		int index = 0;
		while (true) {
			StringBuffer sb = new StringBuffer(tempTitle);
			int start = sb.indexOf(startTag);
			int pos = start != -1 && (start + startTag.length() < sb.length()) ? sb.substring(start + startTag.length()).indexOf(endTag) : -1;
			int end = (start == -1 || pos == -1) ? -1 : start + startTag.length() + pos;
			if (start == -1 || end == -1) {
				newTitle += tempTitle;
				break;
			}
			String answer = correctAnswer.getString(index);
			String createAnswerStr = createAnswerpluginInputPlugs(answer, index + 1, scoreArray[index]);
			newTitle += sb.substring(0, start) + createAnswerStr;
			tempTitle = sb.substring(end + endTag.length());
			index++;
		}

		return newTitle;
	}

	// 获取填空项的网页标签
	public static String createAnswerpluginInputPlugs(String answer, int code, Double score) {

		String placeHolder = LangHelper.getMessage("auto_979") + "::" + answer + ":" + code;
		String uid = UUID.randomUUID().toString().replace("-", "");
		String answerplugin = "<input placeholder=\"" + placeHolder
				+ "\" readonly=\"readonly\" class=\"answerplugin\" score=\"" + score + "\" peranswer=\"\" code=\""
				+ code + "\" defaultshow=\"\" no=\"\" answer=\"" + answer + "\" id=\"" + uid + "\" type=\"text\" />";

		return answerplugin;

	}

	/*
	 * 
	 * 将标签中的答案项标签转化为{{答案}}
	 * 
	 */
	public static String changeAnswerPlugs2Text(String html) {

		org.jsoup.nodes.Document doc = Jsoup.parseBodyFragment(html);// 解析HTML字符串返回一个Document实现
		org.jsoup.select.Elements elements = doc.select(".answerplugin,.answerlistplugin,.answerCheckBoxplugin");// 获取填空项
																													// 列表项
																													// 复选框项

		for (org.jsoup.nodes.Element element : elements) {

			String answerStr = "";

			org.jsoup.nodes.Attributes attrs = element.attributes();

			for (org.jsoup.nodes.Attribute attr : attrs) {// 获取所有标签上的所有属性
				element.attr(attr.getKey(), "");
				if (attr.getKey().equals("answer")) {

					if (attr.getValue() != null && !attr.getValue().isEmpty() && !isJsonArray(attr.getValue())) {
						answerStr = attr.getValue();
					}

					break;

				}
			}
			element.replaceWith(new TextNode("{{" + answerStr + "}}"));

		}

		return doc.body().html();
	}
	
	/*
	 * 
	 * 将标签中的答案项标签转化为指定的字符串
	 * 
	 */
	public static String changeAnswerPlugs2Text(String html,String answerStr) {

		org.jsoup.nodes.Document doc = Jsoup.parseBodyFragment(html);// 解析HTML字符串返回一个Document实现
		org.jsoup.select.Elements elements = doc.select(".answerplugin,.answerlistplugin,.answerCheckBoxplugin");// 获取填空项
																													// 列表项
																													// 复选框项

		for (org.jsoup.nodes.Element element : elements) {
 
			element.replaceWith(new TextNode(answerStr));

		}

		return doc.body().html();
	}

	public static String changeFillQuestionContent2Text(String html) {

		String content = "";
		content = changeAnswerPlugs2Text(html);// 先转化答案项标签为{{答案}}格式
		content = Html2Text(content);// 再将网页标签转化为文本
		return content;
	}
	
	public static String changeFillQuestionContent2Text(String html ,String answerStr) {

		String content = "";
		content = changeAnswerPlugs2Text(html,answerStr);// 先转化答案项标签为{{答案}}格式
		content = Html2Text(content);// 再将网页标签转化为文本
		return content;
	}

	/**
	 * 获取转化之后的字符 String target :目标字符串 paramMap: 参数 {String no :编号序列 String
	 * dno:表单日编号序列 }
	 */
	public static String convertFormatStrCode(String target, Map<String, String> paramMap) {

		// 当前日期
		Date currentDate = new Date();
		Calendar c = Calendar.getInstance();
		c.setTime(currentDate);

		if (paramMap != null) {

			if (paramMap.get("no") != null) {// 编包

				if (!target.contains("%no")) {
					target = target + paramMap.get("no");
				} else {
					target = target.replaceAll("%no", paramMap.get("no"));
				}
			}

			if (paramMap.get("dno") != null) {// 表单日编号
				target = target.replaceAll("%dno", paramMap.get("dno"));
			}
		}

		/*
		 * %tY 4位数的年份 2022 %ty 2位数的年份 22 %tm 月份 04 %td 一个月的某一天（01~31）29 %tj 一年中的第几天 119
		 * %tH 24制小时(00~23) 10 %tl 12制小时(01~12) 10 %tM 分钟(00~59) 50 %tS 秒(00~59) 30
		 * 
		 * %tF 年-月-日 2022-04-29 %tD 月/日/年 04/29/22 %tR 时:分 10:52 %tT 时:分:秒 10:52:42
		 */

		String[] formatEleArr = { "%tY", "%ty", "%tm", "%td", "%tj", "%tH", "%tl", "%tM", "%tS", "%tF", "%tD", "%tR",
				"%tT" };

		String targetStr = target;

		for (String element : formatEleArr) {

			while (true) {// 循环替换
				StringBuffer sb = new StringBuffer(targetStr);
				int start = sb.indexOf(element);

				if (start == -1) {// 不包含
					break;
				}

				targetStr = targetStr.substring(0, start) + String.format(element, currentDate)
						+ targetStr.substring(start + element.length());

			}
		}

		return targetStr;
	}

	// 通过redis获取编码格式
	public static String getCodeFormat(RedisStringUtil	redisStringUtil,SystemCodeType_Enum codeType,Map<String,String>	paramMap,BaseDaoNoGenerics dao,Session session){


		String strKey = RedisKeyFactory.createKey(RedisKeyFactory.CommonHelper, CommonHelper.class.getSimpleName() , codeType.toString());
		redisStringUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.	CommonHelper, CommonHelper.class.getSimpleName() , codeType.toString()+"_"+	codeType.ordinal()), strKey);
				
		String codeFormat= redisStringUtil.get(strKey,	RedisUtilBase.TEN_ONEDAY,( BaseDaoNoGenerics idao,Session isession)->{

			List<CommonCode> oList = idao.findByHQL( isession," from CommonCode as E where E. codeType="+codeType.ordinal(),CommonCode.class);

			if(oList !=null && oList.size() > 0) { 
				return	oList.get(0).getFomartExpress();
			}
			return ""; 
		},dao, session);

		return CommonHelper.convertFormatStrCode(codeFormat,paramMap);

	}
	public static String systemSettingId="OTSWebSystemSetting";
 	//构造发布通知的学员通知网页内容（课程班级问卷考试）
	public static String setRemidStudentPubishHtmlContent(JSONObject descObj, TrainTypePublicDesc_Enum emumObj) {
				
		String htmlStr = " <table style='font-size: 12px;width:100%;'><tbody><tr><td>"
				+ LangHelper.getLanguageByKey("auto_650") + "<br><br>" + LangHelper.getLanguageByKey(emumObj.toString())
				+ "</td>"
				+ "</tr></tbody></table><br><br><div style='font-size: 12px;'></div><br><table style='font-size: 12px;border-collapse:collapse;table-layout: fixed;word-wrap:break-word;'><tbody><tr>"
				+ "<th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("auto_638") + "</th>"
				+"<th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("4000_42") + "</th>"
				+ "<th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("4000_05")
				+ "</th><th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("0000_starttime") + "</th>"
				+ "<th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("0000_endtime")
				+ "</th><th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("z_0414")+ "</th>"
				+"<th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("z_0415") + "</th>"
				+ "<th style='border: #999 1px solid;background-color:#D2D5DD;'>"
				+ LangHelper.getLanguageByKey("4000_44") + "</th></tr>" 
               +"<tr>" 
               +"<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
               + descObj.getString("code") + "&nbsp;</td>"
               + "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
               + descObj.getString("name") + "&nbsp;</td>"
               + "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
               + descObj.getString("createTime") + "&nbsp;</td>"
               + "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
               + descObj.getString("startTime") + "&nbsp;</td>"
               + "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
               + descObj.getString("endTime") + "&nbsp;</td>"
               + "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
               + descObj.getString("publisher") + "&nbsp;</td>"
               + "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
               + descObj.getString("publishTime") + "&nbsp;</td>"
               + "<td style='border: #999 1px solid;background-color:#ffffff;text-align: center;'>&nbsp;"
               + descObj.getString("remark") + "&nbsp;</td>" + 
	           "</tr>"				
				+ "</tbody></table><br><br><table style='font-size: 12px;width:100%;'><tbody><tr><td>= = = = = = = = = = = = = = = = = = = = = = = = =</td></tr>"
				+ "<tr><td>" + LangHelper.getLanguageByKey("auto_665")
				+ "</td></tr><tr><td>= = = = = = = = = = = = = = = = = = = = = = = = =</td></tr></tbody></table><div style='clear: both; display: block;'></div>";
		return htmlStr;
	}
	
	//获取教师站缓存服务器IP
	public static String getTrainServerIP( BaseDaoNoGenericsImp dao ,Session session) {
 		
		SystemSetting setting=session != null ? session.get(SystemSetting.class, CommonHelper.systemSettingId)  :
			dao.findById(CommonHelper.systemSettingId, SystemSetting.class);		
		String serverIP=setting.getTrainServerIP();
		if(serverIP == null || serverIP.isEmpty()) {
			serverIP="127.0.0.1";
		}
		return serverIP;
	}
	
	// 是否已经初始化缓存
	public static Boolean getSystemInitial(BaseDaoNoGenericsImp dao, Session session) {	
		SystemSetting setting = session != null ? dao.findById(session, CommonHelper.systemSettingId, SystemSetting.class) : dao.findById(CommonHelper.systemSettingId, SystemSetting.class);
		return setting.getInitial();
	}
	
	// 更新initial
	public static void updateSystemInitial(BaseDaoNoGenericsImp dao, Session session) {
		SystemSetting setting = session != null ? dao.findById(session, CommonHelper.systemSettingId, SystemSetting.class) : dao.findById(CommonHelper.systemSettingId, SystemSetting.class);
		setting.setInitial(true);
		dao.update(session, setting);
	}

	// 是否已经更新权限组
	public static Boolean hasUpdateAuthorityGroup(BaseDaoNoGenericsImp dao, Session session) {
		SystemSetting setting = session != null ? dao.findById(session, CommonHelper.systemSettingId, SystemSetting.class) : dao.findById(CommonHelper.systemSettingId, SystemSetting.class);
		// 新环境数据库为空setting为null，不直接返回true
		return setting == null || setting.getUpdateAuthorityGroup();
	}

	// 更新权限组
	public static void authorityGroupInit(BaseDaoNoGenericsImp dao, Session session) {
		SystemSetting setting = session != null ? dao.findById(session, CommonHelper.systemSettingId, SystemSetting.class) : dao.findById(CommonHelper.systemSettingId, SystemSetting.class);
		if (setting == null) {
			return;
		}
		if (!setting.getUpdateAuthorityGroup()) {
			List<AuthorityGroup> authorityGroupList = session != null ? dao.findByHQL(session, "from AuthorityGroup", AuthorityGroup.class) : dao.findByHQL("from AuthorityGroup", AuthorityGroup.class);
			if (authorityGroupList != null && !authorityGroupList.isEmpty()) {
				for (AuthorityGroup group : authorityGroupList) {
					if (!group.getChildAuthorityItemList().isEmpty()) {
						for (AuthorityItem item : group.getChildAuthorityItemList()) {
							if (item == null) {
								continue;
							}
							item.setOwner(null);
							if (session != null) {
								dao.update(session, item);
							} else {
								dao.update(item);
							}
						}
					}
					group.setChildAuthorityItemList(new ArrayList<>());
					if (session != null) {
						dao.update(session, group);
					} else {
						dao.update(group);
					}
				}
			}
			setting.setUpdateAuthorityGroup(true);
			if (session != null) {
				dao.update(session, setting);
			} else {
				dao.update(setting);
			}
		}
	}
	
	public static <T> List<List<T>> sliceList(List<T> list) {
		
		//默认拆分为500
		List<List<T>> parts=Lists.partition(list, 500);
		
		return parts;
	}

	/*
	 * 根据给定的图片字节流创建一个新的图片标签，并替换原来的位置
	 * lquestionContent：原先的题干内容
	 * picArr：待替换的图片字节流数组
	 * startPicTag：图片开始的标识
	 * endPicTag：图片结束的标识
	 * */
	public static String createPicturePlugs(String lquestionContent, List<Object> picArr, String startPicTag, String endPicTag,DistributionBase distribute) {

		if (picArr.size() == 0) {
			return lquestionContent;
		}else {
			
			boolean hasImag=false;
			
			for(Object img:picArr) {
				if(img instanceof byte[]) {
					hasImag=true;
					break;
				}
			}
			
			if(!hasImag) {
				return lquestionContent;
			}
			
			
		}
 
		String newTiltle = "";

		String newStr = lquestionContent;

		int codeIndex = 0;

		while (true) {// 循环替换
			StringBuffer sb = new StringBuffer(newStr);
			int start = sb.indexOf(startPicTag);
			int pos = start != -1 && start + startPicTag.length() < sb.length()
					? sb.substring(start + startPicTag.length()).indexOf(endPicTag)
					: -1;
			int end = (start == -1 || pos == -1) ? -1 : start + startPicTag.length() + pos;

			if (start == -1 || end == -1) {// 不包含

				newTiltle += newStr;
				break;
			}

			String picDesc = sb.substring(start + startPicTag.length(), end).trim();// 获取图片标签内的内容
			picDesc=picDesc.isEmpty() ? "" :picDesc;
			
			String createPicStr="";
			if(picArr.size() >  codeIndex) {
				createPicStr= createPictruePlugins(picDesc, picArr.get(codeIndex),distribute);
			}

			
			newTiltle += sb.substring(0, start) + createPicStr;
			newStr = sb.substring(end + endPicTag.length());
			codeIndex++;
		}

		return newTiltle;
	}

	private static String createPictruePlugins(String picDesc, Object object,DistributionBase distribute) {
		
		
		if(object == null  || !(object instanceof byte[])) {
			return "";
		}
		
		
		picDesc=picDesc.replaceAll("，", ",").replaceAll("：", ":");//替换所有可能出现的中文分号和逗号
		Map<String,String> allDescMap=new HashMap<String,String>();
		String [] splitArr=picDesc.split(",");
		for(String str : splitArr) {
			String [] splitArr2=str.split(":");
			String key=splitArr2[0];
			String value = splitArr2.length > 1 ? splitArr2[1] : "";
			allDescMap.put(key,value);			
		}
		
		String deTitle=allDescMap.get("title");
		String deWidth=allDescMap.get("width");
		String deHeight=allDescMap.get("height");	
		String deAlign=allDescMap.get("align");	
		
     	String path="/resource/imgFile/"+UUID.randomUUID().toString();
		try {
			distribute.upload((byte[])object,path,"jpg");
		} catch (IllegalStateException e) {
			e.printStackTrace();
			
			return "";
			
		} catch (IOException e) {			  
			e.printStackTrace();
			
			return "";
		}
		
		String src = distribute.fileUrl( path+".jpg");
		
		String width= deWidth == null || !deWidth.matches("^\\+?\\d+(\\.\\d+)?$") ? "150" : deWidth ;
		String height=deHeight == null || !deHeight.matches("^\\+?\\d+(\\.\\d+)?$") ? "150" : deHeight ;
		String title= deTitle == null || deTitle.isEmpty() ? "" : deTitle;
		String align= deAlign == null || deAlign.isEmpty() ? "" : deAlign;
		
		String answerplugin = "<img src=\""+src+"\" width=\""+width+"\" height=\""+height+"\" title=\""+title+"\" alt=\""+title+"\"  align=\""+align+"\"/>";

		return answerplugin;

	}
	
    //将题目中的图片标签转化为特定的格式和图片流数组
	public static String changeImgPlugs2Text(String newTitle, List<InputStream> inStreamSet,DistributionBase distribute) {

		org.jsoup.nodes.Document doc = Jsoup.parseBodyFragment(newTitle);// 解析HTML字符串返回一个Document实现
		org.jsoup.select.Elements elements = doc.select("img");
		
		Map<String,String> keySet=new HashMap<String,String>();
		keySet.put("width","150");
		keySet.put("height","150");
		keySet.put("align","");
		keySet.put("title","");
		keySet.put("alt","");
		

		for (org.jsoup.nodes.Element element : elements) {
			org.jsoup.nodes.Attributes attrs = element.attributes();

			for (org.jsoup.nodes.Attribute attr : attrs) {// 获取所有标签上的所有属性
				element.attr(attr.getKey(), "");
				if (keySet.containsKey(attr.getKey())) {

					if (attr.getValue() != null && !attr.getValue().isEmpty() && !isJsonArray(attr.getValue())) {
						keySet.put(attr.getKey(), attr.getValue());
					}
				}else if(attr.getKey().equals("src") && attr.getValue() != null && !attr.getValue().isEmpty() && !isJsonArray(attr.getValue())) {
					
					String srsc=attr.getValue().replace(GlobalInfo.getResourceUrl(), "");
			
					InputStream stream=null;
					try {
						stream = distribute.getFileInputStream(srsc);
					} catch (IOException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
					inStreamSet.add(stream);
				}
			}
			
			element.replaceWith(new TextNode("{@width:"+keySet.get("width")+",height:"+keySet.get("height")+",title:"+keySet.get("title")+",align:"+keySet.get("align")+"@}"));
		}

		return doc.body().html();
	} 
	
	//从Set集合中获取指定分隔符的字符串
	public static String getFromStrFromSet(Set<String> set ,String suggex) {
		String str="";
		if(set == null || set.isEmpty()) {
			return str;
		}
		for(String emu : set) {
			if(str.isEmpty()) {
				str =emu;
			}else {
				str +=suggex + emu;
			}	
		}
		return str;
	}
	
	//返回固定的格式 20230217150413
	public static String getTargetTime(String dateStr) {
		String str ="";
		if(dateStr == null || dateStr.isEmpty() || dateStr.length() != 14) {
			return str;
		}
		String year=dateStr.substring(0, 4);
		String month=dateStr.substring(4, 6);
		String day=dateStr.substring(6, 8);
		String honur=dateStr.substring(8, 10);
		String minute=dateStr.substring(10, 12);
		String second=dateStr.substring(12);
		
		return year+"-"+ month +"-" +day+" "+honur+":"+minute+":"+second;
	}
	
	/**
     * 将前台穿过来的在request中的参数，转化成Map类型
     */
    public static Map<String,Object> requestConvertMap(HttpServletRequest request){
        Map<String, String[]> properties = request.getParameterMap();
        //返回值Map
        Map<String,Object> resultMap = new HashMap<String,Object>();
        Iterator iterator = properties.entrySet().iterator();
        Map.Entry entry;
        String name = "";
        String value = "";
        while (iterator.hasNext()){
            entry = (Map.Entry) iterator.next();
            name = (String) entry.getKey();
            Object valueObj = entry.getValue();
            if (null==valueObj){
                value = "";
            } else if (valueObj instanceof String[]){
                String[] values = (String[]) valueObj;
                for (int i = 0; i < values.length; i++) {
                    value = values[i]+",";
                }
                value = value.substring(0,value.length()-1);
            } else {
                value = valueObj.toString();
            }
            resultMap.put(name,value);
        }
        return resultMap;
    }
    
    //获取两个Long集合的交集
    public static JSONObject getLongIntersection(Long partOneLeft ,Long partOneRight ,Long partTwoLeft ,Long partTwoRight ) {
    	JSONObject json=new JSONObject();
    	Long left= null;
    	Long right =null;
    	
    	//首先判断是否无交集
    	if( (partOneRight != null  && partTwoLeft != null  &&  partOneRight < partTwoLeft) || 
    			(partTwoRight != null &&  partOneLeft != null &&  partTwoRight < partOneLeft)) {
    		return  null;
    	}
    	

    	if(partOneLeft == null) {
    		left = partTwoLeft;
    	}else if(partTwoLeft == null){
    		left = partOneLeft;
    	}else {
    		left = partOneLeft > partTwoLeft ? partOneLeft : partTwoLeft;
    	}
    
    	if(partOneRight == null) {
    		right = partTwoRight;
    	}else if(partTwoRight == null){
    		right = partOneRight;
    	}else {
    		right = partOneRight > partTwoRight ? partTwoRight : partOneRight ;
    	}

    	json.put("left", left);
    	json.put("right", right);
    	return json;
    }

    //获取当前时间的自定义格式字符串
	public static String currentFormatTime(String strFormat) throws ParseException {
		Timestamp data = getNew();
		if(StringUtils.isBlank(strFormat)) {
			strFormat="yyyy-MM-dd HH:mm:ss";
		}
		return ((new java.text.SimpleDateFormat(strFormat)).format(data));
	}
	
	// 从HTML文档中获取所有标签的值
	public static String extractTagValuesFromHTML(String html) {
		String value = "";
		// 解析HTML文档
		try {
			org.jsoup.nodes.Document doc = Jsoup.parse(html);
			value = doc.text();    // 提取文本格式内容
		}catch (Exception e) {
			// TODO: handle exception
		}
		return value;
	}
	
	//判断如若开了跳转服务器的nginx端口映射，则将源地址中的ip和端口替换成当前请求的IP地址和端口
	public static String getRealIPAddress(HttpServletRequest request, String sourceIPAddress) {
		
		String sourceAddress=sourceIPAddress;
		
		if(GlobalInfo.getWebMappingJump() !=null ) {
			Set<String> keySet = GlobalInfo.getWebMappingJump().keySet();
			String key = request.getServerName()+":"+CommonHelper.getServerPort(request);
			if(keySet.contains(key)) {
				sourceAddress = CommonHelper.getServerScheme(request) //当前链接使用的协议
						+"://" + GlobalInfo.getWebMappingJump().getString(key)//服务器地址:端口号 
						+ "/" +sourceIPAddress.substring(sourceIPAddress.indexOf("guacamole")); //端口号
			}			
		}
		return sourceAddress;
	}
	
	//判断获取真实的端口
	public static int getServerPort(HttpServletRequest request) {
		
		int sourceAddress=request.getServerPort();	
		try {
			if(request.getHeader("X-Real-Port") != null) {
				sourceAddress= Integer.parseInt(request.getHeader("X-Real-Port"));
			}	
		}catch(Exception e) {
		}
		return sourceAddress;
	}
	
	//判断获取真实的请求协议
	public static String getServerScheme(HttpServletRequest request) {

		String sourceAddress=request.getScheme();	
		try {
			if(request.getHeader("X-Real-Scheme") != null) {
				sourceAddress= request.getHeader("X-Real-Scheme");
			}	
		}catch(Exception e) {
		}
		return sourceAddress.toLowerCase();
	}
	
	//md5加密方式
	public static String md5Encryption(String data) throws Exception{
		// 创建MD5实例
		MessageDigest md = MessageDigest.getInstance("MD5");
		// 将数据转换为字节数组
		byte[] dataBytes = data.getBytes(StandardCharsets.UTF_8);
		// 更新摘要内容
		md.update(dataBytes);
		// 计算摘要结果
		byte[] digest = md.digest();
		// 将摘要结果进行Base64编码
		return java.util.Base64.getEncoder().encodeToString(digest);
	}
	
	
	 //获取两个TimeStamp集合的交集
    public static JSONObject getTimeStampIntersection(Date partOneLeft ,Date partOneRight ,Date partTwoLeft ,Date partTwoRight ) {
    	JSONObject json=new JSONObject();
    	Date left= null;
    	Date right =null;
    	
    	//首先判断是否无交集
    	if( (partOneRight != null  && partTwoLeft != null  &&  partOneRight.before(partTwoLeft)) || 
    			(partTwoRight != null &&  partOneLeft != null &&  partTwoRight.before(partOneLeft) )) {
    		return  null;
    	}
    	

    	if(partOneLeft == null) {
    		left = partTwoLeft;
    	}else if(partTwoLeft == null){
    		left = partOneLeft;
    	}else {
    		left = partOneLeft.after(partTwoLeft) ? partOneLeft : partTwoLeft;
    	}

    	if(partOneRight == null) {
    		right = partTwoRight;
    	}else if(partTwoRight == null){
    		right = partOneRight;
    	}else {
    		right = partOneRight.after(partTwoRight) ? partTwoRight : partOneRight ;
    	}

    	json.put("left", left);
    	json.put("right", right);
    	return json;
    }
    
    
    public static Timestamp converDate2TimeStamp(Date date ,String strFormat){
    	if(date == null){
    		return null;
    	}
    	String format = StringUtils.isNotBlank(strFormat) ? strFormat : "yyyy-MM-dd HH:mm:ss";
    	SimpleDateFormat dateFormat = new SimpleDateFormat(format);
    	String formattedDateTime = dateFormat.format(date);
		return Timestamp.valueOf(formattedDateTime);
    	
    }
    
    public static Timestamp converDateStr2TimeStamp(String date ,String strFormat){
    	if(date == null){
    		return null;
    	}
    	String format = StringUtils.isNotBlank(strFormat) ? strFormat : "yyyy-MM-dd HH:mm:ss";
    	SimpleDateFormat dateFormat = new SimpleDateFormat(format);

    	Timestamp timestamp = null;
    	try {
    		Date dateTime = dateFormat.parse(date);
    		timestamp = new Timestamp(dateTime.getTime());
    	} catch (ParseException e) {
    		e.printStackTrace();
    	}

    	return timestamp;

    }
    private static byte[] desKey = "SUPCONOTSWEB4DES".getBytes();
	private static DES des = SecureUtil.des(desKey);

    
	//DES解密
	public static String decryptStr(String param) {
		try {
			return des.decryptStr(param);
		}catch(Exception ex) {
//			ex.printStackTrace();
		}
		return param;
	}
	
	//DES加密
	public static String encryptStr(String param) {
		try {
			SymmetricCrypto cdes = new SymmetricCrypto(SymmetricAlgorithm.DES,desKey);
			byte[] enBytes = cdes.encrypt(param);
			return Base64.encodeBase64String(enBytes);
		}catch(Exception ex) {
			ex.printStackTrace();
		}
		return param;
	}
	
	/**
	 * AES加密
	 * @param time 请求时间戳
	 * @param content 请求内容——JSON字符串
	 * @return 加密结果
	 */
	public static String AESEncryptStr(long time, String content) {
		StringBuilder sb = new StringBuilder();

		try {
			// 步骤一：将实际请求内容转换为JSON 字符串

			// 步骤二：JSON 转换为 UTF8 字节数组
			byte[] contentBytes = content.getBytes(StandardCharsets.UTF_8);

			// 步骤三：通过AES 加密得到的字节数组
			//客户端密钥和请求携带的时间戳字符串拼接到一起，转换为 UTF-8 字节数组
			byte[] keyBytes = (GlobalInfo.getValueFromYSYBaseConfig("SecretKey") + time).getBytes(StandardCharsets.UTF_8);
//			byte[] keyBytes = ("ots-zthc@2025" + time).getBytes(StandardCharsets.UTF_8);
			// MD5运算，得到密钥
			byte[] md5Hash = md5(keyBytes);
			// 初始化AES加密,AES的默认设置来实现ECB模式和PKCS5,PKCS5和PKCS7在填充内容上的实现是相同的
			AES aes = SecureUtil.aes(md5Hash);
			// 加密为字节数组
			byte[] resultBytes = aes.encrypt(contentBytes);

			//步骤四：将加密后的字节数组转为十六进制字符串
			sb = new StringBuilder();
			for (byte b : resultBytes) {
				sb.append(String.format("%02X", b));
			}

		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return sb.toString();
	}

	/**
	 * AES解密
	 * @param time 请求时间戳
	 * @param content 请求内容——十六进制字符串
	 * @return 解密结果
	 */
	public static String AESDecryptStr(long time, String content) {
		// 客户端密钥和请求携带的时间戳字符串拼接到一起，转换为 UTF-8 字节数组
		byte[] keyBytes = (GlobalInfo.getValueFromYSYBaseConfig("SecretKey") + time).getBytes(StandardCharsets.UTF_8);
		// MD5运算，得到密钥
		String key = SecureUtil.md5(Arrays.toString(keyBytes));
		AES aes = SecureUtil.aes(key.getBytes());

		return aes.decryptStr(content);
	}
	
	//字节数组的md5加密
	public static byte[] md5(byte[] input) throws Exception {
		MessageDigest digest = MessageDigest.getInstance("MD5");
		return digest.digest(input);
	}
	
	//判断学员站是否正在考试
	public static boolean isStudentOnline(IMediator mediator,String eip) {
		
		if(StringUtils.isBlank(eip)) {
			return false;
		}

		boolean isOnline=false;
		JSONObject result=mediator.postOTSTargetMethod(eip, "cloudCheckStudentStatus", null);
		if(result != null && result.getString("isExaming") != null && result.getString("isExaming").equals("True") ) {
			isOnline=true;
		}
		return isOnline;
		
	}
	
	private static final String IPV4_REGEX = "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$";
	private static final Pattern IPV4_PATTERN = Pattern.compile(IPV4_REGEX);

	//判断IP地址是否合法
	public static boolean isValidIPV4(String ip) {
		return IPV4_PATTERN.matcher(ip).matches();
	}
		    
	//查找枚举类型中枚举值的索引位置
	public static <T extends Enum<T>> int findEnumIndex(T targetEnum, Class<T> enumClass) {
		EnumMap<T, Integer> enumMap = new EnumMap<>(enumClass);

		T[] values = enumClass.getEnumConstants();
		for (int i = 0; i < values.length; i++) {
			enumMap.put(values[i], i);
		}

		if (enumMap.containsKey(targetEnum)) {
			return enumMap.get(targetEnum);
		} else {
			return -1;
		}
	}
	
	//ots批量查询,employeeids人员可能很多，以1000人员为一组进行批量查询再合并
	public static JSONObject BatchOTSRequest(String url, JSONObject oParam, boolean b) {

		JSONArray oJsonArr = new JSONArray();
		int total=0;

		JSONObject dataObj= JSONObject.parseObject(oParam.getString("param"));

		int nStartIndex= dataObj.get("page") != null ?  dataObj.getInteger("page") : 0;
		int nRowsCount= dataObj.get("rows") != null ? dataObj.getInteger("rows") : Integer.MAX_VALUE;
		JSONArray employeeidsArr=dataObj.get("employeeids") != null ?  JSONArray.parseArray(dataObj.getString("employeeids")) : new JSONArray();

		int count=1000;//分隔大小

		int  div = (int)(employeeidsArr.size()/1000);
		int  mode = (int)(employeeidsArr.size()%1000);
		int countNum=div + (mode > 0 ? 1 : 0);//获取分隔个数


		int nStartIndexTemp= 0;
		int nRowsCountTemp= Integer.MAX_VALUE;

		if(countNum  != 0) {

			for(int i =0 ; i < countNum ; i++) {
				JSONArray arry = new JSONArray();

				for(int j= i*count ; j< (i+1)*count &&  j < employeeidsArr.size() ; j++) {
					arry.add(employeeidsArr.get(j));
				}

				JSONObject dataObjTemp = JSONObject.parseObject(dataObj.toJSONString());
				dataObjTemp.put("page", nStartIndexTemp);
				dataObjTemp.put("rows", nRowsCountTemp);
				dataObjTemp.put("employeeids", arry.toString());

				JSONObject  oParamTemp=new JSONObject();
				oParamTemp.put("param", dataObjTemp.toString());

				JSONObject oJsonTemp = HttpRequestUtil.httpPost(url, oParamTemp, false);

				if(oJsonTemp != null && oJsonTemp.size() > 0) {

					JSONArray dataArr = oJsonTemp.getJSONArray("data");
					if(dataArr != null && dataArr.size() > 0) {
						for(int index = 0 ;index < dataArr.size() ; index ++) {
							oJsonArr.add(dataArr.get(index));
							total++;
						}
					}
				}   
			}

			JSONArray oJsonFilterArr = new JSONArray();

			nStartIndex =   nStartIndex *nRowsCount ;

			for (int i = nStartIndex; i < oJsonArr.size() && i<(nStartIndex+nRowsCount); i++) {
				oJsonFilterArr.add(oJsonArr.get(i));
			}

			JSONObject obj=new JSONObject();
			obj.put("data", oJsonFilterArr);
			obj.put("total", total);

			return obj;

		}else {//不用分隔的情况

			JSONObject obj = HttpRequestUtil.httpPost(url, oParam, false);
			return obj;
		}

	}
	
	public static JSONObject combineData(int nRowsCount,JSONObject lastDataObj, JSONObject dataObj) {

		if(lastDataObj == null) {
			return dataObj != null ? dataObj : new JSONObject();
		}

		if(dataObj == null) {
			return lastDataObj != null ? lastDataObj : new JSONObject();
		}

		int  lastTotal = lastDataObj.get("total") != null ? lastDataObj.getInteger("total") : 0;
		int  newTotal = dataObj.get("total") != null ? dataObj.getInteger("total") : 0;

		JSONArray lastDataArray = lastDataObj.getJSONArray("data") != null ?  lastDataObj.getJSONArray("data") : new JSONArray();
		JSONArray newDataArray = dataObj.getJSONArray("data") != null ?  dataObj.getJSONArray("data") : new JSONArray();

		String newDataArrayStr=newDataArray.toJSONString();

		for(int i = 0; i< lastDataArray.size() ; i ++) {
			JSONObject obj =  lastDataArray.getJSONObject(i);
			if(!newDataArrayStr.contains(obj.getString("id"))) {
				newDataArray.add(obj);
			}else {
				lastTotal--;
			}
		}

		JSONArray newDataArrayFilter = new JSONArray();

		for(int i = 0; i< newDataArray.size() && i< nRowsCount ; i ++) {
			JSONObject obj =  newDataArray.getJSONObject(i);
			newDataArrayFilter.add(obj);
		}


		JSONObject data =new JSONObject();
		data.put("total", (lastTotal + newTotal ));
		data.put("data", newDataArrayFilter);
		return data;
	}
	
	/*
	 * 获取教师站所有缓存成绩数据
	 * String userid:用户ID，
	 * boolean needFilter:是否过滤无效的数据，key值为空的数据
	 */
	public static List<JSONObject>  getAllTeachStationData(RedisStringUtil redisStringUtil, BaseDaoNoGenericsImp dao,Session oSession,String userid,
			boolean needFilter, JSONObject requestParam) {
		if(userid == null) {
			userid="";
		}
		
		String serverIp=CommonHelper.getTrainServerIP(dao, oSession);
		//查询成绩的key
		String qkey="updateOTSScore_"+serverIp+"_"+userid+"*";
		Set<String> retSet = redisStringUtil.getPatternAllKeys(qkey);
		
		if(GlobalInfo.getIsBblStation()){
			qkey="BNLTrainScore_*";
			Set<String> BNLRetSet = redisStringUtil.getPatternAllKeys(qkey);
			if(BNLRetSet != null && !BNLRetSet.isEmpty()){
				retSet.addAll(BNLRetSet);
			}
		}
		
		
		//所有缓存数据
		List<JSONObject> allDataObject = new ArrayList<JSONObject>();
		for(String key :retSet) {
			if(needFilter && StringUtils.isBlank(key)) {
				continue;
			}
			JSONObject recordObeject = JSONObject.parseObject(redisStringUtil.get(key));//当前用户所有记录
			if(recordObeject !=  null) {
				for(String rid : recordObeject.keySet()) {
					
					JSONObject restObj = recordObeject.getJSONObject(rid);
					if(restObj != null && StringUtils.isNotBlank(restObj.getString("name"))){//过滤无效的数据
						allDataObject.add(restObj);
					}
					
				}
			}
		}
		
		
		// 获取param键对应的值
		// 解析param键对应的值，将其转换为JSONObject对象
		JSONObject param = JSONObject.parseObject(requestParam.getString("param"));
		//根据param中的参数进行过滤
		String startP = param.getString("start");
		String endP = param.getString("end");
		String employeeidsP = param.getString("employeeids");
		String filtersP = param.getString("filters");
		String examoP = param.getString("examo");
		String examQuestion = param.getString("examQuestion");
		
		if(StringUtils.isNotBlank(startP)) {
			allDataObject = allDataObject.stream().filter(u->Long.parseLong(u.getString("start")) >= Long.parseLong(startP)).collect(Collectors.toList());
		}
		if(StringUtils.isNotBlank(endP)) {
			allDataObject = allDataObject.stream().filter(u->Long.parseLong(u.getString("end")) < Long.parseLong(endP)).collect(Collectors.toList());
		}
		if(StringUtils.isNotBlank(examoP)) {
			allDataObject = allDataObject.stream().filter(u->u.getString("examno") != null && u.getString("examno").contains(examoP)).collect(Collectors.toList());
		}
		if(StringUtils.isNotBlank(examQuestion)) {
			allDataObject = allDataObject.stream().filter(u->u.getString("examQuestion") != null && u.getString("examQuestion").contains(examQuestion)).collect(Collectors.toList());
		}
		if(StringUtils.isNotBlank(filtersP)) {
			JSONArray arry = JSONArray.parseArray(filtersP);
			if(arry != null && arry.size() > 0) {
				Map<String,Set<String>> filterMap = new HashMap<String,Set<String>>();
				for(int i= 0 ;i<arry.size();i++) {
					JSONObject projectObj = arry.getJSONObject(i);
					String project = projectObj.getString("project");
					JSONArray kmArr = JSONArray.parseArray(projectObj.getString("km"));
					if(!filterMap.containsKey(project)) {
						filterMap.put(project, new HashSet<String>());
					}
					if(kmArr != null && kmArr.size() > 0) {
						Set<String> kmSet = filterMap.get(project);
						for(int j = 0 ;j < kmArr.size();j++) {
							String km = kmArr.getString(j);
							if(StringUtils.isNotBlank(km)) {
								kmSet.add(km);
							}
						}
					}
				}
				allDataObject = allDataObject.stream().filter(u-> filterMap.containsKey(u.getString("project"))
						&& (filterMap.get(u.getString("project")) == null || filterMap.get(u.getString("project")).size() == 0 || filterMap.get(u.getString("project")).contains(u.getString("km")) )
						).collect(Collectors.toList());

			}
			
		}
		if(StringUtils.isNotBlank(employeeidsP)) {
			JSONArray arry = JSONArray.parseArray(employeeidsP);
			arry.remove("nodata");
			if(arry != null && arry.size() > 0) {
				
				 // 创建一个Predicate来检查是否有交集
				Predicate<JSONObject> hasIntersection = obj->{
					JSONArray ids = JSONArray.parseArray(obj.getString("employeeids"));
					if(ids == null || ids.size() == 0) {
						return false;
					}
					for(int j= 0 ;j< ids.size();j++) {
						String id =ids.getString(j);
						if(StringUtils.isNotBlank(id) && arry.contains(id)) {
							return true;
						}
					}
					return false;
				} ;
				
				allDataObject = allDataObject.stream().filter(hasIntersection).collect(Collectors.toList());

			}
		}	 	
	 	String sidx = param.getString("sidx") != null ? param.getString("sidx") : "";
		String sortType=param.getString("sord") != null ? param.getString("sord") : "";
		
		//排序
		Comparator<JSONObject> qComparator=null;
		if (sidx.equals("start")) {
			  qComparator=new Comparator<JSONObject>() {
					@Override
					public int compare(JSONObject o1, JSONObject o2) {
						return o1.getString("start").compareTo(o2.getString("start"));
					}
				};
		}else	if (sidx.equals("end")) {
			  qComparator=new Comparator<JSONObject>() {
					@Override
					public int compare(JSONObject o1, JSONObject o2) {
						return o1.getString("end").compareTo(o2.getString("end"));
					}
				};
		}else	if (sidx.equals("score")) {
			  qComparator=new Comparator<JSONObject>() {
					@Override
					public int compare(JSONObject o1, JSONObject o2) {
						Double t1 =  o1.getDouble("score") != null ?  o1.getDouble("score")  : 0;
						Double t2 = o2.getDouble("score") != null ?  o2.getDouble("score")  : 0;
						return t1.compareTo(t2);
					}
				};
		}else	if (sidx.equals("km")) {
			  qComparator=new Comparator<JSONObject>() {
					@Override
					public int compare(JSONObject o1, JSONObject o2) {						
						String p1 = o1.getString("km") != null ?  o1.getString("km") : "" ;
						String p2 = o2.getString("km") != null ?  o2.getString("km") : "" ;		
						return p1.compareTo(p2);
						
					}
				};
		}else	if (sidx.equals("examno")) {
			  qComparator=new Comparator<JSONObject>() {
					@Override
					public int compare(JSONObject o1, JSONObject o2) {
						String p1 = o1.getString("examno") != null ?  o1.getString("examno") : "" ;
						String p2 = o2.getString("examno") != null ?  o2.getString("examno") : "" ;		
						return p1.compareTo(p2);
					}
				};
		}else	if (sidx.equals("stationNo")) {
			  qComparator=new Comparator<JSONObject>() {
					@Override
					public int compare(JSONObject o1, JSONObject o2) {
						String p1 = o1.getString("stationNo") != null ?  o1.getString("stationNo") : "" ;
						String p2 = o2.getString("stationNo") != null ?  o2.getString("stationNo") : "" ;		
						return p1.compareTo(p2);
					}
				};
		}else	if (sidx.equals("project")) {
			  qComparator=new Comparator<JSONObject>() {
					@Override
					public int compare(JSONObject o1, JSONObject o2) {
						String p1 = o1.getString("project") != null ?  o1.getString("project") : "" ;
						String p2 = o2.getString("project") != null ?  o2.getString("project") : "" ;						
						return p1.compareTo(p2);
					}
				};
		}else	if (sidx.equals("totalScore")) {
			  qComparator=new Comparator<JSONObject>() {
					@Override
					public int compare(JSONObject o1, JSONObject o2) {
						Double t1 =  o1.getDouble("totalScore") != null ?  o1.getDouble("totalScore")  : 0;
						Double t2 = o2.getDouble("totalScore") != null ?  o2.getDouble("totalScore")  : 0;
						return t1.compareTo(t2);
					}
				};
		}else if (sidx.equals("useTime")) {
			  qComparator=new Comparator<JSONObject>() {
					@Override
					public int compare(JSONObject o1, JSONObject o2) {		
						Double t1 =  o1.getDouble("useTime") != null ?  o1.getDouble("useTime")  : 0;
						Double t2 = o2.getDouble("useTime") != null ?  o2.getDouble("useTime")  : 0;
						return t1.compareTo(t2);
 					}
				};
		}else	if (sidx.equals("examQuestion")) {
			  qComparator=new Comparator<JSONObject>() {
					@Override
					public int compare(JSONObject o1, JSONObject o2) {
						String p1 = o1.getString("examQuestion") != null ?  o1.getString("examQuestion") : "" ;
						String p2 = o2.getString("examQuestion") != null ?  o2.getString("examQuestion") : "" ;						
						return p1.compareTo(p2);
					}
				};
		}		
		
		if(qComparator != null){
			if(sortType.equals("desc")) {			
				qComparator=qComparator.reversed();//降序
			}
			allDataObject.sort(qComparator);// 按照名称
		}
		
		return allDataObject;
	}
	
	
	/*
	 * 获取所有学员的缓存成绩数据
	 */
	public static Integer getAllTeachStationDataByStudent(RedisStringUtil redisStringUtil, IMediator mediator, BaseDaoNoGenericsImp dao,Session oSession,List<JSONObject> oDataArr,JSONObject requestParam) {
		
		//所有缓存数据
		Map<String,JSONArray> studentMapData = new HashMap<String,JSONArray>();
		
		String qkey ="";
		String serverIp=CommonHelper.getTrainServerIP(dao, oSession);
		//查询成绩的key
		qkey="updateOTSScore_"+serverIp+"_*";
		Set<String> retSet = redisStringUtil.getPatternAllKeys(qkey);
		
		if(GlobalInfo.getIsBblStation()){
			qkey="BNLTrainScore_*";
			
			Set<String> BNLRetSet = redisStringUtil.getPatternAllKeys(qkey);
			if(BNLRetSet != null && !BNLRetSet.isEmpty()){
				retSet.addAll(BNLRetSet);
			}
			
		}
	
		for(String key :retSet) {
			int last = key.lastIndexOf("_");
			if( last == -1 || last == key.length() -1) {
				continue;
			}
 			String eid = key.substring(last + 1 );
			if(StringUtils.isBlank(eid)) {
				continue;
			}
			if(!studentMapData.containsKey(eid)) {
				studentMapData.put(eid, new JSONArray());
			}
			
			JSONObject recordObeject = JSONObject.parseObject(redisStringUtil.get(key));//当前用户所有记录
			if(recordObeject !=  null) {
				JSONArray arrData= studentMapData.get(eid);
				for(String rid : recordObeject.keySet()) {
					arrData.add(recordObeject.getJSONObject(rid));	
				}
			}
		}
		
		// 获取param键对应的值
		// 解析param键对应的值，将其转换为JSONObject对象
		JSONObject param = JSONObject.parseObject(requestParam.getString("param"));
		//根据param中的参数进行过滤
		String startP = param.getString("start");
		String endP = param.getString("end");
		String employeeidsP = param.getString("employeeids");
		
		String sidx = param.getString("sidx") != null ?  param.getString("sidx") : "";
		String sortType=param.getString("sord") != null ?  param.getString("sord") : "";


		if(StringUtils.isNotBlank(startP)) {

			for (Map.Entry<String, JSONArray> entry : studentMapData.entrySet()) {
				String key = entry.getKey();
				JSONArray recordsArr = entry.getValue();

				JSONArray currentRecordsArr = new JSONArray();

				Iterator<Object> iterator = recordsArr.iterator();
				while (iterator.hasNext()) {
					JSONObject recordsObj = (JSONObject) iterator.next();
					if (Long.parseLong(recordsObj.getString("start")) >= Long.parseLong(startP)) {
						currentRecordsArr.add(recordsObj);
					}
				}

				studentMapData.put(key, currentRecordsArr);
			}
		}

		if(StringUtils.isNotBlank(endP)) {

			for (Map.Entry<String, JSONArray> entry : studentMapData.entrySet()) {
				String key = entry.getKey();
				JSONArray recordsArr = entry.getValue();

				JSONArray currentRecordsArr = new JSONArray();

				Iterator<Object> iterator = recordsArr.iterator();
				while (iterator.hasNext()) {
					JSONObject recordsObj = (JSONObject) iterator.next();
					if (Long.parseLong(recordsObj.getString("end")) < Long.parseLong(endP)) {
						currentRecordsArr.add(recordsObj);
					}
				}

				studentMapData.put(key, currentRecordsArr);
			}		
		}


		if(StringUtils.isNotBlank(employeeidsP)) {
			JSONArray arry = JSONArray.parseArray(employeeidsP);
			if(arry != null && arry.size() > 0) {
				Iterator<Map.Entry<String, JSONArray>> iterator = studentMapData.entrySet().iterator();
				while (iterator.hasNext()) {
					Map.Entry<String, JSONArray> entry = iterator.next();
					String key = entry.getKey();
					if (!arry.contains(key)) {
						iterator.remove(); // 删除不符合规则的 key
					}
				}					 

			}
		}

		// 获取浏览时间记录
		Map<String, BigInteger> map = mediator.getBrowseTimeMap(oSession,employeeidsP,startP,endP);
		
		if(StringUtils.isNotBlank(employeeidsP)) {
			JSONArray arry = JSONArray.parseArray(employeeidsP);
			if(arry != null && arry.size() > 0) {
				Iterator<Map.Entry<String, BigInteger>> iterator = map.entrySet().iterator();
				while (iterator.hasNext()) {
					Map.Entry<String, BigInteger> entry = iterator.next();
					String key = entry.getKey();
					if (!arry.contains(key)) {
						iterator.remove(); // 删除不符合规则的 key
					}
				}					 

			}
		}
		
		
		// 获取浏览次数
		Map<String, Integer> numberMap = mediator.getBrowseNumber(oSession, employeeidsP,startP,endP);
		
		if(StringUtils.isNotBlank(employeeidsP)) {
			JSONArray arry = JSONArray.parseArray(employeeidsP);
			if(arry != null && arry.size() > 0) {
				Iterator<Map.Entry<String, Integer>> iterator = numberMap.entrySet().iterator();
				while (iterator.hasNext()) {
					Map.Entry<String, Integer> entry = iterator.next();
					String key = entry.getKey();
					if (!arry.contains(key)) {
						iterator.remove(); // 删除不符合规则的 key
					}
				}					 

			}
		}
		
		//开始计算个人成员的练习数据
		//###id','name','code','studyTimes', 'trainTimes', 'totalTimes', 'totalUseTime','totalBrowseTime','totalTrainTime','avgScore','avgPecent
		Set<String> recordsIdsSet = new HashSet<String>();
		Set<String> employeeIdSet = new HashSet<>();
		
		for (Map.Entry<String, JSONArray> entry : studentMapData.entrySet()) {
			// 有考试记录的用户

			JSONObject dataObj = new JSONObject();

			String key = entry.getKey();
			JSONArray recordsArr = entry.getValue();
			
			int recordSize = recordsArr.size();

			// 没引OrganizeEntity模块，不能在这查询
			dataObj.put("id", key);
			dataObj.put("studyTimes",recordSize);
			int trainTime = numberMap.containsKey(key) ? numberMap.get(key) : 0;
			dataObj.put("trainTimes", trainTime);
			
			if(recordSize  == 0 && trainTime == 0) {
				continue;
			}
			recordsIdsSet.add(key);
			employeeIdSet.add(key);
			
			dataObj.put("totalTimes", recordSize + trainTime);
			int totalUseTime =0;
			double maxScore = 0;
			double totalScore = 0;
			double totalPecentScore = 0;

			Iterator<Object> iterator = recordsArr.iterator();
			while (iterator.hasNext()) {
				JSONObject recordsObj = (JSONObject) iterator.next();
				double score =0d;
				try{
					score = recordsObj.get("score") != null ? recordsObj.getDoubleValue("score") : 0d ;
				}catch (Exception e) {
				}
				if (score > maxScore) {
					maxScore = score;
				}
				totalScore += score;

				int ctime = 0;
				try{
					ctime = recordsObj.get("useTime") != null ? recordsObj.getIntValue("useTime") : 0;
				}catch (Exception e) {
				}
				totalUseTime += ctime;
				
				double cPercentSocre =0d;
				try{
					cPercentSocre = recordsObj.get("totalScore") != null && recordsObj.getDoubleValue("totalScore") > 0  ? score / recordsObj.getDoubleValue("totalScore")*100: 0;
				}catch (Exception e) {
				}
				totalPecentScore += cPercentSocre  ;
			}
			dataObj.put("totalUseTime", totalUseTime);
			BigInteger  totalBrowseTime =  map.containsKey(key) ? map.get(key) : BigInteger.valueOf(0L);
			dataObj.put("totalBrowseTime", totalBrowseTime);
			dataObj.put("totalTrainTime", totalBrowseTime.add(BigInteger.valueOf(totalUseTime)));
			dataObj.put("maxScore", maxScore);
			dataObj.put("avgScore",  recordsArr.size() > 0 && totalScore > 0 ? CommonHelper.roundNoOf(totalScore/ recordsArr.size(),2) : 0);
			dataObj.put("avgPecent",  recordsArr.size() > 0 && totalPecentScore >0 ? CommonHelper.roundNoOf(totalPecentScore/ recordsArr.size(),2) : 0);

			oDataArr.add(dataObj);
		}
		for (String key : map.keySet()) {
			// 有浏览记录的用户
			if (recordsIdsSet.contains(key) ) {
				continue;
			}
			employeeIdSet.add(key);
			JSONObject dataObj = new JSONObject();
			dataObj.put("id", key);
			dataObj.put("studyTimes", 0);
			int trainTime = numberMap.containsKey(key) ? numberMap.get(key) : 0;
			dataObj.put("trainTimes", trainTime);
			dataObj.put("totalTimes", trainTime);
			dataObj.put("totalUseTime", 0);
			dataObj.put("totalBrowseTime", map.get(key));
			dataObj.put("totalTrainTime", map.get(key));
			dataObj.put("maxScore", 0);
			dataObj.put("avgScore", 0);
			dataObj.put("avgPecent", 0);
			oDataArr.add(dataObj);
		}
		JSONArray employeeIdArray = JSONArray.parseArray(employeeidsP);
		if (employeeIdArray != null && !employeeIdArray.isEmpty()) {
			// 没有培训记录的用户数据为0
			for (int i = 0; i < employeeIdArray.size(); i++) {
				String employeeId = employeeIdArray.getString(i);
				if (!employeeIdSet.contains(employeeId)) {
					JSONObject dataObj = new JSONObject();
					dataObj.put("id", employeeId);
					dataObj.put("studyTimes", 0);
					dataObj.put("trainTimes", 0);
					dataObj.put("totalTimes", 0);
					dataObj.put("totalUseTime", 0);
					dataObj.put("totalBrowseTime", 0);
					dataObj.put("totalTrainTime", 0);
					dataObj.put("maxScore", 0);
					dataObj.put("avgScore", 0);
					dataObj.put("avgPecent", 0);
					oDataArr.add(dataObj);
				}
			}
		}

		//排序
		Comparator<JSONObject> qComparator=null;
		if (sidx.equals("studyTimes")) {
			qComparator=new Comparator<JSONObject>() {
				@Override
				public int compare(JSONObject o1, JSONObject o2) {
					return o1.getInteger("studyTimes").compareTo(o2.getInteger("studyTimes"));
				}
			};
		}else	if (sidx.equals("totalUseTime")) {
			qComparator=new Comparator<JSONObject>() {
				@Override
				public int compare(JSONObject o1, JSONObject o2) {
					return o1.getInteger("totalUseTime").compareTo(o2.getInteger("totalUseTime"));
				}
			};
		}else	if (sidx.equals("maxScore")) {
			qComparator=new Comparator<JSONObject>() {
				@Override
				public int compare(JSONObject o1, JSONObject o2) {
					return o1.getDouble("maxScore").compareTo(o2.getDouble("maxScore"));
				}
			};
		}else	if (sidx.equals("avgScore")) {
			qComparator=new Comparator<JSONObject>() {
				@Override
				public int compare(JSONObject o1, JSONObject o2) {
					return o1.getDouble("avgScore").compareTo(o2.getDouble("avgScore"));
				}
			};
		}else	if (sidx.equals("avgPecent")) {
			qComparator=new Comparator<JSONObject>() {
				@Override
				public int compare(JSONObject o1, JSONObject o2) {
					return o1.getDouble("avgPecent").compareTo(o2.getDouble("avgPecent"));
				}
			};
		}

		if(qComparator != null){
			if(sortType.equals("desc")) {			
				qComparator=qComparator.reversed();//降序
			}
			oDataArr.sort(qComparator);
		}
		
		return oDataArr.size();
	}
	
	//判断请求cookies中存储的
	public static boolean requestLocalIsChinese(HttpServletRequest request){
		return LangHelper.isChineseLanguageEvn(request);
	}
	
	//将时间戳字符串转化为指定格式
	public static String converTimeStampStrToFormat(String originalDateStr ,String targetFormat){
		String formattedDateStr ="";
		try{
		
			 // 将时间戳字符串转换为 long 类型
	        long timestamp = Long.parseLong(originalDateStr);
	        
	        // 将时间戳转换为 Instant 对象
	        Instant instant = Instant.ofEpochMilli(timestamp);
	        
	        // 创建 LocalDate 对象
	        LocalDate localDate = instant.atZone(ZoneId.systemDefault()).toLocalDate();
	        
	        // 创建 DateTimeFormatter 对象以规定格式
	        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(targetFormat);
	        
	        // 格式化
	        formattedDateStr = localDate.format(formatter);
			
		}catch(Exception e){

		}  
		return formattedDateStr;

	}
	
	
	//获取是否有狗授权，狗授权信息
	public static boolean hasDogAuth(RedisStringUtil redisUtil , boolean needCheckLeftTime,JSONObject dogAuthInfoObj) {
		if (!GlobalInfo.isNeedDogAuth()) {
			return true;
		}

		String dogAuthInfo = redisUtil.get("dog_auth_Info");
		if (dogAuthInfo == null) {
			return false;
		}

		JSONObject ret = JSONObject.parseObject(dogAuthInfo);
		if (ret == null) {
			return false; // 处理解析失败的情况
		}

		// 遍历原 JSONObject 的键
		// OTS-WEB -> {"bHasTime":0,"softwareName":"Web平台","errCode":-318767136,"lLeftTime":-1,"index":"23","bHasAuth":1,"pointNum":-1}
		for (String desc : ret.keySet()) {
			if (!desc.equals("OTS-WEB")) {
				continue;
			}
			JSONObject OTSWebObj = JSONObject.parseObject(ret.getString(desc));
			for (String key : OTSWebObj.keySet()) {
				dogAuthInfoObj.put(key, OTSWebObj.get(key));
			}
		}


		//是否有授权
		int hasAuth = dogAuthInfoObj.getIntValue("bHasAuth");

		if (hasAuth != 1) {
			return false;
		}

		if(needCheckLeftTime){
			//是否为时间授权
			int hasTimeAuth = dogAuthInfoObj.getIntValue("bHasTime");

			if (hasTimeAuth == 1) {
				//若为时间授权，且有时间授权，还需要判断时间
				long leftTime = dogAuthInfoObj.getLongValue("lLeftTime");
				return leftTime >= 0;
			}
		}

		return true;
	}
	
	
	/*
	 * 获取伯努利缓存成绩数据
	 * String userid:用户ID，
	 * boolean needFilter:是否过滤无效的数据，key值为空的数据
	 */
	public static List<JSONObject>  getAllBNLStationData(RedisStringUtil redisStringUtil, BaseDaoNoGenericsImp dao,Session oSession,String userid,
			boolean needFilter, JSONObject requestParam) {
		if(userid == null) {
			userid="";
		}
		
 		//查询成绩的key
		String qkey="BNLTrainScore_"+userid+"*";
		Set<String> retSet = redisStringUtil.getPatternAllKeys(qkey);
		//所有缓存数据
		List<JSONObject> allDataObject = new ArrayList<JSONObject>();
		for(String key :retSet) {
			if(needFilter && StringUtils.isBlank(key)) {
				continue;
			}
			JSONObject recordObeject = JSONObject.parseObject(redisStringUtil.get(key));//当前用户所有记录
			if(recordObeject !=  null) {
				for(String rid : recordObeject.keySet()) {
					allDataObject.add(recordObeject.getJSONObject(rid));	
				}
			}
		}
		
		
		// 获取param键对应的值
		// 解析param键对应的值，将其转换为JSONObject对象
		JSONObject param = JSONObject.parseObject(requestParam.getString("param"));
		//根据param中的参数进行过滤
		String startP = param.getString("start");
		String endP = param.getString("end");
		String employeeidsP = param.getString("employeeids");
		String filtersP = param.getString("filters");
		String examoP = param.getString("examo");
		if(StringUtils.isNotBlank(startP)) {
			allDataObject = allDataObject.stream().filter(u->{
				return  Long.parseLong(u.getString("start")) >= Long.parseLong(startP);
			}).collect(Collectors.toList());
		}
		if(StringUtils.isNotBlank(endP)) {
			
			allDataObject = allDataObject.stream().filter(u->{
				return Long.parseLong(u.getString("end")) <= Long.parseLong(endP);
			}).collect(Collectors.toList());
			
		}
		if(StringUtils.isNotBlank(examoP)) {
			allDataObject = allDataObject.stream().filter(u->u.getString("examno").contains(examoP)).collect(Collectors.toList());
		}
		if(StringUtils.isNotBlank(filtersP)) {
			JSONArray arry = JSONArray.parseArray(filtersP);
			if(arry != null && arry.size() > 0) {
				Map<String,Set<String>> filterMap = new HashMap<String,Set<String>>();
				for(int i= 0 ;i<arry.size();i++) {
					JSONObject projectObj = arry.getJSONObject(i);
					String project = projectObj.getString("project");
					JSONArray kmArr = JSONArray.parseArray(projectObj.getString("km"));
					if(!filterMap.containsKey(project)) {
						filterMap.put(project, new HashSet<String>());
					}
					if(kmArr != null && kmArr.size() > 0) {
						Set<String> kmSet = filterMap.get(project);
						for(int j = 0 ;j < kmArr.size();j++) {
							String km = kmArr.getString(j);
							if(StringUtils.isNotBlank(km)) {
								kmSet.add(km);
							}
						}
					}
				}
				allDataObject = allDataObject.stream().filter(u-> filterMap.containsKey(u.getString("project"))
						&& (filterMap.get(u.getString("project")) == null || filterMap.get(u.getString("project")).size() == 0 || filterMap.get(u.getString("project")).contains(u.getString("km")) )
						).collect(Collectors.toList());

			}
			
		}
		if(StringUtils.isNotBlank(employeeidsP)) {
			JSONArray arry = JSONArray.parseArray(employeeidsP);
			if(arry != null && arry.size() > 0) {
				
				 // 创建一个Predicate来检查是否有交集
				Predicate<JSONObject> hasIntersection = obj->{
					JSONArray ids = JSONArray.parseArray(obj.getString("employeeids"));
					if(ids == null || ids.size() == 0) {
						return false;
					}
					for(int j= 0 ;j< ids.size();j++) {
						String id =ids.getString(j);
						if(StringUtils.isNotBlank(id) && arry.contains(id)) {
							return true;
						}
					}
					return false;
				} ;
				
				allDataObject = allDataObject.stream().filter(hasIntersection).collect(Collectors.toList());

			}
		}	 	
	 	String sidx = param.getString("sidx") != null ? param.getString("sidx") : "";
		String sortType=param.getString("sord") != null ? param.getString("sord") : "";
		
		//排序
		Comparator<JSONObject> qComparator=null;
		if (sidx.equals("start")) {
			  qComparator=new Comparator<JSONObject>() {
					@Override
					public int compare(JSONObject o1, JSONObject o2) {
						return o1.getString("start").compareTo(o2.getString("start"));
					}
				};
		}else	if (sidx.equals("end")) {
			  qComparator=new Comparator<JSONObject>() {
					@Override
					public int compare(JSONObject o1, JSONObject o2) {
						return o1.getString("end").compareTo(o2.getString("end"));
					}
				};
		}else	if (sidx.equals("score")) {
			  qComparator=new Comparator<JSONObject>() {
					@Override
					public int compare(JSONObject o1, JSONObject o2) {
						return o1.getDouble("score").compareTo(o2.getDouble("score"));
					}
				};
		}else	if (sidx.equals("totalScore")) {
			  qComparator=new Comparator<JSONObject>() {
					@Override
					public int compare(JSONObject o1, JSONObject o2) {
						return o1.getDouble("totalScore").compareTo(o2.getDouble("totalScore"));
					}
				};
		}else if (sidx.equals("useTime")) {
			  qComparator=new Comparator<JSONObject>() {
					@Override
					public int compare(JSONObject o1, JSONObject o2) {
						return o1.getDouble("useTime").compareTo(o2.getDouble("useTime"));
					}
				};
		}
		
		if(qComparator != null){
			if(sortType.equals("desc")) {			
				qComparator=qComparator.reversed();//降序
			}
			allDataObject.sort(qComparator);// 按照名称
		}
		
		return allDataObject;
	}
	
	//将时间戳转化为ISO 8601格式
	public static String timestampConvertToISO8601(long timestamp){

		// 将时间戳转换为 Instant
		Instant instant = Instant.ofEpochMilli(timestamp);
		// 将 Instant 转换为 ZonedDateTime，使用指定的时区（例如 Asia/Shanghai）
		ZonedDateTime zonedDateTime = instant.atZone(ZoneId.of("Asia/Shanghai"));
		// 定义一个格式化器以输出 ISO 8601 格式
		DateTimeFormatter formatter = DateTimeFormatter.ISO_OFFSET_DATE_TIME;
		// 转换为 ISO 8601 格式
		String iso8601String = zonedDateTime.format(formatter);

		return iso8601String;
	}
	
	//易思云加密请求
	public static JSONObject YSYEntryPost(String requestUrl,long timestamp,String submitTrainRecord){
		
		JSONObject retMap = new JSONObject();
		
		boolean ret = false;
 		JSONObject encryParamObj =new JSONObject();
 		encryParamObj.put("content", CommonHelper.AESEncryptStr(timestamp,submitTrainRecord));
 		encryParamObj.put("secretId", GlobalInfo.getValueFromYSYBaseConfig("SecretId"));
// 		encryParamObj.put("secretId", "ots-zthc");
 		encryParamObj.put("time", timestamp);
		JSONObject oJsonTemp  = null; 
		System.out.println("requestUrl is "+requestUrl+",submitTrainRecord:"+submitTrainRecord+",encryParamObj is"+encryParamObj);
		if(requestUrl.startsWith("https")){
			oJsonTemp = HttpRequestUtil.httpsPost(requestUrl, encryParamObj, false);
		}else if(requestUrl.startsWith("http")){
			oJsonTemp = HttpRequestUtil.httpPost(requestUrl, encryParamObj, false);
		}
		if(oJsonTemp != null ){
			String status =  oJsonTemp.getString("Status");
			if(StringUtils.isNotBlank(status) && status.equals("Ok")){//执行成功
				ret = true;
			}						
		}
		retMap.put("status", ret);
		retMap.put("data", oJsonTemp != null ? oJsonTemp.getString("Data") : null);
		
		return retMap;

	}
	

	public static Number formatStringToNumber(String strValue, int precision) {
		// 检查输入是否为空或空字符串
		if (strValue == null || strValue.trim().isEmpty()) {
			return 0.0; // 返回0作为默认值
		}

		try {
			// 去掉字符串首尾的空格并转换为 Double
			Double number = Double.valueOf(strValue.trim());

			// 创建 DecimalFormat 对象来控制输出格式
			StringBuilder pattern = new StringBuilder("#.");
			for (int i = 0; i < precision; i++) {
				pattern.append("0"); // 添加所需的小数位数
			}
			DecimalFormat df = new DecimalFormat(pattern.toString());

			// 返回格式化后的值，需将其转换为 Double
			return Double.valueOf(df.format(number));
		} catch (NumberFormatException e) {
			// 捕获无效数字格式的异常
			e.printStackTrace();
		} catch (Exception e) {
			// 捕获其他可能的异常
			e.printStackTrace();
		}

		return 0.0; // 返回0作为默认值
	}
	
	public static void main(String[] args){
		
//		System.out.println( formatStringToNumber(null,1));
		
		//YSYBaseConfig={"SecretId":"ots-zthc","SecretKey":"ots-zthc@2025","baseUserUrl":"https://dev-estr-nettrmp40-apiplatform.eastsim.com/","baseTrainUrl":"https://dev-estr-nettrmp40-apisimulation.eastsim.com/","platformId":"ots-zthc","projectId":"ots-zthc-project","projectName":"中天合创ots仿真培训","projectVersion":"1.0.0"}

		
		/*JSONObject sysnOrgRet = new JSONObject();//记录同步软件信息的状态
		String requestOrgUrl = "https://dev-estr-nettrmp40-apiplatform.eastsim.com/SSO/SyncData/GetCompany";
		JSONObject paramOrgObj =new JSONObject();
		paramOrgObj.put("parentId", null);
		//加密的参数					
		sysnOrgRet =  CommonHelper.YSYEntryPost(requestOrgUrl, System.currentTimeMillis(), paramOrgObj.toString());
		System.out.println(sysnOrgRet.toJSONString());*/
		
//		JSONObject sysnOrgRet = new JSONObject();//记录同步软件信息的状态
//		String requestOrgUrl = "https://dev-estr-nettrmp40-apiplatform.eastsim.com/SSO/SyncData/GetPeole";
//		JSONObject paramOrgObj =new JSONObject();
//		paramOrgObj.put("companyId", null);
//		//加密的参数					
//		sysnOrgRet =  CommonHelper.YSYEntryPost(requestOrgUrl, System.currentTimeMillis(), paramOrgObj.toString());
//		System.out.println(sysnOrgRet.toJSONString());
		

		JSONObject sysnOrgRet2 = new JSONObject();//记录同步软件信息的状态
		String requestOrgUrl2 = "https://nettrmp40-ws.eastsim.com/simulation/addproject";
		JSONObject paramOrgObj2 =new JSONObject();
		paramOrgObj2.put("platformId", "ots-zthc");
		paramOrgObj2.put("projectId", "ots-zthc-project");
		paramOrgObj2.put("projectName", "ots-zthc-project");
		paramOrgObj2.put("projectVersion", "1.0.0");
		JSONArray itemArray2 = new JSONArray();
		JSONObject itemObj2  =  new JSONObject();
		itemObj2.put("itemId","gk-001");
		itemObj2.put("itemIndex","1");
		itemObj2.put("itemName","默认工况");
		itemArray2.add(itemObj2);
		paramOrgObj2.put("itemList", itemArray2);
		//加密的参数
		sysnOrgRet2 =  CommonHelper.YSYEntryPost(requestOrgUrl2, System.currentTimeMillis(), paramOrgObj2.toString());
		System.out.println(sysnOrgRet2.toJSONString());

		JSONObject sysnOrgRet = new JSONObject();//记录同步软件信息的状态
		String requestOrgUrl = "https://nettrmp40-ws.eastsim.com/simulation/addstudyrecord";
		JSONObject paramOrgObj =new JSONObject();
		paramOrgObj.put("itemId", "gk-001");
		paramOrgObj.put("score", 65);
		paramOrgObj.put("platformId", "ots-zthc");
		paramOrgObj.put("beginTime", "2025-01-22T03:55:40+08:00");
		paramOrgObj.put("endTime", "2025-01-22T04:08:28+08:00");
		paramOrgObj.put("projectId", "ots-zthc-project");
		paramOrgObj.put("username", "85019055");
		
		JSONObject itemObj  =  new JSONObject();
		itemObj.put("FinalScore",65);
		itemObj.put("Username","85019055");
		itemObj.put("ProjectName","ots-zthc-project");
		itemObj.put("Realname","莫日根");
		itemObj.put("ProjectId","ots-zthc-project");
		itemObj.put("ProjectVersion","1.0.0");
		itemObj.put("UserScore",65);
		itemObj.put("ProjectItemName","默认工况");
		itemObj.put("Id","f1cc2fdf-06c5-4719-8f8b-f004f8bc9e02");
		itemObj.put("TotalScore","100");
		itemObj.put("ProjectItemId","gk-001");
		itemObj.put("UseSecond",768);		
//		itemObj.put("ScoreGroupList",new JSONArray());		

		paramOrgObj.put("scoreDetail", itemObj);
 		
		//加密的参数
		sysnOrgRet =  CommonHelper.YSYEntryPost(requestOrgUrl, System.currentTimeMillis(), paramOrgObj.toString());
		System.out.println(sysnOrgRet.toJSONString());
		
		//验证免登录
//		String requestOrgUrl = "https://nettrmp40-api.eastsim.com/SSO/DirectAuthLogin/GetAuthInfo";
//		JSONObject paramOrgObj =new JSONObject();
//		paramOrgObj.put("token", "23146914-4551-4eca-9ea3-7715250f9f5a");
//		JSONObject sysnOrgRet =  CommonHelper.YSYEntryPost(requestOrgUrl, System.currentTimeMillis(), paramOrgObj.toString());
//		System.out.println(sysnOrgRet.toJSONString());
	}
	
	
}
