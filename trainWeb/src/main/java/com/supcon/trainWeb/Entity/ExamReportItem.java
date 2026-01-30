package com.supcon.trainWeb.Entity;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.organizeEntity.Employee;
import org.hibernate.Session;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Version;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

 

@Entity
@Table
public class ExamReportItem {

	public void update(Session session , BaseDaoNoGenericsImp dao)
	{
		update(session,dao,null);
	}
	public void update(Session session, BaseDaoNoGenericsImp dao,JSONObject param)
	{
		Examination iter = this.getExamination();
		
		List<Employee> emps=iter.getEmployeeMemberList(session, dao, true);
		
		//根据过滤条件查询
		if(param!=null) {
			

			String cree=param.getString("cree");
			
			String creeP=param.getString("creep");
			
			String age=param.getString("age");
			
			if(param.get("sex")!=null&&param.getInteger("sex")!=-1) {
				emps=emps.stream().filter(x->x.getnSex().ordinal()==param.getInteger("sex")).collect(Collectors.toList());
			}
			if(cree!=null&&!cree.isEmpty()) {
				emps=emps.stream().filter(x->x.getQuarters().getName().contains(cree)).collect(Collectors.toList());
			}
			if(creeP!=null&&!creeP.isEmpty()) {
				emps=emps.stream().filter(x->x.getQuarters().getoPosition().getName().contains(creeP)).collect(Collectors.toList());
			}
			if(age!=null&&!age.isEmpty()) {
				//生日逆推
				String[] ageSplit=age.split("-");
				
				Calendar cf=Calendar.getInstance();
				
				cf.setTime(new Date());
				
				Calendar cl=Calendar.getInstance();
				
				cl.setTime(new Date());
				
				cl.add(Calendar.YEAR, -(Integer.parseInt(ageSplit[0])));
				
				if(ageSplit!=null&&ageSplit.length>1) {
					
					
					cf.add(Calendar.YEAR, -(Integer.parseInt(ageSplit[1])));
					emps=emps.stream().filter(x->
						x.getSmBirthDate()!=null&&x.getSmBirthDate().after(cf.getTime())&&x.getSmBirthDate().before(cl.getTime())).collect(Collectors.toList());
				}else {
					emps=emps.stream().filter(x->
						x.getSmBirthDate()!=null&&x.getSmBirthDate().before(cl.getTime())).collect(Collectors.toList());
				}
				
			}
		}
		
		int memberNumber = (iter.getCourseMemberListEx() == null) ? 0 : emps.size();
		
		setMemberNumber(memberNumber);
		
		int number = iter.getExaminationNumber(session, dao,emps);
		
		setNumber(number);
		
		if (memberNumber > 0) {
			
			setAvgnumber(number * 100.0 / memberNumber);
		}
		int passNumber = iter.getPassNumber(session, dao,emps);
		
		setPassnumber(passNumber);
		
		if (number > 0) {
			
			setPassaigo(passNumber * 100.0 / number);
		} else {
			
			setPassaigo(0);
		}
		setAvgscore(iter.getAvgScore(dao, session,emps));
	}
	@Version
	private int version; 

	public int getVersion() {
		return version;
	}
	@Column
	private int memberNumber;
	
	@Override
	public int hashCode() {//注意，这里重写与否决定于结果
	   
		return id.hashCode();
	}
	@Column
	private double avgnumber;
	
	@Column
	private double passnumber;
	@Column
	private double passaigo;
	@Column
	private double avgscore;
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
	 
		ExamReportItem other = (ExamReportItem) obj;
		 return	 (id.equals(other.getId()));
		 
	}
	public void setVersion(int version) {
		this.version = version;
	}
	
	public String getId() {
		return id; 
	}
	 
	public void setId(String id) {
		this.id = id;
	}
	
	
	public Examination getExamination() {
		return examination;
	}

	public void setExamination(Examination examination) {
		this.examination = examination;
	}


	public int getMemberNumber() {
		return memberNumber;
	}


	public void setMemberNumber(int memberNumber) {
		this.memberNumber = memberNumber;
	}

	public int getNumber() {
		return number;
	}


	public void setNumber(int number) {
		this.number = number;
	}

 
	 
	public double getPassnumber() {
		return passnumber;
	}
	public void setPassnumber(double passnumber) {
		this.passnumber = passnumber;
	}
	public double getPassaigo() {
		return passaigo;
	}
	public void setPassaigo(double passaigo) {
		this.passaigo = passaigo;
	}
	public double getAvgscore() {
		return avgscore;
	}
	public void setAvgscore(double avgscore) {
		this.avgscore = avgscore;
	}
	public double getAvgnumber() {
		return avgnumber;
	}
	public void setAvgnumber(double avgnumber) {
		this.avgnumber = avgnumber;
	}
	@Id
	@Column(name="id")
	 
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")
	private String id;

	@Column
	private int number;
	
	@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="owner_id")    // EXAMINATION_ID
	private Examination examination;
	
}
