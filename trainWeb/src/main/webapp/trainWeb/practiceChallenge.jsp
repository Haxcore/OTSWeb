<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title></title>
<%@ include file="../commonResource/jsp/head.jsp"%>
<style>
    .header{
        display: flex;
        align-items: center;
        margin: 20px 10px;
    }
    .setting{
        display: flex;
        align-items: center;
        margin-right: 20px;
    }
    .settingTab{
        border: 1px solid #dee0e7;
        padding: 5px 10px;
        cursor: pointer;
    }
    .activeTab{
        background: #409eff;
        color: #fff;
    }
    #commonSetting{
        border-top-left-radius: 6px;
        border-bottom-left-radius: 6px;
        border-right-width: 0;
    }
    #specialSetting{
        border-top-right-radius: 6px;
        border-bottom-right-radius: 6px;
    }
	.btnBox .btn{
		margin-right: 5px;
	}
    #add{
        margin-left: 20px;
    }
    .filter{
        margin: 10px;
        display: flex;
        align-items: center;
    }
    .filterNav{
        display: flex;
        align-items: center;
        margin-right: 40px;
    }
    .filterinput{
        width:200px ;
    }
</style>
</head>
<body  style="overflow-x: hidden">
    <div class="header">
        <div class="setting">
            <div class="settingTab" id="commonSetting"><spring:message code="y_0108" /></div>
            <div class="settingTab" id="specialSetting"><spring:message code="y_0109" /></div>
        </div>
        <button  type='button' class="btn btn-add " id="addSetting">
            <spring:message code="y_0031" />
        </button>
    </div>
    <div class="filter">
        <div class="filterNav">
            <div class="filterlabel"><spring:message code='y_0112'/>：</div>
            <input type="text" class="filterinput" id="cname">
        </div>
        <div class="filterNav" id="enameFilter">
            <div class="filterlabel"><spring:message code='y_0110'/>：</div>
            <input type="text" class="filterinput" id="ename">
        </div>
        <div class="filterNav">
            <button  type='button' class="btn btn-add " id="query">
                <spring:message code="0000_query" />
            </button>
            <button  type='button' class="newBtn btn-reset " id="clear" style="margin-left: 15px;">
                <spring:message code="0000_clear" />
            </button>
        </div>
    </div>

    <div id="commonTable">
        <table id="practiceChallenge-table"></table>
        <div id="practiceChallenge-pager"></div>
    </div>
    <div id="specailTable" style="display: none;">
        <table id="specailTable-table"></table>
        <div id="specailTable-pager"></div>
    </div>
	
	
</body>
<script type="text/javascript">
    var acticeTab = ''
    var langStr = getLangCode();
    var specialForm = {
        form:[{
                label:getLanguage('y_0110')+'：',
                key:'questionRepositoryName',
                keyid:'questionRepositoryId',
                type:'openselect',
                readonly:true,
                opentype:'practice',
                required:true,
                requiredMsg:getLanguage('y_0111')+'：',
            },{
                label:getLanguage('y_0112')+'：',
                required:true,
                key:'name',
                type:'text',
            },{
                label:getLanguage('y_0113')+'：',
                required:true,
                key:'limitTime',
                type:'number', 
                min:0,
                tip: '（' + getLanguage('x_0508') + '）'
            },{
                label:getLanguage('y_0114')+'：',
                required:true,
                key:'correctNumber',
                type:'number', 
                min:1,
            },{
                label:getLanguage('y_0115')+'：',
                required:true,
                key:'challengeTime',
                type:'number', 
                min:0,
                tip: '（' + getLanguage('x_0508') + '）'
            },{
                label:getLanguage('4000_44')+'：',
                key:'remark',
                type:'textarea', 
                maxlength:50,
            }
        ],
        dialogTitle:getLanguage('y_0108'),
        rowNumber:1,
        labelWidth:langStr== 'EN' ? '215px':'150px',
        fromType:'practiceChllenge'
    }

    $(function() {
        commonSetting()
    })

    function commonSetting() {
        if(acticeTab && acticeTab == 'common'){
            return
        }
        $("#commonSetting").addClass("activeTab");
        $("#specialSetting").removeClass("activeTab");
        $('#commonTable').show()
        $('#specailTable').hide()
        $('#enameFilter').hide()
        $('#ename').val('')
        $('#cname').val('')
        acticeTab = 'common'
        reloadjqdirg()
    }

    $('#commonSetting').click(function() {
        commonSetting()
    })
    $('#specialSetting').click(function() {
        if(acticeTab && acticeTab == 'specialSetting'){
            return
        }
        $("#specialSetting").addClass("activeTab");
        $("#commonSetting").removeClass("activeTab");
        $('#commonTable').hide()
        $('#specailTable').show()
        $('#enameFilter').show()
        $('#ename').val('')
        $('#cname').val('')
        acticeTab = 'specialSetting'
        reloadjqdirg()
    })

	$("#practiceChallenge-table").jqGrid({
        url : "/mainFrame/practice/queryChallengeConfig",
        datatype : 'local',
        mtype : 'post',
        autowidth : true,
        height : $(window).height() - $("#filter").height() - 118,
        postData : {
            "querycolumn" : JSON.stringify([ 'id', "name", "limitTime", "correctNumber", "challengeTime", "remark", "oper" ]),
            "idcolumn" : "id",
        },
        colNames : [ 'ID', getLanguage('y_0112'), getLanguage('y_0113'), getLanguage('y_0114'), getLanguage('y_0115'), getLanguage('4000_44'), getLanguage('4000_07') ],
        colModel : [ {
            name : 'id',
            index : "id",
            hidden : true,
            sortable: false,
            sortType : "int",
            width : 0
        }, {
            name : 'name',width:200,sortable: false,
        }, {
            name : 'limitTime',width:200,sortable: false,
        }, {
            name : 'correctNumber',width:200,sortable: false,
        }, {
            name : 'challengeTime',width:200,sortable: false,
        },{
            name : 'remark',width:200,sortable: false,
        }, {
            name : 'operation',width:200,title:false,sortable: false,
            formatter : function(cellvalue,options, rowObject) {
                var edit = "onclick=editCommon(this)";
                var delet = "onclick=deletCommon(this)";
                var id=options.rowId

                return	'<div class="btn-group table-btns" >' 
                + "<Button type='button' class='btn btn-add'  " + edit +  " rowid= '" + id +"' >"+getLanguage("3000_45")+"</Button>"
                    
                + "<Button type='button' class='btn btn-delete' "+delet+" rowid= '" + id + "' >"+getLanguage("3000_44")+"</Button>"
                                    
                +"</div>"
                ;
            }
        } ],
        viewrecords : true,
        rowNum : 30,
        rowList : [ 30, 50, 100 ],			
        pager : $("#practiceChallenge-pager"),
        multiselect : true,
        loadComplete : function() {
            var table = this;
            setTimeout(function() {
                updatePagerIcons(table);
            }, 0);
        },
    });
	$("#practiceChallenge-table").jqGrid('navGrid',"#practiceChallenge-pager",{
		edit : false,
		del :true,
		add : false,
		search : false,
        delicon : 'ace-icon fa fa-trash-o red',
        delfunc : function() {
            deletCommon('multi')
        },
		refresh : true,
		refreshicon : 'ace-icon fa fa-refresh green'
	});
	setJqgridWidthAutoAttr("practiceChallenge-table", "practiceChallenge-pager");
    resizeGirdHeight("practiceChallenge-table",140);
    

    $("#specailTable-table") .jqGrid({
        url : "/mainFrame/practice/queryChallengeConfig",
        datatype : 'local',
        mtype : 'post',
        autowidth : true,
        height : $(window).height() - $("#filter").height() - 140,
        postData : {
            "querycolumn" : JSON.stringify([ 'id','challengeConfigId', "questionRepositoryName","questionRepositoryId", "name","limitTime", "correctNumber", "challengeTime", "remark", "oper" ]),
            "idcolumn" : "id",
        },
        colNames : [ 'ID','challengeConfigId', getLanguage('y_0110'),"questionRepositoryName",getLanguage('y_0112'), getLanguage('y_0113'), getLanguage('y_0114'), getLanguage('y_0115'), getLanguage('4000_44'), getLanguage('4000_07') ],
        colModel : [ {
            name : 'id',
            index : "id",
            hidden : true,
            sortType : "int",
            width : 0,
            sortable: false
        }, {
            name : 'challengeConfigId',
            hidden : true,
            sortable: false,
            cellattr: function(rowId, tv, rawObject, cm, rdata){
                return 'id=\'challengeConfigId' + rowId + "\'"
            }
        }, {
            name : 'questionRepositoryName',
            width:200,
            sortable: false,
            cellattr: function(rowId, tv, rawObject, cm, rdata){
                return 'id=\'questionRepositoryName' + rowId + "\'"
            }
        }, {
            name : 'questionRepositoryId',
            hidden : true,
            sortable: false,
            cellattr: function(rowId, tv, rawObject, cm, rdata){
                return 'id=\'questionRepositoryId' + rowId + "\'"
            }
        },{
            name : 'name',
            sortable: false,
            width:200,
        }, {
            name : 'limitTime',
            sortable: false,
            width:200,
        }, {
            name : 'correctNumber',
            sortable: false,
            width:200,
        }, {
            name : 'challengeTime',
            sortable: false,
            width:200,
        },{
            name : 'remark',
            sortable: false,
            width:200,
        }, {
            name : 'oper',width:200,title:false,sortable: false,
            formatter : function(cellvalue,options, rowObject) {
                var edit = "onclick=editCommon(this)";
                var delet = "onclick=deletCommon(this)";
                var delid = rowObject[1]
                var editId = rowObject[0]

                return	'<div class="btn-group table-btns" >' 
                + "<Button type='button' class='btn btn-add'  " + edit +  " rowid= '" + editId +"' >"+getLanguage("3000_45")+"</Button>"
                    
                + "<Button type='button' class='btn btn-delete' "+delet+" rowid= '" + delid + "' >"+getLanguage("3000_44")+"</Button>"
                                    
                +"</div>"
                ;
            }
        } ],
        viewrecords : true,
        rowNum : 30,
        rowList : [ 30, 50, 100 ],			
        pager : $("#specailTable-pager"),
        multiselect : true,
        loadComplete : function() {
            var table = this;
            setTimeout(function() {
                updatePagerIcons(table);
            }, 0);
        },
        gridComplete: function () {
            //合并单元格
            Merger("specailTable-table", 'questionRepositoryId');//以questionRepositoryId即每个题库id为比较依据
        }
        
    });
	$("#specailTable-table").jqGrid('navGrid',"#specailTable-pager",{
		edit : false,
		del :true,
		add : false,
        search : false,
        delfunc : function() {
            deletCommon('multi')
        },
		delicon : 'ace-icon fa fa-trash-o red',
		refresh : true,
		refreshicon : 'ace-icon fa fa-refresh green'
	});
	setJqgridWidthAutoAttr("specailTable-table", "specailTable-pager");
	resizeGirdHeight("specailTable-table",155);

	
	$("#addSetting").click(function() {
        let reqForm = {}
        if(acticeTab === 'common'){
            let list = JSON.parse(JSON.stringify(specialForm.form))
            list.shift()
            reqForm = {
                ...specialForm,
                dialogTitle:''+getLanguage("y_0108"),
                form:list
            }
        }else{
            let list = JSON.parse(JSON.stringify(specialForm.form))
            reqForm = {
                ...specialForm,
                dialogTitle:''+getLanguage("y_0109"),
                form:list
            }
        }
        handleAddOrEdit(reqForm)
		
    })
   
    function editCommon(target) {
        let dom = acticeTab === 'common' ? '#practiceChallenge-table' :'#specailTable-table'
        var $jqgried = $(dom);
        var rowData = $jqgried.jqGrid('getRowData', $(target).attr('rowid'));

        var formatRow = {
            ...rowData,
            challengeTime:Number(rowData.challengeTime),
            correctNumber:Number(rowData.correctNumber),
            limitTime:Number(rowData.limitTime)
        }
        let reqForm = {}
        let list = JSON.parse(JSON.stringify(specialForm.form))

        if(acticeTab === 'common'){
            list.shift()
            let _param = {
                dialogTitle:''+getLanguage("y_0116"),
                edit:true,
                rowNumber:1,
                labelWidth:'150px',
                form:list
            }
            _param.form.map(el=>{
                el.value = formatRow[el.key]
            })
            handleAddOrEdit(_param,$(target).attr('rowid'))
            
        }else{
            let _param = {
                dialogTitle:''+getLanguage("y_0117"),
                edit:true,
                rowNumber:1,
                labelWidth:'150px',
                form:list
            }
            _param.form.map(el=>{
                if(el.keyid){
                    el.valueid = formatRow[el.keyid]
                }
                el.value = formatRow[el.key]
            })
            handleAddOrEdit(_param,rowData.challengeConfigId)
        }

    }

    function handleAddOrEdit(reqForm,id) {
        let type = acticeTab === 'common' ? 'general' :'specific'
        openCreateFormControl(reqForm,function(params) {
            let obj= id ? {...params,uid:id,type} : {...params,type}
           
            PostRequest('/mainFrame/practice/addOrEditChallengeConfig',function(res) {
                if(res.result === 'Failed' && res.param){
                    OpenMsgDlg(res.param);
                }else{
                    reloadjqdirg()
                }
            }, obj);
        })
    }
    function deletCommon(target) {
        let dom = acticeTab === 'common' ? '#practiceChallenge-table' :'#specailTable-table'
        var $jqgried = $(dom);
        let selectid = []
        
        if(target ==='multi'){

            if(acticeTab === 'common'){
                selectid = $jqgried.jqGrid('getGridParam', 'selarrrow');
            }else{
                var selectedRowIds = $jqgried.jqGrid('getGridParam', 'selarrrow');
                var selectedData = [];
                selectedRowIds.forEach(function(rowId) {
                    var rowData = $jqgried.jqGrid('getRowData', rowId);
                    selectedData.push(rowData.challengeConfigId);
                });
                selectid = [...selectedData]
            }
        }else{
            selectid = [$(target).attr('rowid')];
        }
        if (selectid.length == 0) {
            return;
        }
        window.top.OpenConfirmDlg( ""+getLanguage("auto_1994")+"", function() {
            var param = { "id" : JSON .stringify(selectid) };
            PostRequest( "/mainFrame/practice/deleteChallengeConfig", function(data) {
                if (data["result"] == 'Failed') {
                    OpenMsgDlg(data["param"]);
                }else{
                    reloadjqdirg()

                }
            }, param);
        });
    }
 
    //合并单元格
    function Merger(gridName, CellName) {
        //得到显示到界面的id集合
        var showIds = $("#" + gridName + "").getDataIDs();
        //当前显示多少条
        var length = showIds.length;
        for (var i = 0; i < length;) {
            //从上到下获取一条信息
            var before = $("#" + gridName + "").jqGrid('getRowData', showIds[i]);
            //定义合并行数
            var rowSpanTaxCount = 1;
            for (j = i + 1; j <= length; j++) {
            //和上边的信息对比 如果值一样就合并行数+1 然后设置rowspan 让当前单元格隐藏
                var end = $("#" + gridName + "").jqGrid('getRowData', showIds[j]);
                if (before[CellName] == end[CellName] && !IsNull(end[CellName]) && !IsNull(before[CellName])) {
                    rowSpanTaxCount++;
                    $("#" + gridName + "").setCell(showIds[j], 'challengeConfigId', '', { display: 'none' });
                    $("#" + gridName + "").setCell(showIds[j], 'questionRepositoryName', '', { display: 'none' });
                    $("#" + gridName + "").setCell(showIds[j], 'questionRepositoryId', '', { display: 'none' });
                } else {
                    break;
                } 
                $("#challengeConfigId" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
                $("#questionRepositoryName" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
                $("#questionRepositoryId" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
            }					

            i+=rowSpanTaxCount;
        }
    }

    $('#query').click(function() {
        reloadjqdirg()
    })
    $('#clear').click(function() {
        $('#ename').val('')
        $('#cname').val('')
    })
    function reloadjqdirg(params) {
        let dom = acticeTab === 'common' ? '#practiceChallenge-table' :'#specailTable-table'
        var $jqgried = $(dom);
        let param  = {
            type :acticeTab === 'common' ? 'general' :'specific',
            ename:$('#ename').val() || '',
            cname:$('#cname').val() || '',
        }
        $jqgried.jqGrid("clearGridData");
        $jqgried.jqGrid('appendPostData', param);
        $jqgried.jqGrid('setGridParam', {
            datatype : 'json'
        }).trigger('reloadGrid');
    }
	
</script>

</html>
