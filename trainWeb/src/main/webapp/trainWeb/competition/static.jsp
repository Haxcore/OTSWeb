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
<section id="competitionGeneralDom" class="panel-group-exam" style="display:none;margin: 0 10px 15px 10px !important;">
	<div class="el-col el-col-24 el-col-sm-12 el-col-lg-6">
			<a  class="">
				<div v-on:click='tabShow' align="roundManage" class="card-panel-exam">
					<div align="roundManage" class="card-panel-text-exam">
						<spring:message code="y_0168" />
					</div>
					<div align="roundManage" v-cloak class="card-panel-num-exam">
						{{data.roundNum}}
					</div>
				</div>
			</a>
		 
	</div>
	<div  class="el-col el-col-24 el-col-sm-12 el-col-lg-6">
			<a  class="">
			<div align="unMarkPaper" v-on:click='tabShow'  class="card-panel-exam">
				<div align="unMarkPaper" class="card-panel-text-exam">
                    <spring:message code="auto_2198"/>
                </div>
                <div align="unMarkPaper" v-cloak class="card-panel-num-exam">
                    {{data.unMarkPaperNum}}
                </div>
			</div>
		</a>
	</div>
	<div  class="el-col el-col-24 el-col-sm-12 el-col-lg-6">
		<a  class="">
			<div align="paperSetting" v-on:click='tabShow'  class="card-panel-exam">
                <div align="paperSetting" class="card-panel-text-exam">
                    <spring:message code="y_0169"/>
                </div>
                <div align="paperSetting" v-cloak class="card-panel-num-exam">
                    {{data.paperNum}}
                </div>
			</div>
		</a>
	</div>

</section>
	 <div class="row" id="content" style="margin-left:5px;margin-right:5px;display:none" >
	      	<ul class="nav nav-tabs" id="myTab">
				<li class=" active dropdown tabitem"  rootid="1" >
                    <a class="tabitem"  data-toggle="tab" href="#task"><spring:message code="y_0001"/></a>
                </li>
				<li class=" tabitem" rootid="2">
                    <a class="tabitem" data-toggle="tab" href="#student"><spring:message code="auto_2279"/></a>
                </li>
			</ul>
			<div class="tab-content">
				<div id="task" class="tab-pane fade in active ">
					<div>
						<table id="competitionTask_Table"></table>
						<div id="competitionTask_pager"></div>
					</div>
				</div>
				<div id="student" class="tab-pane fade "  >
					<div>
						<table id="competitionStudent_Table"></table>
						<div id="competitionStudent_pager"></div>
					</div>
				</div>
			</div>
      </div>
	<%@ include file="../../commonResource/jsp/asynhead.jsp"%>
	</form></body>
<script type="text/javascript">
 //parent.ShowLoading();
    var competitionGeneral;
	var competitionId = null;

	var s_rows = null;
	var s_sortname = null;
	var s_sortorder = null;
	g_docReady = (function(){
		
		
		competitionId = GetRequest()["id"];
		var data={};
		var courseGeneral;
		
        //初始化加载数据
        PostRequest("/mainFrame/trainWeb/competition/getGeneral",function(data){
            HidenLoading() ;
            $("#content").show();
            
            var colNames="<p><span>"+getLanguage("auto_2075")+"<span><span class='legend-icon finish'>"+getLanguage("auto_2076")+"</span><span class='legend-icon progress'>"+getLanguage("auto_2077")+"</span><span class='legend-icon notstart'>"+getLanguage("auto_1202")+"</span><span class='legend-icon fail'>"+getLanguage("4000_39")+"</span></p>"
            $("#competitionTask_Table").jqGrid({ //任务统计表格
                url : "/mainFrame/trainWeb/competition/getRoundStatistic",
                datatype : 'json',/* local不加载数据 xml/json加载数据 */
                mtype : 'post',
                width : $(".tab-content").width(),
                postData : {
                    "querycolumn" : JSON.stringify([ 'id','name','process','completeRate',"oper"]),
                    "idcolumn" : "id",
                    "id" : competitionId
                },
                colNames : [ 'ID',""+getLanguage("4000_42")+"",""+getLanguage("auto_2412"),""+getLanguage("auto_2079")+"%",""+getLanguage("4000_07")+""],
                colModel : [
                        {
                            name : 'id',
                            index : "id",
                            hidden : true,
                            sortType : "int",
                            width : 0
                        },{
                            name:"name",
                            sortable: false,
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
                            name:"completeRate", 
                            width:100,
                            sortable: false,
                        },{
                            name:"oper", width:100,
                            sortable: false,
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
                pager : $("#competitionTask_pager"),
                rowNum : 30,
                rowList : [ 30, 50, 100 ],
                loadComplete : function() {
                    console.log($(".tab-content").width(), ""+getLanguage("auto_2203")+"")
                    $("#competitionTask_Table").setGridWidth( $(".tab-content").width());
                
                }
            });
            $("#competitionTask_Table").jqGrid(
                    'navGrid',
                    "#competitionTask_pager",
                    { //navbar options
                        edit :false,
                        add : false,
                        search : false,
                        del : false,
                        refresh : true,
                        refreshicon : 'ace-icon fa fa-refresh green'
                    });
            

            $("#competitionStudent_Table").jqGrid({ //学生统计表格
                url : "/mainFrame/trainWeb/competition/getStudentStatistic",
                datatype : 'json',/* local不加载数据 xml/json加载数据 */
                mtype : 'post',
                width : $(".tab-content").width(),
                postData : {
                    "querycolumn" : JSON.stringify([ 'id','name','department','process','completeProcess']),
                    "idcolumn" : "id",
                    "id" : competitionId
                },
                colNames : [ 'ID',""+getLanguage("auto_2201")+"",getLanguage("z_0555"),''+getLanguage('y_0042')+'%',''+getLanguage('auto_2202')+'%',],
                colModel : [
                        {
                            name : 'id',
                            index : "id",
                            hidden : true,
                            sortType : "int", 
                            width : 0
                        },{
                            name:'name',
                            sortable: false
                        },{
                            name:'department',
                            sortable: false
                        },{
                            name:'process'
                        },{
                            name:'completeProcess'
                        },
                        // {
                        // 	name:'oper',
                        // 	formatter: function (cellvalue, options, rowObject) {

                        // 		var Fun = "onclick=openStudentDetail(this)";
                        // 		return '<div class="btn-group" >' 
                        // 			+ "<button " 
                        // 			+ "type='button' class='btn btn-primary btn-sm "  + "'  " 
                        // 			+ Fun 
                        // 			+ " rowid= '" 
                        // 			+ options.rowId 
                        // 			+ "' >"+getLanguage('auto_655')+"</button>"
                        // 			+ "</div>"
                        // 			;
                        // 	}
                        // }
                    ],
                viewrecords : true,
                pager : $("#competitionStudent_pager"),
                rowNum : 30,
                rowList : [ 30, 50, 100 ],
                loadComplete: function() {
                    $("#competitionStudent_Table").setGridWidth( $(".tab-content").width());
                    s_rows = this.p.rowNum;
                    s_sortname = this.p.sortname;
                    s_sortorder = this.p.sortorder;
                }
            });
            $("#competitionStudent_Table").jqGrid('navGrid',"#competitionStudent_pager",{
                edit :false,
                add : false,
                search : false,
                del : false,
                refresh : true,
                refreshicon : 'ace-icon fa fa-refresh green'
            });
            
            competitionGeneral=new Vue({
                el:"#competitionGeneralDom",
                data:{
                    data:data,
                },
                methods:{
                    tabShow:function(e){

                        var name=e.target.align;
                        if(name=='roundManage'){
                            
                            parent.$('#myTab a[href="#page5"]',parent.document).tab("show");
                        }else if(name=='unMarkPaper'){
                            
                            parent.$('#myTab a[href="#page7"]',parent.document).tab("show");
                        }else if(name=='paperSetting'){
                            
                            parent.$('#myTab a[href="#page4"]',parent.document).tab("show");
                        }
    
                    },
                },
            });
            
            $("#competitionGeneralDom").show();

            practiceResize()
            
            
        },{"id":competitionId})
            
       
		 
	})

	function practiceResize(){
		let clientWidth = document.documentElement.clientWidth
		let clientHeight = document.documentElement.clientHeight
		console.log('practiceResize',clientWidth,clientHeight);

		$("#competitionTask_Table").setGridWidth(clientWidth-50);
		$("#competitionStudent_Table").setGridWidth(clientWidth-50);
		$("#competitionTask_Table").setGridHeight(clientHeight/1.8);
		$("#competitionStudent_Table").setGridHeight(clientHeight/1.8);
	}
	$(window).resize(function() {
		practiceResize()
	});
	function openDetailFunc(param){
		console.log('openDetailFunc',param,parent);
		param=JSON.parse(param);	
		let rowid = param['0']
		parent.configData["#page8"].render('overview',rowid);
		parent.$('#myTab a[href="#page8"]',parent.document).tab("show");
		parent.trigger = true
		let iframe = parent.document.getElementById("page8Page"); // 获取 iframe 元素
		let childWindow = iframe.contentWindow; // 获取子页面的 window 对象
		if(childWindow.LayoutQuestion){
			childWindow.LayoutQuestion.getInfoDate(function(params) {
				childWindow.LayoutQuestion.changeTab(rowid,rowid,rowid)
			})
		}

	}
	
	function reload(){
		//初始化加载数据
		PostRequest("/mainFrame/trainWeb/competition/getGeneral",function(data){
			HidenLoading();
			competitionGeneral.data=data;
			$("#competitionTask_Table").trigger('reloadGrid');
			$("#competitionStudent_Table").trigger('reloadGrid');
		},{"id": GetRequest()["id"]})
		
	}

	
</script>
</html>
