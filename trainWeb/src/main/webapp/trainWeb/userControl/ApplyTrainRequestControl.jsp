<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
 <script type="text/javascript"   src="/mainFrame/commonResource/table/tableoper.js?v=<spring:message code='jsVersion'/>"  ></script>
<div id="ApplyTrainRequestTable" title="<spring:message code='ApplyTrainRequestTable'/>" style="display: none">
    
        <div>
            <fieldset style="width: 100%; margin: 0px; padding: 0px; border-width: 0px !important">
                <legend >
					<span id="ApplyTrainRequestTable_title"></span>
					<span class="TableNo"></span>
                	<span class="hasBalance"></span>
				</legend>
                <table cellspacing="5px" style="width: 100%;    border-collapse: separate;">
                    <tr>
                        <td style="width: 60px">
                            <span><spring:message code="auto_1517"/>:</span>
                        </td>
                        <td>
                            <input id="ApplyTrainRequest_EmployeeName" type="text" class="TextBoxStyle" readonly="readonly" />
                            <input id="ApplyTrainRequest_EmployeeNameid" type="hidden" class="TextBoxStyle" />
                        </td>
                        <td style="width: 70px">
                            <span><spring:message code="auto_1521"/>:</span>
                        </td>
                        <td>
                            <input id="ApplyTrainRequest_DepName" type="text" class="TextBoxStyle" readonly="readonly" />
                        </td>
                        <td style="width: 60px">
                            <span><spring:message code="auto_1522"/>:</span>
                        </td>
                        <td>
                            <input id="ApplyTrainRequest_InitData" type="text" class="TextBoxStyle" readonly="readonly" />
                        </td>
                    </tr>
                    <tr>
                 	<td>
                    	<span><spring:message code="auto_1518"/>:</span>
                   </td>
                    	<td>
                            <input id="ApplyTrainRequest_ApplyRequestEmployee" type="text" class="TextBoxStyle" readonly="readonly"   />
                            <input id="ApplyTrainRequest_ApplyRequestEmployeeid" type="text" class="TextBoxStyle" style="display:none"  />
                        </td>
                        
                         <td style="width: 75px">
							<span>
								<spring:message code='x_0673'/><span class="red1">*</span>:
							</span>
                   		</td>
                    	<td>
                            <input id="ApplyTrainRequest_ApplyRequest" type="text" class="TextBoxStyle" readonly="readonly"   />
                            <input id="ApplyTrainRequest_ApplyRequestid" type="text" class="TextBoxStyle" style="display:none" />
                        </td>
                        
                   </tr>
                    <tr>
                        <td style="width: 60px">
							 <spring:message code='x_0274'/>
                        </td>
                        <td colspan="7">
                            <textarea id="ApplyTrainRequest_TextBox_Reason" rows="2" cols="76" style="width: 100%">
							</textarea>
                        </td>
                    </tr>
                </table>
                <div style="display: block; height: 10px;">
                </div>
            </fieldset>
        </div>
        <div style="padding-top: 5px">
            <fieldset class="hislogarea" id="ApplyTrainRequest_hislogarea" style="width: 100%;
                margin: 0px; padding: 0px; border-width: 0px !important">
                       <button  type='button'  id="toggle_ApplyTrainRequest__hislog" class="btn btn-primary btn-sm">  <spring:message code="auto_1601"/> </button> 
                <div style="width:100%; height:100%; display:none" id="assess_ApplyTrainRequest_content">
                    <table class="hislogtable" border="0" cellspacing="0" cellpadding="0" width="100%"></table>
                </div>
            </fieldset>
        </div>
  
</div>


<script type="text/javascript">

    var ApplyTrainRequest_tableoper = null;
  
    function ApplyTrainRequestInit() {
        initOperArea("ApplyTrainRequest_hislogarea");

 
        $("#toggle_ApplyTrainRequest__hislog").click(function (e) {
             $("#assess_ApplyTrainRequest_content").toggle();
             
            if ($("#toggle_ApplyTrainRequest__hislog").hasClass("ui-icon-triangle-1-s")) {

                $("#toggle_ApplyTrainRequest__hislog").removeClass("ui-icon-triangle-1-s");
                $("#toggle_ApplyTrainRequest__hislog").addClass("ui-icon-triangle-1-n")
            }
            else if ($("#toggle_ApplyTrainRequest__hislog").hasClass("ui-icon-triangle-1-n")) {
                $("#toggle_ApplyTrainRequest__hislog").removeClass("ui-icon-triangle-1-n");
                $("#toggle_ApplyTrainRequest__hislog").addClass("ui-icon-triangle-1-s")
            }
            return false;
        });
        ApplyTrainRequest_tableoper = new ApplyTrainRequestTableOper("ApplyTrainRequestTable");
        ApplyTrainRequest_tableoper.TableHisLog.InitHislogTable("ApplyTrainRequest_hislogarea", "ApplyTrainRequesthislogtable");
        ApplyTrainRequest_tableoper.TableHisLog.resizeHislogTable("ApplyTrainRequest_hislogarea", "ApplyTrainRequesthislogtable", getClientWidth() - 130);
        ApplyTrainRequest_tableoper.init();
      
    };
    var g_ApplyTrainRequestInit_IsInit = false;
    function openApplyTrainRequestDlgInner(option) {

		$(".error").remove();
        if (!g_ApplyTrainRequestInit_IsInit) {
            g_ApplyTrainRequestInit_IsInit = true;
            ApplyTrainRequestInit();
        } 
        option["tabletype"] = "ApplyTrainRequestTable";
        ApplyTrainRequest_tableoper.open(option);
    }

    function ApplyTrainRequestTableOper(tableoperdlgid) {
    	this.baseTaleconstruct = SimpleTableOper;
    	this.baseTaleconstruct(tableoperdlgid);
    	delete this.baseTaleconstruct;
    	this.preViewCallback = null;
    	var tableoper = this;
    	var that = this;
    	this.fieldvaludchange = function (id) {
 
    	}
    	this.initctrlstateinner = function (data) {
    		var that = this;
    		ApplyTrainRequest_tableoper.canedit = false;

    	}
    	this.getApplyEmployeeCtrlID = function () {
    		return "ApplyTrainRequest_ApplyEmployeeName";
    	}
    	//申请部门ID
    	this.getApplyDepCtrlID = function () {
    		return "ApplyTrainRequest_ApplyDepName";
    	}
    	this.dataIsVaild = function()
    	{
    		return true;
    	}
    	this.getInitTimeID = function () {
    		return "ApplyTrainRequest_InitData";
    	}
    	this.otherresize = function () {

    	}
    	this.canCloseDlg = function () {
    		return false;
    	}
    	this.gethislogparentid = function () {
    		return "ApplyTrainRequest_hislogarea";
    	}
    	this.gethislogtableid = function () {
    		return "ApplyTrainRequesthislogtable";
    	}
    	this.checkotherdata = function () { 
    	}
    	this.getTabledata = function () { 
    		var data = {

    				"ApplyRequestEmployee":$("#ApplyTrainRequest_ApplyRequestEmployee").val( ),
            		"ApplyRequestEmployeeid":$("#ApplyTrainRequest_ApplyRequestEmployeeid").val( ),
            		"ApplyRequest":$("#ApplyTrainRequest_ApplyRequest").val( ),
            		"ApplyRequestid":$("#ApplyTrainRequest_ApplyRequestid").val( ),
    				"remark": $("#ApplyTrainRequest_TextBox_Reason").val() 
    		};
    		return data;
    	}
    	this.getEmployeeID = function () {
    		return "ApplyTrainRequest_EmployeeName";
    	}
    	this.getDepNameID = function () {
    		return "ApplyTrainRequest_DepName";
    	}
    	this.clearTable = function () {
        this.InitTableInner(this.initdata);
    		this.clearoperbutton();
    	}
    	this.resizeDlg = function () {
    		$("#" + this.ID).dialog("option", "width", getClientWidth() - 100); 

    		$('#ApplyTrainRequest_productlisttable').setGridWidth(getClientWidth() - 140);

    		ApplyTrainRequest_tableoper.TableHisLog.resizeHislogTable("ApplyTrainRequesthislogarea", "ApplyTrainRequesthislogtable", getClientWidth() - 140);
    		
    	}
    	this.getVaildGroupName = function () {
    		return "ApplyTrainRequest_needcheck";
    	}
    	//设置表单数据
    	this.getCreateEmployeeID = function () {
    		return "ApplyTrainRequest_EmployeeName";
    	}
    	this.getCreateEmployeeDepID = function () {
    		return "ApplyTrainRequest_DepName";
    	}
    	this.getEmployeeHiddenID = function () {
    		return "ApplyTrainRequest_EmployeeNameid";
    	}
		this.InitTableInner=function(data){ 
			$("#ApplyTrainRequest_ApplyRequestEmployee").val(data.ApplyRequestEmployee);
			$("#ApplyTrainRequest_ApplyRequestEmployeeid").val(data.ApplyRequestEmployeeid);
			$("#ApplyTrainRequest_ApplyRequest").val(data.ApplyRequest);
			$("#ApplyTrainRequest_ApplyRequestid").val(data.ApplyRequestid);
			$("#ApplyTrainRequest_TextBox_Reason").val(data.remark); 
		}
        this.InitMenuState = function (data) { 
    	};
        this.getMenuItem = function () { 
    	}
        this.MenuSelectCallback = function (selectmenuid) { 
        }
    	this.InitTable = function (data) {

    		$("#" + this.getCreateEmployeeID()).val(data["creater"]);
    		$("#" + this.getCreateEmployeeDepID()).val(data["createdep"]);
    		$("#" + this.getInitTimeID()).val(data["inittimie"]);
    		this.InitTableInner(data);
    	}
    }
</script>
<style type="text/css">
	.form-div {
		margin: 15px 0;
		width: max-content;
	}
	
	.sec-td {
		min-width: 211px;
	}
	
	.red1 {
		color: #F00;
		font-size: 15px;
		font-family: tahoma, arial, "Hiragino Sans GB", "Hiragino Sans GB W3",
			"Microsoft Yahei";
		margin-left: 2px;
	}
	</style>
