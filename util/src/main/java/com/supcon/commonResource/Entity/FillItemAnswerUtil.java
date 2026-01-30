package com.supcon.commonResource.Entity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.LangHelper;

//处理填空题答案导入、导出工具类
public class FillItemAnswerUtil {

	//表单单元格内容
	private String cellContent;
	//类型（0:填空题；1：列表题；2：复选题）
	private String ftype;
	//编码（同一填空题内的填空项间编码不可重复）
	private String fcode;
	//列表或选项（填空题类型不填）
	private String fitem;
	//答案类型（0：简单类型；1：复杂类型）
	private String fanswerType;
	//填空题答案/答案项
	private String fanswers;
	//分值
	private String fscore;
	//默认显示类型（0：简单类型；1：复杂类型）
	private String fdefaultShowType;
	//默认显示
	private String fdefaultShowContent;
	//答题顺序
	private String forderIndex;
	//前置项题目
	private String fpreQuestion;
	
	public FillItemAnswerUtil(){
		setCellContent("");
		setFtype("");
		setFcode("");
		setFitem("");
		setFanswerType("");
		setFanswers("");
		setFscore("");
		setFdefaultShowType("");
		setFdefaultShowContent("");
		setForderIndex("");
		setFpreQuestion("");
	}
	
	public String getCellContent() {
		return cellContent;
	}


	public void setCellContent(String cellContent) {
		this.cellContent = cellContent;
	}


	public String getFtype() {
		return ftype;
	}


	public void setFtype(String ftype) {
		this.ftype = ftype;
	}


	public String getFcode() {
		return fcode;
	}


	public void setFcode(String fcode) {
		this.fcode = fcode;
	}


	public String getFitem() {
		return fitem;
	}


	public void setFitem(String fitem) {
		this.fitem = fitem;
	}


	public String getFanswerType() {
		return fanswerType;
	}


	public void setFanswerType(String fanswerType) {
		this.fanswerType = fanswerType;
	}


	public String getFanswers() {
		return fanswers;
	}


	public void setFanswers(String fanswers) {
		this.fanswers = fanswers;
	}


	public String getFscore() {
		return fscore;
	}


	public void setFscore(String fscore) {
		this.fscore = fscore;
	}


	public String getFdefaultShowType() {
		return fdefaultShowType;
	}


	public void setFdefaultShowType(String fdefaultShowType) {
		this.fdefaultShowType = fdefaultShowType;
	}


	public String getFdefaultShowContent() {
		return fdefaultShowContent;
	}


	public void setFdefaultShowContent(String fdefaultShowContent) {
		this.fdefaultShowContent = fdefaultShowContent;
	}


	public String getForderIndex() {
		return forderIndex;
	}


	public void setForderIndex(String forderIndex) {
		this.forderIndex = forderIndex;
	}


	public String getFpreQuestion() {
		return fpreQuestion;
	}


	public void setFpreQuestion(String fpreQuestion) {
		this.fpreQuestion = fpreQuestion;
	}

	public static enum Title_Enum {

		type("z_0077"),
		code("z_0078"),
		item("z_0079"),
		answerType("z_0080"),
		answers("z_0081"),
		score("z_0082"),
		defaultShowType("z_0083"),
		defaultShowContent("z_0084"),
		orderIndex("z_0085"),
		preQuestion("z_0086");
		
	    private String uitype;

		Title_Enum(String uitype) {
	        this.uitype = uitype;
	    }
	    public String toString()
	    {
	    	return LangHelper.getMessage(uitype.toString());
	    }	
	}
	
	private static List<String> itemContenList = new ArrayList<>(
			Arrays.asList(
					Title_Enum.type.toString(),
					Title_Enum.code.toString(),
					Title_Enum.item.toString(),
					Title_Enum.answerType.toString(),
					Title_Enum.answers.toString(),
					Title_Enum.score.toString(),
					Title_Enum.defaultShowType.toString(),
					Title_Enum.defaultShowContent.toString(),
					Title_Enum.orderIndex.toString(),
					Title_Enum.preQuestion.toString()
					));
	
	//填空项类型集合--0：填空项；1：列表项；2：复选项
	private static List<String> itemTypeArr=new ArrayList<>(Arrays.asList("0","1","2"));
	//答案类型集合--0：简单类型；1：复杂类型
	private static List<String> answerTypeArr=new ArrayList<>(Arrays.asList("0","1"));
	//默认显示类型集合--0：简单类型；1：复杂类型
	private static List<String> defaultShowTypeArr=new ArrayList<>(Arrays.asList("0","1"));

	public String checkStr(String content){
		//将单元格中的字符串转化为Map集合
		Map<String,String> titieContentMap=new HashMap<String,String>();//记录标签和标签后面内容的集合
		Map<String,Integer> titieIndexMap=new HashMap<String,Integer>();//记录标签和字符串中位置的集合
		
		for(String title : itemContenList){
			int index = content.indexOf(title);
			if(index != -1){
				titieIndexMap.put(title, index);
			}
		}
		//对titieIndexMap集合进行升序排序
		Map<String, Integer> sortedTitieIndexMap = new LinkedHashMap<String,Integer>();
		titieIndexMap.entrySet().stream().sorted(Map.Entry.comparingByValue()).forEachOrdered(x-> sortedTitieIndexMap.put(x.getKey(),x.getValue()));
	
		List<Integer> sortedIndexCollection=new ArrayList<Integer>(sortedTitieIndexMap.values());//标签位置的排序集合

		int index=0;
		for(String title : sortedTitieIndexMap.keySet()){
			int start=sortedIndexCollection.get(index)+title.length()+1;
			int end =index < sortedIndexCollection.size() -1 ?  sortedIndexCollection.get(index+1)-1: content.length();
			String titleContent=content.substring(start, end);
			titieContentMap.put(title, titleContent.trim());
			index ++;
		}
		
		String err="";	
		
		String tyle=titieContentMap.get(Title_Enum.type.toString());//类型
		String code=titieContentMap.get(Title_Enum.code.toString());//编码
		String item=titieContentMap.get(Title_Enum.item.toString());//列表或选项
		String answerType=titieContentMap.get(Title_Enum.answerType.toString());//答案类型
		String answers=titieContentMap.get(Title_Enum.answers.toString());//填空题答案或答案项
		String score=titieContentMap.get(Title_Enum.score.toString());//分值
		String defaultShowType=titieContentMap.get(Title_Enum.defaultShowType.toString());//默认显示类型
		String defaultShowContent=titieContentMap.get(Title_Enum.defaultShowContent.toString());//默认显示内容
		String orderIndex=titieContentMap.get(Title_Enum.orderIndex.toString());//答题顺序
		String preQuestion=titieContentMap.get(Title_Enum.preQuestion.toString());//前置项题目
		
		if(tyle == null || tyle.isEmpty()){
			err += LangHelper.getMessage("z_0087")+";&nbsp;&nbsp;";
		}else if(!itemTypeArr.contains(tyle)){
			err += LangHelper.getMessage("auto_2482")+tyle+LangHelper.getMessage("z_0088")+";&nbsp;&nbsp;"; 
		}else{
			if(tyle.equals("1") || tyle.equals("2")){
				if(item == null || item.isEmpty()){
					err +=  LangHelper.getMessage("z_0089")+";&nbsp;&nbsp;"; 
				}			
			}
		}
		
		if(code == null || code.isEmpty()){
			err += LangHelper.getMessage("z_0090")+";&nbsp;&nbsp;";
		}
		
		if(answerType == null || answerType.isEmpty()){
			err += LangHelper.getMessage("z_0091")+";&nbsp;&nbsp;";
		}else if(!answerTypeArr.contains(answerType)){
			err += LangHelper.getMessage("z_0092")+answerType+LangHelper.getMessage("z_0093")+";&nbsp;&nbsp;"; 
		}else if(answerType.equals("1")){//答案类型填写正确的情况下，判断复杂类型的答案数据是否为JSON格式
			//答案为复杂类型，判断答案的填写格式是否为JSON格式，键是否为“refCode、refValue、value”中的一种
			if(CommonHelper.isJsonArray(answers)){//判断答案是否为json格式
				//判断键是否为“refCode、refValue、value”中的一种
				JSONArray ja=	JSONArray.parseArray(answers);
			    for(int ai=0;ai<ja.size();ai++) {
				      JSONObject js=ja.getJSONObject(ai);
				      Set<String> keys = js.keySet();
				       for(String str: keys){
				    	   if(!str.trim().equals("refCode") && !str.trim().equals("refValue") && !str.trim().equals("value")){
				    		   err+=LangHelper.getMessage("z_0094")+"<span style='color:#FF0000;font-weight:bold;'>"+str+"</span>"+LangHelper.getMessage("auto_1867")+"refCode"+LangHelper.getMessage("auto_1529")+"refValue"+LangHelper.getMessage("auto_1529")+"value"+LangHelper.getMessage("auto_1868")+";&nbsp;&nbsp;";
				    	   }
				       }		   
				}
			}else{
				err+=answers+""+LangHelper.getMessage("auto_1869")+"json"+LangHelper.getMessage("auto_1870")+";&nbsp;&nbsp;";
			}
			
		}
		
		if(score == null || score.isEmpty()){
			err += LangHelper.getMessage("auto_1000")+";&nbsp;&nbsp;";
		}else if(!score.matches("^\\+?\\d+(\\.\\d+)?$")){
			err+=LangHelper.getMessage("auto_992")+":"+score+""+LangHelper.getMessage("auto_1744")+";&nbsp;&nbsp;";
		}
		
		if(defaultShowType != null && !defaultShowType.isEmpty()){	
			if( !defaultShowTypeArr.contains(defaultShowType)){
				err += LangHelper.getMessage("z_0095")+defaultShowType+LangHelper.getMessage("z_0093")+";&nbsp;&nbsp;"; 
			}else if(defaultShowType.equals("1")){
				//默认显示类型为复杂类型，判断填写格式是否为JSON格式，键是否为“refCode、refValue、value”中的一种
				if(CommonHelper.isJsonArray(defaultShowContent)){//判断答案是否为json格式
					//判断键是否为“refCode、refValue、value”中的一种
					JSONArray ja=	JSONArray.parseArray(defaultShowContent);
					for(int ai=0;ai<ja.size();ai++) {
						JSONObject js=ja.getJSONObject(ai);
						Set<String> keys = js.keySet();
						for(String str: keys){
							if(!str.trim().equals("refCode") && !str.trim().equals("refValue") && !str.trim().equals("value")){
								err+= LangHelper.getMessage("z_0096")+"<span style='color:#FF0000;font-weight:bold;'>"+str+"</span>"+LangHelper.getMessage("auto_1867")+"refCode"+LangHelper.getMessage("auto_1529")+"refValue"+LangHelper.getMessage("auto_1529")+"value"+LangHelper.getMessage("auto_1868")+";&nbsp;&nbsp;";
							}
						}		   
					}
				}else{
					err+= LangHelper.getMessage("z_0097")+defaultShowContent+""+LangHelper.getMessage("auto_1869")+"json"+LangHelper.getMessage("auto_1870")+";&nbsp;&nbsp;";
				}
			}
		}
		
		//答题顺序应为数值
		if(orderIndex != null && !orderIndex.isEmpty() && !orderIndex.trim().matches("^\\d+(\\.\\d+)?$")){
			err+=LangHelper.getMessage("auto_1002")+";&nbsp;&nbsp;";
		}
		
		if(err.isEmpty()){//无错误，则将值复制到对象属性中
			if(tyle != null && !tyle.isEmpty()){
				this.setFtype(tyle);
			}
			if(code != null && !code.isEmpty()){
				this.setFcode(code);
			}
			if(item != null && !item.isEmpty()){
				this.setFitem(item);
			}
			if(answerType != null && !answerType.isEmpty()){
				this.setFanswerType(answerType);
			}
			if(answers != null && !answers.isEmpty()){
				this.setFanswers(answers);
			}
			if(score != null && !score.isEmpty()){
				this.setFscore(score);
			}
			if(defaultShowType != null && !defaultShowType.isEmpty()){
				this.setFdefaultShowType(defaultShowType);
			}
			if(defaultShowContent != null && !defaultShowContent.isEmpty()){
				this.setFdefaultShowContent(defaultShowContent);
			}
			if(orderIndex != null && !orderIndex.isEmpty()){
				this.setForderIndex(orderIndex);
			}
			if(preQuestion != null && !preQuestion.isEmpty()){
				this.setFpreQuestion(preQuestion);
			}
			this.setCellContent(content);

		}
		
		return err;
	}
	
	//返回答案项的JSONObject
	public JSONObject getJSONDesc(String id){
		JSONObject object =new JSONObject();
		/*
			<input placeholder=\"填空:"+getValueFromJSON(obj,"index")+":"+getValueFromJSON(obj,"answer").replaceAll("\"", "&quot;")+":"+getValueFromJSON(obj,"score")+"\" readonly=\"readonly\" class=\"answerplugin\" score=\""+getValueFromJSON(obj,"score")+"\" peranswer=\""+getValueFromJSON(obj,"perquestion")+"\" code=\""+getValueFromJSON(obj,"code")+"\" defaultshow=\""+getValueFromJSON(obj,"default").replaceAll("\"", "&quot;")+"\" no=\""+getValueFromJSON(obj,"index")+"\" answer=\""+getValueFromJSON(obj,"answer").replaceAll("\"", "&quot;")+"\" id=\""+getValueFromJSON(obj,"id")+"\" type=\"text\" />
			<input style=\"width:140px;\" placeholder=\" 列表:"+getValueFromJSON(obj,"list")+":"+getValueFromJSON(obj,"index")+":"+getValueFromJSON(obj,"answer").replaceAll("\"", "&quot;")+":"+getValueFromJSON(obj,"score")+"\" readonly=\"readonly\" class=\"answerlistplugin\" list=\""+getValueFromJSON(obj,"list")+"\" score=\""+getValueFromJSON(obj,"score")+"\" no=\""+getValueFromJSON(obj,"index")+"\" defaultshow=\""+getValueFromJSON(obj,"default").replaceAll("\"", "&quot;")+"\" code=\""+getValueFromJSON(obj,"code")+"\" peranswer=\""+getValueFromJSON(obj,"perquestion")+"\" answer=\""+getValueFromJSON(obj,"answer").replaceAll("\"", "&quot;")+"\" id=\""+getValueFromJSON(obj,"id")+"\" />
			<input style=\"width:140px;\" placeholder=\" 复选框:"+getValueFromJSON(obj,"items")+":"+getValueFromJSON(obj,"index")+":"+getValueFromJSON(obj,"answer").replaceAll("\"", "&quot;")+":"+getValueFromJSON(obj,"score")+"\" readonly=\"readonly\" class=\"answerCheckBoxplugin\" peranswer=\""+getValueFromJSON(obj,"perquestion")+"\" code=\""+getValueFromJSON(obj,"code")+"\" defaultshow=\""+getValueFromJSON(obj,"default").replaceAll("\"", "&quot;")+"\" checkbox=\""+getValueFromJSON(obj,"items")+"\" score=\""+getValueFromJSON(obj,"score")+"\" no=\""+getValueFromJSON(obj,"index")+"\" answer=\""+getValueFromJSON(obj,"answer").replaceAll("\"", "&quot;")+"\" id=\""+getValueFromJSON(obj,"id")+"\" />
		 * */

		if(this.getFtype().equals("0")){//填空项
			/*
			 * 	填空题项
	    placeholder："填空:显示顺序:答案:分数" 
	    readonly："readonly" 
	    class："answerplugin" 
	    score:"1"
	    peranswer:""
	    code:"1"
	    defaultshow:""
	    no:""
	    answer:"" 
	    id:""
	    type:"text"
	    preid:""		
			 * 
			 * */
			object.put("placeholder", LangHelper.getMessage("z_0098")+this.getForderIndex()+":"+this.getFanswers()+":"+this.getFscore());
			object.put("readonly", "readonly");
			object.put("class", "answerplugin");
			object.put("score", this.getFscore());
			object.put("peranswer", this.getFpreQuestion());
			object.put("code", this.getFcode());
			object.put("defaultshow", this.getFdefaultShowContent());
			object.put("no", this.getForderIndex());
			object.put("answer", this.getFanswers());
			object.put("id", id);
			object.put("type", "text");
			object.put("preid", "");

		}else if(this.getFtype().equals("1")){//列表项
			/*
			 *   列表项
	    style="width:140px;"
	    placeholder=" 列表:列表项:显示顺序:答案:分数" 
	    readonly="readonly"
	    class="answerlistplugin"
	    list=""
	    score=""
	    no=""
	    defaultshow=""
	    code=""
	    peranswer=""
	    answer=""
	    id=""
	    preid=""
			 * */
			object.put("style", "width:140px;");
			object.put("placeholder", LangHelper.getMessage("z_0099")+this.getFitem()+":"+this.getForderIndex()+":"+this.getFanswers()+":"+this.getFscore());
			object.put("readonly", "readonly");
			object.put("class", "answerlistplugin");
			object.put("list", this.getFitem());
			object.put("score", this.getFscore());
			object.put("no", this.getForderIndex());
			object.put("defaultshow", this.getFdefaultShowContent());
			object.put("code", this.getFcode());
			object.put("peranswer", this.getFpreQuestion());
			object.put("answer", this.getFanswers());
			object.put("id", id);
			object.put("preid", "");

		}else if(this.getFtype().equals("2")){//复选框项
			/*
				    复选项
	    style="width:140px;"
	    placeholder="复选框:选项:显示顺序:答案:分数"
	    readonly="readonly"
	    class="answerCheckBoxplugin"
	    peranswer=""
	    code=""
	    defaultshow=""
	    checkbox=""
	    score=""
	    no=""
	    answer=""
	    id=""
	    preid=""
			 * */
			object.put("style", "width:140px;");
			object.put("placeholder", LangHelper.getMessage("z_0100")+this.getFitem()+":"+this.getForderIndex()+":"+this.getFanswers()+":"+this.getFscore());
			object.put("readonly", "readonly");
			object.put("class", "answerCheckBoxplugin");
			object.put("peranswer", this.getFpreQuestion());
			object.put("code", this.getFcode());
			object.put("defaultshow", this.getFdefaultShowContent());
			if( ! CommonHelper.isJsonArray(this.getFitem())){//判断答案是否为json格式	
				//复选框选项不是json数组格式，则需要创建一个json数组字符串
				String[] itemArr=this.getFitem().split(";");
				JSONArray jsonStr=new JSONArray();
				for(String str : itemArr){
					JSONObject obj=new JSONObject();
					obj.put("item", str);
					obj.put("setting",new Object[0]);
					jsonStr.add(obj);
				}	
				object.put("checkbox", jsonStr.toJSONString());
			}else{
				object.put("checkbox", this.getFitem());
			}			
			object.put("score", this.getFscore());
			object.put("no", this.getForderIndex());
			object.put("answer", this.getFanswers());
			object.put("id", id);
			object.put("preid", "");	
		}
		return object;
	}
	
	//从jsonObject中获取key值
	public static String getContent(JSONObject jsonObject , String key){
		return jsonObject.get(key) != null ? jsonObject.getString(key) : "";
	}
	
	//从网页的JSONObject对象中获取网页的单元格内容
	public static String getCellcontentFromJSON(JSONObject jsonObject) {
		
		if(jsonObject == null){
			return "";
		}
		String content ="";	
		
		String className=getContent( jsonObject, "class");

		Map<String,String> amo=new HashMap<String,String>();
		
		if(className.equals("answerplugin")){//填项类型的答案
			
			amo.put(Title_Enum.type.toString(), "0");
 			amo.put(Title_Enum.item.toString(), "");	
			
		}else if(className.equals("answerlistplugin")){//列表类型的答案
 			
			amo.put(Title_Enum.type.toString(), "1");
 			amo.put(Title_Enum.item.toString(), getContent(jsonObject, "list"));		 
			
		}else if(className.equals("answerCheckBoxplugin")){//复选框类型的答案
			
			amo.put(Title_Enum.type.toString(), "2");
			amo.put(Title_Enum.item.toString(), getContent(jsonObject, "checkbox"));
		}
		
		amo.put(Title_Enum.code.toString(),getContent(jsonObject, "code"));
		amo.put(Title_Enum.answerType.toString(), CommonHelper.isJsonArray(getContent(jsonObject, "answer")) ? "1" : "0");
		amo.put(Title_Enum.answers.toString(), getContent(jsonObject, "answer"));
		amo.put(Title_Enum.score.toString(),getContent(jsonObject, "score"));
		amo.put(Title_Enum.defaultShowType.toString(), CommonHelper.isJsonArray(getContent(jsonObject, "defaultshow")) ? "1" : "0" );
		amo.put(Title_Enum.defaultShowContent.toString(), getContent(jsonObject, "defaultshow"));
		amo.put(Title_Enum.orderIndex.toString(), getContent(jsonObject, "no"));
		amo.put(Title_Enum.preQuestion.toString(), getContent(jsonObject, "peranswer"));
		
		content=Title_Enum.type.toString() +":"+ amo.get(Title_Enum.type.toString())+"\n"
				+Title_Enum.code.toString() +":"+ amo.get(Title_Enum.code.toString())+"\n"
				+Title_Enum.item.toString() +":"+ amo.get(Title_Enum.item.toString())+"\n"
				+Title_Enum.answerType.toString() +":"+ amo.get(Title_Enum.answerType.toString())+"\n"
				+Title_Enum.answers.toString() +":"+ amo.get(Title_Enum.answers.toString())+"\n"
				+Title_Enum.score.toString() +":"+ amo.get(Title_Enum.score.toString())+"\n"
				+Title_Enum.defaultShowType.toString() +":"+ amo.get(Title_Enum.defaultShowType.toString())+"\n"
				+Title_Enum.defaultShowContent.toString() +":"+ amo.get(Title_Enum.defaultShowContent.toString())+"\n"
				+Title_Enum.orderIndex.toString() +":"+ amo.get(Title_Enum.orderIndex.toString())+"\n"
				+Title_Enum.preQuestion.toString() +":"+ amo.get(Title_Enum.preQuestion.toString())
				;
 		return content;
	}
	
}
