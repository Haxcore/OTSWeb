var EventMsg;


var title_editTableFieldForNote = ""+getLanguage("auto_2654")+":"+getLanguage("auto_1649")+"";
var title_editTableFieldForDeal = ""+getLanguage("4000_07")+":"+getLanguage("auto_1649")+"";

var Layout = new Vue({
	el: "#pagesWrap",
	data: function() {
		return {
            filterName:'',
			configData: [
                {
                    type: "text",
                    label: ""+getLanguage("auto_2701")+"：",
                    key: "name",
                    placeholder: ""
                },
            ]
		}
	},
	methods: {
		resize() {
			setTimeout(function() {
				resizectrl();
				 $("#FlowTableTable").setGridWidthFormat($("#Iteminfo").width());
				 //$(".ui-jqgrid-htable").css("width", "100%")
				 
			}, 100)
        },
        search(data) {
            var oSelectNode = $("#CompentsationTree").jstree("get_selected");
            var id
            if(oSelectNode && oSelectNode.length > 0){
                id = $(oSelectNode).data("id")
            }
            reloadtable(id,data.name)
        }
	}
})
// 编辑审批或者制单
var editActionDlgVue = new Vue({
	el: "#editActionDlg",
	data: function(){
		return {}
	}
})
// 添加工作流
var workflowDlgVue = new Vue({
	el: "#workflowDlg",
	data: function(){
		return {}
	}
})
// 决策的dialog
var EditDecDlgVue = new Vue({
	el:"#EditDecDlg",
	data: function() {
		return {}
	}
})

// 编辑流转的校验格式单独验证
$("form").validate({
	rules: {
		trueRule: "required"
	},
	messages: {
		trueRule: ""+getLanguage("auto_2655")+""
	}
})

function InitTree() {
    var menuitems = {};
    menuitems["create"] = null;
    menuitems["create"]=null;
    menuitems["rename"]=null; 
	menuitems["remove"] = null;
	menuitems["ccp"] = null;
	menuitems["reflashtree"] = {
		"separator_before" : false,
		"separator_after" : true,
		"label" : ""+getLanguage("3000_47")+"",
		"icon" : "images/jstreeicon/door.png",
		"action" : function(obj) {
			reloadtable();
			//reflashtree();
		}
	};
	// call `.jstree` with the options object
	$("#CompentsationTree").jstree({
		// the `plugins` array allows you to configure the active plugins on this instance
		// it makes sense to configure a plugin only if overriding the defaults
		"json_data" : {
			"ajax" : {
				"type" : "post",
				"url" : "/mainFrame/workflow/queryWFTypeTree",
				"dataType" : "json",
				"data":{"token":sGet("token")}
			}
		},
		"contextmenu" : {
			select_node : true,
			items : menuitems
		},
		"themes" : {
			"theme" : "apple"
		},
		"plugins" : [ "themes", "json_data", "ui", "contextmenu" ]
	}).bind("select_node.jstree", function() {
		reloadtable();
	}).bind("load_node.jstree", function(e, data) {
		 data.inst.open_all(-1);
		 //初始化的时候默认加载最顶层的数据
		 var oSelectNode = $("#CompentsationTree").jstree("get_selected");
		 if(!(oSelectNode && oSelectNode.length > 0)){
			 var treeData = data.inst.get_json();
			 var id = treeData && treeData.length > 0 ? treeData[0].metadata.id : void 0;
			 if(id){
				 reloadtable(id)
			 }
		 }
	});
}
function reloadtable(id,proname) {
	var oSelectNode = $("#CompentsationTree").jstree("get_selected");
	if(oSelectNode && oSelectNode.length > 0){
		id = $(oSelectNode).data("id")
	}
	$('#FlowTableTable').jqGrid("clearGridData");
	$("#FlowTableTable").jqGrid('appendPostData', {
		"id" : id,
		"name" : proname
	});

	$("#FlowTableTable").jqGrid('setGridParam', {
		datatype : 'json'
	}).trigger('reloadGrid');
}
// 增加iframeResizeLoad事件， resize的时候调用
function iframeResizeLoad() {
	resizectrl();
	$("#FlowTableTable").setGridWidth( $("#Iteminfo").width());
}
/**
 * 界面初始化的事件
 * 1. 初始化树结构 
 */
$(function() {
	InitTree();
});

function InitWFList() {
	var width = $("#Iteminfo").width();
    $("#FlowTableTable").cacheGrid({
    	loadError:function(){parent.reload();},
        url: "/mainFrame/workflow/querywf",
        width: width,
        height: getClientHeight() - 130,
        pager: "#FlowTable_nav",
        rownumbers: true,
        mtype: 'post',
        datatype:"local",
        autoWidth: true,
        postData: { "querycolumn": JSON.stringify(['id', 'name','state','system', 'table', 'wfVersion', 'tableid'/*,'type'*/, 'oper','Des']), "idcolumn": "id" },
        colNames: [''+getLanguage('auto_638')+'', ''+getLanguage('4000_42')+'',''+getLanguage('auto_2656')+'', ''+getLanguage('auto_2648')+'', ''+getLanguage('auto_2657')+'',''+getLanguage('auto_2085')+'', ''+getLanguage('auto_2657')+'ID',''+getLanguage('4000_07')+'', ''+getLanguage('auto_1209')+''],
        colModel: [
            { name: 'id', classes: "tomit", index: 'id', sorttype: "text", hidden: true, hidedlg: true },
            { name: 'name', classes: "tomit", sortable: false, index: 'name', sorttype: "text", title: false, width: 300},
	        { name: 'state', classes: "tomit", sorttype: "text",  align:'center', title: false, sortable: false, width:40 , hidden: true, hidedlg: true},
	        { name: 'system', classes: "tomit",  align:'center', sorttype: "text", title: false , sortable: false, width:40},
            { name: 'table', classes: "tomit", sortable: false, sorttype: "text" },
            { name: 'wfVersion', classes: "tomit", sortable: false, sorttype: "text", align:'center', width:40},
            { name: 'tableid', classes: "tomit", sorttype: "text" ,  sortable: false,hidden:true},
            {
            	name: 'oper', 
            	index: "oper", 
            	align: 'center', 
            	title: false, 
            	classes: "tomit",
            	sorttype: "text"/* ''+getLanguage('auto_2658')+''*/, 
            	formatter: function (cellvalue, options, rowObject) {
                    var Fun = "onclick=endwf(this)";
                    var delsign = " onclick=design(this) ";
                    var ref = "onclick=reftable(this)";

                    if(g_hasEditRight != "null"){
                    	var oper = " <button type='button'  class='btn btn-primary btn-sm ' " + delsign + " rowid='" + options.rowId + "' >"+getLanguage("auto_2659")+"</button> ";
                    	//+ " <button  class='btn btn-primary btn-sm'  style='margin-left:10px' href='#' " + Fun + " rowid='" + options.rowId + "' >"+getLanguage("auto_2660")+"</button> ";
                    	return oper;
                	}
                    return "";
                }

            },
            { name: 'Des', classes: "tomit lastCols", sortable:false, index: 'Des', sorttype: "text" , hidden:true}
                        
        ],
        ondblClickRow: function (rowid, irow, iCol, e) {
            $("#FlowTableTable_edit").trigger('click');
        },
        sortname: "name",
        sortord:"asc",
        viewrecords: true, 
        rowNum: 30,
        rowList: [30, 50, 80] 
      
    }, "work_flow_cache");
    $("#filter").show();
//  $(' <button class="btn btn-primary btn-sm" id="FlowTableTable_close">'+getLanguage('auto_2661')+'</button> ').appendTo($("#operarea_"));
  //  $(' <button class="btn btn-primary btn-sm" id="FlowTableTable_open">'+getLanguage('auto_2656')+'</button> ').appendTo($("#operarea_"));
   // setJqgridWidthAutoAttr("FlowTableTable", "FlowTable_nav");
    $("#FlowTableTable_add").click(function () {
    	var selectedNode = ($("#CompentsationTree")
				.jstree("get_selected"));
		
		if(selectedNode == null)
			{
			OpenMsgDlg(""+getLanguage("auto_2662")+" "+getLanguage("auto_2663")+"");
			return;
			}
        $("#NewWFDlg_name").val("");
        $("#NewWFDlg_Desc").val("");
        $("#NewWFDlg").dialog("option", "title", title_addWF);
        $("#NewWFDlg").dialog("open");
    });
    $("#FlowTableTable_edit").click(function () {
        var id = $('#FlowTableTable').jqGrid('getGridParam', 'selrow');
        if (id == null) {
            OpenMsgDlg(""+getLanguage("0000_okdlg")+"", proedit);
            return;
        }
        var rowdata = $('#FlowTableTable').jqGrid('getRowData', id);
        if (rowdata["system"] == ""+getLanguage("auto_676")+"") {
            OpenMsgDlg(""+getLanguage("0000_okdlg")+"", ""+getLanguage("auto_2664")+"");
            return;
        }
        $("#NewWFDlg_name").val(rowdata["name"]);
        $("#NewWFDlg_Desc").val(rowdata["Des"]);
        $("#NewWFDlg").dialog("option", "title", title_editWF);
        $("#NewWFDlg").dialog("open");
    });
    $("#FlowTableTable_close").click(function () {
        var id = $('#FlowTableTable').jqGrid('getGridParam', 'selrow');
        if (id == null) {
            OpenMsgDlg(""+getLanguage("0000_okdlg")+"", ""+getLanguage("auto_2665")+"");
            return;
        }
        OpenConfirmDlg(""+getLanguage("0000_okdlg")+"", ""+getLanguage("auto_2666")+"?", function () {
            var id = $('#FlowTableTable').jqGrid('getGridParam', 'selrow');
            PostRequest(g_root + "/server/AjaxWorkFlowServer.aspx", { "oper": "closewf", "id": id }, function (data) {
                if (data["result"] == "success") {
                    $("#FlowTableTable").trigger('reloadGrid');
                }
                else {
                    OpenMsgDlg(""+getLanguage("0000_okdlg")+"", data["outparam"]);
                }

            });
        });
    });

    $("#FlowTableTable_open").click(function () {
        var id = $('#FlowTableTable').jqGrid('getGridParam', 'selrow');
        if (id == null) {
            OpenMsgDlg(""+getLanguage("0000_okdlg")+"", ""+getLanguage("auto_2665")+"");
            return;
        }
        OpenConfirmDlg(""+getLanguage("0000_okdlg")+"", ""+getLanguage("auto_2667")+"?", function () {
            var id = $('#FlowTableTable').jqGrid('getGridParam', 'selrow');
            
        });
    });
    $("#FlowTableTable_del").click(function () {
        var id = $('#FlowTableTable').jqGrid('getGridParam', 'selrow');
        if (id == null) {
            OpenMsgDlg(""+getLanguage("0000_okdlg")+"", prodel);
            return;
        }
        var rowdata = $('#FlowTableTable').jqGrid('getRowData', id);
        if (rowdata["system"] == ""+getLanguage("auto_676")+"") {
            OpenMsgDlg(""+getLanguage("0000_okdlg")+"", ""+getLanguage("auto_2668")+"");
            return;
        }
        OpenConfirmDlg(""+getLanguage("0000_okdlg")+"", ""+getLanguage("auto_2669")+"?", function () {
            var id = $('#FlowTableTable').jqGrid('getGridParam', 'selrow');
            PostRequest(g_root + "/server/AjaxWorkFlowServer.aspx", { "oper": "delwf", "id": id }, function (data) {

                if (data["result"] == "success") {
                    $("#FlowTableTable").jqGrid("delRowData", id);
                }
                else {
                    OpenMsgDlg(""+getLanguage("0000_okdlg")+"", data["outparam"]);
                }

            });
        });
    });


  //  $("#mycanvas").attr("height",  getContentHeight()-200);
 //   $("#mycanvas").attr("width",  getContentWidth() - 130);

    $("#mycanvas").attr("height", 2000);
    $("#mycanvas").attr("width", 2000);
    $("#FlowTableTable").jqGrid('navGrid', "#FlowTable_nav", {
        edit: false, add: false,
        
        addfunc:function(){
        	var selectedNode = ($("#CompentsationTree")
    				.jstree("get_selected"));
    		
    		if(selectedNode.length == 0)
    			{
    			OpenMsgDlg(""+getLanguage("auto_2670")+"");
    			return;
    			}
        	$("#workflowDlg_name").val("");
            $("#workflowDlg").dialog("open");
        	
        },
        
        del: false,
        delfunc:function(){

        	var $jqgried = $("#FlowTableTable");
			var selectid = $jqgried.jqGrid('getGridParam',
					'selrow');
			if (selectid  == null) {
				OpenMsgDlg(""+getLanguage("auto_2671")+"");
				return;
			}							
			
			var param = {
				"id" :  selectid 
			};
            OpenConfirmDlg(  ""+getLanguage("auto_1538")+"?", function (param) {
			PostRequest("/mainFrame/workflow/delworkflow",
					function(data) {
						if (data["result"] == 'Failed') {
							OpenMsgDlg(data["param"]);
						}
						reloadtable();
					}, param);
            },param);
            
        	
        },
        
       search: false , edittitle: ""+getLanguage("auto_2672")+"",addtitle:""+getLanguage("auto_2673")+"",deltitle:""+getLanguage("auto_2674")+""
    });

   
    $("#workflowDlg").dialog({ 
    	closeText: ""+getLanguage("0000_close")+"",
        autoOpen: false,
        title:""+getLanguage("3000_114")+"",
        closed: true,
        appendTo: "form",
        width: 400,
      
        modal: true,
        open : function() { 
			$(this).bind("keypress.ui-dialog", function(event) {				 
				if (event.keyCode == $.ui.keyCode.ENTER) {					 
						event.stopPropagation();
						return false;
				}
			});
		},	
        buttons:
       	 [{
                text:""+getLanguage("0000_ok")+"",
                 "class": "btn btn-primary btn-minier",
                 click:function () {	 
                		var selectedNode = ($("#CompentsationTree")
								.jstree("get_selected"));
                		
                		if(selectedNode == null)
                			{
                			OpenMsgDlg(""+getLanguage("auto_2662")+" "+getLanguage("auto_2663")+"");
                			return;
                			}
                		
                		if(!$(".workflowDlg_needcheck").valid())
                			{
                			return;
                			}
                		
                	    PostRequest(  "/mainFrame/workflow/addWorkFlow", function (data) {
                	    	if(data["result"] == "success")
                	    		{
                	    		reoadtable();
                	    		
                	    		 $("#workflowDlg").dialog("close");
                	    		 
                	    		}
                	    	else
                	    		{
                	    		OpenMsgDlg(data["param"]);
                	    		}
                	    	
                	    }, {
                	    	"name":$("#workflowDlg_name").val(),
                	    	"parentid":$(
									selectedNode)
									.data(
											"id")
                	    	
                	    });
                      }

                },
                {
                text:""+getLanguage("0000_cancle")+"",
                 "class": "btn btn-default btn-minier",
                 click:function () {   $(this).dialog("close");}

                },
                ]

 
    });
  //  setJqgridWidthAutoAttr("FlowTableTable", "FlowTable_nav");

    $("#Field").click(function () {
        $('#nextemployeetablefieldTable').jqGrid("clearGridData");

       
        PostRequest( "/mainFrame/workflow/querytablefieldfornextemployee", function (data) {
            $.each(data, function (index, value) {
            	 $.each(value, function (i, v) {
            		 value[i].name=getLanguage(value[i].name);
            	 });
                $('#nextemployeetablefieldTable').jqGrid("addRowData", value["id"], value);
            });
            $("#nextemployeetablefieldDlg").dialog("option", "title", title_editTableFieldForDeal);

            $("#nextemployeetablefieldDlg").dialog("open");
        },{"wfid": $('#FlowTableTable').jqGrid('getGridParam', 'selrow') });


    });
    
    $("#editdlg").dialog({ closeText: ""+getLanguage("0000_close")+"",
        autoOpen: false,
        title:""+getLanguage("auto_2659")+"",
        closed: true,
        appendTo: "form",
        width: getContentWidth() - 50,
        height: getContentHeight() - 100,
        draggable: true,
        resizable: false,
        modal: true,
        buttons:
       	 [{
                text:""+getLanguage("auto_1217")+"",
                 "class": "btn btn-primary btn-minier",
                 click:function () {
                     SubEdit(function () {

                         EventMsg.clearShape();
                         var oSelectNode = $("#CompentsationTree").jstree("get_selected");
                         $("#FlowTableTable").jqGrid("clearGridData");
                         $("#FlowTableTable").jqGrid('appendPostData', { "id": $(oSelectNode).data("id") });

                         $("#FlowTableTable").jqGrid('setGridParam', { datatype: 'json' }).trigger('reloadGrid');

                         $("#editdlg").dialog("close");
                     });}

                },
                {
                text:""+getLanguage("0000_cancle")+"",
                 "class": "btn btn-default btn-minier",
                 click:function () {    EventMsg.clearShape(); $(this).dialog("close");}

                },
                ]

 
    });
 
    resizectrl();


}

function design(target) {
    var rowdata = $('#FlowTableTable').jqGrid('getRowData', $(target).attr("rowid"));
    $('#FlowTableTable').jqGrid('setSelection', $(target).attr("rowid"), false);
    $("#editdlg").dialog("option", "title", rowdata["name"]);
    InitDraw(EventMsg, $(target).attr("rowid"));
    $("#editdlg").dialog("open");
}

function reftable(target) { 
}
function UpdateDecRuleOptionItemById(data, id) {
    var obj = document.getElementById(id);

    for (var i = obj.options.length - 1; i > 0; --i) {

        obj.options.remove(i);
    }

    $.each(data, function (index, key) {

        var t = document.createElement("OPTION");
        t.text = key;
        t.value = key;
        obj.add(t); 

    });

}

function hideoperParam1   () {
    $("#paramvalue").val("");
    $("#paramvalueID").val("");
    $("#operParam1").hide();
}
function hideoperParam2   () {
    $("#param_quarters").val("");
    $("#param_quartersID").val(""); 
    $("#operParam2").hide();
}
    function hideoperParam4() {
        $("#param_dep").val("");
        $("#param_depid").val("");
        $("#operParam4").hide();
    }

    
function hideoperParam3  () {
    $("#operParam3").hide();
    $("#Field").val("");
}
function editNode() {

    this.curShape = null;
    this.historyValue = null;
    this.open = function () {
        if (this.curShape.type == "decision") {
            // 每次打开，先保存旧的多语言key
            this.historyValue = edit.curShape.TrueRule.split('@')
            let list = edit.curShape.TrueRule.split('@')
            let newValue = list.map(item=>{
                if (!item) {
                    return '';
                }
                let str = item.substring(0, 6)
                let endStr = item.substring(6)
                return localStorage.getItem(str)?(localStorage.getItem(str)+endStr):item;
            })
            if (list.length == 1 && list[0] == 'x_0735') {
                newValue[0] = '@' + newValue[0];
            }

            $("#decName").val(edit.curShape.title);
            $("#TrueTitle").val(edit.curShape.refTrueTitle);
            $("#FalseTitle").val(edit.curShape.refFalseTitle);
            $("#TrueRule").val(IsNull(edit.curShape.TrueRule) ? "" : newValue.join('@'));
            $("#notype").prop({ checked: edit.curShape.falseisnopass });
            $("#EditDecDlg").dialog("open");

        } else if (this.curShape.type == "end"
        ) {

            $(".comminfo").hide();
            $(".deal").hide();
            $(".noteinfo").show();
            $("#note_CreaterEmployee").prop({ checked: edit.curShape.note_CreaterEmployee });
            $("#note_employee").val(edit.curShape.note_employee);
            $("#note_employeeid").val(edit.curShape.note_employeeid);
            $("#note_refQuarters").val(edit.curShape.note_refQuarters);
            $("#note_refQuartersid").val(edit.curShape.note_refQuartersid);
            $("#note_Quarters").val(edit.curShape.note_Quarters);
            $("#note_Quartersid").val(edit.curShape.note_Quartersid);
            $("#note_TableField").val(edit.curShape.note_TableField);
            $("#editActionDlg").dialog("option", "width", 900);
            $("#editActionDlg").dialog("open");
        }
        else if (this.curShape.type == "action"
        ) {
            $(".edittable tr").show();
            $("#dealmaxtime").val(edit.curShape.dealmaxtime);
            setSelectIndexByValue("operType", edit.curShape.dealtype); 
            if ( 
            		edit.curShape.dealtype == "2") {
               	  hideoperParam1();
                     hideoperParam2();
                     hideoperParam4();
     				$("#operParam3").show();
                   
               }

              if (edit.curShape.dealtype == "0" ) {
                $("#paramvalue").val(edit.curShape.paramValue);
                $("#paramvalueID").val(edit.curShape.paramID);
                hideoperParam2();
                hideoperParam3();
                hideoperParam4();
            }
              if (edit.curShape.dealtype == "8" ) {
                  $("#param_dep").val(edit.curShape.paramValue);
                  $("#param_depid").val(edit.curShape.paramID);
                  hideoperParam2();
                  hideoperParam3();
                  hideoperParam4();
              }
              if (edit.curShape.dealtype == "9" ) {
                  $("#param_quarters").val(edit.curShape.paramValue);
                  $("#param_quartersID").val(edit.curShape.paramID);
               //   hideoperParam2();
              	$("#operParam2").show();
                  hideoperParam3();
                  hideoperParam4();
              }
            setSelectIndexByValue("actiontype", edit.curShape.actionType);

            var value = getSelectValue("actiontype");

            if (value == "0") {
                $("#editActionDlg").dialog("option", "width", 500);
                $(".deal").hide();
            }
            else if (value == "1") {
                $("#editActionDlg").dialog("option", "width", 900);
                $(".deal").show();
            }

            this.initparamstate();
                $("#editActionDlg").dialog("open");
              //  $("#paramvalue").val(edit.curShape.paramValue);
              //  $("#paramvalueID").val(edit.curShape.paramID);
                

                if (edit.curShape.dealtype == "0" ) {
                  $("#paramvalue").val(edit.curShape.paramValue);
                  $("#paramvalueID").val(edit.curShape.paramID);
               
              }
                if (edit.curShape.dealtype == "8" ) {
                    $("#param_dep").val(edit.curShape.paramValue);
                    $("#param_depid").val(edit.curShape.paramID);
                  
                }
                if (edit.curShape.dealtype == "9" ) {
                    $("#param_quarters").val(edit.curShape.paramValue);
                    $("#param_quartersID").val(edit.curShape.paramID);
                  
                }
                
                if (edit.curShape.dealtype == "2" ) {
                    $("#Field").val(edit.curShape.paramValue);
                    $("#Fieldid").val(edit.curShape.paramID);
                 
                }
                $("#needsign").val(edit.curShape.needsign);
                $("#ActionName").val(edit.curShape.title);
                $("#needalldeal").prop({ checked: edit.curShape.needalldeal });
                $("#oper_argee").prop({ checked: edit.curShape.oper_argee });
                $("#oper_disagree").prop({ checked: edit.curShape.oper_disagree });
                $("#oper_save").prop({ checked: edit.curShape.oper_save });
               
                $("#oper_checkex").prop({ checked: edit.curShape.oper_check });

                $("#oper_change").prop({ checked: edit.curShape.oper_change });
                $("#caneditfield").val(edit.curShape.caneditfield);
                $("#caneditfieldid").val((edit.curShape.caneditfieldid));
                $("#oper_sub").prop({ checked: edit.curShape.oper_sub });
                $("#oper_delete").prop({ checked: edit.curShape.oper_delete });
                $("#note_CreaterEmployee").prop({ checked: edit.curShape.note_CreaterEmployee });

                $("#note_employee").val(edit.curShape.note_employee);
                $("#note_employeeid").val(edit.curShape.note_employeeid);
                $("#note_refQuarters").val(edit.curShape.note_refQuarters);
                $("#note_refQuartersid").val(edit.curShape.note_refQuartersid);
                $("#note_Quarters").val(edit.curShape.note_Quarters);
                $("#note_Quartersid").val(edit.curShape.note_Quartersid);
                $("#note_TableField").val(edit.curShape.note_TableField);

           


        }
    }
  
    this.initparamstate  = function () {

        var that = this;
        var value = getSelectValue("operType");
        if (value == 2) {
            hideoperParam1();
            hideoperParam2();
            hideoperParam4();
            $("#operParam3").show();
        } if (value == 8) {
            hideoperParam3();
            hideoperParam2();
            hideoperParam1();
            $("#operParam4").show();
        }
        if (value == 9) {
            hideoperParam3();
            hideoperParam4();
            hideoperParam1();
            $("#operParam2").show();
        }
        else if (value == 0) {
            hideoperParam4();
            hideoperParam2();
            hideoperParam3();
            $("#operParam1").show();
        }
        else if (value == 1 ||
            6 == value ||
            3 == value ||
            4 == value ||
            5 == value ||
            6 == value ||
            7 == value ||
            10 == value) {
            hideoperParam1();
            hideoperParam2();
            hideoperParam3();
            hideoperParam4();
        }
        else if (value == 5) {

            hideoperParam1();
            hideoperParam2();
            hideoperParam4();
            $("#operParam3").show();
        }


    }


    let _that = this
    this.init = function () {


        $("#operType").change(this.initparamstate
        );

        $("#editActionDlg").dialog({ closeText: ""+getLanguage("0000_close")+"",
            autoOpen: false,
            title: ""+getLanguage("auto_2675")+"",
            width: 520,
            modal: true,
            appendTo: "form",
            buttons: 
            	 [{
                     text:""+getLanguage("0000_ok")+"",
                      "class": "btn btn-primary btn-minier",
                      click:function () {
                          if (edit.curShape.type == "action") {
                              if (!$("#ActionName").valid()) {
                                  return;
                              }
                          
                          edit.curShape.dealmaxtime = $("#dealmaxtime").val();
                          edit.curShape.dealtype = getSelectValue("operType");
                         
                          
                          if (edit.curShape.dealtype == "0" && getSelectValue("actiontype") == "1") {
                        	  if(!($("#paramvalue").val() && $("#paramvalueID").val())){
                        		  OpenMsgDlg(""+getLanguage("auto_2676")+"", function() {})
                        		  return;
                        	  }
                              edit.curShape.paramValue = $("#paramvalue").val();
                              edit.curShape.paramID = $("#paramvalueID").val();
                          } 
                          if (edit.curShape.dealtype == "2"  ) {
                              edit.curShape.paramValue = $("#Field").val();
                              edit.curShape.paramID = $("#Fieldid").val();
                          } 
                          
                          if ( edit.curShape.dealtype == "8") {
                              edit.curShape.paramValue = $("#param_dep").val();
                              edit.curShape.paramID = $("#param_depid").val();
                          } 
                          if ( edit.curShape.dealtype == "9") {
                              edit.curShape.paramValue = $("#param_quarters").val();
                              edit.curShape.paramID = $("#param_quartersID").val();
                          }
                          if ( edit.curShape.dealtype == "10") {
                            edit.curShape.paramValue = "handler";
                            edit.curShape.paramID = "handler";
                          }

                          edit.curShape.needalldeal = $("#needalldeal").is(":checked");
                          edit.curShape.oper_argee = $("#oper_argee").is(":checked");

                          edit.curShape.oper_disagree = $("#oper_disagree").is(":checked");
                          edit.curShape.oper_save = $("#oper_save").is(":checked");
                          edit.curShape.oper_check = $("#oper_check").is(":checked");
                          edit.curShape.oper_change = $("#oper_change").is(":checked");

                          edit.curShape.oper_sub = $("#oper_sub").is(":checked");
                          edit.curShape.oper_delete = $("#oper_delete").is(":checked");
                          edit.curShape.actionType = getSelectValue("actiontype");
                          edit.curShape.title = $("#ActionName").val();
                          edit.curShape.needsign = $("#needsign").val();
                          
                         
                      }

                          edit.curShape.note_CreaterEmployee = $("#note_CreaterEmployee").is(":checked");


                          edit.curShape.caneditfield = $("#caneditfield").val();
                          
                          edit.curShape.caneditfieldid = ($("#caneditfieldid").val());
                          edit.curShape.note_employee = $("#note_employee").val();
                          edit.curShape.note_employeeid = $("#note_employeeid").val();
                          edit.curShape.note_refQuarters = $("#note_refQuarters").val();
                          edit.curShape.note_refQuartersid = $("#note_refQuartersid").val();
                          edit.curShape.note_Quarters = $("#note_Quarters").val();
                          edit.curShape.note_Quartersid = $("#note_Quartersid").val();
                          edit.curShape.note_TableField = $("#note_TableField").val();

                        
                          EventMsg.draw();

                          $(this).dialog("close");}

                     },
                     {
                     text:""+getLanguage("0000_cancle")+"",
                      "class": "btn btn-default btn-minier",
                      click:function () {  $(this).dialog("close");}

                     },
                     ],
            close: function () {

            }
        });


        $("#TrueRule").click(function () {

            openwfRuleEditDlg(function (data, historyValue) { 
                $("#TrueRule").val(data); 
                _that.historyValue = historyValue;
            }, $("#TrueRule").val(), $('#FlowTableTable').jqGrid('getGridParam', 'selrow'), _that.historyValue);
        });
        $("#EditDecDlg").dialog({ closeText: ""+getLanguage("0000_close")+"",
            autoOpen: false,
            title: ""+getLanguage("auto_2677")+"",
            width: 650,
            modal: true,
            appendTo: "form",
            buttons: [{
                text:""+getLanguage("0000_ok")+"",
                "class": "btn btn-primary btn-minier",
                click:function () { 
                	if(!$(".EditDecDlg_needcheck").valid()){
                		return;
                    }
                    console.log(_that.historyValue);
                    let langList = []
                    _that.historyValue.forEach(item=>{
                        if(item){
                            let str = item.substring(0, 6)
                            let val = localStorage.getItem(str)?localStorage.getItem(str):item
                            if(!localStorage.getItem(str)){
                                str = item
                            }
                            langList.push({
                                key: str,    // 国际化的key
                                val: val    // 中英文
                            })
                        }
                    })
                    let list = $("#TrueRule").val().split('@')
                    for(let i=0;i<list.length;i++){
                        if(list[i]){
                            for(let j=0;j<langList.length;j++){
                                if(list[i].indexOf(langList[j].val)>-1){
                                    let str = list[i]
                                    let len = langList[j].val.length
                                    str = str.substring(len)
                                    str = langList[j].key+str;
                                    list[i] = str
                                    j=langList.length;
                                }
                            }
                        }
                    }
	                edit.curShape.title = $("#decName").val();
	                edit.curShape.refTrueTitle = $("#TrueTitle").val();
	                edit.curShape.refFalseTitle = $("#FalseTitle").val();
	                edit.curShape.TrueRule = list.join('@');
	
	                edit.curShape.falseisnopass = $("#notype").is(":checked");
	
	
	                EventMsg.draw();
	                $(this).dialog("close");}

               },
               {
               text:""+getLanguage("0000_cancle")+"",
                "class": "btn btn-default btn-minier",
                click:function () {  $(this).dialog("close");}

               },
               ]  ,
            close: function () {

            }
        });

    }

}



function getShape(EventMsg) {
    var flowdata = [];

    for (var i = 0; i < EventMsg.shap.length; ++i) {

        var type = EventMsg.shap[i].type;
        var tempdata = {};
        tempdata["type"] = type;
        tempdata["id"] = EventMsg.shap[i].id;
        tempdata["title"] = EventMsg.shap[i].title;
        tempdata["needsign"] = EventMsg.shap[i].needsign;
        
        if (type == "line") {
            tempdata["startrefid"] = EventMsg.shap[i].startRefShape.id;
            tempdata["endrefid"] = EventMsg.shap[i].endRefShape.id;
            tempdata["rule"] = EventMsg.shap[i].rule;
            tempdata["title"] = EventMsg.shap[i].title;

            tempdata["linkpoint"] = [];

            for (var j = 0; j < EventMsg.shap[i].pointAry.length; ++j) {

                tempdata["linkpoint"].push({ "x": EventMsg.shap[i].pointAry[j]["x"], "y": EventMsg.shap[i].pointAry[j]["y"] });
            }


        }

        else if (type == "action" || type == "start" || type == "end" || type == "delete" || type == "businessStep" || type == "productstep") {

            tempdata["left"] = EventMsg.shap[i].left;
            tempdata["top"] = EventMsg.shap[i].top;
            tempdata["width"] = EventMsg.shap[i].width;
            tempdata["height"] = EventMsg.shap[i].height;
            tempdata["title"] = EventMsg.shap[i].title;



            tempdata["inref"] = [];
            for (var j = 0; j < EventMsg.shap[i].refShapeA.length; ++j) {
                tempdata["inref"].push(EventMsg.shap[i].refShapeA[j].id);

            }
            if (EventMsg.shap[i].refShapeB != null) {
                tempdata["outref"] = EventMsg.shap[i].refShapeB.id;
            }
            if (type == "businessStep") {
                tempdata["refwfid"] = EventMsg.shap[i].refwfid;
                tempdata["rule"] = EventMsg.shap[i].rule;

                tempdata["operType"] = EventMsg.shap[i].operType;
                tempdata["refemployeeid"] = EventMsg.shap[i].refemployeeid;

                tempdata["refquartersid"] = EventMsg.shap[i].refquartersid;



            }

            if (type == "productstep") {



                tempdata["remark"] = EventMsg.shap[i].remark;
                tempdata["depid"] = EventMsg.shap[i].depid;
                tempdata["employeeid"] = EventMsg.shap[i].employeeid;
                tempdata["autoassign"] = EventMsg.shap[i].autoassign;
                tempdata["autotransfer"] = EventMsg.shap[i].autotransfer;
                tempdata["percost"] = EventMsg.shap[i].percost;
                tempdata["perpay"] = EventMsg.shap[i].perpay;
                tempdata["deletepay"] = EventMsg.shap[i].deletepay;


                tempdata["DecArray"] =  JSON.stringify( EventMsg.shap[i].DecArray);
                tempdata["SrcArray"] =  JSON.stringify(EventMsg.shap[i].SrcArray);


                tempdata["StepCode"] = EventMsg.shap[i].StepCode;
                tempdata["Step"] = EventMsg.shap[i].Step;

tempdata["Stepid"] = EventMsg.shap[i].Stepid;
                tempdata["WorkCenterid"] = EventMsg.shap[i].WorkCenterid;
                tempdata["WorkCenterCode"] = EventMsg.shap[i].WorkCenterCode;
                tempdata["WorkCenter"] = EventMsg.shap[i].WorkCenter;


                tempdata["title"] = EventMsg.shap[i].title;


            }

            if (type == "end") {


                tempdata["note_employee"] = EventMsg.shap[i].note_employee; //指定知会人员
                tempdata["note_employeeid"] = EventMsg.shap[i].note_employeeid;
                tempdata["note_refQuarters"] = EventMsg.shap[i].note_refQuarters; //指定知会上级职位
                tempdata["note_refQuartersid"] = EventMsg.shap[i].note_refQuartersid;

                tempdata["note_Quarters"] = EventMsg.shap[i].note_Quarters; //指定知会职位所有人员
                tempdata["note_Quartersid"] = EventMsg.shap[i].note_Quartersid;
                tempdata["note_TableField"] = EventMsg.shap[i].note_TableField;
                tempdata["note_CreaterEmployee"] = EventMsg.shap[i].note_CreaterEmployee;




            }


            if (type == "action") {
                tempdata["dealmaxtime"] = EventMsg.shap[i].dealmaxtime;
                tempdata["needalldeal"] = EventMsg.shap[i].needalldeal;
                tempdata["oper_argee"] = EventMsg.shap[i].oper_argee; // true为 同意 可见
                tempdata["oper_disagree"] = EventMsg.shap[i].oper_disagree; // true为 不同意 可见
                tempdata["oper_save"] = EventMsg.shap[i].oper_save; // true为 保留意见 可见
                tempdata["oper_check"] = EventMsg.shap[i].oper_check; // true为 签收 可见
                tempdata["oper_change"] = EventMsg.shap[i].oper_change;  //true为委托可见

                tempdata["caneditfield"] = EventMsg.shap[i].caneditfield;  //true为委托可见
                tempdata["caneditfieldid"] = EventMsg.shap[i].caneditfieldid;  //true为委托可见
                tempdata["oper_sub"] = EventMsg.shap[i].oper_sub; // true为 签收 可见
                tempdata["oper_delete"] = EventMsg.shap[i].oper_delete;  //true为委托可见


                tempdata["note_employee"] = EventMsg.shap[i].note_employee; //指定知会人员
                tempdata["note_employeeid"] = EventMsg.shap[i].note_employeeid;
                tempdata["note_refQuarters"] = EventMsg.shap[i].note_refQuarters; //指定知会上级职位
                tempdata["note_refQuartersid"] = EventMsg.shap[i].note_refQuartersid;

                tempdata["note_Quarters"] = EventMsg.shap[i].note_Quarters; //指定知会职位所有人员
                tempdata["note_Quartersid"] = EventMsg.shap[i].note_Quartersid;
                tempdata["note_TableField"] = EventMsg.shap[i].note_TableField;
                tempdata["dealtype"] = EventMsg.shap[i].dealtype;
                tempdata["paramID"] = EventMsg.shap[i].paramID;
                tempdata["paramValue"] = EventMsg.shap[i].paramValue;
                tempdata["actionType"] = EventMsg.shap[i].actionType;
                tempdata["note_CreaterEmployee"] = EventMsg.shap[i].note_CreaterEmployee;
            }
        }

        else if (type == "decision") {
            tempdata["left"] = EventMsg.shap[i].left;

            tempdata["top"] = EventMsg.shap[i].top;
            tempdata["width"] = EventMsg.shap[i].width;
            tempdata["height"] = EventMsg.shap[i].height;

            tempdata["inref"] = [];
            for (var j = 0; j < EventMsg.shap[i].refShapeA.length; ++j) {
                tempdata["inref"].push(EventMsg.shap[i].refShapeA[j].id);
            }

            tempdata["True"] = EventMsg.shap[i].refShapeT != null ? EventMsg.shap[i].refShapeT.id : null;
            tempdata["False"] = EventMsg.shap[i].refShapeF != null ? EventMsg.shap[i].refShapeF.id : null;
            tempdata["refTrueTitle"] = EventMsg.shap[i].refTrueTitle;
            tempdata["refFalseTitle"] = EventMsg.shap[i].refFalseTitle;
            tempdata["title"] = EventMsg.shap[i].title;
            tempdata["TrueRule"] = EventMsg.shap[i].TrueRule;
            tempdata["falseisnopass"] = EventMsg.shap[i].falseisnopass;
        }


        flowdata.push(tempdata);
    }

    return flowdata;
}





function SubEdit(callback) {
    var bkilltable = false;
   //  bkilltable= confirm(""+getLanguage("auto_2678")+"?");
     

     



     var flowdata = getShape(EventMsg);
     
   
    PostRequest(  "/mainFrame/workflow/saveWF", function (data) {
     

        if (data["result"] != "success") {
         
            OpenMsgDlg(  data["param"]);
        }
        else {
           

            callback();

            OpenMsgDlg(  ""+getLanguage("auto_2679")+"!");
        }

    }, { "oper": "editflow",'kill':bkilltable, "flowdata": JSON.stringify(flowdata), "type": 1 });

};
var edit;
var curtableType = 2; //当前表单类型

function endwf(target) {


    OpenConfirmDlg(""+getLanguage("0000_okdlg")+"", ""+getLanguage("auto_2680")+"?", function ( param) {

        PostRequest( "/server/AjaxWorkFlowServer.aspx", { "oper": "deletewf", "wfid": $(param).attr("rowid") }, function (data) {

            if (data["result"] == "success") {
                OpenMsgDlg( ""+getLanguage("auto_1218")+"");
            }
            else {
                OpenMsgDlg(  data["outparam"]);
            }
        });
    }, target   );
}

var EventMsg;

function reoadtable() {
 
    var oSelectNode = $("#CompentsationTree").jstree("get_selected");
   
    $('#FlowTableTable').jqGrid("clearGridData");
    $("#FlowTableTable").jqGrid('appendPostData', { "id":  $(oSelectNode).data("id") ==null?"root": $(oSelectNode).data("id"), "name": $("#tablefilter_name").val() });
    $("#FlowTableTable").jqGrid('setGridParam', { datatype: 'json' }).trigger('reloadGrid');
}


 function resizectrl() {
     $(".ui-jqgrid-bdiv", "#gview_FlowTableTable").css("height", getClientHeight() - $(".ui-jqgrid-bdiv", "#gview_FlowTableTable").offset().top - 40 -20 );
     $("#fd").css("height", $("#Iteminfo").css("height"));
     return;
}
    $(function () {
    	console.error(""+getLanguage("auto_2681")+"")
        $("#query").click(function () {
            reoadtable();
        });
        $("#clear").click(function () {
            $(".filter_cell").val("");
        });
        InitTree();
        $("#CompentsationTree").attr("height", document.documentElement.clientHeight - 130);
        $("#fd").attr("width", document.documentElement.clientWidth - 50);
        $("#tab").tabs();
        $("#nextemployeetablefieldTable").jqGrid({ loadError: function () { parent.reload(); },
            datatype: "local",
            url: null,
           
            width: 300,
            height: 200,
            pager: null, //"#FlowTable_nav",
            rownumbers: true,
            mtype: 'post',
            postData: { "querycolumn": JSON.stringify(['id','name']), "idcolumn": "id" },
            colNames: ['id',''+getLanguage('auto_2682')+''],
            colModel: [
            	  { name: 'id', sorttype: "text" , hidden: true},
                { name: 'name', sorttype: "text"}
            ],
            multiselect: true,
            viewrecords: true
        }
    );

    $("#nextemployeetablefieldDlg").dialog({ closeText: ""+getLanguage("0000_close")+"",
        autoOpen: false,
        appendTo: "form",
        width: 320,
        draggable: true,
        title: ""+getLanguage("auto_2683")+"",
        resizable: false,
        modal: true,
        buttons: [
     {
	text : getLanguage('auto_990') ,
	"class" : "btn btn-primary btn-minier",
	click : function() {
	            var id = $('#nextemployeetablefieldTable').jqGrid('getGridParam', 'selarrrow');
	            var obj = null;
	            var objid = null;
	            
	            if ($("#nextemployeetablefieldDlg").dialog("option", "title") == title_editTableFieldForNote) {
	                obj = $("#note_TableField");
	            }else {
	                obj = $("#Field");
	                objid = $("#Fieldid");
	                
	            }
	            obj.val("");
	            $.each(id, function (index, data) {
	            	var rowdata = $('#nextemployeetablefieldTable').jqGrid('getRowData', data);
	            	
	                if (obj.val() == "") {
	                	 
	                	
	                    obj.val(rowdata["name"]);
	                    objid.val(rowdata["id"]);
	                } else {
	                    obj.val(obj.val() + "," + rowdata["name"]);
	                    objid.val(objid.val() + "," + rowdata["id"]);
	                }
	            })
	            $(this).dialog("close");
	    	}
     },  {
    		text :  getLanguage('0000_cancle')  ,
    		"class" : "btn btn-primary btn-minier",
    		click : function() {
                $(this).dialog("close");
            }
     }
      ]
    });
    EventMsg = new Msg({ "canvasid": "mycanvas" });
    InitWFList();
    resizectrl();
    $("#actiontype").change(function () {
        var value = getSelectValue("actiontype");

        if (value == "0") {
            $("#editActionDlg").dialog("option", "width", 500);
            $(".deal").hide();
        }
        else if (value == "1") {
            $("#editActionDlg").dialog("option", "width", 900);
            $(".deal").show();
        }
    });
    $("#caneditfield").click(function () {
        var $jqgrid = $('#caneditfieldtable');
        $('#caneditfieldtable').jqGrid("clearGridData");
        ShowLoading();
        PostRequest("/mainFrame/workflow/queryeditfield", function (data) {
            HidenLoading();
            $jqgrid.jqGrid("clearGridData");
            var selected = [];
            if ($("#caneditfieldid").val() != "") {
                selected =  (eval($("#caneditfieldid").val()));
            }
            data = data["data"];
            data && data.length > 0 && $.each(data, function (index, value) {
                var temp = {};
                temp['name'] = getLanguage(value["name"]);
                temp["ctrlid"] = value["ctrlid"];
                temp["rowid"] = index;
                temp["role"] = value["role"];
                temp["param"] = value["param"];
                temp["systemrequired"] = value["systemrequired"];

                temp["required"] =getLanguage( value["required"]);
                $jqgrid.jqGrid("addRowData", temp["rowid"], temp);
                        $.each(selected, function (tindex, tvalue) {
                            if (tvalue["ctrlid"] == value["ctrlid"]) {
                                if (!value["systemrequired"]) {
                                    temp["required"] = tvalue["required"];
                                    $jqgrid.jqGrid("setRowData", temp["rowid"], temp);
                                }
                                $jqgrid.jqGrid('setSelection', temp["rowid"], false);
                            }
                        });
                    }); 
                    $("#caneditfielddlg").dialog("open");
                } ,{  "wfid": curwfid});
            });
     
            $("#caneditfielddlg").dialog({ closeText: ""+getLanguage("0000_close")+"",
                autoOpen: false,
                closed: true,
                appendTo: "form",
                width: 440,
                draggable: true,
                resizable: false,
                modal: true,
                buttons: [
            {
					text : getLanguage('0000_ok'),
					"class" : "btn btn-primary btn-minier",
					click : function() {
                        var $jqgrid = $('#caneditfieldtable');
                        $jqgrid.jqGrid("saveRow", lastsel);
                        var rowIds = $jqgrid.jqGrid('getGridParam', 'selarrrow');
                        $("#caneditfield").val("");
                        $("#caneditfieldid").val("");
                        var result = [];
                        $.each(rowIds, function (index, value) {
                            value = $jqgrid.jqGrid('getRowData', value);
                            var temp = {};
                            temp['name'] = value["name"];
                            temp["ctrlid"] = value["ctrlid"];
                            temp["role"] = value["role"];
                            temp["param"] = value["param"];
                            temp["systemrequired"] = value["systemrequired"];
                            temp["required"] = value["required"]; // == ""+getLanguage("0000_required")+"" ? true : false;
                            result.push(temp);
                            var tt = value["name"] + "(" + value["required"] + ")";
                            if ($("#caneditfield").val() == "") {
                                $("#caneditfield").val(tt);
                            }
                            else {
                                $("#caneditfield").val($("#caneditfield").val() + "," + tt);
                            }
                        });
                        $("#caneditfieldid").val(JSON.stringify(result));
                        $(this).dialog("close");
                    }
            },{
				text : getLanguage('0000_cancle'),
				"class" : "btn btn-primary btn-minier",
				click : function() {
                        $(this).dialog("close");
                    }
            }
                ]
            });  
            $("#caneditfieldtable").jqGrid({ loadError: function () { parent.reload(); },
                datatype: "local",
                url: null,
                width: 400,
                height: 400,
                colNames: ['rowid', 'role', 'ctrlid', ''+getLanguage('auto_1649')+'', ''+getLanguage('0000_required')+'', 'systemrequired', 'param'],
                colModel: [
                    { name: 'rowid', hidden: true, hidedlg: true },
                    { name: 'role', hidden: true, hidedlg: true },
                    { name: 'ctrlid', hidden: true, hidedlg: true },
                    { name: 'name' },
                    { name: 'required', editable: true, edittype: "select", editoptions: { value: "true:"+getLanguage("auto_1433")+";false:"+getLanguage("0000_required")+""} },
                    { name: 'systemrequired', hidden: true, hidedlg: true },
                    { name: 'param', hidden: true, hidedlg: true }
                ],
                multiselect: true,
                caption: null,
                onSelectRow: function (id) {
                    var $jqgrid = $("#caneditfieldtable");
                    $jqgrid.jqGrid("saveRow", lastsel);
                    lastsel = id;
                    $jqgrid.jqGrid("editRow", id, {
                        keys: true,
                        restoreAfterError: true,
                        aftersavefunc: function (rowid, res) {
                            return true;
                        }
                    });
                    var rowdata = $jqgrid.jqGrid('getRowData', id);
                    if (rowdata["systemrequired"] == "true") {
                        $($("#" + id + "_required").find("option")[0]).remove();
                    }
                },
                rowNum: 99999999,
                rowList: [],
                pgbuttons: false,
                pginput: false,
                viewrecords: true,
                rownumbers: true
            }
       );
        $("#gbox_caneditfieldtable").css("margin", "auto");   
        $("#paramvalue").click(function () {
            OpenselecteEmployee(function (data) {
            	if(data.length > 0){ 
            		var name="";
            		var id = "";
            		$("#paramvalue").val("");
            		$("#paramvalueID").val("");
            		$.each(data, function(tt,vv){
            			if(name==""){
            				name = vv["name"];
            				id = vv["id"];
        				}else{
            				name +=","+vv["name"];
            				id  +=","+ vv["id"];	
        				}
            		});
            		$("#paramvalue").val(name);
            		$("#paramvalueID").val(id);
        		}
            }, null, true );
        });
        $("#param_quarters").click(function () {
        	OpenselecteQuarters(function (data) {

        		$("#param_quarters").val("");
                $("#param_quartersID").val("");
                
        		$.each(data, function(i,v){
        			if($("#param_quarters").val() == "")
        				{
        				$("#param_quarters").val(v["quartersname"]);
        				$("#param_quartersID").val(v["id"]);
        				}
        			else
        				{
        				$("#param_quarters").val($("#param_quarters").val()+","+v["quartersname"]);
        				$("#param_quartersID").val($("#param_quartersID").val()+","+v["id"]);
        				}
        		});
                
            }, {"isMult":"1"});

        });
        $("#param_dep").click(function () {
        	OpenSelecteMulDep(
        		function (CurDepInfo) {
        			var $dep = $("#param_dep");
        			var $depid = $("#param_depid");
        			$dep.val("");
        			$depid.val("");
        			$.each(CurDepInfo, function (index, value) {
				        if ($dep.val() == "") {
				            $dep.val(value["value"]);
				            $depid.val(value["id"]);
				        }
				        else {
				            $dep.val($dep.val() + "," + value["value"]);
				            $depid.val($depid.val() + "," + value["id"]);
				        }
        			});
        		}
        		    );
        });
        $("#note_refQuarters").click(function () {
            OpenQuarterBrowser(function (data) {
                if (data == null) {
                    return;
                }
                $("#note_refQuarters").val(data["name"]);
                $("#note_refQuartersid").val(data["id"]);
            }, null, true, $("#note_refQuartersid").val().split(","), $("#note_refQuarters").val().split(","));
        });
        $("#note_Quarters").click(function () {
            OpenQuarterBrowser(function (data) {
                if (data == null) {
                    return;
                }
                $("#note_Quarters").val(data["name"]);
                $("#note_Quartersid").val(data["id"]);
            }, null, true, $("#note_Quartersid").val().split(","), $("#note_Quarters").val().split(","));

        });
        $("#note_employee").click(function () {
        	OpenselecteEmployee(function (data) {
                $("#note_employee").val(data["name"]);
                $("#note_employeeid").val(data["id"]);
            }, null, true, $("#note_employeeid").val().split(","), $("#note_employee").val().split(","));

        });
        edit = new editNode();
        edit.init();
        $.contextMenu({
            selector: '#mycanvas',
            build: function ($trigger, e) {
                var point = EventMsg.getCanvasPos();
                var x = e.pageX - point["left"];
                var y = e.pageY - point["top"];
                var clickShape = EventMsg.findShapByPoint(x, y);
                var itemsAry = {};
                itemsAry["addAction"] = { name: ""+getLanguage("auto_2684")+"", icon: "add" };
                itemsAry["addDelete"] = { name: ""+getLanguage("auto_2685")+"", icon: "add" };
                itemsAry["addDec"] = { name: ""+getLanguage("auto_2686")+"", icon: "add" };
                if (clickShape != null) {
                    if (clickShape.type == "action" ||
                    clickShape.type == "delete" ||
                            clickShape.type == "decision" ||
                            clickShape.type == "line") {
                        itemsAry["edit"] = { name: ""+getLanguage("0000_title_edit")+"", icon: "edit" };
                        itemsAry["delete"] = { name: ""+getLanguage("0000_title_del")+"", icon: "delete" };
                    }
                    if (clickShape.type == "end") {
                    //    itemsAry["edit"] = { name: ""+getLanguage("0000_title_edit")+"", icon: "edit" };
                    }
                }
                return {
                    callback: function (key, options) {
                        if (key == "edit") {
                            if (clickShape != null) {
                                edit.curShape = clickShape;
                                edit.open();
                            }
                        } else if (key == "delete") {
                            EventMsg.removeShape(clickShape);
                        } else if (key == "addDec") {
                            var newRect = new activeDecision();
                        	newRect.left = x;
                        	newRect.top = y;
                            EventMsg.addShape(newRect);
                        } else if (key == "addDelete") {
                            var newRect = new activedelete();
                            newRect.left = x;
                            newRect.top = y;
                            EventMsg.addShape(newRect);
                        } else if (key == "addAction") {
                            var newRect = new activeRect();
                            newRect.left = x;
                            newRect.top = y;
                            EventMsg.addShape(newRect);
                        }
                    },
                    items: itemsAry
                };
            }
        });
    });
    var lastsel =null;
     function InitDrawInner(msg, id, url, param, data) {
         if (data == null) {
             return;
         }
         var nodeary = [];
         $.each(data, function (index, nodedata) {
             var nodetype = nodedata["type"];
             var nodeobj = null;
             if (nodetype == "start") {
                 nodeobj = new activestart();

             } else if (nodetype == "end") {
                 nodeobj = new activeend();
                 nodeobj.note_CreaterEmployee = nodedata["note_CreaterEmployee"];
                 nodeobj.note_employee = nodedata["note_employee"]; //指定知会人员
                 nodeobj.note_employeeid = nodedata["note_employeeid"];
                 nodeobj.note_refQuarters = nodedata["note_refQuarters"]; //指定知会上级职位
                 nodeobj.note_refQuartersid = nodedata["note_refQuartersid"];
                 nodeobj.note_Quarters = nodedata["note_Quarters"]; //指定知会职位所有人员
                 nodeobj.note_Quartersid = nodedata["note_Quartersid"];
                 nodeobj.note_TableField = nodedata["note_TableField"];
             } else if (nodetype == "delete") {
                 nodeobj = new activedelete();
             } else if (nodetype == "businessStep") {
                 nodeobj = new businessStep();
                 nodeobj.rule = nodedata["rule"]; //关联的工作流
                 nodeobj.refwf = nodedata["refwf"]; //关联的工作流
                 nodeobj.refwfid = nodedata["refwfid"]; //关联的工作流id
                 nodeobj.operType = nodedata["operType"]; //办理人类型
                 nodeobj.refemployee = nodedata["refemployee"];
                 nodeobj.refemployeeid = nodedata["refemployeeid"];
                 nodeobj.refquarters = nodedata["refQuarters"];
                 nodeobj.refquartersid = nodedata["refQuartersid"];
                 nodeobj.refdep = null;
                 nodeobj.refdepid = null;
             } else if (nodetype == "productstep") {
                 nodeobj = new productStep();
                 nodeobj.StepCode = nodedata["StepCode"]; //关联的工作流
                 nodeobj.Step = nodedata["Step"]; //关联的工作流
                 nodeobj.Stepid = nodedata["Stepid"]; //关联的工作流id
                 nodeobj.WorkCenterCode = nodedata["WorkCenterCode"]; //办理人类型
                 nodeobj.WorkCenter = nodedata["WorkCenter"];
                 nodeobj.WorkCenterid = nodedata["WorkCenterid"];
                 nodeobj.remark = nodedata["remark"];
                 nodeobj.depid = nodedata["depid"];
                 nodeobj.dep = nodedata["dep"];
                 nodeobj.employeeid = nodedata["employeeid"];
                 nodeobj.employee = nodedata["employee"];
                 nodeobj.autoassign = nodedata["autoassign"];
                 nodeobj.autotransfer = nodedata["autotransfer"];
                 nodeobj.percost = nodedata["percost"];
                 nodeobj.perpay = nodedata["perpay"];
                 nodeobj.deletepay = nodedata["deletepay"];

                 nodeobj.SrcArray = nodedata["SrcArray"];
                 nodeobj.DecArray = nodedata["DecArray"];
                 if (typeof (nodeobj.SrcArray) == 'string') {
                     nodeobj.SrcArray = eval(nodeobj.SrcArray);
                 }
                 if (typeof (nodeobj.DecArray) == 'string') {
                     nodeobj.DecArray = eval(nodeobj.DecArray);
                 }
             } else if (nodetype == "action") {
                 nodeobj = new activeRect();
                 nodeobj.needalldeal = nodedata["needalldeal"];
                 nodeobj.dealtype = nodedata["dealtype"];
                 nodeobj.paramID = nodedata["paramID"];
                 nodeobj.paramValue = nodedata["paramValue"];
                 nodeobj.actionType = nodedata["actionType"];

                 nodeobj.oper_argee = nodedata["oper_argee"]; // true为 同意 可见
                 nodeobj.oper_disagree = nodedata["oper_disagree"]; // true为 不同意 可见
                 nodeobj.oper_save = nodedata["oper_save"]; // true为 保留意见 可见
                 nodeobj.oper_check = nodedata["oper_check"]; // true为 签收 可见
                 nodeobj.oper_change = nodedata["oper_change"];  //true为委托可见
                 
                 nodeobj.caneditfield =getLanguageField(nodedata["caneditfield"]);
                 nodeobj.caneditfieldid = (nodedata["caneditfieldid"]);
                 nodeobj.oper_sub = nodedata["oper_sub"]; // true为 签收 可见
                 nodeobj.oper_delete = nodedata["oper_delete"];  //true为委托可见

                 nodeobj.note_CreaterEmployee = nodedata["note_CreaterEmployee"];

                 nodeobj.note_employee = nodedata["note_employee"]; //指定知会人员
                 nodeobj.note_employeeid = nodedata["note_employeeid"];
                 nodeobj.note_refQuarters = nodedata["note_refQuarters"]; //指定知会上级职位
                 nodeobj.note_refQuartersid = nodedata["note_refQuartersid"];
                 nodeobj.note_Quarters = nodedata["note_Quarters"]; //指定知会职位所有人员
                 nodeobj.note_Quartersid = nodedata["note_Quartersid"];
                 nodeobj.note_TableField = nodedata["note_TableField"];
             } else if (nodetype == "decision") {
                 nodeobj = new activeDecision();
                 nodeobj.TrueRule = nodedata["TrueRule"];
                 nodeobj.falseisnopass = nodedata["falseisnopass"];
                 nodeobj.refTrueTitle = nodedata["refTrueTitle"];
                 nodeobj.refFalseTitle = nodedata["refFalseTitle"];
             }
             if (nodeobj != null) {
                 nodeobj.title = nodedata["title"];
                 nodeobj.needsign = nodedata["needsign"];
                 nodeobj.id = nodedata["id"];
                 nodeobj.left = parseInt(nodedata["left"]);
                 nodeobj.top = parseInt(nodedata["top"]);
                 /*nodeobj.width = parseInt(nodedata["width"]);
                 nodeobj.height = parseInt(nodedata["height"]);*/
                 nodeobj.width = 40;
                 nodeobj.height = 40;
                 nodeary.push(nodeobj);
             }
         });
         var linenodeAry = [];
         $.each(data, function (index, nodedata) {
             if (nodedata["type"] == "line") {
                 nodeobj = new activeline();
                 nodeobj.id = nodedata["id"];
                 nodeobj.title = nodedata["title"];
                 nodeobj.rule = nodedata["rule"];

                 for (var i = 0; i < nodeary.length; ++i) {
                     if (nodeary[i].id == nodedata["startrefid"]) {
                         nodeobj.startRefShape = nodeary[i];
                         if (nodeary[i].type == "start" ||
                                 nodeary[i].type == "action" ||
                                 nodeary[i].type == "end") {
                             nodeary[i].refShapeB = nodeobj;
                         }else if (nodeary[i].type == "businessStep") {
                             nodeary[i].refShapeB.push(nodeobj);
                         } else if (nodeary[i].type == "productstep") {
                             nodeary[i].refShapeB.push(nodeobj);
                         }else if (nodeary[i].type == "decision") {
                             for (var j = 0; j < data.length; ++j) {
                                 if (data[j]["id"] == nodeary[i].id) {
                                     if (data[j]["Trueref"] == nodeobj.id) {
                                         nodeary[i].refShapeT = nodeobj;
                                     }
                                     if (data[j]["Falseref"] == nodeobj.id) {
                                         nodeary[i].refShapeF = nodeobj;
                                     }
                                 }
                             }
                         }

                     }
                     if (nodeary[i].id == nodedata["endrefid"]) {              
                         nodeobj.endRefShape = nodeary[i];
                         if (nodeary[i].type == "businessStep" 
                        	 || nodeary[i].type == "productstep"
                             || nodeary[i].type == "action"
                        	 || nodeary[i].type == "end"
                    		 || nodeary[i].type == "delete"
                             || nodeary[i].type == "decision"
                    	 ) {
                             nodeary[i].refShapeA.push(nodeobj);
                         }
                     }
                 }
                 linenodeAry.push(nodeobj);
             }
         });
         for (var i = 0; i < nodeary.length; ++i) {
             msg.addShape(nodeary[i]);
         }
         for (var i = 0; i < linenodeAry.length; ++i) {
             msg.addShape(linenodeAry[i]);
         }
         msg.draw();
     }
     var curwfid = "";
     
     function InitDraw(msg, id, url,param) {
         msg.clearShape();
         if (id == null) {
        	 if (!IsNull(param)) {
                 InitDrawInner(msg, id, url,param, eval(param["flowdata"]));
                 return;
             }
         }
         if (IsNull(url)) {
             url =  "/mainFrame/workflow/queryWfInfo";
         }
         PostRequest(
    		 url, 
    		 function (data) {
    			 curwfid = data["startid"];
    			 InitDrawInner(msg, id, url, param,data["data"]);
             }, 
             {  "id": id }
         );
     }
     
     //将field中的数据","分隔解析，并国际化语言
     function getLanguageField(field){
    	 
    	 if(IsNull(field)){
    		 return field;
    	 }

    	 var newField="";
    	 var strs=field.split(",");
    	 for(var i=0;i<strs.length;i++){
    		 var str=strs[i];
    		 var startPosition=str.indexOf("(");
    		 var endPosition=str.lastIndexOf(")");
    		 var fileld_title=str.substring(0,startPosition);//描述
    		 var field_option=str.substring(startPosition+1,endPosition);//选项
    		 if(i<strs.length-1){
        		 newField += (getLanguage(fileld_title)  != null ? getLanguage(fileld_title) : fileld_title) +"("+ (getLanguage(field_option)  != null ? getLanguage(field_option) : field_option) +"),";
    		 }else{
        		 newField +=  (getLanguage(fileld_title)  != null ? getLanguage(fileld_title) : fileld_title) +"("+(getLanguage(field_option)  != null ? getLanguage(field_option) : field_option) +")";
    		 }
    		 
    	 }
    	 
    	 return newField;
      }
