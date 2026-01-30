<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
 <style>
	 #selecteQuestionDlg{
		display: flex;
		overflow: hidden;
	}
	#selecteQuestionDlg .selectInfoWrap{
		width: 250px;
		box-sizing: border-box;
		padding-left: 15px;
    	overflow: hidden;
	}
	#selecteQuestionDlg{
    	background-color: #ecf0f5;
    }
    #selecteQuestionDlg .ptype-wrap{
    	flex-direction: column;
    }
   #selecteQuestionDlg  .fd-wrap-filter-type{
   	    height: 100%;
	    width: 100%;
    	overflow: auto;
    	padding-left: 15px;
    }
    #selecteQuestionDlg .fd-wrap-filter-type .title{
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
    #selecteQuestionDlg .two-layout-right{
    	display: flex;
    	padding-top: 10px;
    }
	.dotl{
		display: flex;
		align-items: center;
		color: #7dd12a;
	}
	.dotl:hover{
		cursor: pointer;
	}
	.dot {
		display: inline-block;
		width: 5px;
		height: 5px;
		border-radius: 50%;
		background-color: rgba(112, 167, 58, 0.8);
		margin-right: 6px;
	}
	#titleparse{
		padding: 30px;
		width: 80vw;
		height: 80vh;
		overflow: auto;
	}
	#titleparse img{
		width: 100%;
		height: calc(80vh - 60px);
	}
	#titleparse video{
		width: 100%;
		height: calc(80vh - 60px);
	}
	#titleparse table{
		width: 100% !important;
    	height: calc(80vh - 60px) !important;
	}
 </style>
<div id="selecteQuestionDlg" class="row-fluid">
	<two-layout >
		<template  v-slot:left>
      		<div class="fd-wrap fd-wrap-filter-type">
   				<div class="diF ptype-wrap">
   					 <div class="title"><spring:message code="auto_1667"/></div>
	                 <div style="width: 100%; height: 99%; flex:1;">
	                    <div id="PositionTree_selecteQuestionDlg" style="margin-top: 10px; margin-left: 10px;">
	                    </div>
	                 </div>
   				</div> 
    		</div>
   		</template>
       	<template  v-slot:right> 
       		<div  id="selectQuestionWrapTable" style="flex: 1;">
				<div style="display: flex;flex-direction: column;">
					<div class="row-fluid" style="margin-bottom:10px">
						<div class="col-md-4 ">
							<label class="col-md-4 control-label no-padding-right" style="margin-top:5px">
								<spring:message code="auto_2195" />:
							</label>
							<div class="col-md-8">
								<input type="text" id="filter_name_repo" class="col-md-12 filter_cell filter_cell_repo" />
							</div>
						</div>
						<div class="col-md-4 ">
							<label class="col-md-4 control-label no-padding-right" style="margin-top:5px">
								<spring:message code="auto_1845" />:
							</label>
				
							<div class="col-md-8 pull-left">
								<select id="filter_type_repo" style="width: 100%">
				
									<option value="-1">
										<spring:message code="4000_08" />
									</option>
									<option value="SingleSelectQuestion">
										<spring:message code="4000_22" />
									</option>
									<option value="MultSelectQuestion">
										<spring:message code="4000_23" />
									</option>
									<option value="EssayQuestion">
										<spring:message code="4000_essayquestion" />
									</option>
				
								</select>
							</div>
						</div>
						<div class="col-md-4 ">
							<label class="col-md-4 control-label no-padding-right" style="margin-top:5px">
								<spring:message code="1000_TrainTag" />:
							</label>
				
							<div class="col-md-8 pull-left">
								<select id="filter_tag_repo" style="width: 100%">
				
									<option value="-1">
										<spring:message code="4000_08" />
									</option>
				
								</select>
							</div>
						</div>
					</div>
					<div class="row-fluid" style="margin-bottom:10px">
						<div class="col-md-12 ">
							<div class="btn-group pull-right">
								<button type='button' class="btn btn-sm btn-primary " id="query_questionRepository_dg">
									<spring:message code="0000_query" />
								</button>
								<button type='button' class="btn btn-sm btn-default " id="clear_questionRepository_dg">
									<spring:message code="0000_clear" />
								</button>
							</div>
						</div>
					</div>
				</div>
				<div class="row-fluid">
					<table id="selectQuestionTable"></table>
					<div id="selectQuestionPager"></div>
				</div>
			</div>

			


			<div class="selectInfoWrap" id="selectQuestionInfoWrap">
				<table-select-mode 
					 v-bind:bind ="bind" 
					 ref="selectListRef" 
					 v-bind:data="data" 
					 v-on:change-func="change" ></table-select-mode>
			</div>
   		</template>
   	</two-layou>
</div>

<div id="questionTitleDlg" style="display: none;">
	<div id="titleparse"></div>

</div>

<script type="text/javascript" language="javascript">

    var selectQuestionCallBack = null;
	var g_OpenselecteQuestionInner = false;
	var g_openSelectQuestion_canBack = true;
	var selectedRows ={}
	var question_Title = null
	var addRepoForPano = []

	// 隐藏分数和难度系数的类型
	var hiddenScoreTypes = ["forCourseInquiryresource", "forInquiryresource"];
	// 调查题目的类型
	var scoreingType = ["forNaire", "forCourseInquiryresource", "forInquiryresource"];
	// 初始化右侧选中栏
	var selectQuestionDom = new Vue({
		el: "#selecteQuestionDlg",
		data: {
			data: {},
			bind: "#selectQuestionTable",
		},
		methods: {
			change: function(data){
				
				this.data = Object.assign({}, data);
				selectedRows = Object.assign({}, data);
			}
		}
	})
	function initTreeType (type,treeType) {
		console.log('type,treeType,scoreingType',type,treeType,scoreingType);
		var rootId = (type=='forlevel'|| treeType =='forlevel') ? 'levelBankTree' : (scoreingType.indexOf(type) < 0 ? "800" :'801')
		$("#PositionTree_selecteQuestionDlg").jstree({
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
	          "plugins": ["themes", "json_data", "ui", "dnd"]
	     }).bind("select_node.jstree", function () {
	   		reload_Select_Question();
	    }).bind("load_node.jstree", function (e, data) {
	       	 data.inst.open_all(-1); 
	    });
	}
	function changeTitle(cellvalue){
		const clickOpen = "onclick=openTitleDlg('"+encodeURIComponent(cellvalue)+"')";
		const buttonf = "<span class='dotl'"+clickOpen+"><span class='dot'></span>" + getLanguage('auto_2008') + "</span>"
		const imgRegExp = /<img.*?src=['"](.*?)['"].*?>/g;
		const videoRegExp = /<video.*?src=['"](.*?)['"].*?><\/video>/g;
		const tableRegExp = /<table.*?><\/table>/g;
		cellvalue = cellvalue.replace('\\n', '')
		cellvalue = cellvalue.replace('&nbsp;', '')
		let str = ''
		if(imgRegExp.test(cellvalue)){
			str = '(' + getLanguage('x_0707') + ')'
		}
		if(videoRegExp.test(cellvalue)){
			str += '(' + getLanguage('x_0708') + ')'
		}
		if(tableRegExp.test(cellvalue)){
			str += '(' + getLanguage('x_0709') + ')'
		}
		if(str != ''){
			return buttonf
		}else{
			return cellvalue
		}
	}
    function openSelecteQuestionInner(callBack,param) {
    	g_openSelectQuestion_canBack;
        selectQuestionCallBack = callBack;
		var paramType = param["type"];
		
		selectedRows ={}
		addRepoForPano =[]
		cloneSelectedRow = param && param.oldSubjectList ? param.oldSubjectList : {};
		for (const key in cloneSelectedRow) {
			if (Object.hasOwnProperty.call(cloneSelectedRow, key)) {
				let element = cloneSelectedRow[key];
				if(element.title){
					element.title = changeTitle(element.title)
				}
				// 因为全景实训中存在自定义添加的题目，所以要特殊处理，在此过滤掉自定义的题目
				if(param?.parent === 'panoTrain'){
					if(element.qtype && element.tags){
						selectedRows[element.cloneSourceId] = element
					}else{
						addRepoForPano.push({
							id:element.cloneSourceId || key
						})
					}
				}else{
					selectedRows[element.cloneSourceId] = element
				}
			}
		}

        clearFilter();
        if(scoreingType.indexOf(paramType) < 0){
			if($("#filter_type_repo").get(0).length<6){
				$("#filter_type_repo").append("<option value='FillQuestion'>"+getLanguage("4000_35")+"</option>");
				$("#filter_type_repo").append("<option value='JudgeQuestion'>"+getLanguage("4000_judgeQuetion")+"</option>");
			}
		}else{
			$("#filter_type_repo").get(0)[5]=null;
			$("#filter_type_repo").get(0)[4]=null;
		}
		if(param.parent == "panoTrain"){
			$("#filter_type_repo").get(0)[4]=null;
			$("#filter_type_repo").get(0)[3]=null;
			param["type"] = 'forresource';
			param["panoType"] = 'forPanoTrain';
			g_OpenselecteQuestionInner = false
		}
		
        if (!g_OpenselecteQuestionInner) {
        	$("#clear_questionRepository_dg").click(function(){
        		
        		clearFilter();
        	})
        	// g_OpenselecteQuestionInner = true;
 			
 			$("#selectQuestionTable").jqGrid({
				url:param["url"],
				datatype: 'json',
				mtype: 'post',		 
				height: getClientHeight()/1.5-175,
				width: getClientWidth()/1.8,
				postData : {
					"querycolumn" : JSON.stringify([ 'id','code', "name","type","difficult",'tag',"score","sourse","dumplicate",'qttype']),
					"idcolumn" : "id",
					"type" : param["type"],
					"id":param["id"],//复制模块id
					"currentType":param["currentType"],
					"currentId":param["currentId"],//当前模块id
					"panoType":param["panoType"] ? param["panoType"] : "all",
				},
				colNames : [ 'ID',''+getLanguage('auto_638')+'',""+getLanguage("auto_2195")+"",""+getLanguage("0000_root")+"",""+getLanguage("auto_1852")+"",getLanguage("1000_TrainTag"),""+getLanguage("auto_992")+"",""+getLanguage("auto_1992")+"",""+getLanguage("auto_1463")+"",''+getLanguage('auto_1667')+''],
				colModel : [ {
							name : 'id',
							index : "id",
							hidden : true,
							sortType : "int",
							width : 0
						},
						{
							name : 'code',
						},
						{
							name : 'name',  
							editable: true,
							// formatter : trim
							formatter : function(cellvalue, options, rowObject) { 

								// const htmlRegex = /<\/?\w+((\s+\w+(\s*=\s*(?:".*?"|'.*?'|[\^'">\s]+))?)+\s*|\s*)\/?>/g; 
								const clickOpen = "onclick=openTitleDlg('"+encodeURIComponent(cellvalue)+"')";
								const buttonf = "<span class='dotl'"+clickOpen+"><span class='dot'></span>" + getLanguage('auto_2008') + "</span>"
								// return htmlRegex.test(cellvalue) ? buttonf :cellvalue 
								const imgRegExp = /<img.*?src=['"](.*?)['"].*?>/g;
								const videoRegExp = /<video.*?src=['"](.*?)['"].*?><\/video>/g;
								const tableRegExp = /<table.*?><\/table>/g;
								cellvalue = cellvalue.replace('\\n', '')
								cellvalue = cellvalue.replace('&nbsp;', '')
								let str = ''
								if(imgRegExp.test(cellvalue)){
									str = '(' + getLanguage('x_0707') + ')'
								}
								if(videoRegExp.test(cellvalue)){
									str += '(' + getLanguage('x_0708') + ')'
								}
								if(tableRegExp.test(cellvalue)){
									str += '(' + getLanguage('x_0709') + ')'
								}
								if(str != ''){
									return buttonf
								}else{
									return cellvalue
								}
							}
						},{
							name : 'type',
						},{
							name : 'difficult',formatter:'select',
							editoptions:{value:"Easy:"+getLanguage("4000_easy")+";General:"+getLanguage("4000_general")+";Difficult:"+getLanguage("4000_difficult")+""}
						},{
							name : 'tag',
							sortable:false,
						},{
							name : 'score',
						},{
							name : 'sourse',hidden : true,
						},{
							name : 'dumplicate',
							hidden : true,
						},{
							name : 'qttype'
						}],/* colModel */
				//toolbar: [true, "top"],
				viewrecords : true,
				rowNum:30,
				rowList:[30,50,100,500,1000,2000],
				sortname:"name",
				sortorder:'asc',
				pager : $("#selectQuestionPager"),
				multiselect: true,
				loadComplete : (data)=>{
					var table = this;
					setTimeout(function(){	 
						updatePagerIcons(table); 
					}, 0);
				},
				gridComplete: function() {
					for (const key in selectedRows) {
						$( "#selectQuestionTable").jqGrid("setSelection", selectedRows[key].cloneSourceId || selectedRows[key].id, false);
					}
					//!会执行两次，所以这里加一个延迟,解决右边项名称空白
					selectQuestionDom.change(selectedRows)
				},
				onSelectRow:function(rowid, status){
					selectQuestionDom.$refs.selectListRef.formatData( rowid, status);
					if(status){
						var rowData = $('#selectQuestionTable').jqGrid('getRowData', rowid);
						selectedRows[rowid] = rowData
					}else{
						delete selectedRows[rowid]
					}
					selectQuestionDom.change(selectedRows)
				},
				onSelectAll: function(aRowids, status) {
					selectQuestionDom.$refs.selectListRef.formatData(aRowids, status);
					let ids = []
					for (const key in selectedRows) {
						if (Object.hasOwnProperty.call(selectedRows, key)) {
							const element = selectedRows[key];
							ids.push(element.id)
						}
					}
					if(status){
						aRowids.forEach(item=>{
							if(ids.indexOf(item)==-1){
								let rowData = $('#selectQuestionTable').jqGrid('getRowData', item);
								selectedRows[item] = rowData
							}
						})
					}else{
						aRowids.forEach(item=>{
							delete selectedRows[item]
						})
					}
					selectQuestionDom.change(selectedRows)
				}
			});
			$("#selectQuestionTable").jqGrid('navGrid',"#selectQuestionPager",{
				edit : false,
				del : false,
				add : false,
				search : false,
				refresh : true,
				refreshicon : 'ace-icon fa fa-refresh green'
			});
        	
            $("#selecteQuestionDlg").dialog({
                autoOpen: false,
            	width:getClientWidth()/1.19,
            	height: getClientHeight()*0.8,//getClientHeight()/1.5 +260,
                title: ""+getLanguage("auto_2602")+"",
                modal: true,
                appendTo: "form",
                draggable: true,
                resizable: false,
                //show: 'fade',
                ////hide: 'fade',
                buttons:
                	[
                        {
                        	text:"<spring:message code='0000_ok'/>",
                            "class": "btn btn-primary btn-minier",
                            click: function () {
                                selectQuestionOK(param);
								if(param.parent == "panoTrain"){
									$(this).dialog("close");
								}
                            }
                        },/*button确定  */
         				{
                        	  text:"<spring:message code='0000_cancle'/>",
                            "class": "btn btn-default btn-minier",
                            click: function () {
                            	selectQuestionDom.data = {};
                                $(this).dialog("close");
                            }
                        }
                    ],/* 按钮 */
                close: function () {

                }
            });
        }
        selectQuestionDom.data = {};
		initTreeType(paramType,param?.treeType);
		queryQuestionTags();
        $("#PositionTree_selecteQuestionDlg").jstree("uncheck_all");
		$('#selectQuestionTable').jqGrid("clearGridData");
		var oSelectNode = $("#PositionTree_selecteQuestionDlg").jstree("get_selected");
        $("#selectQuestionTable").jqGrid('appendPostData',{
			"panoType": param['panoType'] ? param['panoType'] : "all",
			"type":param["type"],
			"id":param['id'],
			"currentId":param['currentId'],
			"filter" : $("#filter_type_repo").val(),
			"qttypeid": $(oSelectNode).data("id") || "",
			"currentType":param['currentType'],
			"name" : $("#filter_name_repo").val(),
			'tag':$("#filter_tag_repo").val(),
		});

        var flag = !!(hiddenScoreTypes.indexOf(param["type"]) != -1 );
		if(flag){
			$("#selectQuestionTable")
				.jqGrid('setGridParam', { datatype: 'json' })
				.hideCol("difficult")
				.hideCol("score")
				.setGridWidth(getClientWidth()/1.8)
				.trigger('reloadGrid');
		}else{
			$("#selectQuestionTable")
			.setGridWidth(getClientWidth()/1.8)
			.jqGrid('setGridParam', { datatype: 'json' })
			.showCol("difficult")
			.showCol("score")
			.setGridWidth(getClientWidth()/1.8)
			.trigger('reloadGrid');
		}
        $("#selecteQuestionDlg").dialog("open");
        return false;
    }
	$("#query_questionRepository_dg").click(function(){
		reload_Select_Question();
	})
	$("#clear_questionRepository_dg").click(function(){
		
		clearFilter();
	})
	function clearFilter(){
		$(".filter_cell_repo").val("");
		$("#filter_type_repo").val("-1");
		$("#filter_tag_repo").val("-1");
	}

	function openTitleDlg(e) {
		const container = document.getElementById('titleparse');
		container.innerHTML = decodeURIComponent(e);

		question_Title = $("#questionTitleDlg").dialog({
                autoOpen: false,
                width:'auto',
                title: getLanguage('x_0710'),
                modal: true,
                appendTo: "form",
                draggable: true,
                resizeable: true,
                close: function () {
                }
			});
		question_Title.dialog("open");
	}

    function selectQuestionOK(param) {  // 将选择的行打包json数组输出

    	if(g_openSelectQuestion_canBack){
    		g_openSelectQuestion_canBack = false;
    		// 一秒内不可重复点击
    		setTimeout(function() {
    			g_openSelectQuestion_canBack = true;
    		}, 1000)
    		var select = selectQuestionDom.$refs.selectListRef.getValue();
			if(select.length> 0){
				if(param && param.parent == "panoTrain"){
					let list = [...select,...addRepoForPano]
					selectQuestionCallBack(list, $("#selecteQuestionDlg") );
				}else{
					selectQuestionCallBack(select, $("#selecteQuestionDlg") );
				}
       		}else{ 
				if(param && param.parent == "panoTrain"){
					selectQuestionCallBack([])
				}
				
            	$("#selecteQuestionDlg").dialog("close");
       		}
    	} 
    }
    function reload_Select_Question(){
    	var oSelectNode = $("#PositionTree_selecteQuestionDlg").jstree("get_selected");
    	var param = {
    			"filter" : $("#filter_type_repo").val(),
    			"name" : $("#filter_name_repo").val(),
				"qttypeid": $(oSelectNode).data("id") || "",
				'tag':$("#filter_tag_repo").val(),
    		};
    		$('#selectQuestionTable').jqGrid("clearGridData");
    		$("#selectQuestionTable").jqGrid('appendPostData', param);
    		$("#selectQuestionTable").jqGrid('setGridParam', {
    			datatype : 'json'
    		}).trigger('reloadGrid');
    		
	}

	function queryQuestionTags() {

			var postParm = {
				src: "/mainFrame/CommonResource/queryDataDictionnaryItemsByNodeID",
				data: { 'brandNodeID': "TrainTagID" },
				callback: function (data) {

					var tagsList = [{ "label": "" + getLanguage("4000_08") + "", value: "-1" }];
					var modelList = data["oList"];

					$("#filter_tag_repo").empty();

					if (modelList && modelList.length != 0) {
						for (var i = 0; i < modelList.length; i++) {
							for (var i = 0; i < modelList.length; i++) {
								tagsList.push({
									"label": modelList[i].name,
									"value": modelList[i].id
								})
							}
						}
					}
					$.each(tagsList, function (n, v) {
						$("#filter_tag_repo").append("<option value='" + v.value + "'>" + v.label + " </option>");

					});
				},

			};
			PostRequestPlugin(postParm);
		}



</script>
