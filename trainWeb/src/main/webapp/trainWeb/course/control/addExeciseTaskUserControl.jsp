<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>

<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />   
<style>
	.ui-dialog{
		z-index: 1051 !important
	}
</style>
<div id="TaskExeciseDlg"  class="container-fluid"  style="display: none">
	<div id="taskexecise">
		<div id="paperSetting" class="form-horizontal"><!-- 表单水平布局，form-group代替row样式 -->
			<div class="form-group">
				<label class="control-label col-md-2"><spring:message code="auto_964"/>:<span style="color:red">*</span> </label> 
				<div class="col-md-10">
					<input class="form-control e-element required" id="TaskExeciseDlg_name" class="TaskExeciseDlg_name TaskExeciseDlg_needCheck" type="text" v-model="data.title" ></input>
				</div>
			</div>
			<div class="form-group">
				<label class="control-label col-md-2"><spring:message code="auto_2041"/>:<span style="color:red">*</span>  </label> 
				<select  class="col-md-8" name="selected" id="" v-model="data.paperId" @change="" style="margin-left:12px">
               		 <option :value="paper.id" v-for="paper in data.paperList" >{{paper.name}}</option>  
            	</select>
			</div>
			<div class="form-group">
				<label class="control-label col-md-2">	<spring:message code="auto_2315"/>:  </label> 
		 
				<select class="col-md-8"  v-model="data.state" style="margin-left:12px" >
					<option value=0 selected><spring:message code="auto_2316"/></option>
					<option value=1><spring:message code="auto_2317"/></option>
				</select>
				
			</div>
			
			<div class="form-group">
				<label class="control-label col-md-2">
					<spring:message code="z_0240" />:
				</label>
			
				<select class="col-md-8" v-model="data.needsign" style="margin-left:12px">
					<option value="0" >	<spring:message code="auto_677" />	</option>
					<option value="1">	<spring:message code="auto_676" /> </option>
				</select>
			
			</div>

			<div class="form-group">
				<label class="control-label col-md-2">
					<spring:message code="z_0257" />:
				</label>
			
				<select class="col-md-8" v-model="data.trainRequirements" style="margin-left:12px">
					<option value="1" >	<spring:message code="z_0258" /></option>
					<option value="2">	<spring:message code="z_0259" /> </option>
					<option value="3" >	<spring:message code="z_0260" /></option>
					<option value="4">	<spring:message code="z_0261" /> </option>
				</select>
			
			</div>
			
			<div class="form-group">
				<label class="control-label col-md-2"><spring:message code="auto_2052"/>: </label> 
				<div class="col-md-10">
					<input class="form-control" type="text" v-model="data.profile"/>
				</div>
			</div>
			<div v-if="false" class="form-group">
				<label class="control-label col-md-2"><spring:message code="auto_2047"/>:<span style="color:red">*</span> </label> 
				<div class="col-md-10" style="padding: 5px">
					<input type="checkbox" id="checkbox" v-model="data.mustDone"/>
				</div>
			</div>
		</div>	
	</div>
</div>

<script type="text/javascript" language="javascript">
	
	var isCache=false;
	var execiseVue;
	var eCallback;
	var exeDlg;
	function OpenTaskExeciseDlgInner(callbackFunc,param){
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
			execiseVue=new Vue({el:"#taskexecise",
				methods:{
					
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
			 exeDlg=$("#TaskExeciseDlg").dialog(
					{
						autoOpen : true,
						width : 700,
						title : ""+getLanguage("execisetask")+"",
						modal : true,//是否有确认按钮
						buttons : [
	
							{
								text :""+getLanguage("0000_ok")+"",
								"class" : "btn btn-primary btn-minier",
								click : function() {
									debugger;
									if(execiseVue.data.title == "")
									{
										OpenMsgDlg(""+getLanguage("auto_2034")+"");
										return;
									}
									if(IsNull(execiseVue.data.paperId))
									{
										OpenMsgDlg(""+getLanguage("auto_2060")+"");
										return;
									}
									execiseVue.examType="execise";
									execiseCallback(execiseVue.data);
									exeDlg.dialog("close");
								}
							},
							{
								text : ""+getLanguage("0000_cancle")+"",
								"class" : "btn btn-default btn-minier",
								click : function() {
									exeDlg.dialog("close");
								}
							}
	
					],
					close : function() {
							
					}
					});
		}else{
			execiseVue.data=param;
		}
		exeDlg.dialog("open");

	}
	function execiseCallback(data){
		
		eCallback(data);
	}
		
</script>
