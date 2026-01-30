<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<script type="text/javascript" src="/mainFrame/commonResource/js/vueComponent/TwoLayout.js"></script>
<style>
	.linktext{
		color: #337ab7;
		cursor: pointer;
	}
	.linktext:hover{
		text-decoration: underline;
	}
</style>
<div id="selecteCourseTemplateDlg" style="display:none;display:flex;"  >
	<two-layout v-on:resize-func = "resize">
		<template  v-slot:left>
      		<div class="fd-wrap" style="height: 100%;padding-left: 5px">
   				<div id="fd" style="width: 100%;margin: 0px; padding-top: 10px;height: 100%; overflow: hidden;    display: flex;flex-direction: column;">	
	                <legend style="margin-bottom: 5px"><spring:message code="auto_2081"/></legend>
	                <div style="width: 100%; flex: 1;overflow: auto">
	                    <div id="selectCourseTemplateTree" style="margin-top: 10px; margin-left: 10px">
	                    </div>
	                </div>
       			</div>
    		</div>
     		</template>
        	<template  v-slot:right> 
        		<div class="diF" id="selectCourseTemplateRight" style="height: 100%; overflow: hidden">
        			<div>
				        <p>
				            <span><spring:message code="4000_30"/>:</span> <input type="text" id="CourseTemplate_search" name="CourseTemplate_search" class="fitercell  TextBoxStyle" style="margin-left:5px" />
				    
				
				              <button class="btn btn-primary " type='button'  id="CourseTemplate_search_bt"><spring:message code="0000_query"/></button>
				 
				  				<button class="btn btn-default " type='button'  id="CourseTemplate_search_bt_clear"><spring:message code="0000_clear"/></button>
				
				        </p>
						<table id="selectCourseTemplateTable"></table>
						 <div id="selectCourseTemplateTable_nav"></div> 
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
    var selectCourseTemplateCallBack = null;
	var g_OpenselecteCourseTemplateInner = false;
	var g_OpenselecteCourseTemplateInner_param = null;

	function OpenselecteCourseTemplateInnerReload(p){
		console.error("control");
		var param = {
                "type": $("#filter_type").val(),
                "name": $("#CourseTemplate_search").val(),
                "state": $("#filter_state").val(),
                "typeid": $("#selectCourseTemplateTree").jstree("get_selected").attr("id")?$("#selectCourseTemplateTree").jstree("get_selected").attr("id"):""
            };
		$('#selectCourseTemplateTable').jqGrid("clearGridData");
		$("#selectCourseTemplateTable").jqGrid('appendPostData', param);
		$("#selectCourseTemplateTable").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid');
	}
	
	// 生成职位体系的树结构
	function initCourseTemplateTree() {
		 $("#selectCourseTemplateTree").jstree({
               "json_data":{
                     "ajax": {
                     	 "type": "post",
                     	"url": "/mainFrame/trainWeb/queryTypeTree",
                        "dataType": "json",
                        "data": {   "rootid": "2","token":sGet("token") }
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
              var oSelectNode = $("#selectCourseTemplateTree").jstree("get_selected");
              console.error(""+getLanguage("auto_1615")+"")
              var id = !$(oSelectNode).attr("id") || $(oSelectNode).attr("id")  === "Root" ? "" :  $(oSelectNode).attr("id")
              OpenselecteCourseTemplateInnerReload({
            	  id: id
              })
        }).bind("load_node.jstree", function (e, data) { 
        	data.inst.open_all(-1);
       	});
	}
	
	
	var selectCourseTemplateDom=null;
    function OpenselecteCourseTemplateInner(callBack,param) {
        selectCourseTemplateCallBack = callBack;
        g_OpenselecteCourseTemplateInner_param = param;

        var isMult =  g_OpenselecteCourseTemplateInner_param["isMult"]== "0" ? false: true;
        if (!g_OpenselecteCourseTemplateInner) {  	
        	selectCourseTemplateDom = new Vue({
        		el: "#selecteCourseTemplateDlg",
        		data: {
        			data: {},
        			bind: "#selectCourseTemplateTable",

        			multiselect: isMult
        		},
        		methods: {
        			change: function(data){
        				this.data = Object.assign({}, data);
        			},
        			resize: function(flag){
        				if(flag === "open"){
        					$("#selectCourseTemplateTable").setGridWidth(getClientWidth()/1.19*0.85 - 80)
        				}else{
        					$("#selectCourseTemplateTable").setGridWidth(getClientWidth()/1.19 - 80)
        				}        				
        			}
        		}
        	})
       	    initCourseTemplateTree();
        	$("#CourseTemplate_search_bt").click(function(){
        		OpenselecteCourseTemplateInnerReload();
        	});
        	$("#CourseTemplate_search_bt_clear").click(function(){
        		$("#selecteCourseTemplateDlg .fitercell").val("");
        		
        	});
        	g_OpenselecteCourseTemplateInner = true;
        	$("#selectCourseTemplateTable").jqGrid({
        		url: '/mainFrame/trainWeb/selectCourse?selecttype=forTemplate',
        	      datatype: 'local',
        	      mtype: 'post',
        	      height: getClientHeight()/1.2 - 260,
        		  width: getClientWidth()/1.19*0.85 - 80, 
        		  postData : {
  					"querycolumn" : JSON.stringify([ 'id','code',
  							'name', 'type','score', 'lecturer','lecturerids', 'isopen','isopentext','wf',
  							'creater', 'creatertime', 'state','isClose','trainPlanActiveId','remark','goal',"typeid","wfid",'start','end','filePath','fileUrl',"planName","planId","verssion",'isCommon','isCommontext',
  							'oper' ]),
  					"idcolumn" : "id"
  				},
  				colNames : [ 'ID',getLanguage('auto_638'),
  						''+getLanguage('auto_2028')+'',
  						'<spring:message code="4000_02"/>',
  				 ''+getLanguage('4000_31')+'',''+getLanguage('auto_1659')+'',''+getLanguage('auto_1659')+'',
  				 ''+getLanguage('auto_2082')+'', ''+getLanguage('auto_2082')+'',''+getLanguage('auto_1664')+'',
  						'<spring:message code="4000_04"/>',
  						'<spring:message code="4000_05"/>',
  						'<spring:message code="4000_06"/>',''+getLanguage('auto_2083')+'',
  						""+getLanguage("3000_181")+"",
  						''+getLanguage('4000_44')+'',
  						//''+getLanguage('auto_2084')+'',
  						''+getLanguage('0000_5')+'',
  						'typeid',	'wfid',
  						''+getLanguage('0000_starttime')+'',
  						''+getLanguage('0000_endtime')+'','filePath','fileUrl',""+getLanguage("auto_652")+"","planId",
  						""+getLanguage("auto_2085")+"",
  						'isCommon',
						'<spring:message code="z_0072"/>',
  						'<spring:message code="4000_07"/>',
  				],
  				colModel : [
  						{
  							name : 'id',
  							width : 60,
  							hidden : true,
  							editable : true
  						},{
  							name : 'code',
  							width : 200,
  							classes: "tomit"
  						},
  						{
  							name : 'name',
  							width : 200,
  							classes: "tomit"
  						},
  						{
  							name : 'type',
  							width : 100
  						},
  					 
  						{
  							name : 'score',
  							width : 100
  						},
  						{
  							name : 'lecturer',
  							width : 100,
  							hidden:true
  						},
  						{
  							name : 'lecturerids',
  							hidden:true,
  							width : 100
  						},
  						
  						{name:'isopen',
  						width:100	,
  						hidden:true
  						} 
  						, 
  						{name:'isopentext',
  						width:60,
  						classes: "tomit"
  						},
  						{name:'wf',
  							width:100,
  							classes: "tomit"
  							},
  						{
  							name : 'creater',
  							width : 100,
  							classes: "tomit"
  						},
  						{
  							name : 'creatertime',
  							width : 150,
  							classes: "tomit"
  						},
  						{
  							name : 'state',
  							width : 80,
  							hidden:true
  						},
  						
  						{
  							name : 'isClose',
  							width : 80,
  							hidden:true
  						},
  						
  						{
  							name : 'trainPlanActiveId',
  							hidden:true,
  							width : 150,
  							 formatter : function(cellvalue,
  										options, rowObject) {
  						    	    if(IsNull(cellvalue) || cellvalue == "---"){
  						    	    	return "---";
  						    	    }    	
  									var Fun = "onclick=openTable(this)";
  									return "<span  class='linktext' " + Fun + "   type='ApplyTrainPlanActiveTable' tableid= " +cellvalue + " >"
  											+ cellvalue + "</span>";
  							},
  						},{
  							name : 'remark',
  							width : 100,
  							classes: "tomit"
  						},{
  							name : 'goal',
  							width : 100,
  							classes: "tomit"
  						},{
  							name : 'typeid',
  							hidden : true,
  						},{
  							name : 'wfid',
  							hidden : true,
  						},
  						{
  							name : 'start',
  							hidden:true,
  							width : 100
  						},
  						{
  							name : 'end',
  							hidden:true,
  							width : 100
  						},
  						{
  							name : 'filePath',
  							width : 150,	
  							hidden : true
  						},
  						{
  							name : 'fileUrl',
  							width : 150,	
  							hidden : true
  						},{
  							name : 'planName',
  							width : 100,
  							hidden:true
  						},{
  							name : 'planId',
  							width : 150,	
  							hidden : true
  						},
  						{
  							name : 'verssion',
  							width : 50,
  							hidden:true
  						},
  						{
							name:'isCommon',
							width:100,
							hidden:true
						}, 
						{
							name:'isCommontext',
							width:60,
						},
  						{
  							name : 'oper',
  							width : 350,title:false,hidden:true,
  							formatter : function(cellvalue,
  									options, rowObject) {
  								var Fun = "onclick=openQuestionnarie(this)";
  								var ViewFun = "onclick=openQuestionnarieViewFunc(this)";
  								var publishOrStop = "onclick=publishOrStop(this)";
  								var adminFunc="onclick=openAdminSet(this)";
  								var vessionUp="onclick=vessionOpen(this)";
  								var paramObject={};
  								for(var i=0;i<rowObject.length-1;i++){
  									paramObject[i]=rowObject[i];
  								}
  								var paramObject=JSON.stringify(paramObject).replace(/"/g, '&quot;');
  								//  return '<button ' + Fun + " rowid= '" + options.rowId + '  class="btn btn-primary btn-sm"  >'+getLanguage('auto_2086')+'</button>';
  								var cellParam=JSON.parse(cellvalue);
  								//var verssionButton= IsNull(GetRequest()["verssionId"]) ? "<button   type='button' class='btn btn-primary btn-sm'" + vessionUp + " rowid= '" + options.rowId + "'>"+getLanguage("auto_2085")+"</button>" : "";
  								return		'<div class="btn-group table-btns" >' 
  								 + "<button  title='"+rowObject[1]+"' type='button' class='btn btn-primary btn-sm'  " + Fun + " public= '" + cellParam["public"] + "' rowid= '" + options.rowId + "' >"+getLanguage("auto_2086")+"</button>"
  							 	
  								 
  								+"</div>"
  								;
  							}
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
					$("#selecteCourseTemplateDlg_selectInfoWrap").height($("#selecteCourseTemplateDlg_selectInfoWrap")[0].offsetHeight)
				},
				gridComplete: function() {
					// selectCourseTemplateDom.$refs.selecteCourseTemplateDlg_selectListRef.gridComplete();
				},
				onSelectRow:function(rowid, status){
					// selectCourseTemplateDom.$refs.selecteCourseTemplateDlg_selectListRef.formatData( rowid, status);
					// console.error("this.$refs.input", selectCourseTemplateDom.$refs.selectListRef.formatMessage(rowids, status))
				},
				onSelectAll: function(aRowids, status) {
					// selectCourseTemplateDom.$refs.selecteCourseTemplateDlg_selectListRef.formatData(aRowids, status);
				}
				,
				
				
				pager : $("#selectCourseTemplateTable_nav"),
				 
				  ondblClickRow: function (rowid, irow, iCol, e) {

					  
                    },
			 
		 
		 
		
				loadComplete : function() {
					var table = this;
					setTimeout(function(){
					  
					 
						updatePagerIcons(table);
					 
					}, 0);
					 
				} 
		 
		
			});
        	$("#selectCourseTemplateTable").jqGrid('navGrid', "#selectCourseTemplateTable_nav" ,
        			{ 	//navbar options
        		edit: false, 
        		add: false, 
        		search:false, 
        		del: false, 
        		refresh: true,
        		refreshicon : 'ace-icon fa fa-refresh green'  });
            $("#selecteCourseTemplateDlg").dialog({          
                autoOpen: false,
                width: getClientWidth()/1.19,
                title: ""+getLanguage("auto_1660")+"",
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
                                
                                selectCourseTemplateOK();
                                
                            }
                        },
         {
                        	  text:"<spring:message code='0000_cancle'/>",
                            "class": "btn btn-default btn-minier",
                            click: function () {
                                $(this).dialog("close");

                                
                            }
                        }



                    ]
      ,
                close: function () {

                }
            });
            
        
			
        	
        }else{
        	selectCourseTemplateDom.multiselect = isMult;
        	$("#selectCourseTemplateTree").setGridParam("multiselect",isMult)
			$("#selectCourseTemplateTree").jstree("deselect_all",true)
        } 
        $("#selectCourseTemplateTree").jstree("deselect_all", true);
        $("#selectCourseTemplateTree").jstree("refresh", -1);
        $("#selecteCourseTemplateDlg .fitercell").val("");
        selectCourseTemplateDom.data = {};
		OpenselecteCourseTemplateInnerReload();
        $("#selecteCourseTemplateDlg").dialog("open");
       
    	
        //$("#selectCourseTemplateTable").jqGrid('setGridParam', { datatype: 'json' }).trigger('reloadGrid');
        
        return false;
    }


    function selectCourseTemplateOK() {
		 
		var $jqgrid = $("#selectCourseTemplateTable");
		var id = $jqgrid.jqGrid('getGridParam', 'selrow');
		if (id != null) {
			selectCourseTemplateCallBack($jqgrid.jqGrid('getRowData', id));
		}
		
        $("#selecteCourseTemplateDlg").dialog("close");
    }
