package com.supcon.organizeEntity;

import java.sql.Timestamp;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;
import javax.persistence.Table;

import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.GenericGenerator;

/**履历变动类
 * @author liyiwei
 *
 */
@Entity 
@Table
public class Antecedents {

	@Id
	@Column(name = "id")
	@GeneratedValue(generator = "uuid")
	@GenericGenerator(name = "uuid", strategy = "uuid")
	private String id;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@Cascade(value=org.hibernate.annotations.CascadeType.ALL)
	@JoinColumn(name = "eid" )
	private Employee employee;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "did" )
	private Department depart;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "qid" )
	private Quarters quarters;
	
	@Column(name = "inTime")
	private Timestamp time;
	
	@OneToOne
	private Antecedents pastAnte;

	@OneToOne
	private Antecedents nextAnte;
	
	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public Employee getEmployee() {
		return employee;
	}

	public void setEmployee(Employee employee) {
		this.employee = employee;
	}

	public Department getDepart() {
		return depart;
	}

	public void setDepart(Department depart) {
		this.depart = depart;
	}

	public Quarters getQuarters() {
		return quarters;
	}

	public void setQuarters(Quarters quarters) {
		this.quarters = quarters;
	}

	public Timestamp getTime() {
		return time;
	}

	public void setTime(Timestamp time) {
		this.time = time;
	}

	public Antecedents getPastAnte() {
		return pastAnte;
	}

	public void setPastAnte(Antecedents pastAnte) {
		this.pastAnte = pastAnte;
	}

	public void setNextAnte(Antecedents nextAnte) {
		this.nextAnte = nextAnte;
	}

	public String getAntesDetail() {
		
		return this.getDepart().getName()+"-"+this.getQuarters().getName();
	}
	public Timestamp getGuardChangeTime() {
	    //链表判断获得职位最后改变事件
	    if(this.getPastAnte()!=null) {
	        if(this.getQuarters().equals(this.getPastAnte().getQuarters())) {
	            return this.getPastAnte().getTime();
	        }
	    }
	    return this.getTime();
	}
	public Timestamp getDepartChangeTime() {
        //链表判断获得职位最后改变事件
        if(this.getPastAnte()!=null) {
            if(this.getDepart().equals(this.getPastAnte().getDepart())) {
                return this.getPastAnte().getTime();
            }
        }
        return this.getTime();
    }
}
