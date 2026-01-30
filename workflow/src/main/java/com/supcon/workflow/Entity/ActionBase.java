package com.supcon.workflow.Entity;

import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.LangHelper;
import org.hibernate.Session;
import org.hibernate.annotations.GenericGenerator;
import sun.reflect.generics.reflectiveObjects.NotImplementedException;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.Table;
import javax.persistence.Version;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Entity 
@Table
@Inheritance(strategy = InheritanceType.JOINED) 
public class ActionBase {
	
	public ActionBase()
	{
		setId(UUID.randomUUID().toString());
		needsign = false;
	}
	
	public   String GetActionType()
    {
        throw new NotImplementedException();
    }
	 public   boolean AddNodeToAllNodeList(List<ActionBase> AllNodeDic, ActionBase oAction)
     {
         for (int i = 0; i < AllNodeDic.size(); ++i)
         {
             if (oAction.getId() == AllNodeDic.get(i).getId())
             {
                 return false;
             }
          }

         AllNodeDic.add(oAction);
         return true;
     }
	 
     public   void UpdateLeave(int i)
    {
        throw new NotImplementedException();
    }
    public   ActionBase execute(Session  session,BaseDaoNoGenericsImp dao,  WorkFlowInstance oWFInstance, Map<String, String[]> Param, String strCurUserEmployeeID,IMediator mediator) throws Exception
    {
        throw new NotImplementedException();
    }
    
    
	@Id
	@Column(name="id")
	@GeneratedValue(generator = "paymentableGenerator" ) 
	@GenericGenerator(name = "paymentableGenerator", strategy = "assigned")
	private String id;

	@Version
	private int version; 

	public int getVersion() {
		return version;
	}
	
	public String getId() {
		return id; 
	}
	 
	public void setId(String id) {
		this.id = id;
	}
	
	@Override
	public int hashCode() {//注意，这里重写与否决定于结果
	   
		return id.hashCode();
	}
 
 
	private Boolean needsign;
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
	 
		ActionBase other = (ActionBase) obj;
		 return	 (id.equals(other.getId()));
		 
	}
	
	 public int getLevel() {
		return level;
	}

	public void setLevel(int level) {
		this.level = level;
	}
	
	@Column
	private   int level; //层次
	 
	@Column(name="leftex")
	private   int left;
	@Column
	private   int top ;
	@Column
	private   int width ;
	@Column
	private   int height ;
     /// public virtual Company company { get; set; }
	@Column
	private   String title ;
      
      
	public   void updateTableInfo(  WorkFlowInstance oWFInstance, Map<String, String[]> Param  , String strCurUserEmployeeID)
    {

        throw new NotImplementedException();

    }


    public   void getJsonData(JSONObject dyInfo)
    {
        throw new NotImplementedException();
    }


    public   void getNextNode(  List<ActionBase> nextlist)
    {
        throw new NotImplementedException();
    }

    public   void getNextSpecNode(  List<ActionBase> nextlist )
    {
    
    }
    public   void getPerSpecNode(  List<ActionBase> nextlist )
    {

    }
    public   void getAllNode( List<ActionBase> AllNodeDic)
    {
        throw new NotImplementedException();
    }

	public String getTitle() {
		return title != null ? getInnerLanguage(title) : "";
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public int getLeft() {
		return left;
	}

	public void setLeft(int left) {
		this.left = left;
	}

	public int getTop() {
		return top;
	}

	public void setTop(int top) {
		this.top = top;
	}

	public int getWidth() {
		return width;
	}

	public void setWidth(int width) {
		this.width = width;
	}

	public int getHeight() {
		return height;
	}

	public void setHeight(int height) {
		this.height = height;
	}

	public Boolean getNeedsign() {
		if(needsign == null)
		{
			return false;
		}
		return needsign;
	}

	public void setNeedsign(Boolean needsign) {
		this.needsign = needsign;
	}

	public String getInnerLanguage(String text) {
		boolean isChinese = LangHelper.isChineseLanguageEvn(null);
		// 开始
		String start_CN = LangHelper.getMessageByLang("auto_1615", true);
		String start_EN = LangHelper.getMessageByLang("auto_1615", false);
		if (text.equals(start_CN) || text.equals(start_EN) || text.equals("auto_1615")) {
			return isChinese ? start_CN : start_EN;
		}
		// 制单
		String node_CN = LangHelper.getMessageByLang("auto_1519", true);
		String node_EN = LangHelper.getMessageByLang("auto_1519", false);
		if (text.equals(node_CN) || text.equals(node_EN) || text.equals("auto_1519")) {
			return isChinese ? node_CN : node_EN;
		}
		// 审批活动
		String action_CN = LangHelper.getMessageByLang("auto_2633", true);
		String action_EN = LangHelper.getMessageByLang("auto_2633", false);
		if (text.equals(action_CN) || text.equals(action_EN) || text.equals("auto_2633")) {
			return isChinese ? action_CN : action_EN;
		}
		// 决策
		String decision_CN = LangHelper.getMessageByLang("auto_2634", true);
		String decision_EN = LangHelper.getMessageByLang("auto_2634", false);
		if (text.equals(decision_CN) || text.equals(decision_EN) || text.equals("auto_2634")) {
			return isChinese ? decision_CN : decision_EN;
		}
		// 生效
		String end_CN = LangHelper.getMessageByLang("OK", true);
		String end_EN = LangHelper.getMessageByLang("OK", false);
		if (text.equals(end_CN) || text.equals(end_EN) || text.equals("OK")) {
			return isChinese ? end_CN : end_EN;
		}
		// 真
		String true_CN = LangHelper.getMessageByLang("auto_1692", true);
		String true_EN = LangHelper.getMessageByLang("auto_1692", false);
		if (text.equals(true_CN) || text.equals(true_EN) || text.equals("auto_1692")) {
			return isChinese ? true_CN : true_EN;
		}
		// 假
		String false_CN = LangHelper.getMessageByLang("auto_1693", true);
		String false_EN = LangHelper.getMessageByLang("auto_1693", false);
		if (text.equals(false_CN) || text.equals(false_EN) || text.equals("auto_1693")) {
			return isChinese ? false_CN : false_EN;
		}

		return text;
	}
    
}
