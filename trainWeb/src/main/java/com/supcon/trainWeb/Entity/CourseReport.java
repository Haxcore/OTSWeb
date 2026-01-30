package com.supcon.trainWeb.Entity;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;

public class CourseReport extends EventListenBase {
	public CourseReport(BaseDaoNoGenericsImp dao) {
		super(dao);

	}

	@Override
	public void run(WebReportEvent e, JSONObject p) {

		if (e == WebReportEvent.INIT) {

			reinit();
		} else if (e == WebReportEvent.UPDATREPORT) {
			try (Session session = dao.openSession()) {
				Transaction transaction = session.beginTransaction();
				try {
					Course iter = dao.findById(session, p.getString("id"), Course.class);

					if (iter == null) {
						return;
					}
					if (iter.getCourseReportItem() == null) {
						CourseReportItem item = new CourseReportItem();
						iter.setCourseReportItem(item);
						item.setCourse(iter);

					}
					session.saveOrUpdate(iter.getCourseReportItem());
					iter.getCourseReportItem().update(session, dao);

				} catch (Exception ep) {
					ep.printStackTrace();
					return;

				}

				try {
					transaction.commit();
				} catch (Exception ep) {
					transaction.rollback();

				}
			}
		}
	}

	private void reinit() {

		try (Session session = dao.openSession()) {
			Transaction transaction = session.beginTransaction();

			List<Course> oList = dao.findByHQL(session, "from Course as E ", Course.class);

			for (int i = 0; i < oList.size(); i++) {
				Course iter = oList.get(i);
				if (iter.getCourseReportItem() != null) {
					session.delete(iter.getCourseReportItem());
				}
				iter.setCourseReportItem(null);
				CourseReportItem item = new CourseReportItem();
				iter.setCourseReportItem(item);
				item.setCourse(iter);
				session.saveOrUpdate(item);
				session.save(iter);
				item.update(session, dao);
			}

			try {
				transaction.commit();
			} catch (Exception ep) {
				transaction.rollback();

			}
		}

	}

}
