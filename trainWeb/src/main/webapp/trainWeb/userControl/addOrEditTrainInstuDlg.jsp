<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<div id="addOrEditTraInstuDlg" style="display:none;">
	<div class="modal-body" id="updateRowId">
        <div class="form-group">
            <label id="nameLabel"></label>
            <input type="text" class="form-control input_cell input-need-check required" id="addText"></input>
        </div>
        <div class="form-group">
            <label><spring:message code="auto_1600"/> </label>
            <input type="text" class="form-control input_cell input-need-check " id="addRemark"></input>	
        </div>
    </div>
</div>

<script type="text/javascript" language="javascript">

    var addOrEditTrainDlgCallBack = null;
	var g_addOrEditTrainInner = false;
	var g_addOrEditTrainInner_param=null;
    var flagAdd= true;
    var url =null;
    var dlgTitle=''


    function addOrEditTrainInstuInner(callBack,param) {
    	g_addOrEditTrainInner_param = param;
		addOrEditTrainDlgCallBack = callBack;
		
		if(g_addOrEditTrainInner_param.id){
            flagAdd =false;
            $("#updateRowId").val(g_addOrEditTrainInner_param.id);
			$("#addText").val(g_addOrEditTrainInner_param.text);
            $("#addRemark").val(g_addOrEditTrainInner_param.remark);
		}else{
			flagAdd =true;
        }
        initData(g_addOrEditTrainInner_param,flagAdd)
        // if (!g_addOrEditTrainInner) {
			// g_addOrEditTrainInner = true;         	

            $("#addOrEditTraInstuDlg").dialog({
                autoOpen: false,
                width: 600,
                title: dlgTitle,
                modal: true,
                appendTo: "form",
                draggable: true,
                resizeable: true,
                buttons : [
                {
                    text : "<spring:message code='0000_ok'/>",
                    "class" : "btn btn-primary btn-minier",
                    click : function() {
                        if (!$(".input-need-check").valid()){
                            return;
                        }
                        if(checkLength($("#addText").val(),$("#addRemark").val())) return

                        var param = {
                            "id":g_addOrEditTrainInner_param ? g_addOrEditTrainInner_param.id :null,
                            "name" : $("#addText").val(),
                            "remarks" : $("#addRemark").val()
                        };
                        PostRequest(url, function(data){
                                    callback(data,"#addOrEditTraInstuDlg");	
                        }, param);
                    }
                },
                {
					text : "<spring:message code='0000_cancle'/>",
					"class" : "btn btn-default btn-minier",
					click : function() {
                        $(this).dialog("close");
                        resetValidator()
					}
				} ],
                close : function() {
                    resetValidator()
                }
            });
        // } 	   

        $("#addOrEditTraInstuDlg").dialog("open");
        return false;
    }
    function checkLength(name,remark){
		
        if(name.length>50 ){
            OpenMsgDlg( getLanguage("auto_710")+"50"+getLanguage("auto_2205")+getLanguage("auto_2496"));
            return true
        }
        if(remark.length>50){
            OpenMsgDlg( getLanguage("auto_710")+"50"+getLanguage("auto_2205")+getLanguage("4000_44"));
            return true
        }
    }
    
    function initData(param,flagType){
        if(param?.type =='trainSpace'){
            $('#nameLabel').text(getLanguage("auto_2343"))
            url = flagType ? '/mainFrame/trainWeb/addTrainSpace' :'/mainFrame/trainWeb/updateTrainSpace'
            dlgTitle =flagType ? getLanguage("3000_110"):getLanguage("0000_title_edit")
            
        }else{
            $('#nameLabel').text(getLanguage("auto_2497"))
            url = flagType ? '/mainFrame/trainWeb/addTrainInstitution' :'/mainFrame/trainWeb/updateTrainInstitution'
            dlgTitle =flagType ? getLanguage("3000_107"):getLanguage("0000_title_edit")
        }
    }
    //返回处理函数
    function callback(data,target){
        if(data["result"]=="success")
        {
            $(target).dialog("close");
            addOrEditTrainDlgCallBack();
            $(".input_cell").val(null);
            resetValidator()
        }else{
            OpenMsgDlg(data["result"]);
        }
    }


	
</script>
