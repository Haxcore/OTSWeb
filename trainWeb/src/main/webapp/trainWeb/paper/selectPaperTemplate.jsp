<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<script type="text/javascript" src="/mainFrame/commonResource/js/vueComponent/TwoLayout.js"></script>
<div id="selectPaperTemplateDlg" style="display:none;display:flex;"  >
	<two-layout v-on:resize-func = "resize">
		<template  v-slot:left>
      		<div class="fd-wrap" style="height: 100%;padding-left: 5px">
   				<div id="fd" style="width: 100%;margin: 0px; padding-top: 10px;height: 100%; overflow: hidden;    display: flex;flex-direction: column;">	
	                <legend style="margin-bottom: 5px"><spring:message code="4000_02"/></legend>
	                <div style="width: 100%; flex: 1;overflow: auto">
	                    <div id="selectPaperTemplateTree" style="margin-top: 10px; margin-left: 10px">
	                    </div>
	                </div>
       			</div>
    		</div>
     		</template>
        	<template  v-slot:right> 
        		<div class="diF" id="selectPaperTemplateRight" style="height: 100%; overflow: hidden">
        			<div>
				        <p>
							<span><spring:message code="auto_1769"/>:</span> 
							<input type="text" id="PaperTemplate_search" name="PaperTemplate_search" class="fitercell  TextBoxStyle" style="margin-left:5px" />

							<span><spring:message code="z_0441"/>:</span> 
							<input type="text" id="PaperTemplate_search_code" name="PaperTemplate_search_code" class="fitercell  TextBoxStyle" style="margin-left:5px" />
				
				              <button class="btn btn-primary " type='button'  id="PaperTemplate_search_bt"><spring:message code="0000_query"/></button>
				 
				  				<button class="btn btn-default " type='button'  id="PaperTemplate_search_bt_clear"><spring:message code="0000_clear"/></button>
				
				        </p>
						<table id="selectPaperTemplateTable"></table>
						 <div id="selectPaperTemplateTable_nav"></div> 
				    </div>
        		</div>
	         	
	       	</template>
     	</two-layou>
</div>

<script type="text/javascript" language="javascript">
    var selectPaperTemplateCallBack = null;
	var g_OpenSelectPaperTemplateInner = false;
	var g_OpenSelectPaperTemplateInner_param = null;

	function OpenSelectPaperTemplateInnerReload(p){
		var param = {
				"paperName": $("#PaperTemplate_search").val(),
				"paperCode": $("#PaperTemplate_search_code").val(),
                "typeId": $("#selectPaperTemplateTree").jstree("get_selected").attr("id")
            };
		$('#selectPaperTemplateTable').jqGrid("clearGridData");
		$("#selectPaperTemplateTable").jqGrid('appendPostData', param);
		$("#selectPaperTemplateTable").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid');
	}
	// 生成职位体系的树结构
	function initPaperTemplateTree() {
		 $("#selectPaperTemplateTree").jstree({
               "json_data":{
                     "ajax": {
                     	 "type": "post",
                     	"url": "/mainFrame/trainWeb/queryTypeTree",
                        "dataType": "json",
                        "data": {   "rootid": "802" ,"token":sGet("token")}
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
              var oSelectNode = $("#selectPaperTemplateTree").jstree("get_selected");
              console.error(""+getLanguage("auto_1615")+"")
              var id = !$(oSelectNode).attr("id") || $(oSelectNode).attr("id")  === "Root" ? "" :  $(oSelectNode).attr("id")
              OpenSelectPaperTemplateInnerReload({
            	  id: id
              })
        }).bind("load_node.jstree", function (e, data) { 
        	data.inst.open_all(-1);
       	});
	}
	var selectPaperTemplateDom=null;
    function OpenSelectPaperTemplateInner(callBack,param) {
        selectPaperTemplateCallBack = callBack;
        g_OpenSelectPaperTemplateInner_param = param;

        var isMult =  g_OpenSelectPaperTemplateInner_param["isMult"]== "0" ? false: true;
        if (!g_OpenSelectPaperTemplateInner) {  	
        	selectPaperTemplateDom = new Vue({
        		el: "#selectPaperTemplateDlg",
        		data: {
        			data: {},
        			bind: "#selectPaperTemplateTable",

        			multiselect: isMult
        		},
        		methods: {
        			change: function(data){
        				this.data = Object.assign({}, data);
        			},
        			resize: function(flag){
        				if(flag === "open"){
        					$("#selectPaperTemplateTable").setGridWidth(getClientWidth()/1.19*0.85 - 80)
        				}else{
        					$("#selectPaperTemplateTable").setGridWidth(getClientWidth()/1.19 - 80)
        				}        				
        			}
        		}
        	})
       	    initPaperTemplateTree();
        	$("#PaperTemplate_search_bt").click(function(){
        		OpenSelectPaperTemplateInnerReload();
        	});
        	$("#PaperTemplate_search_bt_clear").click(function(){
        		$("#selectPaperTemplateDlg .fitercell").val("");
        		
        	});
        	g_OpenSelectPaperTemplateInner = true;
        	$("#selectPaperTemplateTable").jqGrid({
        		url: '/mainFrame/trainWeb/queryPapersRepository',
	       	    datatype: 'local',
	       	    mtype: 'post',
	       	    height: getClientHeight()/1.2 - 260,
	       		width: getClientWidth()/1.19*0.85 - 80, 
	       		postData : {
					"querycolumn" : JSON.stringify([ 'id','code','name','type','number', 'score','create','createtime']),
					"idcolumn" : "id",
				},
				colNames : ['id',
						''+getLanguage('z_0441')+'',
						''+getLanguage('4000_42')+'',
						''+getLanguage('auto_2184')+'',
						''+getLanguage('auto_2185')+'',
						''+getLanguage('auto_1170')+'',
						''+getLanguage('4000_04')+'',
						''+getLanguage('4000_05')+'',
						],
				colModel : [
						{
							name : 'id',
							width : 60,
							editable : true,hidden:true
						},
						{
							name : 'code',
							width : 150,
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
							formatter:'select',
							editoptions:{value:"0:"+getLanguage("4000_37")+";1:"+getLanguage("4000_36")+""},
							editable : false,
							sortable:false,
						},
						{
							name : 'number',
							width : 200,
							editable : false,
							sortable:false,
						},	{
							name : 'score',
							width : 200,
							editable : false,
							sortable:false,
						},	{
							name : 'create',
							width : 200,
							editable : false
						},	{
							name : 'createtime',
							width : 200,
							editable : false
						}],
	            toolbar: [false, "top"],
				viewrecords : true,
				rowNum:100,
				multiselect: isMult,
				rowList:[100,200,300],			
				sortname: "createtime",
	            sortorder: "desc",    
				loadComplete : function() {
					var table = this;
					setTimeout(function(){	 
						updatePagerIcons(table); 
					}, 0);
					$("#selectPaperTemplateDlg_selectInfoWrap").height($("#selectPaperTemplateDlg_selectInfoWrap")[0].offsetHeight)
				},
				gridComplete: function() {
					// selectPaperTemplateDom.$refs.selectPaperTemplateDlg_selectListRef.gridComplete();
				},
				onSelectRow:function(rowid, status){
					// selectPaperTemplateDom.$refs.selectPaperTemplateDlg_selectListRef.formatData( rowid, status);
					// console.error("this.$refs.input", selectPaperTemplateDom.$refs.selectListRef.formatMessage(rowids, status))
				},
				onSelectAll: function(aRowids, status) {
					// selectPaperTemplateDom.$refs.selectPaperTemplateDlg_selectListRef.formatData(aRowids, status);
				},			
				pager : $("#selectPaperTemplateTable_nav"),
				 
				  ondblClickRow: function (rowid, irow, iCol, e) {
	  
                    },
				loadComplete : function() {
					var table = this;
					setTimeout(function(){

						updatePagerIcons(table);
					 
					}, 0);
					 
				} 

			});
        	$("#selectPaperTemplateTable").jqGrid('navGrid', "#selectPaperTemplateTable_nav" ,
        			{ 	//navbar options
        		edit: false, 
        		add: false, 
        		search:false, 
        		del: false, 
        		refresh: true,
        		refreshicon : 'ace-icon fa fa-refresh green'  });
            $("#selectPaperTemplateDlg").dialog({          
                autoOpen: false,
                width: getClientWidth()/1.19,
                title: ""+getLanguage("auto_2060")+"",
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
                                
                            	selectPaperTemplateOK();
                                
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
        	selectPaperTemplateDom.multiselect = isMult;
        	$("#selectPaperTemplateTree").setGridParam("multiselect",isMult)
        } 
        $("#selectPaperTemplateTree").jstree("deselect_all", true);
        $("#selectPaperTemplateTree").jstree("refresh", -1);
        $("#selectPaperTemplateDlg .fitercell").val("");
        selectPaperTemplateDom.data = {};
        $("#selectPaperTemplateDlg").dialog("open");
        OpenSelectPaperTemplateInnerReload(); 	
        
        return false;
    }


    function selectPaperTemplateOK() {
		 
		var $jqgrid = $("#selectPaperTemplateTable");
		var id = $jqgrid.jqGrid('getGridParam', 'selrow');
		if (id != null) {
			selectPaperTemplateCallBack($jqgrid.jqGrid('getRowData', id));
		}
		
        $("#selectPaperTemplateDlg").dialog("close");
    }
