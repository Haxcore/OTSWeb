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
<div id="selectCertsDlg" style="display:none;display:flex;"  >

	<div class="diF" id="selectCerts" style="height: 100%; overflow: hidden">
		<div>
			<table id="selectQualificateTable"></table>
			<div id="selectQualificateTable_nav"></div> 
		</div>
	</div>

</div>
<form></form>
<script type="text/javascript" language="javascript">

    var professFormParam={
        form:[{
                label:getLanguage("z_0872"),
                key:'namelabel',
                keyid:'name',
                type:'text',
                type:'openselect',
                readonly:true,
                opentype:'dicitionary',
                param:'empCareerTypeID',
                relate:'categorylabel',
                relateid:'category',
                required:true,
                requiredMsg:getLanguage("z_0874"),
            },{
                label:getLanguage("z_0873"),
                key:'categorylabel',
                keyid:'category',
                type:'text',
                readonly:true,
                required:true,
                requiredMsg:getLanguage("z_0875"),
            },{
                label:getLanguage("x_0054"),
                key:'certificateName',
                type:'text',
            },{
                label:getLanguage("z_0876"),
                key:'grade',
                type:'select',
                required:true,
                requiredMsg:getLanguage("z_0877"),
                list:[
                    { label:getLanguage("z_0878"),value:getLanguage("z_0878")},
                    { label:getLanguage("z_0879"),value:getLanguage("z_0879")},
                    { label:getLanguage("z_0880"),value:getLanguage("z_0880")},
                    { label:getLanguage("z_0881"),value:getLanguage("z_0881")},
                    { label:getLanguage("z_0882"),value:getLanguage("z_0882")}
                ]
            },{
                label:getLanguage("z_0883"),
                key:'theoryScore',
                type:'text', 
            },{
                label:getLanguage("z_0884"),
                key:'operationScore',
                type:'text', 
            },{
                label:getLanguage("z_0885"),
                key:'highestLevel',
                type:'select',
                required:true,
                requiredMsg:getLanguage("z_0886"),
                list:[
                    { label:getLanguage("auto_676"),value:getLanguage("auto_676")},
                    { label:getLanguage("auto_677"),value:getLanguage("auto_677")},
                ]
            },{
                label:getLanguage("x_0055"),
                key:'issuanceDate',
                type:'date',
                required:true,
                requiredMsg:getLanguage("z_0887"),
            },{
                label:getLanguage("z_0888"),
                key:'evaluationScore',
                type:'text', 
            },{
                label:getLanguage("x_0056"),
                key:'issuanceUnit',
                type:'text',
                required:true,
                requiredMsg:getLanguage("z_0889"),
            },{
                label:getLanguage("x_0057"),
                key:'certificateNumber',
                type:'text',
                required:true,
                requiredMsg:getLanguage("z_0890"),
            },{
                label:getLanguage("x_0058"),
                key:'expirationDate',
                type:'date', 
            },{
                label:getLanguage("auto_2227"),
                key:'fileId',
                keyName:'fileName',
                type:'upload',
                paramName:'fromFile',
                uploadData:{type:5},
                url:'/mainFrame/Organize/uploadCefFile',
                required:true,
                requiredMsg:getLanguage("auto_2464"),
            },{
                label:getLanguage("h_nodes"),
                key:'remark',
                type:'textarea', 
            },{
                label:getLanguage("z_0867"),
                key:'description',
                type:'textarea', 
            },
        ],
        dialogTitle:getLanguage("z_0794"),
        rowNumber:2,
        labelWidth:'150px',
    }


    $(function() {	 
		let g_empId = GetRequest()["id"];
       
        $("#selectQualificateTable").jqGrid({
        		url : '/mainFrame/Organize/queryProfessionalQualifyList',
                datatype : 'local',
                mtype : 'post',
				width : getClientWidth() - 240,
				height : getClientHeight() -290,
                postData : {
                    "querycolumn" : JSON.stringify(['id', 'category', 'name', 'certificateName', 'grade', 'theoryScore', 'operationScore', 
                    'highestLevel',  'issuanceDate', 'evaluationScore', 'issuanceUnit', 'certificateNumber', 'expirationDate','fileName',
                    'remark','description','fileId','nameId','categoryId']),
                    "idcolumn" : "id",
                    employeeId: g_empId
                },
                colNames : [
                        'id',
						getLanguage("z_0873"),
						getLanguage("z_0872"),
						getLanguage("x_0054"),
                        getLanguage("z_0876"),
						getLanguage("z_0883"),
						getLanguage("z_0884"),
						getLanguage("z_0885"),
						getLanguage("x_0055"),
						getLanguage("z_0888"),
						getLanguage("x_0056"),
						getLanguage("x_0057"),
						getLanguage("x_0058"),
						getLanguage("auto_2227"),
                        getLanguage("h_nodes"),
                        getLanguage("z_0867"),
                        getLanguage("z_0841"),
                        getLanguage("z_0891"),
                        getLanguage("z_0892"),
                        ],
                colModel : [
                        {
                            name : 'id',
                            width : 60,
                            editable : true,hidden:true
                        },
                        {
                            name : 'category',
                            width : 150,
                            editable : false
                        },{
                            name : 'name',
                            editable : false
                        },{
                            name : 'certificateName',
                            editable : false,
                        },{
                            name : 'grade',
                            editable : false
                        },
						{
                            name : 'theoryScore',
                            editable : false
                        },
						{
                            name : 'operationScore',
                            editable : false
                        },{
                            name : 'highestLevel',
                            editable : false,
                        },{
                            name : 'issuanceDate',
                            editable : false,
                            formatter : function(cellvalue,options, rowObject) { 
                                return timeNumberToDate(cellvalue)
                            },
                        },{
                            name : 'evaluationScore',
                            editable : false,
                        },{
                            name : 'issuanceUnit',
                            editable : false,
                        },{
                            name : 'certificateNumber',
                            editable : false
                        },{
                            name : 'expirationDate',
                            editable : false,
                            formatter : function(cellvalue,options, rowObject) { 
                                return timeNumberToDate(cellvalue)
                            },
                        },
                        {
                            name : 'fileName',
							formatter : function(cellvalue,options, rowObject) {
									var Fun = "onclick=downloadFile(this)";
									return "<span class='curson' " + Fun  + " fileName='"+cellvalue+"' fileID='"+rowObject[16]+"' >"+cellvalue+"</span>";
							},
                            editable : false
				        },{
                            name : 'remark',
                            hidden : true
                        },{
                            name : 'description',
                            hidden : true
                        },{
                            name : 'fileId',
                            hidden : true
                        },{
                            name : 'nameId',
                            hidden : true
                        },{
                            name : 'categoryId',
                            hidden : true
                        },],
				viewrecords : true,
				rowNum:10,
				multiselect: true,
				rowList:[10,20,30],
				pager : $("#selectQualificateTable_nav"),
				loadComplete : function() {
					var table = this;
					setTimeout(function(){	 
						updatePagerIcons(table); 
					}, 0);
				},
			});
						
		$("#selectQualificateTable").jqGrid('navGrid', "#selectQualificateTable_nav", { //navbar options
			edit : true,
			add : true,
			search : false,
			del : true,
			refresh : true,
            editfunc : function() {
                let selected = []
                let _form = {}
                let $jqgried = $("#selectQualificateTable");
                let selectid = $jqgried.jqGrid('getGridParam', 'selarrrow')[0];
                selected = $jqgried.jqGrid("getRowData", selectid);
                console.log('selected',selected);
                _form = professFormParam
                _form.form.map((el,index)=>{
                        el.value = selected[el.key]
                        if(el.type ==='openselect'){
                            el.valueid = selected[el.keyid+'Id']
                            el.relateValueid = selected[el.relateid+'Id']
                        }
                        if(el.type ==='upload'){
                            el.url = '/mainFrame/Organize/uploadProfessionalQualifyCefFile'
                            el.uploadData ={professionalQualifyId:selectid}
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
                    let _p2 ={...params,professionalQualifyId:selectid,employeeId:g_empId}
                    PostRequest('/mainFrame/Organize/addOrEditProfessionalQualification',function(data) {
                        qualificateInnerReload({id:g_empId});
                    }, _p2);
                })
            },
            addfunc : function() {
                let form = {}
                    form = professFormParam
                    form.edit = false
                    openCreateFormControl(form,function(params) {

                        console.log('提交过来的数据',params);
                        let _p = {...params,employeeId:g_empId}

                        PostRequest('/mainFrame/Organize/addOrEditProfessionalQualification',function(data) {
                            qualificateInnerReload({id:g_empId});
                        }, _p);
                    })
            },
            delfunc : function() {
                var $jqgried = $("#selectQualificateTable");
                var selectid = $jqgried.jqGrid('getGridParam', 'selarrrow');
                if (selectid.length == 0) {
                    return;
                } 
                OpenConfirmDlg(""+getLanguage("auto_1538")+"?", function() {
                    var param = {
                        "ids" : JSON.stringify(selectid)
                    };
                    PostRequest("/mainFrame/deleteProfessionalQualification",
                    function(data) {
                        if (data["result"] == 'Failed') {
                            OpenMsgDlg(data["param"]);
                        }
                        qualificateInnerReload({id:g_empId});
                    }, param);
                });
            },
            delicon : 'ace-icon fa fa-trash-o red',
		});

		resizeGirdHeight("#selectQualificateTable");	
        qualificateInnerReload({id:g_empId});
    })

    function downloadFile(target) {
        let fileID = $(target).attr('fileID')
        if(!IsNull(fileID)){
            window.open('/mainFrame/Organize/downloadCefFile?fileID='+fileID)
        }else{
            return;
        }	
    }
    function qualificateInnerReload(p){
		
		$('#selectQualificateTable').jqGrid("clearGridData");
		$("#selectQualificateTable").jqGrid('appendPostData', p);
		$("#selectQualificateTable").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid');
	}
</script>