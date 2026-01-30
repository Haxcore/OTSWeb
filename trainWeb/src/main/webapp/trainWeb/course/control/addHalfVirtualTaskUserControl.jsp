<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>

<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />   
<script type="text/javascript" src="/mainFrame/commonResource/js/element-ui/locale/en.js"></script>

<div id="TaskVirtualDlg"  class="container-fluid"  style="display: none">
	<div id="taskvirtual">
		<div  class="form-horizontal"><!-- 表单水平布局，form-group代替row样式 -->
			<div class="form-group">
			<label class="control-label col-md-2"><spring:message code="auto_964"/>:<span style="color:red">*</span> </label> 
				<div class="col-md-10">
					<input class="form-control e-element required" id="TaskVirtualDlg_name" class="TaskVirtualDlg_name TaskVirtualDlg_needCheck" type="text" v-model="data.name" ></input>
				</div>
			</div>
			<div class="form-group" style="display:none">
			
				<label class="control-label col-md-2"><spring:message code="auto_960"/>:<span style="color:red">*</span>  </label> 
				<div class="col-md-10">
					<input class="form-control required"  v-model="data.url"/>
				</div>
			</div>
			<div class="form-group">
				<label class="control-label col-md-2"><spring:message code="auto_2052"/>: </label> 
				<div class="col-md-10">
					<input class="form-control" type="text" v-model="data.profile"/>
				</div>
			</div>
			<div class="form-group">
				<label class="control-label col-md-2"><spring:message code="auto_2047"/>:</label> 
				<div class="col-md-10" style="padding: 5px">
					<input type="checkbox" id="checkbox" v-model="data.mustDone"></input>
				</div>
			</div>

			<div class="form-group" >
				<label class="control-label col-md-2"><spring:message code="z_0257"/>: </label> 
				<div class="col-md-10">
					 <select v-model="data.trainRequirements">
						 <option value="1">  <spring:message code="z_0258"/> </option>
						 <option value="2">  <spring:message code="z_0259"/> </option>
						 <option value="3">  <spring:message code="z_0260"/> </option>
						 <option value="4">  <spring:message code="z_0261"/> </option>
					</select>
				</div>
			</div>

			<div class="form-group" style="display:none">
				<label class="control-label col-md-2"><spring:message code="auto_2053"/>: </label> 
				<div class="col-md-10">
					 <select v-model="data.finishType">
						 <option value="1"> 
								 <spring:message code="auto_1731"/>
						 </option>
						 <option value="2"> 
								 <spring:message code="auto_1732"/>
						 </option>
					</select>
				</div>
			</div>
			<div class="form-group" v-if="data.finishType=='2'">
				<div class="col-md-12">
					<p>
						<el-date-picker value-format="yyyy-MM-DD HH:mm" type="datetime" v-model="data.startTime" type="date" placeholder="<spring:message code='0000_required'/> <spring:message code='0000_starttime'/>" :picker-options="pickerOptions0"></el-date-picker>
						<el-date-picker value-format="yyyy-MM-DD HH:mm" type="datetime" v-model="data.endTime" type="date" placeholder="<spring:message code='0000_required'/>  <spring:message code='auto_1989'/>" :picker-options="pickerOptions1"></el-date-picker>
				 	</p>
				</div>
			</div>
		</div>	
	</div>
</div>

<script type="text/javascript" language="javascript">
var langStr = getLangCode();
if(langStr === "EN"){
	ELEMENT.locale(ELEMENT.lang.en);
}
	var taskVitualDlg;
	var firstTagVitual=false;
	function openVirtualTaskDlgFunc(callback, param){
		
		if(IsNull(param)||IsNull(param["update"])){
			param={"mustDone":true,"id":"","name":"","url":"","profile":"","startTime":"","endTime":"","finishType":"1","trainRequirements":""};
		}
		if(!firstTagVitual){
			firstTagVitual=true;
			taskVitualDlg=new Vue({el:"#taskvirtual",
									methods:{
										
									},
									data:function(e){
										return{
											data:param,
											pickerOptions0: {        
												disabledDate: time => {
		
												          if (this.data.endTime != "" && this.data.endTime) {
												            let timeStr = new Date(this.data.endTime.toString().replace(/-/g, "/"));
												            return time.getTime() > timeStr;
												          } else {
												            return "";
												          }
												        }
												      },//picker0
											pickerOptions1: {
											        disabledDate: time => {
		
											          if (this.data.startTime != "" && this.data.startTime) {
											            let timeStr = new Date(this.data.startTime.toString().replace(/-/g, "/"));
											            return time.getTime() < timeStr;
											          } else if (this.data.startTime == "") {
											            return time.getTime() < Date.now() - 8.64e7; //如果没有后面的-8.64e7就是不可以选择今天
											          } else {
											            return "";
											          }
											        }
											     }//picker1
										}
						
									},
									watch: {
									  
									      },
								    mounted: function () {
										
											}
								 });
			
			$("#TaskVirtualDlg").dialog(
					{
						autoOpen : false,
						width : 700,
						title : ""+getLanguage("virtualtask")+"",
						modal : true,//是否有确认按钮
						appendTo : "form",
						buttons : [
	
							{
								text :""+getLanguage("0000_ok")+"",
								"class" : "btn btn-primary btn-minier",
								click : function() {
									debugger;
									if(taskVitualDlg.data.name == "")
									{
									OpenMsgDlg(""+getLanguage("auto_2034")+"");
									return;
									}
									
									/* if(taskVitualDlg.data.url == "")
									{
									OpenMsgDlg(""+getLanguage("auto_2061")+"");
									return;
									} */
									if(taskVitualDlg.data.finishType == "2")
										{
										if(taskVitualDlg.data.startTime == "")
											{
											OpenMsgDlg(""+getLanguage("auto_2035")+"");
											return;
											}
										if(taskVitualDlg.data.endTime == "")
										{
										OpenMsgDlg(""+getLanguage("auto_2036")+"");
										return;
										}
										
										if( taskVitualDlg.data.startTime > taskDlg.data.endTime)
											{
											OpenMsgDlg(""+getLanguage("auto_2059")+"");
											return;
											}
										}
									callback(JSON.stringify(taskVitualDlg.data));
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
			taskVitualDlg.data=param;
		}
		$("#TaskVirtualDlg").dialog("open");
	}
</script>
