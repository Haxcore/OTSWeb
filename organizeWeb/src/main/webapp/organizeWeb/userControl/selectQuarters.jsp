<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<script type="text/javascript" src="/mainFrame/commonResource/js/vueComponent/TwoLayout.js"></script>
<div id="selecteQuartersDlg" style="display:none;display:flex;"  >
	<div id="selecteQuartersVueDom" style="width: 100%;height: 100%;overflow: auto;">
		<two-layout v-on:resize-func = "resize">
			<template  v-slot:left>
				  <div class="fd-wrap" style="height: 100%;padding-left: 5px">
					   <div id="fd" style="width: 100%;margin: 0px; padding-top: 10px;height: 100%; overflow: hidden;    display: flex;flex-direction: column;">	
						<legend style="margin-bottom: 5px"><spring:message code="auto_1584"/></legend>
						<div style="width: 100%; flex: 1;overflow: auto">
							<div id="selectQuarterTree" style="margin-top: 10px; margin-left: 10px">
							</div>
						</div>
					   </div>
				</div>
				 </template>
				<template  v-slot:right> 
					<div class="diF" id="selectQuartersRight" style="height: 100%; overflow: hidden">
						<div>
							<p>
								<span><spring:message code="3000_38"/>:</span> 
								<input type="text" id="quarters_search" name="quarters_search" class="fitercell  TextBoxStyle" style="margin-left:5px" />
						
					
								<button class="btn btn-primary " type='button'  id="quarters_search_bt"><spring:message code="0000_query"/></button>
								  <button class="btn btn-default " type='button'  id="quarters_search_bt_clear"><spring:message code="0000_clear"/></button>
					
							</p>
							<table id="selectQuartersTable"></table>
							 <div id="selectQuartersTable_nav"></div> 
						</div>
						<div class="selectInfoWrap" id="selecteQuartersDlg_selectInfoWrap" style="flex:1;margin-left: 10px">
							<table-select-mode 
								 v-bind:bind ="bind" 
								 ref="selecteQuartersDlg_selectListRef" 
								 v-bind:data="data" 
								 :multiselect="multi"
								 v-on:change-func="change" ></table-select-mode>
						</div>
					</div>
					 
				   </template>
			 </two-layout>
	</div>
	
</div>

<script type="text/javascript" language="javascript">
    var selectQuartersCallBack = null;
	var g_OpenselecteQuartersInner = false;
	var g_OpenselecteQuartersInner_param = null;

	function OpenselecteQuartersInnerReload(p){
		var param = p || {id: ""};
		param.name = $("#quarters_search").val();
		
		if(g_OpenselecteQuartersInner_param != null && !IsNull(g_OpenselecteQuartersInner_param["depid"])){
			param["depid"] = g_OpenselecteQuartersInner_param["depid"];

		}else{
			param["depid"]="";
		}

		$('#selectQuartersTable').jqGrid("clearGridData");
		$("#selectQuartersTable").jqGrid('appendPostData', param);
		$("#selectQuartersTable").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid');
	}
	
	// 生成职位体系的树结构
	function initQuartersTree() {
		 $("#selectQuarterTree").jstree({
               "json_data":{
                     "ajax": {
                     	 "type": "post",
                         "url":  "/mainFrame/Organize/querypositionsystem",
                         "dataType": "json",
                         "data" : {
                             "token":sGet("token"),
							}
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
              var oSelectNode = $("#selectQuarterTree").jstree("get_selected");
              console.error(""+getLanguage("auto_1615")+"")
              var id = !$(oSelectNode).attr("id") || $(oSelectNode).attr("id")  === "Root" ? "" :  $(oSelectNode).attr("id")
              OpenselecteQuartersInnerReload({
            	  id: id
              })
        }).bind("load_node.jstree", function (e, data) { 
        	data.inst.open_all(-1);
       	});
	}
	
	
	var selectQuartersDom=null;
	var g_selectQuartersDlg =null

    function OpenselecteQuartersInner(callBack,param) {

        selectQuartersCallBack = callBack;
		g_OpenselecteQuartersInner_param = param;
		
        if (!g_OpenselecteQuartersInner) {  	
        	selectQuartersDom = new Vue({
        		el: "#selecteQuartersVueDom",
        		data: {
        			data: {},
					bind: "#selectQuartersTable",
					multi:false
        		},
        		methods: {
        			change: function(data){
        				this.data = Object.assign({}, data);
        			},
        			resize: function(flag){
        				if(flag === "open"){
        					$("#selectQuartersTable").setGridWidth(getClientWidth()/1.19 - 500)
        				}else{
        					$("#selectQuartersTable").setGridWidth(getClientWidth()/1.19 - 300)
        				}        				
        			}
        		}
        	})
       	    initQuartersTree();
        	$("#quarters_search_bt").click(function(){
        		OpenselecteQuartersInnerReload();
        	});
        	$("#quarters_search_bt_clear").click(function(){
        		$("#selecteQuartersDlg .fitercell").val("");
        		
        	});
			g_OpenselecteQuartersInner = true;

        	$("#selectQuartersTable").jqGrid({
				url:   '/mainFrame/Organize/queryquarters'  ,
				datatype: 'local',
				mtype: 'post',
				height: getClientHeight()*0.53,
				width: getClientWidth()/1.19 - 500, 
				postData: { "querycolumn": JSON.stringify(['quarterscode', 'quartersname', 'Des', 'rzyqDesc', 'gzyq', 'id', 'position', 'positionid', 'positiontype', 'positiontypeid','name']), "idcolumn": "id" },
				colNames: [''+getLanguage('auto_638')+'', ''+getLanguage('4000_42')+'', ''+getLanguage('auto_1616')+'', ''+getLanguage('auto_640')+'', ''+getLanguage('auto_1617')+'', 'id', ''+getLanguage('auto_642')+'', ''+getLanguage('auto_643')+'', ''+getLanguage('auto_644')+'', ''+getLanguage('auto_645')+'','name'],
				colModel: [
					{ name: 'quarterscode', index: 'quarterscode', align: 'center', sorttype: "text", sortable: false, editable: true, editrules: { required: true} },
					{ name: 'quartersname', index: 'quartersname' ,  sorttype: "text", sortable: false, editable: true, editrules: { required: true } },
					{ name: 'Des', index: 'Des', sorttype: "text", sortable: false, editable: true  },
					{ name: 'rzyqDesc'  },
					{ name: 'gzyq'  },
					{ name: 'id', hidden: true, hidedlg: true },
					{ name: 'position'  },
					{ name: 'positionid', align: 'center', hidden: true, hidedlg: true },
					{ name: 'positiontype', hidden: true,align: 'center' },
					{ name: 'positiontypeid', align: 'center', hidden: true, hidedlg: true },  
					{ name: 'name', align: 'center', hidden: true, hidedlg: true } 
				],
		
	            toolbar: [true, "top"],
				viewrecords : true,
				rowNum:30,
				multiselect: true,
				rowList:[30,50,100],
				gridComplete: function() {

					selectQuartersDom?.$refs?.selecteQuartersDlg_selectListRef?.gridComplete();
				},
				onSelectRow:function(rowid, status){
					if(g_OpenselecteQuartersInner_param["isMult"]== "0"){
						 // 取消其他行的选择
						var $grid = $("#selectQuartersTable");
						var selectedRowIds = $grid.jqGrid("getGridParam", "selarrrow");
						$.each(selectedRowIds, function(index, rowId) {
							if (rowId !== rowid) {
								$grid.jqGrid("setSelection", rowId, false);
							}
						});
					}
					selectQuartersDom?.$refs?.selecteQuartersDlg_selectListRef?.formatData( rowid, status);
				},
				onSelectAll: function(aRowids, status) {
					selectQuartersDom?.$refs?.selecteQuartersDlg_selectListRef?.formatData(aRowids, status);
				},
				pager : $("#selectQuartersTable_nav"),
				 
				ondblClickRow: function (rowid, irow, iCol, e) {
                },
				loadComplete : function() {
					var table = this;
					setTimeout(function(){
						updatePagerIcons(table);
					}, 0);
					 
				} 
		 
		
			});
        
        	$("#selectQuartersTable").jqGrid('navGrid', "#selectQuartersTable_nav" ,
        			{ 	//navbar options
        		edit: false, 
        		add: false, 
        		search:false, 
        		del: false, 
        		refresh: true,
        		refreshicon : 'ace-icon fa fa-refresh green'  });
			
			
			g_selectQuartersDlg = $("#selecteQuartersDlg").dialog({          
                autoOpen: false,
				width: getClientWidth()/1.19,
				height: getClientHeight()*0.83,
                title: ""+getLanguage("auto_1618")+"",
                modal: true,
                appendTo: "form",
                draggable: true,
                resizable: false,
                buttons:
                	[

                        {
                        	text:"<spring:message code='0000_ok'/>",
                            "class": "btn btn-primary btn-minier",
                            click: function () {
								selectQuartersOK();
                            }
                        },
        				{
                        	  text:"<spring:message code='0000_cancle'/>",
                            "class": "btn btn-default btn-minier",
                            click: function () {
								g_selectQuartersDlg.dialog("close");
                            }
                        }
                    ],
                close: function () {
                }
            });
            
		}
		
        $("#selectQuarterTree").jstree("deselect_all", true);
        $("#selectQuarterTree").jstree("refresh", -1);
		$("#selecteQuartersDlg .fitercell").val("");
		
		var isMulti = g_OpenselecteQuartersInner_param["isMult"]!== "0"
		console.log('isMulti',g_OpenselecteQuartersInner_param);
		selectQuartersDom.data = {};
		selectQuartersDom.multi = isMulti
		setJqgridSelection("selecteQuartersDlg","selectQuartersTable",{multiselect:isMulti});	

        OpenselecteQuartersInnerReload();
        g_selectQuartersDlg.dialog("open");

    	if(g_OpenselecteQuartersInner_param != null && typeof(g_OpenselecteQuartersInner_param["selectData"]) != 'undefined' && g_OpenselecteQuartersInner_param["selectData"]["ids"] != ""){
    		var ids = g_OpenselecteQuartersInner_param["selectData"]["ids"]?.split(",").filter(el=>{return !IsNull(el)});
    		var names = g_OpenselecteQuartersInner_param["selectData"]["names"]?.split(",").filter(el=>{return !IsNull(el)});
    		if(!ids.length){
				return
			}
    		var rows = {};
    		$.each(ids, function(i,v){
    			rows[v] =  {"id": v, "name":names[i], "quartersname": names[i] };
    		
    		});

			selectQuartersDom.data = rows;
				
    	}
        
        return false;
    }


    function selectQuartersOK() {
		var select = selectQuartersDom.$refs.selecteQuartersDlg_selectListRef.getValue();

		if(IsNull(g_OpenselecteQuartersInner_param) ||g_OpenselecteQuartersInner_param["isMult"]== "0"){
			
			if(select.length > 0){ 
				
				selectQuartersCallBack( select [0]  );
			}else{
				selectQuartersCallBack(null  );
			}
		}else{

			if(select.length > 0){ 
				selectQuartersCallBack(select);
			}else{
				selectQuartersCallBack([]);
			}
		}   	 
        g_selectQuartersDlg.dialog("close");
    }
