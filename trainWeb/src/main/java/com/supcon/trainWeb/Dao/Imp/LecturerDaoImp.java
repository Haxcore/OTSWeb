package com.supcon.trainWeb.Dao.Imp;

import org.springframework.stereotype.Repository;
import com.supcon.commonResource.Dao.Impl.BaseDaoImpl;
import com.supcon.trainWeb.Dao.LecturerDao;
import com.supcon.trainWeb.Entity.Lecturer;
@Repository(value= "lecturerDao")
public class LecturerDaoImp extends BaseDaoImpl<Lecturer> implements LecturerDao{

}
