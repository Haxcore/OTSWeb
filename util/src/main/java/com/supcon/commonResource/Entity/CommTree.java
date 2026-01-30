package com.supcon.commonResource.Entity;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.enumClass.CommTreeRoot_Enum;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Table;
import javax.persistence.Version;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.Stack;
import java.util.UUID;
 

 

 

@Entity 
 
@Inheritance(strategy = InheritanceType.JOINED)
@Table(name="CommTree")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)  
public class CommTree implements CommTreeInterface{

	
 
	public String getRootId()
	{
		if(this.getParent() == null)
		{
			return this.getId();
		}
		
		return this.getParent().getRootId();
	}
	public CommTree()
	{
		setId(UUID.randomUUID().toString());
		setChildrenList(new ArrayList<CommTree>());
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
 
 
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
	 
		CommTree other = (CommTree) obj;
		return (id.equals(other.getId()));
		 
	}

	public List<CommTree> getChildrenList( ) {
		
		return childrenList;
	}
	
	public void getAllChildrenList( List<CommTree> list) {
		list.add(this);
		for(CommTree iter : getChildrenList())
		{
			if(!iter.getDeleted()) {
				iter.getAllChildrenList(list);
			}
		} 
    }


	public void setChildrenList(List<CommTree> childrenList) {
		this.childrenList = childrenList;
	}

 

	public CommTree getParent() {
		return parent;
	}

	public void setParent(CommTree parent) {
		this.parent = parent;
	}



 
	public String getName() {
		
		if(this.getParent() == null){
			try {
				CommTreeRoot_Enum value = CommTreeRoot_Enum.valueOf(this.getId());
				if( value != null && name.equalsIgnoreCase("root")){
					return value.toString();
				}
			} catch (IllegalArgumentException e) {
			}
		}
    	return name;
 	}

	public void setName(String name) {
		this.name = name;
	}



	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	@Column
	private String name;
	
	@Column
	private String code;
	
	@Column
	private Boolean shareInfo;
	
	@Column
	private Boolean deleted;
	
	public Boolean getDeleted() {
		return deleted==null?false:deleted;
	}
	public void setDeleted(Boolean deleted) {
		this.deleted = deleted;
	}
	public Boolean getShareInfo() {
		return shareInfo;
	}

	public void setShareInfo(Boolean shareInfo) {
		this.shareInfo = shareInfo;
	}

	@ManyToOne(cascade=CascadeType.DETACH,fetch = FetchType.LAZY)//删除时撤销所有的外键关联
    @JoinColumn(name="parent",nullable=true)
	private CommTree parent;
	
	
	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="parent")
	@OrderColumn(name="CommTreeIndex")  
	@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)  
	private List<CommTree> childrenList;

	public JSONObject getTree( boolean needCode,String filterName,BaseDaoNoGenericsImp dao) {
		
		 return getTree(needCode, filterName, dao, null);
		 
	}
	//过滤、构造包含节点集合的树结构
	public JSONObject getTree(boolean needCode, String filterName, BaseDaoNoGenericsImp dao, Set<CommTree> nodes) {
		if (this.getChildrenList() == null || this.getChildrenList().size() <= 0) {//叶子节点
			 if(filterName != null && !filterName.isEmpty() && !this.getName().contains(filterName)){
				 return null;
			 }
			 if(nodes!=null&&nodes.size()>0&&!nodes.contains(this)) {
				 return null;
			 }
		}
		if(this.getDeleted()!=null&&this.getDeleted()) {
			
			return null;
		}
		JSONObject oRoot = new JSONObject();
		JSONObject metadata = new JSONObject();
		JSONObject attr = new JSONObject();
		
		metadata.put("id", this.getId());
		
		attr.put("id", this.getId());
		attr.put("shareInfo", this.getShareInfo()!=null?this.getShareInfo():false);
		
		oRoot.put("metadata", metadata);
		oRoot.put("attr", attr);
		
		JSONObject oData = new JSONObject();
		
		if(needCode){
			oData.put("title",   (this.getCode() != null ? this.getCode() : "") +":"+this.getName());//返回标题
		}else{
			oData.put("title",  this.getName());
		}
		oData.put("open", this.getShareInfo()!=null?this.getShareInfo():false);
		
		oRoot.put("data", oData);
		
		oRoot.put("leafNode", this.getChildrenList().size()==0);
		JSONArray oChildAry = new JSONArray();
		
		for(CommTree iter : this.getChildrenList())
		{
			//去除空节点
			JSONObject comm=iter.getTree(needCode,filterName,dao,nodes);
			if(comm==null) {
				continue;
			}		
			oChildAry.add(comm);
		}
		
		oRoot.put("children", oChildAry);
		return oRoot;
	}
	public boolean isLeafNode() {
		if(this.getChildrenList()==null||this.getChildrenList().size()==0) {
			return true;
		}
		return false;
	}	
	public String showCompleteContractor() {
		if(this.getParent()!=null) {
			return this.getParent().showCompleteContractor()+"/"+this.getName();
		}
		return this.getName();
	}
	//非递归的深度优先遍历
    public List<List<CommTree>> leafNodeTree() {
        Stack<CommTree> nodeStack = new Stack<>();
        Stack<List<CommTree>> pathStack = new Stack<>();
        List<List<CommTree>> result = new ArrayList<>();
        nodeStack.push(this);
        ArrayList<CommTree> arrayList = new ArrayList<>();
        arrayList.add(this);
        pathStack.push(arrayList);

        while (!nodeStack.isEmpty()) {
            CommTree curNode = nodeStack.pop();
            List<CommTree> curPath = pathStack.pop();

            if (curNode.getDeleted()) {
                continue; // 如果deleted属性为true，则跳过该节点继续下一个循环
            }
			List<CommTree> existChildList = new ArrayList<>();    // 过滤掉被删除的子节点
			curNode.getAllChildrenList(existChildList);
			existChildList.remove(curNode);    // 去掉当前节点
            if (existChildList.size() <= 0) {
            	//叶子节点
                result.add(curPath);
            } else {
                int childSize = curNode.childrenList.size();
                for (int i = childSize - 1; i >= 0; i--) {
                	//子节点入栈，子节点集合入栈
                    CommTree node = curNode.childrenList.get(i);
                    nodeStack.push(node);
                    List<CommTree> list = new ArrayList<>(curPath);
                    list.add(node);
                    pathStack.push(list);
                }
            }
        }
        return result;
    }
    public boolean contain(CommTree type) {
        List<CommTree> cts=new ArrayList<>();
        this.getAllChildrenList(cts);
        if(cts.contains(type)) {
            return true;
        }
        return false;
    }
    
}
