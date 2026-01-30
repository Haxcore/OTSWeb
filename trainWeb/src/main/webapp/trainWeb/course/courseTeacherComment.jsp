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
        <div class="allcomment">
            <div class="container-fluid  form-horizontal "
                style="margin-top: 5px;">
                <div class="row-fluid form-group">


                    <div class="col-md-9">
                        <div class="col-md-3">
                            <div class="row-fluid ">
                                <label class="col-md-4 control-label no-padding-right">
                                    <spring:message code="auto_1938"/> </label>
                                <div class="col-md-8">
                                    <input type="text" id="courseTeacher_nameFilter"
                                        class="col-md-12 filter_cell" />
                                </div>
                            </div>
                        </div>


                    </div>
                    <div class="col-md-3">
                        <div class="btn-group pull-right">
                            <button class="btn btn-primary " type='button' id="courseTeacher_query">
                                <spring:message code="0000_query" />
                            </button>
                            <button class="btn btn-default " type='button' id="courseTeacher_clear">
                                <spring:message code="0000_clear" />
                            </button>
                        </div>
                    </div>
                </div>
            </div>


            <table id="teacherTable"></table>
            <div id="teacherTablenav"></div>
          
        </div>
		
		<%@ include file="../../commonResource/jsp/asynhead.jsp"%>

	</form>
	<script type="text/javascript">
	var courseId = null;


	g_docReady =(function() {
		courseId = GetRequest()["id"]


		$("#courseTeacher_clear").click(function(){
			
			$(".filter_cell").val("");
		});

		$("#teacherTable").jqGrid(
			{
				url : '/mainFrame/trainWeb/Course/queryCourseLectureComments',
				datatype : 'local',
				mtype : 'post',
				height:460,
				width : getContentWidth() - 200,
				shrinkToFit: false,
				postData : {
					"querycolumn" : JSON.stringify([ 'id','name','code' ,'type', 'overRate']),
					"idcolumn" : "id"
				},
				colNames: ['id',getLanguage('auto_1659'),getLanguage('h_code'),getLanguage('auto_1957'),getLanguage('auto_2103'),getLanguage('s_completion_0005')],
				colModel : [
						{
							name : 'id',
							width : 0,
							editable : true,hidden:true
						},
						{
							name : 'name',
							width : 150
						},
						{
							name : 'code',
							width : 200,
						},{
							name : 'type',
							width : 150
						},{
							name : 'overRate',
							width : 150
						},
						{
							name : 'oper',
							width : 200,sortable:false,
							
							formatter : function(cellvalue, options, rowObject) {
						
								var lookFunc = "onclick=openTeacherDetailDlg(event,this)";
								return  '<div class="btn-group" >' +
								"<button   type='button' class='btn btn-primary btn-sm'  " + lookFunc + " lid= '" +rowObject[0] + "'>"+getLanguage("auto_2008")+"</button></div>"
								
								+"</div>"
								;
							}
						}
					],
				viewrecords : true,
				rowNum : 30,
				sortname: 'overRate', //设置默认的排序列
				sortorder: 'desc',
				rowList : [ 30, 60,100 ],
				pager : $("#teacherTablenav"),
				loadComplete : function() {
					var table = this;
					setTimeout(function() {
						updatePagerIcons(table);
					}, 0);
				}
			});

		$("#teacherTable").jqGrid( 'navGrid', "#teacherTablenav",
			{ //navbar options
				edit : false,
				editicon : 'ace-icon fa fa-pencil blue',
				add : false,
				addicon : 'ace-icon fa fa-plus-circle purple',
				search : false,
				delicon : 'ace-icon fa fa-trash-o red',
				del:false,
				refresh : true,
				refreshicon : 'ace-icon fa fa-refresh green'
		});
		
		
		setJqgridWidthAutoAttr("teacherTable", "teacherTablenav");
		// resizeGirdHeight("teacherTable");
		reloadTeacherComment();

		$("#courseTeacher_query").click(function(){
			reloadTeacherComment();
		});
		$(window).resize(function() {
			$(window).unbind("onresize");
			$(window).bind("onresize", this);
		});

	})

	function reloadTeacherComment() {

		$("#teacherTable").jqGrid('appendPostData', {
			"id" : courseId,
			"name":$("#courseTeacher_nameFilter").val()
		});
		$("#teacherTable").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid');
	}

	function openTeacherDetailDlg(event,target){
		event.stopPropagation()
		openTeacherCommentDetailDlg(function(){

		},{"id":courseId,"lid":$(target).attr("lid")});
	}

	 // 增加iframeResizeLoad事件， resize的时候调用
	 function iframeResizeLoad() {
		$("#teacherTable").setGridWidth(getContentWidth() - 30)
		setJqgridWidthAutoAttr("teacherTable", "teacherTablenav");
		resizeGirdHeight("teacherTable");
		$(".ui-jqgrid-hbox table").css("width", "100%")
	}

	
	
	</script>
</body>
</html>
