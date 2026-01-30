<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<style>
	.el-input__prefix{
		top: -5px !important;
	}
</style>
<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />   
<script type="text/javascript" src="/mainFrame/commonResource/js/element-ui/locale/en.js"></script>

<div id="TaskOfflineDlg"  class="container-fluid"  style="display: none">
	<div id="taskoffline">
		<div id="paperSetting" class="form-horizontal"><!-- 表单水平布局，form-group代替row样式 -->
			<div class="form-group">
			<label class="control-label col-md-2"><spring:message code="auto_964"/>:<span style="color:red">*</span> </label> 
				<div class="col-md-10">
					<input class="form-control e-element required" id="TaskOfflineDlg_name" class="TaskOfflineDlg_name TaskOfflineDlg_needCheck" type="text" v-model="data.name" ></input>
				</div>
			</div>
			<div class="form-group">
				<label class="control-label col-md-2"><spring:message code="z_0059"/>:<span style="color:red">*</span> </label> 
				<div class="col-md-10">
					 <select v-model="data.rank">
						 <option value="0"> 
								 <spring:message code="z_0060"/>
						 </option>
						  <option value="1"> 
								 <spring:message code="z_0063"/>
						 </option>
						 <option value="2"> 
								 <spring:message code="z_0061"/>
						 </option>
					</select>
				</div>
			</div>
			<div class="form-group"  v-if="data.rank=='0'">
			
				<label class="control-label col-md-2"><spring:message code="auto_1170"/>:<span style="color:red">*</span>  </label> 
				<div class="col-md-10">
					<input class="form-control required" min="1" max="100000" type="number" v-model="data.allScore" @keydown="checkIntegerInput($event)"/>
				</div>
			</div>
			<div class="form-group" v-if="data.rank=='0'">
				<label class="control-label col-md-2"><spring:message code="auto_2046"/>%: <span style="color:red">*</span> </label> 
				<div class="col-md-10">
					<input v-model="data.passRate" type="number" min="1" max="100"  class="form-control required"  @keydown="checkIntegerInput($event)"/>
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
				<div class="col-md-10">
					<input type="checkbox" id="checkbox" v-model="data.mustDone">
				</div>
			</div>
			<div class="form-group">
				<label class="control-label col-md-2"><spring:message code="z_0062"/>: </label> 
				<div class="col-md-10">
					<input class="form-control" min="0" type="number" v-model="data.studyTime"  @keydown="checkIntegerInput($event)"/>
				</div>
			</div>
			<div class="form-group">
				<label class="control-label col-md-2"><spring:message code="z_0265" />:</label> 
				<div class="col-md-10">
					 <select v-model="data.markMode">
						 <option value="1"> 
							<spring:message code="z_0266" />
						 </option>
						 <option value="2"> 
							<spring:message code="z_0267" />
						 </option>
						 <option value="3"> 
							<spring:message code='x_0318' />
						 </option>
					</select>
				</div>
			</div>
			<div class="form-group">
				<label class="control-label col-md-2"><spring:message code="z_0264" />:</label> 
				<div class="col-md-10">
					<input type="text" v-model="data.refTask.name" v-on:click="selRefTask" readonly/>
					<!-- vue中使用button标签会导致页面刷新 原生button默认type为submit导致提交刷新界面-->
					<input type="button" v-on:click="clearRef" value="<spring:message code='0000_clear'/>" class="btn btn-primary btn-sm"/>
				</div>
			</div>
			<div class="form-group">
				<label class="control-label col-md-2"><spring:message code="z_0262" />: <span style="color:red">*</span> </label> 
				<div class="col-md-10">
					<input :disabled="data.refTask.name&&data.refTask.name!==''?true:false" v-model="data.weight" type="number" min="0" max="100"  class="form-control required" @keydown="checkIntegerInput($event)"/>
				</div>
			</div>
			<!-- <div class="form-group">
				<label class="control-label col-md-2"><spring:message code="z_0263" />:<span style="color:red">*</span> </label> 
				<div class="col-md-10">
					<input v-model="data.tTime" type="number" min="0" class="form-control required" />
				</div>
			</div> -->
			<!-- <div class="form-group">
				<label class="control-label col-md-2"><spring:message code="auto_2046"/>%: <span style="color:red">*</span> </label> 
				<div class="col-md-10">
					<input v-model="data.power" type="number" min="1" max="100"  class="form-control required" />
				</div>
			</div> -->

			<div class="form-group">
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

			<div class="form-group">
				<label class="control-label col-md-2"><spring:message code="auto_2053"/>: </label> 
				<div class="col-md-10">
					 <select v-model="data.finishtype">
						 <option value="1"> 
								 <spring:message code="auto_1731"/>
						 </option>
						 <option value="2"> 
								 <spring:message code="auto_1732"/>
						 </option>
					</select>
				</div>
			</div>
			<div class="form-group" v-if="data.finishtype=='2'">
				<div class="col-md-2"></div>	
				<div class="col-md-10">
					<p>
						<el-date-picker value-format="yyyy-MM-dd HH:mm" type="datetime" v-model="data.startTime" type="date" placeholder="<spring:message code='0000_required'/> <spring:message code='0000_starttime'/>" :picker-options="pickerOptions0"></el-date-picker>
						<el-date-picker value-format="yyyy-MM-dd HH:mm" type="datetime" v-model="data.endTime" type="date" placeholder="<spring:message code='0000_required'/>  <spring:message code='auto_1989'/>" :picker-options="pickerOptions1"></el-date-picker>
				 	</p>
				</div>
			</div>

			<div class="form-group">
				<label class="control-label col-md-2"><spring:message code="z_0240"/>: </label> 
				<div class="col-md-10">
					 <select v-model="data.needsign">
						 <option value="0"> 
								 <spring:message code="auto_677"/>
						 </option>
						  <option value="1"> 
								 <spring:message code="auto_676"/>
						 </option>
					</select>
				</div>
			</div>

			<el-collapse v-model="activeName" activeName> 
				<el-collapse-item title="<spring:message code='auto_2772'/>" name="1"> 
				  		<div class="form-group" v-for='(teacher, i) in data.teachers'>
							<label class="control-label col-md-2">{{teacher.name}}: </label> 
							<div class="col-md-10">
								<input class="col-md-2" type="number" v-model="teacher.classTime" @keydown="checkIntegerInput($event)"/>
								<div class="control-label col-md-2"><spring:message code="auto_2695"/></div>
								<el-date-picker v-model="teacher.teacherTime" type="date" placeholder="<spring:message code='auto_2773'/>"></el-date-picker>
							</div>
						</div>
				 </el-collapse-item> 
			 </el-collapse> 
		</div>	
	</div>
</div>
<!-- 引入任务选择窗口 -->
<%@ include file="./selCourseTasks.jsp"%>
<script type="text/javascript" language="javascript">
var langStr = getLangCode();
if(langStr === "EN"){
	ELEMENT.locale(ELEMENT.lang.en);
}
	var vueData;
	var taskDlg;
	var firstTag=false;
	var offline_Callback=null;
	var offlineDlg=null;
	function openTaskDlgFunc(callback, param){
		
		/* if(IsNull(param)||IsNull(param["update"])){
			param={"mustDone":true,"id":"","name":"","allScore":"","passRate":"","profile":"","startTime":"","endTime":"","finishtype":"1"};
		} */
		offline_Callback=callback;
		if(!firstTag){
			firstTag=true;

			taskDlg=new Vue({
				el:"#taskoffline",
				data:function(e){
					return{
						data:param,
						activeName:"1",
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
				methods:{
					selRefTask:function(){
					
						const cid = taskDlg.data.courseId || taskDlg.data.courseid || taskDlg.data.course;
						openSelecteCourseTask(function(data){
							if(data){
								taskDlg.data.refTask={...taskDlg.data.refTask,...data};
							}
						},{id:cid,isMul:0});
					},
					clearRef:function(){
						taskDlg.data.refTask.name="";
						taskDlg.data.refTask.id="";
					},
					checkIntegerInput(e){;
						let a = e.key.replace(/[+\-^e]/g, ''); //限制输入+-符号和小数点
						if (!a || e.shiftKey ) { e.preventDefault(); }
					},
				},
				watch: {
					'data.refTask.id'(val){
						if(val){
							this.data.weight=0;
						}
					}
				},
				mounted: function () {
					
				}
			});
			
			offlineDlg=$("#TaskOfflineDlg").dialog(
					{
						autoOpen : false,
						width : 700,
						resizable:false,
						minHeight : 500,
						maxHeight: getClientHeight() -200,
						overflow:'auto',
						title : ""+getLanguage("offlinetask")+"",
						modal : true,//是否有确认按钮
						appendTo: 'form',
						buttons : [
	
							{
								text :""+getLanguage("0000_ok")+"",
								"class" : "btn btn-primary btn-minier",
								click : function() {
									
									if(taskDlg.data.rank != '0' && IsNull(taskDlg.data.rank)){
										OpenMsgDlg(getLanguage("z_0059")+""+getLanguage("auto_2767"));
										return;
									}
									
								    var regnum="^\\d+(\\.\\d+)?$";
									if(taskDlg.data.name == "")
									{
									OpenMsgDlg(""+getLanguage("auto_2034")+"");
									return;
									}
									if(taskDlg.data.rank=='0'){
									if(taskDlg.data.allScore == ""){
										OpenMsgDlg(""+getLanguage("auto_2062")+"");
										return;
									}else if(parseFloat(taskDlg.data.allScore) >100000 || parseFloat(taskDlg.data.passRate)<1){
										OpenMsgDlg(""+getLanguage('y_0182'));
										return;
									}	

									if(taskDlg.data.weight  && taskDlg.data.weight >100){
										OpenMsgDlg(""+getLanguage('y_0181'));
										return;
									}

									if(taskDlg.data.passRate == "")
									{
										OpenMsgDlg(""+getLanguage("z_0064")+"");
										return;
									}else if(parseFloat(taskDlg.data.passRate)>100 || parseFloat(taskDlg.data.passRate)<=0){
										
										OpenMsgDlg(getLanguage("z_0065"));
										return;
									}
									}
									if(taskDlg.data.finishtype == "2")
										{
										if(IsNull(taskDlg.data.startTime))
											{
											OpenMsgDlg(""+getLanguage("auto_2035")+"");
											return;
											}
										if(IsNull(taskDlg.data.endTime))
										{
											OpenMsgDlg(""+getLanguage("auto_2036")+"");
											return;
										}
										
										if( taskDlg.data.startTime > taskDlg.data.endTime)
											{
												OpenMsgDlg(""+getLanguage("auto_2059")+"");
												return;
											}
										
										}
									
									Date.prototype.format = function(fmt) {
										  var o = {
										    "M+" : this.getMonth()+1,                 //月份
										    "d+" : this.getDate(),                    //日
										    "h+" : this.getHours(),                   //小时
										    "m+" : this.getMinutes(),                 //分
										    "s+" : this.getSeconds(),                 //秒
										    "q+" : Math.floor((this.getMonth()+3)/3), //季度
										    "S"  : this.getMilliseconds()             //毫秒
										  };
										  if(/(y+)/.test(fmt)) {
										    fmt=fmt.replace(RegExp.$1, (this.getFullYear()+"").substr(4 - RegExp.$1.length));
										  }
										  for(var k in o) {
										    if(new RegExp("("+ k +")").test(fmt)){
										      fmt = fmt.replace(RegExp.$1, (RegExp.$1.length==1) ? (o[k]) : (("00"+ o[k]).substr((""+ o[k]).length)));
										    }
										  }
										  return fmt;
										}
										/*
										 * 重写时间的toJSON方法，因为在调用JSON.stringify的时候，时间转换就调用的toJSON，这样会导致少8个小时，所以重写它的toJSON方法
										 */
										Date.prototype.toJSON = function () {
										  return this.format("yyyy-MM-dd hh:mm:ss"); // util.formatDate是自定义的个时间格式化函数
										}
									
									offline_Callback(JSON.stringify(taskDlg.data));
									offlineDlg.dialog("close");
								}
							},
							{
								text : ""+getLanguage("0000_cancle")+"",
								"class" : "btn btn-default btn-minier",
								click : function() {
									offlineDlg.dialog("close");
								}
							}
	
					],
					close : function() {
						offlineDlg.dialog("close");
							
					}
					});
		}else{
			taskDlg.data=param;
		}
		offlineDlg.dialog("open");
	}
</script>
