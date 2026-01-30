<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<style>
	html, body, form, .tabbable{
		height: 100%;
		width: 100%;
		overflow: hidden;
	}
	.tabbableWrap{
		padding: 10px;
		height: 100%;
		width: 100%;
	}
	.tabbable{
	    flex-direction: column;
	}
	.tabbable .tab-content{
		flex: 1;
	    overflow: auto;
	}
	.question_open{
		padding-left:10px;
	}
</style>
</head>
<body>
	<form>
		<%@ include file="../commonResource/jsp/head.jsp"%>
		<div class="tabbableWrap">
			<div class="tabbable diF" >
				<ul class="nav nav-tabs" id="myTab">
					<li class="active" rootid="2">
						<a data-toggle="tab" href="#Course"> 
							<spring:message code="4000_30"/>
						</a>
					</li>
	
					<li  rootid="1">
						<a data-toggle="tab" href="#Class" >
							<spring:message code="3000_78"/> 
							 
						</a>
					</li>
	
					<li class="dropdown"  rootid="3">
						 <a data-toggle="tab" href="#Exam">
							<spring:message code="examinationtask"/> 
						</a>
					</li>
					<li class="dropdown" rootid="4">
						 <a data-toggle="tab" href="#Question">
							<spring:message code="4000_00"/> 
						</a>
					</li>
					<li class="dropdown" rootid="competitionTree">
						<a data-toggle="tab" href="#competition">
						   <spring:message code="x_0158"/> 
					   </a>
				   </li>
					 
						<li class="dropdown"  rootid="800">
						 <a data-toggle="tab" href="#ExamQuestionType">
							<spring:message code="auto_2764"/> 
						</a>
					</li>
						<li class="dropdown"  rootid="801">
						 <a data-toggle="tab" href="#QuestionnaireType">
							<spring:message code="auto_2765"/> 
						</a>
					</li>
					</li>
						<li class="dropdown"  rootid="802">
						 <a data-toggle="tab" href="#PaperType">
							<spring:message code="auto_2094"/> 
						</a>
					</li>
					<li class="dropdown"  rootid="trainPlanClassificationRoot">
						<a data-toggle="tab" href="#trainPlanClassification">
						   <spring:message code="z_0109"/> 
					   </a>
				   </li>
				   <li class="dropdown"  rootid="803">
						<a data-toggle="tab" href="#inductionType">
							<spring:message code="trainsystemtask"/> 
						</a>
					</li>
					<li class="dropdown"  rootid="sgCommonTree">
						<a data-toggle="tab" href="#studyProject">
							<spring:message code="z_0572"/> 
						</a>
                    </li>
                    <li class="dropdown"  rootid="personalSuggestionTree">
						<a data-toggle="tab" href="#personalSuggestion">
							<spring:message code="_Train_reuqest_submit"/> 
						</a>
					</li>
					<li class="dropdown"  rootid="creditGoodsTree">
						<a data-toggle="tab" href="#creditGoods">
							<spring:message code="x_0113"/> 
						</a>
					</li>
					<!-- <li class="dropdown"  rootid="levelBankTree">
						<a data-toggle="tab" href="#levelBank">
							<spring:message code="y_0019"/> 
						</a>
					</li> -->
					<!-- <li class="dropdown"  rootid="techTalentPlanCommonTree">
						<a data-toggle="tab" href="#techTalentPlan">
							<spring:message code="y_0020"/> 
						</a>
					</li> -->
					 
				</ul>
	
				<div class="tab-content">
					<div id="Course" class="tab-pane fade in active">
						 <div id="CourseTree" class="Tree">
						 </div>
					</div>
	
					<div id="Class" class="tab-pane fade">
						  <div id="ClassTree" class="Tree">
						 </div>
					</div>
	
					<div id="Exam" class="tab-pane fade"> <div id="ExamTree">
						 </div>
					 		</div>

					<div id="Question" class="tab-pane fade">
						<div id="QuestionTree" class="Tree"></div>
					</div>
					<div id="competition" class="tab-pane fade">
						<div id="competitionTree" class="Tree"></div>
					</div>

					<div id="ExamQuestion" class="tab-pane fade">
						<div id="ExamQuestionTree" class="Tree"></div>
					</div>
					<div id="CourseFile" class="tab-pane fade">
						<div id="CourseFileTree" class="Tree"></div>
					</div>


					<div id="ExamQuestionType" class="tab-pane fade">
						<div id="ExamQuestionTypeTree" class="Tree"></div>
					</div>
					<div id="QuestionnaireType" class="tab-pane fade">
						<div id="QuestionnaireTypeTree" class="Tree"></div>
					</div>
					<div id="PaperType" class="tab-pane fade">
						<div id="PaperTypeTree" class="Tree"></div>
					</div>

					<div id="trainPlanClassification" class="tab-pane fade">
						<div id="trainPlanClassificationTree" class="Tree"></div>
					</div>
					<div id="inductionType" class="tab-pane fade">
						<div id="inductionTree" class="Tree"></div>
					</div>
					<div id="studyProject" class="tab-pane fade">
						<div id="studyProjectTree" class="Tree"></div>
					</div>

					<div id="levelBank" class="tab-pane fade">
						<div id="levelBankTreeDom" class="Tree"></div>
                    </div>
                    <div id="personalSuggestion" class="tab-pane fade">
                        <div id="personalSuggestionTree" class="Tree"></div>
					</div>
					<div id="creditGoods" class="tab-pane fade">
                        <div id="creditGoodsTree" class="Tree"></div>
                    </div>
					<!-- <div id="techTalentPlan" class="tab-pane fade">
						<div id="techTalentPlanDom" class="Tree"></div>
					</div> -->
					
				</div>
			</div> 
		</div>
		
	</form>
	
	<div id="commModify" style="display: none">
        <table>
            <tr>
               <td class="question_type"><span><spring:message code="auto_638"/>: </span> </td>
			   <td class="form-group TextBoxStyle question_type">
					<input type="text"  id="typeCode" name="typeCode" placeholder="<spring:message code='auto_1546'/>" class=" TextBoxStyle" /></td>
			   <td>
                    <span><spring:message code="0000_root"/>: </span><span class="required_prompt">*</span>
               </td>
               <td>
                    <input type="text" id="Name" name="Name" class="TextBoxStyle required"/>
               </td>
               <td class="question_open">
                    	是否上传
               </td>
               <td class="question_open">
                    <input type="checkBox" id="isOpen" name="isOpen" class="TextBoxStyle"/>
               </td>
            </tr>
        </table>
       
    </div>
    
</body>

<script  type="text/javascript" language="javascript">

function getCurRootId(){
	
	return $("li.active").attr("rootid");
}
var curTreeArr = [$("#ClassTree"), $("#CourseTree"),$("#ExamTree"), $("#QuestionTree")
	 , $("#ExamQuestionTypeTree"), $("#QuestionnaireTypeTree") ]

function getCurTree(){
	if(getCurRootId() == "1") {
		return $("#ClassTree");
	}
	
	if(getCurRootId() == "2") {
		return $("#CourseTree");
	}
	if(getCurRootId() == "3"){
		return $("#ExamTree");
	}
	if(getCurRootId() == "4") {
		return $("#QuestionTree");
	}
	if(getCurRootId() == "800") {
		return $("#ExamQuestionTypeTree");
	}
	if(getCurRootId() == "competitionTree"){
		return $("#competitionTree");
	}
	if(getCurRootId() == "801") {
		return $("#QuestionnaireTypeTree");
	}
	if(getCurRootId() == "802") {
		return $("#PaperTypeTree");
	}
	if(getCurRootId() == "trainPlanClassificationRoot") {
		return $("#trainPlanClassificationTree");
	}
	if(getCurRootId() == "803") {
		return $("#inductionTree");
	}
	if(getCurRootId() == "sgCommonTree") {
		return $("#studyProjectTree");
    }
    if(getCurRootId() == "personalSuggestionTree") {
		return $("#personalSuggestionTree");
	}
	if(getCurRootId() == "creditGoodsTree") {
		return $("#creditGoodsTree");
	}
	// if(getCurRootId() == "levelBankTree") {
	// 	return $("#levelBankTreeDom");
	// }
	// if(getCurRootId() == "techTalentPlanCommonTree") {
	// 	return $("#techTalentPlanDom");
	// }
	
	
}

function ModifyNodeCallback(data) {
    if (data["result"] == "success") {
        reflashtree();
  	 	$("#commModify").dialog("close");
    }
    else {
        OpenMsgDlg(  data["param"])
    }
}

function AddNodeCallback(data) {
    if (data["result"] == "success") {
        reflashtree();
        $("#Name").val("");
        $("#typeCode").val("");
        $("#commModify_default").val("0");
    	$("#commModify").dialog("close");
    }else {
        OpenMsgDlg(  data["param"])
    }
}

function DeleteNodeCallback(data, param) {
    if (data["result"] == "success") {
        var selectedNode = param;
        var jsondata = getCurTree().jstree("delete_node", selectedNode);
    }else {
        OpenMsgDlg( data["param"])
    }
}
var title_add ='<spring:message code="0000_title_add" />';
var title_edit = '<spring:message code="0000_title_edit" />';
var title_del = '<spring:message code="0000_title_del" />';

function AddNode() {
	
	questionType();
	
    $("#Name").val("");
    $("#typeCode").val(""); 
    $("#isOpen").prop("checked",false); 
    $("#commModify_default").val("0");
    $("#commModify").dialog("option", { title: title_add });
    $("#commModify").dialog("open");
}

function OnModify() {
	questionType();
    var SelectedNode =getCurTree().jstree("get_selected");
    var text =getCurTree().jstree("get_text", SelectedNode);
    $("#typeCode").val("");
    $("#Name").val("");
    if (text.indexOf(":") >= 0) {
        $("#typeCode").val(text.substring(0, text.indexOf(":")));
        $("#Name").val(text.substring( text.indexOf(":")+1));
    }else {
        if (text.indexOf("(") >= 0) {
                $("#Name").val(text.substring(0, text.indexOf("(")));
                $("#commModify_default").val("1");
        }else {
                $("#Name").val(text);
                $("#commModify_default").val("0");
        }
    }
    $("#isOpen").prop("checked",SelectedNode.attr("shareInfo")==="true");
    $("#commModify").dialog("option", { title: title_edit });
    $("#commModify").dialog("open");
}


function DelNode() {
    var selectedNode = (getCurTree().jstree("get_selected"));
    OpenConfirmDlg( ""+getLanguage("auto_1538")+"?", function (param) {
        PostRequest("/mainFrame/trainWeb/delCommtree",
             function (data) {
                 DeleteNodeCallback(data, param);
             }, { "id": $(param).data("id"),   "rootid": getCurRootId()}
        );
    }, selectedNode);
}
function reflashtree() {
	getCurTree().jstree("refresh", -1);
}


function resizectrl() {
    $("#fd").css("height", getClientHeight() - 30);
}

function needCode(){
	let codeList = ["800","801","2","803","competitionTree","sgCommonTree","personalSuggestionTree","creditGoodsTree"]
	if(codeList.indexOf(getCurRootId()) >= 0)
	{
		return true;
	}else{
		return false;
	}
} 

function questionType(){
	if(needCode())//计分题目类别或调查题目类别
	{
		 $("#commModify .question_type").show();
	}else{
		 $("#commModify .question_type").hide();
	}
	if(getCurRootId() == "2"){
		$("#commModify .question_open").show();
	}else{
		$("#commModify .question_open").hide();
	}
} 


$(function () {
    $("#commModify").dialog({ closeText: '<spring:message code="0000_close" />',
        autoOpen: false,
        width: 700,
        modal: true,
        appendTo: "form",
    	buttons : [
			{
				text : '<spring:message code="0000_ok" />',
				"class" : "btn btn-primary btn-minier",
				click : function() {
					
					if ($("#Name").valid()) {
	                    var Title = $("#commModify").dialog("option", "title");
	                    
	                    if (Title == title_add) {
	                        var selectedNode = (getCurTree().jstree("get_selected"));

	                        PostRequest("/mainFrame/trainWeb/addCommtree", AddNodeCallback, {   "rootid": getCurRootId(), "parentid": $(selectedNode).data("id"),   "Name": $("#Name").val().trim() ,"Code": $("#typeCode").val().trim(),"isOpen":document.getElementById("isOpen").checked});
	                    }
	                    else {
	                        var selectedNode = (getCurTree().jstree("get_selected"));
	                        
	                        PostRequest("/mainFrame/trainWeb/editCommtree", ModifyNodeCallback, { "rootid": getCurRootId(), "id": $(selectedNode).data("id"),   "Name": $("#Name").val().trim(),"Code": $("#typeCode").val().trim(),"isOpen":document.getElementById("isOpen").checked});

	                    }

	                }
					
			
					
				}
			},
				
				{
					text : '<spring:message code="0000_cancle" />',
					"class" : "btn btn-default btn-minier",
					click : function() {
						$(this).dialog("close");
					}
				}
		],
         
        close: function () {

        }
    });


    var menuitems = {};

    if (hasRight("2001_OTSmgr_67") ) {
    menuitems["create"] = {
        "separator_before": false,
        "separator_after": true,
        "label": ""+getLanguage("auto_1552")+"",
        "icon": "images/jstreeicon/page_white_add.png",
        "action": function (obj) { AddNode(); }

    };
    } else {
		menuitems["create"] = null;
	}
    



    if (hasRight("2001_OTSmgr_68")  ) {
    menuitems["rename"] = {
        "separator_before": false,
        "separator_after": true,
        "label": ""+getLanguage("3000_45")+"",
        "icon": "images/jstreeicon/page_white_edit.png",
        "action": function (obj) { OnModify(); }

    };
    } else {
		menuitems["rename"] = null;
	}





    if (hasRight("2001_OTSmgr_69")  ) {
    menuitems["remove"] = {
        "separator_before": false,
        "separator_after": true,
        "label": ""+getLanguage("0000_title_del")+"",
        "icon": "images/jstreeicon/cut.png",
        "action": function (obj) { DelNode(); }

    };
    } else {
		menuitems["remove"] = null;
	}
    menuitems["ccp"] = null;
    menuitems["reflashtree"] = {
        "separator_before": false,
        "separator_after": true,
        "label": ""+getLanguage("3000_47")+"",
        "icon": "images/jstreeicon/door.png",
        "action": function (obj) { reflashtree(); }

    };

    buildTree($("#ClassTree"), "1",menuitems);
    buildTree($("#CourseTree"), "2",menuitems);
      
    buildTree($("#ExamTree"), "3",menuitems);
    buildTree($("#QuestionTree"), "4",menuitems);
    buildTree($("#ExamQuestionTree"), "5",menuitems);
    buildTree($("#CourseFileTree"), "6",menuitems);
 
    buildTree($("#ExamQuestionTypeTree"), "800",menuitems);
    buildTree($("#QuestionnaireTypeTree"), "801",menuitems);
    
    buildTree($("#PaperTypeTree"), "802",menuitems);
	
	buildTree($("#trainPlanClassificationTree"), "trainPlanClassificationRoot",menuitems);

	buildTree($("#inductionTree"), "803",menuitems);
    buildTree($("#studyProjectTree"), "sgCommonTree",menuitems);
    buildTree($("#personalSuggestionTree"), "personalSuggestionTree", menuitems);
    buildTree($("#creditGoodsTree"), "creditGoodsTree", menuitems);
    buildTree($("#competitionTree"), "competitionTree", menuitems);
	// buildTree($("#levelBankTreeDom"), "levelBankTree",menuitems);
	// buildTree($("#techTalentPlanDom"), "techTalentPlanCommonTree",menuitems);
	
});
$('a[data-toggle="tab"]').on("shown.bs.tab",function(e) {
	var target = $(this).attr("href");
	window.parent.g_RouteVue.addExtendInfo(window.location.href, {tab: target});
});
if(window.parent.g_RouteVue.extendInfo && window.parent.g_RouteVue.extendInfo[window.location.href]){
	var extendInfo = window.parent.g_RouteVue.extendInfo[window.location.href];
	if(extendInfo.tab){
		$('a[data-toggle="tab"][href='+extendInfo.tab+']').tab("show");
	}
}
function buildTree($tree, rooid,menuitems){
	$tree.jstree({
		        "json_data":
            {

                "ajax": {
                	"type" : "post",
                    "url": "/mainFrame/trainWeb/queryTypeTree",
                    "dataType": "json",
                    "data": {   "rootid": rooid,"token":sGet("token")}
                }
            },
		        "contextmenu":
            {
                select_node: true,
                items: menuitems
            },
		        "themes":
            {
                "theme": "apple"
            },
		        "plugins": ["themes", "json_data", "ui", "contextmenu"]
		    }).bind("select_node.jstree", function () {

		    }).bind("load_node.jstree", function (e, data) { data.inst.open_all(-1); });
	}
</script>
</html>
