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
        html .ui-jqgrid .ui-jqgrid-bdiv{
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
    </style>
    <link rel="stylesheet" href="../css/eui.css" />
    <link rel="stylesheet" href="../css/train_mini.css" />
</head>
<body style="background: #ffffff"><form >
<section id="general" class="panel-group-exam" style="display:none">
	<div  class="el-col el-col-24 el-col-sm-12 el-col-lg-6">
		<a  class="">
			<div  v-on:click='tabShow' align="memberManage" class="card-panel-exam">
				<div class="card-panel-text-exam" align="memberManage"><spring:message code="auto_2197"/></div>
				 <div v-cloak class="card-panel-num-exam" align="memberManage">
				  {{data.studentNumber}}
				</div>
			</div>
		</a>
	</div>
	<div  class="el-col el-col-24 el-col-sm-12 el-col-lg-6">
			<a  class="" >
			<div align="markManage" v-on:click='tabShow'  class="card-panel-exam">
				<div class="card-panel-text-exam" align="markManage"><spring:message code="auto_2491"/></div>
					 <div v-cloak class="card-panel-num-exam" align="markManage">
					  {{data.CourseTaskNumber}}
					</div>
			</div>
		</a>
	</div>
		<div  class="el-col el-col-24 el-col-sm-12 el-col-lg-6">
		<a class="">
			<div align="markManage" v-on:click='tabShow'  class="card-panel-exam">
					<div class="card-panel-text-exam" align="markManage"><spring:message code="auto_2492"/></div>
					 <div v-cloak class="card-panel-num-exam" align="markManage">
					  {{data.ExamTaskNumber}}
					</div>
			</div>
		</a>
	</div>
	<div  class="el-col el-col-24 el-col-sm-12 el-col-lg-6">
		<a  class="">
			<div align="reportManage" v-on:click='tabShow'  class="card-panel-exam">
					<div class="card-panel-text-exam" align="reportManage"><spring:message code="auto_2198"/></div>
					 <div v-cloak class="card-panel-num-exam" align="reportManage">
					  {{data.unMarked}}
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
    
	g_docReady = (function(){
		
		
		var parentId = GetRequest()["id"];
		var data={};
		var courseGeneral;
		console.log("s");
		
		//初始化加载数据
		PostRequest("/mainFrame/trainWeb/TrainClass/getGeneral",function(data){
			HidenLoading() ;
			$("#content").show();
			$("#studentStatistic-table").jqGrid({ //学生统计表格
				url : "/mainFrame/trainWeb/TrainClass/getStudentStatistic",
				datatype : 'json',/* local不加载数据 xml/json加载数据 */
				mtype : 'post',
				width : getContentWidth()-130,
				height:getContentHeight()/1.7,
				postData : {
					"querycolumn" : JSON.stringify([ 'id','name','time','process']),
					"idcolumn" : "id",
					"id" : parentId
				},
				colNames : [ 'ID',getLanguage("auto_2201"),getLanguage('4000_27'),getLanguage('auto_2202')+'%'],
				colModel : [
						{
							name : 'id',
							index : "id",
							hidden : true,
							sortType : "int",
							width : 0
						},{
							name:'name'
						},{hidden : true,
							name:'time'
						},{
							name:'process'
						}],
				viewrecords : true,
				 
				pager : $("#studentStatistic-pager"),
				rowNum : 30,
				rowList : [ 30, 50, 100 ] 			
			});
			var colNames="<p><span>"+getLanguage("auto_2075")+"<span><span class='legend-icon finish'>"+getLanguage("auto_2076")+"</span><span class='legend-icon progress'>"+getLanguage("auto_2077")+"</span><span class='legend-icon fail'>"+getLanguage("4000_39")+"</span><span class='legend-icon notstart'>"+getLanguage("auto_1202")+"</span></p>"
			$("#taskStatistic-table").jqGrid({ //任务统计表格
				url : "/mainFrame/trainWeb/TrainClass/getTaskStatistic",
				datatype : 'json',/* local不加载数据 xml/json加载数据 */
				mtype : 'post',
				width : getContentWidth()-130,
				height:getContentHeight()/1.7,
				postData : {
					"querycolumn" : JSON.stringify([ 'id','task','process','competeRate',"oper"]),
					"idcolumn" : "id",
					"id" : parentId
				},
				colNames : [ 'ID',getLanguage("auto_1671"),colNames,getLanguage("auto_2079")+"%",""],
				colModel : [
						{
							name : 'id',
							index : "id",
							hidden : true,
							sortType : "int",
							width : 0
						},{
							name:"task"
						},{
							name:"process",
							sortable: false,
							formatter : function(cellvalue,options, rowObject) {
								var className = "task_start"; 
								if(cellvalue > 0 && cellvalue < 100){
									className ="task_processing"
								}else if(cellvalue >= 100){
									className ="task_end"
								}
								var process=cellvalue+'%';
								
								return	'<div class="el-progress is-success el-popover__reference "><div class="el-progress-bar"><div class="el-progress-bar__outer " style="height: 12px;"><div class="el-progress-bar__inner el-progress-bar__third '+ className +'" style="width:'+process+'"></div></div></div></div>';
								
								}
							
						},{
							name:"competeRate"
						},{
							name:"oper",
							formatter : function(cellvalue,options, rowObject) {
								// var paramObject={};
								// for(var i=0;i<rowObject.length;i++){
								// 	paramObject[i]=rowObject[i];
								// }
								// var paramObject=JSON.stringify(paramObject).replace(/"/g, '&quot;');
								// return	"<div type='button'  class='btn btn-primary btn-sm' onclick=\"openDetailFunc('"+paramObject+"')\" >"+getLanguage("auto_655")+"</div>";
                                    return '';
								}
						}],
				viewrecords : true,
				 
				pager : $("#taskStatistic-pager"),
				rowNum : 30,
				rowList : [ 30, 50, 100 ],
				loadComplete : function() {
				 
				}
			});
			
			examGeneral=new Vue({
				el:"#general",
				data:{
					data:data,
				},
				methods:{
					tabShow:function(e)//提交 
					{
						var name=e.target.align;
						if(name=='memberManage'){
							
							parent.$('#myTab a[href="#page4"]',parent.document).tab("show");
						}else if(name=='reportManage'){
							
							parent.$('#myTab a[href="#page5"]',parent.document).tab("show");
						}else if(name=='markManage'){
							
							parent.$('#myTab a[href="#page3"]',parent.document).tab("show");
						}
	
					},
				},/* method */
			});
			
			$("#general").show();
			parent.resizePage1Pageframe();
			
		},{"id":parentId})
	
		$('a[data-toggle="tab"]').on("shown.bs.tab",function(e){
			var target=$(this).attr("href");
			 
			 
			parent.resizePage1Pageframe();
		});
		
		
		
		 
	})
	function openDetailFunc(param){
		param=JSON.parse(param);
		param["url"]="/mainFrame/trainWeb/trainClass/selectTaskProcessDetail";
		//打开人员该任务的详情页面
		openTaskProcessDetail(function (params) {
			
		},param)
	}
	function reload(){
		//初始化加载数据
		PostRequest("/mainFrame/trainWeb/TrainClass/getGeneral",function(data){
			HidenLoading();
			
			examGeneral.data=data;
			
			$("#taskStatistic-table").trigger('reloadGrid');
			
			$("#studentStatistic-table").trigger('reloadGrid');
		},{"id": GetRequest()["id"]})
		
	}
	function resizeGirdPageHeight(w) {
		$("#studentStatistic-table").setGridWidth(w - 130);
		$("#taskStatistic-table").setGridWidth(w - 130);
		resizeGirdHeight("studentStatistic-table", 40);
		resizeGirdHeight("taskStatistic-table", 40);
	}
</script>
</html>
