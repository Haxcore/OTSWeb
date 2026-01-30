<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
</head>

<style>
	html .ui-jqgrid .ui-jqgrid-bdiv{
		overflow-x: hidden;
	}
</style>
<body>
 <form>
 <%@ include file="../../commonResource/jsp/asynhead.jsp"%>
		<div class="container-fluid  form-horizontal "
			style="margin-top: 5px;">
			<div class="row-fluid form-group">
				<div class="col-md-3">
					<div class="row-fluid ">
						<label class="col-md-4 control-label no-padding-right"> <spring:message code="4000_42"/> 
						</label>
						<div class="col-md-8">
							<input type="text" id="filter_lecture_name" class="col-md-12 filter_cell" />
						</div>
					</div>
				</div>

				<div class="col-md-9">
					<div class="btn-group pull-right">
						<button  type='button' class="btn btn-primary " id="lquery">
							<spring:message code="0000_query" />
						</button>
						<button  type='button' class="btn btn-default " id="lclear">
							<spring:message code="0000_clear" />
						</button>
					</div>
				</div>
			</div>
            <div class="row-fluid form-group">
                <button type="button" class="btn btn-primary" id="createPano">
                    <spring:message code="4000_11"/> 
                </button>
                <button type="button" class="btn btn-primary" id="selectPanoTrain">
                    <spring:message code="h_byPanoListSelect"/> 
                </button>
            </div>
		</div>

		<table id="panoManageTable"></table>
		<div id="panoManageTablenav"></div>
		<div id="createPanoTrain" style="display: none">
			<div class="inputWrapCom" style="padding-top: 20px;">
				<div  class="inputLabel" > 
					<div class="labelName"><spring:message code="h_panoTrainName" /></div>
				</div>
				<div class="inputCont">
						<input type="text" id="createName"/>
				</div>
			</div>
            <div class="inputWrapCom" style="padding-top: 20px;">
				<div  class="inputLabel" > 
					<div class="labelName"><spring:message code="4000_44" /></div>
				</div>
				<div class="inputCont">
                    <input type="text" id="createDetail"/>
				</div>
			</div>
            <div class="inputWrapCom" style="padding-top: 20px;">
				<div  class="inputLabel" > 
					<div class="labelName"><spring:message code="auto_909" /></div>
				</div>
                <div class="inputCont">
                    <div style="width: 231px;height: 130px;background-color: #dddddd;float:left; background: url('/mainFrame/trainWeb/img/default.jpg'); background-size: 100% 100%;"><img src="#" style="width: 231px;height: 130px; display: none;" id="pano-img"></div>
                    <div class="form-group" style="float:left; margin-top:52.5px;margin-left:5px;width: 192px;position: relative">
                        <div>
                            <button class="file-place-btn"><spring:message code="auto_1531"/></button>
                            <div id="file-place-name-baseInfo"  class="tomit" style="padding-left: 5px;"></div>
                        </div>
                        <input type="file" id="editEmployeePanoDlg_photo"  accept=".jpg,.png,.gif,.bmp" 
                                class="course_basicInfo_cell file-select-input"  />
                        <input type="hidden" id="file_path" class=" course_basicInfo_cell" />
                    </div>
                </div>
			</div>
		</div>
		
 </form>
	<script type="text/javascript">
	var g_initselect = [];
		function openTask(target) {
			
			parent.AddItem("trainWeb/lectureComment.jsp");
		}
		function verssionSelect(target) {
			var param={
				'url':"/mainFrame/trainWeb/Course/selectTask_Vession",
				"id" :$( target).attr("rowid"),
				"courseId":g_courseid
			}
			//打开版本选择窗口
			openSelecteTaskVession(function(data) {
				
				
				
			},param);
		}
	 
        function searchTable(){
            var param = {
					"name" : $("#filter_lecture_name").val()
				};
				$('#panoManageTable').jqGrid("clearGridData");
				$("#panoManageTable").jqGrid('appendPostData', param);
				$("#panoManageTable").jqGrid('setGridParam', {
					datatype : 'json'
				}).trigger('reloadGrid');
        }
		var g_courseid = null;
		g_docReady = (function() {


            $("#editEmployeePanoDlg_photo").change(function() {
				if(this.files && this.files.length > 0){
            		$("#file-place-name-baseInfo").text(this.files[0].name)
            	}
				showPic(this.value,'editEmployeePanoDlg_photo','file_path','pano-img')
			})


			g_courseid=GetRequest()["id"];

            
			$("#lquery").click(function() {
				searchTable()
			});
			$("#lclear").click(function() {
				$(".filter_cell").val("");
                searchTable()
			});
            $("#createPano").click(function(){
		        var PanoTrainDlg=null;
            
            
                PanoTrainDlg = $("#createPanoTrain").dialog(
                    {

                        autoOpen : false,
                        width : 600,
                        title : getLanguage("4000_11")+"",
                        modal : true,
                        appendTo : "form",
                        draggable : true,
                        resizeable : true,
                        buttons : [

                                {
                                    text : "<spring:message code='0000_ok'/>",
                                    "class" : "btn btn-primary btn-minier",
                                    click : function() {
                                        let name = $("#createName").val()
                                        let remark = $("#createDetail").val()
                                        if(name == ""){
                                            OpenMsgDlg(""+getLanguage("auto_2034")+"");
                                            return ;
                                        }
                                        var file = document.querySelector('#editEmployeePanoDlg_photo');
                                        console.log(file);
                                        let param = new FormData()
                                        param.append('fromFile', file.files[0])
                                        param.append('type', 'forCourse')
                                        param.append('name', name)
                                        param.append('ownerid', GetRequest()["id"])
                                        param.append('remark', remark)
                                        PostRequest("/mainFrame/trainWeb/Course/addPanoPractice", function (data) {
                                            OpenMsgDlg(getLanguage('x_0435'))
                                            searchTable()
                                            PanoTrainDlg.dialog("close");
                                        }, param)
                                    }
                                },
                                {
                                    text : "<spring:message code='0000_cancle'/>",
                                    "class" : "btn btn-default btn-minier",
                                    click : function() {
                                        PanoTrainDlg.dialog("close");
                                    }
                                }

                        ],
                        close : function() {
                            PanoTrainDlg.dialog("close");
                        }
                    });
                PanoTrainDlg.dialog("option","title", getLanguage("4000_11")).dialog("open");
            })
            
            $('#selectPanoTrain').click(function(){
                OpenSelectByPanoDlg(function(){
                    searchTable()
                },{ownerid:GetRequest()["id"]})
            })
            $("#panoManageTable").jqGrid({
                url : '/mainFrame/trainWeb/Course/getCoursePanoPractice',
                datatype : 'local',
                mtype : 'post',
                height : 250,
                width : $("html").width(),
                autowidth:true,
				shrinkToFit:true,
                postData : {
                    idcolumn: 'id',
                    ownerid: GetRequest()["id"],
                    name: $('#filter_lecture_name').val(),
                    querycolumn: JSON.stringify(['id','code','name','createBy','createTime','remark']),
                },
                colNames : [
                        'id',
                        '<spring:message code="h_code"/>',
                        '<spring:message code="h_panoTrainName"/>',
                        '<spring:message code="4000_04"/>',
                        '<spring:message code="4000_05"/>',
                        '<spring:message code="4000_44"/>',
                        '<spring:message code="4000_07"/>',
                            ],
                colModel : [
                        {
                            name : 'id',
                            width : 200,
                            hidden:true,
                        },
                        {
                            name : 'code',
                            width : 80,
                        },
                        {
                            name : 'name',
                            width : 100  
                    
                        },
                        {
                            name : 'createBy',
                            width : 100  
                    
                        },
                    
                        {
                            name : 'createTime',
                            classes: "tomit",
                            formatter: function(cellvalue){

                                let time = new Date(cellvalue)
                                console.log(time);
                                let str = time.getFullYear() + '-' + (time.getMonth()+1) + '-' + time.getDate() + ' '+time.getHours()+':'+time.getMinutes()+':'+time.getSeconds();
                                return str
                            }
                        },
                        {
                            name : 'remark',
                            classes: "tomit"
                        },
                        {
                            name : 'operation',
                            width : 200,
                            title:false,
                            formatter : function(cellvalue,
                                    options, rowObject) {
                                var lecCheckFunc = "onclick=lecCheckFunc(this)";
                                var deletePano = "onclick=deletePano(this)"
                                return  '<div class="btn-group" >' +
                                "<button   type='button' class='btn btn-primary btn-sm' "+lecCheckFunc+ " rowid= '" + rowObject[0] + "'><spring:message code='auto_2086'/></button></div>"
                                +"<button   type='button' class='btn btn-primary btn-sm'"+lecCheckFunc+ " rowid= '" + rowObject[0] + "'><spring:message code='auto_803'/></button></div>"
                                +"<button   type='button' class='btn btn-primary btn-sm'"+deletePano+ " rowid= '" + rowObject[0] + "'><spring:message code='0000_title_del'/></button></div>"
                                +"</div>"
                                ;
                            }
                        },
                        ],
                viewrecords : true,
                sortname: "createTime",
                sortorder: 'desc',
                rowNum : 30,
                rowList : [ 30, 60,100 ],
                pager : $("#panoManageTablenav"),
                multiselect : true,
                loadComplete : function() {
                    var table = this;
                    window.parent.resizePanoTrainManage && window.parent.resizePanoTrainManage();
                }
            });
                $("#panoManageTable")
                    .jqGrid(
                        'navGrid',
                        "#panoManageTablenav",
                        { //navbar options
                            edit : false,
                            editicon : 'ace-icon fa fa-pencil blue',
                            add : false,
                            addicon : 'ace-icon fa fa-plus-circle purple',
                            search : false,
                            editfunc : function() {
                                    
                            },
                            addfunc : function() {
                                    
                            },
                            del : false,
                            delfunc : function() { 
                            },
                            delicon : 'ace-icon fa fa-trash-o red',
                            refresh : true,
                            refreshicon : 'ace-icon fa fa-refresh green'
                        });

			reloadLecTaskjqgrid();
			$(window).resize(function() {
				$(window).unbind("onresize");
				 
				$(window).bind("onresize", this);
			});
		});
	 	 
		function reloadLecTaskjqgrid() {
			$("#panoManageTable").jqGrid('appendPostData', {
				"id" : g_courseid
			});
			$("#panoManageTable").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');
		}
        
		function lecCheckFunc(target) {
            if(target.innerHTML == getLanguage('auto_2086')){
                AddItem("trainPractice/index.html#/trainManage/"+target.getAttribute('rowid')+"/panoTrain", '' , true)
            }else{
                OpenPreviewImageDlg(function(){},{
                    id: target.getAttribute('rowid')
                })
            }
		}
        function deletePano(target){
            let param = {
                ownerid: GetRequest()["id"],
                ids: JSON.stringify([target.getAttribute('rowid')])
            }
            PostRequest("/mainFrame/trainWeb/Course/deletePanoTrain", function (data) {
                OpenMsgDlg(getLanguage('y_0187'))
                searchTable()
            }, param)
            //target.getAttribute('rowid')
        }
	</script>
</body>
</html>
