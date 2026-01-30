<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title></title>
<style type="text/css">
      table td{height:20px; padding:20px;}
      #paperSetting .qtitle{
    	min-width: 146px;
	    text-align: right;
	    line-height: 34px;
      }
      .container-fluid #sort li>div{
      	margin: 10px 15px;
      }
      .container-fluid .tagsList{
      	line-height: 20px;
    	padding: 0px 8px;
      }
</style>
</head>
<body>
	<div class="container-fluid" style="margin-top: 10px"><!-- container-fluid 100%宽度 -->
		<form id="paperSetting" class="form-horizontal"><!-- 表单水平布局，form-group代替row样式 -->
	 
			<div class="form-group">
				<input-wrap label='<spring:message code="4000_16"/>:' :required= "true">
					<template  v-slot:input-info >
						<input class="form-control e-element need_check required" placeholder="<spring:message code='x_0443'/>" maxlength="20" type="text" v-model="name" ></input>
					</template>
				</input-wrap>
			</div>
			<div class="form-group" v-if="type == 0">
				<input-wrap label='<spring:message code="auto_1852"/>:' :required= "true">
					<template  v-slot:input-info >
						<div class="col-md-11">
							<label class="radio-inline">
								<input type="radio" @change="checkNumber" class="btn-sm btn-default" name="answerState" id="answerStateOption1" value="0" v-model="difficult"><spring:message code="4000_easy"/></input>
							</label>
							<label class="radio-inline">
								<input type="radio" @change="checkNumber" class="btn-sm btn-default" name="answerState" id="answerStateOption2" value="1" v-model="difficult"><spring:message code="4000_general"/></input>
							</label>
							<label class="radio-inline">
								<input type="radio" @change="checkNumber" class="btn-sm btn-default" name="answerState" id="answerStateOption3" value="2" v-model="difficult"><spring:message code="4000_difficult"/></input>
							</label>
							<label class="radio-inline">
								<input type="radio" @change="checkNumber" class="btn-sm btn-default" name="answerState" id="answerStateOption3" value="3" v-model="difficult"><spring:message code="auto_1731"/></input>
							</label>
						</div>
					</template>
				</input-wrap>
			</div>
			<div v-if="false" class="form-group">
				<label class="control-label col-md-1"><spring:message code="2001_31"/>: </label> 
				<div class="col-md-11">
					<input class="form-control e-element" id="" type="text" v-model="situation" ></input>
				</div>
			</div>
			<div class="form-group">
				<input-wrap label='<spring:message code="0000_5"/>:'>
					<template  v-slot:input-info >
						<textarea style="width: 100%; height: 50px" v-model="profile">
	
						</textarea>
					</template>
				</input-wrap>
			</div>
			<div class="form-group">
				<input-wrap label='<spring:message code="auto_2263"/>:' :required= "true">
					<template  v-slot:input-info >
						<input type="checkbox" id="checkbox" v-model="autoGroup">
					</template>
				</input-wrap>
			</div>
			<div class="form-group">
				<input-wrap label="<spring:message code='x_0444'/>:" :required= "true">
					<template  v-slot:input-info >
						<input type="checkbox" id="checkbox" v-model="hiddenName">
					</template>
				</input-wrap>
			</div>
			<div  class="form-group">
				<input-wrap label='<spring:message code='x_0445'/>:' :required= "true">
					<template  v-slot:input-info >
						<input type="checkbox" id="checkbox" v-model="openStrategy">
					</template>
				</input-wrap>
			</div>
			<div v-if="openStrategy" class="form-group">
				<input-wrap label="<spring:message code='z_0443'/>:" :required= "true">
					<template  v-slot:input-info >
						<select class="filter_cell" v-model="scoreStrategy" style="min-width: 300px">
							<option value="0"><spring:message code='z_0445'/></option>
							<!-- <option value="1">少选得分</option> -->
							<option value="2"><spring:message code='z_0447'/></option>
						</select>
					</template>
				</input-wrap>
				<input-wrap label="<spring:message code='z_0444'/>:" :required= "true"  v-if="strategy==1">
					<template  v-slot:input-info >
						<input placeholder="<spring:message code='x_0446'/>" type="number" min="0" class="filter_cell" v-model='strategyScore' style="min-width: 300px"/>
					</template>
				</input-wrap>
			</div>
			<div class="form-group" v-if="!isTemplate">
			  <el-alert v-if="type == 1"
				    :title="languageConfig.titleTips1"
				    type="warning"
				    :closable="false">
			  </el-alert>
			  <el-alert v-if="type == 0"
				     :title="languageConfig.titleTips2"
				    type="warning"
				    :closable="false">
			  </el-alert>
				<div id="sort">
				    <ul>
				        <li v-for="(item ,i) in items" class="questionList diF" style="align-items: center;">
				            <div class="qindex" style="display:none">{{item.index}}</div>
				            <div class="qid" style="display:none">{{item.id}}</div>
				            <div style="margin-right:5px" class="qtitle">{{textLabels[item.id].label}}</div>
				            <div>
				            	<div class="form-inline" style="width: 230px;">
				            		<div>
				            		     <label class=""><spring:message code="auto_2185"/></label>
				            	    	 <input @input="changeFunc(item, index)" style="width: 100px" class="form-control setNumber e-element" required type="number" min=0  v-model="item.setNumber" :disabled="item.number>0?false:true"></input>  
				            	    	 <label>/</label>
				            	    	 <label class="number">{{item.number}}</label>
				            		</div>
				            	</div>
				            </div>
				            <div v-if="item.id!='fillquestionexam'&&item.id!='essayquestionexam'&&item.id!='meterialquestionexam'"  >
				            	<div class="form-inline">
				            		<div>
				            		     <label class=""><spring:message code="auto_2264"/></label>
				            	    	 <input  style="width: 100px" class="form-control score number" type="number" min=0 v-model="item.score"></input>
				            		</div>
				            	</div>
							</div>
							<div v-if="type == 1&&item.id!='fillquestionexam'&&item.id!='essayquestionexam'">
				            	<div class="form-inline">
				            		<div>
				            			 <label class=""><spring:message code='x_0447'/>：</label>
				            	    	 <input type="checkbox" v-model="item.override">
				            		</div>
				            	</div>
				            </div>
				            <div v-if="item.number>0">
				            	<div class="form-inline">
				            		<div>
				            	    	 <el-button type="text"  v-on:click="openTagDialog(item)"><spring:message code="auto_2265"/></el-button>
				            		</div>
				            	</div>
				            </div>
				           	<div class="diF" style="padding: 10px 0px">
			            		<div v-for="(tagItem ,i) in item.tag.tags" v-if="tagItem.value>0" class="diF tagsList">
			            			<div class="tagItem tomit" style="max-width: 200px" :title="tagItem.name">{{ tagItem.name}} <spring:message code="auto_1603"/>  </div>
			            			<div style="color:blue">{{tagItem.value}}<spring:message code="auto_2266"/>  </div>
								</div>
				            </div>
				            
				        </li>
				    </ul>
				</div>
			</div>
			<div id="dialogTag">
				  <el-form v-model="tags">
				      <div v-for="(item ,i) in tags" class="diF">
						    <span style="height: 40px;line-height: 40px;text-align: center; flex: 1;"  class="tomit"  :title="item.name">{{item.name}}</span>
						    <el-input-number  v-model="item.value"  :min="0"   :max="item.number" ></el-input-number>
						    <span class="" style="height: 40px;line-height: 40px;text-align: center;flex: 1;"><spring:message code="auto_1241"/> {{item.number}}<spring:message code="auto_2266"/></span>
					  </div>
				  </el-form>
			</div>
		</form>	

	</div>

	<%@ include file="../../commonResource/jsp/head.jsp"%>
	<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
	<script type="text/javascript" src="/mainFrame/trainWeb/css/Sortable.min.js"></script>
	<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />   
	 <%@ include file="../userControl/selectTags.jsp"%>
</body>
<style>
	.el-input{
		position: relative;
		font-size: 14px;
		display: inline-block;
		width: 100%;
	}
	.inputWrapCom {
		padding-bottom: 3px !important;
	}
</style>
<script type="text/javascript">
	var paper;

	function initPaper(param){
		paper= new Vue({
			el : '#paperSetting',
			data: function() {
				var languageConfig = {
					"titleTips1":  getLanguage("s_exam_0001")+getLanguage("s_exam_0002")+getLanguage("s_exam_0003")+getLanguage("s_exam_0004"),
					"titleTips2": getLanguage("s_exam_0005") + getLanguage("s_exam_0006")+getLanguage("s_exam_0007")
				}
				
				var textLabels = {
					"selectquestionexam": {
						"label": getLanguage("4000_22"),
						"code": "4000_22"
					},
					"mulselectquestionexam": {
						"label": getLanguage("4000_23"),
						"code": "4000_23"
					},
					"judgequestionexam": {
						"label": getLanguage("4000_judgeQuetion"),
						"code": "4000_judgeQuetion"
					},
					"fillquestionexam": {
						"label": getLanguage("4000_35"),
						"code": "4000_35"
					},
					"essayquestionexam": {
						"label": getLanguage("4000_essayquestion"),
						"code": "4000_essayquestion"
					},
				}
				return {
					name:param["default_name"],
					marker:"",
					autoGroup:false,
					markerid:"",
					difficult:"3",
					picked:"0",
					type:0,//0为随机试卷，1为固定试卷
					situation:"",
					hiddenName:false,
					profile:"",
					textLabels: textLabels,
					languageConfig: languageConfig,
					openStrategy:false,
					scoreStrategy:0,
					strategyScore:0,
					items:[
						{"id":"selectquestionexam","index":0,"title": "4000_22","setNumber":0,"number":0,"time":0,"score":0,tag:{
							options: [],
					        values: [],
					        tags:[]
					     }},
						{"id":"mulselectquestionexam","index":1,"title": "4000_23","setNumber":0,"number":0,"time":0,"score":0,tag:{
							options: [],
					        values: [],
					        tags:[]
					     }},
						{"id":"judgequestionexam","index":2,"title": "4000_judgeQuetion","setNumber":0,"number":0,"time":0,"score":0,tag:{
							options: [],
					        values: [],
					        tags:[]
					     }},
						{"id":"fillquestionexam","index":3,"title": "4000_35","setNumber":0,"number":0,"time":0,"score":0,needover:true,tag:{
							options: [],
					        values: [],
					        tags:[]
					     }},
					/*	{"id":"meterialquestionexam","index":4,"title": ""+getLanguage("auto_2196")+"","setNumber":0,"number":0,"time":0,"score":0,tag:{
							options: [],
					        values: [],
					        tags:[]
					     }},*/
						{"id":"essayquestionexam","index":5,"title": "4000_35","setNumber":0,"number":0,"time":0,"score":0,tag:{
							options: [],
					        values: [],
					        tags:[]
					     }},
					],
			        dialogTagVisible: false,
			        tags:[],
			        currentItem:{},
			        isTemplate:false
				}
			},
			methods : {
				// 该方法没用到
				selectmark:function(e) {
					OpenselectWorkFlowDlg(function(data){
						
						paper.marker= data["name"]+ " "+getLanguage("auto_1219")+":" + data["wfVersion"];
						paper.markerid =data["id"];
						return;
						paper.marker= "";
						paper.markerid ="";
						
						$.each(data, function(i,v){
							if(paper.markerid == ""){
								paper.markerid = v["id"];
								paper.marker = v["name"];
							}else{
								paper.markerid += ","+v["id"];
								paper.marker += ","+ v["name"];
							}
						});
					});
				},
				checkNumber:function(e){
					console.log()
					PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/selectExaminationQuestionNumberJsonData",function(data){

						updateQuestionNumber(data);
						
					},{"id":parentId,"type":type,"difficult":paper.difficult,"ptype":this.type});
				},
			    formatTooltip:function(val) {
			        return ''+getLanguage('auto_2272')+' '+val+''+getLanguage('auto_2266')+'';
			      },
			    openTagDialog:function(e){

			    	  var vueData=this;
			    	  PostRequest("/mainFrame/trainWeb/queryTagData",function(data){
				    	  if(!IsNull(e.tag)&&!IsNull(e.tag.tags)){
				    		  
				    		  for(var i=0;i<data.tags.length;i++){
				    			  
				    			  var dTag=data.tags[i];
				    			  for(var j=0;j<e.tag.tags.length;j++){
					    			  
				    				  var eTag=e.tag.tags[j];
				    				  
				    				  if(eTag.id==dTag.id){
				    					if(eTag.value>dTag.number){
				    						
				    						dTag.value=dTag.number;
				    					}else{
					    					dTag.value=eTag.value;	 
				    					}
				    				  }
					    		  }
				    		  }
				    		  vueData.tags=data.tags;
							  vueData.currentItem=e;
							  $("#dialogTag").dialog("open")
				    		  return;
				    	  }
			    		  vueData.tags=data.tags;
			    		  vueData.currentItem=e;
			    		  $("#dialogTag").dialog("open")
							
						},{"id":parentId,"type":type,"qtype":e.id,"difficult":paper.difficult});//{"id":id,"type":type,"parentId":paper.difficult}
					  
			      },
			    reload:function(){
			    	//刷新列表，更新标签控件信息                   

			    	/* $(".el-tooltip__popper ").hide();//隐藏数目标签  */
			    	var tagCount=0;
			    	
			    	for(var i=0;i<this.tags.length;i++){
			    		
			    		tagCount+=this.tags[i].value;
			    	}
			    	if(tagCount>this.currentItem.number){
			    		alert(""+getLanguage("auto_2273")+"");
			    		return;
			    	}
			    	this.currentItem.tag.tags=this.tags;

			    	this.currentItem.setNumber=tagCount;	
			    	$("#dialogTag").dialog("close")
			    },
			    //行拖拽
				rowDrop:function(){

					var _this=this;
                    new Sortable(document.querySelector('tbody'), {
                        animation: 150,
                        ghostClass: 'blue-background-class',
                        onUpdate: function (event) {
                            // same properties as onEnd
                            _this.onUpdateEvent(event);
                        },
                    });
				},
				onUpdateEvent:function(e){

					var item=this.items[e.oldIndex];
					this.items.splice(e.oldIndex,1);
					this.items.splice(e.newIndex,0,item);
					
				},
				changeFunc:function(item, index){
					

					if(item.setNumber==0){
						item.tag={};
					}
				}
			    
			},
				
			created:function(){
				//实例生成后调用
			},
			watch:{
				items:{
					handler(newValue,oldValue){
						for(var i=0;i<newValue.length;i++){

							if(newValue[i]["setNumber"]>newValue[i]["number"]){
								
								newValue[i]["setNumber"]=newValue[i]["number"];
								break;
							}
						}
					},
					deep:true
				}
			},
			mounted:function(){
		
				initDlg();

			}
		});
	}
	function initDlg(){
		$("#dialogTag").dialog({          
                autoOpen: false,
                width:500,
                title: getLanguage('auto_2265'),
                modal: true,
                appendTo: "form",
                draggable: true,
                resizable: true,
               	height:500,
                buttons:
                [
                        {
                        	text:"<spring:message code='0000_ok'/>",
                            class: "btn btn-primary btn-minier",
                            click: function () {
                                paper.reload();
                            }
                        },
                        {
                        	text:"<spring:message code='0000_cancle'/>",
                            class: "btn btn-default btn-minier",
                            click: function () {
                                $(this).dialog("close"); 
                            }
                        }
                ],
                close: function () {

                }
			});
		}
	function initSetting(data){  //组件是可复用的实例，这里不用组件直接页面嵌套，只需要一个实例就行
		initPaper({});
		for (const key in data) {
			if (paper.hasOwnProperty.call(data, key)) {
				paper[key] = data[key];
			}
		}
	}
	function setType(data){
		paper.type=data;
	}
	function setProfile(e){
		paper.profile=e;
	}
	function setTemplate(e){
		paper.isTemplate=e;
	}
	function getData(){
		//返回对象
		return JSON.stringify(paper._data);
	}
	function updateQuestionNumber(data){
		//根据data更新题目数量
		var jsonItem=paper.items;
		for(var i=0;i<jsonItem.length;i++){
			jsonItem[i]["number"] = data[jsonItem[i]["id"]];
			if(jsonItem[i]["number"]==0&&paper.type=="0"){
				jsonItem[i]["setNumber"]=0;
			}
		}
		console.log(paper);
	}
	function reloadArray(){
	}
</script>
</html>
