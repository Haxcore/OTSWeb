<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
 <script type="text/javascript"   src="/mainFrame/commonResource/table/tableoper.js?v=<spring:message code='jsVersion'/>"  ></script>
<div id="ApplyAddSGroupTable" title="<spring:message code='ApplyAddSGroupTable'/>" style="display: none">
    
        <div>
            <fieldset style="width: 100%; margin: 0px; padding: 0px; border-width: 0px !important">
                <legend ><span id="ApplyAddSgroupTable_title"></span><span class="TableNo"></span>
                <span class="hasBalance"></span></legend>
                <table cellspacing="5px" style="width: 100%;    border-collapse: separate;">
                    <tr>
                        <td style="width: 60px">
                            <span><spring:message code="auto_1517"/>:</span>
                        </td>
                        <td>
                            <input id="ApplyAddSgroup_EmployeeName" type="text" class="TextBoxStyle" readonly="readonly" />
                            <input id="ApplyAddSgroup_EmployeeNameid" type="hidden" class="TextBoxStyle" />
                        </td>
                        <td style="width: 70px">
                            <span><spring:message code="auto_1521"/>:</span>
                        </td>
                        <td>
                            <input id="ApplyAddSgroup_DepName" type="text" class="TextBoxStyle" readonly="readonly" />
                        </td>
                        <td style="width: 60px">
                            <span><spring:message code="auto_1522"/>:</span>
                        </td>
                        <td>
                            <input id="ApplyAddSgroup_InitData" type="text" class="TextBoxStyle" readonly="readonly" />
                        </td>
                    </tr>
                     

                    <tr>
                   <td>
                    	<span><spring:message code="auto_1518"/>:</span>
                   </td>
                    <td>
                            <input id="ApplyAddSgroup_ApplySgroupEmployee" type="text" class="TextBoxStyle" readonly="readonly"   />
                            <input id="ApplyAddSgroup_ApplySgroupEmployeeid" type="text" class="TextBoxStyle" style="display:none"  />
                        </td>
                        
                         <td>
                   				<span><spring:message code="z_0572"/>:</span>
                   		</td>
                    <td>
                            <input id="ApplyAddSgroup_ApplySgroup" type="text" class="TextBoxStyle" readonly="readonly"   />
                            <input id="ApplyAddSgroup_ApplySgroupid" type="text" class="TextBoxStyle" style="display:none" />
                        </td>
                        
                   </tr>
                   

                   
                    <tr>
                        <td style="width: 60px">
                            <spring:message code="auto_1600"/>
                        </td>
                        <td colspan="7">
                            <textarea id="ApplyAddSgroup_TextBox_Reason" rows="2" cols="76" class="  tablecell"
                                style="width: 95%"></textarea>
                        </td>
                    </tr>
                    
                    
                </table>
               
                <div style="display: block; height: 10px;">
                </div>
              
            </fieldset>
        </div>
        <div style="padding-top: 5px">
            <fieldset class="hislogarea" id="ApplyAddSgroup_hislogarea" style="width: 100%;
                margin: 0px; padding: 0px; border-width: 0px !important">
             

                       <button  type='button'  id="toggle_ApplyAddSgroup__hislog" class="btn btn-primary btn-sm">  <spring:message code="auto_1601"/> </button> 
                <div style="width:100%; height:100%; display:none" id="assess_ApplyAddSgroup_content">
                    <table class="hislogtable" border="0" cellspacing="0" cellpadding="0" width="100%"></table>
                </div>


            </fieldset>
        </div>
  
</div>


<script type="text/javascript">

 

    var ApplyAddSgroup_tableoper = null;
  
  
    
    function ApplyAddSgroupInit() {
        initOperArea("ApplyAddSgroup_hislogarea");

 
        $("#toggle_ApplyAddSgroup__hislog").click(function (e) {
             $("#assess_ApplyAddSgroup_content").toggle();
             
            if ($("#toggle_ApplyAddSgroup__hislog").hasClass("ui-icon-triangle-1-s")) {

                $("#toggle_ApplyAddSgroup__hislog").removeClass("ui-icon-triangle-1-s");
                $("#toggle_ApplyAddSgroup__hislog").addClass("ui-icon-triangle-1-n")
            }
            else if ($("#toggle_ApplyAddSgroup__hislog").hasClass("ui-icon-triangle-1-n")) {
                $("#toggle_ApplyAddSgroup__hislog").removeClass("ui-icon-triangle-1-n");
                $("#toggle_ApplyAddSgroup__hislog").addClass("ui-icon-triangle-1-s")
            }
            return false;
        });
        ApplyAddSgroup_tableoper = new ApplyAddSgroupTableOper("ApplyAddSGroupTable");
        ApplyAddSgroup_tableoper.TableHisLog.InitHislogTable("ApplyAddSgroup_hislogarea", "ApplyAddSgrouphislogtable");
        ApplyAddSgroup_tableoper.TableHisLog.resizeHislogTable("ApplyAddSgroup_hislogarea", "ApplyAddSgrouphislogtable", getClientWidth() - 130);
         

        ApplyAddSgroup_tableoper.init();
      
    };
 
   
    var g_ApplyAddSgroupInit_IsInit = false;
    function openApplyAddSgroupDlgInner(option) {

        if (!g_ApplyAddSgroupInit_IsInit) {
            g_ApplyAddSgroupInit_IsInit = true;
            ApplyAddSgroupInit();
        } 

        option["tabletype"] = "ApplyAddSGroupTable";
        ApplyAddSgroup_tableoper.open(option);

    }


    function ApplyAddSgroupTableOper(tableoperdlgid) {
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
    		ApplyAddSgroup_tableoper.canedit = false;

    	}
    	
    	this.getApplyEmployeeCtrlID = function () {
    		return "ApplyAddSgroup_ApplyEmployeeName";
    	}
    	//申请部门ID

    	this.getApplyDepCtrlID = function () {
    		return "ApplyAddSgroup_ApplyDepName";
    	}



    	this.dataIsVaild = function()
    	{
    		return true;
    	}

    	this.getInitTimeID = function () {
    		return "ApplyAddSgroup_InitData";
    	}

    	 

    	this.otherresize = function () {

    	}


    	this.canCloseDlg = function () {


    		 
    		return false;
    	}
    	this.gethislogparentid = function () {
    		return "ApplyAddSgroup_hislogarea";
    	}
    	this.gethislogtableid = function () {
    		return "ApplyAddSgrouphislogtable";
    	}

    	this.checkotherdata = function () { 
    	}
  
    	 




    	this.getTabledata = function () { 


    		var data = {

                "ApplySgroupEmployee":$("#ApplyAddSgroup_ApplySgroupEmployee").val( ),
                "ApplySgroupEmployeeid":$("#ApplyAddSgroup_ApplySgroupEmployeeid").val( ),
                "ApplySgroup":$("#ApplyAddSgroup_ApplySgroup").val( ),
                "ApplySgroupid":$("#ApplyAddSgroup_ApplySgroupid").val( ),            		
    			"remark": $("#ApplyAddSgroup_TextBox_Reason").val()     			 
    		};



    		return data;
    	}

    	this.getEmployeeID = function () {

    		return "ApplyAddSgroup_EmployeeName";
    	}

    	this.getDepNameID = function () {

    		return "ApplyAddSgroup_DepName";
    	}


    	this.clearTable = function () {




        this.InitTableInner(this.initdata);

    	 

    		this.clearoperbutton();
    	}



    	this.resizeDlg = function () {
    		$("#" + this.ID).dialog("option", "width", getClientWidth() - 100); 

    		$('#ApplyAddSgroup_productlisttable').setGridWidth(getClientWidth() - 140);

    		ApplyAddSgroup_tableoper.TableHisLog.resizeHislogTable("ApplyAddSgrouphislogarea", "ApplyAddSgrouphislogtable", getClientWidth() - 140);
    		 

    	}
    	this.getVaildGroupName = function () {
    		return "ApplyAddSgroup_needcheck";
    	}
    	//设置表单数据

    	this.getCreateEmployeeID = function () {

    		return "ApplyAddSgroup_EmployeeName";
    	}

    	this.getCreateEmployeeDepID = function () {
    		return "ApplyAddSgroup_DepName";
    	}
    	this.getEmployeeHiddenID = function () {

    		return "ApplyAddSgroup_EmployeeNameid";
    	}

        this.InitTableInner=function(data){ 
            
            $("#ApplyAddSgroup_ApplySgroupEmployee").val(data["ApplySgroupEmployee"]);
            $("#ApplyAddSgroup_ApplySgroupEmployeeid").val(data["ApplySgroupEmployeeid"]);
            $("#ApplyAddSgroup_ApplySgroup").val(data["ApplySgroup"]);
            $("#ApplyAddSgroup_ApplySgroupid").val(data["ApplySgroupid"]);
            $("#ApplyAddSgroup_TextBox_Reason").val(data["remark"]); 
                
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
