<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
  


<div id="EmployeeSelectedDlg" title="<spring:message code='auto_616'/>" class="diF" style="display:none">
    <div id="EmployeeSelectedDlg_depinfofield" style="float: left;height:100%; width:210px ; overflow:auto">
        <div style="height:100%; width:97% ;margin:0px;padding:0px ; border-bottom-width:0px; border-right-width:0px; display: flex;flex-direction: column">
            <legend><spring:message code="auto_1606"/></legend>
            <div id="EmployeeSelectedDlg_depinfo" style="overflow:auto; flex:1;">
                <div id="DepInfo_DepTree">
                </div>
                
            </div>
        </div>
    </div>
    <div id="EmployeeSelectedDlg_employeeinfo" style="height:100%;padding:0px; border-left-width:0px; border-bottom-width:0px">
        <legend><spring:message code="auto_1607"/></legend>
        <div style="margin-left:10px;">
            <span><spring:message code="2001_16"/>:</span><input id="EmployeeSelect_Name" class="TextBoxStyle" type="text" />
 			<span><spring:message code="3000_38"/>:</span><input id="EmployeeSelect_quarters" readonly="readonly" placeholder="<spring:message code='0000_clickselect'/>" class="TextBoxStyle" type="text" />		
			<input id="EmployeeSelect_quartersid" placeholder="<spring:message code='0000_clickselect'/>" class="TextBoxStyle" type="hidden" /> 
			<span><spring:message code="auto_1573"/></span>
			<select type="text" id="EmployeeSelect_fstate"  class="filter_cell_select " >
				<option value="-1" ><spring:message code="auto_1263"/></option>
				<option value="1" selected="selected"><spring:message code="1000_incumbency"/></option>
				<option value="2"><spring:message code="1000_dimission"/></option>
			</select>
		   <input type="button"     class= "btn btn-primary btn-minier" id="EmployeeSelect_Search" value="<spring:message code='0000_query'/>" />
		  <input type="button"     class= "btn btn-primary btn-minier" id="EmployeeSelect_clear" value="<spring:message code='0000_clear'/>" />
        </div>
        <table id="EmployeeSelect_EmployeeTable"></table>
        <div id="EmployeeSelect_EmployeeTable_nav"></div>
    </div>
    <div id="EmployeeSelect_hasselectlist" style=" width:120px;height:100%; padding:0px; overflow:auto; top:6px; margin-left: 10px;flex: 1;display: flex; flex-direction: column">
        <legend><spring:message code="auto_1608"/></legend>
        <ul id="EmployeeSelect_hasselectlistul" style="flex: 1;overflow: auto;"></ul>
    </div>
</div>
<script type="text/javascript" language="javascript">


    var filtetype = null;
    var authType = null;
    var employeeSelectDlg = null;
    var selectEmployee_lastFilter_Type = null;
    var selectEmployee_lastFilter_DepID = null;
    var current_pageName;//当前页面
    var last_pageName;//上一个页面
    var has_SelectEmployee_Init = false;


    var selectEmployee_Add = [];
    var selectEmployee_Del = [];


    var g_selectemploeeismult = false;
    var g_selectemployeeInitData = null;
    var g_selectemployeeInitNameData = null;
    var g_selectemployeeInitCodeData = null;
    var g_EmployeeSelect_lasetselect = false;
    function resetValidator() {
		validateInit.resetForm();
		var errorDomArr = $(".has-error");
		errorDomArr.each(function() {
			$(this).removeClass("has-error");
		})
    }
    

    function OpenselecteEmployeeInner(Callback, data, bmultiselect, InitIDData, InitNameData, InitCodeData,InitAuthType) {
        
        
        last_pageName = localStorage.getItem('_selectEmployee_lastPage');
        current_pageName = g_RouteVue.data[g_RouteVue.data.length-1].title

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
        if(typeof(InitAuthType)== 'undefined'){
        	InitAuthType="";
        }
        
        g_selectemployeeInitData = InitIDData;
        g_selectemployeeInitNameData = InitNameData;
         
        g_selectemployeeInitCodeData = InitCodeData;

        var $ul = $("#EmployeeSelect_hasselectlistul");
        $ul.html("");
        for (var i = 0; i < g_selectemployeeInitData.length; ++i) {
            $("<li class='selectlistli' onclick='removeUser(this);' id='li_" + g_selectemployeeInitData[i] + "'><div class='close-icon'></div> " + "<div class='tomit info'>" + g_selectemployeeInitNameData[i] + "</div></li>").appendTo($ul);

        }

        
        var $jqgrid = $('#EmployeeSelect_EmployeeTable');

        if (current_pageName !== last_pageName || !has_SelectEmployee_Init) {//每切换一次页面初始化一次

            SelectEmployee_Init();
            has_SelectEmployee_Init = true;
            selectEmployee_lastFilter_DepID =null
            $("#DepInfo_DepTree").jstree("deselect_all", true);

        }else{
            if(InitIDData?.length <= 0){
                $jqgrid.jqGrid('appendPostData', { "Filter_DepID": null });
                $("#DepInfo_DepTree").jstree("deselect_all", true);
            }else{
                selectEmployee_lastFilter_DepID = localStorage.getItem('selectEmployee_lastFilter_DepID') ;
                $jqgrid.jqGrid('appendPostData', { "Filter_DepID": selectEmployee_lastFilter_DepID });
            }
            $("#DepInfo_DepTree").jstree("refresh", -1);

        }
        $jqgrid.jqGrid('resetSelection');


        $.each(g_selectemployeeInitData, function (index, value) {

            $jqgrid.jqGrid('setSelection', value, false);
        });
        selectEmployee_Add = [];
        selectEmployee_Del = [];

        filtetype = data;
        SelectEmpolyeeCallBack = Callback;
        g_selectemploeeismult = bmultiselect;
        authType=InitAuthType;
        if (bmultiselect) {
              $('#EmployeeSelect_EmployeeTable').jqGrid('showCol', 'cb'); 
              $("#gview_EmployeeSelect_EmployeeTable .cbox").removeAttr("disabled"); 
              var infowidth = (getClientWidth() - 400 - 210 - 170);
              $("#EmployeeSelectedDlg_employeeinfo").css("width", infowidth + "px");
              $('#EmployeeSelect_EmployeeTable').setGridWidth(infowidth * 0.98);
              $("#EmployeeSelect_hasselectlist").show();
        }else { 
            $('#EmployeeSelect_EmployeeTable').jqGrid('hideCol', 'cb'); 
            var infowidth = (getClientWidth() - 400 - 210 - 25); 
            $("#EmployeeSelectedDlg_employeeinfo").css("width", infowidth + "px");
            $('#EmployeeSelect_EmployeeTable').setGridWidth(infowidth * 0.98);
            $("#EmployeeSelect_hasselectlist").hide();

        }

        g_EmployeeSelect_lasetselect = bmultiselect;
        employeeSelectDlg.dialog("option", "width", getClientWidth() - 400 + 10);
        employeeSelectDlg.dialog("open");
        $("#EmployeeSelectedDlg .filterCell").val('');
     
        $("#EmployeeSelect_quarters").val("");
        $("#EmployeeSelect_quartersid").val("");
        $("#EmployeeSelect_Name").val("");
        $("#EmployeeSelect_fstate").val("1");
        

        

        _EmployeeSelect_Reload();
        localStorage.setItem('_selectEmployee_lastPage',current_pageName)
    }



  
    var SelectEmpolyeeCallBack;


    function removeUser(target) {

        var id = $(target).attr("id").substring(3);
        var $jqgrid = $('#EmployeeSelect_EmployeeTable');
        $jqgrid.jqGrid('resetSelection', id, false);
        var ary = [];
        ary.push(id);
        ModifySelectEmployee(ary, false);

    }

    function ModifySelectEmployee(aRowids, status) {

        var $jqgrid = $('#EmployeeSelect_EmployeeTable');
        if (status) {//勾上

            $.each(aRowids, function (index, value) {
                var rowdata = $jqgrid.jqGrid('getRowData', value);

                if ($("#li_" + value).length == 0) {

                    $("<li class='selectlistli' onclick='removeUser(this);' id='li_" + value + "'><div class='close-icon'></div> " + "<div class='tomit info'>" + rowdata['name'] + "</div></li>").appendTo($("#EmployeeSelect_hasselectlistul"));
                }


                var bexist = false;

                for (var i = 0; i < selectEmployee_Del.length; ++i) {
                    if (selectEmployee_Del[i]["idEmployee"] == value) {
                        bexist = true;
                        selectEmployee_Del.splice(i, 1);
                        break;
                    }
                }

                if (!bexist) {
                    bexist = false;
                    for (var i = 0; i < selectEmployee_Add.length; ++i) {
                        if (selectEmployee_Add[i]["idEmployee"] == value) {
                            bexist = true;

                            break;
                        }
                    }

                    for (var i = 0; i < g_selectemployeeInitData.length; ++i) {
                        if (g_selectemployeeInitData[i] == value) {
                            bexist = true;

                            break;
                        }
                    }
                    if (!bexist) {




                        selectEmployee_Add.push(rowdata);
                    }
                }
            }
            );
        }
        else { //取消勾上
            $.each(aRowids, function (index, value) {

                $('#li_' + value).remove();
                var bexist = false;
                for (var i = 0; i < selectEmployee_Add.length; ++i) {
                    if (selectEmployee_Add[i]["id"] == value) {
                        selectEmployee_Add.splice(i, 1);
                        bexist = true;
                        break;
                    }
                }

                if (!bexist) {

                    var bexist = false;

                    for (var i = 0; i < selectEmployee_Del.length; ++i) {


                        if (selectEmployee_Del[i]["id"] == value) {

                            bexist = true;
                            break;
                        }
                    }


                    if (!bexist) {


                         
                        selectEmployee_Del.push({
                        "id":value
                        
                        });



                    }
                }

            });

        }
       
    }

    function SelectEmployee_OK() {

        if (g_selectemploeeismult) {
            if(selectEmployee_Add.length>1000){
                OpenMsgDlg(getLanguage('z_0893'));
                return;
            }
            for (var i = 0; i < selectEmployee_Del.length; ++i) {

                for (var j = 0; j < g_selectemployeeInitData.length; ++j) {

                    if (selectEmployee_Del[i]["id"] == g_selectemployeeInitData[j]) {

                        g_selectemployeeInitData.splice(j, 1);
                        g_selectemployeeInitNameData.splice(j, 1);
                        {
                            g_selectemployeeInitCodeData.splice(j, 1);
                        }
                    }
                }
            }
            for (var i = 0; i < selectEmployee_Add.length; ++i) {
                var bexist = false;
                for (var j = 0; j < g_selectemployeeInitData.length; ++j) {
                    if (selectEmployee_Add[i]["id"] == g_selectemployeeInitData[j]) {
                        bexist = true;
                        break;
                    }
                }
                if (!bexist) {
                    g_selectemployeeInitData.push(selectEmployee_Add[i]["id"]);
                    g_selectemployeeInitNameData.push(selectEmployee_Add[i]["name"]);
                    {
                        g_selectemployeeInitCodeData.push(selectEmployee_Add[i]["code"]);
                    }
                }
            }
            var selects = [];
            for (var i = 0; i < g_selectemployeeInitData.length; ++i) {

                selects.push({"id": g_selectemployeeInitData[i], "name": g_selectemployeeInitNameData[i] })
            }
            SelectEmpolyeeCallBack(selects, selectEmployee_Add, selectEmployee_Del);
        }
        else {//单选

            if (selectEmployee_Add.length == 0) {


                selectEmployee_Add.push({ "id": "", "code": "", "name": "", "quarters": "", "dep": "", "depid": "" });
            }
            SelectEmpolyeeCallBack(selectEmployee_Add[0]);

        }
        employeeSelectDlg.dialog("close");
    }
    function SelectEmployee_Init() {

        employeeSelectDlg = $("#EmployeeSelectedDlg").dialog({
            closeText: ""+getLanguage("0000_close")+"",
            autoOpen: false,
            closeText: ""+getLanguage("0000_close")+"",
            width: getClientWidth() - 400,
            height: getClientHeight() - 180,
            modal: true,
            appendTo: "form",
            resizable: false,
            open: function (event, ui) {
                if (selectEmployee_bfistopen) {
                    _EmployeeSelect_resizedlg(event.target.clientHeight);
                    selectEmployee_bfistopen = false;
                }



            },
            resize: function (event, ui) {

                _EmployeeSelect_resizedlg(ui.size.height);

            },
            buttons:[ {
                        text: ""+getLanguage("0000_ok")+"",
                        "class": "btn btn-primary btn-minier",
                        click: function () {
                            
                        	  SelectEmployee_OK();

                        }
                    },
                    {
                        text: ""+getLanguage("0000_cancle")+"",
                        "class": "btn btn-default btn-minier",
                        click: function () {
                            employeeSelectDlg.dialog("close");
                        }
                    }
                ],
            close: function () {
                employeeSelectDlg.dialog("close");

            }
        });


        $("#EmployeeSelect_Search").button().click(function () {

        	_EmployeeSelect_Reload();
        });
        


        $("#EmployeeSelect_quarters").click(function(){
        	
        	OpenselecteQuarters(function(data) {
        	 
        		$("#EmployeeSelect_quarters").val("");
        		$("#EmployeeSelect_quartersid").val("");
        		
        		$.each(data,function(i,v){
        			if($("#EmployeeSelect_quarters").val( ) == "")
        				{ 
        			$("#EmployeeSelect_quarters").val(v["quartersname"]);
        			$("#EmployeeSelect_quartersid").val(v["id"]);
        				}
        			else
        				{
        				$("#EmployeeSelect_quarters").val($("#EmployeeSelect_quarters").val()+";" + v["quartersname"]);
            			$("#EmployeeSelect_quartersid").val($("#EmployeeSelect_quartersid").val()+";" + v["id"]);
        				}
        			
        		});
        		
        		 
        	},{"isMult":"1"});
        	
        	
        });


        $("#EmployeeSelect_clear").click(function(){
       	 $("#EmployeeSelect_quarters").val("");
            $("#EmployeeSelect_quartersid").val("");
            $("#EmployeeSelect_Name").val("");
            $("#EmployeeSelect_fstate").val("1");
       });

        $('#EmployeeSelect_EmployeeTable').jqGrid({
            loadError: function () { parent.reload(); },
            width: 570,
            height: getClientHeight() - 460,
            url:   '/mainFrame/Organize/queryEmployee'  ,
 	         datatype: 'local',
            mtype: 'post',
            postData: {
                "querycolumn": JSON.stringify(['id', 'name',  'code',   'dep','depid',
                'quarters' ]), "idcolumn": "id"
            },
            
            
		colNames:[ 'ID',''+getLanguage('2001_16')+'',''+getLanguage('4000_43')+'', ''+getLanguage('3000_36')+'',''+getLanguage('3000_36')+'id',''+getLanguage('3000_38')+'' ],
		colModel:[
			 
			{name:'id',  width:60,hidden:true, sorttype:"int", editable: true},
			{name:'name',  width:100  }, 
			{name:'code',  width:100 },
		 
			{name:'dep',  width:100 },
			{name:'depid',hidden:true,  width:100 },
			{name:'quarters',  width:100 }
		], 
            
            pager: '#EmployeeSelect_EmployeeTable_nav',
            rowNum:100,
			rowList:[100,200,300,500,1000,2000],
            viewrecords: true,
            multiselect: true,

            rownumbers: true,
            sortname: "code",
            sortorder: "asc",

            beforeSelectRow: function (rowid, e) {//不允许选择


                if (!g_selectemploeeismult) {

                    selectEmployee_Add = [];
                    selectEmployee_Del = [];
                    $('#EmployeeSelect_EmployeeTable').jqGrid('resetSelection');
                }

                return true;

            },

            ondblClickRow: function (rowid, irow, iCol, e) {
                if (!g_selectemploeeismult) {
                    SelectEmployee_OK();
                }
                //$("#edit_arrangementtable").trigger('click');
            },
            gridComplete: function (pgButton) {


                var $jqgrid = $('#EmployeeSelect_EmployeeTable');

               
                $.each(g_selectemployeeInitData, function (index, value) {

                    $jqgrid.jqGrid('setSelection', value, false);
                });



                $.each(selectEmployee_Del, function (index, tvalue) {

                    $jqgrid.jqGrid('resetSelection', tvalue["id"], false);

                });

                $.each(selectEmployee_Add, function (index, tvalue) {

                    $jqgrid.jqGrid('setSelection', tvalue["id"], false);

                });


            },
            onSelectAll: function (aRowids, status) {
                ModifySelectEmployee(aRowids, status);
            },
            onSelectRow: function (id, status) {
                var aRowids = [];
                aRowids.push(id);
                ModifySelectEmployee(aRowids, status);
            },

            loadComplete: function () {
            }
        });
        $("#EmployeeSelect_EmployeeTable").jqGrid('navGrid', "#EmployeeSelect_EmployeeTable_nav", { edit: false, add: false, del: false, search: false });
        setJqgridWidthAutoAttr("EmployeeSelect_EmployeeTable", "EmployeeSelect_EmployeeTable_nav", "100%");

        $("#gbox_EmployeeSelect_EmployeeTable").css("margin", "auto");
        $("#gbox_EmployeeSelect_EmployeeTable").css("width", "98%");

        var t = $("#DepInfo_DepTree")
		    .jstree({
		        "json_data":
            {

                "ajax": {
                	"type" : "post",
                	"url" : "/mainFrame/Organize/queryDepartment",
                    "dataType": "json",
                    "data": { "filter": "all","token":sGet("token") },
                    "success": function (data) { }
                }
            },
		        "themes":
            {
                "theme": "apple"
            },
		        "plugins": ["themes", "json_data", "ui"]
		    }).bind("select_node.jstree", function () {


		        var oSelectNode = $("#DepInfo_DepTree").jstree("get_selected");

		        if (selectEmployee_lastFilter_Type != filtetype || selectEmployee_lastFilter_DepID != $(oSelectNode).data("id")) {
		            selectEmployee_lastFilter_Type = filtetype;
                    selectEmployee_lastFilter_DepID = $(oSelectNode).data("id");

                    localStorage.setItem('selectEmployee_lastFilter_DepID',selectEmployee_lastFilter_DepID)

		            var $jqgrid = $('#EmployeeSelect_EmployeeTable');
		            $jqgrid.jqGrid("clearGridData");

		            $jqgrid.jqGrid('appendPostData', { "Filter_DepID": selectEmployee_lastFilter_DepID });
		            $jqgrid.jqGrid('appendPostData', { "Filter_Type": selectEmployee_lastFilter_Type });
		            $jqgrid.jqGrid('appendPostData', { "operex": "" });

		            $jqgrid.jqGrid('setGridParam', { datatype: 'json' }).trigger('reloadGrid');
		        }


		    }).bind("change_state.jstree", function () { }).bind("load_node.jstree", function (e, data) { data.inst.open_all(-1); });;
    }


    function _EmployeeSelect_resizedlg(height) {

    	
      //  $(".ui-jqgrid-bdiv", "#gview_EmployeeSelect_EmployeeTable").css("height", height - 190);
      //  $("#EmployeeSelectedDlg_depinfo").height($("#EmployeeSelectedDlg_employeeinfo").innerHeight() - 16-5);


       // $("#EmployeeSelect_hasselectlist").height($("#EmployeeSelectedDlg_depinfofield").height());

        // $("#EmployeeSelectedDlg_employeeinfo").height($("#EmployeeSelectedDlg_depinfofield").height());



    }
    var selectEmployee_bfistopen = true;


    function _EmployeeSelect_Reload()
    {
    	var $jqgrid = $('#EmployeeSelect_EmployeeTable');
        $jqgrid.jqGrid("clearGridData");
        let paramId =  null
        if(g_selectemployeeInitData.length<=0 ||last_pageName !== current_pageName){
            paramId = null
        }else if(last_pageName == current_pageName){
            paramId = selectEmployee_lastFilter_DepID
        }
        
        $jqgrid.jqGrid('appendPostData', {   
            "Filter_Type": filtetype, 
            "Filter_DepID":paramId,
            "name": $("#EmployeeSelect_Name").val() ,
            "quartersid":$("#EmployeeSelect_quartersid").val(),
            "authType":authType,
            "fstate":$("#EmployeeSelect_fstate").val()
        });

        $jqgrid.jqGrid('setGridParam', { datatype: 'json' }).trigger('reloadGrid');

    }



</script>


