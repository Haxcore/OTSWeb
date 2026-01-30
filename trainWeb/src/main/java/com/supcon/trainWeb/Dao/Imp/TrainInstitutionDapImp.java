package com.supcon.trainWeb.Dao.Imp;

import org.springframework.stereotype.Repository;
import com.supcon.commonResource.Dao.Impl.BaseDaoImpl;
import com.supcon.trainWeb.Dao.TrainInstitutionDao;
import com.supcon.trainWeb.Entity.TrainInstitution;
@Repository(value= "trainInstitutionDao")
public class TrainInstitutionDapImp extends BaseDaoImpl<TrainInstitution> implements TrainInstitutionDao{

}
