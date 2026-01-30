<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
	<!-- bootstrap & fontawesome -->
<title>Insert title here</title>
  <style type="text/css">
            /*右边*/
          .left {
		    float: left;
		    width: 200px;
		    height: 100%;
		    background-color: white;
				}
				.right {
					margin-top:  0px;
				    margin-left: 200px;
				    background-color: white;
				}
        </style>
</head>
<body>
<form>
<div >
		<div class="left" id="jstree1" style="width:200px; background:#FFFFFF"></div><!--左边的权限树 -->
		<div class="right">
               	<table id="grid-table"></table>
				 <div id="grid-pager"></div> 
		</div>
		<div id="editDepartMemberDlg" style="display:none">
		<table style="width:100%" >

		<tr>
			<td>
			<spring:message code="auto_615"/>:
			</td>
			<td>
			<select class="combobox">
			  <option></option>
			  <option value="PA">Pennsylvania</option>
			  <option value="CT">Connecticut</option>
			  <option value="NY">New York</option>
			  <option value="MD">Maryland</option>
			  <option value="VA">Virginia</option>
			</select>
			</td>
		</tr>		
		
		</table>
		</div>
		<div id="editEmployeeDlg" style="display:none">
		<table style="width:100%" >
		<tr>
			<td>
			<spring:message code="auto_616"/>:
			</td>
			<td>
			<input type="text" id="editEmployeeDlg_code" />
			</td>
		</tr>

		
		</table>
		</div>
</div>
<input type="button" value="create node" onclick="create();">  
<input type="button" value="rename node" onclick="rename();">  
<input type="button" value="del node" onclick="del();">  
<input type="button" value="<spring:message code='auto_617'/>" onclick="moveup();">  
<input type="button" value="<spring:message code='auto_618'/>" onclick="movedown();">  

 <%@ include  file="../commonResource/jsp/head.jsp" %>
 </form>
</body>

<script type="text/javascript">  
    $(function() {      
    	var param_auto_622=getLanguage("auto_622");
    	var param_3000_45=getLanguage("3000_45");
    	var param_0000_title_del=getLanguage("0000_title_del");
          $('#jstree1').jstree({  
                "core":{  
                	'data' : /* {
            			'url' : '/authorityWeb/queryAuthoritys',
            			'data' : function (node) {
            				return [{"id":"0","parent":"#","state":{"disabled":false,"opened":true,"selected":false},"text":""+getLanguage("auto_619")+"","type":"Root"},
                            	{"id":"69","parent":"0","text":""+getLanguage("2001_0")+"","type":"Group"},
                            	{"id":"5","parent":"0","text":""+getLanguage("auto_620")+"","type":"Group"},
                            	{"id":"71","parent":"0","text":""+getLanguage("auto_621")+"","type":"Group"},];
            					}
                			 }		 */
                    	[{"id":"0","parent":"#","state":{"disabled":false,"opened":true,"selected":false},"text":""+getLanguage("auto_619")+"","type":"Root"},
                    	{"id":"69","parent":"0","text":""+getLanguage("2001_0")+"","type":"Group"},
                    	{"id":"5","parent":"0","text":""+getLanguage("auto_620")+"","type":"Group"},
                    	{"id":"71","parent":"0","text":""+getLanguage("auto_621")+"","type":"Group"},],
                    "themes" : {  
                    	"url":false,
                        "variant" : false,//large 加大 不好看
                        "ellipsis" : false },  //一个布尔值，指示是否应显示节点省略号 - 这仅适用于容器上的固定值 
                    "check_callback" : true  
                },  
                "contextmenu":{    //右键菜单
        	    	select_node:false,
        	    	show_at_node:true,
        	    	items:{
        	    		param_auto_622:{  
                            "label":""+getLanguage("auto_622")+"",  
                            "icon"				: "glyphicon glyphicon-plus",
                            "action":
                            	function(data){    
                            	//打开编辑窗口
                            	$("#editDepartMemberDlg").dialog("open");
                            	//前端显示
                            	var inst = $.jstree.reference(data.reference),
        						obj = inst.get_node(data.reference);
        					inst.create_node(obj, {}, "last", function (new_node) {
        						try {
        							new_node.text=""+getLanguage("auto_623")+"";
        							inst.edit(new_node);
        						} catch (ex) {
        							setTimeout(function () { inst.edit(new_node); },0);
        						}
        					});
                            }  
                        },
                        param_3000_45:{
                        	"separator_before"	: false,
        					"separator_after"	: false,
        					"_disabled"			: false, //(this.check("rename_node", data.reference, this.get_parent(data.reference), "")),
        					"label"				: ""+getLanguage("3000_45")+"",
        					"shortcut_label"	: 'F2',
        					"icon"				: "glyphicon glyphicon-leaf",
        					"action"			: function (data) {
        						var inst = $.jstree.reference(data.reference),
        							obj = inst.get_node(data.reference);
        						inst.edit(obj);
        					}
                        },
                        param_0000_title_del:{
                        	"separator_before"	: false,
        					"icon"				: false,
        					"separator_after"	: false,
        					"_disabled"			: false, //(this.check("delete_node", data.reference, this.get_parent(data.reference), "")),
        					"label"				: ""+getLanguage("0000_title_del")+"",
        					"icon"				:"glyphicon glyphicon-remove",
        					"action"			: function (data) {
        						var inst = $.jstree.reference(data.reference),
        							obj = inst.get_node(data.reference);
        						if(inst.is_selected(obj)) {
        							inst.delete_node(inst.get_selected());
        						}
        						else {
        							inst.delete_node(obj);
        						}
        					}
                        }
        	    	}
        	      },

                "plugins" : [ "wholerow","themes","contextmenu","dnd","search"]  //plugins使用那些插件    Wholerow插件 使每个节点显示块级别。使选择更容易。旧浏览器中的大树可能会导致速度变慢。，themes主题插件，checkbox复选框插件，contextMenu上下文插件，dnd拖动插件
            }).on('select_node.jstree', function(event, data) {  
                console.log(data.node);  
            }).on('changed.jstree', function(event,data) {  
                console.log("-----------changed.jstree");  
                console.log("action:" + data.action);  
                console.log(data.node);  
            });  
                    
      });  
    
      
    function create(){    //添加
        var ref = $('#jstree1').jstree(true);  
        var currNode = _getCurrNode();  
        currNode = ref.create_node(currNode, {"type":"file"});  
        if(currNode) {  
            ref.edit(currNode);  
        }  
    }  
          
    function rename(){  //重命名
        var ref = $('#jstree1').jstree(true);  
        var currNode = _getCurrNode();  
        ref.rename_node(currNode,"rename node222");  
    }  
      
    function del(){  //删除
        var ref = $('#jstree1').jstree(true);  
        var currNode = _getCurrNode();  
        ref.delete_node(currNode);  
    }  
      
    function moveup(){  //上移
        var ref = $('#jstree1').jstree(true);  
        var currNode = _getCurrNode();  
        var prevNode = ref.get_prev_dom(currNode,true);  
        ref.move_node(currNode,prevNode,'before');  
    }  
      
    function movedown(){  //下移动
        var ref = $('#jstree1').jstree(true);  
        var currNode = _getCurrNode();  
        var nextNode = ref.get_next_dom(currNode,true);//返回兄弟节点的下一个节点  
        ref.move_node(currNode,nextNode,'after');  
    }  
      
    /**  
    *   获取当前所选中的结点  
    */  
    function _getCurrNode(){  //获取当前节点
        var ref = $('#jstree1').jstree(true),  
        sel = ref.get_selected();  
        console.log(sel);  
        if(!sel.length) {   
            console.log("----");  
            return false;   
        }  
        selsel = sel[0];  
        return sel;  
    }  
</script>  
<script type="text/javascript">
$(document).ready(function(){   //匿名函数缩写 $(function({}))
	$("#editDepartMemberDlg").dialog({
        closeText: ""+getLanguage("0000_close")+"",
        autoOpen: false,
        width:800,
        modal: true,
        appendTo: "form",
        resizable: true,
        //show: 'fade',
        ////hide: 'fade',
        title: "",
        buttons: [
       {
	     text : "<spring:message code='0000_ok'/>",
	     "class" : "btn btn-primary btn-minier",
	       click : function() {
               
             
            	
            	var param = {"data":
            	JSON.stringify({
            		
            		"code":$("#editEmployeeDlg_code").val(),
            		"name":$("#editEmployeeDlg_name").val(),
            		"param1":$("#editEmployeeDlg_userName").val(),
            		"param2":$("#editEmployeeDlg_password").val() 
            	})	
            	};
            	
            		
            	
            	
            	if($("#editEmployeeDlg").dialog("option","title") == g_edit)
            	{
            		param["id"] =  $("#grid-table").jqGrid('getGridParam', 'selarrrow')[0];//selarrrow只读属性，存放当前选择的行
            	}
            	PostRequest("/mainFrame/Organize/addOrEditEmployee",   function(data){
            		reloadjqgrid();
            		$("#editEmployeeDlg").dialog("close");
            	},param);

            }
	     },{
	    	  text : "<spring:message code='0000_cancle'/>",
	 	     "class" : "btn btn-primary btn-minier",
	 	       click : function() {
                $(this).dialog("close");
            }
         }
        ],
        close: function () {

        }
    });
    
    //添加部门
	$("#editEmployeeDlg").dialog({
        closeText: ""+getLanguage("0000_close")+"",
        autoOpen: false,
        width:800,
        modal: true,
        appendTo: "form",
        resizable: true,
        //show: 'fade',
        ////hide: 'fade',
        title: "",
        buttons: [{
        		text : "<spring:message code='0000_ok'/>",
				"class" : "btn btn-primary btn-minier",
				click : function() {
            	var param = {"data":
            	JSON.stringify({
            		
            		"code":$("#editEmployeeDlg_code").val(),
            		"name":$("#editEmployeeDlg_name").val(),
            		"param1":$("#editEmployeeDlg_userName").val(),
            		"param2":$("#editEmployeeDlg_password").val() 
            	})	
            	};
            	
            		
            	
            	
            	if($("#editEmployeeDlg").dialog("option","title") == g_edit)
            	{
            		param["id"] =  $("#grid-table").jqGrid('getGridParam', 'selarrrow')[0];//selarrrow只读属性，存放当前选择的行
            	}
            	PostRequest("/mainFrame/Organize/addOrEditEmployee",   function(data){
            		reloadjqgrid();
            		$("#editEmployeeDlg").dialog("close");
            	},param);

            }
        },{
        	text : "<spring:message code='0000_cancle'/>",
			"class" : "btn btn-primary btn-minier",
			click : function() {
                $(this).dialog("close");
            }
        }
        ],
        close: function () {

        }
    });

$("#grid-table").jqGrid({
	  url:   '/mainFrame/authorityWeb/queryAuthoritys'  ,
      datatype: 'local',
      mtype: 'post',
      
		
				    height: getContentWidth(), 
					width:getContentWidth()-30,
					  postData: {
		                    "querycolumn": JSON.stringify(['id', 'name',  'code', 'userName', 'dep',
		                    'postion' ]), "idcolumn": "id"
		                },
		                
		                
					colNames:[ 'ID',''+getLanguage('3000_28')+'',''+getLanguage('0000_title_add')+'',''+getLanguage('0000_title_del')+'',''+getLanguage('3000_45')+'',''+getLanguage('0000_title_del')+'' ],
					colModel:[
						 
						{name:'id',  width:60,hidden:true, sorttype:"int", editable: true},
						{name:'name',  width:100  }, 
						{name:'code',  width:100 },
						{name:'userName',  width:100  },
						{name:'dep',  width:100 },
						{name:'postion',  width:100 }
					], 
			
		            toolbar: [true, "bottom"],
					viewrecords : true,
					rowNum:200,
					rowList:[100,200,300],
					pager : $("#grid-pager"),
					 
				 
					multiselect: true,
			 
			 
			
					loadComplete : function() {
						var table = this;
						setTimeout(function(){
						 
							 
							
						 
							updatePagerIcons(table);
						 
						}, 0);
						 
					} 
			 
			
				}
				);
				
				 
				
$("#grid-table").jqGrid('navGrid', "#grid-pager" ,
		{ 	//navbar options
	edit: true,
	editicon : 'ace-icon fa fa-pencil blue',
	add: true,
	addicon : 'ace-icon fa fa-plus-circle purple',
	search:true,
	searchicon : 'ace-icon fa fa-plus-circle purple',
	editfunc:function(){
		var $jqgried = $("#grid-table");
		
		var selectid =  $jqgried.jqGrid('getGridParam', 'selarrrow');
		
		if(selectid.length == 0)
			{
			return;
			}
		
	var rowData =	$jqgried.jqGrid('getRowData', selectid[0]);
		
		 $("#editEmployeeDlg_code").val(rowData["code"]);
		 $("#editEmployeeDlg_name").val(rowData["name"]);
		 $("#editEmployeeDlg_userName").val(rowData["userName"]);
		 $("#editEmployeeDlg_password").val("********");
		
		
		
		$("#editEmployeeDlg").dialog("option","title",g_edit);
		$("#editEmployeeDlg").dialog("open");
	
	},
	
	
	addfunc:function(){
		
		$(".editEmployeeDlg_cell").val("");
		$("#editEmployeeDlg").dialog("option","title",g_add);
		$("#editEmployeeDlg").dialog("open");
	
	},
	del: true,
	delfunc:function(){
		var $jqgried = $("#grid-table");
	var selectid =  $jqgried.jqGrid('getGridParam', 'selarrrow');
		
		if(selectid.length == 0)
			{
			return;
			}
		
		var param ={ "ids" :  JSON.stringify(selectid) };
		PostRequest("/mainFrame/Organize/delEmployee",   function(data){
    		reloadjqgrid();
    		 
    	},param);
		
	},
	
	delicon : 'ace-icon fa fa-trash-o red',
	 
	refresh: true,
	refreshicon : 'ace-icon fa fa-refresh green' 
	 
} 
 
	)	;
		
setJqgridWidthAutoAttr("grid-table", "grid-pager");
resizeGirdHeight("grid-table");
reloadjqgrid();
});

function reloadjqgrid()
{$("#grid-table").jqGrid('setGridParam', { datatype: 'json' }).trigger('reloadGrid');
	}
</script> 
</html>
