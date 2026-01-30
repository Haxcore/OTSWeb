<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
  <style>
       [v-cloak] {/* vue自动忽略自定义属性选择器 */
           display: none;
       }
       #task .ui-jqgrid-bdiv, #student .ui-jqgrid-bdiv{
       		overflow-x: hidden;
       }
  		#task .task_processing{
       		background-color: #fecf7d;
       }
       #task .task_end{
       		background-color: #67c23a;
       }
       #task .task_timeout{
       		background-color: #f56c6c;
       }
       html, body, form{
       		min-height: 100%;
	   }
	   .filter_nav{
		   display: flex;
		   align-items: center;
		   width: 20%;
		   margin-right: 15px;
	   }
   </style>
   <link rel="stylesheet" href="../css/eui.css" />
   <link rel="stylesheet" href="../css/train_mini.css" />
</head>
<body style="background: #ffffff"><form id="courseStatistic_formId">
<section id="general" class="panel-group-exam" style="display:none">
	<div v-if="iclass"   class="el-col el-col-24 el-col-sm-12 el-col-lg-6">
	 
			<span v-if="itype == 'forInduction'" class="">
				<div class="card-panel-exam">
					<div align="memberManage" class="card-panel-text-exam">
						<spring:message code="auto_2197" />
					</div>
					<div align="memberManage" v-cloak class="card-panel-num-exam">
						{{data.studentNumber}}
					</div>
				</div>
			</span>
			<a v-else class="">
				<div v-on:click='tabShow' align="memberManage" class="card-panel-exam">
					<div align="memberManage" class="card-panel-text-exam">
						<spring:message code="auto_2197" />
					</div>
					<div align="memberManage" v-cloak class="card-panel-num-exam">
						{{data.studentNumber}}
					</div>
				</div>
			</a>
		 
	</div>
	<div  class="el-col el-col-24 el-col-sm-12 el-col-lg-6">
			<a  class="">
			<div align="markManage" v-on:click='tabShow'  class="card-panel-exam">
				<div align="markManage" class="card-panel-text-exam"><spring:message code="auto_2091"/></div>
					 <div align="markManage" v-cloak class="card-panel-num-exam">
					  {{data.markNumber}}
					</div>
			</div>
		</a>
	</div>
	<div  class="el-col el-col-24 el-col-sm-12 el-col-lg-6">
		<a  class="">
			<div align="reportManage" v-on:click='tabShow'  class="card-panel-exam">
					<div align="reportManage" class="card-panel-text-exam"><spring:message code="auto_2198"/></div>
					 <div align="reportManage" v-cloak class="card-panel-num-exam">
					  {{data.unMarked}}
					</div>
			</div>
		</a>
	</div>
	<div  class="el-col el-col-24 el-col-sm-12 el-col-lg-6">
		<a class="">
			<div align="askManage" v-on:click='tabShow'  class="card-panel-exam">
					<div align="askManage" class="card-panel-text-exam"><spring:message code="auto_2092"/></div>
					 <div align="askManage" v-cloak class="card-panel-num-exam">
					  {{data.question}}
					</div>
			</div>
		</a>
	</div>
</section>
	 <div class="row" id="content" style="margin-left:5px;margin-right:5px;display:none" >
	      	<ul class="nav nav-tabs" id="myTab">
				<li class=" active dropdown tabitem"  rootid="1" ><a class="tabitem"  data-toggle="tab" href="#student"><spring:message code="auto_2199"/></a></li>
				<li class=" tabitem" rootid="2"><a class="tabitem" data-toggle="tab" href="#task"><spring:message code="auto_2200"/></a></li>
			</ul>
			<div class="tab-content">
				<div id="task" class="tab-pane fade  ">
					<div>
						<table id="taskStatistic-table"></table>
						<div id="taskStatistic-pager"></div>
					</div>
				</div>
				<div id="student" class="tab-pane fade in active"  >
					<div style="display: flex;justify-content: space-between;margin-bottom:12px">
						<div style="display: flex;flex: 1;">
							<div class="filter_nav">
								<spring:message code="4000_16" />：
								<input type="text" id="filter_name">
							</div>
							<div  class="filter_nav">
								<spring:message code="4000_18" />：
								<select name="filter_type" id="filter_type"  style="width: 70%;">
									<option value="0" selected><spring:message code="x_0004" /></option>
									<option value="1"><spring:message code="auto_1763" /></option>
									<option value="2"><spring:message code="z_0555" /></option>
								</select>
							</div>
						</div>
						<div>
							<button type='button' class="newBtn btn-search btn-sm" id="student_query">
								<spring:message code="0000_query" />
							</button>
							<button type='button' class="newBtn btn-reset btn-sm" id="student_clear">
								<spring:message code="0000_clear" />
							</button>
							<button type='button' class="newBtn btn-export btn-sm" id="student_output">
								<spring:message code="z_0026" />
							</button>
						</div>
					</div>
					<div>
						<table id="studentStatistic-table"></table>
						<div id="studentStatistic-pager"></div>
					</div>
				</div>
			</div>
      </div>
	<%@ include file="../../commonResource/jsp/asynhead.jsp"%>
	</form></body>
<script type="text/javascript">
 //parent.ShowLoading();
    var examGeneral;
	var parentType
	var parentId = null;

	var s_rows = null;
	var s_sortname = null;
	var s_sortorder = null;
	g_docReady = (function(){
		
		
		parentId = GetRequest()["id"];
		parentType = GetRequest()["fromtype"];
		var data={};
		var courseGeneral;
		console.log("s");
		
		//初始化加载数据
		PostRequest("/mainFrame/trainWeb/Course/getCourseGeneral",function(data){
			HidenLoading() ;
			$("#content").show();
			$("#studentStatistic-table").jqGrid({ //学生统计表格
				url : "/mainFrame/trainWeb/Course/getStudentStatistic",
				datatype : 'json',/* local不加载数据 xml/json加载数据 */
				mtype : 'post',
				width : $(".tab-content").width(),
				height:getContentHeight()/1.7,
				postData : {
					"querycolumn" : JSON.stringify([ 'id','name','dname','time','process','score','result','oper']),
					"idcolumn" : "id",
					"id" : parentId
				},
				colNames : [ 'ID',""+getLanguage("auto_2201")+"",getLanguage("z_0555"),''+getLanguage('4000_27')+'',''+getLanguage('auto_2202')+'%',''+getLanguage('4000_31')+'',''+getLanguage('y_0024'),''+getLanguage('4000_07')],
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
							name:'dname'
						},{
							name:'time',hidden : true
						},{
							name:'process'
						},{
							name:'score'
						},{
							name:'result'
						},{
							name:'oper',
							formatter: function (cellvalue, options, rowObject) {

								var Fun = "onclick=openStudentDetail(this)";
								return '<div class="btn-group" >' 
									+ "<button " 
									+ "type='button' class='btn btn-primary btn-sm "  + "'  " 
									+ Fun 
									+ " rowid= '" 
									+ options.rowId 
									+ "' >"+getLanguage('auto_655')+"</button>"
									+ "</div>"
									;
							}
						}],
				viewrecords : true,
				 
				pager : $("#studentStatistic-pager"),
				rowNum : 30,
				rowList : [ 30, 50, 100 ],
				loadComplete: function() {
					$("#studentStatistic-table").setGridWidth( $(".tab-content").width());
					s_rows = this.p.rowNum;
					s_sortname = this.p.sortname;
					s_sortorder = this.p.sortorder;
				}
			});
			$("#studentStatistic-table").jqGrid(
					'navGrid',
					"#studentStatistic-pager",
					{ //navbar options
						edit :false,
						add : false,
						search : false,
						del : false,
						refresh : true,
						refreshicon : 'ace-icon fa fa-refresh green'
					});
			var colNames="<p><span>"+getLanguage("auto_2075")+"<span><span class='legend-icon finish'>"+getLanguage("auto_2076")+"</span><span class='legend-icon progress'>"+getLanguage("auto_2077")+"</span><span class='legend-icon notstart'>"+getLanguage("auto_1202")+"</span><span class='legend-icon fail'>"+getLanguage("4000_39")+"</span></p>"
			$("#taskStatistic-table").jqGrid({ //任务统计表格
				url : "/mainFrame/trainWeb/Course/getTaskStatistic",
				datatype : 'json',/* local不加载数据 xml/json加载数据 */
				mtype : 'post',
				width : $(".tab-content").width(),
				height: getContentHeight() - 300,
				postData : {
					"querycolumn" : JSON.stringify([ 'id','task','name','process','competeRate','starttime','endtime',"oper"]),
					"idcolumn" : "id",
					"id" : parentId
				},
				colNames : [ 'ID',""+getLanguage("auto_2078")+"",''+getLanguage('4000_42')+'',colNames,""+getLanguage("auto_2079")+"%",''+getLanguage('0000_starttime')+'',''+getLanguage('0000_endtime')+'',""+getLanguage("4000_07")+""],
				colModel : [
						{
							name : 'id',
							index : "id",
							hidden : true,
							sortType : "int",
							width : 0
						},{
							name:"task",
							width: 60
						},{
							name:"name",
						},{
							name:"process",
							sortable: false,
							width: 400,
							formatter : function(cellvalue,options, rowObject) {
								
								var className = "task_start"; 
								if(cellvalue > 0 && cellvalue < 100){
									className ="task_processing"
								}else if(cellvalue >= 100){
									className ="task_end"
								}
								// 判断结束时间
								if(rowObject[6]){
									var  nowTime = formatTime(new Date());
									// 任务已超时
									if(nowTime > rowObject[6] && cellvalue < 100){
										className ="task_timeout";
									}
								}
								var process=cellvalue+'%';
								
								return	'<div class="el-progress is-success el-popover__reference"><div class="el-progress-bar"><div class="el-progress-bar__outer" style="height: 12px;"><div class="el-progress-bar__inner el-progress-bar__third '+ className +'" style="width:'+process+'"></div></div></div></div>';
								
								}
							
						},{
							name:"competeRate", width:100
						},{
							name:"starttime", width:100
						},{
							name:"endtime", width:100
						},{
							name:"oper", width:100,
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
				pager : $("#taskStatistic-pager"),
				rowNum : 30,
				rowList : [ 30, 50, 100 ],
				loadComplete : function() {
					console.log($(".tab-content").width(), ""+getLanguage("auto_2203")+"")
					$("#taskStatistic-table").setGridWidth( $(".tab-content").width());
				   
				}
			});

			$("#taskStatistic-table").jqGrid(
					'navGrid',
					"#taskStatistic-pager",
					{ //navbar options
						edit :false,
						add : false,
						search : false,
						del : false,
						refresh : true,
						refreshicon : 'ace-icon fa fa-refresh green'
					});
			examGeneral=new Vue({
				el:"#general",
				data:{
					data:data,
					iclass:false,
					itype:"",
				},
				methods:{
					tabShow:function(e){
						if(parentType) return
						var name=e.target.align;
						if(name=='memberManage'){
							
							//上岗培训 学员管理，停止、返回列表灯按钮
							if (typeof (GetRequest()["type"]) != 'undefined' && ( GetRequest()["type"] == "forInduction")) {
								console.log("禁用人员跳转")
								return;
							}
							parent.$('#myTab a[href="#page4"]',parent.document).tab("show");
						}else if(name=='reportManage'){
							
							parent.$('#myTab a[href="#page5"]',parent.document).tab("show");
						}else if(name=='markManage'){
							
							parent.$('#myTab a[href="#page6"]',parent.document).tab("show");
						}else if(name=='askManage'){
							
							parent.$('#myTab a[href="#page8"]',parent.document).tab("show");
						}
	
					},
				},/* method */
				mounted:function(e){
					
					var isClassTask = GetRequest()["iclass"];
					this.iclass=IsNull(isClassTask);
					this.itype= GetRequest()["type"];
				}
			});
			
			$("#general").show();
			if(!parentType){
				parent.resizePage1Pageframe();
			}else{
				practiceResize()
			}
			
		},{"id":parentId})
	
		$('a[data-toggle="tab"]').on("shown.bs.tab",function(e){
			var target=$(this).attr("href");
			if(!parentType){
				parent.resizePage1Pageframe();
			}
			
		});
		
		 
	})

	function openStudentDetail(target) {
		console.log(target);
		window.top.OpenCoursecourseTaskList({
			"id": $(target).attr("rowid"),
			"courseId" : parentId,
		});
	}
	function practiceResize(){
		let clientWidth = document.documentElement.clientWidth
		let clientHeight = document.documentElement.clientHeight
		console.log('clientWidth,clientHeight',clientWidth,clientHeight);
		$("#taskStatistic-table").setGridWidth(clientWidth-30);
		$("#studentStatistic-table").setGridWidth(clientWidth-30);
		$("#taskStatistic-table").setGridHeight(clientHeight/2);
		$("#studentStatistic-table").setGridHeight(clientHeight/2);
	}
	$(window).resize(function() {
		if(parentType){
			practiceResize()
		}
	});
	function openDetailFunc(param){
		param=JSON.parse(param);
		param["url"]="/mainFrame/trainWeb/Course/selectTaskProcessDetail";
		openTaskProcessDetail(function (params) {
			
		},param)
		//打开人员该任务的详情页面

	}
	$("#student_clear").click(function () {
		$("#filter_name").val("");
		$("#filter_type").val("0"); 
		return false;
	});
	$("#student_query").click(function () {
		let param = {
            name: $("#filter_name").val(),
            state: $("#filter_type").val(),
        };
        $('#studentStatistic-table').jqGrid("clearGridData");
        $("#studentStatistic-table").jqGrid('appendPostData', param);
        $("#studentStatistic-table").jqGrid('setGridParam', {
            datatype : 'json'
        }).trigger('reloadGrid');
	});
	$("#student_output").click(function () {
		top.OpenExportDlg(function(param){
			var filter = {
				id: parentId,
				name: $("#filter_name").val(),
				state: $("#filter_type").val(),
				idcolumn : "id",
			};
			filter["sord"] = s_sortorder;
			filter["sidx"] = s_sortname;
			if (param["type"] != "all") { 
				filter["start"] =  param["start"] ;
				filter["rows"] =  parseInt(s_rows);
				filter["end"] =  param["end"] ;	
			}else{
				filter["page"] =  1;
				filter["rows"] =  1000000;  
			}
			turnpage('/mainFrame/trainWeb/Course/exportStudentStatistic', filter);
		});
	});
			
	function reload(){
		//初始化加载数据
		PostRequest("/mainFrame/trainWeb/Course/getCourseGeneral",function(data){
			HidenLoading();
			examGeneral.data=data;
			$("#taskStatistic-table").trigger('reloadGrid');
			$("#studentStatistic-table").trigger('reloadGrid');
		},{"id": GetRequest()["id"]})
		
	}
	
	function resizeGirdPageHeight() {
		resizeGirdHeight("taskStatistic-table", 20);
		resizeGirdHeight("studentStatistic-table", 20);
		$("#taskStatistic-table").setGridWidth( $(".tab-content").width());
		$("#studentStatistic-table").setGridWidth( $(".tab-content").width());
		console.error(""+getLanguage("auto_2204")+"iframe"+getLanguage("auto_2205")+"resizeGirdPageHeight")
	}
	
</script>
</html>
