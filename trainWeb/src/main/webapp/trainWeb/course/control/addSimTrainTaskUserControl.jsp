<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>

<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />   

<div id="TaskSimTrainDlg"  class="container-fluid"  style="display: none">
	<div id="tasksimtrain">
		<div id="paperSetting" class="form-horizontal"><!-- 表单水平布局，form-group代替row样式 -->
			<div class="form-group">
			<label class="control-label col-md-2"><spring:message code="auto_964"/>:<span style="color:red">*</span> </label> 
				<div class="col-md-10">
					<input class="form-control e-element required" id="TaskSimTrainDlg_name" class="TaskSimTrainDlg_name TaskSimTrainDlg_needCheck" type="text" v-model="data.title" ></input>
				</div>
			</div>
			<div v-if="false" class="form-group">
			
				<label class="control-label col-md-2"><spring:message code="auto_1170"/>:<span style="color:red">*</span>  </label> 
				<div class="col-md-10">
					<input class="form-control required" min="1" max="100000" type="number" v-model="data.allScore"/>
				</div>
			</div>
			<div class="form-group">
				<label class="control-label col-md-2"><spring:message code="auto_2042"/>:<span style="color:red">*</span>  </label> 
				<div class="col-md-10">
					<input type="number" min="0" max="100000" @keydown="handleInput" @change="timeChange"  style="width:140px" v-model="data.examinationTime" />
					<label><spring:message code="auto_1792"/></label>
				</div>
			</div>
			<div class="form-group">
				<label class="control-label col-md-2"><spring:message code="auto_2041"/>:<span style="color:red">*</span>  </label> 
				<select  class="col-md-8" name="selected" id="" v-model="data.paperId" @change="paperChange" style="margin-left:12px">
               		 <option :value="paper.id" v-for="paper in data.paperList" >{{paper.name}}</option>  
            	</select>
			</div>

			<div class="form-group">
				<label class="control-label col-md-2"><spring:message code="auto_2065"/>%: <span style="color:red">*</span> </label> 
				<div class="col-md-10">
					<input v-model="data.passRate"  @keydown="handleInput" @change="passChange" type="number" min="0" max="100"  class="form-control required" />
				</div>
			</div>
			<div class="form-group">
				<label class="control-label col-md-2"><spring:message code="auto_2052"/>: </label> 
				<div class="col-md-10">
					<input class="form-control" type="text" v-model="data.profile"/>
				</div>
			</div>
			<div class="form-group">
				<label class="control-label col-md-2"><spring:message code="auto_2047"/>:<span style="color:red">*</span> </label> 
				<div class="col-md-10" style="padding: 5px">
					<input type="checkbox" id="checkbox" v-model="data.mustDone"/>
				</div>
			</div>

			<div class="form-group">
				<label class="control-label col-md-2"><spring:message code="z_0257"/>: </label> 
				<select  class="col-md-8" name="selected"  v-model="data.trainRequirements" style="margin-left:12px">
						<option value="1"><spring:message code="z_0258"/> </option>  
						<option value="2"><spring:message code="z_0259"/> </option>  
						<option value="3"><spring:message code="z_0260"/> </option> 
						<option value="4"><spring:message code="z_0261"/> </option>  
            	</select>
			</div>
		</div>	
	</div>
</div>

<script type="text/javascript" language="javascript">
	
	var isCache=false;
	var simTrainVue;
	var eCallback;
	function OpenTaskSimTrainDlgInner(callbackFunc,param){
		debugger;
		eCallback=callbackFunc;
	/* 		//每次调用重新读取试卷
		PostRequest("/mainFrame/trainWeb/Course/selectPapers", function(data){
			var tilist=data["child"];
			//遍历数据，append到select标签中
			for(var i=0; i<tilist.length;i++)
			{
				var ti=tilist[i];
				var json={"id":ti.id,"name":ti.name };
				param.paperList.push(json);
			}
			
		},param); */
		if(!isCache){
			isCache=true;
			simTrainVue=new Vue({el:"#tasksimtrain",
				methods:{
					
		    		paperChange:function(e){
		    			debugger;
		    			this.data.paperName="";
		    		},
					handleInput:function(e) {
						  
						  let a = e.key.replace('.','');
		
					      if (!a) {
					        e.preventDefault();
					      }
		
					 },
					 timeChange:function(e){
						 debugger;
						 if(e.target.value==""||e.target.value=="0"){
							 
							 this.data.examinationTime=1;
						 }
					 },
					 passChange:function(e){
						 debugger;
						 if(e.target.value==""||e.target.value=="0"){
							 
							 this.data.passRate=1;
						 }
					 },
				},
				data:function(e){
					
					return{
						
						data:param,
						
					}
			
				},
				watch: {
				  
				      },
			    mounted: function () {

						},
			 });
			$("#TaskSimTrainDlg").dialog(
					{
						autoOpen : true,
						width : 700,
						title : ""+getLanguage("simtraintask")+"",
						modal : true,//是否有确认按钮
						buttons : [
	
							{
								text :""+getLanguage("0000_ok")+"",
								"class" : "btn btn-primary btn-minier",
								click : function() {
									debugger;
									if(simTrainVue.data.title == "")
									{
										OpenMsgDlg(""+getLanguage("auto_2034")+"");
										return;
									}
									if(IsNull(simTrainVue.data.paperId))
									{
										OpenMsgDlg(""+getLanguage("auto_2060")+"");
										return;
									}
									simTrainVue.examType="simTrain";
									simTrainCallback(simTrainVue.data);
									$(this).dialog("close");
								}
							},
							{
								text : ""+getLanguage("0000_cancle")+"",
								"class" : "btn btn-default btn-minier",
								click : function() {
									$(this).dialog("close");
								}
							}
	
					],
					close : function() {
							
					}
					});
		}else{
			simTrainVue.data=param;
		}
		$("#TaskSimTrainDlg").dialog("open");
	
	}
	function simTrainCallback(data){
		
		eCallback(data);
	}
</script>
