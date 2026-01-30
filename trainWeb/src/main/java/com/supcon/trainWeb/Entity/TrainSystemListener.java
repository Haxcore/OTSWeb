package com.supcon.trainWeb.Entity;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.InductionEntity.InductSystemNode;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;
import java.util.stream.Collectors;

public class TrainSystemListener extends EventListenBase {
	public TrainSystemListener(BaseDaoNoGenericsImp dao, RedisStringUtil predisStringUtil  ) {
		super(dao);
		redisStringUtil = predisStringUtil;

	}
	
	RedisStringUtil redisStringUtil;
	
	public static final Logger LOGGER = LogManager.getLogger(TrainSystemListener.class);
	
	/**
	 *	集群环境下，可能导致不可重复读
	 */
	@SuppressWarnings("unchecked")
	@Override
	public void run(WebReportEvent e, JSONObject p) {
		try (Session session = dao.openSession()) {
			
			Transaction transaction = session.beginTransaction();
			//任务完成
			if(e==WebReportEvent.UPDATE_EMPLOYEE_CONPLETEINFO) {
				//任务完成进入状态机
				try {
					LOGGER.warn(LangHelper.getMessage("x_0220"));
					Employee oEmployee = session.find(Employee.class, p.getString("id"));
					//传入间隔时间参数--完成时间
					List<TrainSystemWorkFlowInstance> oInstanceList =session.createQuery("from TrainSystemWorkFlowInstance where oEmployee=?0").setParameter(0, oEmployee).list();
					//判断是否完成培训
					for (TrainSystemWorkFlowInstance Titer : oInstanceList) {
						if(Titer.isCompletion(session,dao,oEmployee.getId())) {
							Titer.execute(redisStringUtil,session, dao, p, oEmployee.getId(), null);
							if (Titer.getCurNode() == null) {
								session.delete(Titer);
							} else {
								dao.saveOrUpdate(session, Titer);
							}
						}	
					}
					transaction.commit();
				} catch (Exception ep) {
					transaction.rollback();
					ep.printStackTrace();
				}
			}
			//人员更新
			else if (e == WebReportEvent.UPDATE_EMPLOYEE_INFO) {
				try {
					LOGGER.warn(LangHelper.getMessage("x_0221"));
					Employee oEmployee = session.find(Employee.class, p.getString("id"));
					List<TrainSystemItem> oList = session.createQuery("from TrainSystemItem as T where openState=1").list();
					List<TrainSystemWorkFlowInstance> tfis=session.createQuery("from TrainSystemWorkFlowInstance where oEmployee=?0").setParameter(0, oEmployee).list();
					//入职、换岗、任务完成
					for (TrainSystemItem iter : oList) {
						
						
						System.out.println(iter.getName() + "   " + iter.getoStart().getWfVersion());
						
						if (p.getString("type").equals("addEmployee")) {

 							if (iter.contains(oEmployee)){
 								 
								{
									TrainSystemWorkFlowInstance instance = new TrainSystemWorkFlowInstance(iter.getoStart(),oEmployee);
									instance.initState(oEmployee,session,dao);
									instance.execute(redisStringUtil,session, dao, p, oEmployee.getId(), null);
									if (instance.getCurNode() != null) {
										dao.saveOrUpdate(session, instance);
									}else {
										dao.delete(session,instance);
									}
								}
							}
						} else if (p.getString("type").equals("updateEmployee")) {
							//更换部门--考虑无状态机存在情况
							//进行内部操作-清空记录、当前节点记录无效化、根据设计切换培训状态等
							List<TrainSystemWorkFlowInstance> oInstanceList=tfis.stream().filter(x->x.getStartNode().equals(iter.getoStart())).collect(Collectors.toList());
							if(oInstanceList.size()==0) {
							 
								{
									TrainSystemWorkFlowInstance instance = new TrainSystemWorkFlowInstance(iter.getoStart(),oEmployee);
									instance.initState(oEmployee,session,dao);
									instance.execute(redisStringUtil,session, dao, p, oEmployee.getId(), null);
									if (instance.getCurNode() != null) {
										dao.saveOrUpdate(session, instance);
									}else {
										dao.delete(session,instance);
									}
								}
							}else {
								for (TrainSystemWorkFlowInstance Titer : oInstanceList) {

									Titer.execute(redisStringUtil,session, dao, p, oEmployee.getId(), null);
									if (Titer.getCurNode() == null) {
										session.delete(Titer);
									} else {
										dao.saveOrUpdate(session, Titer);
									}
								}
							}
						} 
					}
					//同时遍历旧状态机
					if (p.getString("type").equals("updateEmployee")) {
						//获取未关联的状态机
						tfis.removeIf(x->oList.stream().anyMatch(q->q.getoStart().equals(x.getStartNode())));
						for (TrainSystemWorkFlowInstance Titer : tfis) {

							Titer.execute(redisStringUtil,session, dao, p, oEmployee.getId(), null);
							if (Titer.getCurNode() == null) {
								session.delete(Titer);
							} else {
								dao.saveOrUpdate(session, Titer);
							}
						}
					}
					transaction.commit();
				} catch (Exception ep) {
					transaction.rollback();
					ep.printStackTrace();
				}
			}
			//体系发布
			else if(e == WebReportEvent.TRAINSYSTEM_PUBLIC) {
				
				try {
					Employee oEmployee = session.find(Employee.class, p.getString("id"));
					LOGGER.warn(LangHelper.getMessage("x_0222") + "、" + LangHelper.getMessage("x_0223"));
					TrainSystemItem iter= session.find(TrainSystemItem.class, p.getString("tid"));
					//学员已经在此流程,且流程版本未变动,则不进行新建操作
					List<TrainSystemWorkFlowInstance> exsits=session.createQuery("from TrainSystemWorkFlowInstance where oEmployee=?0 and startNode=?1").setParameter(0, oEmployee).setParameter(1, iter.getoStart()).list();
					//后续绑定start不需要获取根节点
					TrainSystemWorkFlowInstance instance = new TrainSystemWorkFlowInstance();
					if(exsits.size()>0) {
						for (TrainSystemWorkFlowInstance ti : exsits) {
							instance=ti;
							break;
						}
					}else {
						instance=new TrainSystemWorkFlowInstance(iter.getoStart(),oEmployee);
						instance.initState(oEmployee,session,dao);
					}
					instance.setoEmployee(oEmployee);
					instance.execute(redisStringUtil,session, dao, p, oEmployee.getId(), null);

					if (instance.getCurNode() != null) {
						dao.saveOrUpdate(session, instance);
					}else {
						dao.delete(session,instance);
					}
					transaction.commit();
				} catch (Exception e2) {
					transaction.rollback();
					e2.printStackTrace();
					LOGGER.error("培训发布错误");
				}
			}
			//任务发布事件
			else if(e == WebReportEvent.TRAININDUCTIONSYSTEM_PUBLIC) {
				
				try {
					Employee oEmployee = session.find(Employee.class, p.getString("id"));
					System.out.println(LangHelper.getMessage("x_0224") + oEmployee.getName());
					InductSystemNode iter= session.find(InductSystemNode.class, p.getString("tid"));
					//任务发布事件
					List<TrainSystemWorkFlowInstance> tfi =session.createQuery("from TrainSystemWorkFlowInstance where oEmployee=?0").setParameter(0, oEmployee).list();
					List<TrainSystemExecuteNode> ten =session.createQuery("from TrainSystemExecuteNode where contentNode=?0").setParameter(0, iter).list();
					
					//执行动作向上递归出该执行任务
					for (TrainSystemWorkFlowInstance it : tfi) {
						
						for (TrainSystemExecuteNode tn : ten) {
							//若状态机当前节点为tn则进行执行动作
							if(it.getCurNode().equals(tn)) {
								//当前节点更新，不进行状态切换
								System.out.println(LangHelper.getMessage("x_0225"));
								it.update(redisStringUtil,session, dao, p, oEmployee.getId());
							}
						}
						dao.saveOrUpdate(session, it);
					}
					transaction.commit();
				} catch (Exception e2) {
					transaction.rollback();
					LOGGER.error(LangHelper.getMessage("x_0226"));
				}
			}//任务过期事件
			else if(e == WebReportEvent.TRAININDUCTIONSYSTEM_Validate) {
				try {
					Employee oEmployee = session.find(Employee.class, p.getString("id"));
					LOGGER.error(LangHelper.getMessage("x_0227"));
					List<TrainSystemItem> tis = session.createQuery("from TrainSystemItem").list();
					List<TrainSystemWorkFlowInstance> tfi =session.createQuery("from TrainSystemWorkFlowInstance where oEmployee=?0").setParameter(0, oEmployee).list();
					for (TrainSystemItem ti : tis) {
						//当前培训体系成员状态机不存在且在分配范围内--新建状态机
						if(tfi.stream().filter(x->x.getStartNode().equals(ti.getoStart())).count()==0) {
							if (ti.contains(oEmployee)) {
								
								TrainSystemWorkFlowInstance instance = new TrainSystemWorkFlowInstance(ti.getoStart(),oEmployee);
								instance.initState(oEmployee,session,dao);
								instance.execute(redisStringUtil,session, dao, p, oEmployee.getId(), null);
								
								if (instance.getCurNode() != null) {
									dao.saveOrUpdate(session, instance);
								}else {
									dao.delete(session,instance);
								}
							}
						}
					}
					//执行已存在的状态机
					for (TrainSystemWorkFlowInstance instance : tfi) {
						instance.execute(redisStringUtil,session, dao, p, oEmployee.getId(), null);
						if (instance.getCurNode() != null) {
							dao.saveOrUpdate(session, instance);
						}else {
							dao.delete(session,instance);
						}
					}
					transaction.commit();
				} catch (Exception e1) {
					transaction.rollback();
					LOGGER.error(LangHelper.getMessage("x_0228"));
					throw e1;
				}
			}
		}catch (Exception e2) {
			e2.printStackTrace();
		}
	}
}
