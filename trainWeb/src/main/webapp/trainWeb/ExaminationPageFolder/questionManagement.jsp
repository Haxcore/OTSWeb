<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title></title>
<link rel="stylesheet" href="/mainFrame/commonResource/css/inputFile.css">
<style>
	/* html .ui-jqgrid .ui-jqgrid-bdiv{
       overflow-x: hidden;
    } */
    html, body, form, #pagesWrap{
    	height: 100%
    }
    #pagesWrap{
    	background-color: #ecf0f5;
    }
    .ptype-wrap{
    	flex-direction: column;
    	height: 98%;
    }
    .ptype-wrap .treeWrap::-webkit-scrollbar{
    	width: 6px;
    	height: 6px;
    }
    .fd-wrap-filter-type{
   	    height: 100%;
	    width: 100%;
    	overflow: hidden;
    	padding-left: 15px;
    }
    .fd-wrap-filter-type .title{
    	display: block;
	    width: 100%;
	    padding: 0;
	    margin-bottom: 20px;
	    font-size: 21px;
	    line-height: inherit;
	    color: #333333;
	    border: 0;
	    border-bottom: 1px solid #e5e5e5;
	    padding-top: 15px;
	}
	.jstree-clicked {
		background:#beebff !important; 
		border:1px solid #99defd !important; 
		padding:0 3px 0 1px !important; 
	}
</style>
</head>
<body>
	<form>
	<%@ include file="../../commonResource/jsp/head.jsp"%>
	<script type="text/javascript" src="/mainFrame/commonResource/js/vueComponent/FilterFormGroup.js" ></script>
	<div id="pagesWrap">
		<two-layout v-on:resize-func = "resize">
			<template  v-slot:left>
	      		<div class="fd-wrap fd-wrap-filter-type">
	   				<div class="diF ptype-wrap">
	   					 <div class="title"><spring:message code="auto_1667"/></div>
		                 <div style="width: 100%; height: 99%; overflow: auto; flex:1;" class="treeWrap">
		                    <div id="PositionTree" style="margin-top: 10px; margin-left: 10px;">
		                    </div>
		                 </div>
	   				</div> 
	    		</div>
	   		</template>
	       	<template  v-slot:right> 
	       		<div id="filter" class="row-fluid container-fluid  form-horizontal">
					<filter-form-gronp :config="configData" @search="filterSearch"></filter-form-gronp>
				</div>
				<div class="btn-group" id="operarea" style="margin-left: 10px">
					<button type='button' class="btn btn-primary btn-sm" id="addQuestion">
						<spring:message code="auto_2194"/></button>
					<button type='button' class="btn btn-primary btn-sm" id="addAIQuestion">
						<spring:message code="y_0259"/></button>
					<button type='button' class="btn btn-primary btn-sm"
						id="addQuestion_repository"><spring:message code="auto_2337"/></button>
					<button class="btn btn-primary btn-sm" type='button'
						id="inputQuestion"><spring:message code="auto_1525"/></button>
					<button class="btn btn-primary btn-sm" type='button'
						id="outputQuestion"><spring:message code="auto_1532"/></button>	
				</div>
				<table id="question-table"></table>
				<div id="question-pager"></div>
	   		</template>
	   	</two-layout>
	</div>
	
		
		<!-- /.modal -->
		
		<div id="contenthidden" style="display: none"></div>
		<div id="inputQuestionsDlg" style="display: none">
			<table class=""
				style="border-collapse: separate; border-spacing: 0px 0px; width: 100%"
				cellspacing="10">
				<tr>
					<td>
						<div role="dialog" aria-modal="true" aria-label="<spring:message code='auto_1525'/>"
							class="el-dialog el-dialog-pt-0"
							style="width: 772px; height: 250px;">
							<div class="el-dialog__body">
								<section  style="height: 210px;">
									<div 
										class="h-100 mt-10 el-col el-col-23 el-col-offset-1">
										<div 
											class="el-steps el-step-groups el-steps--vertical">
											<div  class="el-step-group">
												<div  class="el-step is-vertical"
													style="flex-basis: 100%;">
													<div class="el-step__head is-finish">
														<div class="el-step__line" style="margin-right: 0px;">
															<i class="el-step__line-inner"
																style="transition-delay: 0ms; border-width: 1px; height: 100%;"></i>
														</div>
														<div class="el-step__icon is-text">

															<div class="el-step__icon-inner">1</div>
														</div>
													</div>
													<div class="el-step__main">
														<div class="el-step__title is-finish"></div>
														<div class="el-step__description is-finish"></div>
													</div>
												</div>
												<div  class="el-step-content ml-10">
													<p ><spring:message code="auto_2259"/></p>
													<a href="javascript:void(0)" id="alinkdownModule"
														class="mt-10 inlineBlock">
														<button type="button" id="down"
															class="el-button el-button--primary el-button--mini">
															<span> <spring:message code="auto_1527"/> </span>
														</button>
													</a>

												</div>
											</div>
											<div  class="el-step-group">
												<div  class="el-step is-vertical is-flex"
													style="flex-basis: 100%;">
													<div class="el-step__head is-finish">
														<div class="el-step__line">
															<i class="el-step__line-inner"> </i>
														</div>
														<div class="el-step__icon is-text">

															<div class="el-step__icon-inner">2</div>
														</div>
													</div>
													<div class="el-step__main">
														<div class="el-step__title is-finish"></div>
														<div class="el-step__description is-finish"></div>
													</div>
												</div>
												<div  class="el-step-content ml-10">
													<p ><spring:message code="auto_2260"/>xls<spring:message code="auto_1529"/>xlsx<spring:message code="auto_1530"/></p>
													<div  class="mt-10">
														<div tabindex="0" class="el-upload el-upload--text">
															<form method="post" enctype="multipart/form-data"
																id="eform">
																<button  type="button" id="choose" onclick="openLocalFile();"
																	class="el-button el-button--primary el-button--small">


																	<span><spring:message code="auto_1531"/></span>
																</button>
																<input type="file" name="fileData" id="chooseFile"
																	accept=".xls,.xlsx" class="el-upload__input">
															</form>
														</div>
														<ul class="el-upload-list el-upload-list--text"
															id="uploadList">
														</ul>
													</div>
												</div>
											</div>
										</div>
									</div>
								</section>
							</div>
						</div>
					</td>
				</tr>
			</table>
		</div>
	</form>
</body>
<script type="text/javascript">
var g_sortname = "";
var g_sortorder = "";
var g_rows = 10;
//var examinationId=sessionStorage.getItem("examinationId");
var type = null;
var treeType = null;
var parentId =null;
var pState = null;
var LayoutQuestion = null;
var scoringType = ["forexam", "forCourse", "forresource","forCompetition"]
var questionType = scoringType.indexOf(GetRequest()["type"]) > -1 ? [
	{label: '<spring:message code="4000_08" />', value: "-1"},
	{label: ""+getLanguage("4000_22")+"", value: "SingleSelectQuestion"},
	{label: ""+getLanguage("4000_23")+"", value: "MultSelectQuestion"},
	{label: ""+getLanguage("4000_35")+"", value: "FillQuestion"},
	{label: ""+getLanguage("4000_judgeQuetion")+"", value: "JudgeQuestion"},
	{label: ""+getLanguage("4000_essayquestion")+"", value: "EssayQuestion"},
]: [
	{label: '<spring:message code="4000_08" />', value: "-1"},
	{label: ""+getLanguage("4000_22")+"", value: "SingleSelectQuestion"},
	{label: ""+getLanguage("4000_23")+"", value: "MultSelectQuestion"},
	{label: ""+getLanguage("4000_essayquestion")+"", value: "EssayQuestion"},
]

//返回处理函数
function callback(data) {
	//解决没有返回数据时data为undenifiend
    if(IsNull(data)){
        return;
    }
    if (data["result"] == "success") {
        $("#question-table").trigger("reloadGrid");
    } else {
        OpenMsgDlg(data["param"]);
    }
}
//删除-向模态框传值
function openDeleteDlg(target) {
    if (GetRequest()["type"]=='forresource'&&!hasRight("2001_OTSmgr_47")  ) {
        OpenMsgDlg("<spring:message code='0000_permission'/>");
        return;
    }
    if (GetRequest()["type"]=='forInquiryresource'&&!hasRight("2001_OTSmgr_DelSurveyQuestion")  ) {
        OpenMsgDlg("<spring:message code='0000_permission'/>");
        return;
	}
	// if (GetRequest()["type"]=='forlevel' && !hasRight("_levelBank_delete_question") ) {
    //     OpenMsgDlg("<spring:message code='0000_permission'/>");
    //     return;
    // }
    var ids = [];
    ids.push($(target).attr("rowid"));
    var param = {
         "ids" :JSON.stringify(ids),//多选删除
         "type":type,
         "parentId":parentId
     };
     OpenConfirmDlg(""+getLanguage("auto_1994")+"", function(data){
        PostRequest("/mainFrame/trainWeb/deleteQuestion",callback, param);
     }, param);
}

//编辑-向模态框传值
function openUpdateDlg(target) {
   if (GetRequest()["type"]=='forresource'&&!hasRight("2001_OTSmgr_46")    ) {
       OpenMsgDlg("<spring:message code='0000_permission'/>");
       return;
   }
   if (GetRequest()["type"]=='forInquiryresource'&&!hasRight("2001_OTSmgr_EditSurveyQuestion")  ) {
        OpenMsgDlg("<spring:message code='0000_permission'/>");
        return;
	}
	// if (GetRequest()["type"]=='forlevel' && !hasRight("_levelBank_edit_question") ) {
    //     OpenMsgDlg("<spring:message code='0000_permission'/>");
    //     return;
    // }
    var questionParam = {
        "id" : $(target).attr("rowid"),
    };
    if (type == 'forInquiryresource') {
        questionParam["fortype"] = "forQuestionnaire";
	}
	// else if(type == 'forlevel'||treeType=='forlevel'){
    //     questionParam["fortype"] = "forlevel";
	// }
    PostRequest("/mainFrame/trainWeb/selectQuestionJsonDataById", function(data) { //获取后台题目json数组
        var fun = null;
        if (data["questiontype"] == "mulselectquestionexam") {
			fun = OpenmultSingleQuestionDlg;
			data.needpicked="1"
        }
        if (data["questiontype"] == "selectquestionexam") {
			fun = OpenSingleQuestionDlg;
			data.needpicked="1"
        }
        if (data["questiontype"] == "fillquestionexam") {
            fun = OpenFillQuestionDlg;
        }
        if (data["questiontype"] == "essayquestionexam") {

            fun = OpeneasyQuestionDlg;
        }
        if (data["questiontype"] == "judgequestionexam") {

            fun = OpenjudgeQuestionDlg;
        }

        fun(function(data) {
            if(data["questiontype"] === "essayquestionexam" || data["questiontype"] === "fillquestionexam"){
                data.filterTagText = filterHtmlTag(data.title);
            }
        
            var ajaxParam = {
                "data" : JSON.stringify(data),
                "parentId":parentId,
                "type":type
            };
            PostRequest("/mainFrame/trainWeb/updateRepositoryQuestion",
               function(data) {
                   if (data["result"] == "success") {
                       callback(data);
                   } else {
                       OpenMsgDlg(data["param"]);
                   }
               }, ajaxParam);
        }, data);
    }, questionParam);

};

function getExportQuestionsFileData() {
    //根据表格筛选导出
    OpenExportDlg(function(param){
        var filter = getfilterdata();       
        filter["sord"] = g_sortorder;
        filter["sidx"] = g_sortname;
        var url = "";
        if (param["type"] != "all") { 
            filter["rows"] =g_rows;
            filter["start"] =  param["start"] ;
            filter["end"] =  param["end"] ;
		}
		filter["expQuestionType"]=param["expQuestionType"];
        turnpage( "/mainFrame/trainWeb/exportQuestionsDataFile?id="+ parentId + "&type=" + type, filter);
    
    },{showQuestionType:true, showScoreTypeDsc:scoringType.indexOf(type) > -1});
}

function openLocalFile() {
    $("#chooseFile").trigger("click");			
}
function getfilterdata(){
	var oSelectNode = $("#PositionTree").jstree("get_selected");
	return  {
		"filter": LayoutQuestion.filterData.type || "-1",
		"name" : LayoutQuestion.filterData.name || "",
		"tag" : LayoutQuestion.filterData.tag || "-1",
		"differ" : LayoutQuestion.filterData.differ || "-1", 
		"qttypeid": $(oSelectNode).data("id") || "",
		"code": LayoutQuestion.filterData.code || "",
		"questiondesc" : LayoutQuestion.filterData.questiondesc || "",
		"questiontypeids": LayoutQuestion.filterData.qtypeids || ""
	};
}

//根据目标下拉框ID:targetID,数据类型:IDbrandNode,添加下拉框数据源
function getTagModelDropDownList(targetID,brandNode){      
	$("#"+targetID).empty();      //清空   
	
	var postParm={
			src:"/mainFrame/CommonResource/queryDataDictionnaryItemsByNodeID",
			data : { 'brandNodeID' : brandNode},
			callback:function(data) {	
				  var modelList = data["oList"];   		  
				  if(modelList && modelList.length != 0){   		
						var defaultOpt="<option value='-1'  selected='selected'><spring:message code='4000_08' /></option>";
						$("#"+targetID).append(defaultOpt);  
					  for(var i=0;i<modelList.length;i++){
	                     for(var i=0; i<modelList.length; i++){  
	                        var option="<option value="+modelList[i].id+">"+modelList[i].name+"</option>";  //动态添加数据  
	                        $("#"+targetID).append(option);  
	                    }  
				    } 
				  }
			},
			
	};
	PostRequestPlugin(postParm);	
}

(function() {	 
	// 初始化变量信息
	type = GetRequest()["type"];
  	parentId = typeof( GetRequest()["id"]) =='undefined'? "": GetRequest()["id"];
  	treeType= GetRequest()["treeType"];
	pState = parseInt(GetRequest()["pState"]);//考试发布状态
	
	console.error('type，treeType',type,treeType);

	// 初始化两侧兰栏
	LayoutQuestion = new Vue({
       	el: "#pagesWrap",
       	data: function() {
       		return {
       			configData: [
					{
						type: "text", // 标题
						label: getLanguage("auto_964")+":",
						key: "questiondesc",
						placeholder: ""
					},{
						type: "text", // 题目名称
						label: ""+getLanguage("auto_2195")+":",
						key: "name",
						placeholder: ""
					},{
						type: "text", // 编码
						label: getLanguage("auto_638")+":",
						key: "code",
						placeholder: ""
					},
					{	type: "select", // 类型
						label: ""+getLanguage("auto_2776")+"",
						key: "type",
						placeholder: "",
						defaultValue: "-1",
						options: questionType
					},
					{
						type: "multreeType", // 类别
						label: getLanguage("auto_1667")+":",
						key: "qtypes",
						typeids: "qtypeids",
						placeholder: getLanguage("0000_clickselect"),
						treeid: scoringType.indexOf(GetRequest()["type"]) > -1 ?"800":'801'
					}
				],
				filterData: {}
       		}
       	},
       	created: function() {
       		 var _this = this; 
       		 if(scoringType.indexOf(type) > -1){
       			_this.configData.push({
       				type: "select", // 难度
					label: ""+getLanguage("auto_2778")+"",
					key: "differ",
					placeholder: "",
					defaultValue: "-1",
					options: [
						{"label": '<spring:message code="4000_08" />', value: "-1"},
						{"label": ""+getLanguage("4000_easy")+"", value: "0"},
						{"label": ""+getLanguage("4000_general")+"", value: "1"},
						{"label": ""+getLanguage("4000_difficult")+"", value: "2"}
					]
       			})
       		 }
			_this.configData.push({
				type: "select", // 标签
				label: ""+getLanguage("auto_2777")+"",
				key: "tag",
				placeholder: "",
				defaultValue: "-1",
				options: [
					{"label": "<spring:message code='4000_08' />", value: "-1"}
				]
			})
			//! 417373 【培训资源】调查题库查询条件无法选择标签 
			let index = type == 'forInquiryresource' ? 5 : 6 
       		var newTags = Object.assign({}, _this.configData[index]);//注意这里的序号4和下面的序号4要对应
       		var postParm={
					src:"/mainFrame/CommonResource/queryDataDictionnaryItemsByNodeID",
					data : { 'brandNodeID' : "TrainTagID"},
					callback: function(data) {	
		     			var tagsList = [{"label": ""+getLanguage("4000_08")+"", value: "-1"}];
		     			var modelList = data["oList"];   		  
		    			if(modelList && modelList.length != 0){   		
		    				  for(var i=0;i<modelList.length;i++){
		                         for(var i=0; i<modelList.length; i++){  
		                       	  tagsList.push({
		                       		  "label": modelList[i].name,
		                       		  "value": modelList[i].id
		                       	  })
		                        }  
		    			    } 
		    			}
		    			newTags.options = tagsList;
		    			_this.$set(_this.configData, index, newTags);//序号4
		     		},
					
			};
			PostRequestPlugin(postParm);	
       	
       	},
       	methods: {
       		filterSearch: function (data) {
       			this.filterData = Object.assign({}, data);
       			reload();
       			
       		},
       		resize: function () {
       		}
       	},
       	mounted: function() {
       		initTreeType();
       	}
     })
	// 生成类别树
	function initTreeType() {
		// type: forInquiryresource 调查题目 forresource 计分题库 forlevel 等级认定题库 
		console.log('type treeType scoringType',type,treeType,scoringType);
		let rootId =  (scoringType.indexOf(type) > -1) ? "800" : "801";

		$("#PositionTree").jstree({
	        "json_data":{
	               "ajax": {
	               	 "type": "post",
	                   "url":  "/mainFrame/trainWeb/queryTypeTree",
	                   "dataType": "json" ,
	                   "data": {"rootid": rootId,"token":sGet("token")}
	               }
	           },
	           "themes":{
	               "theme": "apple"
	           },
	          "plugins": ["themes", "json_data", "ui"]
	     }).bind("select_node.jstree", function () {
	   	   var oSelectNode = $("#PositionTree").jstree("get_selected");
	   	       reload();
	    }).bind("load_node.jstree", function (e, data) {
	       	 data.inst.open_all(-1); 
	    });
	}
  	
	//标签下拉框数据
	// getTagModelDropDownList('filter_tag','TrainTagID');
	 $("#alinkdownModule").click(function() {
			$("#alinkdownModule").attr('href',"/mainFrame/trainWeb/downloadModule?type="+type);			
	 });
	 $("#chooseFile").on('change',function() {
		 var file=$("#chooseFile").val();
		 var fileName=getFileName(file);
		function getFileName(o){
			var pos=o.lastIndexOf("\\");
			return o.substring(pos+1);
		}			
		$("#uploadList").empty();
		$(	"<li tabindex='0' class='el-upload-list__item is-ready' id='showFileName'>"+												 
			  "<a class='el-upload-list__item-name'>"+
		      "<i class='el-icon-document'></i>"+
		      "<span >"+fileName+"</span> </a>"+													
		    "</li> ").appendTo($("#uploadList"));	
	 });
	 	 
	 
	$("#inputQuestion").click(function() {	
		if (GetRequest()["type"]=='forresource'&&!hasRight("_Train_Resource_SOCRE_IMPORT_QUESITON")  ) {
   			 OpenMsgDlg("<spring:message code='0000_permission'/>");
			 return;
		 }
		if (GetRequest()["type"]=='forInquiryresource'&&!hasRight("_Train_Resource_INQUIRE_IMPORT_QUESITON")  ) {
	   		 OpenMsgDlg("<spring:message code='0000_permission'/>");
			 return;
		 }
		// if (GetRequest()["type"]=='forlevel' && !hasRight("_levelBank_import_question") ) {
		// 	OpenMsgDlg("<spring:message code='0000_permission'/>");
		// 	return;
		// }
		$('#chooseFile').val('');
		$("#uploadList").empty();
		$("#inputQuestionsDlg").dialog("open");
      }); 
	
	$("#outputQuestion").click(function() {
		if (GetRequest()["type"]=='forresource'&&!hasRight("_Train_Resource_SOCRE_EXPORT_QUESITON")  ) {
   		   OpenMsgDlg("<spring:message code='0000_permission'/>");
		   return;
		 }
		if (GetRequest()["type"]=='forInquiryresource'&&!hasRight("_Train_Resource_INQUIRE_EXPORT_QUESITON")  ) {
	   		OpenMsgDlg("<spring:message code='0000_permission'/>");
			return;
		}
		// if (GetRequest()["type"]=='forlevel' && !hasRight("_levelBank_export_question") ) {
		// 	OpenMsgDlg("<spring:message code='0000_permission'/>");
		// 	return;
		// }
		getExportQuestionsFileData();
	});
	
	$("#inputQuestionsDlg").dialog({
		closeText : ""+getLanguage("0000_close")+"",
		autoOpen : false,
		width : 800,
		modal : true,
		appendTo : "form",
		resizable : true,
		//show: 'fade',
		////hide: 'fade',
		title : ""+getLanguage("auto_1525")+"",
		buttons : [ {
			text : "<spring:message code='0000_ok'/>",
			"class" : "btn btn-primary btn-minier questionManagenament-btn-ok",
			click : function() { 

				$(".questionManagenament-btn-ok").attr("disabled",true);

				if (IsNull($('#chooseFile').val())) {
					OpenMsgDlg(""+getLanguage("auto_1539")+"");
					$(".questionManagenament-btn-ok").removeAttr("disabled");
					return;
				}
				
				var file = document.querySelector('#chooseFile');
				var formData = new FormData();
				formData.append("fromFile", file.files[0]);
				if(typeof(parentId) !='undefined' ){ 
					formData.append("id", parentId);
				}
				formData.append("type", type);
				formData.append("token", sGet("token"));
				var postParm={
						src:"/mainFrame/trainWeb/importQuestionsDataFile",
						data:formData,
						callback:function(data) {
							
							$(".questionManagenament-btn-ok").removeAttr("disabled");
							
							if (data["result"] == 'Failed') {
								OpenBigMsgDlg(data["param"]);

							} else if (data["result"] == 'success') {
								reload();//刷新表格
								OpenMsgDlg(data["param"]);
							}
							
							$('#chooseFile').val('');
							$("#uploadList").empty();
						},
						processData : false, // jQuery不要去处理发送的数据
						contentType : false, // jQuery不要去设置Content-Type请求头
						
				};
				PostRequestPlugin(postParm);	
			}
		}, {
			text : "<spring:message code='0000_cancle'/>",
			"class" : "btn btn-default btn-minier",
			click : function() {
				$(this).dialog("close");
			}
		} ],
		close : function() {
		}
	}); 	
    
  	if (GetRequest()["type"] == 'forresource' || GetRequest()["type"] == 'forInquiryresource') {
		$("#addQuestion_repository").hide();
	}
	if (GetRequest()["type"] == 'forInquiryresource') {//调查题目隐藏难度筛选
		$("#div-differ-col").hide();
	}
	if(GetRequest()["type"] == 'forInquiryresource'){
		$('#addAIQuestion').hide()
	}
	if (GetRequest()["type"] != 'forInquiryresource') {
		tinymce.init({
			selector : '#contenthidden'
	
		});
	}	
	$('#addAIQuestion').click(function () {
		var oSelectNode = $("#PositionTree").jstree("get_selected");
		let typeId = $(oSelectNode).data("id") || ""
		openAIQuestionDlg(function() {
			reload();
		},{parentType:'forresource',typeId})
	})

	$("#addQuestion_repository").click(function() {

		var paramData = {
			"id" : parentId,
			"url" : "/mainFrame/trainWeb/selectRepositoryQuestion",
			"currentType" : type,
			"currentId" : parentId,
			"type": (type == "forexam" || type == "forCourse" ||"forCompetition") ? "forresource" : "forInquiryresource"
		};
		openSelecteQuestion(function(param,dlg) {

			var json = {
				"id" : parentId,
				"data" : JSON.stringify(param),
				"type" : type
			};

			PostRequest("/mainFrame/trainWeb/addQuestion_parentType",
				function(data) {

					if (data["result"] == 'Failed') {
						
						//提示重复的编号信息，弹出选择对话框，是否覆盖重复的编号
						coveredQuestionCodeFunc(data,"/mainFrame/trainWeb/addQuestion_parentType",json,function(){
							dlg.dialog("close");
							reload();	
						})								
					} else {
						dlg.dialog("close");
						reload();	
					}

				}, json);
		}, paramData)
	})

	var lastTotal = 0;
	var lastPage = 0;
	var lastRecords = 0;

	$("#question-table").jqGrid({
		url : "/mainFrame/trainWeb/selectRepositoryQuestion",
		datatype : 'local',/* local不加载数据 xml/json加载数据 */
		mtype : 'post',
		postData : {
			"querycolumn" : JSON.stringify([ 'id','code',"remark","name", "type", "difficult",'score','tag','qttype', 'topic']),
			"idcolumn" : "id",
			"id" : parentId,
			"type" : type
		},
		colNames : [ 'ID',""+getLanguage("auto_638")+"", getLanguage("auto_964"),""+getLanguage("auto_2195")+"", ""+getLanguage("0000_root")+"", ""+getLanguage("auto_1852")+"", ''+getLanguage('auto_992')+'',''+getLanguage('1000_TrainTag')+'', ""+getLanguage("auto_1667")+"", ""+getLanguage("4000_44")+"", ""+getLanguage("4000_07")+"" ],
		colModel : [
				{
					name : 'id',
					hidden : true,
					width : 0
				},
				{
					name : 'code',
				},
				{
					name : 'remark',
					sortable:false
				},
				{
					name : 'name', 
					editable: true,
					formatter : trim,
					classes: "tomit",
					sortable:false
				},
				{
					name : 'type',
				},
				{
					name : 'difficult',
					hidden:  (!IsNull(type) && type == 'forInquiryresource') ? true :false,
					formatter:'select',
					editoptions:{value:"Easy:"+getLanguage("4000_easy")+";General:"+getLanguage("4000_general")+";Difficult:"+getLanguage("4000_difficult")+""},
					formatter:function(cellvalue){
						return cellvalue =='Easy' ?"<span class='tableTag easy'>"+getLanguage("4000_easy")+"</span>":
						cellvalue =='General' ?"<span class='tableTag general'>"+getLanguage("4000_general")+"</span>"
						:"<span class='tableTag diffcult'>"+getLanguage("4000_difficult")+"</span>"
					}
				},{
					name : 'score',  hidden:  (!IsNull(type) && type == 'forInquiryresource') ? true :false
				},{
					name : 'tag',sortable:false,
					classes: "tomit"
				},{
					name : 'qttype',width : 80,
					classes: "tomit"
				},
				{
					name : 'topic',
					classes: "tomit"
				},
				{
					name : 'operation',
					sortable:false,
					title:false,
					width : 200,
					formatter : function(cellvalue, options,
							rowObject) {
						var delFunc = "onclick=openDeleteDlg(this)";
						var editFunc = "onclick=openUpdateDlg(this)";
						return "<div>"
								+ "<img style='cursor: pointer' src='../img/edit.png' _type='"+ rowObject[4]  +"'" + editFunc + " rowid= '" + options.rowId + "' >"+"</img>"
								+ "<img style='cursor: pointer;margin-left:10px' src='../img/delete.png' " + delFunc + " rowid= '" + options.rowId + "' >"+"</img></div>";

					}
				} ],

		pager : $("#question-pager"),
		viewrecords : true,
		rowNum : 30,
		rowList : [ 30, 50, 100, 1000 ],
		sortname : "code",
		sortorder : 'desc',
		multiselect : true,
		beforeRequest:function(){
			ShowLoading()
		},
		loadComplete : function(data) {
			console.log('loadComplete',data.page,data.total,data.records);
			
			if(data && !data.userdata && data.page) {
				console.log("data && data.records");
				HidenLoading()
				var total = data.total;
				var page = data.page;
				var records = data.records;
				if (total !== lastTotal || page !== lastPage || records !== lastRecords) {
					console.log("数据是当前加载的");
					HidenLoading()
				} else {
					console.log("数据是上次加载的");
				}
				lastTotal = total;
				lastPage = page;
				lastRecords = records;
			}

			var table = this;
			setTimeout(function() {
				updatePagerIcons(table);
			}, 0);
			window.parent.resizeframe && window.parent.resizeframe();
		},
		gridComplete: function () {
			g_rows = this.p.rowNum;
			g_sortname = this.p.sortname;
			g_sortorder = this.p.sortorder;
			
		},
	});

	$("#question-table").jqGrid('navGrid',"#question-pager",{	
			edit : false,
			del : (GetRequest()["type"] !='forresource' ||  hasRight("2001_OTSmgr_47")) 
					&& (GetRequest()["type"] !='forInquiryresource' ||  hasRight("2001_OTSmgr_DelSurveyQuestion"))
					 ,
			add : false,
			search : false,
			delfunc : function() {
				var $jqgried = $("#question-table");
				var selectid = $jqgried.jqGrid('getGridParam', 'selarrrow');
				if (selectid.length == 0) {
					OpenMsgDlg(getLanguage('x_0472'));
					return;
				}
				OpenConfirmDlg(""+getLanguage("auto_1994")+"", function(){
					/*  if(!!pState){
						OpenMsgDlg(""+getLanguage("auto_1807")+"");
						return;
					} */
					var param = {
						"ids" : JSON.stringify(selectid),
						"type":type,
						"parentId":parentId
					};
					PostRequest("/mainFrame/trainWeb/deleteQuestion",function(data) {
						if (data["result"] == 'Failed') {
							OpenMsgDlg(data["param"]);
						}
						reload();
					}, param);
				});
			},
			delicon : 'ace-icon fa fa-trash-o red',
			refresh : true,
			refreshicon : 'ace-icon fa fa-refresh green'
		});

	setJqgridWidthAutoAttr("question-table", "question-pager");

	$("#gbox_question-table .ui-jqgrid-view  .ui-jqgrid-bdiv").css("cssText", "min-height:300px");


	reload();
	$("#select").click(function() {
		//模糊搜索
		//PostRequest("selectTrainSpace",  callback, {"name":$("#selectFilterText").val()}); 
		$("#question-table").jqGrid('setGridParam', {
			datatype : 'json',
			postData : {
				"name" : $("#selectFilterText").val()
			}
		}).trigger('reloadGrid');
	})


	$.contextMenu({
	    trigger: 'left',
	    selector: '#addQuestion',
	    build: function ($trigger, e) {
	    	if (GetRequest()["type"]=='forresource'&& !hasRight("2001_OTSmgr_45") ) {
	    		 OpenMsgDlg("<spring:message code='0000_permission'/>");
				 return;
			}
	    	if (GetRequest()["type"]=='forInquiryresource'&& !hasRight("2001_OTSmgr_AddSurveyQuestion")) {
	      		 OpenMsgDlg("<spring:message code='0000_permission'/>");
	    		 return;
			 }
			// if (GetRequest()["type"]=='forlevel' && !hasRight("_levelBank_add_question") ) {
			// 	OpenMsgDlg("<spring:message code='0000_permission'/>");
			// 	return;
			// }
	    	var oSelectNode = $("#PositionTree").jstree("get_selected");
        	var itemsAry = {};
	        if(type == 'forInquiryresource'){ 
	    	   itemsAry["_6"] = { name: ""+getLanguage("4000_22")+""};
	    	   itemsAry["_7"] = { name: ""+getLanguage("4000_23")+""};
	    	   itemsAry["_8"] = { name: ""+getLanguage("4000_essayquestion")+""};
    	    }else{
	    	   itemsAry["_1"] = { name: ""+getLanguage("4000_22")+""};
	           itemsAry["_2"] = { name: ""+getLanguage("4000_23")+""};
	    	   	itemsAry["_3"] = { name: ""+getLanguage("4000_35")+""};
	    	   	itemsAry["_4"] = { name: ""+getLanguage("4000_judgeQuetion")+""};   
	    	    itemsAry["_5"] = { name: ""+getLanguage("4000_essayquestion")+""};
    	    }
	        var pttypeValue = {
        		qtype: $(oSelectNode).data("id") ?  $("#PositionTree").jstree("get_text", oSelectNode) : "",
        		qtypeid: $(oSelectNode).data("id") || "",
           	};
	        return {
	            callback: function (key, options) { 
	    			if(key == "_8"){
	    				var param =  {
	    					'topic':'',
    						"fortype":"forQuestionnaire",
    						"content":"",
    						"title":"",
   						};
	    				param = Object.assign(param,pttypeValue);
	                	OpeneasyQuestionDlg(function(param){
	                		var json = {
								"data" : JSON.stringify(param),
								"id":parentId,
								"type":type
							};
	                		PostRequest("/mainFrame/trainWeb/addRepositoryEssayQuestion",function(data) {
								callback(data);
							}, json);	
	                	},param);    
    				}
	    			if(key == "_7"){
	   					var param = { 
	   						'topic':'',
							'title':'',  
							"fortype":"forQuestionnaire",
			 				'pickAnswers':[],
							'strategy':0,
			 				"items":[
			 					{"no":"A","title":"","id":guidGenerator()},
			 					{"no":"B","title":"","id":guidGenerator()}
			 					,
			 					{"no":"C","title":"","id":guidGenerator()}
			 					,
			 					{"no":"D","title":"","id":guidGenerator()}
		 					],
		 					"minitems":"1",
		 					"maxitems":"4",
							"questiontype":'mulselectquestionexam',
			 			}
	   					param = Object.assign(param,pttypeValue);
	    				OpenmultSingleQuestionDlg(function(data) {
	    					var param = {
								"data" : JSON.stringify(data),
								"id":parentId,
								"type":type
							};
							PostRequest("/mainFrame/trainWeb/addRepositoryMultipleQuestion",function(data) {
								if (data["result"] == "success") {
									$("#question-table").trigger('reloadGrid');

								} else {
									OpenMsgDlg(data["param"]);
								}
							}, param);
						},param);
    				}
					if (key == "_6") {/* 单选题 */ 
						debugger
    			    	var param = {
    			    		'topic':'',
   							'title':'', 
   							'difficult':"0",
   							"fortype":"forQuestionnaire",
   							"tag":{
   								options: [],
   						        values: []
   						     }, 
   			 				"items":[
   			 					{"no":"A","title":"","id":guidGenerator()},
   			 					{"no":"B","title":"","id":guidGenerator()}
   			 					,
   			 					{"no":"C","title":"","id":guidGenerator()}
   			 					,
   			 					{"no":"D","title":"","id":guidGenerator()}
   		 					],
							"questiontype":"selectquestionexam",
   			 			}
						param = Object.assign(param,pttypeValue);
						
    				   OpenSingleQuestionDlg(function(param) {
							var json = {
								"data" : JSON.stringify(param),
								"id":parentId,
								"type":type
							};
	                		PostRequest("/mainFrame/trainWeb/addRepositorySingleQuestion", function(data) {
								callback(data);
							}, json);
						}, param);
    			   }
					if (key == "_1") {/* 单选题 */ 
						debugger
	                	var param={
	                		'topic':'',
	                		'title':'', 
    		 				"seen":true,
		 					"picked":'',
		 					"needpicked":"1",
		 					"type":0,
		 					"difficult":'0',
		 					"questiontype":'selectquestionexam',
    		 				"items":[/* 选项，内容，id */
    		 					{"no":"A","title":"","id":guidGenerator()},
    		 					{"no":"B","title":"","id":guidGenerator()},
    		 					{"no":"C","title":"","id":guidGenerator()},
    		 					{"no":"D","title":"","id":guidGenerator()}
							],
							// 'fortype' : (treeType=='forlevel'||type ==='forlevel' ) ? 'forlevel' : ''
					   };

						param = Object.assign(param,pttypeValue);

	                	OpenSingleQuestionDlg(function(param){
	                		console.log(JSON.stringify(param));
							var json = {
								"data" : JSON.stringify(param),
								"id":parentId,
								"type":type
							};
	                		PostRequest("/mainFrame/trainWeb/addRepositorySingleQuestion",function(data) {
								callback(data);
							}, json);
	                	},param);
	                }else if(key == "_2"){
	                	/* 多选题 */ 
	                	var param={
	                		'topic':'',
                			'title':'', 
    		 				"seen":true,
    		 				"difficult":'0',
		 					"pickedAnswers":[],
		 					"needpicked":"1",
		 					"type":1,
		 					"questiontype":'mulselectquestionexam',
							'strategy':0,
    		 				"items":[/* 选项，内容，id */
    		 					{"no":"A","title":"","id":guidGenerator()},
    		 					{"no":"B","title":"","id":guidGenerator()},
    		 					{"no":"C","title":"","id":guidGenerator()},
    		 					{"no":"D","title":"","id":guidGenerator()}
							],
							// 'fortype': (treeType=='forlevel'||type ==='forlevel' ) ? 'forlevel' : ''
	                	};
	                	param = Object.assign(param,pttypeValue);
	                	OpenmultSingleQuestionDlg(function(data) {
							let _param = {
								"data" : JSON.stringify(data),
								"id":parentId,
								"type":type
							};
							PostRequest("/mainFrame/trainWeb/addRepositoryMultipleQuestion", function(data) {
								if (data["result"] == "success") {
									$("#question-table").trigger('reloadGrid');

								} else {
									OpenMsgDlg(data["param"]);
								}
							}, _param);
						},param); /* 多选题 */
	                	/* 多选题 */
	                }else if(key == "_3"){
						/* 填空题 */
	                	var param = {
							'topic':'',
							"content":"",
							"answer":[],
							"difficult":"0",
							// 'fortype':(type == 'forlevel'||treeType=='forlevel') ? 'forlevel' :''
						};
	                	param = Object.assign(param,pttypeValue);
	                	OpenFillQuestionDlg(function(param){
	                		param.filterTagText = filterHtmlTag(param.title);
	                		var json = {
									"data" : JSON.stringify(param),
									"id":parentId,
									"type":type
								};
	                		PostRequest(
	                				"/mainFrame/trainWeb/addRepositoryFillQuestion",
									function(data) {
										callback(data);
									}, json);
	                		
	                	},param);
	                	  /* 填空题*/
	                }else if(key == "_4"){
	                	/* 判断题 */  /* 判断题*/
	                	
	                	var param = { 
							'topic':'',
							"isright":"1",
							"difficult":"0",
							// 'fortype':(type == 'forlevel'||treeType=='forlevel') ? 'forlevel' :''
						};
	                	param = Object.assign(param,pttypeValue);
	                	OpenjudgeQuestionDlg(function(param){
	                		var json = {
									"data" : JSON.stringify(param),
									"id":parentId,
									"type":type
								};
	                		PostRequest(
	                				"/mainFrame/trainWeb/addRepositoryJudgeQuestion",
									function(data) {
										callback(data);
									}, json);
	                		
	                	},param);   	
	                }else if(key == "_5"){
	                	/* 问答题 */  /* 问答题*/
	                	var param = { 
							'topic':'',
							"isright":"1",
							 "difficult":"0",
							//  'fortype':(type == 'forlevel'||treeType=='forlevel') ? 'forlevel' :''
						};
	                	param = Object.assign(param,pttypeValue);
	                	OpeneasyQuestionDlg(function(param){
	                		param.filterTagText = filterHtmlTag(param.title);
	                		var json = {
									"data" : JSON.stringify(param),
									"id":parentId,
									"type":type
								};
	                	
	                		PostRequest(
	                				"/mainFrame/trainWeb/addRepositoryEssayQuestion",
									function(data) {
										callback(data);
									}, json);
	                		
	                	},param);
	                	
	                }else if(key == "_6"){
	                	/* 材料题 */  /* 材料题*/
	                }else if(key == "_7"){
	                	/* 量标题 */  /* 量表题*/
	                }
	            },
	            items: itemsAry
	        };
	    }
	});

    if(typeof(parent.resizeQuestionManagementframe) != 'undefined'){
	    parent.resizeQuestionManagementframe();	
	}
    if(typeof(parent.resizeframe) != 'undefined'){
        parent.resizeframe();	
    }
    
    
})(); 
function reload() {
	var param =getfilterdata();
    $('#question-table').jqGrid("clearGridData");
    $("#question-table").jqGrid('appendPostData', param);
    $("#question-table").jqGrid('setGridParam', {
        datatype : 'json'
    }).trigger('reloadGrid');

}
</script>
</html>
