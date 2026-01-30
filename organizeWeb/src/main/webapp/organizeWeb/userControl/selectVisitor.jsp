<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<style>
    .selectlistli{
        display: flex ;
        align-items: center;
    }
    .btn {
        background: #fff !important;
        color: #2a54d1 !important;
        padding: 6px 20px !important;
        border: 1px solid #2a54d1 !important;
        text-shadow: none;
    }
    .btn:hover{
        color: #fff !important;
    }
</style>


<div id="VistorSelectedDlg" title="<spring:message code='auto_1619'/>" style="display:none">



    <div id="VistorSelectedDlg_cominfofield" style="float: left;height:100%; width:210px ; overflow:auto">
        <fieldset style="float:left;height:98%; width:97% ;margin:0px;padding:0px ; border-bottom-width:0px; border-right-width:0px">
            <legend><spring:message code="auto_1620"/></legend>
            <div id="VistorSelectedDlg_cominfo" style="margin-top:10px; margin-left:5px;overflow:auto">
                <div id="comInfo_comTree">
                </div>
            </div>
        </fieldset>
    </div>

    <fieldset id="VistorSelectedDlg_Vistorinfo" style="margin-left: 212px;height:100%;padding:0px; border-left-width:0px; border-bottom-width:0px">
        <legend><spring:message code="auto_1621"/></legend>

        <div style="margin:0 0 10px 10px;">
            <span><spring:message code="2001_16"/>:</span>
            <input id="VistorSelect_Name" class="TextBoxStyle visit_fell_cell" type="text" />
            <button  type='button' id="VistorSelect_Search" class="btn btn-primary btn-sm" ><spring:message code='0000_query'/></button>
            <button  type='button' id="VistorSelect_Clear" class="btn btn-primary btn-sm" ><spring:message code='0000_clear'/></button>

        </div>
        <table id="VistorSelect_VistorTable"></table>
        <div id="VistorSelect_VistorTable_nav"></div>


    </fieldset>
    <fieldset id="VistorSelect_hasselectlist" style="  width:120px;height:100%;padding:0px; border-left-width:0px; position:absolute;overflow:auto; top:6px; border-bottom-width:0px">
        <legend><spring:message code="auto_1608"/></legend>

        <ul id="VistorSelect_hasselectlistul" ></ul>
    </fieldset>
</div>
<script type="text/javascript" language="javascript">



    var filtetype = null;
    var selectVistor_lastFilter_Type = null;
    var selectVistor_lastFilter_comID = null;
    var has_SelectVistor_Init = false;

    var selectVistor_Add = [];
    var selectVistor_Del = [];


    var g_selectemploeeismult = false;
    var g_selectVistorInitData = null;
    var g_selectVistorInitNameData = null;
    var g_selectVistorInitCodeData = null;
    var g_VistorSelect_lasetselect = false;
    function resetValidator() {
		validateInit.resetForm();
		var errorDomArr = $(".has-error");
		errorDomArr.each(function() {
			$(this).removeClass("has-error");
        })
        
        $("#VistorSelectedDlg .visit_fell_cell").val("");
	}
    function OpenselecteVisitorInner(Callback, data, bmultiselect, InitIDData, InitNameData, InitCodeData) {
    	 resetValidator();
        if (typeof (bmultiselect) == 'undefined') {
            bmultiselect = true;
        }
        else if (!bmultiselect) {

            InitIDData = [];
            InitNameData = [];
            InitCodeData = [];
        }



        if (typeof (InitIDData) == 'undefined') {
            InitIDData = [];
            InitNameData = [];
            InitCodeData = [];
        }

         

        if (InitIDData.length == 1) {
            if (InitIDData[0] == "") {
                InitIDData = [];
                InitNameData = [];
                InitCodeData = [];
            }

        } if (InitIDData.length == 0) {
            InitIDData = [];
            InitNameData = [];
            InitCodeData = [];
        }

        if (typeof (InitCodeData) == 'undefined') {
            InitCodeData = [];
        }
        
        g_selectVistorInitData = InitIDData;
        g_selectVistorInitNameData = InitNameData;
         
        g_selectVistorInitCodeData = InitCodeData;

        var $ul = $("#VistorSelect_hasselectlistul");
        $ul.html("");
        for (var i = 0; i < g_selectVistorInitData.length; ++i) {
            $("<li class='selectlistli' onclick='removeUser(this);' id='li_" + g_selectVistorInitData[i] + "'><div class='close-icon'></div> " + "<div class='tomit info'>" + g_selectVistorInitNameData[i] + "</div></li>").appendTo($ul);

        }


        if (!has_SelectVistor_Init) {
            SelectVistor_Init();
           // has_SelectVistor_Init = true;
        }
    

        var $jqgrid = $('#VistorSelect_VistorTable');
        $jqgrid.jqGrid('resetSelection');


        $.each(g_selectVistorInitData, function (index, value) {

            $jqgrid.jqGrid('setSelection', value, false);
        });
        selectVistor_Add = [];
        selectVistor_Del = [];

        filtetype = data;
        SelectEmpolyeeCallBack = Callback;
        g_selectemploeeismult = bmultiselect;
        if (bmultiselect) {

            if (!g_VistorSelect_lasetselect) {
                

                $('#VistorSelect_VistorTable').jqGrid('showCol', 'cb'); 

                $("#gview_VistorSelect_VistorTable .cbox").removeAttr("disabled"); 

                var infowidth = (getClientWidth() - 400 - 210 - 170);
                $("#VistorSelectedDlg_Vistorinfo").css("width", infowidth + "px");
                $('#VistorSelect_VistorTable').setGridWidth(infowidth * 0.98);


                $("#VistorSelect_hasselectlist").css("margin-left", 10 + ($("#VistorSelectedDlg_Vistorinfo").outerWidth() + $("#VistorSelectedDlg_cominfofield").outerWidth()));



                $("#VistorSelect_hasselectlist").show();


            }
        }
        else { 

            $('#VistorSelect_VistorTable').jqGrid('hideCol', 'cb'); 

            var infowidth = (getClientWidth() - 400 - 210 - 25); 
            $("#VistorSelectedDlg_Vistorinfo").css("width", infowidth + "px");
            $('#VistorSelect_VistorTable').setGridWidth(infowidth * 0.98);
            $("#VistorSelect_hasselectlist").hide();

        }

        g_VistorSelect_lasetselect = bmultiselect;
        $("#VistorSelectedDlg").dialog("option", "width", getClientWidth() - 400 + 10);
        $("#VistorSelectedDlg").dialog("open");
        _VistorSelect_Reload();
    }



    var SelectEmpolyeeCallBack;


    function removeUser(target) {

        var id = $(target).attr("id").substring(3);
        var $jqgrid = $('#VistorSelect_VistorTable');
        $jqgrid.jqGrid('resetSelection', id, false);
        var ary = [];
        ary.push(id);
        ModifySelectVistor(ary, false);

    }

    function ModifySelectVistor(aRowids, status) {

        var $jqgrid = $('#VistorSelect_VistorTable');
        if (status) {//勾上

            $.each(aRowids, function (index, value) {
                var rowdata = $jqgrid.jqGrid('getRowData', value);

                if ($("#li_" + value).length == 0) {

                    $("<li class='selectlistli' onclick='removeUser(this);' id='li_" + value + "'><div class='close-icon'></div> " + "<div class='tomit info'>" + rowdata['name'] + "</div></li>").appendTo($("#VistorSelect_hasselectlistul"));
                }


                var bexist = false;

                for (var i = 0; i < selectVistor_Del.length; ++i) {
                    if (selectVistor_Del[i]["idVistor"] == value) {
                        bexist = true;
                        selectVistor_Del.splice(i, 1);
                        break;
                    }
                }

                if (!bexist) {
                    bexist = false;
                    for (var i = 0; i < selectVistor_Add.length; ++i) {
                        if (selectVistor_Add[i]["idVistor"] == value) {
                            bexist = true;

                            break;
                        }
                    }

                    for (var i = 0; i < g_selectVistorInitData.length; ++i) {
                        if (g_selectVistorInitData[i] == value) {
                            bexist = true;

                            break;
                        }
                    }
                    if (!bexist) {




                        selectVistor_Add.push(rowdata);
                    }
                }
            }
            );
        }
        else { //取消勾上
            $.each(aRowids, function (index, value) {

                $('#li_' + value).remove();
                var bexist = false;
                for (var i = 0; i < selectVistor_Add.length; ++i) {
                    if (selectVistor_Add[i]["id"] == value) {
                        selectVistor_Add.splice(i, 1);
                        bexist = true;
                        break;
                    }
                }

                if (!bexist) {

                    var bexist = false;

                    for (var i = 0; i < selectVistor_Del.length; ++i) {


                        if (selectVistor_Del[i]["id"] == value) {

                            bexist = true;
                            break;
                        }
                    }


                    if (!bexist) {


                         
                        selectVistor_Del.push({
                        "id":value
                        
                        });



                    }
                }

            });

        }
       
    }

    function SelectVistor_OK() {

        if (g_selectemploeeismult) {

             

            for (var i = 0; i < selectVistor_Del.length; ++i) {

                for (var j = 0; j < g_selectVistorInitData.length; ++j) {

                    if (selectVistor_Del[i]["id"] == g_selectVistorInitData[j]) {

                        g_selectVistorInitData.splice(j, 1);
                        g_selectVistorInitNameData.splice(j, 1);
                        
                         {
                            g_selectVistorInitCodeData.splice(j, 1);
                        }
                    }

                }


            }
            

            for (var i = 0; i < selectVistor_Add.length; ++i) {
                var bexist = false;
              
                for (var j = 0; j < g_selectVistorInitData.length; ++j) {

                    if (selectVistor_Add[i]["id"] == g_selectVistorInitData[j]) {
                        bexist = true;
                        break;
                    }

                }

                if (!bexist) {
                   
                    g_selectVistorInitData.push(selectVistor_Add[i]["id"]);  
                    g_selectVistorInitNameData.push(selectVistor_Add[i]["name"]);
                  
              {  
                        g_selectVistorInitCodeData.push(selectVistor_Add[i]["code"]);
                    }
                   
                }
            }

            
       
            var selects = [];
            
            
            for(var i =0; i<g_selectVistorInitData.length; ++i)
            	{
            	selects.push({"id":g_selectVistorInitData[i],
            		"name":g_selectVistorInitNameData[i] 
            		
            		
            	})
            	
            	
            	}
            
            
             
            SelectEmpolyeeCallBack(selects
             , selectVistor_Add, selectVistor_Del);
        

        }
        else {//单选

            if (selectVistor_Add.length == 0) {


                selectVistor_Add.push({ "id": "", "code": "", "name": "",  "dep": "", "depid": "" });
            }
            SelectEmpolyeeCallBack(selectVistor_Add[0]);

        }

        $("#VistorSelectedDlg").dialog("close");


    }
    
    function SelectVistor_Init() {

        $("#VistorSelectedDlg").dialog({
            closeText: ""+getLanguage("0000_close")+"",
            autoOpen: false,
            closeText: ""+getLanguage("0000_close")+"",
            width: getClientWidth() - 400,

            modal: true,
            appendTo: "form",
            resizable: true,
            open: function (event, ui) {
                if (selectVistor_bfistopen) {
                    _VistorSelect_resizedlg(event.target.clientHeight);
                    selectVistor_bfistopen = false;
                }



            },
            resize: function (event, ui) {

                _VistorSelect_resizedlg(ui.size.height);

            },
            //show: 'fade',
            ////hide: 'fade',
            buttons:
            	[{
                    text: ""+getLanguage("0000_ok")+"",
                    "class": "btn btn-primary btn-minier",
                    click: function () {
                        
                        SelectVistor_OK();

                    }
                },{
                    text: ""+getLanguage("0000_cancle")+"",
                    "class": "btn btn-default btn-minier",
                    click: function () {
                        $(this).dialog("close");
                    }
                }],
            close: function () {

            }
        });


        $("#VistorSelect_Search").click(function () {
        	_VistorSelect_Reload();
        });

        $("#VistorSelect_Clear").click(function () {
            $("#VistorSelect_Name").val('')
        	_VistorSelect_Reload();
        });


        $('#VistorSelect_VistorTable').jqGrid({
            loadError: function () { parent.reload(); },
            width: 570,
            height: getClientHeight() - 400,
            url:   '/mainFrame/Organize/queryEmployee'  ,
   	         datatype: 'local',
            mtype: 'post',
            postData: {
                "querycolumn": JSON.stringify(['id', 'name',  'code',   'dep','depid' ]), 
                "idcolumn": "id",
                "fromVisitor" : 'isVisitor'
            },
            
            
            colNames:[ 'ID',''+getLanguage('2001_16')+'',''+getLanguage('4000_43')+'', ''+getLanguage('auto_637')+'',''+getLanguage('auto_637')+'id' ],
            colModel:[
                
                {name:'id',  width:60,hidden:true, sorttype:"int", editable: true},
                {name:'name',  width:100  }, 
                {name:'code',  width:100 },
            
                {name:'dep',  width:100 },
                {name:'depid',hidden:true,  width:100 },
                ], 
                
            pager: '#VistorSelect_VistorTable_nav',
            rowNum:100,
			rowList:[100,200,300,500,1000,2000],
            viewrecords: true,
            multiselect: true,

            rownumbers: true,
            sortname: "code",
            sortorder: "asc",

            beforeSelectRow: function (rowid, e) {//不允许选择


                if (!g_selectemploeeismult) {

                    selectVistor_Add = [];
                    selectVistor_Del = [];
                    $('#VistorSelect_VistorTable').jqGrid('resetSelection');
                }

                return true;

            },

            ondblClickRow: function (rowid, irow, iCol, e) {
                if (!g_selectemploeeismult) {
                    SelectVistor_OK();
                }
                //$("#edit_arrangementtable").trigger('click');
            },
            gridComplete: function (pgButton) {


                var $jqgrid = $('#VistorSelect_VistorTable');

               
                $.each(g_selectVistorInitData, function (index, value) {

                    $jqgrid.jqGrid('setSelection', value, false);
                });



                $.each(selectVistor_Del, function (index, tvalue) {

                    $jqgrid.jqGrid('resetSelection', tvalue["id"], false);

                });

                $.each(selectVistor_Add, function (index, tvalue) {

                    $jqgrid.jqGrid('setSelection', tvalue["id"], false);

                });


            },
            onSelectAll: function (aRowids, status) {
                ModifySelectVistor(aRowids, status);
            },
            onSelectRow: function (id, status) {
                var aRowids = [];
                aRowids.push(id);
                ModifySelectVistor(aRowids, status);
            },

            loadComplete: function () {
            }
        });
        $("#VistorSelect_VistorTable").jqGrid('navGrid', "#VistorSelect_VistorTable_nav", { edit: false, add: false, del: false, search: false });
        setJqgridWidthAutoAttr("VistorSelect_VistorTable", "VistorSelect_VistorTable_nav", "100%");

        $("#gbox_VistorSelect_VistorTable").css("margin", "auto");
        $("#gbox_VistorSelect_VistorTable").css("width", "98%");

        var t = $("#comInfo_comTree")
		    .jstree({
		        "json_data":
            {

                "ajax": {
                	"type" : "post",
                	"url" : "/mainFrame/Organize/queryDepartment",
                    "dataType": "json",
                    "data": { "filter": "all",  "fromVisitor" : 'isVisitor',"token":sGet("token")},
                    "success": function (data) { }
                }
            },
		        "themes":
            {
                "theme": "apple"
            },
		        "plugins": ["themes", "json_data", "ui"]
		    }).bind("select_node.jstree", function () {


		        var oSelectNode = $("#comInfo_comTree").jstree("get_selected");

		        if (selectVistor_lastFilter_Type != filtetype || selectVistor_lastFilter_comID != $(oSelectNode).data("id")) {
		            selectVistor_lastFilter_Type = filtetype;
		            selectVistor_lastFilter_comID = $(oSelectNode).data("id");

		            var $jqgrid = $('#VistorSelect_VistorTable');
		            $jqgrid.jqGrid("clearGridData");

		            $jqgrid.jqGrid('appendPostData', { "Filter_DepID": selectVistor_lastFilter_comID });
		            $jqgrid.jqGrid('appendPostData', { "Filter_Type": selectVistor_lastFilter_Type });
		            $jqgrid.jqGrid('appendPostData', { "operex": "" });

		            $jqgrid.jqGrid('setGridParam', { datatype: 'json' }).trigger('reloadGrid');
		        }


		    }).bind("change_state.jstree", function () { }).bind("load_node.jstree", function (e, data) { data.inst.open_all(-1); });;
    }


    function _VistorSelect_resizedlg(height) {

    	
        $(".ui-jqgrid-bdiv", "#gview_VistorSelect_VistorTable").css("height", height - 190);
        $("#VistorSelectedDlg_cominfo").height($("#VistorSelectedDlg_Vistorinfo").innerHeight() - 16-5);


        $("#VistorSelect_hasselectlist").height($("#VistorSelectedDlg_cominfofield").height());

        $("#VistorSelectedDlg_Vistorinfo").height($("#VistorSelectedDlg_cominfofield").height());



    }
    var selectVistor_bfistopen = true;


    function _VistorSelect_Reload()
    {
    	  var $jqgrid = $('#VistorSelect_VistorTable');
          $jqgrid.jqGrid("clearGridData");

          $jqgrid.jqGrid('appendPostData', {   "Filter_Type": filtetype, "name": $("#VistorSelect_Name").val() });
          $jqgrid.jqGrid('setGridParam', { datatype: 'json' }).trigger('reloadGrid');

    }



</script>


