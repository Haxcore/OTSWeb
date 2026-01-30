package com.supcon.trainWeb.Entity;

import javax.persistence.Entity;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.Table;
import com.supcon.trainWeb.Entity.enumClass.OTSTrainBase_enum;

/**
 * 
 * @author chenzhuo
 *ots培训高级故障-程度故障类
 */
@Entity 
@Table
@Inheritance(strategy = InheritanceType.JOINED)
public class OTSTrainAdvDegreeFault  extends OTSTrainBase  {
	
	@Override
	public OTSTrainBase_enum getTrainType() {
		return OTSTrainBase_enum.advanced_degree_fault;
	}
}
