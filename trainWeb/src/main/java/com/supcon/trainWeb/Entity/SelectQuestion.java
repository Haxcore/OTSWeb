package com.supcon.trainWeb.Entity;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import org.hibernate.Session;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Table;
import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;


@Entity 
@Table
@Inheritance(strategy = InheritanceType.JOINED)
public class SelectQuestion extends Question{

	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="SelectQuestion")
	@OrderColumn(name="SelectQuestionIndex")
	public List<SelectItem> selectItemList;

	public List<SelectItem> getSelectItemList() {
		return selectItemList;
	}

	public void setSelectItemList(List<SelectItem> selectItemList) {
		this.selectItemList = selectItemList;
	}

	
	 
	
	
	public SelectQuestion()
	{
		selectItemList = new ArrayList<SelectItem>();
	}
	
	//返回在考试时该题的默认选择状态
	public void setInitState(JSONObject ret)
	{
		ret.put("state", "");
	}
	

	@Override
	public void report(  JSONArray jsonAry) {
		// TODO Auto-generated method stub
		
		boolean bfind = false;
		
		for(int i=0; i<jsonAry.size(); ++i)
		{
			JSONObject temp = jsonAry.getJSONObject(i);
			
			if(temp.getString("questionid").equals( getId()))
			{
				bfind = true;
				
				
			}
		}
		
		if(!bfind)
		{
			JSONObject temp = new JSONObject();
			temp.put("questionid",  getId());
			temp.put("title",  getTitle());
			
			
			JSONArray items = new JSONArray();
			
			temp.put("items", items);
		 	
			for(int i=0; i< getSelectItemList().size(); ++i)
			{
				JSONObject item = new JSONObject();
				item.put("id",  getSelectItemList().get(i).getId());
				item.put("count", 0);
				item.put("title",  getSelectItemList().get(i).getTitle() );
				items.add(item);
			}
			
			jsonAry.add(temp);
		}
		
	}
	
	
	@Override
public String getAnswer()
{
	StringBuffer stringBuffer=new StringBuffer();
	
	//获取标准答案
	for (SelectItem item :  getSelectItemList()) {
		
		if(item.isPicked()) { 
			stringBuffer.append(item.getItemNo()+"\t");  
		}
	}
	
	return stringBuffer.toString() ;
}
	
	
	@Override
	public void setJsonData(JSONObject obj) {
		super.setJsonData(obj);
		
		
		
		JSONArray items = obj.getJSONArray("items"); 
		for(int i=0; i<items.size();	++i) {
			JSONObject item = items.getJSONObject(i);

				SelectItem d = new SelectItem(); 
				d.setItemNo(item.getString("no"));
				d.setId(item.getString("id")); 
				d.setTitle(item.getString("title"));
				d.setPicked(item.getString("rightitem") != null && item.getBoolean("rightitem"));
				d.setQuestion(this);
		
				this.getSelectItemList().add(d); 
		}

		
	}
	
	@Override
	public JSONObject getJsonData() {
		// TODO Auto-generated method stub
		JSONObject ret =   super.getJsonData();
		setInitState(ret);
		
		
		JSONArray dyItems = new JSONArray();
		
		try {
			if (this.getSelectItemList() != null && !this.getSelectItemList().isEmpty()) {
				for(int i=0; i<this.getSelectItemList().size(); ++i)
				{
					JSONObject item = new JSONObject();
					SelectItem selectItem = this.getSelectItemList().get(i);
					if(selectItem == null)
					{
						continue;
					}

					item.put("no", selectItem.getItemNo()  );
					item.put("title",  selectItem.getTitle()  );
					item.put("id",   selectItem.getId() );

					item.put("rightitem",   selectItem.isPicked() );

					dyItems.add(item);
				}
			} else {
				ret.put("valid", false);
			}
		} catch (Exception e) {
			ret.put("valid", false);
			//e.printStackTrace();
		}


		ret.put("items", dyItems);
		
		ret.put("code",  this.getCode());
		
		ret.put("answertype", this.getAnswertype());
		
		if(this.getAnswertype() == 0  ) {
			ret.put("picked",  this.getStandardAnswer() );
		}
		
		else if(this.getAnswertype() == 1)
		{
			ret.put("complexAnswer",  this.getStandardAnswer());
		}
		return ret;
	}
	@Override
	public void save(HttpServletRequest request,BaseDaoNoGenerics  baseDaoNoGenerics, Session session)
	{
		super.save(request, baseDaoNoGenerics, session);
	}



	 
}
