<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<script src="/mainFrame/commonResource/js/jstree/jquery.jstree.js"></script>

 <div id="nextemployee" style="display:none">
    <table id="nextemployeeTable"></table>

    <div id="nextemployeeTable_nav">
    </div>


</div>
 
 

 <script type="text/javascript" language="javascript">
var isnextemployeeTableInit = false;

function openNextSetDlgInner(data) {
    
    if (!isnextemployeeTableInit) {

        isnextemployeeTableInit = true;
        $("#nextemployeeTable").jqGrid({loadError:function(){parent.reload();},
            datatype: "local",
            width: 470,

            pager: "#nextemployeeTable_nav",
            rownumbers: true,
            mtype: 'post',
            postData: { "querycolumn": JSON.stringify(['id', 'name', 'dep', 'quarters', 'quartersID', 'time']), "idcolumn": "id" },
            colNames: [''+getLanguage('auto_2693')+'', ''+getLanguage('2001_16')+'', ''+getLanguage('2001_10')+'', ''+getLanguage('3000_38')+'', ''+getLanguage('auto_1549')+'', ''+getLanguage('auto_2694')+'('+getLanguage('auto_2695')+')'],
            colModel: [
                    { name: 'id', index: 'id',   sorttype: "text", hidden: true, hidedlg: true },
                    { name: 'name', index: 'name',   sorttype: "text" },
                    { name: 'dep', index: 'dep',   sorttype: "text" },
                    { name: 'quarters', index: 'quarters',   sorttype: "text" },
                    { name: 'quartersID', index: 'quartersID',   sorttype: "text", hidden: true, hidedlg: true },
                    { name: 'time', index: 'time', sorttype: "text",   hidden: false }
            ],
            multiselect: false,
            viewrecords: false,
            sortname: "quarters",
            sortorder: "asc",
            rowList: [], rowNum: 99999999,
            pgbuttons: false,
            pginput: false
        });




        $("#nextemployeeTable").jqGrid('navGrid', "#nextemployeeTable_nav", {
            edit: false, add: false, del: false,search: false, refresh : false,
        });

        $("#gbox_nextemployeeTable").css("margin", "auto");
        $("#nextemployee").dialog({closeText:""+getLanguage("0000_close")+"",
            autoOpen: false,
            closed: true,
            appendTo: "form",
            title: ""+getLanguage("auto_2696")+"",
            draggable: true,
            resizeable: true,
            modal: true,
            width: 500,
            closeText: ""+getLanguage("0000_close")+"",
            buttons:[

              
 {
                    text: ""+getLanguage("0000_close")+"",
                    "class": "btn btn-default btn-minier",
                    click: function () {
                        $(this).dialog("close");

                        
                    }
                }



            ]
        });
    }
     

    // if ( data == null||
    // data.length == 0) {
    //     OpenMsgDlg( ""+getLanguage("auto_1218")+"");
    //     return;
    // }

    if ( data == null) {
        data=[];
    }

    if( !$.isArray(data)){
        data=JSON.parse(data);
    }

    $('#nextemployeeTable').jqGrid("clearGridData");


    $.each(data, function (index, value) {
        $('#nextemployeeTable').jqGrid("addRowData", value["id"], value);
    });


    $("#nextemployee").dialog("open");
}

</script>
 
