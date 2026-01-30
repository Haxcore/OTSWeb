<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<div id="addOrEditSelectTeacherDlg" style="display:none;display:flex">
	<div class="modal-body" style="overflow-x: hidden ; width: 100%">
		<div class="btn-group form-group innerorout-type" data-toggle="buttons" style="margin-left: 0;">
			<select id="selectOutOrInner_addTeacher" class="form-control">
				<option value="inner">
					<spring:message code="auto_2506" />
				</option>
				<option value="out">
					<spring:message code="auto_2507" />
				</option>
			</select>
		</div>
		<div class="form-group" style="display: grid;">
			<label>
				<spring:message code="auto_2502" />
			</label>
			<div class="input-group innerTeacherProperty_addTeacher">
				<input type="text"
					class="form-control input_addOrEditTeacher_cell required need-check-addTeacher selectEmployee"
					id="employeeID_addTeacher" name="employeeID_addTeacher" readonly />
				<span class="input-group-addon selectEmployee">
					<i class=" fa fa-binoculars bigger-110"></i>
				</span>

				<input type="hidden" class="form-control input_addOrEditTeacher_cell " id="update_RowId_addTeacher" name="update_RowId_addTeacher"/>

			</div>
			<div class="input-group outTeacherProperty_addTeacher" style="display:none">
				<input type="text" class="form-control input_addOrEditTeacher_cell required need-check-addTeacher "
					id="addText_addTeacher" name="addText_addTeacher" />
			</div>
		</div>

		<div class="form-group outTeacherProperty_addTeacher" style="display:none">
			<label>
				<spring:message code="auto_2504" />
			</label>
			<select id="selectInstitution_addTeacher"
				class="required form-control teacherProperty need-check-addTeacher">
			</select>
		</div>
		<div class="form-group innerTeacherProperty_addTeacher">
			<label>
				<spring:message code="auto_1572" />
			</label>
			<input class="form-control input_addOrEditTeacher_cell required" id="depName_addTeacher"
				disabled="true"></input>
		</div>

		<div class="form-group">
			<label>
				<spring:message code="3000_11" />
			</label>
			<input id="outterTeacherCode_addTeacher" class="form-control input_addOrEditTeacher_cell outTeacherProperty_addTeacher"
				placeholder="<spring:message code='auto_1546'/>"></input>
			<input id="innerTeacherCode_addTeacher" class="form-control input_addOrEditTeacher_cell innerTeacherProperty_addTeacher"
				disabled="true"></input>
		</div>

		<div class="form-group">
			<label>
				<spring:message code="auto_2505" />
			</label>
			<textarea id="teacherSpecilly_addTeacher" class="form-control required  input_addOrEditTeacher_cell" rows="1" maxLength="50" placeholder="<spring:message code='x_0670'/>"></textarea>
		</div>
		<div class="form-group">
			<label>
				<spring:message code="auto_1600" />
			</label>
			<textarea class="form-control input_addOrEditTeacher_cell" id="addRemark_addTeacher" rows="1" maxLength="50" placeholder="<spring:message code='x_0670'/>"></textarea>
		</div>
	</div>
</div>

<script type="text/javascript" language="javascript">

    var addOrEditSelectTeacherDlgCallBack = null;
	var g_addOrEditSelecteTeacherInner = false;
	var g_addOrEditSelecteTeacherInner_selectDom = null;
	var g_addOrEditSelecteTeacherInner_param=null;
	var flagAdd= true;
	var flagInnerType= true;

	function resetValidator() {
		validateInit.resetForm();
		var errorDomArr = $(".has-error");
		errorDomArr.each(function() {
			$(this).removeClass("has-error");
		})
	}

    function addOrEditSelecteTeacherInner(callBack,param) {
    	g_addOrEditSelecteTeacherInner_param = param;
		addOrEditSelectTeacherDlgCallBack = callBack;
		
		if(g_addOrEditSelecteTeacherInner_param){
			flagAdd =false;
		}else{
			flagAdd =true;
		}
        if (!g_addOrEditSelecteTeacherInner) {
			g_addOrEditSelecteTeacherInner = true;         	
	
			$("#addOrEditSelectTeacherDlg").dialog({
                autoOpen: false,
                width: 600,
                title: flagAdd ?  getLanguage("0000_title_add") : getLanguage("0000_title_edit") ,
                modal: true,
                appendTo: "form",
                draggable: true,
                resizeable: true,
                //show: 'fade',
                ////hide: 'fade',
                buttons:
                	[
                        {
                        	text:"<spring:message code='0000_ok'/>",
                            "class": "btn btn-primary btn-minier",
                            click: function () {
								teacherSelectOK()
								
				             }
                        },/*button确定  */
         				{
                        	  text:"<spring:message code='0000_cancle'/>",
                            "class": "btn btn-default btn-minier",
                            click: function () {
								$("#addOrEditSelectTeacherDlg").dialog("close");
								resetValidator()
                            }
                        }
                    ],/* 按钮 */
                close: function () {
					$("#addOrEditSelectTeacherDlg").dialog("close");
					resetValidator()

                }
            });
		} 	   
	
		initData();
 		
        $("#addOrEditSelectTeacherDlg").dialog("open");
        return false;
	}

	$("#addOrEditSelectTeacherDlg .selectEmployee").click(function(){
 			//添加教师
			OpenselecteEmployee(function(data) { //打开成员选择窗口
					console.log(data);
					$("#addOrEditSelectTeacherDlg #employeeID_addTeacher").val(data["name"]);
					$("#addOrEditSelectTeacherDlg #employeeID_addTeacher").attr("name",data["id"]);
					$("#addOrEditSelectTeacherDlg #depName_addTeacher").val(data["dep"]);
					$("#addOrEditSelectTeacherDlg #innerTeacherCode_addTeacher").val(data["code"]);
			},null,false);
		})

	$("#addOrEditSelectTeacherDlg #selectOutOrInner_addTeacher").change(function (e) {//select改变事件
			var optionValue = $("#selectOutOrInner_addTeacher").val();
			if (optionValue == "inner") {
				//隐藏机构
				$(".innerTeacherProperty_addTeacher").show();
				$(".outTeacherProperty_addTeacher").hide();
			} else {
				//显示机构
				$(".innerTeacherProperty_addTeacher").hide();
				$(".outTeacherProperty_addTeacher").show();
			}
		});
	
	function getInstitution(value){
		PostRequest("/mainFrame/trainWeb/selectTrainInstitutionList", function(data){
			var tilist=data["child"];
			$("#addOrEditSelectTeacherDlg #selectInstitution_addTeacher").empty();
			//遍历数据，append到select标签中
			for(var i=0; i<tilist.length;i++)
			{
				var ti=tilist[i];
				var id=ti["id"];
				var name=ti["name"];
				$("#addOrEditSelectTeacherDlg #selectInstitution_addTeacher").append("<option value='"+id+"'>"+name+"</option>");

				if(value){
					$("#addOrEditSelectTeacherDlg #selectInstitution_addTeacher").val(value);
				}

			}		
			
			
		}, null); 
	}
	
	function initData(){
		$("#addOrEditSelectTeacherDlg #selectInstitution_addTeacher option:first").prop("selected", 'selected');
		$("#addOrEditSelectTeacherDlg #selectOutOrInner_addTeacher option:first").prop("selected", 'selected');
		$("#addOrEditSelectTeacherDlg #selectOutOrInner_addTeacher").trigger("change");
		$("#addOrEditSelectTeacherDlg .input_addOrEditTeacher_cell").val("");
		$("#addOrEditSelectTeacherDlg .innerorout-type").show();
		var gdlg_title="";
		if(!flagAdd){
			$("#addOrEditSelectTeacherDlg .innerorout-type").hide();

			var id =g_addOrEditSelecteTeacherInner_param["id"];
			var nameText=g_addOrEditSelecteTeacherInner_param["name"];
			var remarkText=g_addOrEditSelecteTeacherInner_param["remark"];
			var match=/(.*)(\(.*\))$/;
			var nameAlias=nameText.replace(match,function(all,key,address){return key});        
			var ownerInstitutionText=g_addOrEditSelecteTeacherInner_param["ownerInstitution"];
			var specilityText=g_addOrEditSelecteTeacherInner_param["specility"];
			var typeText=g_addOrEditSelecteTeacherInner_param["type"];
			var ownerInstitutionid=g_addOrEditSelecteTeacherInner_param["ownerInstitutionid"];
			var workCodeText=g_addOrEditSelecteTeacherInner_param["workcode"];
			var typeidText=g_addOrEditSelecteTeacherInner_param["typeid"];

			$("#addOrEditSelectTeacherDlg #employeeID_addTeacher").removeAttr("name");
			$("#addOrEditSelectTeacherDlg #update_RowId_addTeacher").val(id);
			$("#addOrEditSelectTeacherDlg #addRemark_addTeacher").val(remarkText);
			$("#addOrEditSelectTeacherDlg #teacherSpecilly_addTeacher").val(specilityText);

			if (typeText === getLanguage("auto_1655")) {//内部讲师
				flagInnerType=true;
				//隐藏机构
				$("#addOrEditSelectTeacherDlg .innerTeacherProperty_addTeacher").show();
				$("#addOrEditSelectTeacherDlg .outTeacherProperty_addTeacher").hide(); 
				$("#addOrEditSelectTeacherDlg #innerTeacherCode_addTeacher").val(workCodeText);
				$("#addOrEditSelectTeacherDlg #depName_addTeacher").val(ownerInstitutionText);
				$("#addOrEditSelectTeacherDlg #employeeID_addTeacher").val(nameAlias);

 			} else {//外部讲师
				//显示机构
				flagInnerType=false;
				$("#addOrEditSelectTeacherDlg .innerTeacherProperty_addTeacher").hide();
				$("#addOrEditSelectTeacherDlg .outTeacherProperty_addTeacher").show();
				$("#addOrEditSelectTeacherDlg #outterTeacherCode_addTeacher").val(workCodeText);
 				$("#addOrEditSelectTeacherDlg #addText_addTeacher").val(nameAlias);	
				getInstitution(ownerInstitutionid);	

			}
			gdlg_title= getLanguage("0000_title_edit");
		}else{
			getInstitution();
			gdlg_title= getLanguage("0000_title_add");
		}

		$("#addOrEditSelectTeacherDlg").dialog("option", "title",gdlg_title);

	}

	function teacherSelectOK(){


		if (!$(".need-check-addTeacher").valid()) {
			return;
		}
		var param = {};
		var url = null;

		if (flagAdd) {
			url = "/mainFrame/trainWeb/addLecturer";

			//判断外部还是内部讲师
			if ($("#selectOutOrInner_addTeacher").val() == "out") {
				param = {
					"name": $("#addText_addTeacher").val(),
					"remarks": $("#addRemark_addTeacher").val(),
					"specility": $("#teacherSpecilly_addTeacher").val(),
					"trainInstitution": $("#selectInstitution_addTeacher option:selected").val(),
					"workcode": $("#outterTeacherCode_addTeacher").val(),
					"type": "out"
				};
			} else {
				param = {
					"name": $("#employeeID_addTeacher").val(),
					"remarks": $("#addRemark_addTeacher").val(),
					"specility": $("#teacherSpecilly_addTeacher").val(),
					"employeeID": $("#employeeID_addTeacher").attr("name"),
					"workcode": $("#innerTeacherCode_addTeacher").val(),
					"type": "inner"
				};
			}

		} else {
			url = "/mainFrame/trainWeb/updateLecturer";
			var selectid = $("#update_RowId_addTeacher").val();

			var empname = "";
			if (!flagInnerType) {
				empname = $("#addText_addTeacher").val();
			} else {
				empname = $("#employeeID_addTeacher").val();
			}

			param = {
				"id": selectid,
				"name": empname,
				"remark": $("#addRemark_addTeacher").val(),
				"specilly": $("#teacherSpecilly_addTeacher").val(),
				"trainInstitutionID": $("#selectInstitution_addTeacher option:selected").val(),
				"empID": $("#employeeID_addTeacher").attr("name"),
				"outterCode": $("#outterTeacherCode_addTeacher").val(),
				"innerCode": $("#innerTeacherCode_addTeacher").val()
			};

		}

		PostRequest(url, function (data) {
			if (data["result"] == "success") {
				if (addOrEditSelectTeacherDlgCallBack) {
					addOrEditSelectTeacherDlgCallBack();
				}
			} else {
				OpenMsgDlg(data["result"]);
			}
			$("#addOrEditSelectTeacherDlg").dialog("close");

		}, param);

		
	}
	 
</script>
