<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
 <script type="text/javascript"   src="/mainFrame/commonResource/table/tableoper.js?v=<spring:message code='jsVersion'/>"  ></script>
<div id="ApplyAddCourseTable" title="<spring:message code='ApplyAddCourseTable'/>" style="display: none">
    
        <div>
            <fieldset style="width: 100%; margin: 0px; padding: 0px; border-width: 0px !important">
                <legend ><span id="ApplyAddCourseTable_title"></span><span class="TableNo"></span>
                <span class="hasBalance"></span></legend>
                <table cellspacing="5px" style="width: 100%;    border-collapse: separate;">
                    <tr>
                        <td style="width: 60px">
                            <span><spring:message code="auto_1517"/>:</span>
                        </td>
                        <td>
                            <input id="ApplyAddCourse_EmployeeName" type="text" class="TextBoxStyle" readonly="readonly" />
                            <input id="ApplyAddCourse_EmployeeNameid" type="hidden" class="TextBoxStyle" />
                        </td>
                        <td style="width: 70px">
                            <span><spring:message code="auto_1521"/>:</span>
                        </td>
                        <td>
                            <input id="ApplyAddCourse_DepName" type="text" class="TextBoxStyle" readonly="readonly" />
                        </td>
                        <td style="width: 60px">
                            <span><spring:message code="auto_1522"/>:</span>
                        </td>
                        <td>
                            <input id="ApplyAddCourse_InitData" type="text" class="TextBoxStyle" readonly="readonly" />
                        </td>
                    </tr>
                     

                    <tr>
                   <td>
                    	<span><spring:message code="auto_1518"/>:</span>
                   </td>
                    <td>
                            <input id="ApplyAddCourse_ApplyCourseEmployee" type="text" class="TextBoxStyle" readonly="readonly"   />
                            <input id="ApplyAddCourse_ApplyCourseEmployeeid" type="text" class="TextBoxStyle" style="display:none"  />
                        </td>
                        
                         <td>
                   				<span><spring:message code="4000_30"/>:</span>
                   		</td>
                    <td>
                            <input id="ApplyAddCourse_ApplyCourse" type="text" class="TextBoxStyle" readonly="readonly"   />
                            <input id="ApplyAddCourse_ApplyCourseid" type="text" class="TextBoxStyle" style="display:none" />
                        </td>
                        
                   </tr>
                   

                   
                    <tr>
                        <td style="width: 60px">
                            <spring:message code="auto_1600"/>
                        </td>
                        <td colspan="7">
                            <textarea id="ApplyAddCourse_TextBox_Reason" rows="2" cols="76" class="  tablecell"
                                style="width: 95%"></textarea>
                        </td>
                    </tr>
                    
                    
                </table>
               
                <div style="display: block; height: 10px;">
                </div>
              
            </fieldset>
        </div>
        <div style="padding-top: 5px">
            <fieldset class="hislogarea" id="ApplyAddCourse_hislogarea" style="width: 100%;
                margin: 0px; padding: 0px; border-width: 0px !important">
             

                       <button  type='button'  id="toggle_ApplyAddCourse__hislog" class="btn btn-primary btn-sm">  <spring:message code="auto_1601"/> </button> 
                <div style="width:100%; height:100%; display:none" id="assess_ApplyAddCourse_content">
                    <table class="hislogtable" border="0" cellspacing="0" cellpadding="0" width="100%"></table>
                </div>


            </fieldset>
        </div>
  
</div>


<script type="text/javascript">

 

    var ApplyAddCourse_tableoper = null;
  
  
    
    function ApplyAddCourseInit() {
        initOperArea("ApplyAddCourse_hislogarea");

 
        $("#toggle_ApplyAddCourse__hislog").click(function (e) {
             $("#assess_ApplyAddCourse_content").toggle();
             
            if ($("#toggle_ApplyAddCourse__hislog").hasClass("ui-icon-triangle-1-s")) {

                $("#toggle_ApplyAddCourse__hislog").removeClass("ui-icon-triangle-1-s");
                $("#toggle_ApplyAddCourse__hislog").addClass("ui-icon-triangle-1-n")
            }
            else if ($("#toggle_ApplyAddCourse__hislog").hasClass("ui-icon-triangle-1-n")) {
                $("#toggle_ApplyAddCourse__hislog").removeClass("ui-icon-triangle-1-n");
                $("#toggle_ApplyAddCourse__hislog").addClass("ui-icon-triangle-1-s")
            }
            return false;
        });
        ApplyAddCourse_tableoper = new ApplyAddCourseTableOper("ApplyAddCourseTable");
        ApplyAddCourse_tableoper.TableHisLog.InitHislogTable("ApplyAddCourse_hislogarea", "ApplyAddCoursehislogtable");
        ApplyAddCourse_tableoper.TableHisLog.resizeHislogTable("ApplyAddCourse_hislogarea", "ApplyAddCoursehislogtable", getClientWidth() - 130);
         

        ApplyAddCourse_tableoper.init();
      
    };
 
   
    var g_ApplyAddCourseInit_IsInit = false;
    function openApplyAddCourseDlgInner(option) {

        if (!g_ApplyAddCourseInit_IsInit) {
            g_ApplyAddCourseInit_IsInit = true;
            ApplyAddCourseInit();
        } 

        option["tabletype"] = "ApplyAddCourseTable";
        ApplyAddCourse_tableoper.open(option);

    }


    function ApplyAddCourseTableOper(tableoperdlgid) {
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
    		ApplyAddCourse_tableoper.canedit = false;

    	}
    	
    	this.getApplyEmployeeCtrlID = function () {
    		return "ApplyAddCourse_ApplyEmployeeName";
    	}
    	//申请部门ID

    	this.getApplyDepCtrlID = function () {
    		return "ApplyAddCourse_ApplyDepName";
    	}



    	this.dataIsVaild = function()
    	{
    		return true;
    	}

    	this.getInitTimeID = function () {
    		return "ApplyAddCourse_InitData";
    	}

    	 

    	this.otherresize = function () {

    	}


    	this.canCloseDlg = function () {


    		 
    		return false;
    	}
    	this.gethislogparentid = function () {
    		return "ApplyAddCourse_hislogarea";
    	}
    	this.gethislogtableid = function () {
    		return "ApplyAddCoursehislogtable";
    	}

    	this.checkotherdata = function () { 
    	}
  
    	 




    	this.getTabledata = function () { 


    		var data = {

    				"ApplyCourseEmployee":$("#ApplyAddCourse_ApplyCourseEmployee").val( ),
            		"ApplyCourseEmployeeid":$("#ApplyAddCourse_ApplyCourseEmployeeid").val( ),
            		"ApplyCourse":$("#ApplyAddCourse_ApplyCourse").val( ),
            		"ApplyCourseid":$("#ApplyAddCourse_ApplyCourseid").val( ),
            		
            		
    			"remark": $("#ApplyAddCourse_TextBox_Reason").val() 
    			 
    			 
    		};



    		return data;
    	}

    	this.getEmployeeID = function () {

    		return "ApplyAddCourse_EmployeeName";
    	}

    	this.getDepNameID = function () {

    		return "ApplyAddCourse_DepName";
    	}


    	this.clearTable = function () {




        this.InitTableInner(this.initdata);

    	 

    		this.clearoperbutton();
    	}



    	this.resizeDlg = function () {
    		$("#" + this.ID).dialog("option", "width", getClientWidth() - 100); 

    		$('#ApplyAddCourse_productlisttable').setGridWidth(getClientWidth() - 140);

    		ApplyAddCourse_tableoper.TableHisLog.resizeHislogTable("ApplyAddCoursehislogarea", "ApplyAddCoursehislogtable", getClientWidth() - 140);
    		 

    	}
    	this.getVaildGroupName = function () {
    		return "ApplyAddCourse_needcheck";
    	}
    	//设置表单数据

    	this.getCreateEmployeeID = function () {

    		return "ApplyAddCourse_EmployeeName";
    	}

    	this.getCreateEmployeeDepID = function () {
    		return "ApplyAddCourse_DepName";
    	}
    	this.getEmployeeHiddenID = function () {

    		return "ApplyAddCourse_EmployeeNameid";
    	}

        	this.InitTableInner=function(data){ 
        		
        		$("#ApplyAddCourse_ApplyCourseEmployee").val(data["ApplyCourseEmployee"]);
        		$("#ApplyAddCourse_ApplyCourseEmployeeid").val(data["ApplyCourseEmployeeid"]);
        		$("#ApplyAddCourse_ApplyCourse").val(data["ApplyCourse"]);
        		$("#ApplyAddCourse_ApplyCourseid").val(data["ApplyCourseid"]);
        		$("#ApplyAddCourse_TextBox_Reason").val(data["remark"]); 
        		 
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
