package com.supcon.trainWeb.Entity;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.commonResource.Entity.GlobleCodeMsg;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.enumClass.MatchRoomState_Enum;
import com.supcon.trainWeb.Entity.enumClass.Question_Enum;
import com.supcon.trainWeb.Websocket.WsSessionManager;

/**
 * 题库PK战房间信息
 * @author chenzhuo
 */
@Entity 
@Table
public class MactchPracticeRoom {

	public MactchPracticeRoom(){

		setId(UUID.randomUUID().toString());
		setState(MatchRoomState_Enum.notstart);
		setCreateTime(CommonHelper.getNew());
		setMemberSet(new HashSet<MatchPracticeMember>());
		setQuestionList(new ArrayList<Question>());
	}

	//主键id
	@Id
	@Column
	private String id;
			
	//题库类型ID
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name="CommTreeID") 
	private CommTree tree;

	//房间索引
	@Column
	private String roomCode;

	//房间状态：未开始、进行中、结束、异常
	@Column
	private	MatchRoomState_Enum state;

	//创建时间
	@Column
	private	Timestamp  createTime;
	

	//开始答题时间
	@Column
	private	Timestamp  openTime;

	//成员信息
	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="MactchPracticeRoomID")
	private Set<MatchPracticeMember> memberSet;
	
	//考试题目
	@ManyToMany(fetch = FetchType.LAZY,cascade = CascadeType.ALL)
	@JoinTable(name="MatchRoom_Questions",joinColumns={@JoinColumn(name="Rooms_id")},inverseJoinColumns ={@JoinColumn(name="Questions_id")})
	private List<Question> questionList;

	public Set<MatchPracticeMember> getMemberSet() {
		return memberSet;
	}

	public void setMemberSet(Set<MatchPracticeMember> memberSet) {
		this.memberSet = memberSet;
	}

	public CommTree getTree() {
		return tree;
	}

	public void setTree(CommTree tree) {
		this.tree = tree;
	}

	public String getRoomCode() {
		return roomCode;
	}

	public void setRoomCode(String roomCode) {
		this.roomCode = roomCode;
	}

	public MatchRoomState_Enum getState() {
		return state;
	}

	public void setState(MatchRoomState_Enum state) {
		this.state = state;
	}

	public Timestamp getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Timestamp createTime) {
		this.createTime = createTime;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public List<Question> getQuestionList() {
		return questionList;
	}

	public void setQuestionList(List<Question> questionList) {
		this.questionList = questionList;
	}
	
	public Timestamp getOpenTime() {
		return openTime;
	}

	public void setOpenTime(Timestamp openTime) {
		this.openTime = openTime;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
	 
		MactchPracticeRoom other = (MactchPracticeRoom) obj;
		 return	 (id.equals(other.getId())); 
		 
	}
	
	public MatchPracticeMember hasMember(Employee employee){
				
		for(MatchPracticeMember mmber : this.getMemberSet()){
			if(mmber.getUser() != null && mmber.getUser().equals(employee)){
				return mmber;
			}
		}
		return null;
	}
	
	//判断房间是否有效，房间内所有学员都不在线，认为无效
	public boolean hasMemberOnline(){
 		for(MatchPracticeMember mmber : this.getMemberSet()){
			String  sessionId = mmber.getSessionTag();
			if(StringUtils.isNotEmpty(sessionId) ){
				WebSocketSession forsession = WsSessionManager.getInstance().get(sessionId);
				if(forsession != null && forsession.isOpen()){//有人在线则认为房间有效
					return true;
 				}
			}
		}
		return false;
	}
	

	public  MactchPracticeRoom getCurrentRoom(BaseDaoNoGenericsImp dao, Session session,QuestionRepository reposity, Employee employee,String sessionTag) {
		//查询是否存在空闲的房间
	
		
		String hql = "from MactchPracticeRoom as M where M.state = 0 and M.tree.id = \'"+reposity.getComm().getId()+"\' and SIZE(M.memberSet)< "+GlobalInfo.getMatchPracticeMemberCount();		
		List<MactchPracticeRoom> roomList = dao.findByHQL(session, hql , MactchPracticeRoom.class);
		MactchPracticeRoom room = null;
		
		MatchPractice practice= (MatchPractice) reposity.getCurrentMatchPractice();
		if(practice == null){
			reposity.setCurrentMatchPractice(new MatchPractice());
			practice= (MatchPractice) reposity.getCurrentMatchPractice();
		}
		
		MatchPracticeMember member = null;		
		if(!roomList.isEmpty()){
			
			for(MactchPracticeRoom mroom :  roomList){			
				//判断能否进入房间
				boolean canJoin = mroom.hasMemberOnline();
				if(canJoin){
					MatchPracticeMember resultMember  = mroom.hasMember(employee);
					if(resultMember != null){//存在当前学员
						member = resultMember;
						member.setSessionTag(sessionTag);
						if(member != null){
			 				return member.getRoom();
						} 
					}else{//不存在学员，则使用当前房间
						room = mroom;
						break;
					}	
				}				
			}
		}
		
		member = new MatchPracticeMember();
		member.setUser(employee);
		member.setSessionTag(sessionTag);
		member.setPractice(practice);
		dao.save(session, member);
		practice.getMemberRecords().add(member);
		
		
		if(room == null){
			room= new MactchPracticeRoom();
			//房间不存在，创建房间
			List<Question> questionList=dao.findByHQL(session,
					"from Question where questionType_Enum=1 and questionCommType.id=?0 and hasRefOtherQuestion=0", Question.class, reposity.getComm().getId());
			if(questionList.isEmpty() ){//题目数目不满足要求
				return null;
			}
			List<Question> questionSortList = questionList.stream().filter(
					question -> !question.getQuestionType().equals(Question_Enum.QuestAndAnswer.toString())).collect(Collectors.toList());
			if( questionList.size() < GlobalInfo.getMatchPracticeCorrentCount()){//题目数目不满足要求
				return null;
			}
			// 打乱题目顺序
			Collections.shuffle(questionSortList);
			room.setTree(reposity.getComm());
			room.setRoomCode(GlobleCodeMsg.getInstance().getMaxMatchQuesRoomStr(dao,session));

			room.getQuestionList().addAll(questionSortList.subList(0, Math.min(50, questionSortList.size())));//为节约开销只取50个题目
			dao.save(session, room);		
		}
		
		member.setRoom(room);
		room.getMemberSet().add(member);
		
 		return room;
	}
	
	
	//获取组内成员学习
	public void getMemberJSON(JSONObject roomInfo,List<WebSocketSession> wsSessionList){
		
		roomInfo.put("roomid",this.getId());
 		roomInfo.put("roomNo",this.getRoomCode());
 		roomInfo.put("roomstate",this.getState().toString());
		JSONArray userDataArray =new JSONArray();
		roomInfo.put("userDataArray",userDataArray);

		for(MatchPracticeMember member : this.getMemberSet()){
			JSONObject obj = new JSONObject();

			String sessionTag = member.getSessionTag();
			WebSocketSession userSession=WsSessionManager.getInstance().get(sessionTag);
			if(userSession == null || !userSession.isOpen()){
				obj.put("online", false);
			}else{
				obj.put("online", true);
				wsSessionList.add(userSession);
			}

			obj.put("userName", member.getUser().getUserName());
			
			obj.put("photo", member.getUser().getHeadportraitUrlServerPath());
			
			obj.put("userCode", member.getUser().getCode());
			obj.put("userID", member.getUser().getId());
			obj.put("isWinner", member.getIsChampion());
			obj.put("correntNum", member.getCurrentCorrentNum());
			userDataArray.add(obj);
		}
	}
	
	

	
	
}
