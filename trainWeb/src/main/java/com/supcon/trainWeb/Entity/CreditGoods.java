package com.supcon.trainWeb.Entity;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.commonResource.Entity.GlobleCodeMsg;
import com.supcon.commonResource.Entity.enumClass.FileDirectory_Enum;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.util.DistributionBaseMgr;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.TrainingCert;
import com.supcon.organizeEntity.TrainingMedal;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.springframework.web.multipart.MultipartFile;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.sql.Timestamp;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 积分商品
 * @author lijiaxin
 * @date 2024年3月15日
 */
@Entity
@Table
public class CreditGoods extends TrainBasic {

    public CreditGoods() {
        setCreateTime(CommonHelper.getNew());
        setState(TrainState.nopublish);
        setAdminSet(new HashSet<>());
        setCreditOrderSet(new HashSet<>());
    }
    
    // 名称
    @Column
    private String name;

    // 编码
    @Column
    private String code;

    // 类别
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "typeid")
    private CommTree type;

    // 图片
    @Column
    @Lob
    private String img;

    // 简介
    @Lob
    private String remark;

    // 兑换积分
    @Column
    private Double creditPointNum;

    // 样式
    @Column
    private String style;

    // 规格
    @Column
    private String specification;

    // 库存
    @Column
    private Integer stock;

    // 创建人
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn
    private Employee createBy;
    
    // 创建时间
    @Column
    private Date createTime;

    // 发布状态
    @Column
    private	TrainState state;

    // 权限管理
    @ManyToMany(fetch=FetchType.LAZY)
    @JoinColumn(name = "Employee_id")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    private Set<Employee> adminSet;

    // 订单
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn
    private Set<CreditOrder> creditOrderSet;

    // 删除标志位
    @Column
    private Boolean isDel;
    
    
    /**
	 * 是否公开
	 * */
	@Column
	private	Boolean isPublic;
	

    @Override
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String getCode() {
        return code;
    }

    @Override
    public void setCode(String code) {
        this.code = code;
    }

    @Override
    public CommTree getType() {
        return type;
    }

    public void setType(CommTree type) {
        this.type = type;
    }

    public String getImg() {
        return img;
    }

    public void setImg(String img) {
        this.img = img;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Double getCreditPointNum() {
        return creditPointNum;
    }

    public void setCreditPointNum(Double creditPointNum) {
        this.creditPointNum = creditPointNum;
    }

    public String getStyle() {
        return style;
    }

    public void setStyle(String style) {
        this.style = style;
    }

    public String getSpecification() {
        return specification;
    }

    public void setSpecification(String specification) {
        this.specification = specification;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public Employee getCreateBy() {
        return createBy;
    }

    public void setCreateBy(Employee createBy) {
        this.createBy = createBy;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public TrainState getState() {
        return state;
    }

    public void setState(TrainState state) {
        this.state = state;
    }

    public Set<Employee> getAdminSet() {
        return adminSet;
    }

    public void setAdminSet(Set<Employee> adminSet) {
        this.adminSet = adminSet;
    }

    public Set<CreditOrder> getCreditOrderSet() {
        return creditOrderSet;
    }

    public void setCreditOrderSet(Set<CreditOrder> creditOrderSet) {
        this.creditOrderSet = creditOrderSet;
    }

    public Boolean getDel() {
        return isDel != null ? isDel : false;
    }

    public void setDel(Boolean del) {
        isDel = del;
    }
    
    

    public Boolean getIsPublic() {
		return isPublic != null ? isPublic : false;
	}

	public void setIsPublic(Boolean isPublic) {
		this.isPublic = isPublic;
	}

	@Override
    public boolean getPubState() {
        return getState().equals(TrainState.publish);
    }

    @Override
    public void setPubState(boolean publishState) {
        super.setPubState(publishState);
        setState(publishState ? TrainState.publish : TrainState.nopublish);
    }

    public CreditGoods clone(Session session, BaseDaoNoGenerics dao) throws CloneNotSupportedException {
        CreditGoods creditGoods = (CreditGoods) super.clone();
        creditGoods.setId(UUID.randomUUID().toString());
        creditGoods.setCreateTime(CommonHelper.getNew());
        creditGoods.setAdminSet(new HashSet<>());
        creditGoods.setCreditOrderSet(new HashSet<>());
        creditGoods.setCourseMemberList(new ArrayList<>());
        creditGoods.setHandlers(new HashSet<Employee>());
        creditGoods.setQuestionnaireMemberAnswerList(new HashSet<QuestionnaireMemberAnswer>());
        creditGoods.setMedalSet(new HashSet<TrainingMedal>());
        creditGoods.setCertSet(new HashSet<TrainingCert>());
        dao.save(session, creditGoods);

        return creditGoods;
    }

    @Override
    public CreditGoods copy(Session session, BaseDaoNoGenerics dao, Boolean copyMember) throws Exception {
        CreditGoods c_creditGoods = clone(session, dao);
        c_creditGoods.setSourceId(this.getSourceId() != null ? this.getSourceId() : this.getId());
        c_creditGoods.setCode(GlobleCodeMsg.getInstance().getMaxCreditGoodsStr(dao, session));
        c_creditGoods.setIsClose(false);
        c_creditGoods.setPubState(false);
        c_creditGoods.setCreateTime(CommonHelper.getNew());
        c_creditGoods.setCreateBy(dao.findById(session, GlobalInfo.getUserInfo(), Employee.class));
        dao.save(session, c_creditGoods);

        if (StringUtils.isNotBlank(c_creditGoods.getImg())) {
            // 复制封面文件，防止共用
            String newPath = CommonHelper.copyFileInSameDir(DistributionBaseMgr.download(c_creditGoods.getImg()));
            if (!newPath.isEmpty()) {
                c_creditGoods.setImg(newPath.replace(DistributionBaseMgr.download("").getPath(), "").replaceAll("\\\\", "/"));
                File file = new File(newPath);
                DistributionBaseMgr.upload(file, c_creditGoods.getImg());
            } else {
                c_creditGoods.setImg(null);
            }
        }
        c_creditGoods.setCourseMemberList(new ArrayList<>());
        // 复制成员
        if (copyMember) {
            for (MemberBasic memberBasic : this.getCourseMemberListEx()) {
                if (memberBasic == null) {
                    continue;
                }
                CreditGoodsMember member = (CreditGoodsMember) memberBasic.getCopy();
                member.setOwner(c_creditGoods);
                member.setCreatetime(CommonHelper.getNew());
				member.setAddTime(new Timestamp(System.currentTimeMillis()));
                c_creditGoods.getCourseMemberAllList().add(member);
                dao.save(session, member);
            }
        }

        return c_creditGoods;
    }

    public void Update(HttpServletRequest request, MultipartFile[] fromFile, BaseDaoNoGenericsImp dao) {
        CreditGoods creditGoods = this;
        creditGoods.setName(request.getParameter("name"));
        creditGoods.setType(dao.findById(request.getParameter("typeid"), CommTree.class));
        creditGoods.setRemark(request.getParameter("remark"));
        creditGoods.setCreditPointNum(Double.parseDouble(request.getParameter("creditPointNum")));
        creditGoods.setStyle(request.getParameter("style"));
        creditGoods.setSpecification(request.getParameter("specification"));
        creditGoods.setStock(Integer.parseInt(request.getParameter("stock")));
        creditGoods.setCreateBy(dao.findById(GlobalInfo.getUserInfo(), Employee.class));
        creditGoods.setState(TrainState.nopublish);
        creditGoods.setIsPublic(Boolean.parseBoolean(request.getParameter("isPublic")));
        if (StringUtils.isNotBlank(request.getParameter("startTime"))) {
            try {
                creditGoods.setStartTimeTamp(CommonHelper.PaserToTimestammp(request.getParameter("startTime"), "yyyy-MM-dd HH:mm"));
            } catch (ParseException e) {
                e.printStackTrace();
            }
        } else {
            creditGoods.setStartTimeTamp(null);
        }
        if (StringUtils.isNotBlank(request.getParameter("endTime"))) {
            try {
                creditGoods.setEndTimeTamp(CommonHelper.PaserToTimestammp(request.getParameter("endTime"), "yyyy-MM-dd HH:mm"));
            } catch (ParseException e) {
                e.printStackTrace();
            }
        } else {
            creditGoods.setEndTimeTamp(null);
        }

        if (fromFile != null && fromFile.length > 0) {
            try {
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
                creditGoods.setImg(imgArray.toJSONString());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public JSONObject getJSONData() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("id", this.getId());
        jsonObject.put("code", this.getCode());
        jsonObject.put("name", this.getName());
        jsonObject.put("typeid", this.getType() != null ? this.getType().getId() : "");
        jsonObject.put("type", this.getType() != null ? this.getType().getName() : "");
        jsonObject.put("img", this.getImg() != null ? this.getImg() : "");
        jsonObject.put("pubState", this.getPubState());
        jsonObject.put("remark", this.getRemark() != null ? this.getRemark() : "");
        jsonObject.put("creditPointNum", this.getCreditPointNum() != null ? this.getCreditPointNum() : 0);
        jsonObject.put("style", this.getStyle() != null ? this.getStyle() : "");
        jsonObject.put("specification", this.getSpecification() != null ? this.getSpecification() : "");
        jsonObject.put("stock", this.getStock() != null ? this.getStock() : 0);
        jsonObject.put("startTime", this.getStartTimeTamp() != null ? this.getStartTimeTamp() : "");
        jsonObject.put("endTime", this.getEndTimeTamp() != null ? this.getEndTimeTamp() : "");
        jsonObject.put("createTime", this.getCreateTime());
        jsonObject.put("createBy", this.getCreateBy().getName());
        jsonObject.put("isPublic", this.getIsPublic());

        return jsonObject;
    }
    
    //获取指定员工是否参与购物
    public boolean hasExecute(Employee employee)
    {
    	Set<CreditOrder> setData = getCreditOrderSet();
    	List<CreditOrder> allOrderList = setData != null ? 
    			setData.stream().filter(u->u.getEmployee().equals(employee)).collect(Collectors.toList()):
    		new ArrayList<CreditOrder>();
    	return !allOrderList.isEmpty();
    }
    
    //是否参与购物
    public boolean hasExecute(CreditGoodsMember examinationMember) {
		
		if(examinationMember.getEmployee() != null && !examinationMember.getEmployee().getDeleted())
		{
			if(this.hasExecute(examinationMember.getEmployee()))
			{
				return true;
			}
		}
		if(examinationMember.getDepartment() != null && !examinationMember.getDepartment().getDeleted())
		{
			for(Employee iter : examinationMember.getDepartment().getEmployeeListEx())
			{
				if(this.hasExecute(iter))
				{
					return true;
				}
			}
		}
		if(examinationMember.getQuarters()!= null && !examinationMember.getQuarters().getIsDel())
		{
			Set<Employee> memberMap =examinationMember.getQuarters().getEmployeeMapEx();
			for(Employee iter : memberMap)
			{
				if( this.hasExecute(iter))
				{
					return true;
				}
			}
		}
		 
		return false;
	}

    /**
     * 商品订单量
     * @return 订单数量
     */
    public Integer getOrderTotal() {
    	Set<CreditOrder> creditOrders =  getCreditOrderSet();
    	return creditOrders !=  null ? creditOrders.size() : 0;
    }

    /**
     * 商品销量
     * @return total
     */
    public Integer getSalesNum() {
        int total = 0;
        Set<CreditOrder> creditOrders = getCreditOrderSet();
        for (CreditOrder creditOrder : creditOrders) {
            if (creditOrder.getNumber() != null) {
                total += creditOrder.getNumber();
            }
        }

        return total;
    }
    
}
