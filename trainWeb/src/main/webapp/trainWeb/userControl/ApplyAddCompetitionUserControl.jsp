<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
 <script type="text/javascript"   src="/mainFrame/commonResource/table/tableoper.js?v=<spring:message code='jsVersion'/>"  ></script>
<div id="ApplyAddCompetitionTable" title="<spring:message code='ApplyAddCompetitionTable'/>" style="display: none">
    
        <div>
            <fieldset style="width: 100%; margin: 0px; padding: 0px; border-width: 0px !important">
                <legend ><span id="ApplyAddCompetitionTable_title"></span><span class="TableNo"></span>
                <span class="hasBalance"></span></legend>
                <table cellspacing="5px" style="width: 100%;    border-collapse: separate;">
                    <tr>
                        <td style="width: 60px">
                            <span><spring:message code="auto_1517"/>:</span>
                        </td>
                        <td>
                            <input id="ApplyAddCompetition_EmployeeName" type="text" class="TextBoxStyle" readonly="readonly" />
                            <input id="ApplyAddCompetition_EmployeeNameid" type="hidden" class="TextBoxStyle" />
                        </td>
                        <td style="width: 70px">
                            <span><spring:message code="auto_1521"/>:</span>
                        </td>
                        <td>
                            <input id="ApplyAddCompetition_DepName" type="text" class="TextBoxStyle" readonly="readonly" />
                        </td>
                        <td style="width: 60px">
                            <span><spring:message code="auto_1522"/>:</span>
                        </td>
                        <td>
                            <input id="ApplyAddCompetition_InitData" type="text" class="TextBoxStyle" readonly="readonly" />
                        </td>
                    </tr>
                     

                    <tr>
                   <td>
                    	<span><spring:message code="auto_1518"/>:</span>
                   </td>
                    <td>
                            <input id="ApplyAddCompetition_ApplyEmployee" type="text" class="TextBoxStyle" readonly="readonly"   />
                            <input id="ApplyAddCompetition_ApplyEmployeeid" type="text" class="TextBoxStyle" style="display:none"  />
                        </td>
                        
                         <td>
                   				<span><spring:message code="y_0165"/>:</span>
                   		</td>
                        <td>
                            <input id="ApplyAddComp_ApplyCompetition" type="text" class="TextBoxStyle" readonly="readonly"   />
                            <input id="ApplyAddComp_ApplyCompetitionid" type="text" class="TextBoxStyle" style="display:none" />
                        </td>
                        
                   </tr>
                   

                   
                    <tr>
                        <td style="width: 60px">
                            <spring:message code="auto_1600"/>
                        </td>
                        <td colspan="7">
                            <textarea id="ApplyAddCompetition_TextBox_Reason" rows="2" cols="76" class="  tablecell"
                                style="width: 95%"></textarea>
                        </td>
                    </tr>
                    
                    
                </table>
               
                <div style="display: block; height: 10px;">
                </div>
              
            </fieldset>
        </div>
        <div style="padding-top: 5px">
            <fieldset class="hislogarea" id="ApplyAddCompetition_hislogarea" style="width: 100%;
                margin: 0px; padding: 0px; border-width: 0px !important">
             

                       <button  type='button'  id="toggle_ApplyAddCompetition_hislog" class="btn btn-primary btn-sm">  <spring:message code="auto_1601"/> </button> 
                <div style="width:100%; height:100%; display:none" id="assess_ApplyAddCompetition_content">
                    <table class="hislogtable" border="0" cellspacing="0" cellpadding="0" width="100%"></table>
                </div>


            </fieldset>
        </div>
  
</div>


<script type="text/javascript">

 

    var ApplyAddCompetition_tableoper = null;
  
  
    
    function ApplyAddCompetitionInit() {
        initOperArea("ApplyAddCompetition_hislogarea");

 
        $("#toggle_ApplyAddCompetition_hislog").click(function (e) {
             $("#assess_ApplyAddCompetition_content").toggle();
             
            if ($("#toggle_ApplyAddCompetition_hislog").hasClass("ui-icon-triangle-1-s")) {

                $("#toggle_ApplyAddCompetition_hislog").removeClass("ui-icon-triangle-1-s");
                $("#toggle_ApplyAddCompetition_hislog").addClass("ui-icon-triangle-1-n")
            }
            else if ($("#toggle_ApplyAddCompetition_hislog").hasClass("ui-icon-triangle-1-n")) {
                $("#toggle_ApplyAddCompetition_hislog").removeClass("ui-icon-triangle-1-n");
                $("#toggle_ApplyAddCompetition_hislog").addClass("ui-icon-triangle-1-s")
            }
            return false;
        });
        ApplyAddCompetition_tableoper = new ApplyAddCompetitionTableOper("ApplyAddCompetitionTable");
        ApplyAddCompetition_tableoper.TableHisLog.InitHislogTable("ApplyAddCompetition_hislogarea", "ApplyAddCompetitionhislogtable");
        ApplyAddCompetition_tableoper.TableHisLog.resizeHislogTable("ApplyAddCompetition_hislogarea", "ApplyAddCompetitionhislogtable", getClientWidth() - 130);
         

        ApplyAddCompetition_tableoper.init();
      
    };
 
   
    var g_ApplyAddCompetitionInit_IsInit = false;
    function openApplyAddCompetitionDlgInner(option) {

        console.log('option',option);
        if (!g_ApplyAddCompetitionInit_IsInit) {
            g_ApplyAddCompetitionInit_IsInit = true;
            ApplyAddCompetitionInit();
        } 

        option["tabletype"] = "ApplyAddCompetitionTable";
        ApplyAddCompetition_tableoper.open(option);

    }


    function ApplyAddCompetitionTableOper(tableoperdlgid) {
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
    		ApplyAddCompetition_tableoper.canedit = false;

    	}
    	
    	this.getApplyEmployeeCtrlID = function () {
    		return "ApplyAddCompetition_ApplyEmployee";
    	}
    	//申请部门ID

    	this.getApplyDepCtrlID = function () {
    		return "ApplyAddCompetition_ApplyDepName";
    	}



    	this.dataIsVaild = function()
    	{
    		return true;
    	}

    	this.getInitTimeID = function () {
    		return "ApplyAddCompetition_InitData";
    	}

    	 

    	this.otherresize = function () {

    	}


    	this.canCloseDlg = function () {


    		 
    		return false;
    	}
    	this.gethislogparentid = function () {
    		return "ApplyAddCompetition_hislogarea";
    	}
    	this.gethislogtableid = function () {
    		return "ApplyAddCompetitionhislogtable";
    	}

    	this.checkotherdata = function () { 
    	}
  
    	 




    	this.getTabledata = function () { 


    		var data = {

                "ApplyCompetitionEmployee":$("#ApplyAddCompetition_ApplyEmployee").val( ),
                "ApplyCompetitionEmployeeid":$("#ApplyAddCompetition_ApplyEmployeeid").val( ),
                "ApplyCompetition":$("#ApplyAddComp_ApplyCompetition").val( ),
                "ApplyCompetitionid":$("#ApplyAddComp_ApplyCompetitionid").val( ),            		
    			"remark": $("#ApplyAddCompetition_TextBox_Reason").val()     			 
    		};



    		return data;
    	}

    	this.getEmployeeID = function () {

    		return "ApplyAddCompetition_EmployeeName";
    	}

    	this.getDepNameID = function () {

    		return "ApplyAddCompetition_DepName";
    	}


    	this.clearTable = function () {




        this.InitTableInner(this.initdata);

    	 

    		this.clearoperbutton();
    	}



    	this.resizeDlg = function () {
    		$("#" + this.ID).dialog("option", "width", getClientWidth() - 100); 

    		$('#ApplyAddCompetition_productlisttable').setGridWidth(getClientWidth() - 140);

    		ApplyAddCompetition_tableoper.TableHisLog.resizeHislogTable("ApplyAddCompetitionhislogarea", "ApplyAddCompetitionhislogtable", getClientWidth() - 140);
    		 

    	}
    	this.getVaildGroupName = function () {
    		return "ApplyAddCompetition_needcheck";
    	}
    	//设置表单数据

    	this.getCreateEmployeeID = function () {

    		return "ApplyAddCompetition_EmployeeName";
    	}

    	this.getCreateEmployeeDepID = function () {
    		return "ApplyAddCompetition_DepName";
    	}
    	this.getEmployeeHiddenID = function () {

    		return "ApplyAddCompetition_EmployeeNameid";
    	}

        this.InitTableInner=function(data){ 
            console.log('InitTableInner',data);                
            $("#ApplyAddCompetition_ApplyEmployee").val(data["ApplyCompetitionEmployee"]);
            $("#ApplyAddCompetition_ApplyEmployeeid").val(data["ApplyCompetitionEmployeeid"]);
            $("#ApplyAddComp_ApplyCompetition").val(data["ApplyCompetition"]);
            $("#ApplyAddComp_ApplyCompetitionid").val(data["ApplyCompetitionid"]);
            $("#ApplyAddCompetition_TextBox_Reason").val(data["remark"]); 
                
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
