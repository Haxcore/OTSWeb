 <%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
 <div id="importdlgcontrol" style="display:none">
 <table border="0" cellspacing="0" cellpadding="0" width="100%">
    
    <table style="border-collapse: separate; border-spacing: 0px 0px; width: 100%" cellspacing="10">
        <tr>
            <td>
                <div role="dialog" aria-modal="true" aria-label="<spring:message code='auto_1525'/>"
                    class="el-dialog el-dialog-pt-0" style="width: 772px;height:250px;">
                    <div class="el-dialog__body">
                        <section data-v-cbc705a8="" style="height: 210px;">
                            <div data-v-cbc705a8="" class="h-100 mt-10 el-col el-col-23 el-col-offset-1">
                                <div data-v-cbc705a8="" class="el-steps el-step-groups el-steps--vertical">
                                    <div data-v-cbc705a8="" class="el-step-group">
                                        <div data-v-cbc705a8="" class="el-step is-vertical" style="flex-basis: 100%;">
                                            <div class="el-step__head is-finish">
                                                <div class="el-step__line" style="margin-right: 0px;">
                                                    <i class="el-step__line-inner"
                                                        style="transition-delay: 0ms; border-width: 1px; height: 100%;"></i>
                                                </div>
                                                <div class="el-step__icon is-text">
                                                    <!---->
                                                    <div class="el-step__icon-inner">1</div>
                                                </div>
                                            </div>
                                            <div class="el-step__main">
                                                <div class="el-step__title is-finish"></div>
                                                <div class="el-step__description is-finish"></div>
                                            </div>
                                        </div>
                                        <div data-v-cbc705a8="" class="el-step-content ml-10">
                                            <p data-v-cbc705a8="" id="downloadModuleDesc">
                                               
                                            </p>
                                            <a href="" class="mt-10 inlineBlock" id="downloadModuleLink">
                                                <button type="button" 
                                                    class="el-button el-button--primary el-button--mini">
                                                    <!---->
                                                    <!---->
                                                    <span>
                                                        <spring:message code="auto_1527" />
                                                    </span>
                                                </button>
                                            </a>
    
                                        </div>
                                    </div>
                                    <div data-v-cbc705a8="" class="el-step-group">
                                        <div data-v-cbc705a8="" class="el-step is-vertical is-flex"
                                            style="flex-basis: 100%;">
                                            <div class="el-step__head is-finish">
                                                <div class="el-step__line">
                                                    <i class="el-step__line-inner"> </i>
                                                </div>
                                                <div class="el-step__icon is-text">
                                                    <!---->
                                                    <div class="el-step__icon-inner">2</div>
                                                </div>
                                            </div>
                                            <div class="el-step__main">
                                                <div class="el-step__title is-finish"></div>
                                                <div class="el-step__description is-finish"></div>
                                            </div>
                                        </div>
                                        <div data-v-cbc705a8="" class="el-step-content ml-10">
                                            <p data-v-cbc705a8="" id="chooseFileModuleDesc">
                                            </p>
                                            <div data-v-cbc705a8="" class="mt-10">
                                                <div tabindex="0" class="el-upload el-upload--text">
                                                    <form method="post" enctype="multipart/form-data" id="chooseFileModuleForm">
                                                        <button data-v-cbc705a8="" type="button" id="chooseFileModule_choose"
                                                            class="el-button el-button--primary el-button--small">
                                                            <!---->
                                                            <!---->
                                                            <span>
                                                                <spring:message code="auto_1531" />
                                                            </span>
                                                        </button>
                                                        <input type="file" name="fileData" id="chooseFileModule_chooseFile"
                                                            accept=".xls,.xlsx,.JSON,.json" class="el-upload__input">
                                                    </form>
                                                </div>
                                                <ul class="el-upload-list el-upload-list--text" id="chooseFileModule_uploadList">
                                                </ul>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </section>
                    </div>
                </div>
            </td>
        </tr>
    </table>


 </table>
 </div>

 <script type="text/javascript"  >
 var importcallback = null;

 function OpenImportDlgInner(callback, params) {
     importcallback = callback;

    
    $('#chooseFileModule_chooseFile').val('');
    $("#chooseFileModule_uploadList").empty();

     //下载模板的文档描述
    $("#downloadModuleDesc").html(params.downloadModuleDesc);
    $("#downloadModuleLink").attr("href",params.downloadModuleLink);
    $("#chooseFileModuleDesc").html(params.chooseFileModuleDesc)   


     $("#importdlgcontrol").dialog("open");
 }

 function moduleCallBack(){
    $(".btn-module-ok").removeAttr("disabled");
    $('#chooseFileModule_chooseFile').val('');
    $("#chooseFileModule_uploadList").empty();
 }
 
 $(function () {

      
    $("#chooseFileModule_choose").click(function () {
         $("#chooseFileModule_chooseFile").trigger("click");
    });

    $("#chooseFileModule_chooseFile").on('change', function () {
         var file = $("#chooseFileModule_chooseFile").val();
         var fileName = getFileName(file);
         function getFileName(o) {
             var pos = o.lastIndexOf("\\");
             return o.substring(pos + 1);
         }
         $("#chooseFileModule_uploadList").empty();
         $("<li tabindex='0' class='el-upload-list__item is-ready' >" +
             "<a class='el-upload-list__item-name'>" +
             "<i class='el-icon-document'></i>" +
             "<span >" + fileName + "</span> </a>" +
             "</li> ").appendTo($("#chooseFileModule_uploadList"));
     });

     $("#importdlgcontrol").dialog(
         {

             closeText: "" + getLanguage("0000_close") + "",
             autoOpen: false,
             width: 800,
             modal: true,
             appendTo: "form",
             title: getLanguage("auto_1525"),
             draggable: true,
             resizeable: true,
             buttons: [

                 {
                     text: getLanguage("0000_ok"),
                     "class": "btn btn-primary btn-minier btn-module-ok",
                     click: function () {

                         $(".btn-module-ok").attr("disabled", true);
                         if (IsNull($('#chooseFileModule_chooseFile').val())) {
                             OpenMsgDlg(getLanguage("auto_1539"));
                             $(".btn-module-ok").removeAttr("disabled");
                             return;
                         }
                         var file = document.querySelector('#chooseFileModule_chooseFile');
                         if (importcallback) {
                             importcallback(file.files[0],moduleCallBack);
                         }else{
                            moduleCallBack();
                         }

                        
                     }
                 },
                 {
                     text: "" + getLanguage("0000_cancle") + "",
                     "class": "btn btn-default btn-minier",
                     click: function () {
                         $("#importdlgcontrol").dialog("close");

                     }
                 }


             ],
             close: function () {

             }
     });
 });
   
 </script>
 <style>
 #importdlgcontrol	.inputTips{
    color: #909399;
    font-size: 12px;
    line-height: 20px;
    /* background: #fffbe6; */
    /* background: #f4f4f5; */
    padding-top: 2px;
}
 </style>
