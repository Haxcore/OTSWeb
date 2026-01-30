<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title></title>
<%@ include file="../../commonResource/jsp/asynhead.jsp"%>
</head>
<body>
    <form></form>
    <div class="btn-group" id="operarea" style="margin: 14px">
		<button  type='button' class="btn btn-primary btn-sm" id="createRandomPaper">
			<spring:message code="auto_2182"/>
		</button>
		<button  type='button' class="btn btn-primary btn-sm" id="createFixPaper">
			<spring:message code="auto_2183"/>
		</button>
		<button  type='button' class="btn btn-primary btn-sm" id="createFromTemplate">
			<spring:message code="auto_2170"/>
		</button>
	</div>
	<table id="paperTable"></table>
	<div id="papernav"></div>
</body>
<script type="text/javascript">

var parentId =null;
var parentType = ''

g_docReady = (function(){
	parentId= GetRequest()["id"];
	parentType = GetRequest()["fromtype"];

	$("#paperTable").jqGrid({
		
			url : '/mainFrame/trainWeb/competition/queryPapers',
			datatype : 'json',
			mtype : 'post',
			height : 250,
			autowidth : true,
			postData : {
				"querycolumn" : JSON.stringify([ 'id', 'name','type','number', 'score','createBy','createTime',"operation","parentId"]),
				"idcolumn" : "id",
				"id":parentId
			},
			colNames : ['id',
					''+getLanguage('4000_42')+'',
					''+getLanguage('auto_2184')+'',
					''+getLanguage('auto_2185')+'',
					''+getLanguage('auto_1170')+'',
					''+getLanguage('4000_04')+'',
					''+getLanguage('4000_05')+'',
					''+getLanguage('4000_07')+'',
					""+getLanguage("auto_2186")+""
						],
			colModel : [
					{
						name : 'id',
						width : 60,
						editable : true,hidden:true
					},
					{
						name : 'name',
                        width : 200,
                        sortable: false
					},
					{
						name : 'type',
						width : 200,
						formatter:'select',
						editoptions:{value:"0:"+getLanguage("4000_37")+";1:"+getLanguage("4000_36")+""},
					},
					{
						name : 'number',
						width : 200
					},	{
						name : 'score',
						width : 200
					},	{
						name : 'create',
						width : 200
					},	{
						name : 'createtime',
						width : 200
					},
					{
						name : 'operation',
                        width : 200,
                        sortable: false,
						title:false,
						formatter : function(cellvalue,options, rowObject) {
					 
							var deleteFunc = "onclick=deletePaper(this)";
							var lookFunc = "onclick=openViewFunc(this)";
							var editFunc = "onclick=openEditFunc(this)";
							return  '<div class="btn-group" >' +
							"<button type='button'   class='btn btn-primary btn-sm'  " + editFunc+ " rowid= '" + options.rowId + "'"+"rowType='"+rowObject[2]+"'" +"parentId='"+rowObject[7]+"' >"+getLanguage("0000_title_edit")+"</button>"
							+"<button  type='button'  class='btn btn-primary btn-sm' parentId='" +rowObject[7] +"'"  + lookFunc + " rowid= '" + options.rowId + "' >"+getLanguage("auto_803")+"</button>"
							+"</div>"
						}
					},	{
						name : 'parentId',
						hidden:true,
						width : 100
					}],
			viewrecords : true,
			rowNum : 30,
			rowList : [ 30, 60,100 ],
			pager : $("#papernav"),
			multiselect : true,
			loadComplete : function() {
				var table = this;
				setTimeout(function() {
					updatePagerIcons(table);
				}, 0);
			}
		});
	$("#paperTable").jqGrid('navGrid',"#papernav",{ //navbar options
		
				edit : false,
				editicon : 'ace-icon fa fa-pencil blue',
				add : false,
				addicon : 'ace-icon fa fa-plus-circle purple',
				search : false,
				editfunc : function() {
					 
				},
				addfunc : function() {
					 
				},
				del : true,
				delfunc : function() {
					var $jqgried = $("#paperTable");
					var selectid = $jqgried.jqGrid(
							'getGridParam', 'selarrrow');
					if (selectid.length == 0) {
						return;
					}
					formatJqGridPage($jqgried)
					var param = {
						"ids" : JSON.stringify(selectid),
						"ownerid" :parentId
					};
					window.top.OpenConfirmDlg(""+getLanguage("auto_1630")+"", function(param){
						
						PostRequest( "/mainFrame/trainWeb/competition/deletePaper", function(data) {
	
							if (data["result"] == "success") {
								reload();

							} else {
								window.top.OpenMsgDlg(data["param"]);
							}
						}, param);
						
					}, param);
				},
				delicon : 'ace-icon fa fa-trash-o red',
				refresh : true,
				refreshicon : 'ace-icon fa fa-refresh green'
			});
	
	setJqgridWidthAutoAttr("paperTable", "papernav");
	
	
	$(window).resize(function() {
		$(window).unbind("onresize");
		resizeGirdHeight("paperTable", 40);
		$(window).bind("onresize", this);
	});
	var ptype;
	/* 点击事件 */
	$("#createRandomPaper").click(function(){
		if(!!parseInt(sessionStorage.getItem("competitionPubState"))){
			window.top.OpenMsgDlg(""+getLanguage("auto_1807")+"");
			return;
		};
		ShowLoading();
		window.location.href="../ExaminationPageFolder/examinationPaperSetting.jsp?parentId="+parentId
				+"&type="+"forCompetition"
				+"&isRandom="+"0"
				+"&pState="+"0"
				+"&init="+"init"
				+"&fromPageType="+parentType;
		
	})
	$("#createFixPaper").click(function(){
		if(!!parseInt(sessionStorage.getItem("competitionPubState"))){
			
			window.top.OpenMsgDlg(""+getLanguage("auto_1807")+"");
			return;
		};
		window.location.href="../ExaminationPageFolder/examinationPaperSetting.jsp?parentId="+parentId
		+"&type="+"forCompetition"
		+"&pState="+"0"
		+"&isRandom="+"1"
		+"&init="+"init";
		
	})
	
	$("#createFromTemplate").click(function(){
	    if(!!parseInt(sessionStorage.getItem("competitionPubState"))){
			window.top.OpenMsgDlg(getLanguage("auto_1807"));
			return;
		}
			
			//打开对话框，从试卷模板中选择,添加到考试中,跳转到试卷设置页面（当做固定试卷进行配置）
			 window.top.OpenSelectPaperTemplate(function(ret){
				 
				 if(ret.lenght == 0){
					 return;
				 }
					 
				 var param = {
							"paperId" : ret ["id"],
							"parentId":parentId,
							"type":"forCompetition"
						};
				  console.log("param",param);

				  PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/addExaminationPager",function(data){						  
					  
					  if (data["result"] !="Failed") {
						  
						  window.location.href="../ExaminationPageFolder/examinationPaperSetting.jsp?parentId="+param.parentId
							+"&type="+"forCompetition"
							+"&paperId="+data.paperId
							+"&pState="+"0"
							+"&isRandom="+"1";
						  
						  
						} else {
							window.top.OpenMsgDlg(getLanguage("z_0057"));
						}
					  
				  },param); 
				 
			 },{"isMult":"0"});
			 

		});
	
	if(!parentType){
		parent.resizePage4Pageframe();
	}else{
		let clientWidth = document.documentElement.clientWidth
		let clientHeight = document.documentElement.clientHeight
		$("#paperTable").setGridWidth(clientWidth-30);
		$("#paperTable").setGridHeight(clientHeight/1.3);
	}
});

function deletePaper(target){
	if(!!parseInt(sessionStorage.getItem("competitionPubState"))){
		
		window.top.OpenMsgDlg(""+getLanguage("auto_1807")+"");
		return;
	};
	var param={"id":$(target).attr("rowid")}
	window.top.OpenConfirmDlg(""+getLanguage("auto_1630")+"", function(param){
		PostRequest(
				"/mainFrame/trainWeb/Course/deletePaper",
				function(data) {

					if (data["result"] == "success") {
					 	 reload();

					} else {
						window.top.OpenMsgDlg(data["param"]);
					}
				}, param);
		
	}, param);
}
function openViewFunc(target){
	 
	var param = {
			"id" : $(target).attr("rowid"),
			"parentId":parentId,
			"rootId":parentId,
			"type":"forCompetition"
		};
		window.top.openExaminationView(param);
	
}
function openEditFunc(target){
 
/* 	if(!!parseInt(sessionStorage.getItem("competitionPubState"))){
		
		window.top.OpenMsgDlg(""+getLanguage("auto_1807")+"");
		return;
	}; */
	var isRandom=0;
	if($(target).attr("rowType")=="0"){
		
		isRandom=0;
		
	}else{
		
		isRandom=1;
		
	}
	window.location.href="../ExaminationPageFolder/examinationPaperSetting.jsp?parentId="+parentId
	+"&type="+"forCompetition"
	+"&paperId="+$(target).attr("rowid")
	+"&pState="+"0"
	+"&isRandom="+isRandom;
}
function reload(){
	$("#paperTable").trigger('reloadGrid');
}
</script>
</html>
