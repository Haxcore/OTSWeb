package com.supcon.trainWeb.Server;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.DataRow;
import com.supcon.commonResource.DataTable;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.commonResource.Entity.GlobleCodeMsg;
import com.supcon.commonResource.Entity.enumClass.FileDirectory_Enum;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.TableHelper;
import com.supcon.commonResource.util.DistributionBaseMgr;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.EmployeeState;
import com.supcon.organizeEntity.Quarters;
import com.supcon.organizeWeb.dao.DepartmentDao;
import com.supcon.organizeWeb.dao.EmployeeDao;
import com.supcon.trainWeb.Entity.CreditGoods;
import com.supcon.trainWeb.Entity.CreditGoodsMember;
import com.supcon.trainWeb.Entity.CreditOrder;
import com.supcon.trainWeb.Entity.MemberBasic;
import com.supcon.trainWeb.Entity.TrainState;
import com.supcon.trainWeb.Entity.enumClass.CreditOrderState_Enum;
import com.supcon.trainWeb.Entity.enumClass.TrainMemberType_Enum;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.sql.Timestamp;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CreditMallServer {

    private final Logger logger = LoggerFactory.getLogger(CreditMallServer.class);

    @Autowired
    private BaseDaoNoGenericsImp dao;
    @Autowired
	public EmployeeDao employeeDao;
	@Autowired
	public DepartmentDao departmentDao;
    @Autowired
    public TrainWebServer trainWebServer;

    /**
     * 添加或编辑积分商品
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject addOrEditCreditGoods(HttpServletRequest request, MultipartFile[] fromFile) {
        CreditGoods creditGoods = null;
        Employee employee = dao.findById(GlobalInfo.getUserInfo(), Employee.class);
        try {
            if (StringUtils.isNotBlank(request.getParameter("id"))) {
                creditGoods = dao.findById(request.getParameter("id"), CreditGoods.class);
            } else {
                creditGoods = new CreditGoods();
                creditGoods.setCode(GlobleCodeMsg.getInstance().getMaxCreditGoodsStr(dao, dao.getSession()));
                creditGoods.setCreateBy(employee);
                creditGoods.getAdminSet().add(employee);
                creditGoods.setDel(false);
            }
            if (request.getParameter("name") != null) {
                creditGoods.setName(request.getParameter("name"));
            }
            if (StringUtils.isNotBlank(request.getParameter("typeid"))) {
                CommTree commTree = dao.findById(request.getParameter("typeid"), CommTree.class);
                creditGoods.setType(commTree);
            }
            if (request.getParameter("remark") != null) {
                creditGoods.setRemark(request.getParameter("remark"));
            }
            if (request.getParameter("creditPointNum") != null) {
                creditGoods.setCreditPointNum(Double.parseDouble(request.getParameter("creditPointNum")));
            } else {
                creditGoods.setCreditPointNum((double) 0);
            }
            if (request.getParameter("style") != null) {
                creditGoods.setStyle(request.getParameter("style"));
            }
            if (request.getParameter("specification") != null) {
                creditGoods.setSpecification(request.getParameter("specification"));
            }
            if (request.getParameter("stock") != null) {
                creditGoods.setStock(Integer.parseInt(request.getParameter("stock")));
            } else {
                creditGoods.setStock(0);
            }
            if (StringUtils.isNotBlank(request.getParameter("startTime"))) {
                creditGoods.setStartTimeTamp(CommonHelper.Paser(request.getParameter("startTime"), "yyyy-MM-dd"));
            } else {
                creditGoods.setStartTimeTamp(null);
            }
            if (StringUtils.isNotBlank(request.getParameter("endTime"))) {
                creditGoods.setEndTimeTamp(CommonHelper.Paser(request.getParameter("endTime"), "yyyy-MM-dd"));
            } else {
                creditGoods.setEndTimeTamp(null);
            }
            creditGoods.setIsPublic(Boolean.parseBoolean(request.getParameter("isPublic")));

            // 图片
            if (fromFile != null && fromFile.length > 0) {
                JSONArray imgArray = new JSONArray();
                for (MultipartFile file : fromFile) {
                    // 获取上传的原始文件名
                    String fileName = file.getOriginalFilename();
                    // 获取文件后缀
                    String fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());
                    // 设置文件上传路径
                    String filePath = "/" + FileDirectory_Enum.creditGoodsFilePath + "/" + UUID.randomUUID().toString() + fileSuffix;    // 相对路径
                    DistributionBaseMgr.upload(file, filePath);    // 写入到文件
                    imgArray.add(filePath);
                }
                deleteSourceFile(request, creditGoods);
                creditGoods.setImg(imgArray.toJSONString());
            } else {
                deleteSourceFile(request, creditGoods);
                creditGoods.setImg(null);
            }
            if (StringUtils.isNotBlank(request.getParameter("id"))) {
            	dao.update(creditGoods);
            } else {
            	dao.save(creditGoods);
            }
        } catch (Exception e) {
            e.printStackTrace();
            logger.error(e.getMessage());
        }

        return OperResult.CreateResult(OperResult.Success);
    }

    /**
     * 删除源文件
     * @param request
     * @param creditGoods
     */
    private void deleteSourceFile(HttpServletRequest request, CreditGoods creditGoods) {
        if (StringUtils.isNotBlank(request.getParameter("id")) && StringUtils.isNotBlank(creditGoods.getImg())) {
            JSONArray oldImgArray = JSONArray.parseArray(creditGoods.getImg());
            if (!oldImgArray.isEmpty()) {
                for (int i = 0; i < oldImgArray.size(); i++) {
                   if(StringUtils.isNotBlank(oldImgArray.getString(i))) {
                       DistributionBaseMgr.deleteFile(oldImgArray.getString(i));
                   }                  
                }
            }
        }
    }

    /**
     * 查询积分商品
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject queryCreditGoods(HttpServletRequest request) {
        JSONObject resultObj = new JSONObject();
        int startIndex = TableHelper.parseStartIndex(request);
        int rows = TableHelper.parseRows(request);
        List<String> filterList = new ArrayList<>();
        filterList.add("(E.isDel is null or E.isDel = 0)");
        if (StringUtils.isNotBlank(request.getParameter("name"))) {
            filterList.add("E.name like \'%" + request.getParameter("name") + "%\'");
        }
        if (StringUtils.isNotBlank(request.getParameter("code"))) {
            filterList.add("E.code like \'%" + request.getParameter("code") + "%\'");
        }
        if (StringUtils.isNotBlank(request.getParameter("typeid"))) {
            filterList.add("E.type.id = \'" + request.getParameter("typeid") + "\'");
        }
        // 发布状态
        if (StringUtils.isNotBlank(request.getParameter("state")) && !request.getParameter("state").equals("-1")) {
            filterList.add("E.state = " + Integer.parseInt(request.getParameter("state")));
        }
       
        // 排序
        Comparator<CreditGoods> qComparator = null;
        String order = "";
        if (request.getParameter("sidx").equals("orderNum")) {
            // 这是订单数量不是销量
        	Function<CreditGoods, Integer> function = CreditGoods::getOrderTotal;
        	qComparator = Comparator.comparing(function);
        } else if (request.getParameter("sidx").equals("code")) {
            order = " order by E.code " + request.getParameter("sord");
        } else if (request.getParameter("sidx").equals("name")) {
            order = " order by E.name " + request.getParameter("sord");
        } else if (request.getParameter("sidx").equals("type")) {
            order = " order by E.type.name " + request.getParameter("sord");
        } else if (request.getParameter("sidx").equals("creditPointNum")) {
            order = " order by E.creditPointNum " + request.getParameter("sord");
        } else if (request.getParameter("sidx").equals("stock")) {
            order = " order by E.stock " + request.getParameter("sord");
        } else if (request.getParameter("sidx").equals("createBy")) {
            order = " order by E.createBy.name " + request.getParameter("sord");
        } else if (request.getParameter("sidx").equals("createTime")) {
            order = " order by E.createTime " + request.getParameter("sord");
        } else if (request.getParameter("sidx").equals("startTime")) {
            order = " order by E.startTimeTamp " + request.getParameter("sord");
        } else if (request.getParameter("sidx").equals("endTime")) {
            order = " order by E.endTimeTamp " + request.getParameter("sord");
        } else if (request.getParameter("sidx").equals("isPublic")) {
            order = " order by E.isPublic " + request.getParameter("sord");
        } else if (request.getParameter("sidx").equals("pubState")) {
            order = " order by E.state " + request.getParameter("sord");
        }
        
        List<CreditGoods> creditGoodsList = dao.findByHQL("from CreditGoods as E" + TableHelper.buildfilter(filterList, true)+order, CreditGoods.class);
        
        if(qComparator != null){
			String sortType=request.getParameter("sord");
			if(sortType.equals("desc")) {			
				qComparator=qComparator.reversed();//降序
			}
			creditGoodsList.sort(qComparator);
		}
        
        int ntoalNum = creditGoodsList.size();
        resultObj.put("records", ntoalNum);
        resultObj.put("total", ntoalNum / rows + 1);
        JSONArray data = new JSONArray();
        for (int i = startIndex; (i < startIndex + rows) && i < ntoalNum; i++) {
            JSONObject jsonObject = creditGoodsList.get(i).getJSONData();
            data.add(jsonObject);
        }
        resultObj.put("data", data);

        return resultObj;
    }

    /**
     * 查询我的积分商品——学员端
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject queryMyCreditGoods(HttpServletRequest request) {
        JSONObject resultObj = new JSONObject();
        int startIndex = TableHelper.parseStartIndex(request);
        int rows = TableHelper.parseRows(request);

        Employee employee = employeeDao.findById(GlobalInfo.getUserInfo());
        List<String> filterList = new ArrayList<>();
        filterList.add("(E.isDel is null or E.isDel = 0)");
        if (StringUtils.isNotBlank(request.getParameter("name"))) {
            filterList.add("E.name like \'%" + request.getParameter("name") + "%\'");
        }
        if (StringUtils.isNotBlank(request.getParameter("typeid"))) {
            filterList.add("E.type.id = \'" + request.getParameter("typeid") + "\'");
        }
        String order = "";
        if (StringUtils.isBlank(request.getParameter("sidx"))) {
            order = " order by E.createTime desc";
        } else if (request.getParameter("sidx").equals("creditPointNum")) {
            order = " order by E.creditPointNum " + request.getParameter("sord");
        }
        List<CreditGoods> goods = dao.findByHQL("from CreditGoods as E" + TableHelper.buildfilter(filterList, true) + order, CreditGoods.class);
        List<CreditGoods> creditGoodsList = new ArrayList<>();
        for (CreditGoods creditGoods : goods) {
            if (creditGoods.getEmployeeMemberList(dao, true).contains(employee)) {
                creditGoodsList.add(creditGoods);
            } else if (creditGoods.getIsPublic() && creditGoods.getState() == TrainState.publish) {
                creditGoodsList.add(creditGoods);
            }
        }
        int total = creditGoodsList.size();
        if (request.getParameter("sidx").equals("salesNum")) {
            // 按照销量排序
            Function<CreditGoods, Integer> function = CreditGoods::getSalesNum;
            Comparator<CreditGoods> comparator = Comparator.comparing(function);
            if (request.getParameter("sord").equals("desc")) {
                comparator = comparator.reversed();
            }
            creditGoodsList.sort(comparator);
        }
        JSONArray data = new JSONArray();
        for (int i = startIndex; i < (startIndex + rows) && i < total; i++) {
            JSONObject jsonObject = creditGoodsList.get(i).getJSONData();
            data.add(jsonObject);
        }
        resultObj.put("total", total);
        resultObj.put("data", data);
        
        return resultObj;
    }

    /**
     * 查询积分商品详情
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject queryCreditGoodsBasicInfo(HttpServletRequest request) {
        CreditGoods creditGoods = dao.findById(request.getParameter("id"), CreditGoods.class);
        return creditGoods.getJSONData();
    }

    /**
     * 删除积分商品
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject deleteCreditGoods(HttpServletRequest request) {
        try {
            JSONArray ids = JSONArray.parseArray(request.getParameter("ids"));
            for (int i = 0; i < ids.size(); i++) {
                String id = ids.getString(i);
                CreditGoods creditGoods = dao.findById(id, CreditGoods.class);
                if (creditGoods.getDel()) {
                    return OperResult.CreateResult(OperResult.Failed, creditGoods.getCode() + ":" + creditGoods.getName() + LangHelper.getMessage("x_0829"));
                }
                creditGoods.setDel(true);
                dao.update(creditGoods);
            }
        } catch (Exception e) {
            e.printStackTrace();
            logger.error(e.getMessage());
            return OperResult.CreateResult(OperResult.Failed);
        }

        return OperResult.CreateResult(OperResult.Success);
    }

    /**
     * 复制积分商品
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject copyCreditGoods(HttpServletRequest request, MultipartFile[] fromFile) throws Exception {
        String id = request.getParameter("id");
        Boolean copyMember = request.getParameter("copyMember") != null && request.getParameter("copyMember").equals("true");
        CreditGoods creditGoods = dao.findById(id, CreditGoods.class);
        CreditGoods c_creditGoods = creditGoods.copy(dao.getSession(), dao, copyMember);
        c_creditGoods.Update(request, fromFile, dao);
        dao.save(c_creditGoods);
        String fileUrl = "";
        if (StringUtils.isNotBlank(c_creditGoods.getImg())) {
            fileUrl = DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), c_creditGoods.getImg());
        }
        JSONObject resultObj = new JSONObject();
        resultObj.put("creditGoodsId", c_creditGoods.getId());
        resultObj.put("fileUrl", fileUrl);

        return resultObj;
    }

    /**
     * 发布/停止
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject publishOrStop(HttpServletRequest request) {
        CreditGoods creditGoods = dao.findById(request.getParameter("id"), CreditGoods.class);
        // -1不做改变，0关闭，1发布
        String canReview = request.getParameter("canReview") != null ? request.getParameter("canReview") : "";
        if(StringUtils.isNotBlank(canReview)) {
            // 发布状态不做改变则不处理
            if(canReview.equals("-1") ||
                    (canReview.equals("0") && creditGoods.getState() == TrainState.nopublish ) ||
                    (canReview.equals("1") && creditGoods.getState() == TrainState.publish )) {
                return OperResult.CreateResult(OperResult.Success, creditGoods.getState().toString());
            }
        }
        if (creditGoods.getState() == TrainState.publish) {
            creditGoods.setState(TrainState.nopublish);
        } else {
            creditGoods.setState(TrainState.publish);
        }

        // 操作日志
        JSONArray logArray = new JSONArray();
        logArray.add("4000_43" + ":" + creditGoods.getCode());
        logArray.add("x_0113" + ":" + creditGoods.getName());
        if(creditGoods.getState() == TrainState.publish) {
//            if(roundTask.size() == 0 || trainNum == 0) {
//                return OperResult.CreateResult(OperResult.Failed, "发布失败，请添加环节培训内容");
//            }
//
//            String error = sGroup.checkTaskWithinTime(request);
//            if(!error.isEmpty()) {
//                return OperResult.CreateResult(OperResult.Failed, error);
//            }

            this.trainWebServer.getMediator().addLog(GlobalInfo.getUserInfo(), "x_0114", logArray.toJSONString());
//            JSONObject param1 = new JSONObject();
//            param1.put("id", creditGoods.getId());
//            param1.put("type", "publish");
//            TrainWebReportJobTask.getInstance().addEvent(dao.getSession(), WebReportEvent.STUDYGROUP_PUBLIC, param1);
        } else {
            this.trainWebServer.getMediator().addLog(GlobalInfo.getUserInfo(), "x_0115", logArray.toJSONString());
        }
        dao.update(creditGoods);

        return OperResult.CreateResult(OperResult.Success, creditGoods.getState().toString());
    }

    /**
     * 兑换积分商品
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject exchangeGoods(HttpServletRequest request) {
        Employee employee = dao.findById(GlobalInfo.getUserInfo(), Employee.class);
        CreditGoods creditGoods = dao.findById(request.getParameter("id"), CreditGoods.class);
        int stock = creditGoods.getStock();
        int number = request.getParameter("number") != null ? Integer.parseInt(request.getParameter("number")) : 0;
        if (number > stock) {
            return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0109"));
        }
        Double tickets = employee.getTickets();
        Double unitPrice = creditGoods.getCreditPointNum();
        Double totalPrice = number * unitPrice;
//        Double totalTickets = totalPrice * GlobalInfo.getCreditPointRate();
        if (totalPrice > tickets) {
            return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("z_0645"));
        }
        // 下单
        CreditOrder creditOrder = new CreditOrder();
        creditOrder.setCreditGoods(creditGoods);
        creditOrder.setEmployee(employee);
        try {
            creditOrder.setCreateTime(CommonHelper.getDate(new Timestamp(System.currentTimeMillis()), "yyyy-MM-dd HH:mm:ss"));
        } catch (ParseException e) {
            e.printStackTrace();
            logger.error(e.getMessage());
        }
        if (request.getParameter("receiveMethod") != null) {
            creditOrder.setReceiveMethod(request.getParameter("receiveMethod"));
        }
        creditOrder.setNumber(number);
        creditOrder.setUnitPrice(unitPrice);
        creditOrder.setTotalPrice(totalPrice);
        creditOrder.setState(CreditOrderState_Enum.Ordered);
        if (request.getParameter("remark") != null) {
            creditOrder.setRemark(request.getParameter("remark"));
        }
        if (StringUtils.isNotBlank( request.getParameter("goodsStyle"))) {
            creditOrder.setGoodsStyle(request.getParameter("goodsStyle"));
        }
        if (StringUtils.isNotBlank( request.getParameter("goodsSpecific"))) {
            creditOrder.setGoodsSpecific(request.getParameter("goodsSpecific"));
        }
        
        dao.save(creditOrder);
        // 更新商品信息
        creditGoods.setStock(stock - number);
        creditGoods.getCreditOrderSet().add(creditOrder);
        dao.update(creditGoods);
        // 更新人员点券
        employee.setTickets(tickets - totalPrice);
//        employee.getCreditOrderSet().add(creditOrder);
        dao.update(employee);

        return OperResult.CreateResult(OperResult.Success);
    }

    /**
     * 查询(我的)订单
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject queryCreditOrder(HttpServletRequest request) {
        DataTable dataTable = TableHelper.CreateTable(request);
        int startIndex = TableHelper.parseStartIndex(request);
        int rows = TableHelper.parseRows(request);
        List<String> filterList = new ArrayList<>();
//        filterList.add("(E.isDel is null or E.isDel = 0)");
        if (StringUtils.isNotBlank(request.getParameter("orderid"))) {
            filterList.add("E.id like \'%" + request.getParameter("orderid") + "%\'");
        }
        if (StringUtils.isNotBlank(request.getParameter("goodsCode"))) {
            filterList.add("E.creditGoods.code like \'%" + request.getParameter("goodsCode") + "%\'");
        }
        if (StringUtils.isNotBlank(request.getParameter("id"))) {
            filterList.add("E.creditGoods.id = \'" + request.getParameter("id") + "\'");
        }
        if (StringUtils.isNotBlank(request.getParameter("startTime"))) {
            filterList.add("E.createTime >= \'" + request.getParameter("startTime") + "\'");
        }
        if (StringUtils.isNotBlank(request.getParameter("endTime"))) {
            filterList.add("E.createTime <= \'" + request.getParameter("endTime") + "\'");
        }
        if (StringUtils.isNotBlank(request.getParameter("requestType")) && request.getParameter("requestType").equals("myOrder")) {
            filterList.add("E.employee.id = \'" + GlobalInfo.getUserInfo() + "\'");
        }
        if (StringUtils.isNotBlank(request.getParameter("eIds"))) {
            String str = "";
            JSONArray eIdArray = JSONArray.parseArray(request.getParameter("eIds"));
            for (int i = 0; i < eIdArray.size(); i++) {
                if (str.isEmpty()) {
                    str += "\'" + eIdArray.getString(i) + "\'";
                } else {
                    str += ",\'" + eIdArray.getString(i) + "\'";
                }
            }
            filterList.add("E.employee.id in (" + str + ")");
        }
        if (StringUtils.isNotBlank(request.getParameter("orderState")) && !request.getParameter("orderState").equals("-1") ) {
            filterList.add("E.state = " + Integer.parseInt(request.getParameter("orderState")));
        }
        String order = "";
        if (StringUtils.isBlank(request.getParameter("sidx"))) {
            order = " order by E.createTime desc";
        } else {
            if (request.getParameter("sidx").equals("orderid")) {
                order = " order by E.id " + request.getParameter("sord");
            }
            if (request.getParameter("sidx").equals("goodsCode")) {
                order = " order by E.creditGoods.code " + request.getParameter("sord");
            }
            if (request.getParameter("sidx").equals("goodsName")) {
                order = " order by E.creditGoods.name " + request.getParameter("sord");
            }
            if (request.getParameter("sidx").equals("createTime")) {
                order = " order by E.createTime " + request.getParameter("sord");
            }
            if (request.getParameter("sidx").equals("employee")) {
                order = " order by E.employee.name " + request.getParameter("sord");
            }
            if (request.getParameter("sidx").equals("number")) {
                order = " order by E.number " + request.getParameter("sord");
            }
            if (request.getParameter("sidx").equals("unitPrice")) {
                order = " order by E.unitPrice " + request.getParameter("sord");
            }
            if (request.getParameter("sidx").equals("totalPrice")) {
                order = " order by E.totalPrice " + request.getParameter("sord");
            }
            if (request.getParameter("sidx").equals("state")) {
                order = " order by E.state " + request.getParameter("sord");
            }
            if (request.getParameter("sidx").equals("remark")) {
                order = " order by E.remark " + request.getParameter("sord");
            }
        }
        List<CreditOrder> creditOrderList = dao.findByHQL("from CreditOrder as E" + TableHelper.buildfilter(filterList, true) + order, CreditOrder.class);
        int total = creditOrderList.size();
        for (int i = startIndex; (i < startIndex + rows) && i < creditOrderList.size(); i++) {
            DataRow dataRow = dataTable.newRow();
            CreditOrder creditOrder = creditOrderList.get(i);
            dataRow.setValue("id", creditOrder.getId());
            dataRow.setValue("orderid", creditOrder.getId());
            dataRow.setValue("goodsCode", creditOrder.getCreditGoods() != null ? creditOrder.getCreditGoods().getCode() : "");
            dataRow.setValue("goodsName", creditOrder.getCreditGoods() != null ? creditOrder.getCreditGoods().getName() : "");
            dataRow.setValue("goodsStyle", StringUtils.isNotBlank(creditOrder.getGoodsStyle()) ? creditOrder.getGoodsStyle() : "");
            dataRow.setValue("goodsSpecific", StringUtils.isNotBlank(creditOrder.getGoodsSpecific()) ? creditOrder.getGoodsSpecific() : "");
            dataRow.setValue("createTime", CommonHelper.formatData(creditOrder.getCreateTime(), "yyyy-MM-dd HH:mm:ss"));
            dataRow.setValue("employee", creditOrder.getEmployee().getName());
            dataRow.setValue("number", creditOrder.getNumber() != null ? creditOrder.getNumber() : 0);
            dataRow.setValue("unitPrice", creditOrder.getUnitPrice() != null ? creditOrder.getUnitPrice() : 0);
            dataRow.setValue("totalPrice", creditOrder.getTotalPrice() != null ? creditOrder.getTotalPrice() : 0);
            dataRow.setValue("state", creditOrder.getState().getState());
            dataRow.setValue("remark", creditOrder.getRemark() != null ? creditOrder.getRemark() : "");
            dataRow.setValue("imgs", creditOrder.getCreditGoods() != null ? creditOrder.getCreditGoods().getImg() : "");

            dataTable.addRow(dataRow);
        }

        return TableHelper.createJsonFromTable(request, dataTable, total);
    }

    /**
     * 编辑订单
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject editCreditOrder(HttpServletRequest request) {
        CreditOrder creditOrder = dao.findById(request.getParameter("id"), CreditOrder.class);
        if (request.getParameter("number") != null) {
            int number = Integer.parseInt(request.getParameter("number"));
            creditOrder.setNumber(number);
            creditOrder.setTotalPrice(number * creditOrder.getUnitPrice());
        }
        if (request.getParameter("state") != null) {
            creditOrder.setState(CreditOrderState_Enum.values()[Integer.parseInt(request.getParameter("state"))]);
        }
        if (request.getParameter("remark") != null) {
            creditOrder.setRemark(request.getParameter("remark"));
        }
        dao.update(creditOrder);

        return OperResult.CreateResult(OperResult.Success);
    }

    /**
     * 删除订单
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject deleteCreditOrder(HttpServletRequest request) {
        try {
            JSONArray ids = JSONArray.parseArray(request.getParameter("ids"));
            for (int i = 0; i < ids.size(); i++) {
                String id = ids.getString(i);
                CreditOrder creditOrder = dao.findById(id, CreditOrder.class);
                // 已下单返还积分
                creditOrder.setDel(true);
                dao.update(creditOrder);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return OperResult.onlyCreateResult(OperResult.Failed, e.getMessage());
        }
        
        return OperResult.CreateResult(OperResult.Success);
    }

	/**
	 * 添加成员——人员公共方法
	 * @param examination
	 * @param employeeId
	 */
	public void addEmployeeMember(CreditGoods examination, String employeeId) {
		CreditGoodsMember examinationMember = new CreditGoodsMember();
		examinationMember.setId(UUID.randomUUID().toString());
		Employee employee = employeeDao.findById(employeeId);
		examinationMember.setEmployee(employee);
		examinationMember.setOwner(examination);
		examinationMember.setAddTime(new Timestamp(System.currentTimeMillis()));
		examinationMember.setMemberType(TrainMemberType_Enum.employee);
 		dao.save(examinationMember);
		examination.getCourseMemberAllList().add(examinationMember);
	}

	/**
	 * 添加成员——部门公共方法
	 * @param examination
	 * @param departmentId
	 */
	public void addDepartmentMember(CreditGoods examination, String departmentId) {
		CreditGoodsMember examinationMember = new CreditGoodsMember();
		examinationMember.setId(UUID.randomUUID().toString());
		Department department = departmentDao.findById(departmentId);
		examinationMember.setDepartment(department);
		examinationMember.setOwner(examination);
		examinationMember.setAddTime(new Timestamp(System.currentTimeMillis()));
		examinationMember.setMemberType(TrainMemberType_Enum.departMent);
		dao.save(examinationMember);
		examination.getCourseMemberAllList().add(examinationMember);
	}

	/**
	 * 添加成员——职位公共方法
	 * @param examination
	 * @param quartersId
	 */
	public void addQuartersMember(CreditGoods examination, String quartersId) {
		CreditGoodsMember examinationMember = new CreditGoodsMember();
		examinationMember.setId(UUID.randomUUID().toString());
		Quarters quarters = dao.findById(quartersId, Quarters.class);
		examinationMember.setQuarters(quarters);
		examinationMember.setOwner(examination);
		examinationMember.setAddTime(new Timestamp(System.currentTimeMillis()));
		examinationMember.setMemberType(TrainMemberType_Enum.quarter);
 		dao.save(examinationMember);
		examination.getCourseMemberAllList().add(examinationMember);
	}
    
    // TODO 添加人员
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject addMallMember(HttpServletRequest request) {

    	try {
    		CreditGoods examination = dao.findById(request.getParameter("id"),CreditGoods.class);

    		if(examination.getIsClose())
    		{
    			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("l_0001"));
    		}
    		
    		List<MemberBasic> emList = examination.getCourseMemberAllList() ;

    		Set<String> existEmpIds=new HashSet<String>();//已存在的人员id集合
    		for(MemberBasic member :  emList) {
    			if(member.getEmployee() != null) {
    				existEmpIds.add(member.getEmployee().getId());
    			}
    		}

    		JSONArray ary = JSONArray.parseArray(request.getParameter("employee_ids"));

    		if( request.getParameter("type") != null && request.getParameter("type").equals("apply")) {//申请加入
    			ary=new JSONArray();
    			JSONObject obj =new JSONObject();
    			obj.put("id", GlobalInfo.getUserInfo());
    			ary.add(obj);
    		}

    		for (int i = 0; i < ary.size(); ++i) {
    			JSONObject eId =ary.getJSONObject(i);		

    			if (existEmpIds.contains(eId.getString("id"))) {
    				continue;
    			}
    			addEmployeeMember(examination, eId.getString("id"));
    		}
     		return OperResult.CreateResult(OperResult.Success);

    	} catch (Exception e) {

    		return OperResult.CreateResult(OperResult.Failed, e.getMessage());
    	}


    }

    //添加职位成员
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addMallQuartersMember(HttpServletRequest request) {

    	CreditGoods course = dao.findById(request.getParameter("id"),CreditGoods.class);
		if(course.getIsClose())
		{
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("l_0001")+"");
		}

		List<MemberBasic> e_Members = course.getCourseMemberAllList();

		JSONArray dyAry = JSONArray.parseArray(request.getParameter("datas"));

		for (int i = 0; i < dyAry.size(); ++i) {
			JSONObject temp = dyAry.getJSONObject(i);

			// 过滤已经添加的人员
			boolean bfind = false;
			for (int j = 0; j < e_Members.size(); ++j) {
				MemberBasic oCur = e_Members.get(j);

				if (oCur.getQuarters()  != null && oCur.getQuarters().getId().equals(temp.getString("id"))) {
					bfind = true;
					break;
				}
			}
			if (bfind) {
				continue;
			}
			addQuartersMember(course, temp.getString("id"));
		}
		return OperResult.CreateResult(OperResult.Success);
	
    }

	//添加部门成员
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addMallDepartmentMember(HttpServletRequest request) {

    	CreditGoods examination = dao.findById(request.getParameter("id"),CreditGoods.class);
		
		if(examination.getIsClose())
		{
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("l_0001"));
		}
		
		List<MemberBasic> e_Members = examination.getCourseMemberAllList() ;

		JSONArray dyAry = JSONArray.parseArray(request.getParameter("department_ids"));

		for (int i = 0; i < dyAry.size(); ++i) {
			JSONObject temp = dyAry.getJSONObject(i);

			// 过滤已经添加的人员
			boolean bfind = false;
			for (int j = 0; j < e_Members.size(); ++j) {
				MemberBasic oCur = e_Members.get(j);

				if (oCur.getDepartment() != null && oCur.getDepartment().getId().equals(temp.getString("id"))) {
					bfind = true;
					break;
				}
			}
			if (bfind) {
				continue;
			}
			addDepartmentMember(examination, temp.getString("id"));
		}
		return OperResult.CreateResult(OperResult.Success);
	
    }

	//查询成员列表
	public JSONObject selectMallMember(HttpServletRequest request) {

		String id = request.getParameter("id");
		List<String> oFitlerList = new ArrayList<String>();
		
		oFitlerList.add("   E.owner.id=\'" + id + "\'");
		// 分页
		int nTotalCount = 0;

		DataTable oTable = TableHelper.CreateTable(request);

		int nRow = TableHelper.parseRows(request);

		int nStartIndex = TableHelper.parseStartIndex(request);
		// 排序
		Comparator<CreditGoodsMember> qComparator=null;
		String order = "";
		if (request.getParameter("sidx").toString().equals("name")) {
			Function<CreditGoodsMember, String> function=CreditGoodsMember::getName;
			qComparator=Comparator.comparing(function);
			
		} else if (request.getParameter("sidx").toString().equals("addtime")) {
			order = " order by E.addTime " + request.getParameter("sord").toString();
		} else if (request.getParameter("sidx").toString().equals("type")) {
			order = " order by E.memberType " + request.getParameter("sord").toString();
		}
		// 分页
		List<CreditGoodsMember> examinationMemberDaoList = dao.findByHQL("from CreditGoodsMember as E " + TableHelper.buildfilter(oFitlerList, true) + order,CreditGoodsMember.class);

		if (request.getParameter("name") != null && !request.getParameter("name").isEmpty()) {
			examinationMemberDaoList=examinationMemberDaoList.stream().filter(x->x.getName().contains(request.getParameter("name"))).collect(Collectors.toList());
		}
		
		examinationMemberDaoList=examinationMemberDaoList.stream().filter(x->(
				x.getEmployee() != null && !x.getEmployee().getDeleted() && x.getEmployee().getnState().equals(EmployeeState.WORK) ||
				x.getDepartment() != null && !x.getDepartment().getDeleted() ||
				x.getQuarters() != null && !x.getQuarters().getIsDel()
				)).collect(Collectors.toList());
		nTotalCount=examinationMemberDaoList.size();
		
		if(qComparator != null){
			String sortType=request.getParameter("sord");
			if(sortType.equals("desc")) {			
				qComparator=qComparator.reversed();//降序
			}
			examinationMemberDaoList.sort(qComparator);// 按照名称
		}
		for (int i = nStartIndex; (i < nStartIndex + nRow)&& i < nTotalCount; ++i) {
			DataRow oRow = oTable.newRow();
			CreditGoodsMember examinationMember=examinationMemberDaoList.get(i);
			Employee em = examinationMember.getEmployee();

			String sName = "";

			String type = "";

			if (em != null) {

				sName = em.getName();

				type = ""+LangHelper.getMessage("auto_1763")+"";

			} 
			
			else if(examinationMember.getQuarters() != null){
				sName = examinationMember.getQuarters().getName();

				type = ""+LangHelper.getMessage("3000_38")+"";
			}
			else if(examinationMember.getDepartment() != null){
				sName = examinationMember.getDepartment().getName();

				type = ""+LangHelper.getMessage("2001_10")+"";
			}
			oRow.setValue("id", examinationMember.getId());

			oRow.setValue("name", sName);// 根据存储的资源文件key获取

			oRow.setValue("type", type);

			oRow.setValue("addtime", examinationMember.getAddTime().toString());

			oTable.addRow(oRow);
		}

		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}

	//删除成员
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject deleteMallMember(HttpServletRequest request) {
    	
		String ids = request.getParameter("id");

		JSONArray ary = JSONArray.parseArray(ids);

		for (int i = 0; i < ary.size(); ++i) {
			CreditGoodsMember examinationMember = dao.findById(ary.getString(i),CreditGoodsMember.class);
			
			if(examinationMember.getOwner().hasExecute(examinationMember))
			{
			return	OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("z_0644")+"");
			}
			if(examinationMember.getOwner().getIsClose())
			{
				return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("l_0001")+"");
			}
			
			examinationMember.getOwner().getCourseMemberAllList().remove(examinationMember);
			
			examinationMember.setOwner(null);
			dao.delete(examinationMember);
		}
		return OperResult.CreateResult(OperResult.Success);
	
    }

}
