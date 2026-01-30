package com.supcon.trainPano.Service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.authorityObj.Entity.Authority;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.DistributionBase;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.GlobleCodeMsg;
import com.supcon.commonResource.Entity.enumClass.FileDirectory_Enum;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.TableHelper;
import com.supcon.commonResource.util.DistributionBaseMgr;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Dao.PanoNodeDao;
import com.supcon.trainWeb.Dao.PanoSceneDao;
import com.supcon.trainWeb.Dao.PanoramicTrainDao;
import com.supcon.trainWeb.Entity.Course;
import com.supcon.trainWeb.Entity.PanoNode;
import com.supcon.trainWeb.Entity.PanoScene;
import com.supcon.trainWeb.Entity.PanoTrainRepository;
import com.supcon.trainWeb.Entity.PanoramicTrain;
import com.supcon.trainWeb.Entity.PanoramicTrainAnswer;
import com.supcon.trainWeb.Entity.TrainState;
import com.supcon.trainWeb.Entity.enumClass.TrainAuthorityCode;
import org.apache.maven.shared.utils.StringUtils;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 全景实训service
 * @author lijiaxin
 * @date 2023年2月14日
 *
 */
@Service
public class PanoPracticeService {

	@Autowired
	private PanoramicTrainDao panoramicTrainDao;
	@Autowired
	private PanoSceneDao panoSceneDao;
	@Autowired
	private PanoNodeDao panoNodeDao;
	@Autowired
	public BaseDaoNoGenericsImp dao;
	@Autowired
	private DistributionBase distributionBase;

	private final Logger logger = LoggerFactory.getLogger(PanoPracticeService.class);

	private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

	private static DecimalFormat df = new DecimalFormat("0.00");
	
	@Autowired
	private IMediator mediator;

	public IMediator getMediator() {
		return mediator;
	}
	public void setMediator(IMediator vxOtsServer) {
		this.mediator = vxOtsServer;
	}
	
	/**
	 * 创建全景实训
	 * @param panoramicTrain
	 * @param fromFile
	 * @return 
	 * @throws Exception
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addPanoPractice(PanoramicTrain panoramicTrain, MultipartFile[] fromFile) throws Exception {
		List<PanoScene> panoScenes = panoramicTrain.getPanoScenes();
		panoramicTrain.setCreater( dao.findById(GlobalInfo.getUserInfo(),Employee.class ));
		panoramicTrain.setCreateTime(new Date());
		if(fromFile != null) {
			int order = 1;
			for(MultipartFile file : fromFile) {
				// 原始文件名
				String fileName = file.getOriginalFilename();
				// 文件后缀
				String fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());
				// 设置文件上传路径
				String filePath = "/" + FileDirectory_Enum.panoramicPicPath + "/" + UUID.randomUUID().toString() + fileSuffix;// 相对路径
				try {
					// 写入到文件
					DistributionBaseMgr.upload(file, filePath);
					logger.info(LangHelper.getMessage("x_0164") + "->" + filePath);
					PanoScene panoScene = new PanoScene();
					panoScene.setImgServerPath(filePath);
					panoScene.setSequence(order);
					panoSceneDao.save(panoScene);
					order++;
					panoScenes.add(panoScene);
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		}
		panoramicTrain.setIsPart(false);
		panoramicTrain.setPanoScenes(panoScenes);
	    panoramicTrain.setCode(GlobleCodeMsg.getInstance().getMaxPanoTrainStr(dao,dao.getSession()));
		panoramicTrainDao.save(panoramicTrain);
		
		return OperResult.CreateResult(OperResult.Success);
	}
	
	/**
	 * 修改实训
	 * @param panoramicTrain
	 * @param fromFile
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject updatePanoPractice(PanoramicTrain panoramicTrain, MultipartFile[] fromFile) {
		PanoramicTrain oldTrain = new PanoramicTrain();
		if(StringUtils.isNotBlank(panoramicTrain.getId()) && panoramicTrainDao.findById(panoramicTrain.getId()) != null) {
			oldTrain = panoramicTrainDao.findById(panoramicTrain.getId());
			// 实训名称
			if(StringUtils.isNotBlank(panoramicTrain.getName())) {
				oldTrain.setName(panoramicTrain.getName());
			}
			if(panoramicTrain.getSiteStation()!=null) {
				oldTrain.setSiteStation(panoramicTrain.getSiteStation());
			}
			List<PanoScene> oldScenes = oldTrain.getPanoScenes();
			// 旧图片顺序
			if(panoramicTrain.getSceneSortArray() != null && StringUtils.isNotBlank(panoramicTrain.getSceneSortArray())) {
				List<Map> list = JSONArray.parseArray(panoramicTrain.getSceneSortArray(), Map.class);
				for(Map map : list) {
					for(PanoScene panoScene : oldScenes) {
						if(panoScene.getId().equals(map.get("id"))) {
							panoScene.setSequence(Integer.parseInt(map.get("sequence").toString()));
							panoSceneDao.update(panoScene);
							break;
						}
					}
				}
			}
			// 新图片顺序
			if(fromFile != null && fromFile.length > 0 && !panoramicTrain.getFileSortArray().isEmpty()) {
				List<Integer> fileSortArray = panoramicTrain.getFileSortArray();
				List<PanoScene> newScenes = new ArrayList<>();
				newScenes.addAll(oldScenes);
				int i = 0;
				for(MultipartFile file : fromFile) {
					// 原始文件名
					String fileName = file.getOriginalFilename();
					// 文件后缀
					String fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());
					// 设置文件上传路径
					String filePath = "/" + FileDirectory_Enum.panoramicPicPath + "/" + UUID.randomUUID().toString() + fileSuffix;// 相对路径
					try {
						// 写入到文件
						DistributionBaseMgr.upload(file, filePath);
						logger.info(LangHelper.getMessage("x_0164") + "->" + filePath);
						PanoScene panoScene = new PanoScene();
						panoScene.setImgServerPath(filePath);
						panoScene.setSequence(panoramicTrain.getFileSortArray().get(i));
						newScenes.add(panoScene);
						i++;
						panoSceneDao.save(panoScene);
					} catch (IOException e) {
						e.printStackTrace();
					}
				}
				oldTrain.setPanoScenes(newScenes);
			}
			
			panoramicTrainDao.update(oldTrain);
		}
		
		return OperResult.CreateResult(OperResult.Success);
	}
	
	/**
	 * 按条件查询
	 * @param request 
	 * @param panoramicTrain
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject getPanoPractice(HttpServletRequest request, PanoramicTrain panoramicTrain) {
		JSONObject resultObj = new JSONObject();
		
		List<PanoramicTrain> panoramicTrainList;
		List<String> filterList = new ArrayList<String>();
		
		String fromType =request.getParameter("fromType") != null ? request.getParameter("fromType") : "";
		String auth="";
		
		if(fromType.equals("fromCenter")) {
			auth=TrainAuthorityCode._Train_PANORAMICPRACTICE_MGR.toString();
			filterList.add(" (a.siteStation = 0 or a.siteStation is null) ");
		}else {
			auth=TrainAuthorityCode._Train_PANOPRACTICE_MGR.toString();
		}
		
		if(!auth.isEmpty()) {
			JSONObject ret = CommonHelper.createAuthorityFilterByCode(auth, this.getMediator(),	"a.creater");

			if(!ret.containsKey(Authority.isaddmin))
			{
				filterList.add(ret.getString("cmd"));
			}
		}
		
		
		boolean needPublished=false;
		if(!StringUtils.isBlank(fromType) &&  !fromType.equals("fromManager")) {
			needPublished=true;
		}
		if(needPublished) {
			filterList.add("a.state= 1 ");//发布状态
		}
		
		filterList.add("(a.isPart is null or a.isPart = 0) ");//独立模块
		
		if(StringUtils.isNotBlank(panoramicTrain.getName())) {
			filterList.add("a.name like \'%" + panoramicTrain.getName() + "%\'");
		}
		panoramicTrainList = panoramicTrainDao.findByHQL("select distinct a from PanoramicTrain as a" + TableHelper.buildfilter(filterList, true) + "order by a.createTime desc");
		panoramicTrainList = panoramicTrainList != null ? panoramicTrainList : new ArrayList<PanoramicTrain>();
		
		int nStartIndex = TableHelper.parseStartIndex(request);
		int nRowsCount = TableHelper.parseRows(request);
		String sidx = request.getParameter("sidx") != null ? request.getParameter("sidx") : "";
		String sord = request.getParameter("sord") != null ? request.getParameter("sord") : "";
		Comparator<PanoramicTrain> comparator = null;
		if (sidx.equals("name")) {
			comparator = new Comparator<PanoramicTrain>() {
				@Override
				public int compare(PanoramicTrain o1, PanoramicTrain o2) {
					return o1.getName().compareTo(o2.getName());
				}
			};
		}
		if (sidx.equals("createBy")) {
			comparator = new Comparator<PanoramicTrain>() {
				@Override
				public int compare(PanoramicTrain o1, PanoramicTrain o2) {
					return o1.getCreater().getName().compareTo(o2.getCreater().getName());
				}
			};
		}
		if (sidx.equals("createTime")) {
			comparator = new Comparator<PanoramicTrain>() {
				@Override
				public int compare(PanoramicTrain o1, PanoramicTrain o2) {
					return o1.getCreateTime().compareTo(o2.getCreateTime());
				}
			};
		}
		if (comparator != null) {
			if (sord.equals("desc")) {
				comparator = comparator.reversed();
			}
			panoramicTrainList.sort(comparator);
		}

		JSONArray esArray=new JSONArray();
		
		//获取叶子节点列表
		for (int i = nStartIndex; (i < nStartIndex + nRowsCount) && i< panoramicTrainList.size(); ++i) {//过滤进行分页			
			JSONObject dataJson=new JSONObject();
			PanoramicTrain  pTrain=  panoramicTrainList.get(i);
			dataJson.put("id", pTrain.getId());
			dataJson.put("name", pTrain.getName());
			dataJson.put("code", pTrain.getCode());
			dataJson.put("remark", pTrain.getRemark());
			dataJson.put("panoScenes", pTrain.toJSONObjectString(dao, "").get("panoScenes"));
			dataJson.put("createBy", pTrain.getCreateBy());
			dataJson.put("createTime", sdf.format(pTrain.getCreateTime()));
			dataJson.put("updateTime", pTrain.getUpdateTime());
			dataJson.put("pubState", pTrain.getPubState());
			dataJson.put("isCollected",panoramicTrainDao.getCollectionStatus(pTrain.getId(), GlobalInfo.getUserInfo()));
			dataJson.put("isSubmit", isSubmit(pTrain.getId(), ""));
			dataJson.put("siteStation", pTrain.getSiteStation());
			esArray.add(dataJson);
		}

		resultObj.put("code", "0");
		resultObj.put("data", esArray);
		resultObj.put("message", OperResult.Success);
		
		return resultObj;
	}

	/**
	 * 查看实训详情
	 * @param id
	 * @param employeeId
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject checkPanoPractice(String id, String employeeId) {
		JSONObject resultObj = new JSONObject();
		
		Map<String, Object> map = new HashMap<>();
		PanoramicTrain panoramicTrain = new PanoramicTrain();
		if(StringUtils.isNotBlank(id) && panoramicTrainDao.findById(id) != null) {
			panoramicTrain = panoramicTrainDao.findById(id);
			logger.info(LangHelper.getMessage("x_0169") + "->" + panoramicTrain.toString());
		}
		map.put("id", id);
		map.put("name", panoramicTrain.getName());
		map.put("code", panoramicTrain.getCode());
		map.put("remark", panoramicTrain.getRemark());
		map.put("createBy", panoramicTrain.getCreateBy());
		map.put("createTime", panoramicTrain.getCreateTime());
		map.put("updateTime", panoramicTrain.getUpdateTime());
		map.put("pubState", panoramicTrain.getPubState());
		map.put("isCollected", StringUtils.isNotBlank(employeeId) ? panoramicTrainDao.getCollectionStatus(panoramicTrain.getId(), employeeId) : panoramicTrainDao.getCollectionStatus(panoramicTrain.getId(), GlobalInfo.getUserInfo()));
		map.put("isSubmit", isSubmit(panoramicTrain.getId(), employeeId));
		// 查出场景关联的步骤信息
		map.put("panoScenes", panoramicTrain.toJSONObjectString(dao, employeeId).get("panoScenes"));
		
		resultObj.put("code", "0");
		resultObj.put("data", map);
		resultObj.put("message", OperResult.Success);
		return resultObj;
	}
	
	/**
	 * 批量删除实训
	 * @param ids
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject deletePanoPractice(String ids) {
		
		try (Session oSession = dao.openSession()) {
			Transaction transaction = oSession.beginTransaction();
			if(StringUtils.isNotBlank(ids)) {
				String[] panoramicTrainIds = ids.split(",");
				for (String panoramicId : panoramicTrainIds) {
					PanoramicTrain panoramicTrain = dao.findById(oSession, panoramicId, PanoramicTrain.class);
					if(panoramicTrain !=null) {
						panoramicTrain.deleteAllRef(dao, oSession);
					}					
				}
			}
			try {
				transaction.commit();
			} catch (Exception ep) {
				transaction.rollback();
				return OperResult.onlyCreateResult(OperResult.Failed, LangHelper.getMessage("auto_1814"));
			}
		}catch (Exception ep) {
			logger.error("deletePanoPractice :",ep);
			return OperResult.onlyCreateResult(OperResult.Failed, LangHelper.getMessage("auto_1814"));
		}
		
		return OperResult.CreateResult(OperResult.Success);
	}

	/**
	 * 创建场景
	 * @param request
	 * @param fromFile
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject createPanoScene(HttpServletRequest request, MultipartFile[] fromFile) {
		PanoramicTrain panoramicTrain = panoramicTrainDao.findById(request.getParameter("id"));
		List<PanoScene> panoScenes = panoramicTrain.getPanoScenes();

		if(fromFile != null) {
			String[] names = request.getParameter("name").split(",");
			String renderType = request.getParameter("renderStyle");
			int index = 0;
			for (MultipartFile file : fromFile) {
				// 原始文件名
				String fileName = file.getOriginalFilename();
				// 文件后缀
				String fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());
				// 设置文件上传路径
				String filePath = "/" + FileDirectory_Enum.panoramicPicPath + "/" + UUID.randomUUID().toString() + fileSuffix;// 相对路径
				String destPath = filePath + "_compress_" + ".jpg";
				try {
					DistributionBaseMgr.upload(file, filePath);
				} catch (IOException e) {
					e.printStackTrace();
				}
				distributionBase.compressImg(filePath, destPath);
				logger.info(LangHelper.getMessage("x_0164") + "->" + destPath);
				PanoScene panoScene = new PanoScene();
				panoScene.setName(names[index]);
				panoScene.setImgServerPath(destPath);
				panoScene.setCreateBy(GlobalInfo.getUserInfo());
				panoScene.setCreateTime(new Date());
				panoScenes.add(panoScene);
				panoScene.setSequence(panoScenes.size());
				panoScene.setRenderStyle(Integer.parseInt(renderType));
				panoSceneDao.save(panoScene);
				index++;
			}
			panoramicTrain.setPanoScenes(panoScenes);
			panoramicTrainDao.update(panoramicTrain);
		}
		
		return OperResult.CreateResult(OperResult.Success);
	}
	
	/**
	 * 查询场景
	 * @param id
	 * @param name
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject getPanoScene(String id, String name) {
		JSONObject resultObj = new JSONObject();
		
		List<PanoScene> panoSceneList = new ArrayList<>();
		if (StringUtils.isNotBlank(id)) {
			PanoramicTrain panoramicTrain = panoramicTrainDao.findById(id);
			List<PanoScene> panoScenes = panoramicTrain.getPanoScenes();
			for (PanoScene panoScene : panoScenes) {
				if (panoScene.getName().contains(name)) {
					panoSceneList.add(panoScene);
				}
			}
		}
		resultObj.put("code", "0");
		resultObj.put("data", panoSceneList);
		resultObj.put("message", OperResult.Success);
		
		return resultObj;
	}
	
	/**
	 * 修改场景
	 * @param panoScene
	 * @param fromFile
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject updatePanoScene(PanoScene panoScene, MultipartFile fromFile) {
		PanoScene oldPanoScene = new PanoScene();
		if (StringUtils.isNotBlank(panoScene.getId()) && panoSceneDao.findById(panoScene.getId()) != null) {
			oldPanoScene = panoSceneDao.findById(panoScene.getId());
			if (StringUtils.isNotBlank(panoScene.getName())) {
				oldPanoScene.setName(panoScene.getName());
			}
			String sequence = String.valueOf(panoScene.getSequence());
			if (StringUtils.isNotBlank(sequence)) {
				oldPanoScene.setSequence(panoScene.getSequence());
			}
			String renderStyle = String.valueOf(panoScene.getRenderStyle());
			if (StringUtils.isNotBlank(renderStyle)) {
				oldPanoScene.setRenderStyle(panoScene.getRenderStyle());
			}
			
			if (fromFile != null) {
				// 原始文件名
				String fileName = fromFile.getOriginalFilename();
				// 文件后缀
				String fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());
				// 设置文件上传路径
				String filePath = "/" + FileDirectory_Enum.panoramicPicPath + "/" + UUID.randomUUID().toString() + fileSuffix;  // 相对路径
				try {
					// 写入到文件
					DistributionBaseMgr.upload(fromFile, filePath);
					logger.info(LangHelper.getMessage("x_0164") + "->" + filePath);
					if (StringUtils.isNotBlank(oldPanoScene.getImgServerPath())) {
						DistributionBaseMgr.deleteFile(oldPanoScene.getImgServerPath());
					}
					oldPanoScene.setImgServerPath(filePath);
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
			oldPanoScene.setUpdateBy(GlobalInfo.getUserInfo());
			oldPanoScene.setUpdateTime(new Date());
			panoSceneDao.update(oldPanoScene);
		}
		
		return OperResult.CreateResult(OperResult.Success);
	}
	
	/**
	 * 批量删除场景
	 * @param ids
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject deletePanoScene(String ids) {
		if(StringUtils.isNotBlank(ids)) {
			String[] panoSceneIds = ids.split(",");
			for (String panoSceneId : panoSceneIds) {
				PanoScene panoScene = panoSceneDao.findById(panoSceneId);
				panoScene.deleteAllRef(dao, dao.getSession());
			}
		}
		
		return OperResult.CreateResult(OperResult.Success);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject collection(HttpServletRequest request) {

		PanoramicTrain type=dao.findById(request.getParameter("id"), PanoramicTrain.class);

		PanoTrainRepository qr = panoramicTrainDao.getPanoTrainRepository(GlobalInfo.getUserInfo(), request.getParameter("id"));
		if(qr == null){ 

			qr=new PanoTrainRepository();
			qr.setPanoramicTrain(type);
			qr.setEmployee(dao.findById(GlobalInfo.getUserInfo(),Employee.class));
			qr.setUpdateTime(new Timestamp(System.currentTimeMillis()).getTime());
			dao.save(qr);
		}

		
		//操作日志
		JSONArray logArray=new JSONArray();
		logArray.add("4000_16" + ":"+qr.getName());
		this.getMediator().addLog(GlobalInfo.getUserInfo(),"z_0530",logArray.toJSONString());
		
		return OperResult.CreateResult(OperResult.Success);

	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject disCollection(HttpServletRequest request) {

		 

		String id=request.getParameter("id");
		PanoTrainRepository qr=dao.findById(id, PanoTrainRepository.class);
		if(qr==null) {
			qr=panoramicTrainDao.getPanoTrainRepository(GlobalInfo.getUserInfo(),id);
		}
		if(qr != null){

			//删除原来路径下的文件，路径下的文件若存在则删除
			if(qr.getImgServerPath() != null && !qr.getImgServerPath().isEmpty()){
				File sourceFile=new File(DistributionBaseMgr.download("").getPath(),qr.getImgServerPath());
				if(sourceFile.exists()){
					sourceFile.delete();
				}	
			}
			
			dao.delete(qr);
		}
		
	
		//操作日志
		JSONArray logArray=new JSONArray();
		
		String name  =qr.getName();
		
		logArray.add("4000_16" +":"+name);
		this.getMediator().addLog(GlobalInfo.getUserInfo(),"z_0531",logArray.toJSONString());
		
		return OperResult.CreateResult(OperResult.Success);
	}
	
	public JSONObject getCollectRepository(HttpServletRequest request) {
		
		int nStartIndex = TableHelper.parseStartIndex(request);
		int nRowsCount = TableHelper.parseRows(request);
		
		List<PanoTrainRepository> qr=panoramicTrainDao.getListByUserId(GlobalInfo.getUserInfo());
		
		String filterName=request.getParameter("name");
		if (filterName != null && !filterName.isEmpty()) {
			qr = qr.stream()
					.filter(r -> r.getName().contains(filterName))
					.collect(Collectors.toList());
		}

		if (StringUtils.isNotBlank(request.getParameter("sidx"))) {
			String sidx = request.getParameter("sidx") != null ? request.getParameter("sidx") : "";
			String sord = request.getParameter("sord") != null ? request.getParameter("sord") : "";
			Comparator<PanoTrainRepository> comparator = null;
			if (sidx.equals("name")) {
				comparator = new Comparator<PanoTrainRepository>() {
					@Override
					public int compare(PanoTrainRepository o1, PanoTrainRepository o2) {
						return o1.getName().compareTo(o2.getName());
					}
				};
			}
			if (sidx.equals("createBy")) {
				comparator = new Comparator<PanoTrainRepository>() {
					@Override
					public int compare(PanoTrainRepository o1, PanoTrainRepository o2) {
						return o1.getPanoramicTrain().getCreater().getName().compareTo(o2.getPanoramicTrain().getCreater().getName());
					}
				};
			}
			if (sidx.equals("createTime")) {
				comparator = new Comparator<PanoTrainRepository>() {
					@Override
					public int compare(PanoTrainRepository o1, PanoTrainRepository o2) {
						return o1.getUpdateTimeFormat().compareTo(o2.getUpdateTimeFormat());
					}
				};
			}
			if (comparator != null) {
				if (sord.equals("desc")) {
					comparator = comparator.reversed();
				}
				qr.sort(comparator);
			}
		} else {
			qr.sort(Comparator.comparing(PanoTrainRepository::getUpdateTime).reversed());
		}
		
		JSONObject responseResult=new JSONObject();
		JSONArray data=new JSONArray();		
		
		for (int i = nStartIndex; (i < nStartIndex + nRowsCount) && i< qr.size(); ++i) {//过滤ary，进行分页
			PanoTrainRepository q=qr.get(i);
			JSONObject item=new JSONObject();
			item.put("id", q.getId());
 			item.put("name", q.getName());
 			item.put("remark", q.getPanoramicTrain().getRemark());
			item.put("updateTime", q.getUpdateTimeFormat());
 			item.put("pid", q.getPanoramicTrain().getId());	
  			item.put("createBy", q.getPanoramicTrain().getCreateBy());
 			
			item.put("isSubmit", isSubmit(q.getPanoramicTrain().getId(), ""));
			
			if (q.getImgServerPath() != null) {
				
				String requestUrl = CommonHelper.getServerScheme(request) //当前链接使用的协议
		        	    +"://" + request.getServerName()//服务器地址 
		        	    + ":" + CommonHelper.getServerPort(request) //端口号 
		        	    + request.getContextPath() //应用名称，如果应用名称为
		        	  ; //请求参数	       
				String  str=  requestUrl + "/CommonResource/downTrainHeadFile?imgUrl="+q.getImgServerPath(); 
				
				item.put("imgUrl", str);//文件URL地址
				item.put("filePath", q.getImgServerPath());//文件相对路径
				
			}
			data.add(item);
		}
		responseResult.put("data",data);
		responseResult.put("total",qr.size());
		responseResult.put("code",200);
		
		return responseResult;
	
		
	}
	
	// 获取当前登录人员针对该实训的做题记录，查看详情按钮显示隐藏
	public boolean isSubmit(String panoTrainId, String employeeId) {
		Employee employee = dao.findById(StringUtils.isNotBlank(employeeId) ? employeeId : GlobalInfo.getUserInfo(), Employee.class);
		
		List<String> filterList = new ArrayList<>();
		filterList.add("E.employee = \'" + employee.getId() + "\'");
		filterList.add("E.panoramicTrain = \'" + panoTrainId + "\'");
		List<PanoramicTrainAnswer> answerList = dao.findByHQL("from PanoramicTrainAnswer as E" + TableHelper.buildfilter(filterList, true), PanoramicTrainAnswer.class);
		
		return (answerList != null && answerList.size() > 0) ? true : false;
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject publishOrStop(HttpServletRequest request) {

		PanoramicTrain poTrain =panoramicTrainDao.findById(request.getParameter("id"));

		JSONArray errorArray=new JSONArray();
		
		if(poTrain.getState() == null || poTrain.getState() == TrainState.nopublish) {	
			
			//判断培训是否可发布
			if(!poTrain.canPublish(errorArray)) {
				return OperResult.CreateResult(OperResult.Failed,errorArray.toJSONString());
			}
			
			poTrain.setState(TrainState.publish);
		}else{
			poTrain.setState(TrainState.nopublish);
		}
		panoramicTrainDao.update(poTrain);

		//最后添加防止内部错误返回日志未回退
		try {
			JSONArray logArray=new JSONArray();
			logArray.add("z_0532" + ":"+poTrain.getCode());
			logArray.add("4000_16" + ":"+poTrain.getName());

			if(poTrain.getState()==TrainState.publish) {

				this.getMediator().addLog(GlobalInfo.getUserInfo(), "z_0533",logArray.toJSONString());
			}else {

				this.getMediator().addLog(GlobalInfo.getUserInfo(), "z_0534",logArray.toJSONString());
			}
		} catch (Exception e) {

			e.printStackTrace();
		}

		return OperResult.CreateResult(OperResult.Success,poTrain.getState().toString());

	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject copyPanoTrain(HttpServletRequest request, MultipartFile fromFile) throws Exception {

		String id=request.getParameter("id");

		PanoramicTrain questionnaire=panoramicTrainDao.findById(id);

		PanoramicTrain c_questionnaire=questionnaire.clone(dao.getSession(),dao);

		c_questionnaire.Update(request,fromFile, dao);

		c_questionnaire.setState(TrainState.nopublish);
				
		panoramicTrainDao.save(c_questionnaire);

		if(request.getParameter("type") != null && request.getParameter("type").equals("fromCourse"))
		{
			Course course = dao.findById(request.getParameter("ownerid"), Course.class);
			course.getPanoramicTrainSet().add(c_questionnaire);
			c_questionnaire.setIsPart(true);
			c_questionnaire.setCourse(course);
		}else{
         c_questionnaire.setIsPart(false);
        }
		this.mediator.addLog(GlobalInfo.getUserInfo(), "z_0535");

		return OperResult.CreateResult(OperResult.Success);

	}

	/**
	 * 查看所有学员学习状态
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject getLearningInfo(HttpServletRequest request) {
		JSONObject resultObj = new JSONObject();
		int startIndex = TableHelper.parseStartIndex(request);
		int rows = TableHelper.parseRows(request);
		int total = 0;

		PanoramicTrain panoramicTrain = dao.findById(request.getParameter("id"), PanoramicTrain.class);
		List<Employee> employeeList = dao.findByHQL("select distinct employee from PanoramicTrainAnswer as E where E.panoramicTrain.id = \'" + panoramicTrain.getId() + "\'", Employee.class);
		total = employeeList.size();
		JSONArray jsonArray = new JSONArray();
		for (int i = startIndex; (i < startIndex + rows) && i < total; i++) {
			JSONObject jsonObject = new JSONObject();
//			PanoramicTrainAnswer panoramicTrainAnswer = panoramicTrainAnswerList.get(i);
			jsonObject.put("id", employeeList.get(i).getId());
			jsonObject.put("name", employeeList.get(i).getName());
			if (panoramicTrain.panoTrainCompleted(dao, employeeList.get(i).getId())) {
				jsonObject.put("isComplete", LangHelper.getMessage("z_0056"));
				jsonObject.put("process", "100%");
			} else {
				jsonObject.put("isComplete", LangHelper.getMessage("4000_39"));
				int completeNum = 0;
				for (PanoScene panoScene : panoramicTrain.getPanoScenes()) {
					for (PanoNode panoNode : panoScene.getPanoNodes()) {
						if (panoNode.isComplete(dao, employeeList.get(i))) {
							completeNum++;
						}
					}
				}
				jsonObject.put("process", panoramicTrain.totalNodes() == 0 ? 0 : df.format((double) completeNum / panoramicTrain.totalNodes() * 100) + "%");
			}
			jsonArray.add(jsonObject);
		}
		resultObj.put("data", jsonArray);

		return resultObj;
	}
	
}
