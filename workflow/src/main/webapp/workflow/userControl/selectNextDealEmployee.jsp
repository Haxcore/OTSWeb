<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
 
   
<div id="selectnextdealemployeedlg" style="display:none">

<p id ="selectnextdealemployeedlg_info" style="color:red"

>

</p>
    <div>

        <span><spring:message code="auto_2697"/>:</span>
        <input type="text" id="nextdealemployee" name="nextdealemployee" readonly="readonly" placeholder="<spring:message code='0000_clickselect'/>" style="width:300px; cursor:pointer" class="TextBoxStyle required needbrow" />
        <input type="hidden" id="nextdealemployeeid" />
    </div>


</div>


<script type="text/javascript">
    var OpenSelectNextEmployeeCallback = null;
    var g_OpenSelectNextEmployeeDlgInit = false;
    var thisParam;
    function OpenSelectNextEmployeeDlgInner(callback,param) {
    	
		thisParam=param;
        if (!g_OpenSelectNextEmployeeDlgInit) {
            OpenSelectNextEmployeeDlgInit();
            g_OpenSelectNextEmployeeDlgInit = true;
        }

        

        OpenSelectNextEmployeeCallback = callback;
        $("#nextdealemployee").val("");
        $("#nextdealemployeeid").val("");
        if(!IsNull(thisParam)&&!IsNull(thisParam["close"])){
			$(".close-button").css("display", "none");
		}else{
			$(".close-button").css("display", "inline-block");
		} 
        $("#selectnextdealemployeedlg").dialog("open");

    }
    function OpenSelectNextEmployeeDlgInit() {
		
        $("#nextdealemployee").click(
                function () {

                	OpenselecteEmployee(
                    function (Selected) {
                    	$("#nextdealemployee").val('');
                        $("#nextdealemployeeid").val('');
                        
                        
                    	$.each(Selected, function(i,v){
                    		
                    		if($("#nextdealemployee").val() == "")
                    			{
                    			$("#nextdealemployeeid").val(v["id"]);
                    			$("#nextdealemployee").val(v["name"]);
                    			}
                    		else
                    			{
                    			$("#nextdealemployeeid").val($("#nextdealemployeeid").val()+","+v["id"]);
                    			$("#nextdealemployee").val($("#nextdealemployee").val()+ ","+v["name"]);
                    			
                    			}
                    	});
                         


                    });
                }

                );
		        var buttonComponent=[
		            {
		                text: ""+getLanguage("0000_ok")+"",
		                "class": "btn btn-primary btn-minier confirm-button",
		                click: function () {
		                    if (!$("#nextdealemployee").valid()) {
		                        return;
		                    }
		                    $(this).dialog("close");
		
		                    OpenSelectNextEmployeeCallback($("#nextdealemployeeid").val());
		                }
		            },{
		                 text: ""+getLanguage("0000_cancle")+"",
		                "class": "btn btn-defalut btn-minier close-button",
	                	 click: function () {
		                    $(this).dialog("close");
		                }
		            }
				];
        		
	            $("#selectnextdealemployeedlg").dialog({
	                    closeText: ""+getLanguage("0000_close")+"",
	                    autoOpen: false,
	                    title: ""+getLanguage("auto_2698")+"",
	                    width: 500,
	                    closeOnEscape:false,
	                    modal: true,
	                    appendTo: "form",
	                    buttons:buttonComponent,
	                    close: function () {

	                    },
	                open:function(event,ui){
	                			if(!IsNull(thisParam)&&!IsNull(thisParam["close"])){
	    							$('.ui-dialog-titlebar-close').hide();
	                			} 
							}
	                });

   			}

</script>


 
 
