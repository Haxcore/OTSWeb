<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
 <script type="text/javascript"   src="/mainFrame/commonResource/table/tableoper.js?v=<spring:message code='jsVersion'/>"  ></script>
<div id="ApplyAddTalentTrainTable" title="<spring:message code='ApplyAddTalentTrainTable'/>" style="display: none">
    
        <div>
            <fieldset style="width: 100%; margin: 0px; padding: 0px; border-width: 0px !important">
                <legend ><span id="ApplyAddSkillTable_title"></span><span class="TableNo"></span>
                <span class="hasBalance"></span></legend>
                <table cellspacing="5px" style="width: 100%;    border-collapse: separate;">
                    <tr>
                        <td style="width: 60px">
                            <span><spring:message code="auto_1517"/>:</span>
                        </td>
                        <td>
                            <input id="ApplyAddSkill_EmployeeName" type="text" class="TextBoxStyle" readonly="readonly" />
                            <input id="ApplyAddSkill_EmployeeNameid" type="hidden" class="TextBoxStyle" />
                        </td>
                        <td style="width: 105px">
                            <span><spring:message code="auto_1521"/>:</span>
                        </td>
                        <td>
                            <input id="ApplyAddSkill_DepName" type="text" class="TextBoxStyle" readonly="readonly" />
                        </td>
                        <td style="width: 60px">
                            <span><spring:message code="auto_1522"/>:</span>
                        </td>
                        <td>
                            <input id="ApplyAddSkill_InitData" type="text" class="TextBoxStyle" readonly="readonly" />
                        </td>
                    </tr>
                     

                    <tr>
                   <td>
                    	<span><spring:message code="auto_1518"/>:</span>
                   </td>
                    <td>
                            <input id="ApplyAddSkill_ApplySgroupEmployee" type="text" class="TextBoxStyle" readonly="readonly"   />
                            <input id="ApplyAddSkill_ApplySgroupEmployeeid" type="text" class="TextBoxStyle" style="display:none"  />
                        </td>
                        
                         <td>
                   				<span><spring:message code='x_0671'/>:</span>
                   		</td>
                    <td>
                            <input id="ApplyAddSkill_ApplySgroup" type="text" class="TextBoxStyle" readonly="readonly"   />
                            <input id="ApplyAddSkill_ApplySgroupid" type="text" class="TextBoxStyle" style="display:none" />
                        </td>
                        
                   </tr>
                   

                   
                    <tr>
                        <td style="width: 60px">
                            <spring:message code="auto_1600"/>
                        </td>
                        <td colspan="7">
                            <textarea id="ApplyAddSkill_TextBox_Reason" rows="2" cols="76" class="  tablecell"
                                style="width: 95%"></textarea>
                        </td>
                    </tr>
                    
                    
                </table>
               
                <div style="display: block; height: 10px;">
                </div>
              
            </fieldset>
        </div>
        <div style="padding-top: 5px">
            <fieldset class="hislogarea" id="ApplyAddSkill_hislogarea" style="width: 100%;
                margin: 0px; padding: 0px; border-width: 0px !important">
             

                       <button  type='button'  id="toggle_ApplyAddSkill__hislog" class="btn btn-primary btn-sm">  <spring:message code="auto_1601"/> </button> 
                <div style="width:100%; height:100%; display:none" id="assess_ApplyAddSkill_content">
                    <table class="hislogtable" border="0" cellspacing="0" cellpadding="0" width="100%"></table>
                </div>


            </fieldset>
        </div>
  
</div>


<script type="text/javascript">

 

    var ApplyAddSkill_tableoper = null;
  
  
    
    function ApplyAddSkillInit() {
        initOperArea("ApplyAddSkill_hislogarea");

 
        $("#toggle_ApplyAddSkill__hislog").click(function (e) {
             $("#assess_ApplyAddSkill_content").toggle();
             
            if ($("#toggle_ApplyAddSkill__hislog").hasClass("ui-icon-triangle-1-s")) {

                $("#toggle_ApplyAddSkill__hislog").removeClass("ui-icon-triangle-1-s");
                $("#toggle_ApplyAddSkill__hislog").addClass("ui-icon-triangle-1-n")
            }
            else if ($("#toggle_ApplyAddSkill__hislog").hasClass("ui-icon-triangle-1-n")) {
                $("#toggle_ApplyAddSkill__hislog").removeClass("ui-icon-triangle-1-n");
                $("#toggle_ApplyAddSkill__hislog").addClass("ui-icon-triangle-1-s")
            }
            return false;
        });
        ApplyAddSkill_tableoper = new ApplyAddSkillTableOper("ApplyAddTalentTrainTable");
        ApplyAddSkill_tableoper.TableHisLog.InitHislogTable("ApplyAddSkill_hislogarea", "ApplyAddSkillhislogtable");
        ApplyAddSkill_tableoper.TableHisLog.resizeHislogTable("ApplyAddSkill_hislogarea", "ApplyAddSkillhislogtable", getClientWidth() - 130);
         

        ApplyAddSkill_tableoper.init();
      
    };
 
   
    var g_ApplyAddSkillInit_IsInit = false;
    function openApplyAddSkillTalentDlgInner(option) {

        if (!g_ApplyAddSkillInit_IsInit) {
            g_ApplyAddSkillInit_IsInit = true;
            ApplyAddSkillInit();
        } 

        option["tabletype"] = "ApplyAddTalentTrainTable";
        ApplyAddSkill_tableoper.open(option);

    }


    function ApplyAddSkillTableOper(tableoperdlgid) {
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
    		ApplyAddSkill_tableoper.canedit = false;

    	}
    	
    	this.getApplyEmployeeCtrlID = function () {
    		return "ApplyAddSkill_ApplyEmployeeName";
    	}
    	//申请部门ID

    	this.getApplyDepCtrlID = function () {
    		return "ApplyAddSkill_ApplyDepName";
    	}



    	this.dataIsVaild = function()
    	{
    		return true;
    	}

    	this.getInitTimeID = function () {
    		return "ApplyAddSkill_InitData";
    	}

    	 

    	this.otherresize = function () {

    	}


    	this.canCloseDlg = function () {


    		 
    		return false;
    	}
    	this.gethislogparentid = function () {
    		return "ApplyAddSkill_hislogarea";
    	}
    	this.gethislogtableid = function () {
    		return "ApplyAddSkillhislogtable";
    	}

    	this.checkotherdata = function () { 
    	}
  
    	 




    	this.getTabledata = function () { 


    		var data = {

                "ApplyTalentTrainEmployee":$("#ApplyAddSkill_ApplySgroupEmployee").val( ),
                "ApplyTalentTrainEmployeeid":$("#ApplyAddSkill_ApplySgroupEmployeeid").val( ),
                "ApplyTalentTrain":$("#ApplyAddSkill_ApplySgroup").val( ),
                "ApplyTalentTrainid":$("#ApplyAddSkill_ApplySgroupid").val( ),            		
    			"remark": $("#ApplyAddSkill_TextBox_Reason").val()     			 
    		};



    		return data;
    	}

    	this.getEmployeeID = function () {

    		return "ApplyAddSkill_EmployeeName";
    	}

    	this.getDepNameID = function () {

    		return "ApplyAddSkill_DepName";
    	}


    	this.clearTable = function () {




        this.InitTableInner(this.initdata);

    	 

    		this.clearoperbutton();
    	}



    	this.resizeDlg = function () {
    		$("#" + this.ID).dialog("option", "width", getClientWidth() - 100); 

    		$('#ApplyAddSkill_productlisttable').setGridWidth(getClientWidth() - 140);

    		ApplyAddSkill_tableoper.TableHisLog.resizeHislogTable("ApplyAddSkillhislogarea", "ApplyAddSkillhislogtable", getClientWidth() - 140);
    		 

    	}
    	this.getVaildGroupName = function () {
    		return "ApplyAddSkill_needcheck";
    	}
    	//设置表单数据

    	this.getCreateEmployeeID = function () {

    		return "ApplyAddSkill_EmployeeName";
    	}

    	this.getCreateEmployeeDepID = function () {
    		return "ApplyAddSkill_DepName";
    	}
    	this.getEmployeeHiddenID = function () {

    		return "ApplyAddSkill_EmployeeNameid";
    	}

        this.InitTableInner=function(data){ 
            
            $("#ApplyAddSkill_ApplySgroupEmployee").val(data["ApplyTalentTrainEmployee"]);
            $("#ApplyAddSkill_ApplySgroupEmployeeid").val(data["ApplyTalentTrainEmployeeid"]);
            $("#ApplyAddSkill_ApplySgroup").val(data["ApplyTalentTrain"]);
            $("#ApplyAddSkill_ApplySgroupid").val(data["ApplyTalentTrainid"]);
            $("#ApplyAddSkill_TextBox_Reason").val(data["remark"]); 
                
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
