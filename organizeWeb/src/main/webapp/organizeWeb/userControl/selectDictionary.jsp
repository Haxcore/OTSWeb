<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<style>
    .selectlistli_Dict{
        display: flex;
    }
</style>

<form>
<div id="DictionarySelectedDlg" title="<spring:message code='auto_616'/>" class="diF" style="display:none">
    <div id="DictionarySelectedDlg_infofield" style="float: left;height:100%; width:210px ; overflow:auto">
        <div style="height:100%; width:97% ;margin:0px;padding:0px ; border-bottom-width:0px; border-right-width:0px; display: flex;flex-direction: column">
            <legend><spring:message code="c_0003"/></legend>
            <div id="DictionarySelectedDlg_Maininfo" style="overflow:auto; flex:1;">
                <div id="Dict_Tree">
                </div>
                
            </div>
        </div>
    </div>
    <div id="DictionarySelectedDlg_midelinfo" style="height:100%;padding:0px; border-left-width:0px; border-bottom-width:0px">
        <legend><spring:message code="auto_679"/></legend>

        <table id="DictionarySelect_Table"></table>
        <div id="DictionarySelect_Table_nav"></div>
    </div>
    <div id="DictionarySelect_hasselectlist" style=" width:120px;height:100%; padding:0px; overflow:auto; top:6px; margin-left: 10px;flex: 1;display: flex; flex-direction: column">
        <legend><spring:message code="auto_1608"/></legend>
        <ul id="DictionarySelect_hasselectlistul" style="flex: 1;overflow: auto;"></ul>
    </div>
</div>
</form>




<script type="text/javascript" language="javascript">


    var filtetype_Dict = null;
    var selectDictionary_lastFilter_Type = null;
    var selectDictionary_lastFilter_DepID = null;
    var has_SelectDictionary_Init = false;

    var selectDictionary_Add = [];
    var selectDictionary_Del = [];

    var g_ismult_Dict = false;
    var g_param_Dict = '';
    var g_InitData_Dict = null;
    var g_InitNameData_Dict = null;
    var g_DictionarySelect_lasetselect = false;

    function resetValidator_Dict() {
		validateInit.resetForm();
		var errorDomArr = $(".has-error");
		errorDomArr.each(function() {
			$(this).removeClass("has-error");
		})
    }
    

    function OpenselecteDictionaryInner (CallbackDict, data_Dict, multiselect_Dict, InitIDData_Dict, InitNameData_Dict,titleName_Dict,_p) {
        console.log('打开数据字典选择',data_Dict, multiselect_Dict, InitIDData_Dict, InitNameData_Dict,_p);
        

        g_param_Dict = _p
        resetValidator_Dict();

        if (typeof (multiselect_Dict) == 'undefined') {
            multiselect_Dict = true;
        }
        else if (!multiselect_Dict) {

            InitIDData_Dict = [];
            InitNameData_Dict = [];
        }



        if (typeof (InitIDData_Dict) == 'undefined') {
            InitIDData_Dict = [];
            InitNameData_Dict = [];
        }

         

        if (InitIDData_Dict.length == 1) {
            if (InitIDData_Dict[0] == "") {
                InitIDData_Dict = [];
                InitNameData_Dict = [];
            }

        } if (InitIDData_Dict.length == 0) {
            InitIDData_Dict = [];
            InitNameData_Dict = [];
        }

        
        g_InitData_Dict = InitIDData_Dict;
        g_InitNameData_Dict = InitNameData_Dict;


        var $ul = $("#DictionarySelect_hasselectlistul");
        $ul.html("");
        for (var i = 0; i < g_InitData_Dict.length; ++i) {
            $("<li class='selectlistli_Dict' onclick='removeDict(this);' id='Dict_li_" + g_InitData_Dict[i] + "'><div class='close-icon'></div> " + "<div class='tomit info'>" + g_InitNameData_Dict[i] + "</div></li>").appendTo($ul);

        }

        
        var $jqgrid = $('#DictionarySelect_Table');



        SelectDictionary_Init(g_param_Dict);
        has_SelectDictionary_Init = true;
        selectDictionary_lastFilter_DepID =null
        $("#Dict_Tree").jstree("deselect_all", true);

        $jqgrid.jqGrid('resetSelection');


        $.each(g_InitData_Dict, function (index, value) {

            $jqgrid.jqGrid('setSelection', value, false);
        });
        selectDictionary_Add = [];
        selectDictionary_Del = [];

        filtetype_Dict = data_Dict;
        SelectDictionaryCallBack = CallbackDict;
        g_ismult_Dict = multiselect_Dict;

        if (multiselect_Dict) {
              $('#DictionarySelect_Table').jqGrid('showCol', 'cb'); 
              $("#gview_DictionarySelect_Table .cbox").removeAttr("disabled"); 
              var infowidth = (getClientWidth() - 700 - 210 - 170);
              console.log('infowidth',infowidth);
              $("#DictionarySelectedDlg_midelinfo").css("width", infowidth + "px");
              $('#DictionarySelect_Table').setGridWidth(infowidth * 0.98);
              $("#DictionarySelect_hasselectlist").show();
        }else { 
            $('#DictionarySelect_Table').jqGrid('hideCol', 'cb'); 
            var infowidth = (getClientWidth() - 700 - 210 - 25); 
            $("#DictionarySelectedDlg_midelinfo").css("width", infowidth + "px");
            $('#DictionarySelect_Table').setGridWidth(infowidth * 0.98);
            $("#DictionarySelect_hasselectlist").hide();

        }

        g_DictionarySelect_lasetselect = multiselect_Dict;
        $("#DictionarySelectedDlg").dialog("option", "width", getClientWidth() - 600 + 10);
        $("#DictionarySelectedDlg").dialog("option", "title", titleName_Dict);
        $("#DictionarySelectedDlg").dialog("open");
        $("#DictionarySelectedDlg .filterCell").val('');

        _DictionarySelect_Reload(g_param_Dict); 
    }



  
    var SelectDictionaryCallBack;


    function removeDict(target) {

        var id = $(target).attr("id").substring(3);
        var $jqgrid = $('#DictionarySelect_Table');
        $jqgrid.jqGrid('resetSelection', id, false);
        var ary = [];
        ary.push(id);
        ModifySelectDict(ary, false);

    }

    function ModifySelectDict(aRowids, status) {

        var $jqgrid = $('#DictionarySelect_Table');
        if (status) {//勾上

            $.each(aRowids, function (index, value) {
                var rowdata = $jqgrid.jqGrid('getRowData', value);

                if ($("#Dict_li_" + value).length == 0) {

                    $("<li class='selectlistli_Dict' onclick='removeDict(this);' id='Dict_li_" + value + "'><div class='close-icon'></div> " + "<div class='tomit info'>" + rowdata['name'] + "</div></li>").appendTo($("#DictionarySelect_hasselectlistul"));
                }


                var bexist_Dict = false;

                for (var i = 0; i < selectDictionary_Del.length; ++i) {
                    if (selectDictionary_Del[i]["idDict"] == value) {
                        bexist_Dict = true;
                        selectDictionary_Del.splice(i, 1);
                        break;
                    }
                }

                if (!bexist_Dict) {
                    bexist_Dict = false;
                    for (var i = 0; i < selectDictionary_Add.length; ++i) {
                        if (selectDictionary_Add[i]["idDict"] == value) {
                            bexist_Dict = true;

                            break;
                        }
                    }

                    for (var i = 0; i < g_InitData_Dict.length; ++i) {
                        if (g_InitData_Dict[i] == value) {
                            bexist_Dict = true;

                            break;
                        }
                    }
                    if (!bexist_Dict) {




                        selectDictionary_Add.push(rowdata);
                    }
                }
            }
            );
        }
        else { //取消勾上
            $.each(aRowids, function (index, value) {

                $('#Dict_li_' + value).remove();
                var bexist_Dict = false;
                for (var i = 0; i < selectDictionary_Add.length; ++i) {
                    if (selectDictionary_Add[i]["id"] == value) {
                        selectDictionary_Add.splice(i, 1);
                        bexist_Dict = true;
                        break;
                    }
                }

                if (!bexist_Dict) {

                    var bexist_Dict = false;

                    for (var i = 0; i < selectDictionary_Del.length; ++i) {


                        if (selectDictionary_Del[i]["id"] == value) {

                            bexist_Dict = true;
                            break;
                        }
                    }


                    if (!bexist_Dict) {


                         
                        selectDictionary_Del.push({
                        "id":value
                        
                        });



                    }
                }

            });

        }
       
    }

    function SelectDict_OK() {

        if (g_ismult_Dict) {
            if(selectDictionary_Add.length>1000){
                OpenMsgDlg(getLanguage("z_0893"));
                return;
            }
            for (var i = 0; i < selectDictionary_Del.length; ++i) {

                for (var j = 0; j < g_InitData_Dict.length; ++j) {

                    if (selectDictionary_Del[i]["id"] == g_InitData_Dict[j]) {

                        g_InitData_Dict.splice(j, 1);
                        g_InitNameData_Dict.splice(j, 1);
                    }
                }
            }
            for (var i = 0; i < selectDictionary_Add.length; ++i) {
                var bexist_Dict = false;
                for (var j = 0; j < g_InitData_Dict.length; ++j) {
                    if (selectDictionary_Add[i]["id"] == g_InitData_Dict[j]) {
                        bexist_Dict = true;
                        break;
                    }
                }
                if (!bexist_Dict) {
                    g_InitData_Dict.push(selectDictionary_Add[i]["id"]);
                    g_InitNameData_Dict.push(selectDictionary_Add[i]["name"]);
                }
            }
            var selects = [];
            for (var i = 0; i < g_InitData_Dict.length; ++i) {

                selects.push({"id": g_InitData_Dict[i], "name": g_InitNameData_Dict[i] })
            }
            SelectDictionaryCallBack(selects, selectDictionary_Add, selectDictionary_Del);
        }
        else {//单选

            if (selectDictionary_Add.length == 0) {


                selectDictionary_Add.push({ "id": "", "code": "", "name": "", "quarters": "", "dep": "", "depid": "" });
            }
            if(g_param_Dict.needAll){
                PostRequest('/mainFrame/CommonResource/getParentNode',function (data) {
                    SelectDictionaryCallBack(data);

                }, {"token":sGet("token"), id:selectDictionary_Add[0].id});
            }else{
                SelectDictionaryCallBack(selectDictionary_Add[0]);
                
            }

        }
        
        $("#DictionarySelectedDlg").dialog("close");
    }
    function SelectDictionary_Init(_param) {

        $("#DictionarySelectedDlg").dialog({
            closeText: ""+getLanguage("0000_close")+"",
            autoOpen: false,
            closeText: ""+getLanguage("0000_close")+"",
            width: getClientWidth() - 400,
            height: getClientHeight() - 180,
            modal: true,
            appendTo: "form",
            resizable: false,
            open: function (event, ui) {
                if (selectDict_bfistopen) {
                    selectDict_bfistopen = false;
                }
            },
            buttons:
            	[

                    {
                        text: ""+getLanguage("0000_ok")+"",
                        "class": "btn btn-primary btn-minier",
                        click: function () {
                            
                        	  SelectDict_OK();

                        }
                    },
                    {
                        text: ""+getLanguage("0000_cancle")+"",
                        "class": "btn btn-default btn-minier",
                        click: function () {
                            $(this).dialog("close");
                        }
                    }
                ]


        ,
            close: function () {

            }
        });

        



        $('#DictionarySelect_Table').jqGrid({
            loadError: function () { parent.reload(); },
            width: 570,
            height: getClientHeight() - 460,
            url:   '/mainFrame/CommonResource/queryDataDictionnaryItems'  ,
 	        datatype: 'local',
            mtype: 'post',
            postData: {
                "querycolumn": JSON.stringify(['id', 'name',  'system',   'systemtext','Des',
                'quarters' ]), "idcolumn": "id"
            },
            
            
            colNames:[ 'ID',getLanguage('4000_16'),getLanguage('auto_2648'), getLanguage('auto_2648'),getLanguage('remark')],
            colModel:[
                {name:'id',  width:60,hidden:true, sorttype:"int", editable: true},
                {name:'name',  width:200  }, 
                {name:'system',  width:100 ,hidden:true,},
                {name:'systemtext',  width:100 },
                {name:'Des',hidden:true,  width:100 },
            ], 
            
            pager: '#DictionarySelect_Table_nav',
            rowNum:100,
			rowList:[30,50,100,200],
            viewrecords: true,
            multiselect: true,

            rownumbers: true,
            sortname: "code",
            sortorder: "asc",

            beforeSelectRow: function (rowid, e) {//不允许选择


                if (!g_ismult_Dict) {

                    selectDictionary_Add = [];
                    selectDictionary_Del = [];
                    $('#DictionarySelect_Table').jqGrid('resetSelection');
                }

                return true;

            },

            ondblClickRow: function (rowid, irow, iCol, e) {
                if (!g_ismult_Dict) {
                    SelectDict_OK();
                }
                //$("#edit_arrangementtable").trigger('click');
            },
            gridComplete: function (pgButton) {


                var $jqgrid = $('#DictionarySelect_Table');

               
                $.each(g_InitData_Dict, function (index, value) {

                    $jqgrid.jqGrid('setSelection', value, false);
                });



                $.each(selectDictionary_Del, function (index, tvalue) {

                    $jqgrid.jqGrid('resetSelection', tvalue["id"], false);

                });

                $.each(selectDictionary_Add, function (index, tvalue) {

                    $jqgrid.jqGrid('setSelection', tvalue["id"], false);

                });


            },
            onSelectAll: function (aRowids, status) {
                ModifySelectDict(aRowids, status);
            },
            onSelectRow: function (id, status) {
                var aRowids = [];
                aRowids.push(id);
                ModifySelectDict(aRowids, status);
            },

            loadComplete: function () {
            }
        });
        $("#DictionarySelect_Table").jqGrid('navGrid', "#DictionarySelect_Table_nav", { edit: false, add: false, del: false, search: false });
        setJqgridWidthAutoAttr("DictionarySelect_Table", "DictionarySelect_Table_nav", "100%");

        $("#gbox_DictionarySelect_Table").css("margin", "auto");
        $("#gbox_DictionarySelect_Table").css("width", "98%");

        var t = $("#Dict_Tree")
		    .jstree({
		        "json_data":
            {

                "ajax": {
                	"type" : "post",
                	"url" : "/mainFrame/CommonResource/queryDataDictionnaryTree",
                    "dataType": "json",
                    "data": { "parentId":_param.parentId,"token":sGet("token") },
                    "success": function (data) { }
                }
            },
		        "themes":
            {
                "theme": "apple"
            },
		        "plugins": ["themes", "json_data", "ui"]
		    }).bind("select_node.jstree", function () {


		        var oSelectNode = $("#Dict_Tree").jstree("get_selected");

		        if (selectDictionary_lastFilter_Type != filtetype_Dict || selectDictionary_lastFilter_DepID != $(oSelectNode).data("id")) {
		            selectDictionary_lastFilter_Type = filtetype_Dict;
                    selectDictionary_lastFilter_DepID = $(oSelectNode).data("id");

                    localStorage.setItem('selectDictionary_lastFilter_DepID',selectDictionary_lastFilter_DepID)

		            var $jqgrid = $('#DictionarySelect_Table');
		            $jqgrid.jqGrid("clearGridData");

		            $jqgrid.jqGrid('appendPostData', { "id": selectDictionary_lastFilter_DepID });

		            $jqgrid.jqGrid('setGridParam', { datatype: 'json' }).trigger('reloadGrid');
		        }


		    }).bind("change_state.jstree", function () { }).bind("load_node.jstree", function (e, data) { data.inst.open_all(-1); });;
    }


    var selectDict_bfistopen = true;


    function _DictionarySelect_Reload(_param)
    {
    	var $jqgrid = $('#DictionarySelect_Table');
        $jqgrid.jqGrid("clearGridData");

        let paramId =  null
        paramId = selectDictionary_lastFilter_DepID
        
        $jqgrid.jqGrid('appendPostData', { 'id':_param.parentId });

        $jqgrid.jqGrid('setGridParam', { datatype: 'json' }).trigger('reloadGrid');

    }



</script>


