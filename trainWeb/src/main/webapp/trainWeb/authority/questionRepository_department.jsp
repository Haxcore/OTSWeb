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
    html, body, form, #pagesWrap{
    	height: 100%
    }
    #pagesWrap{
    	background-color: #ecf0f5;
    }
    .ptype-wrap{
    	flex-direction: column;
    	height: 100%;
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
	.form-group > div[class*="col-"] {
		margin-bottom: 10px;
	}
	.form-group > div[class*="col-"] {
		margin-bottom: 10px;
	}
	.el-form-item{
		margin-bottom: 22px !important;
	}
	.el-form-item__label{
		width: 100px;
	}
	.el-form-item__content{
		margin-left: 100px;
	}
	.el-input{
		width: 45% !important;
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
	<script type="text/javascript" src="../inductionTrain/dialogUtil.js" ></script>
	<div id="pagesWrap">
		<two-layout v-on:resize-func = "resize">
			<template  v-slot:left>
	      		<div class="fd-wrap fd-wrap-filter-type">
	   				<div class="diF ptype-wrap">
	   					 <div class="title">{{x_0275}}</div>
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
				<table id="repoAuth-table"></table>
				<div id="repoAuth-pager"></div>
	   		</template>
	   	</two-layout>
		<template> 
			<div id="createDlg">
				<div v-if="repoSet.isCreate">
					<label>{{auto_2304}}</label>
					<textarea @click="choiceRepo" v-model="repoSet.currentRepo.name" :placeholder='clickselect' readonly="readonly" style="width:100%"></textarea>
				</div>
				<div>
					<label>{{x_0276}}</label>
					<textarea @click="choiceQuarts" v-model="repoSet.currentQuarts.name" :placeholder='clickselect' readonly="readonly" style="width:100%"></textarea>
				</div>
			</div>
		</template>
	  </div>
	</form>
	<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
	<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" /> 
</body>
<style>
	.el-dialog__header{
		background: #eff3f8;
	}
	.el-dialog__footer{
		background: #eff3f8;
	}
</style>
<script type="text/javascript">
var g_sortname = "";
var g_sortorder = "";
var g_rows = 10;
var LayoutRepo = null;
//返回处理函数
function callback(data) {
	//解决没有返回数据时data为undenifiend
    if(IsNull(data)){
        return;
    }
    if (data["result"] == "success") {
        $("#repoAuth-table").trigger("reloadGrid");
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
        PostRequest("",callback, param);
     }, param);
}

//初始化
(function() {	 
	// 初始化两侧兰栏
	LayoutRepo = new Vue({
       	el: "#pagesWrap",
       	data: function() {
       		return {
       			configData: [
					{
						type: "text", 
						label: '' + getLanguage("y_0110") + '',
						key: "name",
						placeholder: ""+getLanguage("auto_2531")+""
					},
				],
				filterData: {},
				selNode:"",
				typeState:false,
				repoSet:{
					id:"",
					did:"",
					isCreate:true,
					isExtend:true,
					currentRepo:{
						name:"",
						ids:[]
					},
					currentQuarts:{
						name:"",
						ids:[]
					},
				},
				rules: { 
                    "currentRepo.name": [
                        { required: true, message: getLanguage("0000_required"), trigger: 'change'}
                    ]
                },
                x_0275: getLanguage('x_0275'),
                x_0276: getLanguage('x_0276'),
                auto_2304: getLanguage('auto_2304'),
                clickselect: getLanguage('0000_clickselect')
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
			clear:function(){
				Object.assign(this.repoSet,this.$options.data().repoSet);
			},
       		createRepo:function(){
				if(!LayoutRepo.selNode){
					return OpenMsgDlg(getLanguage("auto_1220"));
				}
				$("#createDlg").dialog("option","title",getLanguage("0000_title_add"));
				this.clear();
				this.repoSet.isCreate=true;
				LayoutRepo.repoSet.did=this.selNode;
       			//选择题库
				$("#createDlg").dialog("open");
       		},
			editRepo:function(id){
				const _this=this;
				PostRequest( "/mainFrame/trainWeb/selRepository_DepartInfo", function (data) {
					if (data.param) {
						OpenMsgDlg(data.param)
						return;
					}
					_this.repoSet={..._this.repoSet,...data};
					_this.repoSet.isCreate=false;
					$("#createDlg").dialog("option","title",getLanguage("0000_title_edit"));
					$("#createDlg").dialog("open");
				},{id:id});
			},
       		enterRepo:function(){
       			//创建确认后调用
				const _this=this;
				if(this.repoSet.currentRepo.ids&&this.repoSet.currentRepo.ids.length==0){
					OpenMsgDlg(getLanguage("x_0277"));
					return;
				}
				PostRequest( "/mainFrame/trainWeb/updateRepository_Departs", function (data) {
						if (data.param) {
							OpenMsgDlg(data.param)
							return;
						}
						//_this.$refs["repoSet"].resetFields();
						$("#createDlg").dialog("close");
						reload();
					},{id:LayoutRepo.repoSet.did,param:JSON.stringify(_this.repoSet)});
       		},
			choiceRepo:function(){
       			//选择题库
				const _this=this;
				window.parent.selecteRepoInner((res)=>{
					let ids=[];
					let name=[];
					res.forEach(e=>{
						ids.push(e.id);
						name.push(e.name);
					})
					debugger;
					_this.repoSet.currentRepo.ids=ids;
					_this.repoSet.currentRepo.name=name.toString();
				});
       		},
			choiceQuarts:function(){
				const _this=this;
				top.window.OpenselecteQuarters(function(res) {
					let ids=[];
					let name=[];
					res.forEach(e=>{
						ids.push(e.id);
						name.push(e.name);
					})
					debugger;
					_this.repoSet.currentQuarts.ids=ids;
					_this.repoSet.currentQuarts.name=name.toString();
				 }, {"isMult":"1","depid":_this.repoSet.did});
			},
			refreshTree:function(){
				$("#PositionTree").jstree("refresh", -1);
			},
			deleteItem:function(ids){

				top.parent.OpenConfirmDlg(""+getLanguage("auto_2289")+"?", ()=>{
					PostRequest("/mainFrame/trainWeb/delRepository_Departs", (data)=>{
							if(data.param){
								return;
							}
							reload();
					}, {"ids" :JSON.stringify(ids)});

				});
			},
       	},
       	mounted: function() {
       		initTreeType();
			initDllg();
       	}
     })
	 function initDllg(){
		//培训添加窗口
		$("#createDlg").dialog({
			closeText : ""+getLanguage("0000_close")+"",
			autoOpen : false,
			width : 600,
			modal : true,
			appendTo : "form",
			resizable : true,
			title : getLanguage("0000_title_add"),
			buttons : [ {
				text : "<spring:message code='0000_ok'/>",
				"class" : "btn btn-primary btn-minier",
				click : function() { 
					LayoutRepo.enterRepo();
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
		var menuitems = {};
		menuitems["create"] = null;
		menuitems["rename"] = null;
		menuitems["remove"] = null;
		menuitems["ccp"] = null;
		menuitems["reflashtree"] = {
			"separator_before" : false,
			"separator_after" : true,
			"label" : ""+getLanguage("3000_47")+"",
			"icon" : "images/jstreeicon/door.png",
			"action" : function(obj) {
				LayoutRepo.refreshTree();
			}
		};
		$("#PositionTree").jstree({
	        "json_data":{
	            "ajax": {
					"type" : "post",
					"url" : "/mainFrame/Organize/queryDepartment",
					"dataType" : "json",
					"data" : {
						"filter" : "all",
						"needcode" : true,
						"token":sGet("token")
					}
	               }
	            },
			    "contextmenu" : {
							select_node : true,
							items : menuitems
				},
	            "themes":{
	               "theme": "apple"
	            },
	            "plugins": ["themes", "json_data", "ui","contextmenu" ]
	     }).bind("select_node.jstree", function () {
	   	   var oSelectNode = $("#PositionTree").jstree("get_selected");
		   LayoutRepo.selNode=oSelectNode.data("id");
	   	   reload();
	    }).bind("load_node.jstree", function (e, data) {
	       	 data.inst.open_all(-1); 
	    });
	}
	$("#repoAuth-table").jqGrid({
					url : '/mainFrame/trainWeb/selRepository_Departs',
					datatype : 'local',
					mtype : 'post',
					height : 250,
					autowidth : true,
					postData : {
						"querycolumn" : JSON.stringify([ 'id','name','departName','quarts','create',"operation"]),
						"idcolumn" : "id",
					},
					colNames : ['id',
							''+getLanguage('4000_42')+'',
							getLanguage('3000_36'),
							getLanguage('x_0278'),
							''+getLanguage('4000_04')+'',
							''+getLanguage('4000_07')+'',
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
								editable : false
							},
							{
								name : 'departName',
								width : 200,
								editable : false
							},{
								name : 'quarts',
								width : 200,
								formatter : function(cellvalue,options, rowObject) {
									if(cellvalue){
										return cellvalue.name.toString();
									}
									return "";
                            	},
								editable : false
							},{
								name : 'create',
								width : 200,
								editable : false
							},
							{
								name : 'operation',
								width : 200,
								title:false,
								formatter : function(cellvalue,options, rowObject) {

									const create = "onclick=editRepoAuth(this)";
									const del = "onclick=deleteRepoAuth(this)";
									let content='<div class="btn-group" >' 
													+ "<button class='btn btn-primary btn-sm' rowid= '" + options.rowId + "' type= '"+rowObject[2]+ "' "
														+ create + " >" + ' ' + getLanguage('0000_title_edit') + ' '
													+"</button>"
													+ "<button class='btn btn-primary btn-sm' rowid= '" + options.rowId + "' type= '"+rowObject[2]+ "' "
														+ del + " >" + ' ' + getLanguage('0000_title_del') + ' '
													+"</button>"
											+"</div>";
									return content;
								},
								editable : false
							}],
					pager : $("#repoAuth-pager"),
					viewrecords : true,
					rowNum : 30,
					rowList : [ 30, 50, 100 ],
					sortname : "name",
					sortorder : 'asc',
					multiselect : true,
					loadComplete : function() {
						var table = this;
						setTimeout(function() {
							updatePagerIcons(table);
						}, 0);
						window.parent.resizeframe && window.parent.resizeframe();
					},
					beforeSelectRow : function(rowid, e) {
						var $myGrid = $(this), i = $.jgrid
								.getCellIndex($(e.target).closest('td')[0]), cm = $myGrid
								.jqGrid('getGridParam', 'colModel');
						return (cm[i].name !== 'operation');
					},
					gridComplete: function () {
						 g_rows = this.p.rowNum;
		                 g_sortname = this.p.sortname;
		                 g_sortorder = this.p.sortorder;
		            }
				});
	//培训列表初始化
	$("#repoAuth-table").jqGrid('navGrid',"#repoAuth-pager",
	{	
		edit : false,
		del :true,
		add : true,
		addfunc:function(){

			LayoutRepo.createRepo();
		},
		search : false,
		delfunc : function() {
			
			var selectid =$("#repoAuth-table").jqGrid('getGridParam', 'selarrrow');
			if (selectid.length == 0) {
				OpenMsgDlg( getLanguage("auto_2671")  );
				return;
			}
			LayoutRepo.deleteItem(selectid);
		},
		delicon : 'ace-icon fa fa-trash-o red',
		refresh : true,
		refreshicon : 'ace-icon fa fa-refresh green'
	});
	//setJqgridWidthAutoAttr("repoAuth-table", "induct-pager");
	
	reload();

    resizeGirdHeight("repoAuth-table");	
	})(); 
	//重新加载
	function reload() {
		$('#repoAuth-table').jqGrid("clearGridData");
		$("#repoAuth-table").jqGrid('appendPostData', {'filterData':JSON.stringify(LayoutRepo.filterData),'id':LayoutRepo.selNode});
		$("#repoAuth-table").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid');

	}
	function createContent(){
			alert(getLanguage('4000_11'));
	}
	function copyFromTemp(target){

		console.log("复制");
		window.parent.OpenselecteCourseTemplate(function(ret){
				//!复制选中的模板到复制表单中
				PostRequest( "/mainFrame/Repoion/addRepoionSystemContent", function (data) {
					if (data.param) {
						OpenMsgDlg(data.param)
						return;
					}
					reload();
				},{id:$(target).attr("rowid"),type:LayoutRepo.content.type,content:ret});
		},{isMult:"0"});
	}
	const enderContent=(target)=>{
		debugger;
		const id=$(target).attr("contentID");
		const type=$(target).attr("type");
		const name=$(target).attr("name");
		LayoutRepo.enderTrainContent({id:id,type:type,name:name});
	}
	//删除
	function deleteRepoAuth(target){

		LayoutRepo.deleteItem([$(target).attr("rowid")]);
	}
	//编辑
	function editRepoAuth(target){
		
		LayoutRepo.editRepo($(target).attr("rowid"));
	}
</script>
</html>
