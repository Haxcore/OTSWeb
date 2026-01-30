<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title></title>
  <style>
        [v-cloak] {/* vue自动忽略自定义属性选择器 */
            display: none;
        }
    </style>
    <link rel="stylesheet" href="../css/eui.css" />
    <link rel="stylesheet" href="../css/train_mini.css" />
</head>
<body style="background: #ffffff;" >
	<div  id="general">
		<section class="panel-group-exam">
			<div v-if="iclass"  class="el-col el-col-24 el-col-sm-12 el-col-lg-6">
				 
				<span v-if="itype == 'forInduction'" class="">
					<div  class="card-panel-exam">
						<div class="card-panel-text-exam" align="memberManage"><spring:message code="auto_2197"/></div>
						 <div v-cloak class="card-panel-num-exam" align="memberManage">
						  {{data.studentNumber}}
						</div>
					</div>
				</span>
				<a  v-else class="">
					<div v-on:click='tabShow' align="memberManage"   class="card-panel-exam">
						<div class="card-panel-text-exam" align="memberManage"><spring:message code="auto_2197"/></div>
						 <div v-cloak class="card-panel-num-exam" align="memberManage">
						  {{data.studentNumber}}
						</div>
					</div>
				</a>
				
			</div>
			<div  class="el-col el-col-24 el-col-sm-12 el-col-lg-6">
					<a class="">
					<div align="questionManage"  v-on:click='tabShow'  class="card-panel-exam">
						<div align="questionManage" class="card-panel-text-exam"><spring:message code="auto_2185"/></div>
							 <div v-cloak class="card-panel-num-exam" align="questionManage"> 
							  {{data.questionNumber}}
							</div>
					</div>
				</a>
			</div>
			<div  class="el-col el-col-24 el-col-sm-12 el-col-lg-6">
				<a   class="">
					<div align="reportManage" v-on:click='tabShow'  class="card-panel-exam">
							<div class="card-panel-text-exam"  align="reportManage"><spring:message code="auto_2198"/></div>
							 <div v-cloak class="card-panel-num-exam"  align="reportManage">
							  {{data.unMarked}}
							</div>
					</div>
				</a>
			</div>
			<div  class="el-col el-col-24 el-col-sm-12 el-col-lg-6">
				<a class="">
					<div  align="paperManage" v-on:click='tabShow' class="card-panel-exam">
							<div class="card-panel-text-exam" align="paperManage"><spring:message code="auto_2275"/></div>
							 <div v-cloak class="card-panel-num-exam" align="paperManage">
							  {{data.unMake?'<spring:message code="auto_2276"/>':'<spring:message code="auto_2277"/>'}}
							</div>
					</div>
				</a>
			</div>
		</section>
	
		<div class="row" style="margin-left:5px;margin-right:5px">
			<ul class="nav nav-tabs" id="myTab">
				<li class="active tabitem"   rootid="1" ><a class="tabitem"  data-toggle="tab" href="#question"><spring:message code="auto_2278"/></a></li>
				<li class="dropdown tabitem" rootid="2"><a class="tabitem" data-toggle="tab" href="#student"><spring:message code="auto_2279"/></a></li>
			</ul>
			<div class="tab-content">
				<div id="question" class="tab-pane fade in active">
					<div>
						<table id="questionStatistic-table"></table>
						<div id="questionStatistic-pager"></div>
					</div>
				</div>
				<div id="student" class="tab-pane fade ">
					<div>
						<div id="filterStudent" class="row-fluid" style="height: 30px;">
								<div class="col-md-2">
									<div class="row-fluid ">
										<label class="col-md-3 control-label no-padding-right" style="height:100%;line-height: 30px;">
											<spring:message code="4000_42"/>: 
										</label>
										<div class="col-md-8" style="margin-bottom:5px">
											<input type="text" v-model="filter.name" class="col-md-12 filter_cell" />
										</div>
									</div>
								</div>
								<div class="col-md-2">
									<div class="row-fluid">
										<label class="col-md-3 control-label no-padding-right" style="height:100%;line-height: 30px;"> 
											<spring:message code="0000_root"/>: 
										</label>
										<div class="col-md-8">
											<select v-model="filter.type" style="margin-bottom:5px">
												<option value="-1"><spring:message code="4000_08" /></option>
												<option value="emp"><spring:message code="auto_1763"/></option>
												<option value="dep"><spring:message code="2001_10"/></option>
											</select>
										</div>
									</div>
								</div>
								<div class="col-md-2">
									<div class="row-fluid">
										<label class="col-md-4 control-label no-padding-right" style="height:100%;line-height: 30px;"> 
											<spring:message code='y_0016'/>: 
										</label>
										<div class="col-md-8">
											<select v-model="filter.state" style="margin-bottom:5px">
												<option value="-1"><spring:message code="4000_08" /></option>
												<option value="0"><spring:message code='z_0056'/></option>
												<option value="1"><spring:message code='4000_39'/></option>
											</select>
										</div>
									</div>
								</div>
								<div class="col-md-4">
									<div class="row-fluid">
										<label class="col-md-4 control-label no-padding-right" style="height:100%;line-height: 30px;"> 
											<spring:message code='y_0025'/>: <span>{{data.undo}}</span>
										</label>
									</div>
								</div>
								<div class="col-md-2">
									<div class="btn-group pull-left">
										<button class="btn btn-primary btn-sm"  type='button' @click="queryfunc">
											<spring:message code="0000_query" />
										</button>
										<button class="btn btn-default btn-sm" type='button'  @click="clearfunc">
											<spring:message code="0000_clear" />
										</button>
										<button class="btn btn-primary btn-sm" type='button'  @click="exportfunc">
											<spring:message code='auto_1532'/>
										</button>
									</div>
								</div>
						</div>
						<table id="studentStatistic-table"></table>
						<div id="studentStatistic-pager"></div>
					</div>
				</div>
			</div>
		</div>    
	</div>
</body>
<script type="text/javascript">

	g_docReady=(function(){

		$('a[data-toggle="tab"]').on("shown.bs.tab",function(e){
			var target=$(this).attr("href");
			parent.resizeExaminationGeneralSituationframe();
		});
		var parentId = GetRequest()["id"];
		var data={};
		var examGeneral=new Vue({
				el:"#general",
				data:function() {
					return{
						data:data,
						filter:{
							name:'',
							type:'-1',
							state:-1,	
						},
						querycolumn : JSON.stringify([ 'id','name','depart','time','score','state','examTime',"oper"]),
						iclass:false,
						itype:"",
						r_rows: 30,
						r_sortname:"name", 
						r_sortorder:"asc"
					}
					
				},
				methods:{
					tabShow:function(e)//提交 
					{
						var name=e.target.align;
						if(name=='memberManage'){
							
							parent.$('#myTab a[href="#StudentManagement"]',parent.document).tab("show");
						}else if(name=='questionManage'){
							
							parent.$('#myTab a[href="#QuestionManagement"]',parent.document).tab("show");
							
						}else if(name=='reportManage'){
							
							parent.$('#myTab a[href="#ExaminationMarking"]',parent.document).tab("show");
						}
						else if(name=='paperManage'){
							
							parent.$('#myTab a[href="#ExaminationMake"]',parent.document).tab("show");
						}

					},
					exportfunc:function(){
						top.OpenExportDlg(function(param){
							var filter = {
								id: GetRequest()["id"],
								param:JSON.stringify(examGeneral.filter),
								querycolumn : examGeneral.querycolumn,
								idcolumn : "id",
							};
							filter["sord"] = examGeneral.r_sortorder;
							filter["sidx"] = examGeneral.r_sortname;
							if (param["type"] != "all") { 
								filter["start"] =  param["start"] ;
								filter["rows"] =  parseInt(examGeneral.r_rows);
								filter["end"] =  param["end"] ;	
							}else{
								filter["page"] =  1;
								filter["rows"] =  1000000;  
							}
							turnpage('/mainFrame/trainWeb/exportStudentStatistic', filter);
						});
					},
					queryfunc:function(){
						this.reloadfunc();
					},
					clearfunc:function(){
						Object.assign(examGeneral.filter,examGeneral.$options.data().filter);
					},
					reloadfunc:function (){
						$("#studentStatistic-table").jqGrid('appendPostData',
						{
							'id': GetRequest()["id"],
							param:JSON.stringify(examGeneral.filter)
						});
						$("#studentStatistic-table").jqGrid('setGridParam', {
							datatype : 'json'
						}).trigger('reloadGrid');
					}
				},/* method */
				mounted:function(e){

					var isClassTask = GetRequest()["iclass"];
					this.iclass=IsNull(isClassTask);
					this.itype= GetRequest()["type"];
				}
		})
		//初始化加载数据
		PostRequest("getExamGeneral",function(data){

			examGeneral.data=data;
			examGeneral.reloadfunc();

		},{"id":parentId})

		
		$("#studentStatistic-table").jqGrid({ //学生统计表格
			url : "getStudentStatistic",
			datatype : 'local',/* local不加载数据 xml/json加载数据 */
			mtype : 'post',
			width : parent.getContentWidth()-100,
			height:parent.getContentHeight()/1.7,
			postData : {
				"querycolumn" : JSON.stringify([ 'id','name','depart','time','score','state','examTime',"oper"]),
				"idcolumn" : "id",
				"id" : parentId
			},
			colNames : [ 'ID',""+getLanguage("auto_2280")+"",''+getLanguage('2001_10')+'',''+getLanguage('4000_27')+'',''+getLanguage('2001_38')+'',""+getLanguage("4000_28")+"",''+getLanguage('auto_2281')+'',''+getLanguage('auto_655')+''],
			colModel : [
					{
						name : 'id',
						index : "id",
						hidden : true,
						sortType : "int",
						width : 0
					},{
						name:'name'
					},{
						name:'depart'
					},{
						name:'time',hidden : true
					},{
						name:'score'
					},{
						name:'state',sortable:false,
						formatter : function(cellvalue,options, rowObject) {
							
							if(cellvalue=='0'){
								return ""+getLanguage("4000_39")+""
							}else if(cellvalue=="1"){
								return ""+getLanguage("4000_38")+""
							}else if(cellvalue=="-1"){
								return ""+getLanguage("auto_1765")+""
							}
							return "--";
						}
					},{
						name:"examTime"
					},{
						name:"oper",
						formatter : function(cellvalue,options, rowObject) {
							var paramObject={};
							for(var i=0;i<rowObject.length;i++){
								paramObject[i]=rowObject[i];
							}
							var paramObject=JSON.stringify(paramObject).replace(/"/g, '&quot;');
							return	"<div type='button'  class='btn btn-primary btn-sm' onclick=\"openDetailFunc('"+paramObject+"')\" >"+getLanguage("auto_655")+"</div>";
							
							}
					}],
			viewrecords : true,
			 
			pager : $("#studentStatistic-pager"),
			rowNum : 30,
			rowList : [ 30, 50, 100 ] ,
			loadComplete : function() {
					var table = this;
					setTimeout(function(){	 
						updatePagerIcons(table); 
					}, 0); 
					examGeneral.r_rows = this.p.rowNum;
					examGeneral.r_sortname = this.p.sortname;
					examGeneral.r_sortorder = this.p.sortorder;
			} 		
		});

		$("#questionStatistic-table").jqGrid({ //学生统计表格
			url : "getQuestionStatistic",
			datatype : 'json',/* local不加载数据 xml/json加载数据 */
			mtype : 'post',
			width : parent.getContentWidth()-100,
			height: parent.getContentHeight()/1.7-20,
			postData : {
				"querycolumn" : JSON.stringify([ 'id','main','type','answerNumber','trueNumber','correctRate']),
				"idcolumn" : "id",
				"id" : parentId
			},
			colNames : [ 'ID',""+getLanguage("auto_964")+"",""+getLanguage("auto_1845")+"",""+getLanguage("auto_2282")+"",""+getLanguage("auto_2283")+"",""+getLanguage("auto_2284")+"%"],
			colModel : [
					{
						name : 'id',
						index : "id",
						hidden : true,
						sortType : "int",
						width : 0
					},{
						name:"main"
					},{
						name:"type"
					},{
						name:"answerNumber"
					},{
						name:"trueNumber"
					},{
						name:"correctRate"
					}],
			viewrecords : true,
			sortname : "createtime",
			sortorder : 'desc',
			pager : $("#questionStatistic-pager"),
			rowNum : 30,
			rowList : [ 30, 50, 100 ]
		});
		
		parent.resizeExaminationGeneralSituationframe();
		
		HidenLoading();
	});
	function openDetailFunc(param){
		param=JSON.parse(param);
		param["id"]=param["0"];
		param["parentId"]=GetRequest()["id"];
		param["url"]="/mainFrame/trainWeb/ExaminationPageFolder/selectExaminationMemberReport";
		//打开人员该任务的详情页面
		top.openExam_MemberDetail(param);
	}
	
</script>
	<%@ include file="../../commonResource/jsp/asynhead.jsp"%>
</html>
