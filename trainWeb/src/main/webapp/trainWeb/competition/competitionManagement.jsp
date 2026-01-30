<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<script type="text/javascript" src="/mainFrame/commonResource/js/shepherd/js/shepherd.js"></script>
<link rel="stylesheet" href="/mainFrame/commonResource/js/shepherd/css/shepherd.css">
<style>
.competition_filter{
	display: flex;
	align-items: center;
	justify-content: space-between;
	flex-wrap: wrap;
}
.competition_filter .filterNav{
	display: flex;
	align-items: center;
	width: 21%;
	margin-bottom: 12px;
}
.filter_content{
	flex: 1;
}
</style>
</head>
<body class="competitionMgrBodyDom" style="overflow: hidden;">
	<form style="padding:20px">
		<%@ include file="../../commonResource/jsp/head.jsp"%>
        <script type="text/javascript" src="/mainFrame/commonResource/js/CacheGrid.js"></script>
        

		<div class="competition_filter">
            <div class="filterNav">
                <div class="filter_label"><spring:message code='y_0165'/>：</div>
                <input class="filter_content" type="text" id="filter_name">
			</div>
			<div class="filterNav">
                <div class="filter_label"><spring:message code="0000_root" />：</div>
                <input class="filter_content" type="text" id="filter_type" readonly placeholder="<spring:message code='z_0032' />">
                <input class="filter_content" type="hidden" id="filter_typeid">
			</div>
			<div class="filterNav">
                <div class="filter_label"><spring:message code="4000_06" />：</div>
				<select name="filter_state" id="filter_state" class="filter_content">
                    <option value="-1"><spring:message code="4000_08" /></option>
                    <option value="1"><spring:message code="4000_09" /></option>
                    <option value="0"><spring:message code="4000_10" /></option>
                </select>
			</div>
			<div class="filterNav">
                <div class="filter_label"><spring:message code="auto_2165" />：</div>
				<select name="filter_close" id="filter_close" class="filter_content">
                    <option value="-1"><spring:message code="4000_08" /></option>
                    <option value="1"><spring:message code="auto_1998" /></option>
                    <option value="0"><spring:message code="auto_1725" /></option>
                </select>
			</div>
			<div class="filterNav">
                <div class="filter_label"><spring:message code='y_0166'/>：</div>
                <input class="filter_content" type="text" id="filter_code">
			</div>
			<div class="filterNav" style="justify-content: flex-end;">
                <button  type='button'  class="btn btn-primary btn-sm" id="query">
					<spring:message code="0000_query" />
				</button>
				<button  type='button'  class="newBtn btn-reset btn-sm" id="clear">
					<spring:message code="0000_clear" />
				</button>
			</div>
		</div>
		<div>
			<button  type='button'  class="btn btn-primary btn-sm" id="add_btn">
				<spring:message code="x_0150" />
			</button>
			<button  type='button'  class="btn btn-primary btn-sm" id="closed_btn">
				<spring:message code="auto_2168" />
			</button>
			<button  type='button'  class="btn btn-primary btn-sm" id="cancleClose">
				<spring:message code="auto_2167" />
			</button>
		</div>
		<table id="competitionMgr_table"></table>
		<div id="competitionMgr_pager"></div>
    </form>
    
<script type="text/javascript" language="javascript">

	var addForm = {
        form:[{
                label:getLanguage('y_0165')+'：',
                required:true,
                key:'name',
                type:'text',
            },{
				label:''+getLanguage('0000_root'),
				key:'type',
				keyid:'typeid',
				type:'openselect',
				opentype:'commonTree',
				commonTree:{
					url:'/mainFrame/trainWeb/queryTypeTree',
					rootid:'competitionTree'
				},
				required:true,
				requiredMsg:''+getLanguage('auto_700')+'',
				readonly:true,
			},{
				label:''+getLanguage('0000_starttime')+'',
				key:'startTime',
				type:'datetime', 
			},{
				label:''+getLanguage('0000_endtime')+'',
				key:'endTime',
				type:'datetime', 
			},{
				label:''+getLanguage('z_0579'),//可见设置
				key:'visible',
				type:'radio', 
				defaultValue:1,
				list:[
					{ label:''+getLanguage('z_0580')+'',value:0},
					{ label:''+getLanguage('z_0581')+'',value:1},
				]
			},{
                label:getLanguage('4000_44')+'：',
                key:'intruction',
                type:'textarea', 
                maxlength:50,
            },{
				label:''+getLanguage('auto_2029')+'',
				key:'fromFile',
				keyName:'fileName',
				type:'uploadPicture', 
			},{
				label:''+getLanguage('auto_1663'),//是否开放
				key:'isOpen',
				type:'switch',
				required:true,
				defaultValue:0,
				on:1,
				off:0,
			},{
				label:''+getLanguage('auto_1664')+'',
				key:'wfName',
				keyid:'wfid',
				wfType:'ApplyAddCompetitionTable',
				type:'openselect',
				hidden:true,
				opentype:'selectworkFlow',
				required:true,
				requiredMsg:''+getLanguage('auto_700')+'',
				readonly:true,
			},
        ],
        dialogTitle:getLanguage('x_0150'),
        rowNumber:2,
		labelWidth:'170px',
		fromType:'competitionManagement'
    }

	$(function () {
		$("#competitionMgr_table").jqGrid({
            url : '/mainFrame/trainWeb/competition/queryCompetition',
            datatype : 'local',
            mtype : 'post',
            postData : {
				"querycolumn" : JSON.stringify([ 'id','code','name', 'type','typeid', 'startTime','endTime','createBy','createTime',
								'state','isClose', 'intruction', 'wfid','wfName','visible','isOpen','fromFile','oper',]),
                "idcolumn" : "id"
            },
			colNames : [ 'ID',getLanguage('y_0166'),getLanguage('y_0165'),getLanguage('4000_02'),'typeid',getLanguage('0000_starttime'),getLanguage('0000_endtime'),getLanguage('4000_04'),getLanguage('4000_05'),
						getLanguage('4000_06'),getLanguage('auto_2165'),getLanguage('h_nodes'),'wfid','wfName','visible',getLanguage('auto_2166'),'fromFile',getLanguage('4000_07'),],
            colModel : [ {
                name : 'id',
                width : 60,
                hidden : true,
                sorttype : "int",
				editable : true,
				sortable: false,
            },{
                name : 'code',
                width : 70,
				sortable: false,
            },{
                name : 'name',
                width : 110,
				sortable: false,
            },{
                name : 'type',
                width : 100,
				sortable: false,
            },{
                name : 'typeid',
				width : 100,
				hidden : true,
				sortable: false,
            },{
                name : 'startTime',
                width : 70,
				sortable: false,
            },
            {
                name : 'endTime',
                width : 70,
				sortable: false,
            },
            {
                name : 'createBy',
                width : 70,
				sortable: false,
            },{
                name : 'createTime',
                width : 70,
            },{
                name : 'state',
                width : 60,
				sortable: false,
            },{
                name : 'close',
                width : 60,
				sortable: false,
			},{
                name : 'intruction',
				width : 60,
				hidden : true,
				sortable: false,
            },{
                name : 'wfid',
                hidden : true,
            },{
				name:'wfName',
				hidden : true,
			},{
                name : 'visible',
                hidden : true,
            },
			{
                name : 'isOpen',
                width : 60,
				sortable: false,
                formatter: function(cellVall) {
                    return cellVall==true ? getLanguage('auto_676') :getLanguage('auto_677')
                }
            },{
                name : 'fromFile',
                hidden : true,
            },{
                name : 'oper',
                search:false,
				sortable: false,
                width : 120,
                title:false,
                classes: "toolTipCell",
                formatter : function(cellvalue,options, rowObject) {
                    var Fun = "onclick=openMgrPage(this)";
                    var publishOrStop = "onclick=publishOrStop(this)";
					var copy = "onclick=handleCopy(this)";
					var View = "onclick=handleView(this)";
					var errMgr = "onclick=handleErrMgr(this)";
					var id= options.rowId

                    return	'<div class="btn-group table-btns" >' 
                    + "<Button type='button' class='iconBtn btn-manage'  " + Fun +  " rowid= '" + id + "' ><span class='toolTip-top'>"+getLanguage("auto_2086")+"</span></Button>"
                                        
                    +(rowObject[9] == getLanguage('4000_10') ?"<Button type='button'  class='iconBtn btn-publish'' " + publishOrStop +" rowid= '" +id + "' ><span class='toolTip-top'>"+getLanguage("z_0054")  +"</span></button>"
                        :"<Button type='button'  class='iconBtn btn-pause'' " + publishOrStop +" rowid= '" + id + "' ><span class='toolTip-top'>"+getLanguage("auto_2100")  +"</span></button>")
                    
                    + "<Button type='button' class='iconBtn btn-copy' "+copy+" rowid= '" + id + "' ><span class='toolTip-top'>"+getLanguage("auto_699")+"</span></Button>"
                    // + "<Button type='button' class='iconBtn btn-examPreview' "+View+" rowid= '" + id + "' ><span class='toolTip-top'>"+getLanguage("auto_803")+"</span></Button>"
                    + "<Button type='button' class='iconBtn btn-errorMgr' "+errMgr+" rowid= '" + id + "' ><span class='toolTip-top'>"+getLanguage("auto_2288")+"</span></Button>"
                    +"</div>"
                    ;
                }
            }],
            toolbar : [ true, "bottom" ],
            viewrecords : true,
            rowNum : 30,
            rowList : [ 30, 50, 100 ],
            pager : $("#competitionMgr_pager"),
            multiselect : true,
            sortname: "createTime",
			sortorder: "desc",
            loadComplete : function() {
                var table = this;
                setTimeout(function() {
                    updatePagerIcons(table);
                }, 0);
            }
        });
        $("#competitionMgr_table").jqGrid('navGrid',"#competitionMgr_pager",{ 
            edit : false,
            editicon : 'ace-icon fa fa-pencil blue',
            add : false,
            addicon : 'ace-icon fa fa-plus-circle purple',
            search : false,
            searchicon : 'ace-icon fa fa-plus-circle purple',
            del : hasRight("_OTSmgr_Competition_Delete_MGR"),
            delfunc : function() {
                var $jqgried = $("#competitionMgr_table");
                var selectid = $jqgried.jqGrid( 'getGridParam', 'selarrrow');
                if (selectid.length == 0) {
                    return;
                }
                OpenConfirmDlg( ""+getLanguage("auto_1994")+"", function() {
                    var param = { "ids" : JSON .stringify(selectid) };
                    PostRequest( "/mainFrame/trainWeb/forceDelete", function(data) {
                        if (data["result"] == 'Failed') {
                            OpenMsgDlg(data["param"]);
                        }
                        reloadjqgrid();
                    }, param);
                });
            },
            delicon : 'ace-icon fa fa-trash-o red',
            refresh : true,
            refreshicon : 'ace-icon fa fa-refresh green'
        });

        setJqgridWidthAutoAttr("competitionMgr_table", "competitionMgr_pager");
		resizeGirdHeight("competitionMgr_table");

        reloadjqgrid();
	})

	$('#add_btn').click(function () {
		if (!hasRight("_OTSmgr_Competition_Create_MGR") ) {
			OpenMsgDlg(''+getLanguage('0000_permission'));
			return
        }
		handlerAddOrCopy(addForm)

		
	})

	function handleErrMgr(target) {
		if (!hasRight("_OTSmgr_Competition_Detail_MGR") ) {
			OpenMsgDlg(''+getLanguage('0000_permission'));
			return
		}
		window.top.openMistakeSetDlg(function(data){
	      				
		},{"id":$(target).attr("rowid"),"type":"forCompetition","forCompetition":true});
	}

	function handleCopy(target) {
		if (!hasRight("_OTSmgr_Competition_Detail_MGR") ) {
			OpenMsgDlg(''+getLanguage('0000_permission'));
			return
		}
		var $jqgried = $("#competitionMgr_table");
		var rowdata = $jqgried.jqGrid('getRowData', $(target).attr('rowid'));
		console.log('rowdata',rowdata);
		let _form = {}
		_form = JSON.parse(JSON.stringify(addForm)) 
		_form.dialogTitle = '' + getLanguage("auto_699") + '';
        _form.edit = true;
        let obj = {
            label:''+getLanguage('auto_2171')+'',
            key:'copyMember',
            type:'switch',
            defaultValue:'false',
            on:'true',
            off:'false',
            required:true,
            requiredMsg:''+getLanguage('auto_700')+'', 
        }
		_form.form.map((el,index)=>{
			if(el.keyid){
				el.valueid = rowdata[el.keyid]
			}
			el.value = rowdata[el.key]
			if(el.key==='wfName'){
				el.hidden = rowdata.isOpen ==getLanguage('auto_677')
			}else if(el.type ==='uploadPicture'){
				el.value = !IsNull(rowdata.fromFile) ? window.location.origin+'/mainFrame/CommonResource/downTrainHeadFile?imgUrl='+rowdata.fromFile :''
			}else if(el.key ==='isOpen'){
				el.value = rowdata.isOpen==getLanguage('auto_677') ? 0 :1
			}
		})
		_form.form.push(obj)
		handlerAddOrCopy(_form,$(target).attr('rowid'))
		
	}

	function handlerAddOrCopy(formData,copyid) {
		let url = '/mainFrame/trainWeb/competition/'+( copyid ? 'copyCompetition' :'addOrEditCompetition')
		window.top.openCreateFormControl(formData, function(params) {
			let formData = new FormData()
			formData.append("token", sGet("token"));
			if(copyid){
				formData.append("id", copyid);
			}
			Object.keys(params).forEach(key=>{
				formData.append(key, params[key]);
			})
			var postParm={
				src:url,
				data:formData,
				processData: false,
				contentType: false,
				needshowloading: true,
				callback: function(data) {
					if (data["result"] == "success") {
						reloadjqgrid();
					} else {
						OpenMsgDlg(data["param"]);
					}
				},
			};
			PostRequestPlugin(postParm);
		})
		
	}

	function publishOrStop(target) {
        if (!hasRight("_OTSmgr_Competition_Detail_MGR") ) {
            OpenMsgDlg(''+getLanguage('0000_permission'));
        }else{
            PostRequest("/mainFrame/trainWeb/competition/copyCompetitionComplete", function(res) {
                if (res.result === 'Failed') {
                    OpenMsgDlg(res.param);
                } else if (res.result === 'success') {
                    SendRequest("/mainFrame/trainWeb/competition/publishOrStop",function(data) {
                        if (data["result"] == "success") {
                            if(data["param"]=="publish") {
                                //修改列表值
                                $("#competitionMgr_table").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage('4000_10'));
                                $("#competitionMgr_table").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage('4000_10')).trigger('reloadGrid');
                            }else{
                                $("#competitionMgr_table").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage('z_0054'));
                                $("#competitionMgr_table").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage('z_0054')).trigger('reloadGrid');
                            }
                        }else{
                            if(data.param==="weightError"){
                                //提示任务权重分配不正确是否自动归一
                                OpenConfirmDlg( getLanguage("weightError"),function(param) {
                                    if(param.needCancleBack){
                                        PostRequest("/mainFrame/trainWeb/competition/autoNormalization",
                                            function(data) {
                                                if(data.result && data.result==="success"){
                                                    publishOrStop(target);
                                                }
                                        }, {"id":$(target).attr("rowid")});
                                    }
                                },{"needCancleBack":true}, true);
                                return
                            }
                            OpenMsgDlg(data["param"]);
                        }
                    }, {"id": $(target).attr("rowid")  });
                }
            }, {"id": $(target).attr("rowid")})
        }
    }

	$("#cancleClose").click(function(){openOrCloseTrain(1);});    // 取消结案
	$("#closed_btn").click(function(){openOrCloseTrain(0);});    // 结案
	
	function openOrCloseTrain(param) {
        var ids = $("#competitionMgr_table").jqGrid('getGridParam', 'selarrrow');
        if(ids.length == 0) {
            OpenMsgDlg(""+getLanguage("auto_2175")+"");
            return ;
        }
		if ( ( param == 0 && !hasRight("_OTSmgr_Competition_Close_MGR") ) || ( param == 1 && !hasRight("_OTSmgr_Competition_Open_MGR") )  ) {
			
			var error = "";
			$.each(ids, function(i, id) {SendRequest("/mainFrame/trainWeb/queryTrainAdminRight", function (data) {
                    if(data["right"] != "true"){
                        error +=  "<p>"+ $("#competitionMgr_table").jqGrid('getRowData', id)["name"]+"</p>"; 
                    }
			    },{"id": id, "type": "forStudyGroup"}); 
			});
			if(error != "") {
				OpenMsgDlg("<p>"+getLanguage("auto_2176")+":</p>" + error);
				return;
			}else {
				openOrCloseTrainInner(param);
			}
		} else {
            openOrCloseTrainInner(param);
		}
	}
	
	function openOrCloseTrainInner(param) {
		var msg = "";
		if(param == 1) {
			msg = ""+getLanguage("auto_2173")+"?";
		} else {
 			msg="<div>"+getLanguage("auto_2174")+"?"+				
				"<div style='display: flex;flex-direction: column;padding-top: 5px;border-top: 1px solid #ddd;margin-top: 10px;'>"+
					"<div class='inputLabel' style='height: 30px;line-height: 30px;'>"+
						getLanguage('x_0288')+
					"</div>"+
					"<div class='inputCont'>"+
						"<select id='course_canReview'>"+
							"<option value='-1' selected='selected'>" + getLanguage('x_0289') + "</option>"+
							"<option value='0'>" + getLanguage('x_0290') + "</option>"+
							"<option value='1'>" + getLanguage('x_0291') + "</option>"+
						"</select>"+
					"</div>"+
				"</div></div>";
		}	
		OpenConfirmDlg(msg, function(param) {
			var $jqgried = $("#competitionMgr_table");
			var selectid = $jqgried.jqGrid('getGridParam', 'selarrrow');
            if (selectid.length == 0) {
                OpenMsgDlg(getLanguage("auto_1288"));
                return;
            }
            PostRequest("/mainFrame/trainWeb/OpenOrClose", function(data) {
                if (data["result"] == "success") { 
                    $("#competitionMgr_table").jqGrid('setGridParam', {
                        datatype : 'json'
                    }).trigger('reloadGrid');
                } else {
                    OpenBigMsgDlg(data["param"]);
                }
            }, {"ids": JSON.stringify(selectid), "state": param, "canReview": $("#confirmDlgcontent #course_canReview").val()});
		},param);	
    }

	function openMgrPage(target) {
		if (!hasRight("_OTSmgr_Competition_Detail_MGR")  ) {
			OpenMsgDlg(''+getLanguage('0000_permission'));
			return
        }else{
            PostRequest("/mainFrame/trainWeb/competition/copyCompetitionComplete", function(res) {
                if (res.result === 'Failed') {
                    OpenMsgDlg(res.param);
                } else if (res.result === 'success') {
                    var row=$("#competitionMgr_table").jqGrid("getRowData", $(target).attr("rowid"));
                    parent.AddItem("trainWeb/competition/competition.jsp?id="+ $(target).attr("rowid") + "", row.name ,false );
                    return false;
                }
            }, {"id": $(target).attr("rowid")})
        }
    }
	$('#query').click(function () {
		reloadjqgrid()
	})
	$('#filter_type').click(function(params) {
        OpenselectCommonTree(function(data) {
            $('#filter_type').val(data.name)
            $('#filter_typeid').val(data.id)
        }, { 
            url:'/mainFrame/trainWeb/queryTypeTree',
            rootid:'competitionTree'
        });
       
    })
	$('#clear').click(function () {
		$('#filter_code').val(''),
        $('#filter_name').val(''),
        $('#filter_state').val('-1'),
        $('#filter_close').val('-1'),
		$('#filter_typeid').val(''),
		$('#filter_type').val('')
	})
	function reloadjqgrid(params) {
        let param  = {
            code:$('#filter_code').val(),
            name:$('#filter_name').val(),
            state:$('#filter_state').val(),
            isClose:$('#filter_close').val(),
			typeid:$('#filter_typeid').val(),
			selecttype:''
        }
        $('#competitionMgr_table').jqGrid("clearGridData");
        $("#competitionMgr_table").jqGrid('appendPostData', param);
        $("#competitionMgr_table").jqGrid('setGridParam', {
            datatype : 'json'
        }).trigger('reloadGrid');
    }

</script>

</body>
</html>
