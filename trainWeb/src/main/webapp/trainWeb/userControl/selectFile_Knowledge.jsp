<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
  
<style>
    #selectFile_KnowDlg{
        display: flex;
    }
    .selectInfoCom{
        border: none !important;
    }
</style>

<div id="selectFile_KnowDlg" title="<spring:message code='auto_616'/>" class="diF" style="display:none">
    <div id="selectFile_KnowDlg_depinfofield" style="height:100%; width:210px ; overflow:auto">
        <div style="max-height: 65vh; width:97% ;margin:0px;padding:0px ; border-bottom-width:0px; border-right-width:0px; display: flex;flex-direction: column">
            <legend><spring:message code="auto_2435"/></legend>
            <div id="EmployeeSelectedDlg_depinfo" style="overflow:auto; flex:1;">
                <div id="PositionTree" style="margin: 5px 0 0 5px;"></div>
            </div>
        </div>
    </div>
    <div id="selectFile_KnowDlg_employeeinfo" style="height:100%;padding:0px; border-left-width:0px; border-bottom-width:0px">
        <legend><spring:message code='x_0706'/></legend>
        <div id="knowledgefilter">
            <div style="display: flex;margin-bottom: 20px;">
                <div  class="col-md-3 ">
                    <label class="col-md-4 control-label no-padding-right" style="margin-top:5px">
                        <spring:message code="4000_42"/>: </label>
                    <div class="col-md-8">
                        <input type="text" v-model="name" class="col-md-12 filter_cell" />
                    </div>
                </div>
                <div style="width: 25%;display: flex;align-items: center;">
                    <label style="width: 80px;" ><spring:message code="auto_1976"/>: </label>
    
                    <select style="flex: 1;" v-model="knowledge" @change="changeKnowledgeType">
    
                        <option value="8"><spring:message code="4000_46_page"/></option>
                        <option value="7"><spring:message code="4000_45_page"/></option>
                        <option value="10"><spring:message code="4000_48_page"/></option>
                        <option value="9"><spring:message code="4000_47_page"/></option>       
                    </select>
                    
                </div>
                <div style="width: 25%;display: flex;align-items: center; margin-left: 25px;">
                    <label style="width: 80px;"> <spring:message code="0000_root"/>: </label>

                    <select style="flex: 1;" v-model="filetype">

                        <option v-if="type=='scorm' || type=='forscorm' " value="1"><spring:message code="z_0030"/></option><!--课件-->
                        <option v-if="type=='office' || type=='forword'" value="2">word</option><!--word-->
                        <option v-if="type=='office' || type=='forexcel'" value="3">excel</option><!--excel-->
                        <option v-if="type=='office' || type=='forpdf'" value="4">pdf</option><!--pdf-->
                        <option v-if="type=='video' || type=='forvideo'" value="5"><spring:message code="z_0028"/></option><!--视频-->
                        <option v-if="type=='image' || type=='forimage'" value="6"><spring:message code="z_0029"/></option><!--图片-->
                        <option v-if="type=='office' || type=='forppt'" value="7">ppt</option><!--ppt-->
                        <%-- <option v-if="type=='scorm'" value="8"><spring:message code="z_0031"/></option>	 --%>
                    </select>
                    
                </div>
                <div  class="col-md-3 ">
                    <div class="btn-group pull-right">
                        <button @click="query"  type='button' class="btn btn-sm btn-primary " id="query_knowledgeRepository">
                            <spring:message code="0000_query" />
                        </button>
                        <button @click="clear" type='button' class="btn btn-sm btn-default " id="clear_knowledgeRepository">
                            <spring:message code="0000_clear" />
                        </button>
                    </div>
                </div>
            </div>
            <div>
                <table id="selectknowledgeTable"></table>
                <div id="selectknowledgePager"></div>
            </div>
        </div>
    </div>
    <div id="selectKnow_hasselectlist" style=" width:180px; padding:0px; overflow:auto; top:6px; margin-left: 10px;display: flex; flex-direction: column">
        <div class="selectInfoWrap" id="selectInfoWrap" style="max-height: 65vh;">
            <table-select-mode 
                 v-bind:bind ="bind" 
                 ref="selectListRef" 
                 v-bind:data="data" 
                 :multiselect="multiselect"
                 v-on:change-func="change" ></table-select-mode>
        </div>
    </div>
</div>
<script type="text/javascript" language="javascript">
    var selectknowledgeCallBack = null;
	var g_OpenselecteknowledgeInner = false;
	var paramData;
	// 初始化右侧选中栏
	var selectDom = new Vue({
		el: "#selectInfoWrap",
		data: {
			data: {},
			bind: "#selectknowledgeTable",
			multiselect: true,
		},
		methods: {
			change: function(data){
				this.data = Object.assign({}, data);
			}
		}
	})
	 if (IsNull(knowledgeland)) {
		 
			var knowledgeland = new Vue({
				el: "#knowledgefilter",
				data: {
					knowledge:"7",
					filetype:"0",
					type:"video",
					name:"",
				},
				methods: {
                    changeKnowledgeType(){
                        InitTree()
                        reload_select_File_Func();
                    },
					query: function(data){
						
						reload_select_File_Func();
					},
					clear:function(data){
						this.name="";
					}
				}
			})
	 }

    function openSelecteknowledgeInner(callBack,param) {
        
        selectknowledgeCallBack = callBack;
        knowledgeland.type=param["type"];
		if(knowledgeland.type=="video"){
			knowledgeland.filetype="5";
		}else if(knowledgeland.type=="office"){
			knowledgeland.filetype="2"
		}else if(knowledgeland.type=="scorm"){
			knowledgeland.filetype="1"
		}

		switch(knowledgeland.type){
			case "forscorm": {
				knowledgeland.filetype="1";
				knowledgeland.knowledge="8";
				break;
			}
			case "forword": {
                knowledgeland.filetype="2";
                knowledgeland.knowledge="7";
				break;
			}
			case "forexcel": {
                knowledgeland.filetype="3";
                knowledgeland.knowledge="7";
				break;
			}
			case "forpdf": {
                knowledgeland.filetype="4";
                knowledgeland.knowledge="7";
				break;
			}
			case "forvideo": {
                knowledgeland.filetype="5";
                knowledgeland.knowledge="9";
				break;
			}
			case "forimage": {
                knowledgeland.filetype="6";
                knowledgeland.knowledge="7";
				break;
			}
			case "forppt": {
                knowledgeland.filetype="7";
                knowledgeland.knowledge="7";
				break;
			}
		}

        paramData=param;
        $("#selectknowledgeTable").jqGrid({
        		  url:param["url"],
        	      datatype: 'local',
        	      mtype: 'post',		 
        	      height: getContentHeight()/1.7,
        		  width: getClientWidth()/1.6,
        		  postData: { "querycolumn": JSON.stringify(['id','resourcetypetext','code', 'name', 'remark','type', 'lastEmployee', 'updatetime','url','viewRight','downLoadRight','hasCollection','filename','preVewUrl','resourcetype'
                  	,'viewcount','collectcount']), "idcolumn": "id" },
                  	colNames: ['id',''+getLanguage('0000_root')+'', ''+getLanguage('auto_638')+'', ''+getLanguage('4000_42')+'', ''+getLanguage('4000_44')+'',''+getLanguage('auto_1667')+'', ''+getLanguage('auto_2453')+'', ''+getLanguage('auto_2352')+'','url','viewRight','downLoadRight','hasCollection','filename','preVewUrl','resourcetype',''+getLanguage('auto_2454')+'',''+getLanguage('auto_2455')+''],
                  	colModel: [
                  		  { name: 'id',width : 80 ,hidden:true},
                     	  { name: 'resourcetypetext',  width : 100},
                     	  { name: 'code',  width : 100, sorttype: "text"},
                          { name: 'name',   width : 200, sorttype: "text"},
                          { name: 'remark',   width : 250,sorttype: "text"}, 
                          { name: 'type' ,width : 100},
                          { name: 'lastEmployee' ,width : 100},
                          { name: 'updatetime',width :180 },
                          { name: 'url',width : 80 ,hidden:true},
                          { name: 'viewRight',width : 80 ,hidden:true},
                          { name: 'downLoadRight',width : 80,hidden:true },
                          { name: 'hasCollection',width : 80,hidden:true },
                          { name: 'filename',width : 80,hidden:true  } ,  
                          { name: 'preVewUrl',width : 80  ,hidden:true },
                      	  { name: 'resourcetype',  width : 100, sorttype: "text",hidden:true},
                      	  { name: 'viewcount',width : 80   },
                      	  { name: 'collectcount',width : 80    }

                     ],/* colModel */
		            //toolbar: [true, "top"],
					viewrecords : true,
					rowNum:30,
					rowList:[30,50,100],
					sortname:"name",
                    sortorder:'asc',
					pager : $("#selectknowledgePager"),
					multiselect: param["multiselect"],
					loadComplete : function() {
						var table = this;
						setTimeout(function(){	 
							updatePagerIcons(table); 
						}, 0);					
					},
					gridComplete: function() {
						selectDom.$refs.selectListRef.gridComplete();
					},
					onSelectRow:function(rowid, status){
						 selectDom.$refs.selectListRef.formatData( rowid, status);
					},
					onSelectAll: function(aRowids, status) {
						 selectDom.$refs.selectListRef.formatData(aRowids, status);
					},
					ondblClickRow: function (rowid, irow, iCol, e) {

					{
						if ( !param["multiselect"]) {
							selectDom.$refs.selectListRef.formatData( rowid, status);
							setTimeout(() => {
								selectknowledgeOK();
                                selectDom.data = {};
							}, 50);

						}
					}
				},
				});
        $("#selectknowledgeTable").jqGrid('navGrid',"#selectknowledgePager",{
            edit : false,
            del : false,
            add : false,
            search : false,
            refresh : true,
            refreshicon : 'ace-icon fa fa-refresh green'
        });
            
        if (!g_OpenselecteknowledgeInner) {
        	$("#clear_knowledgeRepository").click(function(){
        		
        		$(".filter_cell").val("");
        		$("#filter_type_repo").val("-1");
        	})
        	g_OpenselecteknowledgeInner = true;
        	
            $("#selectFile_KnowDlg").dialog({
                autoOpen: false,
                width:getClientWidth()/1.19,
                // width:'auto',
                title: ""+getLanguage("auto_2600")+"",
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
                                selectknowledgeOK();
                                selectDom.data = {};
							    $.jgrid.gridUnload('#selectknowledgeTable')

                            }
                        },/*button确定  */
         				{
                        	  text:"<spring:message code='0000_cancle'/>",
                            "class": "btn btn-default btn-minier",
                            click: function () {
                            	selectDom.data = {};
                                $(this).dialog("close");
							    $.jgrid.gridUnload('#selectknowledgeTable')

                            }
                        }
                    ],/* 按钮 */
                close: function () {
                    $.jgrid.gridUnload('#selectknowledgeTable')

                }
            });
        }
        if(param["multiselect"]){
        	$("selectInfoWrap").show();
        	selectDom.multiselect = true;
        	$("#selectknowledgeTable").setGridWidth(getClientWidth()/1.6);
        }else{
        	$("selectInfoWrap").hide();
        	selectDom.multiselect = false;
        	$("#selectknowledgeTable").setGridWidth(getClientWidth()/1.6 - 60);
        }
        InitTree()
		$('#selectknowledgeTable').jqGrid("clearGridData");
        reload_select_File_Func();

        $("#selectFile_KnowDlg").dialog("open");
        return false;
    }

    function selectknowledgeOK() {  //将选择的行打包json数组输出
    	var select = selectDom.$refs.selectListRef.getValue();
    	if(select.length> 0){
   			selectknowledgeCallBack(select);
        }
        // console.log('selcet param',select);
        $("#selectFile_KnowDlg").dialog("close");
    }

    function reload_select_File_Func(){
    	var oSelectNode = $("#PositionTree").jstree("get_selected");
        if ($(oSelectNode).attr("notetype") == "type") {
            return;
        }
        var nodeid =$(oSelectNode).data("id");
        
    	
    	var param = {
    			"id":nodeid || knowledgeland.knowledge,
    			"type":knowledgeland.filetype,
    		 	"ptype":knowledgeland.type,
    		 	"name" : knowledgeland.name
            };
        if(!paramData?.multiselect){
            var myGrid = $("#selectknowledgeTable"); 
            $("#selectknowledgeTable_cb").hide();
        }
        $('#selectknowledgeTable').jqGrid("clearGridData");
        $("#selectknowledgeTable").jqGrid('appendPostData', param);
        $("#selectknowledgeTable").jqGrid('setGridParam', {
            datatype : 'json',
            multiselect: paramData["multiselect"],
        }).trigger('reloadGrid');
    		
    }
    
    function InitTree() {

        $("#PositionTree") .jstree({ "json_data":
                {
                    "ajax": {
                        "type": "post",
                        "url":  "/mainFrame/trainWeb/queryTypeTree",
                        "dataType": "json"  ,
                        "data": {   "rootid": knowledgeland.knowledge,"token":sGet("token") }
                    }
                },
                "contextmenu": {
                    select_node: true,
                    items: getMenu
                },
                "themes": {
                    "theme": "apple"
                },
                "plugins": ["themes", "json_data", "ui", "contextmenu" ]
                }) 
            .bind("select_node.jstree", function (data) {
                reload_select_File_Func()

            }).bind("load_node.jstree", function (e, data) { data.inst.open_all(-1); });

        }
    
    function getMenu(node){
        var menuitems = {};
        menuitems["create"] = null;

        var hasSetUserRight = false;
        
        SendRequest( "/mainFrame/trainWeb/queryResourceAdminRight", function (data) {
            hasSetUserRight = (data["right"] == "true");
        },{"id":$("#PositionTree").jstree("get_selected").data("id")});
        
        if (hasEditRight()) {
            menuitems["rename"] = {
                "separator_before": false,
                "separator_after": true,
                "label": ""+getLanguage("3000_45")+"",
                "icon": "images/jstreeicon/page_white_edit.png",
                "action": function (obj) {
                    var oSelectNode = $("#PositionTree").jstree("get_selected");                     
                    OnModifyType();
                }

            };
        } else{
            menuitems["rename"] = null;
        }

        if (hasDelRight()) {{
                menuitems["remove"] = {
                    "separator_before": false,
                    "separator_after": true,
                    "label": ""+getLanguage("0000_title_del")+"",
                    "icon": "images/jstreeicon/cut.png",
                    "action": function (obj) {
                        var oSelectNode = $("#PositionTree").jstree("get_selected");

                        if ($(oSelectNode).attr("notetype") == "type") {
                            DelNodeType();
                        }
                        else {
                            DelNodeNode();
                        }
                    }
                };
            }
        }else{
            menuitems["remove"] = null;
        }  
        if (hasAddRight()) {
            menuitems["create"] = {
                "separator_before": false,
                "separator_after": true,
                "label": ""+getLanguage("auto_1552")+"",
                "icon": "images/jstreeicon/page_white_add.png",
                "action": function (obj) {
                    var oSelectNode = $("#PositionTree").jstree("get_selected");
                    AddNodeType();
                }
            };
            
        } else {
            menuitems["create"] = null;
        }
            

        if (hasSetRight()) {
            menuitems["createAdmin"] = {
                "separator_before": false,
                "separator_after": true,
                "label": ""+getLanguage("auto_2451")+"",
                "icon": "images/jstreeicon/page_white_add.png",
                "action": function (obj) {

                    var oSelectNode = $("#PositionTree").jstree("get_selected");
                    
                    
                    
                    $('#adminTable').jqGrid("clearGridData");
                    $("#adminTable").jqGrid('appendPostData', {
                        "id" : $(oSelectNode).data("id") 
                    });
                    $("#adminTable").jqGrid('setGridParam', {
                        datatype : 'json'
                    }).trigger('reloadGrid');
                    
                    
                    
                    $("#admindlg").dialog("open");
                    
                }
            };
        }
        
        if(hasSetUserRight) 
        {
            menuitems["createUser"] = {
                "separator_before": false,
                "separator_after": true,
                "label": ""+getLanguage("auto_2452")+"",
                "icon": "images/jstreeicon/page_white_add.png",
                "action": function (obj) {


                    reloadResourceItemRight(); 
                    
                    
                    
                    $("#userdlg").dialog("open");
                    
                }
            };
        }
        
        
        {
            menuitems["ccp"] = null;
        }

        
        menuitems["reflashtree"] = {
            "separator_before": false,
            "separator_after": true,
            "label": ""+getLanguage("3000_47")+"",
            "icon": "images/jstreeicon/door.png",
            "action": function (obj) { reflashtree(); }

        };
        
        return menuitems;
    }
    
</script>


