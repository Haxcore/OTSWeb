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
        .col-5{
            width: 20%;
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
    <section id="general" class="panel-group-exam" >
        <div  class="col-5" v-if="!showStudent">
            <a  class="">
                <div  v-on:click='tabShow' align="memberManage" class="card-panel-exam">
                    <div  v-cloak class="card-panel-text-exam" align="memberManage"><spring:message code="auto_2197"/></div>
                    <div  v-cloak class="card-panel-num-exam" align="memberManage">
                    	{{data.studentNumber}}
                    </div>
                </div>
            </a>
        </div>
        <div  class="col-5">
            <a  class="" >
                <div @click='tabShow' align="markManage"  class="card-panel-exam">
                    <div class="card-panel-text-exam" align="markManage"><spring:message code="z_0585"/></div>
					<div  v-cloak class="card-panel-num-exam" align="markManage">
						{{data.roundNumber}}
					</div>
                </div>
            </a>
        </div>
            <div  class="col-5">
            <a class="">
                <div @click='tabShow' align="markManage" class="card-panel-exam">
					<div class="card-panel-text-exam" align="markManage"><spring:message code="auto_2491"/></div>
					<div v-cloak class="card-panel-num-exam" align="markManage">
						{{data.courseNumber}}
					</div>
                </div>
            </a>
        </div>
        <div  class="col-5">
            <a  class="">
                <div @click='tabShow' align="markManage"  class="card-panel-exam">
					<div class="card-panel-text-exam" align="markManage"><spring:message code="auto_2492"/></div>
					<div v-cloak class="card-panel-num-exam" align="markManage">
						{{data.examNumber}}
					</div>
                </div>
            </a>
        </div>
        <div  class="col-5">
            <a  class="">
                <div @click='tabShow' align="markManage" class="card-panel-exam">
					<div class="card-panel-text-exam" align="markManage"><spring:message code="z_0586"/></div>
					<div v-cloak class="card-panel-num-exam" align="markManage">
						{{data.questionnaireNumber}}
					</div>
                </div>
            </a>
        </div>

    </section>
	 <div class="row" id="content" style="margin-left:5px;margin-right:5px;" >
	      	<ul class="nav nav-tabs" id="myTab">
				<li class=" active dropdown tabitem"  rootid="1" ><a class="tabitem"  data-toggle="tab" href="#student"><spring:message code="auto_2199"/></a></li>
				<li class=" tabitem" rootid="2"><a class="tabitem" data-toggle="tab" href="#task"><spring:message code="y_0001"/></a></li>
			</ul>
			<div class="tab-content">
				<div id="task" class="tab-pane fade  ">
					<div>
						<table id="linkStatistic-table"></table>
						<div id="linkStatistic-pager"></div>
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
	</form>
</body>

<script type="text/javascript">

    var examGeneral;
	var parentId =null;
	var iskill =null;
    
	g_docReady = (function(){
		
		
		parentId = GetRequest()["id"];
		iskill = !IsNull(GetRequest()["iskill"])  ? true : false;

		var data={};
		var courseGeneral;
		
		//初始化加载数据
		PostRequest("/mainFrame/trainWeb/studyGroup/getGeneral",function(data){
			HidenLoading() ;

			$("#studentStatistic-table").jqGrid({ //学生统计表格
				url : "/mainFrame/trainWeb/studyGroup/getStudentStatistic",
				datatype : 'json',
				mtype : 'post',
				width : getContentWidth()-130,
				height:getContentHeight()/1.7,
				postData : {
					"querycolumn" : JSON.stringify([ 'id','name','time','process','completeProcess']),
					"idcolumn" : "id",
					"id" : parentId
				},
				colNames : [ 'ID',getLanguage("auto_2201"),getLanguage('4000_27'),getLanguage('y_0042')+'%',getLanguage('auto_2202')+'%'],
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
						},{
							name:'completeProcess'
						}],
				viewrecords : true,
				 
				pager : $("#studentStatistic-pager"),
				rowNum : 30,
				rowList : [ 30, 50, 100 ] 			
			});
			
			
			var colNames="<p><span>"+getLanguage("x_0061")+"<span><span class='legend-icon finish'>"+getLanguage("auto_2076")+"</span><span class='legend-icon progress'>"+getLanguage("auto_2077")+"</span><span class='legend-icon fail'>"+getLanguage("4000_39")+"</span><span class='legend-icon notstart'>"+getLanguage("auto_1202")+"</span></p>"
			$("#linkStatistic-table").jqGrid({ //任务统计表格
				url : "/mainFrame/trainWeb/studyGroup/getSGRoundStatistic",
				datatype : 'json',/* local不加载数据 xml/json加载数据 */
				mtype : 'post',
				width : getContentWidth()-130,
				height:getContentHeight()/1.7,
				postData : {
					"querycolumn" : JSON.stringify([ 'id','name','process','completeRate','oper']),
					"idcolumn" : "id",
					"id" : parentId
				},
				colNames : [ 'ID',getLanguage("z_0591"),colNames,getLanguage("y_0014")+"%",''+getLanguage('4000_07')],
				colModel : [
						{
							name : 'id',
							index : "id",
							hidden : true,
							sortType : "int",
							width : 0
						},{
							name:"name",
							width:200,
						},{
							name:"process",
							sortable: false,
							width:400,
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
							name:"completeRate",
							width:120,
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
				 
				pager : $("#linkStatistic-pager"),
				rowNum : 30,
				rowList : [ 30, 50, 100 ],
				loadComplete : function() {
				 
				}
			});
			
			examGeneral=new Vue({
				el:"#general",
				data(){
					return{
						data:data,
						showStudent:iskill,
					}
				},
				methods:{
					tabShow:function(e)//提交 
					{
						var name=e.target.align;
						if(name=='memberManage'){
							
							parent.$('#myTab a[href="#page3"]',parent.document).tab("show");
						}else if(name=='markManage'){
							
							parent.$('#myTab a[href="#page4"]',parent.document).tab("show");
						}
	
					},
				},/* method */
			});
			
			parent.resizePage1Pageframe();
			
		},{"id":parentId})
	


		$('a[data-toggle="tab"]').on("shown.bs.tab",function(e){
			var target=$(this).attr("href");
			parent.resizePage1Pageframe();
			reload()
		});
		 
	})

	function openDetailFunc(param){
		console.log('openDetailFunc',param,parent);
		param=JSON.parse(param);	
		parent.configData["#page5"].render('overview',param['0']);
		parent.$('#myTab a[href="#page5"]',parent.document).tab("show");
		parent.trigger = true
		let iframe = parent.document.getElementById("page5Page"); // 获取 iframe 元素
		let childWindow = iframe.contentWindow; // 获取子页面的 window 对象
		if(childWindow.LayoutQuestion){
			childWindow.LayoutQuestion.getInfoDate(function(params) {
				childWindow.LayoutQuestion.changeTab(param['0'],param['0'],param['0'])
			})
		}
	}


	//初始化加载数据
	function reload(){ 

		PostRequest("/mainFrame/trainWeb/studyGroup/getGeneral",function(data){
			HidenLoading();

			examGeneral.data=data;
			
			$("#linkStatistic-table").trigger('reloadGrid');
			
			$("#studentStatistic-table").trigger('reloadGrid');
		},{"id": GetRequest()["id"]})
		
	}


	function resizeGirdPageHeight(w) {
		$("#studentStatistic-table").setGridWidth(w - 130);
		$("#linkStatistic-table").setGridWidth(w - 130);
		resizeGirdHeight("studentStatistic-table", 40);
		resizeGirdHeight("linkStatistic-table", 40);
	}
</script>
</html>
