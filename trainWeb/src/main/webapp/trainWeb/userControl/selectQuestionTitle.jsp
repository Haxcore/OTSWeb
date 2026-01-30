<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

 <style>
	 
	 #selecteQuestionTitleDlg{
		display: flex;
		overflow: hidden;
	}
	#selecteQuestionTitleDlg .selectInfoWrapquestionTitle{
		flex: 1;
		box-sizing: border-box;
		padding-left: 15px;
    	overflow: hidden;
	}
	.form-row{
		display: flex;
		margin: 20px;
	}
	.form-row-label{
		display: inline-block;
		width: 70px;
	}
 </style>
 <form>
	
	<!-- 新增和编辑数据项 -->
	 <div id="select_tagQueryDlg" style="display: none">
	
		<table style="width:100%">
			<div class="form-row">
				<span class="form-row-label"><span style="color: red;">*</span><spring:message code='4000_16'/>：</span>
				<input type="text" id="nation_name" maxlength = "51" name="nation_name" class="TextBoxStyle required p_queryeditdlg_needcheck cellbox" />
			</div>
			<div class="form-row">
				<span class="form-row-label"><spring:message code='auto_2648'/>：</span>
				<select id="nation_system" style="width: 162.8px;height:32px; background-color: #eeeeee;" disabled="disabled">
					<option value="0" selected="selected"><spring:message code="auto_677"/></option>
					<option value="1"><spring:message code="auto_676"/></option>
				</select>
			</div>
			<div class="form-row">
				<span class="form-row-label"><spring:message code='remark'/>：</span>
				<textarea rows="5" id="nation_desc" class="cellbox" maxlength = "300"
						style="width: 100%">
				</textarea>
			</div>
	
		</table>
	</div>
	<!-- 数据项的弹框 -->
	<div id="selecteQuestionTitleDlg" class="row-fluid">
			<div>
				<div class="row-fluid" style="margin-bottom:40px">
					<div  class="col-md-4 ">
						<label class="col-md-4 control-label no-padding-right" style="margin-top:5px">
							<spring:message code="4000_42"/>: </label>
						<div class="col-md-8">
							<input type="text" id="filter_name_repo_question_title_dlg" class="col-md-12 filter_cell" />
						</div>
					</div>
					 
					<div  class="col-md-8">
						<div class="btn-group pull-left">
							<button  type='button' class="btn btn-sm btn-primary " id="query_QuestionTitleRepository">
								<spring:message code="0000_query" />
							</button>
							<button  type='button' class="btn btn-sm btn-default " id="clear_QuestionTitleRepository">
								<spring:message code="0000_clear" />
							</button>
						</div>
					</div>
				</div>
				<div class="row-fluid">
					<table id="selectQuestionTitleTable"></table>
					<div id="selectQuestionTitleTable_nav"></div>
				</div>
			</div>
			<div class="selectInfoWrapquestionTitle" id="selectInfoWrapquestionTitle">
				<table-select-mode 
					 v-bind:bind ="bind" 
					 ref="selectQuestionTitleListRef" 
					 v-bind:data="data" 
					 v-on:change-func="change" ></table-select-mode>
			</div>
	 
	</div>
 </form>



<script type="text/javascript" language="javascript">
	var knowledgeAndTagDlg=null
	$(function(){
		checkTextLen(50)//校验输入长度为50

		$('#nation_name').rules("add", {
			checklength: true
		});
	})

	function resetValidator() {
		validateInit.resetForm();
		var errorDomArr = $(".has-error");
		errorDomArr.each(function() {
			$(this).removeClass("has-error");
		})
	}
    var selectQuestionTitleCallBack = null;
	var g_OpenselecteQuestionTitleInner = false;
	// 初始化右侧选中栏
	var selectQuestionTitleDom = new Vue({
		el: "#selectInfoWrapquestionTitle",
		data: {
			data: {},
			bind: "#selectQuestionTitleTable",
		},
		methods: {
			change: function(data){
				this.data = Object.assign({}, data);
			}
		}
	})
    function openSelecteQuestionTitleInner(callBack,param) {
        selectQuestionTitleCallBack = callBack;
        
        if (!g_OpenselecteQuestionTitleInner) {
			g_OpenselecteQuestionTitleInner = true;
			
 	 
        	$("#selectQuestionTitleTable").jqGrid({
        		  url:"/mainFrame/CommonResource/queryDataDictionnaryItems",
        	      datatype: 'json',
        	      mtype: 'post',		 
        	      height: getContentHeight()/2,
        		  width: getClientWidth()/2.8,
        		  postData : {
						"querycolumn" : JSON.stringify([ 'id','name','system','systemtext', 'Des']),
						"idcolumn" : "id",
						 
						"id":"TrainTagID",//复制模块id
					 
					},
					colNames : [ 'ID',getLanguage('4000_42'), 'system',getLanguage('auto_2648'), getLanguage('auto_1209')],
					colModel : [ {
								name : 'id',
								index : "id",
								hidden : true,
								sortType : "int",
								width : 0
							},
							{name : 'name',sortable:false},
							{ name: 'system', hidden: true,  width:0,  align:'left', sorttype: "text", title: false, align: "center" },
							{ name: 'systemtext',hidden: true, width:0,  align:'left', sorttype: "text", title: false, align: "center" },
                            { name: 'Des',hidden: true, index: 'Des', align:'left',sorttype: "text", sortable: false, editable: true}
							 ],/* colModel */
		            //toolbar: [true, "top"],
					viewrecords : true,
					rowNum:30,
					rowList:[30,50,100],
					sortname:"name",
					sortorder:'asc',
					pager : $("#selectQuestionTitleTable_nav"),
					multiselect: true,
					loadComplete : function() {
						var table = this;
						setTimeout(function(){	 
							updatePagerIcons(table); 
						}, 0);
						$("#selectInfoWrapquestionTitle").height($("#selectInfoWrapquestionTitle")[0].offsetHeight)
					},
					gridComplete: function() {
						selectQuestionTitleDom.$refs.selectQuestionTitleListRef.gridComplete();
					},
					onSelectRow:function(rowid, status){
						selectQuestionTitleDom.$refs.selectQuestionTitleListRef.formatData( rowid, status);
					},
					onSelectAll: function(aRowids, status) {
						 selectQuestionTitleDom.$refs.selectQuestionTitleListRef.formatData(aRowids, status);
					}
				});
        	$("#selectQuestionTitleTable").jqGrid('navGrid',"#selectQuestionTitleTable_nav",{
        		edit : param==='knowledge'?false: hasRight("2001_OTSmgr_EditDataItem"),
        		del : param==='knowledge'?false: hasRight("2001_OTSmgr_DeleteDataItem") ,
        		add : param==='knowledge'?false:hasRight("2001_OTSmgr_AddDataItem"),
        		search : false,
        		refresh : true,
				refreshicon : 'ace-icon fa fa-refresh green',
				addtitle: ""+getLanguage("0000_title_add")+"", deltitle: ""+getLanguage("0000_title_del")+"", edittitle: ""+getLanguage("0000_title_edit")+"", 
				addfunc: function () {
                        $(".cellbox").val("");
                        $("#nation_system").val("0");
                        resetValidator(); //清除校验
                        $("#select_tagQueryDlg").dialog("option", "title", ""+getLanguage("0000_title_add")+"");
                        $("#select_tagQueryDlg").dialog("open");
					},
				editfunc: function () {
					if(Object.keys(selectQuestionTitleDom.data).length >1){
						OpenMsgDlg(getLanguage('x_0714'));
						return;
					}
					var id = $("#selectQuestionTitleTable").jqGrid('getGridParam', 'selrow');
					if(IsNull(id)){
							OpenMsgDlg(""+getLanguage("auto_2466")+"");
							return;
					}
					var rowdata = $('#selectQuestionTitleTable').jqGrid('getRowData', id);

					$("#nation_name").val(rowdata["name"]);
					$("#nation_system").val(rowdata["system"] );
					$("#nation_desc").val(rowdata["Des"]);
					resetValidator(); //清除校验
					$("#select_tagQueryDlg").dialog("option", "title", ""+getLanguage("3000_45")+"");
					$("#select_tagQueryDlg").dialog("open");
				},
				delfunc: function () {
					if(Object.keys(selectQuestionTitleDom.data).length >1){
						OpenMsgDlg(getLanguage('x_0715'));
						return;
					}
					var id = $("#selectQuestionTitleTable").jqGrid('getGridParam', 'selrow');
					if (IsNull(id)) {
						OpenMsgDlg("" + getLanguage("auto_2466") + "");
						return;
					}

					var rowdata = $("#selectQuestionTitleTable").jqGrid('getRowData', id);
					OpenConfirmDlg(  ""+getLanguage("auto_1538")+"?", function () {
						
						PostRequest( "/mainFrame/CommonResource/deleteDataDictionnaryItem", function (data) {
							if (data["result"] == "Failed") {
								OpenMsgDlg(  data["param"]);
							} else {
								if(rowdata){
									formatJqGridPage($("#selectQuestionTitleTable"));
								}
								//清除右侧选中项
								selectQuestionTitleDom.$refs.selectQuestionTitleListRef.formatData( $("#selectQuestionTitleTable").jqGrid('getGridParam', 'selrow'), false);
								$("#selectQuestionTitleTable").jqGrid("delRowData", $("#selectQuestionTitleTable").jqGrid('getGridParam', 'selrow'));
								
								$("#selectQuestionTitleTable").trigger('reloadGrid');
							}
						}, {    "id": $("#selectQuestionTitleTable").jqGrid('getGridParam', 'selrow') });
					}
					);
				}
                
        	});
			
			$("#select_tagQueryDlg").dialog({closeText:""+getLanguage("0000_close")+"",
                autoOpen: false,
                title: ""+getLanguage("auto_679")+"",
                width: 700,
                modal: true,
                appendTo: "form",
                buttons:[
                {
                    text: ""+getLanguage("0000_ok")+"",
                    "class": "btn btn-primary btn-minier",
                    click: function () {
						
                        if (!$(".p_queryeditdlg_needcheck").valid()) {
                            return;
						}
						
                        if ($("#select_tagQueryDlg").dialog("option", "title") == ""+getLanguage("0000_title_add")+"") {
                            PostRequest( "/mainFrame/CommonResource/addOrEditDataDictionnaryItem", function (data) {
                                if (data["result"] != "success") {
                                    OpenMsgDlg(  data["param"])
                                }
                                else {
                                    $("#selectQuestionTitleTable").trigger('reloadGrid');
                                    $(".cellbox").val("");
                                    $("#nation_system").val("0");
                                    $("#select_tagQueryDlg").dialog("close");//关闭对话框
                                }
                            }, {
                                "parentid": 'TrainTagID',
                                "name": $("#nation_name").val(),
                                "desc": $("#nation_desc").val(),
							});
							
                        }
                        else {
							var id = $("#selectQuestionTitleTable").jqGrid('getGridParam', 'selrow');
                        	selectQuestionTitleDom.data[id].name = $('#nation_name')[0].value;
                            PostRequest( "/mainFrame/CommonResource/addOrEditDataDictionnaryItem", function (data) {
                                if (data["result"] != "success") {
                                    OpenMsgDlg(  data["param"])
                                }
                                else {
                                	$(".cellbox").val("");
                                    $("#nation_system").val("0");
                                    $("#selectQuestionTitleTable").trigger('reloadGrid');
                                    $("#select_tagQueryDlg").dialog("close");
                                }
                            }, {
                                "id": id,
                                "name": $("#nation_name").val(),
                                "system": $("#nation_system").val(),
                                "desc": $("#nation_desc").val(),
                            });
                        }
                        
                    }
                },
 				{
                    text: ""+getLanguage("0000_cancle")+"",
                    "class": "btn btn-default btn-minier",
                    click: function () {               	 
                        $(this).dialog("close");                   
                    }
                }
            ],
                close: function () {
                }
            });

			
			
			knowledgeAndTagDlg = $("#selecteQuestionTitleDlg").dialog({
                autoOpen: false,
            	width:getClientWidth()/2,
                title: ""+getLanguage("auto_2605")+"",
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
                                selectQuestionTitleOK(this);
                                selectQuestionTitleDom.data = {};
                            }
                        },/*button确定  */
         				{
                        	  text:"<spring:message code='0000_cancle'/>",
                            "class": "btn btn-default btn-minier",
                            click: function () {
								selectQuestionTitleDom.data = {};
								knowledgeAndTagDlg.dialog("close");
                                // $(this).dialog("close");
                            }
                        }
                    ],/* 按钮 */
                close: function () {

                }
            });
		
		} 
		
		clearFilterStatefunc();
    	$('#selectQuestionTitleTable').jqGrid("clearGridData");
		selectQuestionTitleDom.data = selectQuestionTitleCallBack()

       // $("#selectQuestionTitleTable").jqGrid('setGridParam', { datatype: 'json' }).trigger('reloadGrid');
		// $("#selecteQuestionTitleDlg").dialog("open");
		reload_QuestionTitleSelect();
		knowledgeAndTagDlg.dialog("open");
        return false;
    }
	$("#query_QuestionTitleRepository").click(function(){
		reload_QuestionTitleSelect();
	})
	$("#clear_QuestionTitleRepository").click(function(){
		
		clearFilterStatefunc();
	})


	function clearFilterStatefunc(){
		$("#selecteQuestionTitleDlg .filter_cell").val("");
        $("#selecteQuestionTitleDlg #filter_type_repo").val("-1");
	}

    function selectQuestionTitleOK(objDlg) {  //将选择的行打包json数组输出
		var select = selectQuestionTitleDom.$refs.selectQuestionTitleListRef.getValue();
		console.log('select',select);
    	// if(select.length> 0){
   		// 	selectQuestionTitleCallBack(select);
		// }
		selectQuestionTitleCallBack(select);
		$(objDlg).dialog("close");
        // $("#selecteQuestionTitleDlg").dialog("close");
    }
    function reload_QuestionTitleSelect()
    {
    	var param = {
    		 
    			"name" : $("#filter_name_repo_question_title_dlg").val()
    		 
    		};
    		$('#selectQuestionTitleTable').jqGrid("clearGridData");
    		$("#selectQuestionTitleTable").jqGrid('appendPostData', param);
    		$("#selectQuestionTitleTable").jqGrid('setGridParam', {
    			datatype : 'json'
    		}).trigger('reloadGrid');
    		
    	}
</script>
