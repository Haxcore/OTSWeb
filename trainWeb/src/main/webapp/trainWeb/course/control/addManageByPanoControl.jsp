<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>

<script type="text/javascript" src="/mainFrame/commonResource/js/element-ui/locale/en.js"></script>
<div id="selectByPanoTrain" style="display: none">
    <div style="width: 100%">
        <div style="margin-bottom: 10px;">
            <spring:message code="auto_2779"/>
            <input type="text" id="selectBypanoName" onkeydown="searchParamChange(event)"/>
            <button type="button" class="btn btn-primary" id="queryPano">
                <spring:message code="0000_query"/>
            </button>
            <button type="button" class="btn" id="queryClearFilter">
                <spring:message code="0000_clear"/>
            </button>
        </div>
        <table id="selectByPanoTable"></table>
        <div id="selectByPanoTablenav"></div>


        <div id="copyByPanoTable" style="display: none">
			<div class="inputWrapCom" style="padding-top: 20px;">
				<div  class="inputLabel" > 
					<div class="labelName"><spring:message code="h_panoTrainName" /></div>
				</div>
				<div class="inputCont">
						<input type="text" id="copyName"/>
				</div>
			</div>
            <div class="inputWrapCom" style="padding-top: 20px;">
				<div  class="inputLabel" > 
					<div class="labelName"><spring:message code="4000_44" /></div>
				</div>
				<div class="inputCont">
                    <input type="text" id="copyDetail"/>
				</div>
			</div>
		</div>
    </div>
</div>
<script type="text/javascript" language="javascript">
    var langStr = getLangCode();
    if(langStr === "EN"){
        ELEMENT.locale(ELEMENT.lang.en);
    }
    var OTSTrainCallBack = null;
    var sourceId = null
    var PanoTrainDlg=null;
    function searchParamChange(event){
        if (event.code === 'Space') {
            event.preventDefault();
        }
    }
    //初始化选择全景弹窗表格
    $("#selectByPanoTable").jqGrid({
            url : '/mainFrame/trainWeb/Course/getCoursePanoPractice',
            datatype : 'json',
            mtype : 'post',
            width : '100%',
            postData : {
                querycolumn : JSON.stringify(['id','code','name','createBy','createTime','remark']),
                idcolumn : "id",
            },
            colNames : [
                'id',
                '<spring:message code="h_code"/>',
                '<spring:message code="h_panoTrainName"/>',
                '<spring:message code="4000_04"/>',
                '<spring:message code="4000_05"/>',
                '<spring:message code="4000_44"/>',
            ],
            colModel : [
                {
                    name : 'id',
                    width : 200,
                    hidden:true,
                },
                {
                    name : 'code',
                    width : 80,
                },
                {
                    name : 'name',
                    width : 200  
                },
                {
                    name : 'createBy',
                    width : 100
                },
                {
                    name : 'createTime',
                    width : 200,
                    classes: "tomit",
                    formatter: function(cellvalue){
                        let time = new Date(cellvalue)
                        let yyyy = time.getFullYear();
                        let MM = time.getMonth() + 1 < 10 ? '0' + (time.getMonth() + 1) : time.getMonth() + 1;
                        let dd = time.getDate() < 10 ? '0' + time.getDate() : time.getDate();
                        let HH = time.getHours() < 10 ? '0' + time.getHours() : time.getHours();
                        let mm = time.getMinutes() < 10 ? '0' + time.getMinutes() : time.getMinutes();
                        let ss = time.getSeconds() < 10 ? '0' + time.getSeconds() : time.getSeconds();
                        let str = yyyy + '-' + MM + '-' + dd + ' ' + HH + ':' + mm + ':' + ss;
                        return str;
                    }
                },
                {
                    name : 'remark',
                    classes: "tomit"
                },
            ],
            viewrecords : true,
            rowNum : 30,
            sortname: "createTime",
            sortorder: 'desc',
            rowList : [ 30, 60,100 ],
            pager : $("#selectByPanoTablenav"),
            multiselect : false,
            loadComplete : function(data) {
                $("#selectByPanoTable").jqGrid("setSelection", sourceId,true);
            }
        });
    $("#selectByPanoTable").jqGrid('navGrid', "#selectByPanoTablenav",
            { //navbar options
                edit : false,
                editicon : 'ace-icon fa fa-pencil blue',
                add : false,
                addicon : 'ace-icon fa fa-plus-circle purple',
                search : false,
                editfunc : function() {
                        
                },
                addfunc : function() {
                        
                },
                del : false,
                delfunc : function() { 
                },
                delicon : 'ace-icon fa fa-trash-o red',
                refresh : true,
                refreshicon : 'ace-icon fa fa-refresh green'
        });
    
    function OpenSelectByPanoDlgInner(callBack, param) {

        sourceId = param.rowId
        $('#selectByPanoTable').jqGrid("clearGridData");
        $("#selectByPanoTable").jqGrid('appendPostData', {});
        $("#selectByPanoTable").jqGrid('setGridParam', {
            datatype : 'json'
        }).trigger('reloadGrid');

        //初始化选择全景弹出左侧树
        var PanoTrainSelectDlg=null;
        OTSTrainCallBack = callBack
        

        PanoTrainSelectDlg = $("#selectByPanoTrain").dialog({
            autoOpen : false,
            width : 860,
            title : getLanguage("h_selectPanoTrain")+"",
            modal : true,
            appendTo : "form",
            draggable : true,
            resizeable : true,
            buttons : [
                {
                    text : "<spring:message code='0000_ok'/>",
                    "class" : "btn btn-primary btn-minier",
                    click : function() {
                        // var allIds= $("#selectByPanoTable").jqGrid('getDataIDs');
				        var ids = $("#selectByPanoTable").jqGrid('getGridParam', 'selrow');
                        var data = $("#selectByPanoTable").jqGrid('getRowData',ids);
                        if(!data.id){
                            OpenMsgDlg(""+getLanguage("h_selectNull")+"");
                            return
                        }
                        OTSTrainCallBack(data)
                        PanoTrainSelectDlg.dialog("close");
                        sourceId =null
                    }
                },
                {
                    text : "<spring:message code='0000_cancle'/>",
                    "class" : "btn btn-default btn-minier",
                    click : function() {
                        PanoTrainSelectDlg.dialog("close");
                        sourceId =null
                    }
                }
            ],
            close : function() {
                PanoTrainSelectDlg.dialog("close");
                sourceId =null
            }
        });
        
        
        PanoTrainSelectDlg.dialog("open");


        function initCopyTable(data){
            $("#copyName").val(data.name)
            $("#copyDetail").val(data.remark)
            var PanoTrainDlg = $("#copyByPanoTable").dialog(
                {

                    autoOpen : false,
                    width : 600,
                    title : getLanguage("auto_699")+"",
                    modal : true,
                    appendTo : "form",
                    draggable : true,
                    resizeable : true,
                    buttons : [
                        {
                            text : "<spring:message code='0000_ok'/>",
                            "class" : "btn btn-primary btn-minier",
                            click : function() {
                                let name = $("#copyName").val()
                                let remark = $("#copyDetail").val()
                                if(name == ""){
                                    OpenMsgDlg(""+getLanguage("auto_2034")+"");
                                    return ;
                                }
                                let query={
                                    id: data.id,//全景id
                                    name: name,
                                    remark: remark,
                                    type: 'fromCourse',
                                    ownerid: param.ownerid//课程id
                                }
                                PostRequest("/mainFrame/trainPano/panoPractice/copyPanoTrain", function (data) {
                                    OTSTrainCallBack()
                                    PanoTrainDlg.dialog("close");
                                }, query)
                            }
                        },
                        {
                            text : "<spring:message code='0000_cancle'/>",
                            "class" : "btn btn-default btn-minier",
                            click : function() {
                                PanoTrainDlg.dialog("close");
                            }
                        }
                    ],
                    close : function() {
                        PanoTrainDlg.dialog("close");
                    }
            });
            PanoTrainDlg.dialog("option","title", getLanguage("auto_699")).dialog("open");
        }
        $("#queryPano").click(function(){
            let param = {
                "name": $('#selectBypanoName').val()
            }
            $('#selectByPanoTable').jqGrid("clearGridData");
            $("#selectByPanoTable").jqGrid('appendPostData', param);
            $("#selectByPanoTable").jqGrid('setGridParam', {
                datatype : 'json'
            }).trigger('reloadGrid');
        })
        $("#queryClearFilter").click(function(){
            $('#selectBypanoName').val('')
            $('#selectByPanoTable').jqGrid("clearGridData");
            $("#selectByPanoTable").jqGrid('appendPostData', {
                name: ''
            });
            $("#selectByPanoTable").jqGrid('setGridParam', {
                datatype : 'json'
            }).trigger('reloadGrid');
        })
        return false;
    }
</script>
