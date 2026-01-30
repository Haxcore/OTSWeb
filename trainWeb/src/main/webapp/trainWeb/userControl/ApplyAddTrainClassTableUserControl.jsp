<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
 <script type="text/javascript"   src="/mainFrame/commonResource/table/tableoper.js?v=<spring:message code='jsVersion'/>"  ></script>
<div id="ApplyAddTrainClassTable" title="<spring:message code='ApplyAddTrainClass'/>" style="display: none">
        <div>
            <fieldset style="width: 100%; margin: 0px; padding: 0px; border-width: 0px !important">
                <legend ><span id="ApplyAddTrainClassTable_title"></span><span class="TableNo"></span>
                <span class="hasBalance"></span></legend>
                <table cellspacing="5px" style="width: 100%;    border-collapse: separate;">
                    <tr>
                        <td style="width: 80px; text-align: right">
                            <span><spring:message code="auto_1517"/>:</span>
                        </td>
                        <td>
                            <input id="ApplyAddTrainClass_EmployeeName" type="text" class="TextBoxStyle" readonly="readonly" />
                            <input id="ApplyAddTrainClass_EmployeeNameid" type="hidden" class="TextBoxStyle" />
                        </td>
                        <td style="width: 140px; text-align: right">
                            <span><spring:message code="auto_1521"/>:</span>
                        </td>
                        <td>
                            <input id="ApplyAddTrainClass_DepName" type="text" class="TextBoxStyle" readonly="readonly" />
                        </td>
                        <td style="width: 140px; text-align: right">
                            <span><spring:message code="auto_1522"/>:</span>
                        </td>
                        <td>
                            <input id="ApplyAddTrainClass_InitData" type="text" class="TextBoxStyle" readonly="readonly" />
                        </td>
                    </tr>
                     

                    <tr>
                        <td style="text-align: right"><spring:message code="auto_1518"/>
                   
                   </td>
                    <td>
                            <input id="ApplyAddTrainClass_ApplyTrainClassEmployee"   readonly="readonly"  type="text" class="TextBoxStyle"   />
                            <input id="ApplyAddTrainClass_ApplyTrainClassEmployeeid" type="text" class="TextBoxStyle" style="display:none"  />
                        </td>
                        
                         <td style="text-align: right"> <spring:message code="3000_78"/> 
                   
                   </td>
                    <td>
                            <input id="ApplyAddTrainClass_ApplyTrainClass"  readonly="readonly"  type="text" class="TextBoxStyle"   />
                            <input id="ApplyAddTrainClass_ApplyTrainClassid" type="text" class="TextBoxStyle" style="display:none" />
                        </td>
                        
                   </tr>
                   

                   
                    <tr>
                        <td style="width: 60px; text-align: right">
                            <spring:message code="auto_1600"/>
                        </td>
                        <td colspan="7">
                            <textarea id="ApplyAddTrainClass_TextBox_Reason" rows="2" cols="76" class="  tablecell"
                                style="width: 95%"></textarea>
                        </td>
                    </tr>
                    
                    
                </table>
               
                <div style="display: block; height: 10px;">
                </div>
              
            </fieldset>
        </div>
        <div style="padding-top: 5px">
            <fieldset class="hislogarea" id="ApplyAddTrainClass_hislogarea" style="width: 100%;
                margin: 0px; padding: 0px; border-width: 0px !important">
             

                       <button  type='button'  id="toggle_ApplyAddTrainClass__hislog" class="btn btn-primary btn-sm">  <spring:message code="auto_1601"/> </button> 
                <div style="width:100%; height:100%; display:none" id="assess_ApplyAddTrainClass_content">
                    <table class="hislogtable" border="0" cellspacing="0" cellpadding="0" width="100%"></table>
                </div>


            </fieldset>
        </div>
  
</div>


<script type="text/javascript">

    var ApplyAddTrainClass_tableoper = null;
  
    function ApplyAddTrainClassInit() {
        initOperArea("ApplyAddTrainClass_hislogarea");
        $("#toggle_ApplyAddTrainClass__hislog").click(function (e) {
             $("#assess_ApplyAddTrainClass_content").toggle();
             if ($("#toggle_ApplyAddTrainClass__hislog").hasClass("ui-icon-triangle-1-s")) {
                $("#toggle_ApplyAddTrainClass__hislog").removeClass("ui-icon-triangle-1-s");
                $("#toggle_ApplyAddTrainClass__hislog").addClass("ui-icon-triangle-1-n")
             }else if ($("#toggle_ApplyAddTrainClass__hislog").hasClass("ui-icon-triangle-1-n")) {
                $("#toggle_ApplyAddTrainClass__hislog").removeClass("ui-icon-triangle-1-n");
                $("#toggle_ApplyAddTrainClass__hislog").addClass("ui-icon-triangle-1-s")
             }
             return false;
        });
        ApplyAddTrainClass_tableoper = new ApplyAddTrainClassTableOper("ApplyAddTrainClassTable");
        ApplyAddTrainClass_tableoper.TableHisLog.InitHislogTable("ApplyAddTrainClass_hislogarea", "ApplyAddTrainClasshislogtable");
        ApplyAddTrainClass_tableoper.TableHisLog.resizeHislogTable("ApplyAddTrainClass_hislogarea", "ApplyAddTrainClasshislogtable", getClientWidth() - 160);
        ApplyAddTrainClass_tableoper.init();
    };
 
   
    
    var g_ApplyAddTrainClassInit_IsInit = false;
    function openApplyAddTrainClassDlgInner(option) {
        if (!g_ApplyAddTrainClassInit_IsInit) {
            g_ApplyAddTrainClassInit_IsInit = true;
            ApplyAddTrainClassInit();
        } 
        option["tabletype"] = "ApplyAddTrainClass";
        ApplyAddTrainClass_tableoper.open(option);
    }
    
    function ApplyAddTrainClassTableOper(tableoperdlgid) {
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
    		ApplyAddTrainClass_tableoper.canedit = false;
    	}
    	
    	this.getApplyEmployeeCtrlID = function () {
    		return "ApplyAddTrainClass_ApplyEmployeeName";
    	}
    	
    	//申请部门ID
    	this.getApplyDepCtrlID = function () {
    		return "ApplyAddTrainClass_ApplyDepName";
    	}

    	this.dataIsVaild = function(){
    		return true;
    	}

    	this.getInitTimeID = function () {
    		return "ApplyAddTrainClass_InitData";
    	}

    	this.otherresize = function () {
    	}

    	this.canCloseDlg = function () {
    		return false;
    	}
    	
    	this.gethislogparentid = function () {
    		return "ApplyAddTrainClass_hislogarea";
    	}
    	this.gethislogtableid = function () {
    		return "ApplyAddTrainClasshislogtable";
    	}

    	this.checkotherdata = function () { 
    	}
  
    	this.getTabledata = function () { 
    		var data = {
    			"ApplyClassEmployeeid":$("#ApplyAddTrainClass_ApplyTrainClassEmployeeid").val( ),
            	"ApplyClassid":$("#ApplyAddTrainClass_ApplyTrainClassid").val( ),
				"remark": $("#ApplyAddTrainClass_TextBox_Reason").val() 
    		};
    		return data;
    	}

    	this.getEmployeeID = function () {
    		return "ApplyAddTrainClass_EmployeeName";
    	}

    	this.getDepNameID = function () {
    		return "ApplyAddTrainClass_DepName";
    	}

    	this.clearTable = function () {
        	this.InitTableInner(this.initdata);
    		this.clearoperbutton();
    	}

    	this.resizeDlg = function () {
    		$("#" + this.ID).dialog("option", "width", getClientWidth() - 100); 
    		$('#ApplyAddTrainClass_productlisttable').setGridWidth(getClientWidth() - 140);
    		ApplyAddTrainClass_tableoper.TableHisLog.resizeHislogTable("ApplyAddTrainClasshislogarea", "ApplyAddTrainClasshislogtable", getClientWidth() - 140);
    	}
    	
    	this.getVaildGroupName = function () {
    		return "ApplyAddTrainClass_needcheck";
    	}
    	
    	//设置表单数据
    	this.getCreateEmployeeID = function () {
    		return "ApplyAddTrainClass_EmployeeName";
    	}

    	this.getCreateEmployeeDepID = function () {
    		return "ApplyAddTrainClass_DepName";
    	}
    	
    	this.getEmployeeHiddenID = function () {
    		return "ApplyAddTrainClass_EmployeeNameid";
    	}

       	this.InitTableInner=function(data){ 
       		$("#ApplyAddTrainClass_TextBox_Reason").val(data["remark"]); 
       		$("#ApplyAddTrainClass_ApplyTrainClassEmployee").val(data["ApplyClassEmployee"]);
       		$("#ApplyAddTrainClass_ApplyTrainClassEmployeeid").val(data["ApplyClassEmployeeid"]);
       		$("#ApplyAddTrainClass_ApplyTrainClass").val(data["ApplyClass"]);
       		$("#ApplyAddTrainClass_ApplyTrainClassid").val(data["ApplyClassid"]);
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
