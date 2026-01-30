<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<script type="text/javascript" src="/mainFrame/commonResource/js/vueComponent/TwoLayout.js"></script>
<div id="selecteStudyTemplateDlg" style="display:none;display:flex;"  >
	<two-layout v-on:resize-func = "resize">
		<template  v-slot:left>
      		<div class="fd-wrap" style="height: 100%;padding-left: 5px">
   				<div id="fd" style="width: 100%;margin: 0px; padding-top: 10px;height: 100%; overflow: hidden;    display: flex;flex-direction: column;">	
	                <legend style="margin-bottom: 5px"><spring:message code="z_0577"/></legend>
	                <div style="width: 100%; flex: 1;overflow: auto">
	                    <div id="selectStudyTemplateTree" style="margin-top: 10px; margin-left: 10px">
	                    </div>
	                </div>
       			</div>
    		</div>
     		</template>
        	<template  v-slot:right> 
        		<div class="diF" id="selectStudyTemplateRight" style="height: 100%; overflow: hidden">
        			<div>
				        <p>
				            <span><spring:message code="4000_30"/>:</span> <input type="text" id="StudyTemplate_search" name="StudyTemplate_search" class="fitercell  TextBoxStyle" style="margin-left:5px" />
				    
				
				              <button class="btn btn-primary " type='button'  id="StudyTemplate_search_bt"><spring:message code="0000_query"/></button>
				 
				  				<button class="btn btn-default " type='button'  id="StudyTemplate_search_bt_clear"><spring:message code="0000_clear"/></button>
				
				        </p>
						<table id="selectStudyTemplateTable"></table>
						 <div id="selectStudyTemplateTable_nav"></div> 
				    </div>
					<!-- <div class="selectInfoWrap" id="selecteCourseTemplateDlg_selectInfoWrap" style="flex:1;margin-left: 10px">
						<table-select-mode 
							:multiselect="multiselect"
							 v-bind:bind ="bind" 
							 ref="selecteCourseTemplateDlg_selectListRef" 
							 v-bind:data="data" 
							 v-on:change-func="change" ></table-select-mode>
					</div> -->
        		</div>
	         	
	       	</template>
     	</two-layou>
</div>

<script type="text/javascript" language="javascript">
    var selectStudyTemplateCallBack = null;
	var g_OpenselecteStudyProjectTemplateInner = false;
	var g_selecteStudyTemplateInner_param = null;
	var g_initStudyTemplateDlg = null

	function OpenselecteStudyProjectTemplateInnerReload(p){

		var param = {
                "type": $("#filter_type").val(),
                "name": $("#StudyTemplate_search").val(),
                "state": $("#filter_state").val(),
                "typeid": $("#selectStudyTemplateTree").jstree("get_selected").attr("id")?$("#selectStudyTemplateTree").jstree("get_selected").attr("id"):""
            };
		$('#selectStudyTemplateTable').jqGrid("clearGridData");
		$("#selectStudyTemplateTable").jqGrid('appendPostData', param);
		$("#selectStudyTemplateTable").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid');
	}
	
	// 生成职位体系的树结构
	function initStudyProjectTemplateTree() {
		 $("#selectStudyTemplateTree").jstree({
               "json_data":{
                     "ajax": {
                     	 "type": "post",
                     	"url": "/mainFrame/trainWeb/queryTypeTree",
                        "dataType": "json",
                        "data": {   "rootid": "sgCommonTree","token":sGet("token") }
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
              var oSelectNode = $("#selectStudyTemplateTree").jstree("get_selected");
              console.error(""+getLanguage("auto_1615")+"")
              var id = !$(oSelectNode).attr("id") || $(oSelectNode).attr("id")  === "Root" ? "" :  $(oSelectNode).attr("id")
              OpenselecteStudyProjectTemplateInnerReload({
            	  id: id
              })
        }).bind("load_node.jstree", function (e, data) { 
        	data.inst.open_all(-1);
       	});
	}
	
	
	var selectStudyProjectTemplateDom=null;
    function OpenselecteStudyProjectTemplateInner(callBack,param) {
        selectStudyTemplateCallBack = callBack;
        g_selecteStudyTemplateInner_param = param;

        var isMult =  g_selecteStudyTemplateInner_param["isMult"]== "0" ? false: true;
        if (!g_OpenselecteStudyProjectTemplateInner) {  	
        	selectStudyProjectTemplateDom = new Vue({
        		el: "#selecteStudyTemplateDlg",
        		data: {
        			data: {},
        			bind: "#selectStudyTemplateTable",

        			multiselect: isMult
        		},
        		methods: {
        			change: function(data){
        				this.data = Object.assign({}, data);
        			},
        			resize: function(flag){
        				if(flag === "open"){
        					$("#selectStudyTemplateTable").setGridWidth(getClientWidth()*0.7*0.85 - 80)
        				}else{
        					$("#selectStudyTemplateTable").setGridWidth(getClientWidth()*0.7 - 80)
        				}        				
        			}
        		}
        	})
       	    initStudyProjectTemplateTree();
        	$("#StudyTemplate_search_bt").click(function(){
        		OpenselecteStudyProjectTemplateInnerReload();
        	});
        	$("#StudyTemplate_search_bt_clear").click(function(){
        		$("#selecteStudyTemplateDlg .fitercell").val("");
        		
        	});
        	g_OpenselecteStudyProjectTemplateInner = true;
        	$("#selectStudyTemplateTable").jqGrid({
        		url: '/mainFrame/trainWeb/studyGroup/queryStudyGroup?selecttype=forTemplate',
        	      datatype: 'local',
        	      mtype: 'post',
        	      height: getClientHeight()/1.2 - 260,
        		  width: getClientWidth()/1.19*0.85 - 80, 
        		  postData : {
  					"querycolumn" : JSON.stringify(["id","code","name","type","typeid","startTime","endTime","createBy","createTime"]),
  					"idcolumn" : "id"
  				},
  				colNames : [ 'ID',getLanguage('auto_638'),
  						''+getLanguage('z_0576')+'',
  						'<spring:message code="4000_02"/>',
  						'typeid',
                        ''+getLanguage('0000_starttime')+'',
                        ''+getLanguage('0000_endtime')+'',
                        ''+getLanguage('4000_04')+'',
                        ''+getLanguage('4000_05')+'', 
  				],
  				colModel : [
  						{
  							name : 'id',
  							width : 60,
  							hidden : true,
  							editable : true
  						},{
  							name : 'code',
  							width : 140,
  							classes: "tomit"
  						},
  						{
  							name : 'name',
  							width : 200,
  							classes: "tomit"
  						},
  						{
  							name : 'type',
  							width : 140
  						},
  						{
                            name : 'typeid',
                            hidden : true,
  							width : 100
  						},
  						{
  							name : 'startTime',
  							width : 100,
  						},
  						{
  							name : 'endTime',
  							width : 100
  						},
  						{
  							name : 'createBy',
  							width : 150,
  							classes: "tomit"
  						},
  						{
  							name : 'createTime',
  							width : 150,
  						}, ],
	            toolbar: [false, "top"],
				viewrecords : true,
				rowNum:100,
				multiselect: isMult,
				rowList:[100,200,300],
				
				 sortname: "creatertime",
	                sortorder: "desc",
	                
				loadComplete : function() {
					var table = this;
					setTimeout(function(){	 
						updatePagerIcons(table); 
					}, 0);
				},
				gridComplete: function() {
					// selectStudyProjectTemplateDom.$refs.selecteCourseTemplateDlg_selectListRef.gridComplete();
				},
				onSelectRow:function(rowid, status){
					// selectStudyProjectTemplateDom.$refs.selecteCourseTemplateDlg_selectListRef.formatData( rowid, status);
					// console.error("this.$refs.input", selectStudyProjectTemplateDom.$refs.selectListRef.formatMessage(rowids, status))
				},
				onSelectAll: function(aRowids, status) {
					// selectStudyProjectTemplateDom.$refs.selecteCourseTemplateDlg_selectListRef.formatData(aRowids, status);
				}
				,
				
				
				pager : $("#selectStudyTemplateTable_nav"),
				 
				  ondblClickRow: function (rowid, irow, iCol, e) {

					  
                    },
			 
		 
		 
		
				loadComplete : function() {
					var table = this;
					setTimeout(function(){
					  
					 
						updatePagerIcons(table);
					 
					}, 0);
					 
				} 
		 
		
			});
        	$("#selectStudyTemplateTable").jqGrid('navGrid', "#selectStudyTemplateTable_nav" ,
        			{ 	//navbar options
        		edit: false, 
        		add: false, 
        		search:false, 
        		del: false, 
        		refresh: true,
        		refreshicon : 'ace-icon fa fa-refresh green'  });
			
			g_initStudyTemplateDlg = $("#selecteStudyTemplateDlg").dialog({          
                autoOpen: false,
                width: getClientWidth()/1.19,
                title: ""+getLanguage("auto_975")+"",
                modal: true,
                appendTo: "form",
                draggable: true,
                resizable: false,
               	height: getClientHeight()/1.2,
                //show: 'fade',
                ////hide: 'fade',
                buttons:
                	[

                        {
                        	text:"<spring:message code='0000_ok'/>",
                            "class": "btn btn-primary btn-minier",
                            click: function () {
                                
                                selectStudyProjectTemplateOK();
                                
                            }
                        },{
                        	  text:"<spring:message code='0000_cancle'/>",
                            "class": "btn btn-default btn-minier",
                            click: function () {
                                g_initStudyTemplateDlg.dialog("close");

                                
                            }
                        }

                    ],
                close: function () {
					g_initStudyTemplateDlg.dialog("close");

                }
            });
            
        
			
        	
        }else{
        	selectStudyProjectTemplateDom.multiselect = isMult;
        	$("#selectStudyTemplateTree").setGridParam("multiselect",isMult)
			$("#selectStudyTemplateTree").jstree("deselect_all",true)
        } 
        $("#selectStudyTemplateTree").jstree("deselect_all", true);
        $("#selectStudyTemplateTree").jstree("refresh", -1);
        $("#selecteStudyTemplateDlg .fitercell").val("");
        selectStudyProjectTemplateDom.data = {};
		OpenselecteStudyProjectTemplateInnerReload();
		g_initStudyTemplateDlg.dialog("open");
       
    	
        //$("#selectStudyTemplateTable").jqGrid('setGridParam', { datatype: 'json' }).trigger('reloadGrid');
        
        return false;
    }


    function selectStudyProjectTemplateOK() {
		 
		var $jqgrid = $("#selectStudyTemplateTable");
		var id = $jqgrid.jqGrid('getGridParam', 'selrow');
		if (id != null) {
			selectStudyTemplateCallBack($jqgrid.jqGrid('getRowData', id));
		}
		
		g_initStudyTemplateDlg.dialog("close");
    }
