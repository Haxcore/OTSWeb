<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
 
<div id="selectCourseTaskDlg" style="display:none;display:flex"  >
<div>
		<div class="row-fluid">
		   	<table id="selectCourseTaskTable"></table>
    		<div id="selectCourseTaskTable_nav"></div>
		</div>
 </div>
 <div class="selectInfoWrap" id="selectCourseTaskDlg_selectInfoWrap" style="flex:1">
			<table-select-mode 
				 v-bind:bind ="bind" 
				 ref="selectCourseTaskDlg_selectListRef" 
				 v-bind:data="data" 
				 :multiselect="multiselect"
				 v-on:change-func="change" ></table-select-mode>
		</div>
</div>

<script type="text/javascript" language="javascript">

    var selectCourseTaskDlgCallBack = null;
	var g_OpenselecteCourseTaskInner = false;
	var g_openSelecteCourseTaskInner_selectDom = null;
	var g_openSelecteCourseTaskInner_param=null;
	var g_initDlg = null;

    function openSelecteCourseTaskInner(callBack,param) {
    	g_openSelecteCourseTaskInner_param = param;
        selectCourseTaskDlgCallBack = callBack;
        
        if (!g_OpenselecteCourseTaskInner) {
        	g_OpenselecteCourseTaskInner = true;
			
			let dialogExists = $('#selectCourseTaskDlg').hasClass("ui-dialog-content");
			if (dialogExists) {
				$("#selectCourseTaskDlg").remove();
			}
        	
        	g_openSelecteCourseTaskInner_selectDom = new Vue({
          		el: "#selectCourseTaskDlg_selectInfoWrap",
          		data: {
          			data: {},
          			bind: "#selectCourseTaskTable",
					multiselect:!g_openSelecteCourseTaskInner_param["isMul"] == "0"
          		},
          		methods: {
          			change: function(data){
          				this.data = Object.assign({}, data);
          			}
          		}
          	})
        	  
        	  
        	$("#selectCourseTaskTable").jqGrid({
        		url : "/mainFrame/trainWeb/Course/selCourseTasks",
				datatype: 'local',
				mtype: 'post',		 
				height: getContentHeight()/1.5,
				width: getClientWidth()*0.46,
				postData : {
					"querycolumn" : JSON.stringify([ 'id', "name","type","ref"]),
					"idcolumn" : "id",
				},
				jsonReader: {
					root: function (obj) {  // 指定接口返回的数据所在的根节点
						return obj.data;  // 假设数据在接口返回的 data 属性下
					},
					id: 'id'  // 指定数据中每项的唯一标识，这里假设每项数据有唯一的 id 字段
				},
      			colNames : [ 'ID', getLanguage('4000_16'), getLanguage('4000_18'), getLanguage('x_0362')],
      			colModel : [
      					{
      						name : 'id',
      						index : "id",
      						hidden : true,
      						sortType : "int",
      						width : 0
      					},
      					{
      						name : 'name',
      					},
      					{
      						name : 'type',
      					},
      					{
      						name : 'ref',
      					}], /* colModel */
				viewrecords : true,
				rowNum:30,
				rowList:[30,50,80],
				sortname:"name",
				sortorder:'asc',
				pager : $("#selectCourseTaskTable_nav"),
				multiselect: !g_openSelecteCourseTaskInner_param["isMul"] == "0",
				gridComplete: function() {
					g_openSelecteCourseTaskInner_selectDom.$refs.selectCourseTaskDlg_selectListRef.gridComplete();
				},
				onSelectRow:function(rowid, status){
					//单选则选择当前
					g_openSelecteCourseTaskInner_selectDom.$refs.selectCourseTaskDlg_selectListRef.formatData( rowid, status);
				},
				onSelectAll: function(aRowids, status) {
					g_openSelecteCourseTaskInner_selectDom.$refs.selectCourseTaskDlg_selectListRef.formatData(aRowids, status);
				},
				loadComplete : function() {
					var table = this;
					setTimeout(function(){	 
					updatePagerIcons(table); 
					}, 0); 
					
					$("#selectCourseTaskDlg_selectInfoWrap").height($("#selectCourseTaskDlg_selectInfoWrap")[0].offsetHeight)
				} 
			});
        	$("#selectCourseTaskTable").jqGrid('navGrid',"#selectCourseTaskTable_nav",{
        		edit : false,
        		del : false,
        		add : false,
        		search : false,
        		refresh : true,
        		refreshicon : 'ace-icon fa fa-refresh green'
        	});
            g_initDlg = $("#selectCourseTaskDlg").dialog({
                autoOpen: false,
                width:getClientWidth()*0.6,
                title: ""+getLanguage("auto_2593")+"",
                modal: true,
                appendTo: "form",
                draggable: true,
                resizeable: true,
                buttons:
                	[
                        {
                        	text:"<spring:message code='0000_ok'/>",
                            "class": "btn btn-primary btn-minier",
                            click: function () {
                                selectCourseTaskOK();  
                            }
                        },/*button确定  */
         				{
                        	  text:"<spring:message code='0000_cancle'/>",
                            "class": "btn btn-default btn-minier",
                            click: function () {
								g_initDlg.dialog("close");
                            }
                        }
                    ],/* 按钮 */
                close: function () {

                }
            });
        } 
        g_openSelecteCourseTaskInner_selectDom.data={};
        $("#selectCourseTaskDlg .filter_cell").val("");
		selectCourseTaskDlg_select();
		g_initDlg.dialog("open");
        return false;
    }
	$("#query_selectCourseTask").click(function(){ 
		selectCourseTaskDlg_select();
	})
	 
	$("#clear_selectCourseTask").click(function(){  	 
       $("#selectCourseTaskDlg .filter_cell").val("");
    })
        	
    function selectCourseTaskOK() {  //将选择的行打包json数组输出
        OpenConfirmDlg(getLanguage("x_0080"), function(data) {
            if(data !== 'cancle'){
                var select = g_openSelecteCourseTaskInner_selectDom.$refs.selectCourseTaskDlg_selectListRef.getValue();
                if(select.length > 0) 
                {
                    if(g_openSelecteCourseTaskInner_param["isMul"] == "0"){
                        selectCourseTaskDlgCallBack(select[0]);	
                    }
                    else{
                        selectCourseTaskDlgCallBack(select);
                    }
                }
                g_initDlg.dialog("close");
            }
        })
		
    }
    function selectCourseTaskDlg_select()
    {

    		$('#selectCourseTaskTable').jqGrid("clearGridData");
    		$("#selectCourseTaskTable").jqGrid('appendPostData', g_openSelecteCourseTaskInner_param);
    		$("#selectCourseTaskTable").jqGrid('setGridParam', {
    			datatype : 'json'
    		}).trigger('reloadGrid');
    }
</script>
