<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<script type="text/javascript" src="/mainFrame/commonResource/js/vueComponent/TwoLayout.js"></script>
<div id="selecteQuestionnaireTemplateDlg" style="display:none;display:flex;"  >
	<two-layout v-on:resize-func = "resize">
		<template  v-slot:left>
      		<div class="fd-wrap" style="height: 100%;padding-left: 5px">
   				<div id="fd" style="width: 100%;margin: 0px; padding-top: 10px;height: 100%; overflow: hidden;    display: flex;flex-direction: column;">	
	                <legend style="margin-bottom: 5px"><spring:message code='x_0712'/></legend>
	                <div style="width: 100%; flex: 1;overflow: auto">
	                    <div id="selecteQuestionnaireTemplateTree" style="margin-top: 10px; margin-left: 10px">
	                    </div>
	                </div>
       			</div>
    		</div>
     		</template>
        	<template  v-slot:right> 
        		<div class="diF" id="selecteQuestionnaireTemplateRight" style="height: 100%; overflow: hidden">
        			<div>
				        <p>
				            <span><spring:message code="Questionnairetask"/>:</span> 
							<input type="text" id="QuestionnaireTemplate_search" name="QuestionnaireTemplate_search" class="fitercell  TextBoxStyle" style="margin-left:5px" />
				    
				            <button class="btn btn-primary btn-sm" type='button'  id="QuestionnaireTemplate_search_bt"><spring:message code="0000_query"/></button>
				  			<button class="btn btn-default  btn-sm" type='button'  id="QuestionnaireTemplate_search_bt_clear"><spring:message code="0000_clear"/></button>
				
				        </p>
						<table id="selecteQuestionnaireTemplateTable"></table>
						 <div id="selecteQuestionnaireTemplateTable_nav"></div> 
				    </div>
					<!-- <div class="selectInfoWrap" id="selecteQuestionnaireTemplateDlg_selectInfoWrap" style="flex:1;margin-left: 10px">
						<table-select-mode 
							:multiselect="multiselect"
							 v-bind:bind ="bind" 
							 ref="selecteQuestionnaireTemplateDlg_selectListRef" 
							 v-bind:data="data" 
							 v-on:change-func="change" ></table-select-mode>
					</div> -->
        		</div>
	         	
	       	</template>
     	</two-layou>
</div>

<script type="text/javascript" language="javascript">
    var selecteQuestionnaireTemplateCallBack = null;
	var g_openSelecteQuestionnaireInner = false;
	var g_openSelecteQuestionnaireInner_param = null;
	var lastPage = null;
	var currentPage = null;
	var selectedRows =[]

	function openSelecteQuestionnaireInnerReload(p){
		var param = {
			"name": $("#QuestionnaireTemplate_search").val(),
			"typeid": $("#selecteQuestionnaireTemplateTree").jstree("get_selected").attr("id") || "4"
		};
		$('#selecteQuestionnaireTemplateTable').jqGrid("clearGridData");
		$("#selecteQuestionnaireTemplateTable").jqGrid('appendPostData', param);
		$("#selecteQuestionnaireTemplateTable").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid');
	}

	function reset(params) {
		$("#QuestionnaireTemplate_search").val()
		openSelecteQuestionnaireInnerReload()
	}
	
	// 生成职位体系的树结构
	function initQuestionnaireTemplateTree() {
		 $("#selecteQuestionnaireTemplateTree").jstree({
               "json_data":{
                     "ajax": {
                     	 "type": "post",
                     	"url": "/mainFrame/trainWeb/queryTypeTree",
                        "dataType": "json",
                        "data": {   "rootid": "4","token":sGet("token") }
                     }
                 },
               "contextmenu":{
                    select_node: true,
                    items: []
                },
               "themes":{
                   "theme": "apple"
                },
               "plugins": ["themes", "json_data", "ui", "contextmenu" ]
        }).bind("select_node.jstree", function () {
              var oSelectNode = $("#selecteQuestionnaireTemplateTree").jstree("get_selected");
              console.error(""+getLanguage("auto_1615")+"")
              var id = !$(oSelectNode).attr("id") || $(oSelectNode).attr("id")  === "Root" ? "" :  $(oSelectNode).attr("id")
              openSelecteQuestionnaireInnerReload({
            	  id: id
              })
        }).bind("load_node.jstree", function (e, data) { 
        	data.inst.open_all(-1);
       	});
	}
	
	
	var selecteQuestionnaireTemplateDom=null;
    function openSelecteQuestionnaireInner(callBack,param) {

		selecteQuestionnaireTemplateCallBack = callBack;
        g_openSelecteQuestionnaireInner_param = param;
		var isMult =  g_openSelecteQuestionnaireInner_param["isMult"]== "0" ? false: true;
		selectedRows =param?.IDs;
		
		currentPage = g_Route[g_Route.length -1].url

		if(lastPage == currentPage){
			g_openSelecteQuestionnaireInner = true
		}else{
			g_openSelecteQuestionnaireInner = false
			if(lastPage){
				$.jgrid.gridUnload('#selecteQuestionnaireTemplateTable')
			}
		}
        
        if (!g_openSelecteQuestionnaireInner) { 	
        	selecteQuestionnaireTemplateDom = new Vue({
        		el: "#selecteQuestionnaireTemplateDlg",
        		data: {
        			data: {},
        			bind: "#selecteQuestionnaireTemplateTable",
        			multiselect: isMult
        		},
        		methods: {
        			change: function(data){
        				this.data = Object.assign({}, data);
        			},
        			resize: function(flag){
        				if(flag === "open"){
        					$("#selecteQuestionnaireTemplateTable").setGridWidth(getClientWidth()/1.25*0.85 - 80)
        				}else{
        					$("#selecteQuestionnaireTemplateTable").setGridWidth(getClientWidth()/1.25 - 80)
        				}        				
        			}
        		}
        	})
       	    initQuestionnaireTemplateTree();
        	$("#QuestionnaireTemplate_search_bt").click(function(){
        		openSelecteQuestionnaireInnerReload();
        	});
        	$("#QuestionnaireTemplate_search_bt_clear").click(function(){
        		$("#selecteQuestionnaireTemplateDlg .fitercell").val("");
        		
        	});
			g_openSelecteQuestionnaireInner = true;
			$('#selecteQuestionnaireTemplateTable').jqGrid("clearGridData");
			
        	$("#selecteQuestionnaireTemplateTable").jqGrid({
        		url: '/mainFrame/trainWeb/selectQuestionnaire?selecttype=forTemplate',
				datatype: 'local',
				mtype: 'post',
				height: getClientHeight()/1.2 - 260,
				width: getClientWidth()/1.25*0.85 - 80, 
				
				postData : {
									"querycolumn" : JSON.stringify([ 'id','code',
											'name', 'type', 'usernumber', 'IsAnonymous',
											'creater', 'creatertime', 'state','isClose','remark','filePath','fileUrl',
											]),
									"idcolumn" : "id"
								},
				colNames : [ 'ID','<spring:message code="auto_638"/>',
						'<spring:message code="4000_01"/>',
						'<spring:message code="4000_02"/>',
						'<spring:message code="4000_03"/>',	 ''+getLanguage('auto_2192')+'',
						'<spring:message code="4000_04"/>',
						'<spring:message code="4000_05"/>',
						'<spring:message code="4000_06"/>',''+getLanguage('auto_2083')+'',
						''+getLanguage('4000_44')+'','filePath','fileUrl',
						],
				colModel : [
						{
							name : 'id',
							width : 60,
							hidden : true,
							editable : true
						},{
							name : 'code',
							width : 100,
							classes: "tomit"
						},
						{
							name : 'name',
                            width : 100,
                            sortable: false,
							classes: "tomit"
						},
						{
							name : 'type',
							width : 100,
							classes: "tomit"
						},
						{
							name : 'usernumber',
							width : 100,
							hidden : true,
							classes: "tomit"
						},{
							name : 'IsAnonymous',
							width : 80,
							formatter:'select',
							editoptions:{value:"1:"+getLanguage("auto_676")+";0:"+getLanguage("auto_677")+""},
						}, 
						{
							name : 'creater',
							width : 100
						},
						
						{
							name : 'creatertime',
							width : 100
						},
						{
							name : 'state',
							width : 100
						},

						{
							name : 'isClose',
							width : 80,
							formatter:'select',
							editoptions:{value:"0:"+getLanguage("auto_677")+";1:"+getLanguage("auto_676")+""},
						},
						
						{
							name : 'remark',
                            width : 100,
                            sortable: false,
							classes: "tomit"
						},{
							name : 'filePath',
							width : 150,	
							hidden : true
						},
						{
							name : 'fileUrl',
							width : 150,	
							hidden : true
						}
					],
				
				toolbar: [false, "top"],
				viewrecords : true,
				rowNum:100,
				multiselect: isMult,
				rowList:[100,200,300],
				sortname: "creatertime",
	            sortorder: "desc",
				pager : $("#selecteQuestionnaireTemplateTable_nav"),
	                
				gridComplete: function() {
					console.log('gridComplete',selectedRows);
					if(selectedRows && selectedRows.length){
						$.each(selectedRows, function (index, value) {
								console.log('gridComplete2222222',value);

							$('#selecteQuestionnaireTemplateTable').jqGrid('setSelection', value,false);
						});
					}
										
					// selecteQuestionnaireTemplateDom.$refs.selecteQuestionnaireTemplateDlg_selectListRef.gridComplete();
				},
				loadComplete : function() {
					var table = this;
					setTimeout(function(){
						updatePagerIcons(table);
					}, 0);
				} 
		 
		
			});
        	$("#selecteQuestionnaireTemplateTable").jqGrid('navGrid', "#selecteQuestionnaireTemplateTable_nav" ,
        			{ 	//navbar options
        		edit: false, 
        		add: false, 
        		search:false, 
        		del: false, 
        		refresh: true,
        		refreshicon : 'ace-icon fa fa-refresh green'  });
			setJqgridWidthAutoAttr('selecteQuestionnaireTemplateTable','selecteQuestionnaireTemplateTable_nav')

			$("#selecteQuestionnaireTemplateDlg").dialog({          
                autoOpen: false,
                width: getClientWidth()/1.25,
                title: getLanguage('x_0713'),
                modal: true,
                appendTo: "form",
                draggable: true,
                resizable: false,
               	height: getClientHeight()/1.2,
                buttons:
                	[

                        {
                        	text:"<spring:message code='0000_ok'/>",
                            "class": "btn btn-primary btn-minier",
                            click: function () {
                                
                                selecteQuestionnaireTemplateOK();
                                reset()
                            }
                        },
         				{
                        	  text:"<spring:message code='0000_cancle'/>",
                            "class": "btn btn-default btn-minier",
                            click: function () {
                                $(this).dialog("close");
								reset()
                                
                            }
                        }
                    ],
                close: function () {
					reset()
                }
            });

		}
		selecteQuestionnaireTemplateDom.multiselect = isMult;

        $("#selecteQuestionnaireTemplateTree").jstree("deselect_all", true);
        $("#selecteQuestionnaireTemplateTree").jstree("refresh", -1);
        $("#selecteQuestionnaireTemplateDlg .fitercell").val("");
		selecteQuestionnaireTemplateDom.data = {};

		if(param.type == 'forStudyProject'){
			$("#selecteQuestionnaireTemplateDlg").find(".two-layout-left").css("display", "none");
			$('#selecteQuestionnaireTemplateDlg').dialog('option','width',getClientWidth()/1.45)
		}else{
			$("#selecteQuestionnaireTemplateDlg").find(".two-layout-left").css("display", "block");
			$('#selecteQuestionnaireTemplateDlg').dialog('option','width',getClientWidth()/1.25)

		}
        $("#selecteQuestionnaireTemplateDlg").dialog("open");
		openSelecteQuestionnaireInnerReload();
		
		lastPage = g_Route[g_Route.length -1].url
        
        return false;
    }


    function selecteQuestionnaireTemplateOK() {
		 
		var $jqgrid = $("#selecteQuestionnaireTemplateTable");
		var id = $jqgrid.jqGrid('getGridParam', 'selrow');
		let selectedRows = $jqgrid.jqGrid('getGridParam', 'selarrrow');
		
		if (id != null && g_openSelecteQuestionnaireInner_param.isMult == 0) {
			selecteQuestionnaireTemplateCallBack($jqgrid.jqGrid('getRowData', id));
		}
		if(selectedRows.length && g_openSelecteQuestionnaireInner_param.isMult == 1){
			let list = []
			for (let i = 0; i < selectedRows.length; i++) {
				var rowData = $jqgrid.jqGrid('getRowData', selectedRows[i]);
				list.push(rowData);
			}
			selecteQuestionnaireTemplateCallBack(list);

			// $.each(selectedRows, function (index, value) {
			// 	$('#selecteQuestionnaireTemplateTable').jqGrid('setSelection', value,false);
			// });
		}
		
		
        $("#selecteQuestionnaireTemplateDlg").dialog("close");
    }
