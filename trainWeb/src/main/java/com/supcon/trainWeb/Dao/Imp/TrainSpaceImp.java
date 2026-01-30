package com.supcon.trainWeb.Dao.Imp;

import org.springframework.stereotype.Repository;
import com.supcon.commonResource.Dao.Impl.BaseDaoImpl;
import com.supcon.trainWeb.Dao.TrainSpaceDao;
import com.supcon.trainWeb.Entity.TrainSpace;
@Repository(value= "trainSpaceDao")
public class TrainSpaceImp extends BaseDaoImpl<TrainSpace> implements TrainSpaceDao{

}
