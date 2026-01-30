package com.supcon.otsWeb.server;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.*;
import com.supcon.commonResource.Dao.DistributionBase;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.organizeEntity.Employee;
import com.supcon.otsWeb.Domain.*;
import com.supcon.otsWeb.Entity.*;
import io.netty.util.Timeout;
import net.bytebuddy.implementation.bytecode.Throw;
import org.apache.commons.compress.archivers.sevenz.SevenZArchiveEntry;
import org.apache.commons.compress.archivers.sevenz.SevenZFile;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipFile;
import org.apache.commons.configuration.ConfigurationException;
import org.apache.commons.configuration.HierarchicalINIConfiguration;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.el.lang.ELArithmetic;
import org.apache.http.client.utils.URIUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLConnection;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import static com.supcon.commonResource.util.TokenUtil.getTokenUserId;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

@Component
public class OtsSimuServer{

	@Autowired
	private DistributionBase distributionMinio;

	@Autowired
	private OTSObjectDao otsObjectDao;

	@Autowired
	private SimilarTaskDao similarTaskDao;

	@Autowired
	private OtsSoftDao otsSoftDao;

	@Autowired
	private OTSBackDao otsBackDao;

	@Autowired
	private OTSTrainTemDao otsTrainTemDao;

	@Autowired
	private BaseDaoNoGenericsImp dao;
	private String filePath;

	private final Logger logger = LoggerFactory.getLogger(OtsSimuServer.class);

	private final ReentrantLock lock = new ReentrantLock();


	String osName = System.getProperty("os.name").toLowerCase();
	private String fengefu = osName.contains("win")?"\\":"/";


	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject deleteOTSObject(String id){
		OTSObject item = otsObjectDao.findById(id);
		distributionMinio.deleteFile(item.getFileId());
		otsObjectDao.delete(id);
		return new JSONObject();
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryOTSObjectList(HttpServletRequest request){
		if(request.getParameter("page").isEmpty()){
			return otsObjectDao.getPaginatedData(
					request.getParameter("projectName"));
		}else{
			return otsObjectDao.getPaginatedData(
				Integer.parseInt(request.getParameter("page")),
				Integer.parseInt(request.getParameter("rows")),
				request.getParameter("projectName"));
		}

	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject downloadOTSObject(String id, String dataType, HttpServletResponse response, String nextFilename) {
		// 导入工程使用
		try  {

			// unzip(GlobalInfo.getUploadPath() + item.getFileId(), GlobalInfo.getUploadPath() + destDir);
			// todo, 执行一键启动工具的命令，导入工程:  destDir+"\\save"
			String osName = System.getProperty("os.name").toLowerCase();
			String installPath = "";
			if(osName.contains("win")){
				// 注册表项路径
				String registryPath = "HKEY_LOCAL_MACHINE\\SOFTWARE\\WOW6432Node\\SUPCON\\VxOTS";
				// 要查询的值名称
				String valueName = "InstallDirectory";

				// 构建查询命令
				String command = "reg query " + registryPath + " -v " + valueName;

				// 执行命令
				Process process = Runtime.getRuntime().exec(command);

				// 读取命令输出
				BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
				String line;
				while ((line = reader.readLine()) != null) {
					if (line.contains(valueName)) {
						// 解析输出以获取安装路径
						String[] parts = line.split("\\s+");
						installPath = parts[parts.length - 1];
						System.out.println("Install Path: " + installPath);
					}
				}
				String param1 = GlobalInfo.getUploadPath() +  File.separator + "OTSObject" +  File.separator + nextFilename;
				String param2 = "webproject";
				// 检查进程是否存在
				String command2 = "VxSwitchTool.exe";
				if (isProcessRunning(command2)) {
					// 终止进程
					killProcess(command2);
				}

				// 创建 ProcessBuilder 实例
				String commandExe = installPath+  File.separator + "VxSwitchTool.exe";
				ProcessBuilder processBuilder = new ProcessBuilder(commandExe, param1, param2);
				// 启动进程
				Process process1 = processBuilder.start();

				// 读取进程输出
				BufferedReader reader1 = new BufferedReader(new InputStreamReader(process1.getInputStream()));
				String line1;
				while ((line1 = reader1.readLine()) != null) {
					System.out.println(line1);
				}

				// 等待进程结束并获取退出值
				try {
					process1.waitFor();
				} catch (InterruptedException e) {
					e.printStackTrace();
				}
			}
			else{
				installPath = "/opt/VxOTS/bin";
				String appProcessName = "VxSwitchTool.Desktop.dll";
				String pid = isProcessRunningLinux(appProcessName, logger);
				logger.info("进程pid = " + pid);
				if(pid != null){
					killProcessLinux(pid);
				}
				// 创建 ProcessBuilder 实例
				String param1 = GlobalInfo.getUploadPath() + File.separator + "OTSObject" + File.separator + nextFilename;
				String param2 = "webproject";
				String commandExe = installPath+ File.separator + "VxSwitchTool.Desktop.sh";
				logger.info("进程工程导入 = " + commandExe +"==="+ param1 +"==="+ param2);
				ProcessBuilder processBuilder = new ProcessBuilder(commandExe, param1, param2);
				processBuilder.directory(new File(installPath));
				Map<String, String> env = processBuilder.environment();
				env.put("DISPLAY", ":0.0");  // 设置 DISPLAY 环境变量
				logger.info("修改环境变量"+processBuilder.environment().get("DISPLAY"));
				// 启动进程
				Process process1 = processBuilder.start();
				InputStream is = process1.getInputStream();
				InputStream es = process1.getErrorStream();

				String output = new BufferedReader(new InputStreamReader(is))
						.lines().collect(Collectors.joining("\n"));
				String errorOutput = new BufferedReader(new InputStreamReader(es))
						.lines().collect(Collectors.joining("\n"));
				try {
					int exitCode = process1.waitFor();
					logger.info("Process finished with exit code: " + exitCode);
					logger.info("Process output: " + output);
					logger.error("Process error output: " + errorOutput);
				} catch (InterruptedException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}
//			lock.unlock();
			return OperResult.CreateResult(OperResult.Success);
			//删除本地压缩包
			// destinationFile.delete();
		} catch (IOException e) {
			e.printStackTrace();
//			lock.unlock();
		}
		return OperResult.CreateResult(OperResult.Failed);

	}
	private static void killProcessLinux(String pid) throws IOException {
		try {
			// 使用kill命令关闭进程
			Process killProcess = Runtime.getRuntime().exec("kill -9 " + pid);
			killProcess.waitFor();
			System.out.println("Process " + pid + " terminated.");
		} catch (IOException | InterruptedException e) {
			e.printStackTrace();
		}
	}
	private static String isProcessRunningLinux(String processName, Logger logger) throws IOException {
		try {
			// 使用ps命令列出所有进程
//			Process process = Runtime.getRuntime().exec("ps aux | grep " + processName);
			Process process = Runtime.getRuntime().exec(new String[] {"/bin/bash", "-c", "ps aux | grep " + processName + " | grep -v grep"});
			try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
				String line;
				while ((line = reader.readLine()) != null) {
					logger.info("每一行获取的进程数据"+line);
					if (line.contains(processName)) {
						String[] parts = line.trim().split( "\\s+");
						logger.info("每一行获取的进程数据"+parts.toString());
						String pid = parts[1];
						return pid;
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject uploadOTSObject(MultipartFile file, HttpServletRequest request) throws IllegalStateException, IOException, ConfigurationException, ConfigurationException {
		//lock只有在当前线程可以被释放
		boolean locked = false;
		try{
			if(file != null){
				if(!lock.tryLock()){
					JSONObject resData = new JSONObject();
					resData.put("code", "500");
					resData.put("param", "有用户使用中，暂时无法导入。");
					return resData;
				}
				locked=true;
				OTSObject row = new OTSObject();

				LocalDateTime now = LocalDateTime.now();
				DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
				row.setUpdateTime(now.format(formatter));
				String fileName = file.getOriginalFilename();
				row.setFileName(fileName);
				String newFileName = UUID.randomUUID() + "";
				String filePath = File.separator + "OTSObject" +File.separator + newFileName +".zip";// 相对路径
				System.out.println("File.separator"+File.separator);
				System.out.println("上传路径filePath"+filePath);
				String fileId = distributionMinio.upload(file, filePath);
				row.setFileId(fileId);

				String destDir = File.separator + "OTSObject" + File.separator + newFileName;
				System.out.println("destDir"+destDir);
				unzip(GlobalInfo.getUploadPath() + fileId, GlobalInfo.getUploadPath() + destDir, java.nio.charset.Charset.forName("GBK"));

				if(!osName.contains("win")){
					try {
						ProcessBuilder pb = new ProcessBuilder("chmod", "-R",  "777", GlobalInfo.getUploadPath() + destDir);
						Process process = pb.start();
						int exitCode = process.waitFor();
						if (exitCode == 0) {
							logger.info("目录权限修改成功");
						} else {
							logger.info("目录权限修改失败");
						}
					} catch (Exception e) {
						logger.info("修改报错"+e.getMessage());
						e.printStackTrace();
					}
				}

				//科目字段【】，
				String subList = null;
				row.setSubjectTree(subList);
				File parentDir = new File(GlobalInfo.getUploadPath() + destDir);
				//文件夹名称，但是和里面名称不一样
				String nextFilename = "";
				if (!(!parentDir.exists() || !parentDir.isDirectory())) {
					File[] files = parentDir.listFiles();
					nextFilename = files.length>0 ?files[0].getName():"";
				}
				//工程目录
				String objectPath = GlobalInfo.getUploadPath() + File.separator+"OTSObject" +File.separator+ newFileName + File.separator + nextFilename +File.separator;
				//读取工程信息
				String iniFile = objectPath + "backup.ini";
				File backFile = new File(iniFile);
				if(!backFile.exists()){
					lock.unlock();
					distributionMinio.deleteFile(fileId);
					JSONObject resData = new JSONObject();
					resData.put("code", "500");
					resData.put("param", "上传的工程文件不正确！");
					return resData;
				}
				HierarchicalINIConfiguration iniConfig = new HierarchicalINIConfiguration();
				FileInputStream fis = new FileInputStream(iniFile);
				iniConfig.load(new InputStreamReader(fis, java.nio.charset.Charset.forName("GBK")));
				String factory = iniConfig.getString("Backup.Factory");
				row.setFactoryName(factory);
				String switchVal = iniConfig.getString("Backup.Switch");
				String OTSDBPath = iniConfig.getString("Backup.OTSDB");
				iniConfig.clear();
				fis.close();
				String[] arr = switchVal.split("[/\\\\]");
				//读取switch的ini文件，获取ots工程名和hmi工程名
				String switchFile = GlobalInfo.getUploadPath() + File.separator + "OTSObject" + File.separator + newFileName + File.separator + nextFilename + File.separator + arr[0] + File.separator + arr[1];
				HierarchicalINIConfiguration switchConfig = new HierarchicalINIConfiguration();
				FileInputStream switchFis = new FileInputStream(switchFile);
				switchConfig.load(new InputStreamReader(switchFis, java.nio.charset.Charset.forName("GBK")));
				String projectName = switchConfig.getString("Project.Name");
				if(otsObjectDao.hasData(projectName)){
					distributionMinio.deleteFile(fileId);
					JSONObject resData = new JSONObject();
					resData.put("code", "500");
					resData.put("param", "工程已存在，请不要重复上传！");
					return resData;
				}
				row.setProjectName(projectName);
				row.setProjectDesc(switchConfig.getString("Project.Desc"));
				row.setOtsName(switchConfig.getString("Config.OTSProject"));
				row.setHmiName(switchConfig.getString("Config.HMIProject"));
				switchFis.close();
				switchConfig.clear();
				//读取SCC工程科目
				//防止工程压缩包文件名修改，这里做特别处理
				String[] otsdbList = OTSDBPath.split("[/\\\\]");
				String dbPath = objectPath + "ots_db" + File.separator + otsdbList[1];
				String[] otspaths = otsdbList[1].split("\\.");
				logger.info("dbpath=="+dbPath);
				try {
					extract7z(dbPath, objectPath + "ots_db" + File.separator + "db");
					String listSub = querySCCData(objectPath + "ots_db" + File.separator + "db" + File.separator + otspaths[0] + ".SCC");
					row.setSubjectTree(listSub);
				} catch (Exception e) {
					System.err.println("Error during extraction: " + e.getMessage());
					logger.info("读取数据失败=="+e.getMessage());
					e.printStackTrace();
				}

				row.setHasUsed(0);
				otsObjectDao.save(row);

//				JSONObject respon = downloadOTSObject(row.getId(), "OTS", null, newFileName+File.separator+nextFilename);
				lock.unlock();
				//删除解压后文件
				deleteDirectory(Paths.get(GlobalInfo.getUploadPath() + destDir));
				return OperResult.CreateResult(OperResult.Success);
			}
		} catch (IOException e) {
			e.printStackTrace();
			System.out.println("上传错误: " + e.getMessage());
		}finally {
			if (locked && lock.isHeldByCurrentThread()) {
				lock.unlock();
			}
		}
		JSONObject resData = new JSONObject();
		resData.put("code", "500");
		resData.put("param", "上传的工程文件不正确！");
		return resData;
	}
	public static void deleteDirectory(Path path) throws IOException {
		Files.walkFileTree(path, new SimpleFileVisitor<Path>() {
			@Override
			public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
				Files.delete(file);
				return FileVisitResult.CONTINUE;
			}

			@Override
			public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
				Files.delete(dir);
				return FileVisitResult.CONTINUE;
			}
		});
	}
	public static void unzip(String zipFilePath, String destDir) throws IOException {
		File dir = new File(destDir);
		// Create output directory if it doesn't exist
		if (!dir.exists()) dir.mkdirs();
		try (FileInputStream fis = new FileInputStream(zipFilePath);
			 ZipInputStream zis = new ZipInputStream(fis)) {
			ZipEntry zipEntry = zis.getNextEntry();
			if (zipEntry == null) {
				System.out.println("No entries found in the ZIP file.");
			}

			while (zipEntry != null) {
				String filePath = destDir + File.separator + zipEntry.getName();
				if (!zipEntry.isDirectory()) {
					// If the entry is a file, extract it
					extractFile(zis, filePath);
				} else {
					// If the entry is a directory, make the directory
					File dirEntry = new File(filePath);
					dirEntry.mkdirs();
				}
				// Move to the next entry
				zipEntry = zis.getNextEntry();
			}
			zis.closeEntry();
			zis.close();
			fis.close();
		} catch (IOException e) {
			e.printStackTrace();
			System.out.println("上传错误"+e);
		}

	}
	public static void unzip(String zipFilePath, String destDir, Charset charset) throws IOException {
		File dir = new File(destDir);
		System.out.println("");
		if (!dir.exists()) {
			dir.mkdirs();
		}
		try (ZipFile zipFile = new ZipFile(new File(zipFilePath), charset.name())) {
			Enumeration<ZipArchiveEntry> entries = zipFile.getEntries();
			while (entries.hasMoreElements()) {
				ZipArchiveEntry entry = entries.nextElement();
				String filePath = destDir + File.separator + entry.getName();
				System.out.println("filePath"+filePath);
				File outFile = new File(filePath);
				if (entry.isDirectory()) {
					outFile.mkdirs();
				} else {
					// 确保父目录存在
					File parent = outFile.getParentFile();
					if (!parent.exists()) {
						parent.mkdirs();
					}
					try (InputStream is = zipFile.getInputStream(entry);
						 FileOutputStream fos = new FileOutputStream(outFile)) {
						byte[] buffer = new byte[8192];
						int len;
						while ((len = is.read(buffer)) != -1) {
							fos.write(buffer, 0, len);
						}
					}
				}
			}
		}catch (IOException e) {
			e.printStackTrace();
			System.out.println("上传错误"+e);
		}
	}
	public void extract7z(String sevenZFilePath, String destDir) {
		File dir = new File(destDir);
		if (!dir.exists()) {
			dir.mkdirs();
		}

		try (SevenZFile sevenZFile = new SevenZFile(new File(sevenZFilePath))) {
			SevenZArchiveEntry entry;
			while ((entry = sevenZFile.getNextEntry()) != null) {
				System.out.println("Processing entry: " + entry.getName());
				String filePath = destDir + File.separator + entry.getName();
				File outFile = new File(filePath);
				if (entry.isDirectory()) {
					outFile.mkdirs();
				} else {
					// 确保父目录存在
					File parent = outFile.getParentFile();
					if (!parent.exists()) {
						parent.mkdirs();
					}
					try (FileOutputStream fos = new FileOutputStream(outFile)) {
						byte[] buffer = new byte[8192];
						int len;
						while ((len = sevenZFile.read(buffer)) > 0) {
							fos.write(buffer, 0, len);
						}
					}
				}
			}
		} catch (IOException e) {
			System.err.println("I/O error occurred: " + e.getMessage());
			logger.info("解压错误=="+e.getMessage());
			e.printStackTrace();
		} catch (Exception e) {
			System.err.println("Unexpected error occurred: " + e.getMessage());
			logger.info("解压错误=="+e.getMessage());
			e.printStackTrace();
		}
	}

	//读取SCC数据库
	public String querySCCData(String SCCPath){
		//D:\OTSWeb\Data\OTSObject\374b6a23-129f-4de1-b4bf-2190e5560045\加热炉\ots_db\加热炉\加热炉.SCC
		File file = new File(SCCPath);
		if (!file.exists()) {
			logger.info("文件不存在");
		}
		logger.info("SCCPath=="+SCCPath);
		if(!osName.contains("win")){
			try {
				String parentDbPath = file.getParentFile().getAbsolutePath();
				ProcessBuilder pb = new ProcessBuilder("chmod", "-R", "777", parentDbPath);
				Process process = pb.start();
				int exitCode = process.waitFor();
				if (exitCode == 0) {
					logger.info("权限修改成功");
				} else {
					logger.info("权限修改失败");
				}
			} catch (Exception e) {
				logger.info("修改报错"+e.getMessage());
				e.printStackTrace();
			}
		}

		String url = "jdbc:firebirdsql:127.0.0.1/3100:" + SCCPath + "?CHARSET=UTF8";
		String user = "supconadmin";
		String password = "supcon";
		JSONArray subjectArray = new JSONArray();
		ResultSet resultSet = null;
		Statement statement = null;
		Connection connection = null;
		try {
			// 加载 Firebird JDBC 驱动
			Class.forName("org.firebirdsql.jdbc.FBDriver");

			// 建立连接
			connection = DriverManager.getConnection(url, user, password);

			// 创建语句
			statement = connection.createStatement();

			String queryGroup = "Select ID FROM SUBJECTGROUPNODE";
			ResultSet resultGroup = statement.executeQuery(queryGroup);
			List<String> groupData = new ArrayList<>();
			while(resultGroup.next()){
				byte[] bytes = resultGroup.getBytes("ID");
				String id = new String(bytes, "GBK"); // 使用 GBK 编码手动转换
				groupData.add(id);
			}
			// 执行查询
			String querySql = "SELECT d.* FROM diagramnode d JOIN project p ON d.DIAGRAMNODEID = p.ID WHERE p.ID = ( SELECT FIRST 1 ID FROM project ORDER BY ID) ORDER BY DIAGRAMNODEINDEX";
			resultSet = statement.executeQuery(querySql);
			// 处理结果集
			while (resultSet.next()) {
				byte[] bytes = resultSet.getBytes("NAME");
				String name = new String(bytes, "GBK"); // 使用 GBK 编码手动转换
				logger.info("读取数据=="+name);
				String groupid =resultSet.getString("ID");
				if(groupData.contains(groupid)){
					String queryGroupArray = "Select g.* FROM diagramnode g WHERE g.SUBJECTGROUPID ='"+groupid+"'";
					ResultSet resultGroupArray = statement.executeQuery(queryGroupArray);
					JSONArray groupList = new JSONArray();
					while (resultGroupArray.next()) {
						byte[] groupBytes  = resultGroupArray.getBytes("NAME"); // 获取 NAME 列的值
						String groupName = new String(groupBytes, "GBK");
						String subjectId =resultGroupArray.getString("ID");
						JSONObject nameObj = new JSONObject();
						nameObj.put("label", groupName);
						nameObj.put("value", subjectId);
						groupList.add(nameObj); // 添加到列表中
					}
					// 创建 JSONObject
					JSONObject nameObj = new JSONObject();
					nameObj.put("label", name);
					nameObj.put("value", groupid);
					nameObj.put("children", groupList);
					subjectArray.add(nameObj);
				}
				else {
					JSONObject nameObj = new JSONObject();
					nameObj.put("label", name);
					nameObj.put("value", groupid);
					subjectArray.add(nameObj);
				}
			}


		} catch (Exception e) {
			logger.info("读取失败=="+e.getMessage());
			e.printStackTrace();
		} finally {
			// 关闭资源
			try {
				if (resultSet != null) resultSet.close();
				if (statement != null) statement.close();
				if (connection != null) connection.close();
			} catch (Exception e) {
				logger.error("Error closing resources: ", e);
			}
		}
		return subjectArray.toString();
	}
	private static boolean isProcessRunning(String processName) throws IOException {
		Process process = Runtime.getRuntime().exec("tasklist");
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
			String line;
			while ((line = reader.readLine()) != null) {
				if (line.contains(processName)) {
					return true;
				}
			}
		}
		return false;
	}

	private static void killProcess(String processName) throws IOException {
		try {
			// 执行命令以终止进程
			Runtime.getRuntime().exec("taskkill /F /IM " + processName);

			// 等待进程终止
			while (isProcessRunning(processName)) {
				Thread.sleep(100); // 等待100毫秒
			}

			System.out.println(processName + " has been terminated.");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public ResponseEntity<byte[]> uploadOTSStream(String id) throws IOException {
		OTSObject item = otsObjectDao.findById(id);
		File file = distributionMinio.download(item.getFileId());
		String fileName = file.getName();
		HttpHeaders headers = new HttpHeaders();
		if(!file.exists()) {
			return null;
		}

		headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);

		headers.setContentDispositionFormData("attachment", new String(fileName.getBytes("utf-8"), "ISO8859-1"));

		return new ResponseEntity<byte[]>(FileUtils.readFileToByteArray(file),headers, HttpStatus.CREATED);
	}
	private static void extractFile(ZipInputStream zis, String filePath) throws IOException {
		BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(filePath));
		byte[] bytesIn = new byte[4096];
		int read;
		while ((read = zis.read(bytesIn)) != -1) {
			bos.write(bytesIn, 0, read);
		}
		bos.close();
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addSimilarTask(String name, String templateId,
									 HttpServletRequest request) throws IllegalStateException, IOException{
		SimilarTask row = null;
		if (request.getParameter("taskId") == null || request.getParameter("taskId").isEmpty()){
			otsTrainTemDao.updateHasUsed(templateId, "add");
			row = new SimilarTask();
			if(similarTaskDao.hasData(name)){
				JSONObject resData = new JSONObject();
				resData.put("code", "500");
				resData.put("param", "任务名重复，请重新输入！");
				return resData;
			}
		}else{
			row = similarTaskDao.findById(request.getParameter("taskId"));
			if (row == null) {
				// 如果没查到，可以考虑创建对象或者抛异常
				return OperResult.CreateResult(OperResult.Failed, "未找到对应任务");
			}
			if(!row.getName().equals(name) && similarTaskDao.hasData(name)){
				JSONObject resData = new JSONObject();
				resData.put("code", "500");
				resData.put("param", "任务名重复，请重新输入！");
				return resData;
			}
			if(!row.getTemplateId().equals(templateId)){
				otsTrainTemDao.updateHasUsed(templateId, "add");
				otsTrainTemDao.updateHasUsed(row.getTemplateId(), "delete");
			}
		}

		LocalDateTime now = LocalDateTime.now();
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
		row.setUpdateTime(now.format(formatter));
		row.setName(name);
		row.setTemplateId(templateId);
		row.setOtsProjectId(request.getParameter("otsProjectId"));
		row.setCategoryType(request.getParameter("categoryType"));
		row.setStopTime(request.getParameter("stopTime"));
		row.setSubject(request.getParameter("subject"));
		row.setSubjectName(request.getParameter("subjectName"));
		row.setSessions(request.getParameter("Sessions"));
		row.setTipTime(Integer.parseInt(request.getParameter("tipTime")));
		row.setExamTime(Integer.parseInt(request.getParameter("examTime")));
		row.setRetakes(Integer.parseInt(request.getParameter("retakes")));
		row.setCanChangeKM(Objects.equals(request.getParameter("canChangeKM"), "true"));
		row.setCanLoadSnapshot(Objects.equals(request.getParameter("canLoadSnapshot"), "true"));
		row.setSeeRate(Objects.equals(request.getParameter("seeRate"), "true"));
		row.setProjectDesc(request.getParameter("desc"));
		row.setEmployeeNames(request.getParameter("exployeeNames"));
		if (request.getParameter("taskId") == null || request.getParameter("taskId").isEmpty()){
			similarTaskDao.save(row);
		}else{
			similarTaskDao.update(row);
		}

		return OperResult.CreateResult(OperResult.Success);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject deleteSimilarTask(String id, String templateId){
		otsTrainTemDao.updateHasUsed(templateId, "delete");
		similarTaskDao.delete(id);
		return new JSONObject();
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject querySimilarTask(HttpServletRequest request){
		JSONObject data = similarTaskDao.getPaginatedData(
				Integer.parseInt(request.getParameter("page")),
				Integer.parseInt(request.getParameter("rows")),
				request.getParameter("name"),
				request.getParameter("forStudent"));
		return data;
	}


	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addOTSTrainTemplate(HttpServletRequest request) throws IllegalStateException, IOException{
		try {
			OTSTrainTem row = null;
			String taskName = request.getParameter("name");
			if(request.getParameter("id") == null || request.getParameter("id").isEmpty()){
				row = new OTSTrainTem();
				if(otsTrainTemDao.hasData(taskName)){
					JSONObject resData = new JSONObject();
					resData.put("code", "500");
					resData.put("param", "当前模板名称已存在！");
					return resData;
				}
			}else{
				row = otsTrainTemDao.findById(request.getParameter("id"));
				if(!row.getName().equals(taskName) && otsTrainTemDao.hasData(taskName)){
					JSONObject resData = new JSONObject();
					resData.put("code", "500");
					resData.put("param", "当前模板名称已存在！");
					return resData;
				}
			}
			row.getEmployeeSet().clear();
			if (StringUtils.isNotBlank(request.getParameter("employeeIds"))) {
				JSONArray ary = JSONArray.parseArray(request.getParameter("employeeIds"));
				if (ary != null && !ary.isEmpty()) {
					for (int i = 0; i < ary.size(); i++) {
						Employee employee = dao.findById(ary.getString(i), Employee.class);
						if (row.getEmployeeSet().contains(employee)) {
							//return OperResult.CreateResult(OperResult.Failed, employee.getName() + LangHelper.getMessage("auto_1441"));
						}else {
							row.getEmployeeSet().add(employee);
						}
					}
				}
			}

			String otsProjectId = request.getParameter("otsProject");
			if(request.getParameter("id") == null || request.getParameter("id").isEmpty()){
				otsObjectDao.updateHasUsed(otsProjectId, "add");
			}else{
				if(!row.getOtsProject().equals(otsProjectId)){
					otsObjectDao.updateHasUsed(otsProjectId, "add");
					otsObjectDao.updateHasUsed(row.getOtsProject(), "delete");
				}
			}
			row.setCategoryType(request.getParameter("categoryType"));
			row.setName(taskName);
			row.setIsLoadgk(Objects.equals(request.getParameter("isLoadgk"), "true"));
			row.setCheckClass(Objects.equals(request.getParameter("checkClass"), "true"));
			row.setSeeRate(Objects.equals(request.getParameter("seeRate"), "true"));
			row.setExamTime(Integer.parseInt(request.getParameter("examTime")));
			row.setTipTime(Integer.parseInt(request.getParameter("tipTime")));
			row.setSubject(request.getParameter("subject"));
			row.setSubjectName(request.getParameter("subjectName"));
			if(request.getParameter("categoryType").equals("1")){
				row.setRetakes(Integer.parseInt(request.getParameter("retakes")));
			}else{
				row.setRetakes(0);
			}

			row.setOtsProject(otsProjectId);

			if(request.getParameter("id") == null){
				row.setHasUsed(0);
				otsTrainTemDao.save(row);
			}else{
				otsTrainTemDao.update(row);
			}
			return OperResult.CreateResult(OperResult.Success);
		} catch (Exception e) {
			System.out.println("addOTSTrainTemplate报错"+e);
			return OperResult.CreateResult(OperResult.Failed);
		}
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject deleteOTSTrainTemplate(String id, String otsProjectId){
		try{
			otsObjectDao.updateHasUsed(otsProjectId, "delete");
			OTSTrainTem otsTrainTem = otsTrainTemDao.findById(id);
			otsTrainTem.getEmployeeSet().clear();
			otsTrainTemDao.delete(id);
			return OperResult.CreateResult(OperResult.Success);
		}catch(Exception e){
			return OperResult.CreateResult(OperResult.Failed);
		}
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject deleteOTSTrainTemplateMember(HttpServletRequest request) {
		OTSTrainTem otsTrainTem = dao.findById(request.getParameter("id"), OTSTrainTem.class);
		JSONArray ary = JSONArray.parseArray(request.getParameter("employeeIds"));
		for (int i = 0; i < ary.size(); i++) {
			Employee employee = dao.findById(ary.getString(i), Employee.class);
			if (!otsTrainTem.getEmployeeSet().contains(employee)) {
				return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_1763") + ": " +
						employee.getName() + LangHelper.getMessage("auto_680"));
			}
			otsTrainTem.getEmployeeSet().remove(employee);
		}

		return OperResult.CreateResult(OperResult.Success);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryOTSTrainTemplate(HttpServletRequest request){
        return otsTrainTemDao.getPaginatedData(
				Integer.parseInt(request.getParameter("page")),
				Integer.parseInt(request.getParameter("rows")),
				request.getParameter("name"));
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryInstallSoftware(HttpServletRequest request){
        return otsSoftDao.getPaginatedData();
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject uploadInstallFile(MultipartFile file, String type) throws IllegalStateException, IOException{
		if(file != null){
			OTSSoftware row = new OTSSoftware();

			LocalDateTime now = LocalDateTime.now();
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
			row.setUpdateTime(now.format(formatter));

			String filePath = "/OTSInstall/" + UUID.randomUUID().toString() + ".zip";// 相对路径
			String fileName = file.getOriginalFilename();
			row.setSoftName(fileName);
			String fileId = distributionMinio.upload(file, filePath);
			row.setSoftId(fileId);
			row.setSoftType(type);
			otsSoftDao.save(row);
			return OperResult.CreateResult(OperResult.Success);
		}
		return OperResult.CreateResult(OperResult.Failed);
	}

	// 判断所有分片是否都已上传完整
	private boolean allChunksPresent(File dir, int totalChunks) {
		for (int i = 0; i < totalChunks; i++) {
			File chunkFile = new File(dir, String.valueOf(i));
			if (!chunkFile.exists()) {
				return false;
			}
		}
		return true;
	}

	// 将分片依次合并为最终文件
	private void mergeChunks(File chunkDir, File mergedFile, int totalChunks) throws IOException {
		try (BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(mergedFile))) {
			for (int i = 0; i < totalChunks; i++) {
				File chunkFile = new File(chunkDir, String.valueOf(i));
				try (BufferedInputStream bis = new BufferedInputStream(new FileInputStream(chunkFile))) {
					byte[] buffer = new byte[1024 * 1024 * 2];
					int len;
					while ((len = bis.read(buffer)) != -1) {
						bos.write(buffer, 0, len);
					}
				}
			}
		}
	}

	// 递归删除目录
	private void deleteDir(File dir) {
		if (dir.isDirectory()) {
			File[] children = dir.listFiles();
			if (children != null) {
				for (File f : children) {
					deleteDir(f);
				}
			}
		}
		dir.delete();
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject uploadInstallFile(MultipartFile file, String type, String fileName, Integer chunkIndex, Integer totalChunks, String fileId, HttpServletRequest request) throws IllegalStateException, IOException{
		if(file != null){
			// 1. 创建用于存放分片的目录：chunkTempDir/fileName/
			File chunkDir = new File(GlobalInfo.getUploadPath() + File.separator + "OTSInstall" + File.separator + fileId);
			String fileType = fileName.substring(fileName.lastIndexOf("."));
			if (!chunkDir.exists()) {
				chunkDir.mkdirs();
			}
			// 2. 保存当前的分片文件，命名为chunkIndex，方便排序合并
			File chunkFile = new File(chunkDir, String.valueOf(chunkIndex));
			file.transferTo(chunkFile);

			// 3. 检查所有分片是否上传完整
			if (allChunksPresent(chunkDir, totalChunks)) {
				// 4. 合并所有分片为最终zip文件
				File finalFile = new File(GlobalInfo.getUploadPath() + File.separator + "OTSInstall", fileId+fileType);
				if (!finalFile.getParentFile().exists()) {
					finalFile.getParentFile().mkdirs();
				}

				mergeChunks(chunkDir, finalFile, totalChunks);

				// 5. 删除临时分片文件夹
				deleteDir(chunkDir);

				System.out.println("zip包文件合并完成，路径：" + finalFile.getAbsolutePath());
				OTSSoftware row = new OTSSoftware();
				LocalDateTime now = LocalDateTime.now();
				DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
				row.setUpdateTime(now.format(formatter));
				row.setSoftName(fileName);
				row.setSoftId(File.separator + "OTSInstall" + File.separator + fileId + fileType);
				row.setSoftType(type);
				otsSoftDao.save(row);
			}
			return OperResult.CreateResult(OperResult.Success);
		}
		return OperResult.CreateResult(OperResult.Failed);
	}


	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject 	deleteInstallFile(String id, String softId) throws IllegalStateException, IOException{
		distributionMinio.deleteFile(softId);
		otsSoftDao.delete(id);
		return OperResult.CreateResult(OperResult.Success);
	}

	public ResponseEntity<byte[]> downloadOtsSoftware(String id, String fileName) throws IOException{
		File file = distributionMinio.download(id);
		HttpHeaders headers = new HttpHeaders();
		if(!file.exists() || file == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
		}

		String mimeType = URLConnection.guessContentTypeFromName(file.getName());
		if (mimeType == null) {
			// 如果无法判断，则设置为默认的二进制流
			mimeType = "application/octet-stream";
		}
		headers.setContentType(MediaType.parseMediaType(mimeType));
//		headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);

		headers.setContentDispositionFormData("attachment", new String(fileName.getBytes("utf-8"), "ISO8859-1"));

		headers.setContentLength(file.length());
		headers.add("X-Content-Type-Options", "nosniff");
		try {
			byte[] fileBytes = FileUtils.readFileToByteArray(file);
			return new ResponseEntity<>(fileBytes, headers, HttpStatus.OK);
		} catch (IOException e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
		}
	}

	public ResponseEntity<InputStreamResource> getDownloadOtsSoftware(HttpServletRequest request) throws IOException {
		String id = request.getParameter("id");
		String fileName = request.getParameter("fileName");
		File file = distributionMinio.download(id);

		if (file == null || !file.exists()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
		}

		String mimeType = URLConnection.guessContentTypeFromName(file.getName());
		if (mimeType == null) {
			mimeType = "application/octet-stream";
		}

		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.parseMediaType(mimeType));
		//提示浏览器下载文件
		headers.setContentDispositionFormData("attachment", new String(fileName.getBytes("utf-8"), "ISO8859-1"));
		headers.setContentLength(file.length());
		headers.add("X-Content-Type-Options", "nosniff");

		try {
			InputStreamResource resource = new InputStreamResource(new FileInputStream(file));
			return ResponseEntity.ok()
					.headers(headers)
					.body(resource);
		} catch (IOException e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
		}
	}


	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject uploadOTSBack(MultipartFile file, HttpServletRequest request) throws IllegalStateException, IOException{
		if(file != null){
			OTSBack row = new OTSBack();

			LocalDateTime now = LocalDateTime.now();
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
			row.setUpdateTime(now.format(formatter));
			String fileName = file.getOriginalFilename();
			String filePath = "/OTSBack/" + fileName + UUID.randomUUID().toString();// 相对路径
			row.setFileName(fileName);
			String fileId = distributionMinio.upload(file, filePath);
			row.setFileId(fileId);
			otsBackDao.save(row);
			return OperResult.CreateResult(OperResult.Success);
		}
		return OperResult.CreateResult(OperResult.Failed);
	}


	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject deleteOTSBack(String id){
		OTSBack item = otsBackDao.findById(id);
		distributionMinio.deleteFile(item.getFileId());
		otsBackDao.delete(id);
		return new JSONObject();
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryOTSBack(HttpServletRequest request){
		JSONObject data = otsBackDao.getPaginatedData(
				Integer.parseInt(request.getParameter("page")),
				Integer.parseInt(request.getParameter("rows")));
		return data;
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject downloadOTSBack(String id) throws IOException{
		File file = distributionMinio.download(id);
		return new JSONObject();
	}
}
