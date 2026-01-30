<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
 <script type="text/javascript"   src="/mainFrame/commonResource/table/tableoper.js?v=<spring:message code='jsVersion'/>"  ></script>
<script type="text/javascript" src="/mainFrame/commonResource/js/showLoading/js/jquery.showLoading.js"></script>
<div id="CheckExamTable" title="<spring:message code='ApplyCheckExaminationTable'/>" style="display: none">

    <script type="text/javascript">
        var g_readonly =true;
        var m_readonly =false;
		InitQuestionExam()
	</script>
			
        <div>
            <fieldset style="width: 100%; margin: 0px; padding: 0px; border-width: 0px !important">
                <legend ><span id="CheckExamTable_title"></span><span class="TableNo"></span>
                <span class="hasBalance"></span></legend>
                <table cellspacing="5px" style="width: 100%;    border-collapse: separate;">
                    <tr>
                        <td style="width: 60px">
                            <span><spring:message code="auto_2535"/>:</span>
                            
                            <input type="hidden" id="ApplyCheckExaminationTable_ApplyTrainClassEmployee" />
                        </td>
                        <td>
                            <input id="CheckExam_EmployeeName" type="text" class="TextBoxStyle" readonly="readonly" />
                            <input id="CheckExam_EmployeeNameid" type="hidden" class="TextBoxStyle" />
                        </td>
                        <td style="width: 100px">
                            <span><spring:message code="auto_2536"/>:</span>
                        </td>
                        <td>
                            <input id="CheckExam_DepName" type="text" class="TextBoxStyle" readonly="readonly" />
                        </td>   
                        <td style="width: 100px">
                            <span><spring:message code="auto_1808"/>:</span>
                        </td>
                        <td>
                            <input id="CheckExam_ExamName" type="text" class="TextBoxStyle" readonly="readonly" />
                        </td>
                        <td style="width: 60px">
                            <span><spring:message code="auto_2042"/>:</span>
                        </td>
                        <td>
                            <input id="CheckExam_InitData" type="text" class="TextBoxStyle" readonly="readonly" />
                        </td>
                    </tr>
                     
                </table>
               
                <div style="display: block; height: 10px;">
                
                	<div>
			<div :readonly="readonly" style="width: 100%; margin: auto" id="CheckExamTable_report">
			
			<!-- 
				<div class="row questionblock" v-if="examinationTitle != ''" style="padding: 20px;margin-bottom:20px">
					<h3 class="questionExamName">&nbsp&nbsp{{examinationTitle}}</h3>
				</div> -->
				<div class="row " style="">
					<div class="col-md-8 " style="padding: 0px">
						<!-- data为返回json中的一个数组array属性 -->
						<div v-for="(item ,i) in data" :key="i" class="row questionblock" 	style="margin: 0px;">
						
							<component :is=item.questiontype :no=i+1 :data=item :openai=openAI></component> <!-- v-bind:is 切换不同组件 -->
						</div> 
						
						<div class="row" style="margin: 0px; margin-top: 20px; padding: 20px">
							
							<div class="col-md-12 text-center">
							
							
							
							</div>
						</div>
					</div>
				</div>
			</div>
		</div>
		
		
                </div>
              
            </fieldset>
        </div>
        <div style="padding-top: 5px">
            <fieldset class="hislogarea" id="CheckExam_hislogarea" style="width: 100%;
                margin: 0px; padding: 0px; border-width: 0px !important">
             

                       <button  type='button'  id="toggle_CheckExam__hislog" class="btn btn-primary btn-sm">  <spring:message code="auto_1601"/> </button> 
                <div style="width:100%; height:100%; display:none" id="assess_CheckExam_content">
                    <table class="hislogtable" border="0" cellspacing="0" cellpadding="0" width="100%"></table>
                </div>


            </fieldset>
        </div>
  
</div>


<script type="text/javascript">

 

    var CheckExam_tableoper = null;
  
    var CheckExam_calllBack = null;
    
    function CheckExamInit() {
        initOperArea("CheckExam_hislogarea");

 
        $("#toggle_CheckExam__hislog").click(function (e) {
             $("#assess_CheckExam_content").toggle();
             
            if ($("#toggle_CheckExam__hislog").hasClass("ui-icon-triangle-1-s")) {

                $("#toggle_CheckExam__hislog").removeClass("ui-icon-triangle-1-s");
                $("#toggle_CheckExam__hislog").addClass("ui-icon-triangle-1-n")
            }
            else if ($("#toggle_CheckExam__hislog").hasClass("ui-icon-triangle-1-n")) {
                $("#toggle_CheckExam__hislog").removeClass("ui-icon-triangle-1-n");
                $("#toggle_CheckExam__hislog").addClass("ui-icon-triangle-1-s")
            }
            return false;
        });
        CheckExam_tableoper = new CheckExamTableOper("CheckExamTable");
        CheckExam_tableoper.TableHisLog.InitHislogTable("CheckExam_hislogarea", "CheckExamhislogtable");
        CheckExam_tableoper.TableHisLog.resizeHislogTable("CheckExam_hislogarea", "CheckExamhislogtable", getClientWidth() - 330);
         

        CheckExam_tableoper.init();
      
    };
 
   
    var g_CheckExamInit_IsInit = false;
    function openCheckExamDlgInner(option, callback) {

    	CheckExam_calllBack = callback;
    	//  
        if (!g_CheckExamInit_IsInit) {
            g_CheckExamInit_IsInit = true;
            CheckExamInit();
        } 

        option["tabletype"] = "ApplyCheckExaminationTable";
		CheckExam_tableoper.open(option);

    }
    var pageExamVue = new Vue({
		el:"#CheckExamTable_report",
		methods:{
				sub:function(e) { 
				}
			},/* method */
		data(){
		  	return {
				  data: [],
				  openAI:false,
		  	};
	  	},
		created:function(){
			//  
			
		}
	});/* vue */

    function CheckExamTableOper(tableoperdlgid) {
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
    		m_readonly = true;
    		$.each(data["canedit"], function (index, value) {
				if ("ApplyCheckExaminationTable_ApplyTrainClassEmployee" == value["ctrlid"]) {
					//  
					
					m_readonly = false;
				}
				 
    		});
    		//CheckExam_tableoper.canedit = false;

    	}
    	
    	this.getApplyEmployeeCtrlID = function () {
    		return "CheckExam_ApplyEmployeeName";
    	}
    	//申请部门ID

    	this.getApplyDepCtrlID = function () {
    		return "CheckExam_ApplyDepName";
    	}



    	this.dataIsVaild = function()
    	{
    		return true;
    	}

    	this.getInitTimeID = function () {
    		return "CheckExam_InitData";
    	}

    	 

    	this.otherresize = function () {

    	}


    	this.canCloseDlg = function () {


    		 
    		return false;
    	}
    	this.gethislogparentid = function () {
    		return "CheckExam_hislogarea";
    	}
    	this.gethislogtableid = function () {
    		return "CheckExamhislogtable";
    	}

    	this.checkotherdata = function () { 
    	}
  
    	 




    	
    	this.getEmployeeID = function () {

    		return "CheckExam_EmployeeName";
    	}

    	this.getDepNameID = function () {

    		return "CheckExam_DepName";
    	}


    	this.clearTable = function () {


    		this.InitTableInner(this.initdata);
 
      		this.clearoperbutton();

      
    	}
    	  


    	this.resizeDlg = function () {
    		$("#" + this.ID).dialog("option", "width", getClientWidth() - 300); 
    		$("#" + this.ID).dialog("option", "height", getContentHeight()*0.85); 
    		$("#" + this.ID).dialog("option", "modal", true); 

    		$('#CheckExam_productlisttable').setGridWidth(getClientWidth() - 340);

    		CheckExam_tableoper.TableHisLog.resizeHislogTable("CheckExamhislogarea", "CheckExamhislogtable", getClientWidth() - 340);
    		 

    	}
    	this.getVaildGroupName = function () {
    		return "CheckExam_needcheck";
    	}
    	//设置表单数据

    	this.getCreateEmployeeID = function () {

    		return "CheckExam_EmployeeName";
    	}

    	this.getCreateEmployeeDepID = function () {
    		return "CheckExam_DepName";
    	}
    	this.getEmployeeHiddenID = function () {

    		return "CheckExam_EmployeeNameid";
    	}
    	this.getTabledata = function () { 
 			var data = { "data":JSON.stringify(pageExamVue._data.data) }
    		return data;
    	}
    	
        this.InitTableInner=function(data){ 
        		 
			var that = this;
			ShowLoading();
			pageExamVue.data =[];
			PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/selectExaminationReportJsonById",
						function(data) {
        			HidenLoading();
							data["readonly"]=true;//只读
 
							/* if(!IsNull(that.vue)){
							    that.vue.$destroy();
							    that.vue = null;
							}
							 */
							//if(IsNull(that.vue)){
							//}else{
								//that.vue.data=data.data;;
								
						//	}
							pageExamVue.data = data.data;
							pageExamVue.openAI = data.openAI;
							
							pageExamVue.$nextTick(()=>{
								for(var i=0;i<pageExamVue.data.length;i++){
									//  
									//alert(JSON.stringify(g_componentParentmap[that.vue.data[i]["id"]]));
									
									if(!IsNull(pageExamVue.data[i]["id"]))
										{ 
								 	
									 
									Vue.set(g_componentmap[pageExamVue.data[i]["id"]].data, "readonly" , m_readonly );
										}
								} 
							})
							
							 	
							//alert( g_componentParentmap != null);
				    		
							
						},/* PostRequest*/
				{"id":data["examinationReportid"]}		
				);
        		 
            }
            this.InitMenuState = function (data) {  };
         	this.getMenuItem = function () {  }
        	this.MenuSelectCallback = function (selectmenuid) {  }
    		this.InitTable = function (data) {
    	

				$("#" + this.getCreateEmployeeID()).val(data["creater"]);
				$("#" + this.getCreateEmployeeDepID()).val(data["createdep"]);
				$("#" + this.getInitTimeID()).val(data["inittimie"]);
				$("#CheckExam_ExamName"  ).val(data["ExamName"]);

				
				this.examinationReportid = data["examinationReportid"];
				if(data["inpendinglist"] == "false")
					{
						m_readonly=true;	
						
						
					}
				
				this.InitTableInner(data);
	 
    		}

    }
 


</script>
