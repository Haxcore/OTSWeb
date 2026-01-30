<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title><spring:message code="2001_35"/></title>
</head>
<body>
	<form>
		<div id="filter" class="container-fluid  form-horizontal "
			style="margin-top: 10px">
			<div class="row-fluid form-group">
				<div class="col-md-4">
					<div class="row-fluid ">
						<label class="col-md-4 control-label no-padding-right">
							<spring:message code="2001_9" />
						</label>
						<div class="col-md-8">
							<div class="input-group" style="width: 100%">
								<input type="text"
									class="form-control filter_otsNode filter_cell required filter_needcheck"
									placeholder='<spring:message code="0000_clickselect"/>'
									id="filter_otsNode" name="filter_otsNode" data-clearbtn="true" />
								<input type="hidden" id="filter_otsNodeid" class="filter_cell"
									style="width: 0px; height: 0px" /> <input type="hidden"
									id="filter_otsNodeip" class="filter_cell"
									style="width: 0px; height: 0px" /> <span
									class="input-group-addon filter_otsNode"
									style="cursor: pointer"><i class=" fa fa-binoculars">
								</i></span>
							</div>
						</div>
					</div>
				</div>
				<div class="col-md-4">
					 <div class="row-fluid">
						<label class="col-md-4 control-label no-padding-right">
							<spring:message code="2001_29" />
						</label>
						<div class="col-md-8">
							<div class="input-group" style="width: 100%">
								<input type="text"
									class="form-control filter_projectName filter_cell"
									placeholder='<spring:message code="2001_29"/>'
									id="filter_projectName" name="filter_projectName"
									data-clearbtn="true" /> <span
									class="input-group-addon filter_projectName"
									style="cursor: pointer"><i class=" fa fa-binoculars">
								</i></span>
							</div>
						</div>
					</div>
				</div>
				<div class="col-md-4">
					<div class="btn-group pull-right">
						<button class="btn btn-primary " type='button'  id="query">
							<spring:message code='0000_query' />
						</button>
						<button class="btn btn-default "  type='button' id="clear">
							<spring:message code='0000_clear' />
						</button>
						<button class="btn btn-default "  type='button' id="stop"><spring:message code="auto_2100"/></button>
					</div>
				</div>
			</div>
		</div>
	</form>
		<div class="content">
			<table id="grid-table"></table>
			<div id="grid-pager"></div>
		</div>
		<%@ include file="../commonResource/jsp/head.jsp"%>

	<script type="text/javascript"> //考试状态轮询查询--发送心跳包返回数据
	var socket;  
	function webSocketOpen(){
			//开启轮询线程
	    if(typeof(WebSocket) == "undefined") {  
	        console.log(""+getLanguage("auto_2741")+"WebSocket");  
	    }else{  
	        console.log(""+getLanguage("auto_2742")+"WebSocket");  
	        	//实现化WebSocket对象，指定要连接的服务器地址与端口  建立连接  
				//使用用户名作为唯一标识
	              //socket = new WebSocket("ws://127.0.0.1:8080/mainFrame/otsSocket/"+Math.floor(Math.random()*1000));
	            //打开事件  
	            socket.onopen = function() {  
	                console.log("Socket "+getLanguage("auto_2743")+"");  
	                socket.send(""+getLanguage("auto_2744")+"" + location.href + new Date());  
	            };  
	            //获得消息事件  
	            socket.onmessage = function(msg) {  
	                console.log(msg.data);  
	                //发现消息进入    开始处理前端触发逻辑
	            };  
	            //关闭事件  
	            socket.onclose = function() {  
	                console.log("Socket"+getLanguage("auto_2745")+"");  
	            };  
	            //发生了错误事件  
	            socket.onerror = function() {  
	                alert("Socket"+getLanguage("auto_2746")+"");  
	                //此时可以尝试刷新页面
	            }  
	            //离开页面时，关闭socket
	            //jquery1.8中已经被废弃，3.0中已经移除
	            // $(window).unload(function(){  
	            //     socket.close();  
	            //});  
	    }
	}
	function timeout(){
		iTime++;
		console.log(iTime);
		var param = {  
				"ip":$("#filter_otsNodeip").val(),
	    		"otsNodeID":$("#filter_otsNode").val(),
	    		"projectName":$("#filter_projectName").val() ,
	    		"runShow":$("#filter_show").val(),
	    		"state":$("#filter_state").val(),
	    		"stationName":$("#filter_stationName").val(),
	    	};
		 //$('#grid-table').jqGrid("clearGridData");
		    $("#grid-table").jqGrid('appendPostData', param);
		    $("#grid-table").jqGrid('setGridParam', { 
		    	url:"/mainFrame/OtsWeb/queryHostList",
		    	datatype: 'json', 
		    	postData:param}).trigger('reloadGrid');
		    console.log(""+getLanguage("auto_2747")+"");
		if(atime){
			setTimeout(timeout,5000);
		}
	}
  function reload(){
		var param = {  
				"ip":$("#filter_otsNodeip").val(),
	    		"otsNodeID":$("#filter_otsNode").val(),
	    		"projectName":$("#filter_projectName").val() ,
	    		"runShow":$("#filter_show").val(),
	    		"state":$("#filter_state").val(),
	    		"stationName":$("#filter_stationName").val(),
	    	};
		 //$('#grid-table').jqGrid("clearGridData");
		    $("#grid-table").jqGrid('appendPostData', param);
		    $("#grid-table").jqGrid('setGridParam', { 
		    	url:"/mainFrame/OtsWeb/queryHostList",
		    	datatype: 'json', 
		    	postData:param}).trigger('reloadGrid');
  }
</script>
	<script type="text/javascript"> //数据查询
 //查询
 var iTime=0;
 var atime;
 //webSocketOpen();
 $("#query").click(function(){
	 	if(!$(".filter_needcheck").valid())//检查所有fliter_needcheck类型的元素
	 		{
	 		   console.log(""+getLanguage("auto_2748")+"");
	 		   return;
	 		}
	 	reload();
	 	    atime=true;
			if(iTime==0)
			{
		       //timeout();//执行timeout函数
			}else{
				iTime=0;
			}
	});
 $("#stop").click(function(){
	 if(!hasRight("2001_OTSmgr_14") )
		 return;
	 console.log("Stop");
	 atime=false;
	 iTime=0
	});
	//ots服务器选择初始化
	$(".filter_otsNode").click(function(){
		OpenselecteOTSNode(function(data){
			$("#filter_otsNode").val(data["name"]);
			$("#filter_otsNodeid").val(data["id"]);
			$("#filter_otsNodeip").val(data["ip"]);
		}, {"type":"all"});
	});
	$(".filter_projectName").click(function(){
		if(IsNull($("#filter_otsNodeip").val())== null)
			{
			return;
			}
		OpenselecteOTSProject(function(data){
			$("#filter_projectName").val(data["name"]);}, 
		    {"otsNodeid":$("#filter_otsNodeid").val()});
	});
	$("#clear").click(function(){
		console.log("clear");
		$(".filter_cell").val("");
	});
 </script>
	<script type="text/javascript"> //表格初始化
$(function(){
	console.log($(window).height()+"--"+$("#filterFrom").height())
	///状态表格初始化
	$("#grid-table").jqGrid({
						//url:"/mainFrame/OtsWeb/queryHostList"  ,
					    datatype: 'local',
					    mtype: 'post',
					    autowidth:true,
					    height:$(window).height()-$("form:first").height()-108,
						  postData: {
			                    "querycolumn": JSON.stringify(['id'
			                    	, 'group'
			                    	, 'projectName'
			                    	, 'subjectName'
			                    	, 'snapShot' 
			                    	, 'runningState' 
			                    	, 'runningSpeed' 
			                    	, 'runningTime' 
			                    	, 'examState' 
			                    	, 'useTime' 
			                    	, 'accidentRecord' 
			                    	, 'score'
			                    	, 'runningShow'
			                    	]), "idcolumn": "id","ip":$("#filter_otsNodeip").val()
			                },
						colNames:[ 'ID',
							'<spring:message code="2001_28"/>',
							'<spring:message code="2001_29"/>'	,
							'<spring:message code="2001_30"/>',
							'<spring:message code="2001_31"/>',
							'<spring:message code="2001_32"/>',
							'<spring:message code="2001_33"/>',
							'<spring:message code="2001_34"/>',
							'<spring:message code="2001_35"/>',
							'<spring:message code="2001_36"/>',
							'<spring:message code="2001_37"/>',
							'<spring:message code="2001_38"/>',
							'<spring:message code="2001_39"/>'],
						colModel:[
							{name:'id',index:"id",width:60,hidden:true,sortType:"int"  ,editable: true},
							{name:'group',index:"group",  width:100  }, 
							{name:'projectName',  width:100 },
							{name:'subjectName',  width:100  },
							{name:'snapShot',  width:100 } ,
							{name:'runningState',  width:100 },
							{name:'runningSpeed',  width:100 },
							{name:'runningTime',  width:100 },
							{name:'examState',  width:100 },
							{name:'useTime',  width:100 },
							{name:'accidentRecord',  width:100 },
							{name:'score',  width:100 },
							{name:'runningShow',  width:100 } 
						], 
						beforeSelectRow: function (rowid, e) {
							var $myGrid = $(this),
							i = $.jgrid.getCellIndex($(e.target).closest('td')[0]),
							cm = $myGrid.jqGrid('getGridParam', 'colModel');
							return (cm[i].name === 'cb');
							},
						onSelectRow:function(rowID){
							console.log(rowID);
						},
						loadui:"Disable",
						//rownumbers:true,
						viewrecords : true,
						rowNum:18,
						rowList:[10,20,30],
						pager : $("#grid-pager"),
						multiselect: true,
						loadComplete : function() {
							var table = this;
							setTimeout(function(){	 
							updatePagerIcons(table); 
							}, 0); 
						} 
					});
	$("#grid-table").jqGrid('navGrid', "#grid-pager" ,
			{ 	//navbar options
				edit: false,
				editicon : 'ace-icon fa fa-pencil blue',
				add: false,
				addicon : 'ace-icon fa fa-plus-circle purple',
				search:false,
				del: false,
				delicon : 'ace-icon fa fa-trash-o red',
				refresh: true,
				refreshicon : 'ace-icon fa fa-refresh green' 
	   		} 
	   	);
	  //$("#grid-table").jqGrid('setGridParam', { datatype: 'json' }).trigger('reloadGrid');
})
</script>
</body>
</html>
