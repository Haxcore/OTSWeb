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
    	height: 95%;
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
					<button type='button' class="btn btn-primary btn-sm" @click="createPaper">
						<spring:message code="l_0010"/>
					</button>
				</div>
				<table id="paper-table"></table>
				<div id="paper-pager"></div>
	   		</template>
	   	</two-layout>
	   	<div id="paperDlg">
				  <el-form v-model="paperSet" >
				     <div class="container-fluid">
				   		<div class="form-group">
							<label class="control-label col-md-2"><spring:message code="4000_16"/>: </label> 
							<div class="col-md-10">
								<input class="form-control e-element required need_check" maxlength="20" 
									placeholder="<spring:message code='x_0443'/>" 
									id="pName" type="text" 
									v-model="paperSet.name"
									@keydown = handleInput
									></input>
							</div>
						</div>
						<div class="form-group">
							<label style="margin-top: 10px" class="control-label col-md-2"><spring:message code="0000_5"/>: </label> 
							<div style="margin-top: 10px" class="col-md-10">
								<input style="width: 100%; height: 50px" id="pProfile" v-model="paperSet.profile"></input>
							</div>
						</div>
						<!-- <div class="form-group">
							<label style="margin-top: 10px" class="control-label col-md-2"><spring:message code="4000_16"/>: </label> 
							<div style="margin-top: 10px" class="col-md-10">
								<input type="text" readonly  v-model="paperSet.classTypeName" class="form-control e-element required"  @click="choicePaperType"/>
							</div>
						</div>
						<div  class="form-group">
							<label class="control-label col-md-2"><spring:message code="auto_2263"/>: </label> 
							<div class="col-md-10">
								<input type="checkbox" id="pGroup" v-model="paperSet.autoGroup">
							</div>
						</div>  -->
					</div>
				  </el-form>
			</div>
	  </div>
	</form>
	<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
	<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" /> 
</body>
<script type="text/javascript">
var g_sortname = "";
var g_sortorder = "";
var g_rows = 10;
var LayoutPaper = null;
function resetValidator() {
	validateInit.resetForm();
	var errorDomArr = $(".has-error");
	errorDomArr.each(function() {
		$(this).removeClass("has-error");
	})
}
//返回处理函数
function callback(data) {
	//解决没有返回数据时data为undenifiend
    if(IsNull(data)){
        return;
    }
    if (data["result"] == "success") {
        $("#paper-table").trigger("reloadGrid");
    } else {
        OpenMsgDlg(data["param"]);
    }
}
//向模态框传值
function openDeleteDlg(target) {
    var ids = [];
    ids.push($(target).attr("rowid"));
    var param = {
         "ids" :JSON.stringify(ids),//多选删除
     };
     OpenConfirmDlg(""+getLanguage("auto_1994")+"", function(data){
        PostRequest("/mainFrame/trainWeb/deleteRepository",callback, param);
     }, param);
}

function getfilterdata(){
	var oSelectNode = $("#PositionTree").jstree("get_selected");
	return  {
		"paperName" : LayoutPaper.filterData.name || "",
		"paperCode" : LayoutPaper.filterData.pcode || "",
		"typeId":$(oSelectNode).data("id") || ""
	};
}
//初始化
(function() {	
	// 初始化两侧兰栏
	LayoutPaper = new Vue({
       	el: "#pagesWrap",
       	data: function() {
       		return {
       			configData: [
					{
						type: "text", //试卷名称
						label: ""+getLanguage("auto_2261")+"",
						key: "name",
						placeholder: ""+getLanguage("auto_2531")+""
					},
					{
						type: "text", //试卷名称
						label: ""+getLanguage("z_0441")+"",
						key: "pcode",
						placeholder: ""+getLanguage("z_0442")+""
					},
				],
				filterData: {},
				paperSet:{
					name:"",
					autoGroup:true,
					profile:"",
					classTypeId:"",
					classTypeName:""
				},  
			}
       	},
       	created: function() {
       		
       	},
       	methods: {
       		filterSearch: function (data) {
       			this.filterData = Object.assign({}, data);
       			reload();
       			
			},  
       		resize: function () {
			},
       		createPaper:function(){
				resetValidator()
       			$("#paperDlg").dialog("open");
       		},
       		choicePaperType:function(){
       			var _this=this;
       			OpenselectCommonTree(function(data) {
    				_this.paperSet.classTypeName = data.name || "";
    				_this.paperSet.classTypeId = data.id || "";
    			}, {
    				"url" : "/mainFrame/trainWeb/queryTypeTree",
    				"rootid" : "802"
    			});
       		},
       		enterPaper:function(){
				var _this=this;
				sessionStorage.setItem("paperBasic_paperId", "");
       			AddItem("trainWeb/paper/paperControl.jsp?paperName="
						+_this.paperSet.name
						+"&profile="+_this.paperSet.profile
						+"&typeId="+getfilterdata().typeId
						,_this.paperSet.name,false);
			   },
			   handleInput(e){
					let a = e.key.replace(/\s/g, "");//限制输入空格
					if (!a) { e.preventDefault(); }
			   }
       	},
       	mounted: function() {
       		initTreeType();
			initDlg();
			
       	}
     })
	function initDlg(){
		//培训添加窗口
		$("#paperDlg").dialog({
			closeText : ""+getLanguage("0000_close")+"",
			autoOpen : false,
			width : 800,
			modal : true,
			appendTo : "form",
			resizable : true,
			title : "<spring:message code='auto_2275'/>",
			buttons : [ {
				text : "<spring:message code='0000_ok'/>",
				"class" : "btn btn-primary btn-minier",
				click : function() { 
					if (!$(".need_check").valid()) {
						return;
					}
					
				    LayoutPaper.enterPaper();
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
	}
	//左边类别树初始化
	function initTreeType() {

		var rootId = "802";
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
  	

	$("#paper-table").jqGrid({
	url : '/mainFrame/trainWeb/queryPapersRepository',
	datatype : 'local',
	mtype : 'post',
	height : 250,
	autowidth : true,
	postData : {
		"querycolumn" : JSON.stringify([ 'id','code','name','type','number', 'score','create','createtime',"operation"]),
		"idcolumn" : "id",
	},
	colNames : ['id',
			''+getLanguage('auto_638')+'',
			''+getLanguage('4000_42')+'',
			''+getLanguage('auto_2184')+'',
			''+getLanguage('auto_2185')+'',
			''+getLanguage('auto_1170')+'',
			''+getLanguage('4000_04')+'',
			''+getLanguage('4000_05')+'',
			''+getLanguage('4000_07')+'',
			],
	colModel : [
			{
				name : 'id',
				width : 60,
				editable : true,hidden:true
			},
			{
				name : 'code',
				width : 60,
				editable : true,
			},
			{
				name : 'name',
				width : 200,
				editable : false
			},
			{
				name : 'type',
				width : 200,
				sortable: false,
				formatter:'select',
				editoptions:{value:"0:"+getLanguage("4000_37")+";1:"+getLanguage("4000_36")+""},
				editable : false
			},
			{
				name : 'number',
				width : 200,
				sortable: false,
				editable : false
			},	{
				name : 'score',
				width : 200,
				sortable: false,
				editable : false
			},	{
				name : 'create',
				width : 200,
				editable : false
			},	{
				name : 'createtime',
				width : 200,
				editable : false
			},
			{
				name : 'operation',
				width : 200,
				title:false,
				formatter : function(cellvalue,options, rowObject) {
				
					var deleteFunc = "onclick=deletePaper(this)";
					var lookFunc = "onclick=openViewFunc(this)";
					var editFunc = "onclick=openEditFunc(this)";
					return  '<div class="btn-group" >' +
					"<button type='button'   class='btn btn-primary btn-sm'  " + editFunc+ " rowid= '" + options.rowId + "'"+"rowType='"+rowObject[3]+"'" +"parentId='"+rowObject[8]+"' >"+getLanguage("0000_title_edit")+"</button>"
					+"<button  type='button'  class='btn btn-primary btn-sm' parentId='" +rowObject[8] +"'"  + lookFunc + " rowid= '" + options.rowId + "' >"+getLanguage("auto_803")+"</button>"
					+"</div>"
				},
				editable : false
			}],
	pager : $("#paper-pager"),
	viewrecords : true,
	rowNum : 30,
	rowList : [ 30, 50, 100 ],
	sortname : "createtime",
	sortorder : 'desc',
	multiselect : true,
	loadComplete : function() {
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
	}
});
	//试卷列表初始化
	$("#paper-table").jqGrid('navGrid',"#paper-pager",
	{	
		edit : false,
		del :true,
		add : false,
		search : false,
		delfunc : function() {
			 OpenConfirmDlg(""+getLanguage("auto_1994")+"", function(){
					 var $jqgried = $("#paper-table");
					 var selectid = $jqgried.jqGrid('getGridParam', 'selarrrow');
						if (selectid.length == 0) {
							return;
						}
						var param = {
							"ids" : JSON.stringify(selectid),
							"type":"forPaper"
						};
						PostRequest("/mainFrame/trainWeb/deleteRepositoryPaper",function(data) {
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
	//setJqgridWidthAutoAttr("paper-table", "paper-pager");
	
	reload();
	//搜索
	$("#select").click(function() {
		//模糊搜索
		$("#paper-table").jqGrid('setGridParam', {
			datatype : 'json',
			postData : {
				"name" : $("#selectFilterText").val()
			}
		}).trigger('reloadGrid');
	})

    resizeGirdHeight("paper-table");	
})(); 
//重新加载
function reload() {
    var param =getfilterdata();
    $('#paper-table').jqGrid("clearGridData");
    $("#paper-table").jqGrid('appendPostData', param);
    $("#paper-table").jqGrid('setGridParam', {
        datatype : 'json'
    }).trigger('reloadGrid');

}
//删除试卷
function deletePaper(target){
	var param={"id":$(target).attr("rowid")}
	OpenConfirmDlg(""+getLanguage("auto_1630")+"", function(param){
		PostRequest(
				"/mainFrame/trainWeb/Course/deletePaper",
				function(data) {

					if (data["result"] == "success") {
					 	 reload();

					} else {
						OpenMsgDlg(data["param"]);
					}
				}, param);
		
	}, param);
}
//预览
//预览试卷
function openViewFunc(target){
	var param = {
			"id" : $(target).attr("rowid"),
			"parentId":$(target).attr("rowid"),
			"rootId":$(target).attr("rowid"),
			"type":"forPaper"
		};
		window.top.openExaminationView(param);
}
//编辑试卷
function openEditFunc(target){
	 	debugger;
		AddItem("trainWeb/paper/paperControl.jsp?paperId="+$(target).attr("rowid"),getLanguage("l_0011"),false);
	}
</script>
</html>
