<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ include file="../../commonResource/jsp/head.jsp"%>
<style>
    .curson{
        cursor: pointer;
        color: #40b6fd;
    }
</style>
<div id="selectJobsDlg" style="display:none;display:flex;"  >

	<div class="diF" id="selectJobs" style="height: 100%; overflow: hidden">
		<div>
			<table id="selectJobTable"></table>
			<div id="selectJobTable_nav"></div> 
		</div>
	</div>

</div>
<form></form>
<script type="text/javascript" language="javascript">

    var g_empId = null
    var jobFormParam ={
        form:[
            {
                label:getLanguage('z_0850'),
                key:'namelabel',
                keyid:'name',
                type:'openselect',
                opentype:'dicitionary',
                param:'empTitleTypeID',
                relate:'categorylabel',
                relateid:'category',
                required:true,
                requiredMsg:getLanguage('z_0851'),
                readonly:true,
            },{
                label:getLanguage('z_0852'),
                key:'grade',
                type:'select',
                required:true,
                requiredMsg:getLanguage('z_0853'),
                list:[
                    { label:getLanguage('z_0854'),value:getLanguage('z_0854')},
                    { label:getLanguage('z_0855'),value:getLanguage('z_0855')},
                    { label:getLanguage('x_0031'),value:getLanguage('x_0031')},
                    { label:getLanguage('x_0030'),value:getLanguage('x_0030')},
                    { label:getLanguage('x_0029'),value:getLanguage('x_0029')},
                    { label:getLanguage('degree_6'),value:getLanguage('degree_6')},
                ]
            },{
                label:getLanguage('z_0856'),
                key:'categorylabel',
                keyid:'category',
                type:'text',
                readonly:true,
            },{
                label:getLanguage('z_0857'),
                key:'major',
                type:'text',
                required:true,
                requiredMsg:getLanguage('z_0858'),
            },{
                label:getLanguage('z_0859'),
                key:'highestLevel',
                type:'select',
                required:true,
                requiredMsg:getLanguage('auto_626'),
                list:[
                    { label:getLanguage('auto_676'),value:getLanguage('auto_676')},
                    { label:getLanguage('auto_677'),value:getLanguage('auto_677')},
                ]
            },{
                label:getLanguage('z_0860'),
                key:'reviewMethod',
                type:'select',
                required:true,
                requiredMsg:getLanguage('auto_626'),
                list:[
                    { label:getLanguage('x_0034'),value:getLanguage('x_0034')},
                    { label:getLanguage('3000_79'),value:getLanguage('3000_79')},
                    { label:getLanguage('x_0035'),value:getLanguage('x_0035')},
                    { label:getLanguage('x_0036'),value:getLanguage('x_0036')},
                    { label:getLanguage('education_10'),value:getLanguage('education_10')},
                ]
            },{
                label:getLanguage('x_0055'),
                key:'issuanceDate',
                type:'date',
                required:true,
                requiredMsg:getLanguage('auto_626'),
            },{
                label:getLanguage('z_0861'),
                key:'issuanceUnit',
                type:'text',
                required:true,
                requiredMsg:getLanguage('z_0862'),
            },{
                label:getLanguage('z_0863'),
                key:'effectiveDate',
                type:'date',
            },{
                label:getLanguage('z_0864'),
                key:'evaluationDate',
                type:'date',
            },{
                label:getLanguage('z_0865'),
                key:'evaluationUnit',
                type:'text',
            },{
                label:getLanguage('x_0057'),
                key:'certificateNumber',
                type:'text',
                required:true,
                requiredMsg:getLanguage('z_0866'),
            },{
                label:getLanguage('auto_2227'),
                key:'fileId',
                keyName:'fileName',
                type:'upload',
                url:'/mainFrame/Organize/uploadCefFile',
                uploadData:{type:4},
                paramName:'fromFile',
                required:true,
                requiredMsg:getLanguage('auto_2464'),
            },{
                label:getLanguage('h_nodes'),
                key:'remark',
                type:'textarea',
            },{
                label:getLanguage('z_0867'),
                key:'description',
                type:'text',
                readonly:true,
                placeholder:getLanguage('z_0868')
            },
        ],
        dialogTitle:getLanguage('z_0544'),
        rowNumber:2,
        labelWidth:'150px',
    }
                    

    $(function() {	 
		g_empId = GetRequest()["id"];

        $("#selectJobTable").jqGrid({
        		url : '/mainFrame/Organize/queryProfessionalTitleList',
                datatype : 'local',
                mtype : 'post',
				width : getClientWidth() - 240,
				height : getClientHeight() -290,
                postData : {
                    "querycolumn" : JSON.stringify(['id', 'name', 'grade', 'category', 'major', 'highestLevel', 'reviewMethod', 'issuanceDate',
                     'issuanceUnit', 'effectiveDate', 'evaluationDate', 'evaluationUnit', 'certificateNumber', 'fileName','remark','description',
                     'fileId','nameId','categoryId']),
                    "idcolumn" : "id",
                    employeeId: g_empId
                },
                colNames : [
                        'id',
						getLanguage('z_0850'),
						getLanguage('z_0852'),
						getLanguage('z_0869'),
                        getLanguage('z_0857'),
						getLanguage('z_0859'),
						getLanguage('z_0860'),
						getLanguage('x_0055'),
						getLanguage('z_0861'),
						getLanguage('z_0863'),
						getLanguage('z_0864'),
						getLanguage('z_0865'),
						getLanguage('x_0057'),
						getLanguage('auto_2227'),
                        getLanguage('h_nodes'),
                        getLanguage('z_0867'),
                        getLanguage('z_0841'),
                        getLanguage('z_0870'),
                        getLanguage('z_0871')
                        ],
                colModel : [
                        {
                            name : 'id',
                            width : 60,
                            hidden:true
                        },{
                            name : 'name',
                            width : 100,
                        },{
                            name : 'grade',
                            width : 80,
                        },{
                            name : 'category',
                            width : 100,
                        },{
                            name : 'major',
                            width : 100,
                        },{
                            name : 'highestLevel',
                            width : 100,
                        },{
                            name : 'reviewMethod',
                            width : 70,
                        },{
                            name : 'issuanceDate',
                            width : 70,
                            formatter : function(cellvalue,options, rowObject) { 
                                return timeNumberToDate(cellvalue)
                            },
                        },{
                            name : 'issuanceUnit',
                            width : 90,
                        },{
                            name : 'effectiveDate',
                            width : 70,
                            formatter : function(cellvalue,options, rowObject) { 
                                return timeNumberToDate(cellvalue)
                            },
                        },{
                            name : 'evaluationDate',
                            width : 70,
                            formatter : function(cellvalue,options, rowObject) { 
                                return timeNumberToDate(cellvalue)
                            },
                        },{
                            name : 'evaluationUnit',
                            width : 90,
                        },{
                            name : 'certificateNumber',
                            width : 100,
                        },{
                            name : 'fileName',
                            width : 100,
                            formatter : function(cellvalue,options, rowObject) {
									var Fun = "onclick=downloadFile(this)";
									return "<span class='curson' " + Fun  + " fileName='"+cellvalue+"' fileID='"+rowObject[16]+"' >"+cellvalue+"</span>";
							},
				        },{
                            name : 'remark',
                            hidden:true
				        },{
                            name : 'description',
                            hidden:true
				        },{
                            name : 'fileId',
                            hidden:true
				        },{
                            name : 'nameId',
                            hidden:true
				        },{
                            name : 'categoryId',
                            hidden:true
				        },
            ],
				viewrecords : true,
				rowNum:10,
				multiselect: true,
				rowList:[10,20,30],
				pager : $("#selectJobTable_nav"),
				loadComplete : function() {
					var table = this;
					setTimeout(function(){	 
						updatePagerIcons(table); 
					}, 0);
				},
			});
						
		$("#selectJobTable").jqGrid('navGrid', "#selectJobTable_nav", { //navbar options
			edit : true,
			add : true,
			search : false,
			del : true,
			refresh : true,
            editfunc : function() {
                let selected = []
                let _form = {}
                let $jqgried = $("#selectJobTable");
                let selectid = $jqgried.jqGrid('getGridParam', 'selarrrow')[0];
                selected = $jqgried.jqGrid("getRowData", selectid);
                console.log('selected',selected);
                _form = jobFormParam
                _form.form.map((el,index)=>{
                    
                    el.value = selected[el.key]
                    if(el.type ==='openselect'){
                        el.valueid = selected[el.keyid+'Id']
                        el.relateValueid = selected[el.relateid+'Id']
                    }
                    if(el.type ==='upload'){
                        el.url = '/mainFrame/Organize/uploadProfessionalCefFile'
                        el.uploadData ={professionalId:selectid}
                        el.keyName = $(selected.fileName).attr('fileName')
                    }else if(el.keyid == 'name'){
                        el.value = selected.name
                    }else if(el.keyid == 'category'){
                        el.value = selected.category
                    }
                })
                _form.edit = true
                openCreateFormControl(_form,function(params) {
                    console.log('提交过来的数据',params);
                    let _p1 = {...params,professionalId:selectid,employeeId:g_empId}
                    PostRequest('/mainFrame/Organize/addOrEditProfessionalTitle',function(data) {
                        JobsInnerReload({id:g_empId});
                    }, _p1);
                })
            },
            addfunc : function() {
                let form = {}
                    form = jobFormParam
                    form.edit = false
                    openCreateFormControl(form,function(params) {

                        console.log('提交过来的数据',params);
                        let _p = {...params,employeeId:g_empId}

                        PostRequest('/mainFrame/Organize/addOrEditProfessionalTitle',function(data) {
                            JobsInnerReload({id:g_empId});
                        }, _p);
                    })
            },
            delfunc : function() {
                var $jqgried = $("#selectJobTable");
                var selectid = $jqgried.jqGrid('getGridParam', 'selarrrow');
                if (selectid.length == 0) {
                    return;
                } 
                OpenConfirmDlg(""+getLanguage("auto_1538")+"?", function() {
                    var param = {
                        "ids" : JSON.stringify(selectid)
                    };

                    PostRequest("/mainFrame/deleteProfessionalTitle",
                    function(data) {
                        if (data["result"] == 'Failed') {
                            OpenMsgDlg(data["param"]);
                        }
                        JobsInnerReload({id:g_empId});
                    }, param);
                });
            },
            delicon : 'ace-icon fa fa-trash-o red',
		});

		resizeGirdHeight("#selectJobTable");	
        JobsInnerReload({id:g_empId});
    })

    function downloadFile(target) {
        let fileID = $(target).attr('fileID')
        if(!IsNull(fileID)){
            window.open('/mainFrame/Organize/downloadCefFile?fileID='+fileID)
        }else{
            return;
        }	
    }

    function JobsInnerReload(p){
		
		$('#selectJobTable').jqGrid("clearGridData");
		$("#selectJobTable").jqGrid('appendPostData', p);
		$("#selectJobTable").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid');
	}
</script>