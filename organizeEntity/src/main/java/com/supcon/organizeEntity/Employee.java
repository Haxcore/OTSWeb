package com.supcon.organizeEntity;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.commonResource.Entity.DataDictionaryItem;
import com.supcon.commonResource.Entity.GlobleCodeMsg;
import com.supcon.commonResource.Entity.SystemSetting;
import com.supcon.commonResource.Entity.enumClass.Boolean_Enum;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.SMUtil;
import com.supcon.commonResource.util.DistributionBaseMgr;
import com.supcon.commonResource.util.JavaOpenfireUtil;
import com.supcon.organizeEntity.enumClass.ImproveMethod_Enum;

import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Cascade;

import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.Lob;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.servlet.http.HttpServletRequest;

import java.sql.Date;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Entity 
@Table
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)  
public class Employee   extends Organize {

	public Employee()
	{
		 
		nState = EmployeeState.WORK;
		nSex=EmployeeSex.MAN;
		//setPendingSet(new  HashMap<String, PendingTableItem> ());
        setDegreeSet(new HashSet<Degree>());
        setHonorSet(new HashSet<Honor>());
        setProfessionalTitleSet(new HashSet<ProfessionalTitle>());
        setProfessionalQualificationSet(new HashSet<ProfessionalQualification>());
        setTalentList(new ArrayList<CommTree>());
        setCompanys(new ArrayList<Department>());
        setCertSet(new HashSet<EmployeeTrainingCert>());
        setMedalSet(new HashSet<EmployeeTrainingMedal>());
		setRemoteRecordSet(new HashSet<>());
        setSaasAppCodeSet(new HashSet<String>());
	}
	@Column(name="userName")
	private String userName;
	
	@Column  
	private String quartersLeave;
	
	@Column(name="password")
 	private String password;

	
	@Column(name="email")
	private String Email;
	
	
	@Column(name="headportraitUrlServerPath")
	private String headportraitUrlServerPath;
	
	@Column
	private	String signImgServerPath;//保存电子签章图片在服务器的相对路径
	
	@Column(nullable=true)
	private	Timestamp  modifySignImgTime;//签章图片上传时间
	
	@Column
	private Integer loginAttempts;//登录失败次数
	
	@Column(nullable=true)
	private	Timestamp  lastLoginFailureTime;//上次登录失败时间
	
	@Column
	private Boolean isLocked;//锁定状态
	
	@Column
	private Boolean isAdminUser;//管理员端用户
	
	@Column
	private Double totalCreditScore;//积分总数目，积分更新时更新

	@Column
	private Double tickets;//点券总数目，积分更新或者订单更新时更新
	
	@ElementCollection
	@Column(nullable = true)
	private Set<String> saasAppCodeSet;//人员saas应用编码

	public Set<String> getSaasAppCodeSet() {
		return saasAppCodeSet;
	}

	public void setSaasAppCodeSet(Set<String> saasAppCodeSet) {
		this.saasAppCodeSet = saasAppCodeSet;
	}

	public String getHeadportraitUrlServerPath() {
		return headportraitUrlServerPath;
	}

	public void setHeadportraitUrlServerPath(String headportraitUrlServerPath) {
		this.headportraitUrlServerPath = headportraitUrlServerPath;
	}

	public String getEmail() {
		return Email;
	}

	public void setEmail(String email) {
		Email = email;
	}

	public String getPhone() {
		return SMUtil.smDecrypt(phone);
	}

	public void setPhone(String phone) {
		this.phone =SMUtil.smEncrypt(phone);
	}

	public String getHomeaddress() {
		return SMUtil.smDecrypt(homeaddress);
	}

	public void setHomeaddress(String homeaddress) {
		this.homeaddress = SMUtil.smEncrypt(homeaddress);
	}
	
	public Date getBirthDate() {

		return birthDate;
	}

	public void setBirthDate(Date birthDate) {

		this.birthDate=birthDate;

	}	

	public Date getSmBirthDate() {
		
		if(smBirthDate == null || smBirthDate.isEmpty()) {//加密的时间字段为空 原来数据不为空
			
			return  getBirthDate();			
			
		}else {//拓展数据存在
			//string -> java.sql.Date
			
			SimpleDateFormat sdf =new SimpleDateFormat("yyyy-M");
			
			Date date =null;
			
			try {
				date =new Date(sdf.parse(SMUtil.smDecrypt(smBirthDate)).getTime());
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			return date;
		}
		
 	}

	public void setSmBirthDate(String smBirthDate) {
		this.smBirthDate = SMUtil.smEncrypt(smBirthDate);
	}

	public Date getEnterWorkDate() {
		return enterWorkDate;
	}

	public void setEnterWorkDate(Date enterWorkDate) {
		this.enterWorkDate = enterWorkDate;
	}

	public String getPoliticalStatus() {
		return politicalStatus;
	}

	public void setPoliticalStatus(String politicalStatus) {
		this.politicalStatus = politicalStatus;
	}

	public String getNation() {
		return nation;
	}

	private void setNation(String nation) {
		this.nation = nation;
	}
	
	

	public String getCertificateType() {
		return certificateType;
	}

	public void setCertificateType(String certificateType) {
		this.certificateType = certificateType;
	}

	public DataDictionaryItem getNationDicItem() {
		return nationDicItem;
	}

	public void setNationDicItem(DataDictionaryItem nationDicItem) {
		this.nationDicItem = nationDicItem;
	}
	
	public String getCertificateNumber() {
		return  SMUtil.smDecrypt(certificateNumber);
	}

	public void setCertificateNumber(String certificateNumber) {
		this.certificateNumber = SMUtil.smEncrypt(certificateNumber);
	}

	public String getOfficePhone() {
		return officePhone;
	}

	public void setOfficePhone(String officePhone) {
		this.officePhone = officePhone;
	}
	@Column(name="phone")
	private String phone;
	

	@Column(name="homeaddress")
	private String homeaddress;
	
	@Column(name="birthDate")
	private	Date birthDate;
	
	@Column(name="birthDateSM",nullable = true)
	private	String smBirthDate;//存储加密的时间
	
	@Column(name="enterWorkDate")
	private	Date enterWorkDate;
	
	@Column(name="politicalStatus")
	private String politicalStatus;
	
	@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="politicalStatusDicItem") 
    private DataDictionaryItem politicalStatusDicItem;//政治面貌字典项
	
	@Column(name="nation")
	private String nation;
	
	@Column(name="certificateType")
	private String certificateType;
	
	@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="certificateTypeDicItem") 
    private DataDictionaryItem certificateTypeDicItem;//证件类型字典项
	
	
	@Column(name="certificateNumber")
	private String certificateNumber;
	
	@Column(name="officePhone")
	private String officePhone;
	
	@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="nationDicItem") 
    private DataDictionaryItem nationDicItem;//民族类型字典项
	
	// 安全资质审核记录
	@Column
	@Lob
	private String reviewRecord;

	// 安全资质是否达标
	@Column
	private Boolean compliant;

	// 计划达标时间
	@Column
	private Date planCompliantTime;

	// 达标整改措施
	@Column
	private ImproveMethod_Enum improveMethod;
	
	//合盛硅业、海南同步人员的员工号
	@Column(name="clerkcode",nullable = true)
	private String clerkcode;
	
	//海南同步人员的员工编号，同一个系统中可能用户账户下有多个账户
	@Column(name="clerkNumber",nullable = true)
	private String clerkNumber;

	public String getReviewRecord() {
		return reviewRecord;
	}

	public void setReviewRecord(String reviewRecord) {
		this.reviewRecord = reviewRecord;
	}

	public Boolean getCompliant() {
		return compliant;
	}

	public void setCompliant(Boolean compliant) {
		this.compliant = compliant;
	}

	public Date getPlanCompliantTime() {
		return planCompliantTime;
	}

	public void setPlanCompliantTime(Date planCompliantTime) {
		this.planCompliantTime = planCompliantTime;
	}

	public ImproveMethod_Enum getImproveMethod() {
		return improveMethod;
	}

	public void setImproveMethod(ImproveMethod_Enum improveMethod) {
		this.improveMethod = improveMethod;
	}

	public String getUserName() {
		return userName;
	}
	
	/* public   PendingTableItem pickAndRemovePendingItem(String strTableID)
     {

         if (getPendingSet().containsKey(strTableID))
         {
        	 PendingTableItem Item = getPendingSet().get(strTableID);

             getPendingSet().remove(Item.getTable().getId());

             return Item;
         }
         return null;
     }*/
	 
	 
	public void setUserName(String userName) {
		this.userName = userName;
	}
	public String getPassword() {
		return SMUtil.smDecrypt(password);
	}
	public void setPassword(String password) {
		this.password = SMUtil.smEncrypt(password);
	}
	
	public Department getDepartment() {
		return department;
	}

	public void setDepartment(Department department) {
		this.department = department;
	}

	@ManyToOne(fetch=FetchType.LAZY)//删除时撤销所有的外键关联
    @JoinColumn(name="quarters",nullable=true)
	private Quarters quarters;
	
	@ManyToOne(fetch=FetchType.LAZY )//删除时撤销所有的外键关联
    @JoinColumn(name="parentdep",nullable=true)
	
	public Department department;
	
	
	@Column
	private EmployeeState  nState;
	
	public EmployeeState getnState() {
		return nState;
	}

	public void setnState(EmployeeState nState) {
		this.nState = nState;
	}
	@Column
	private EmployeeSex  nSex;
	
	
	//转岗状态
	@Column(name="rangeTraining",nullable = true)
	private Boolean  rangeTraining;
	
	public EmployeeSex getnSex() {
		return nSex;
	}

	public void setnSex(EmployeeSex nSex) {
		this.nSex = nSex;
	}

	public enum EmployeeSex {

		MAN(1),//男
		WOMAN(2); //女
		private final int value; 
		EmployeeSex(int value) {
	        this.value = value;
	    }

	    public int getValue() {
	        return value;
	    }
	    
	}
	
	
	
	public DataDictionaryItem getPoliticalStatusDicItem() {
		return politicalStatusDicItem;
	}

	public void setPoliticalStatusDicItem(DataDictionaryItem politicalStatusDicItem) {
		this.politicalStatusDicItem = politicalStatusDicItem;
	}

	public DataDictionaryItem getCertificateTypeDicItem() {
		return certificateTypeDicItem;
	}

	public void setCertificateTypeDicItem(DataDictionaryItem certificateTypeDicItem) {
		this.certificateTypeDicItem = certificateTypeDicItem;
	}
	/*@OneToMany(fetch = FetchType.LAZY, targetEntity=PendingTableItem.class)
	@JoinColumn(name="EmployeeID") 
	@Cascade(value=org.hibernate.annotations.CascadeType.SAVE_UPDATE)
	@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
	private Map<String, PendingTableItem> pendingSet;//待审批的单据
	*/
	
	@ManyToMany( fetch = FetchType.LAZY)
    @JoinTable(name="Employee_CommTree" )
	private List<CommTree> talentList;//所属人才库
	
	@ManyToMany( fetch = FetchType.LAZY)
    @JoinTable(name="Employees_Departments" )
	private List<Department> companys;//所属公司

	public List<Department> getCompanys() {
		return companys;
	}

	public void setCompanys(List<Department> companys) {
		this.companys = companys;
	}

	public List<CommTree> getTalentList() {
		return talentList;
	}

	public void setTalentList(List<CommTree> talentList) {
		this.talentList = talentList;
	}

	/*public void addPendingItem(PendingTableItem oItem) {
		// TODO Auto-generated method stub
		
		getPendingSet().put(oItem.getTable().getId() ,  oItem);
	}*/

	public Quarters getQuarters() {
		return quarters;
	}

	public void setQuarters(Quarters quarters) {
		this.quarters = quarters;
	}

/*	public Map<String, PendingTableItem> getPendingSet() {
		return pendingSet;
	}

	public void setPendingSet(Map<String, PendingTableItem> pendingSet) {
		this.pendingSet = pendingSet;
	}*/
	
	@OneToMany(fetch = FetchType.LAZY, targetEntity=Degree.class)
	@JoinColumn(name="EmployeeID") 
	@Cascade(value=org.hibernate.annotations.CascadeType.SAVE_UPDATE)
	@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
	private Set<Degree> degreeSet;//学历学位信息集合

	
	@OneToMany(fetch = FetchType.LAZY, targetEntity=Honor.class)
	@JoinColumn(name="EmployeeID") 
	@Cascade(value=org.hibernate.annotations.CascadeType.SAVE_UPDATE)
	@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
	private Set<Honor> honorSet;//荣誉信息集合
	
	@OneToMany(fetch = FetchType.LAZY, targetEntity=Antecedents.class)
	@JoinColumn(name="eid") 
	@Cascade(value=org.hibernate.annotations.CascadeType.ALL)
	private Set<Antecedents> antecedents;//履历
	
	@OneToMany(fetch = FetchType.LAZY, targetEntity = ProfessionalTitle.class)
	@JoinColumn(name = "EmployeeID")
	@Cascade(value = org.hibernate.annotations.CascadeType.SAVE_UPDATE)
	@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
	private Set<ProfessionalTitle> professionalTitleSet;    // 职位信息集合
	
	@OneToMany(fetch = FetchType.LAZY, targetEntity = ProfessionalQualification.class)
	@JoinColumn(name = "EmployeeID")
	@Cascade(value = org.hibernate.annotations.CascadeType.SAVE_UPDATE)
	@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
	private Set<ProfessionalQualification> professionalQualificationSet;    // 职业资格集合
	
	@OneToMany(fetch = FetchType.LAZY, targetEntity=EmployeeTrainingCert.class)
	@JoinColumn(name="EmployeeID") 
	@Cascade(value=org.hibernate.annotations.CascadeType.SAVE_UPDATE)
	@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
	private Set<EmployeeTrainingCert> certSet;//证书集合
	
	@OneToMany(fetch = FetchType.LAZY, targetEntity=EmployeeTrainingMedal.class)
	@JoinColumn(name="MedalEmployeeID") 
	@Cascade(value=org.hibernate.annotations.CascadeType.SAVE_UPDATE)
	@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
	private Set<EmployeeTrainingMedal> medalSet;//勋章集合

	@OneToMany(fetch = FetchType.LAZY, targetEntity = RemoteRecord.class)
	@JoinColumn
	@Cascade(value = org.hibernate.annotations.CascadeType.SAVE_UPDATE)
	@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
	private Set<RemoteRecord> remoteRecordSet;    // 云培训进入节点记录集合
	
	
	public Double getTotalCreditScore() {
		return totalCreditScore != null ? totalCreditScore : 0;
	}

	public void setTotalCreditScore(Double totalCreditScore) {
		this.totalCreditScore = totalCreditScore;
	}

	public Double getTickets() {
		return tickets != null ? tickets : 0;
	}

	public void setTickets(Double tickets) {
		this.tickets = tickets;
	}

	public Set<Antecedents> getAntecedents() {
		return antecedents;
	}

	public void setAntecedents(Set<Antecedents> antecedents) {
		this.antecedents = antecedents;
	}

	public Set<Honor> getHonorSet() {
		return honorSet;
	}

	public void setHonorSet(Set<Honor> honorSet) {
		this.honorSet = honorSet;
	}

	public Set<ProfessionalTitle> getProfessionalTitleSet() {
		return professionalTitleSet;
	}

	public void setProfessionalTitleSet(Set<ProfessionalTitle> professionalTitleSet) {
		this.professionalTitleSet = professionalTitleSet;
	}

	public Set<ProfessionalQualification> getProfessionalQualificationSet() {
		return professionalQualificationSet;
	}

	public void setProfessionalQualificationSet(Set<ProfessionalQualification> professionalQualificationSet) {
		this.professionalQualificationSet = professionalQualificationSet;
	}

	public Set<Degree> getDegreeSet() {
		return degreeSet;
	}

	public void setDegreeSet(Set<Degree> degreeSet) {
		this.degreeSet = degreeSet;
	}

	public String getQuartersLeave() {
		return quartersLeave;
	}

	public void setQuartersLeave(String quartersLeave) {
		this.quartersLeave = quartersLeave;
	}
	
	public void setEffectiveStartDate(Date effectiveStartDate) {
	}

	public void setEffectiveEndDate(Date effectiveEndDate) {
	}
	
	public Date getEffectiveStartDate() {
		return null;
	}
	public Date getEffectiveEndDate() {
		return null;
	}	
	
	public String getClerkcode() {
		return clerkcode;
	}

	public void setClerkcode(String clerkcode) {
		this.clerkcode = clerkcode;
	}

	public Boolean getRangeTraining() {
		return rangeTraining;
	}

	public void setRangeTraining(Boolean rangeTraining) {
		this.rangeTraining = rangeTraining;
	}
	
	

	public Set<EmployeeTrainingCert> getCertSet() {
		return certSet;
	}

	public void setCertSet(Set<EmployeeTrainingCert> certSet) {
		this.certSet = certSet;
	}

	public Set<EmployeeTrainingMedal> getMedalSet() {
		return medalSet;
	}

	public void setMedalSet(Set<EmployeeTrainingMedal> medalSet) {
		this.medalSet = medalSet;
	}

	public Set<RemoteRecord> getRemoteRecordSet() {
		return remoteRecordSet;
	}
	
	//过滤时间为空的记录,按照开始时间，降序排列
	public List<RemoteRecord> getRemoteRecordSetEx() {
		List<RemoteRecord> datas =new ArrayList<RemoteRecord>();
		if(remoteRecordSet != null && remoteRecordSet.size() > 0){
			datas = remoteRecordSet.stream().filter(u->u.getStartTime() != null && u.getEndTime() != null).
			sorted(Comparator.comparing(RemoteRecord::getStartTime).reversed()).
			collect(Collectors.toList());
		}
		return datas;
	}

	public void setRemoteRecordSet(Set<RemoteRecord> remoteRecordSet) {
		this.remoteRecordSet = remoteRecordSet;
	}

	public Boolean getIsAdminUser() {
		return isAdminUser == null ? false : isAdminUser;
	}

	public void setIsAdminUser(Boolean isAdminUser) {
		this.isAdminUser = isAdminUser;
	}

	public EmployeePendingSet getEmployeePendingSet(BaseDaoNoGenericsImp dao,Session session) {
		try {
			List<EmployeePendingSet> ePendingSet=null;
			if(session == null){
				ePendingSet=dao.findByHQL("from EmployeePendingSet as E where E.employee.id='" +this.getId() +"'",EmployeePendingSet.class);
			}else{
				ePendingSet=dao.findByHQL(session,"from EmployeePendingSet as E where E.employee.id='" +this.getId() +"'",EmployeePendingSet.class);
			}	
			return ePendingSet !=null && ePendingSet.size() >0 ? ePendingSet.get(0) : new EmployeePendingSet();
		} catch (Exception e) {
			e.printStackTrace();
			return new EmployeePendingSet();
		}
	} 
	
	public void saveOrUpdateEmployeePendingSet(EmployeePendingSet ePendingSet,BaseDaoNoGenericsImp dao,Session session) {
		if(session == null){
			dao.saveOrUpdate(ePendingSet);
		}else{
			dao.saveOrUpdate(session,ePendingSet);
		}
	}
	
	public Map<String, PendingTableItem> getPendingSet(BaseDaoNoGenericsImp dao,Session session) {
		
		return getEmployeePendingSet(dao,session).getPendingSet();
	}

	public void setPendingSet(Map<String, PendingTableItem> pendingSet,BaseDaoNoGenericsImp dao,Session session) {
		
		EmployeePendingSet ePendingSet=getEmployeePendingSet(dao,session);
		ePendingSet.setEmployee(this);
		ePendingSet.setPendingSet(pendingSet);
		saveOrUpdateEmployeePendingSet(ePendingSet,dao,session);
	}
	
	 public   PendingTableItem pickAndRemovePendingItem(String strTableID,BaseDaoNoGenericsImp dao,Session session)
     {
		EmployeePendingSet ePendingSet=getEmployeePendingSet(dao,session);
         if (ePendingSet.getPendingSet().containsKey(strTableID))
         {
        	 PendingTableItem Item = ePendingSet.getPendingSet().get(strTableID);
        	 ePendingSet.getPendingSet().remove(Item.getTable().getId());
        	 saveOrUpdateEmployeePendingSet(ePendingSet,dao,session);
             return Item;
         }
         return null;
     }
	 
	 public void addPendingItem(PendingTableItem oItem,BaseDaoNoGenericsImp dao,Session session) {
		 // TODO Auto-generated method stub
		 EmployeePendingSet ePendingSet=getEmployeePendingSet(dao,session);
		 ePendingSet.setEmployee(oItem.getPendingEmployee());
		 ePendingSet.getPendingSet().put(oItem.getTable().getId(),oItem);
		 saveOrUpdateEmployeePendingSet(ePendingSet,dao,session);
		 
	 }
	 
	 //判断当前账号是否为管理员
	 public boolean isAdmin(){		
			return  this.getDepartment()  == null ;
	 }
	 @Override
	 public String getName() {
		 return this.name;
	 }

	public String getSignImgServerPath() {
		return signImgServerPath;
	}

	public void setSignImgServerPath(String signImgServerPath) {
		this.signImgServerPath = signImgServerPath;
	}

	public Timestamp getModifySignImgTime() {
		return modifySignImgTime;
	}

	public void setModifySignImgTime(Timestamp modifySignImgTime) {
		this.modifySignImgTime = modifySignImgTime;
	}

	public void getJSONData(JSONObject json) {
		json.put("id", this.getId());
		json.put("name", this.getName());
		json.put("code", this.getCode());
		json.put("depCode", this.getDepartment().getCode());
		json.put("depName", this.getDepartment().getName());
		if(this.getQuarters() != null) {//访客职位为空
			json.put("quartCode", this.getQuarters().getCode());
			json.put("quartName", this.getQuarters().getName());
		}else {
			json.put("quartCode", "");
			json.put("quartName", "");
		}
		if(this.getnState() != null) {//访客在职状态为空
			json.put("isLeave",this.getnState() == EmployeeState.WORK ?false:true);
		}else{
			json.put("isLeave","");
		}
		json.put("userName",this.getUserName());
		json.put("password",this.getPassword());
	}
	public JSONObject getJSONDataDetail() {
		JSONObject json=new JSONObject();
		json.put("name", this.getName());
		json.put("code", this.getCode());
		json.put("totalCredit", this.getTotalCreditScore());
		json.put("totalTickets", this.getTickets());
		if(this.getQuarters() != null) {//访客职位为空
			json.put("quartCode", this.getQuarters().getCode());
			json.put("quartName", this.getQuarters().getName());
			json.put("type","normal");
		}else {
			json.put("quartCode", "");
			json.put("quartName", "");
			json.put("type","visitor");
		}
		json.put("credit", this.getCertificateNumber());//证件编码
		//取最高学历
		Degree degree=getHigestDegree();
		if(degree!=null) {
			json.put("degree", degree.getEducation());
			json.put("major", degree.getMajor());
		}
		if(this.getHonorSet()!=null&&this.getHonorSet().size()>0) {
			String honor="";
			for (Honor hn : this.getHonorSet()) {
				
				honor+=hn.getHonerName()+";";
			}
			json.put("honor", honor);
		}
		if (this.getProfessionalTitleSet() != null && this.getProfessionalTitleSet().size() > 0) {
			String professionalTitle = "";
			for (ProfessionalTitle professionTitle : this.getProfessionalTitleSet()) {
				professionalTitle += professionTitle.getName() + ";";
			}
			json.put("professionalTitle", professionalTitle);
		}
		if (this.getProfessionalQualificationSet() != null && this.getProfessionalQualificationSet().size() > 0) {
			String professionalQualification = "";
			for (ProfessionalQualification professionQualification : this.getProfessionalQualificationSet()) {
				professionalQualification += professionQualification.getName() + ";";
			}
			json.put("professionalQualification", professionalQualification);
		}
//		if(this.getDepartment()!=null) {
//			json.put("workSpace", this.getDepartment().getName());
//			json.put("socialCode", this.getDepartment().getCode());
//		}
		return json;
	}
	public Degree getHigestDegree() {
		
		for (Degree degree : this.getDegreeSet()) {
			if(degree.getIsHigestEDU()==Boolean_Enum.TRUE) {
				return degree;
			}
		}
		return null;
	}

	public String getDetailMessage() {
		
		String detail="";
		detail+= this.getDepartment() != null ? this.getDepartment().getName() : "";
		if(this.getQuarters()!=null) {
			detail+=this.getQuarters().getName()+" ";
		}
		return detail;
	}
	
	//隐私数据的初始化加密处理
	public boolean initPrivacyData() {
		
		boolean needUpdate=false;
		
		//还需判断是否需要加密
		if(!org.apache.commons.lang3.StringUtils.isEmpty(this.getPhone()) && !SMUtil.isEncryptBySMCrypto(this.getPhone())){
			this.setPhone(SMUtil.smEncrypt(this.getPhone()));
			needUpdate=true;
		}
		
		if(!org.apache.commons.lang3.StringUtils.isEmpty(this.getHomeaddress()) && !SMUtil.isEncryptBySMCrypto(this.getHomeaddress())){
			this.setHomeaddress(SMUtil.smEncrypt(this.getHomeaddress()));
			needUpdate=true;
		}
		
		if(!org.apache.commons.lang3.StringUtils.isEmpty(this.getPassword()) && !SMUtil.isEncryptBySMCrypto(this.getPassword())){
			this.setPassword(SMUtil.smEncrypt(this.getPassword()));
			needUpdate=true;
		}
		
		if(!org.apache.commons.lang3.StringUtils.isEmpty(this.getCertificateNumber()) && !SMUtil.isEncryptBySMCrypto(this.getCertificateNumber())){
			this.setCertificateNumber(SMUtil.smEncrypt(this.getCertificateNumber()));
			needUpdate=true;
		}
		
		Date birthdate=this.getBirthDate();
		if(birthdate !=null){
			this.setBirthDate(null);
			this.setSmBirthDate(SMUtil.smEncrypt(CommonHelper.formatData(birthdate, "yyyy-M")));
			needUpdate=true;
		}
		
		return needUpdate;
 		
	}
	
	//用户类型
	public String getUserType() {
		return "employee";
	}
	
	public void updateChatAccount() {
		JavaOpenfireUtil.createUser(this.getUserName(), this.getName(), this.getEmail(), this.getPassword());
	}

	
	
    public String getClerkNumber() {
		return clerkNumber;
	}

	public void setClerkNumber(String clerkNumber) {
		this.clerkNumber = clerkNumber;
	}
	
	public Integer getLoginAttempts() {
		return loginAttempts != null ? loginAttempts : 0;
	}

	public void setLoginAttempts(Integer loginAttempts) {
		this.loginAttempts = loginAttempts;
	}

	public Timestamp getLastLoginFailureTime() {
		return lastLoginFailureTime;
	}

	public void setLastLoginFailureTime(Timestamp lastLoginFailureTime) {
		this.lastLoginFailureTime = lastLoginFailureTime;
	}

	public Boolean getIsLocked() {
		return isLocked != null ? isLocked : false;
	}

	public void setIsLocked(Boolean isLocked) {
		this.isLocked = isLocked;
	}

	public long getGuardChangeTime() {
        Set<Antecedents> ats=this.getAntecedents();
        if(ats!=null&&ats.size()>0) {
           Optional<Antecedents> at= ats.stream().sorted((o1, o2) -> o2.getTime().compareTo(o1.getTime())).findFirst();
           if(at.isPresent()) {
               return at.get().getGuardChangeTime().getTime();
           }
        }
        return 0;
    }

    public long getDepartChangeTime() {
        Set<Antecedents> ats=this.getAntecedents();
        if(ats!=null&&ats.size()>0) {
           Optional<Antecedents> at= ats.stream().sorted((o1, o2) -> o2.getTime().compareTo(o1.getTime())).findFirst();
           if(at.isPresent()) {
               return at.get().getGuardChangeTime().getTime();
           }
        }
        return 0;
    }
    
    //获取人员相关的信息
    public String userInfoDetail() {
    	JSONObject details =new JSONObject();
    	details.put("name", this.getName());
    	details.put("code", this.getCode());
    	details.put("clerkCode", this.getClerkcode());
    	details.put("type", "inner");

    	return details.toJSONString();
    }
    
    //判断用户的所属公司是否在有效期内
    public boolean beInComORGValid() {
//    	boolean bein=false;
//    	Date currentData = new Date(System.currentTimeMillis());
//    	List<Department> allCompanys =this.getCompanys();
//    	if(allCompanys != null && allCompanys.size() >0) {
//    		for(Department dep : allCompanys ) {
//    			Date validData = dep.getEffectiveEndDateTime();
//    			if( validData == null ||  validData.after(currentData)) {
//    				return true;
//    			}
//    		}
//    	}else {
//    		bein=true;
//    	}
//    	
//    	return bein;
    	return true;
    }

    //检测人才库证书
	public boolean hasAcquireTargetCert(Session session, CommTree type) {
		boolean has =false;
		Set<EmployeeTrainingCert> eSet=this.getCertSet();
		Iterator<EmployeeTrainingCert> it =	eSet.iterator();
		while (it.hasNext()) {
			EmployeeTrainingCert emp = (EmployeeTrainingCert) it.next();
			if(emp.getTrainingCert() != null && emp.getTrainingCert().getTalentType() != null && emp.getTrainingCert().getTalentType().getId().equals(type.getId())) {
				has = true;
				break;
			}
		}	
		return has;
	}
	 
	//检测技能人才证书
	public boolean hasAcquireSkillCert(Session session, TrainingCert skillCert) {
		boolean has = false;
		Set<EmployeeTrainingCert> eSet = this.getCertSet();
		Iterator<EmployeeTrainingCert> it =	eSet.iterator();
		while (it.hasNext()) {
			EmployeeTrainingCert emp=(EmployeeTrainingCert) it.next();
			if (emp.getTrainingCert() != null && emp.getTrainingCert().getTypeDicItem() != null && emp.getTrainingCert().getId().equals(skillCert.getId())) {
				has = true;
				break;
			}
		}	
		return has;
	}
	
	public boolean hasAcquireTargetCert(Session session, TrainingCert cert) {

		if(cert == null){
			return false;
		}

		if(cert.getTalentType() != null){
			return hasAcquireTargetCert(session ,cert.getTalentType());
		}

		if(cert.getTypeDicItem() != null){
			return hasAcquireSkillCert(session, cert);
		}

		return false;

	}
	
	/**添加人才证书
	 * 
	 * @param session
	 * @param dao
	 * @param typeid:人才库类型
	 * @param trainBasic:人才规划
	 */
	public void addTalentCert(Session session,BaseDaoNoGenerics dao,String typeid,String trainBasic){
		List<TrainingCert> tCertList = dao.findByHQL(session, " from TrainingCert as C where C.talentType.id = ?0 and (C.isDelete is null or C.isDelete = 0)", TrainingCert.class, typeid);
		TrainingCert trainingCert =null;
		java.util.Date currentData = null;
		try {
			currentData = CommonHelper.getDate(new Timestamp(System.currentTimeMillis()),"yyyy-MM-dd HH:mm:ss");
		} catch (ParseException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
		
		List<CommTree> talentList = dao.findByHQL(session, " from CommTree as C where C.id = ?0", CommTree.class, typeid);
		
		//判断是否已经获得该证书
		if(this.getCertSet() != null){
			for(EmployeeTrainingCert  eCert : this.getCertSet()){
				TrainingCert tCert=eCert.getTrainingCert();
				if(tCert != null && tCert.getTalentType()!= null &&tCert.getTalentType().getId().equals(typeid)){//包含该证书
					return;
				}
			}
		}
		
		
		

		if(tCertList != null && tCertList.size() > 0){
			trainingCert = tCertList.get(0);
		}else{
			trainingCert = new TrainingCert();
			if(talentList != null && talentList.size() > 0){
				trainingCert.setTalentType(talentList.get(0));
				trainingCert.setName(talentList.get(0).getName());
				// 系统参数——工作单位
				SystemSetting setting = dao.findById(session,CommonHelper.systemSettingId, SystemSetting.class);
				trainingCert.setCertOrg(setting.getComanyName());
				trainingCert.setCreateTime(currentData);
				trainingCert.setDelete(false);
				trainingCert.setEffectType("0");
				dao.save(session, trainingCert);
			}
		}
		
		//颁发证书
    	EmployeeTrainingCert etc = new EmployeeTrainingCert();
    	etc.setTrainingCert(trainingCert);
    	etc.setBasicId(trainBasic);
    	etc.setOwner(this);
    	etc.setAcquireTime(currentData);
    	etc.setCertNumber(GlobleCodeMsg.getInstance().getMaxSkillTrainingCertStr(dao, session));
    	dao.save(session, etc);
    	
    	this.getCertSet().add(etc);    
    	dao.update(session, this);
	}

	public boolean hasAcquireTargetMedal(Session session, String trainBasicId) {
		if(trainBasicId == null){
			return false;
		}

		if(this.getMedalSet() != null&&this.getMedalSet().size()>0){
			for(EmployeeTrainingMedal medal  :this.getMedalSet()){
				if(medal.getBasicId() != null && medal.getBasicId().equals(trainBasicId)){
					return true;
				}
			}
		}
		 

		return false;
	}

	//判断账号是否为锁定状态
	public boolean checkLockStatus() {

		if(!this.getIsLocked()) {//未锁定状态
			return false;
		}
		//为锁定状态，但锁定时长大于锁定预定时间
		if(this.getLastLoginFailureTime() != null ) {
			long nowTime=CommonHelper.getNew().getTime();

			if ((nowTime - this.getLastLoginFailureTime().getTime())/(60*1000) > GlobalInfo.getLogFailLockPeriod()) {
				this.setIsLocked(false);
				this.setLoginAttempts(0);
				this.setLastLoginFailureTime(null);
				return false;
			}else {
				return true;
			}
		}
		
		
		return false;
	}
	
	//获取人员有效的证书
	public Set<EmployeeTrainingCert> getEmpValidCertSet(){
		Set<EmployeeTrainingCert> trainingCertSet = this.getCertSet();

		Set<EmployeeTrainingCert> validList = !trainingCertSet.isEmpty() ? 
				trainingCertSet.stream().filter(x -> x.getTrainingCert() != null &&
				x.getTrainingCert().valid()).collect(Collectors.toSet())
				: new HashSet<EmployeeTrainingCert>();

		return validList;
	}

	// 获取人员有效的人才库证书
	public Set<EmployeeTrainingCert> getValidTalentCertSet() {
		return getEmpValidCertSet().stream().filter(x -> x.getTrainingCert()!= null && x.getTrainingCert().getTalentType() != null).collect(Collectors.toSet());
	}
 
	//获取人员有效的勋章
	public Set<EmployeeTrainingMedal> getEmpValidMedalSet(){
		Set<EmployeeTrainingMedal> trainingMedalSet = this.getMedalSet();

		Set<EmployeeTrainingMedal> validList = !trainingMedalSet.isEmpty() ?
				trainingMedalSet.stream().filter(x -> x.getTrainingMedal() != null &&
				x.getTrainingMedal().valid()).collect(Collectors.toSet())
				: new HashSet<EmployeeTrainingMedal>();
		return validList;
	}
	
	//获取人员获取的人才库类别
	public Set<CommTree> getTalentTreeSet(){
		Set<CommTree> talentSets = new HashSet<CommTree>();
		for(EmployeeTrainingCert cert : getValidTalentCertSet()) {    		
			talentSets.add(cert.getTrainingCert().getTalentType());
		}
		return talentSets;
	}
	
	//获取人员有效的勋章对应的培训内容
	public Set<String> getEmpValidMedalTargetSet(){
		
		Set<String> tSet = new HashSet<String>();
		
		Set<EmployeeTrainingMedal> validList = getEmpValidMedalSet();
		
		for( EmployeeTrainingMedal medal : validList) {
			tSet.add(medal.getBasicId());
		}
		
		return tSet;
	}
	
	//获取人员有效的saas应用编码
	public Set<String> getValidSaasAppCode(){
		Set<String> appCodeSet = new HashSet<String>();
		if(this.getCompanys() != null) {
			for( Department department: this.getCompanys() ) {
				
				Set<String> comSaasSets =  department.getValidSaasApplications();
				if(comSaasSets != null) {
					appCodeSet.addAll(comSaasSets);
				}
				
			}
		}
		
		return appCodeSet;
	}
	
	//获取人员头像
	public String getPhotoPreviewUrl(HttpServletRequest request){
		String url = null;
		if(StringUtils.isNotBlank(this.getHeadportraitUrlServerPath())){
			String strTemp = DistributionBaseMgr.getPreViewUrl(request, this.getHeadportraitUrlServerPath()) ;
			if(!strTemp.isEmpty()){
				url = strTemp;
			}
		}
		return url;
	}
	
}
