<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>

</head>
<body>
	<form>
        <div class="allcomment"  id="classCommentDlg" style="display: none">
            <div class="container-fluid  form-horizontal "
                style="margin-top: 5px;">
                <div class="row-fluid form-group">


                    <div class="col-md-9">
                        <div class="col-md-3">
                            <div class="row-fluid ">
                                <label class="col-md-4 control-label no-padding-right">
                                    <spring:message code="auto_2201"/>: </label>
                                <div class="col-md-8">
                                    <input type="text" id="classCom_nameFilter"
                                        class="col-md-12 filter_cell" />
                                </div>
                            </div>
                        </div>


                    </div>
                    <div class="col-md-3">
                        <div class="btn-group pull-right">
                            <button class="newBtn btn-search" type='button' id="classCom_query">
                                <spring:message code="0000_query" />
                            </button>
                            <button class="newBtn btn-reset" type='button' id="classCom_clear">
                                <spring:message code="0000_clear" />
                            </button>
                        </div>
                    </div>
                </div>
            </div>


            <table id="classComment_Table"></table>
            <div id="classComment_Tablenav"></div>

            <div id="textareaDlg" title="<spring:message code='auto_2101'/>" style="display: none">
                <textarea type="text" id="classComment_text"
                    style="width: 100%; height: 250px" placeholder=""
                    name="classComment_text" readonly="readonly"
                    class="from-group  questionDlg_cell"></textarea>
            </div>
          
        </div>
		
		<%@ include file="../../commonResource/jsp/head.jsp"%>

	</form>
	<script type="text/javascript">

	var classId = GetRequest()["id"];
	var ifShowDlg = false
	var trainClassCommentCallBack = null;
	var g_trainClassCommentInner = false;
	var g_trainClassCommentInner_param = null;
	var classComDlg = null



    function openClassCommentInner(callBack,param) {

		ifShowDlg=true
        trainClassCommentCallBack = callBack;
		g_trainClassCommentInner_param = param;

		
		
		if (!g_trainClassCommentInner) {
			g_trainClassCommentInner = true

			classComDlg =$("#classCommentDlg").dialog({
                autoOpen: false,
				width:getContentWidth()-500,
				height:670,
                title: getLanguage('x_0655'),
                modal: true,
                appendTo: "form",
                draggable: true,
                resizeable: true,
                buttons:[
	 				{
	                    text:"<spring:message code='0000_ok'/>",
	                    "class": "btn btn-default btn-minier",
	                    click: function () {
							classComDlg.dialog("close");
							$.jgrid.gridUnload('#classComment_Table')

	                    }
	                }
	            ]  ,
                close: function () {
					classComDlg.dialog("close");
					$.jgrid.gridUnload('#classComment_Table')

                }
            });

		}
		
		initClassComTable()
		setJqgridWidthAutoAttr("classComment_Table", "classComment_Tablenav");
		reloadClassComment();
		checkTextInit();
		classComDlg.dialog("open");
        return false;
    }
    
	$(function(){
		
		if(!ifShowDlg){

			initClassComTable(classId)
			
			setJqgridWidthAutoAttr("classComment_Table", "classComment_Tablenav");
			reloadClassComment();
			checkTextInit();
			$(window).resize(function() {
				$(window).unbind("onresize");
				$(window).bind("onresize", this);
			});
			
			parent.resizecommentPageframe();
			$('#classCommentDlg').show()
			
		}
		$("#classCom_clear").click(function(){
			$("#classCom_nameFilter").val("");
		});
		$("#classCom_query").click(function(){
			reloadClassComment();
		});
	})
	
	function initClassComTable() {
		$("#classComment_Table").jqGrid(
			{
				url : '/mainFrame/trainWeb/trainClass/queryMultiAngleComment',
				datatype : 'local',
				mtype : 'post',
				height: 400,
				width : getContentWidth() - 200,
				shrinkToFit: false,
				postData : {
                    "querycolumn" : JSON.stringify([ 'id','creater', 'createrId', 'avgOverRate','avgTaskConentItems','avgManageRate', 'oper','arrangeRate','serviceRate',
                                        'materialsRate','siteFacilityRate','teachOrganizationRate','helpfulnessRate','strictRate',
                                        'recommendabilityRate','impressionContent','suggestionsContent','createtime']),
                    "idcolumn" : "id",
				},
                colNames: ['id', getLanguage('auto_2201'), getLanguage('y_0156') + 'id', getLanguage('x_0646'), getLanguage('x_0647'), getLanguage('z_0336'), getLanguage('x_0656'), 
                getLanguage('x_0651'), getLanguage('z_0304'), getLanguage('z_0305'), getLanguage('z_0306'), getLanguage('z_0307'), getLanguage('z_0308'), getLanguage('z_0309'), 
                getLanguage('z_0310'), getLanguage('z_0311'), getLanguage('z_0312'), getLanguage('4000_05')],
				colModel : [
						{
							name : 'id',
							width : 0,
							editable : true,hidden:true
						},
						{
							name : 'creater',
                            width : 100,
						},
						{
							name : 'createrId',
                            width : 0,
                            hidden:true
						},{
							name : 'avgOverRate',
							width : 95
						},{
							name : 'avgTaskConentItems',
							width : 95
						},{
							name : 'avgManageRate',
							width : 95
						},{
							name : 'oper',
							width : 100,
							sortable:false,
                            formatter : function(cellvalue,options, rowObject) {

                                var openClassTask = "onclick=openClassTask(this)";
                                return  '<div>' +
                                "<button type='button' class='newBtn btn-search' style='padding:3px 13px' " + openClassTask +" cid='"+rowObject[0]+ "' id= '" +rowObject[2] + "'>"+getLanguage("auto_1697")+"</button></div>"
                                
                                +"</div>"
                                ;
                            }
						},{
							name : 'arrangeRate',
							width : 95
						},{
							name : 'serviceRate',
							width : 95
						},{
							name : 'materialsRate',
							width : 95
						},{
							name : 'siteFacilityRate',
							width : 110
						},{
							name : 'teachOrganizationRate',
							width : 95
						},{
							name : 'helpfulnessRate',
							width : 120
						},{
							name : 'strictRate',
							width : 100
						},{
							name : 'recommendabilityRate',
							width : 150
						},{
							name : 'impressionContent',
                            width : 90,
                            sortable:false,
                            formatter : function(cellvalue,options, rowObject) {
                            
                                if(IsNull(cellvalue)){
                                    return "---";
                                }

                                var checkFunc = "onclick=checkFunc(this,'z_0311')";
                                return  '<div>' +
                                "<button type='button' class='newBtn btn-search' style='padding:3px 13px' " + checkFunc + " content= '" +rowObject[15] + "'>"+getLanguage("auto_1697")+"</button></div>"
                                
                                +"</div>"
                                ;
                            }
						},{
							name : 'suggestionsContent',
                            width : 95,
                            sortable:false,
                            formatter : function(cellvalue,options, rowObject) {
                            
                                if(IsNull(cellvalue)){
                                    return "---";
                                }

                                var checkFunc = "onclick=checkFunc(this,'z_0312')";
                                return  '<div>' +
                                "<button   type='button' class='newBtn btn-search' style='padding:3px 13px'  " + checkFunc + " content= '" +rowObject[16] + "'>"+getLanguage("auto_1697")+"</button></div>"
                                
                                +"</div>"
                                ;
                            }
						},{
							name : 'createtime',
							width : 150
						},
					],
				viewrecords : true,
				rowNum : 30,
				sortname: 'createtime', //设置默认的排序列
				sortorder: 'desc',
				rowList : [ 30, 60,100 ],
				pager : $("#classComment_Tablenav"),
				multiselect : true,
				loadComplete : function() {
					var table = this;
					setTimeout(function() {
						updatePagerIcons(table);
					}, 0);
				}
			});

		$("#classComment_Table").jqGrid( 'navGrid', "#classComment_Tablenav",
			{ //navbar options
				edit : false,
				editicon : 'ace-icon fa fa-pencil blue',
				add : false,
				addicon : 'ace-icon fa fa-plus-circle purple',
				search : false,
				delicon : 'ace-icon fa fa-trash-o red',
				del : g_trainClassCommentInner_param?.from =='reportDlg' ? false : true,
				delfunc : function() {
					var $jqgried = $("#classComment_Table");
					var selectid = $jqgried.jqGrid('getGridParam', 'selarrrow');
					if (selectid.length == 0) {
						return;
					}
					var param = {
						"ids" : JSON.stringify(selectid)
					};
					if(!!parseInt(sessionStorage.getItem("classPubState"))){			
						OpenMsgDlg(""+getLanguage("auto_1807")+"");
						return false;
					}

					OpenConfirmDlg(""+getLanguage("auto_1630")+"?", function(param){
						
						PostRequest(
								"/mainFrame/trainWeb/trainClass/deleteClassOverallComment",
								function(data) {

									if (data["result"] == "success") {
										reloadClassComment();

									} else {
										OpenMsgDlg(data["param"]);
									}
								}, param);
						
					},param);
				},
				refresh : true,
				refreshicon : 'ace-icon fa fa-refresh green'
		});
		
	}

	function openClassTask(target) {
		openCourseTaskCommentDlg(function(){

		},{"cid":$(target).attr("cid"),"id":$(target).attr("id"),'type':'classTask'});
	}

    function checkFunc(target,title=""){
		$(".questionDlg_cell").val('');
		$("#classComment_text").val($(target).attr("content"));

		if(title){
			$("#textareaDlg").dialog("option", "title", getLanguage(title));
		}
		$("#textareaDlg").dialog("open");
	}


	function reloadClassComment() {
		$("#classComment_Table").jqGrid('appendPostData', {
			"id" : g_trainClassCommentInner_param ? g_trainClassCommentInner_param.id :classId,
			"name":$("#classCom_nameFilter").val()
		});
		
		$("#classComment_Table").jqGrid('setGridParam', {
			datatype : 'json',
		}).trigger('reloadGrid');
    }
	

    function checkTextInit(){
			$("#textareaDlg").dialog(
					{
						closeText : ""+getLanguage("0000_close")+"",
						autoOpen : false,
						width : 500,
						modal : true,
						appendTo : "form",
						resizable : true,
						title : ""+getLanguage("auto_2101")+"",
						buttons : [
								{
									text : "<spring:message code='0000_ok'/>",
									"class" : "btn btn-primary btn-minier",
									click : function() {
										$("#textareaDlg").dialog("close");
										
									}
								}
							 ],
						close : function() {
						}
		    }); 
	}
		

	</script>
</body>
</html>
