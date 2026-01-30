import { Component } from "react";
import {
  PostRequest,
  openNextSetDlg,
  getLanguage,
  ShowLoading,
  HidenLoading,
  IsNull,
  OpenSelectNextEmployeeDlg,
  formatDataEx,
  getEmployeeName,
  getdepmarent,
  sGet,
  //setSelectIndexByIndex,
  // OpenselecteEmployee, 
  // getEmployeeId,
  // OpenselecteTrainGoal, 
  // OpenSelecteVideo, 
  // uploadVideoFile, 
  // openMulSelecteTeacher, 
  // OpenselectCommonTree, 
  // OpenselecteTrainPaln, 
  // OpenselectWorkFlowDlg,
  //  OpenSelecteDep, 
  //  openCourse
} from "./../../../util/request.js";
import cloneDeep from "lodash/cloneDeep";
import { ToastFunc } from "../../../util/index.js";
import { Modal } from "antd-mobile";

const role_trainGoal = "trainGoal";
const role_trainClass = "trainClass";
const role_applyCourse = "applyCourse";
const role_videoStyle = "videoStyle";
const role_videoFile = "videoFile";
const role_applyTeacher = "applyTeacher";
const role_applyLecCourse = "applyLecCourse";
const role_applyLecCourseImg = "applyLecCourseImg";
const role_applyLecCourseType = "applyLecCourseType";
const role_applyLecCourseWf = "applyLecCourseWf";
const role_applyLecCoursePlan = "applyLecCoursePlan";
const role_mulinput = "mulinput";
const role_quarters = "quarters";
const role_radio = "radio";
const role_checkbox = "checkbox";
const role_listbutton = "listbutton";
const role_employee = "employee";
const role_employee_autocomplete = "employee_autocomplete";


const role_Dep = "Dep";
const role_singleinput = "singleinput";
const role_datetime = "datetime";
const role_fulldatetime = "fulldatetime";
const role_jqgrid = "jqgrid";
const role_selectjqgrid = "selectjqgrid";
// const role_other = "other";
const role_attachment = "attachment";
// const role_provide = "provide";
// const role_othercontract = "othercontract";
const role_workclass = "workclass";
const role_fulledit = "fulledit";
const g_runInCs = "cs";

const g_runInPhone = "phone";
const g_runmode = g_runInCs; //运行环境，可选值有"cs":桌面"phone":手机

//下一步处理人信息
export function openNextDealEmployeeDetail(targetid) {
  PostRequest("workflow/getnextdealemployeedetail",
    function (data) {
      openNextSetDlg(JSON.stringify(data["data"]));
    },
    { "tableid": targetid });

}


class OpenArea {
  constructor(parentid, opertable) {
    this.operAreaControlIsShow = false;
    this.parent = opertable;

  }
  showOperAreaControl = (beShow, type, tableid) => {
    if (beShow) {
      this.operAreaControlIsShow = true;

      if (type === 1) { // 制单

        this.parent.setState({
          oper_sub: 'block',
          oper_argee: 'none',
          oper_disagree: 'none',
          oper_check: 'none',
          oper_save: 'none',
          oper_delete: 'none',
          oper_reason: 'none',
          oper_reagree: 'none',
          oper_change_value: 'none'
        });

      } else if (type === 3) {// 重新制单


        this.parent.setState({
          oper_sub: 'block',
          oper_argee: 'none',
          oper_disagree: 'none',
          oper_check: 'none',
          oper_save: 'none',
          oper_delete: 'block',
          oper_reason: 'none',
          oper_reagree: 'none',
          oper_change_value: 'none'
        });

      } else if (type === 4) {// 反审核

      } else if (type === 2) {// 审核

        this.parent.setState({
          oper_sub: 'none',
          oper_argee: 'none',
          oper_disagree: 'none',
          oper_check: 'none',
          oper_save: 'none',
          oper_delete: 'none',
          oper_reason: 'none',
          oper_reagree: 'none',
          oper_change_value: 'none'
        });

        let that = this;
        PostRequest(
          "workflow/queryoperlist",
          function (data) {

            that.parent.setState({ oper_reason: 'block' });
            if (data["oper_argee"]) {

              that.parent.setState({ oper_argee: 'block' });


            }



            if (data["oper_disagree"]) {
              that.parent.setState({ oper_disagree: 'block' });
            }


            if (data["oper_reagree"]) {
              that.parent.setState({ oper_reagree: 'block' });
            }

            if (data["oper_sub"]) {
              that.parent.setState({ oper_sub: 'block' });
            }
            if (data["oper_delete"]) {
              that.parent.setState({ oper_delete: 'block' });
            }
            if (data["oper_change"]) {

              that.parent.setState({
                oper_change: 'block',
                oper_change_value: 'block'
              });

            }

          }, {
          "tableid": tableid
        });
      }
    } else {
      // $(parentid + " .operarea").hide();
      this.operAreaControlIsShow = false;
      this.parent.setState({
        oper_sub: 'none',
        oper_argee: 'none',
        oper_disagree: 'none',
        oper_check: 'none',
        oper_save: 'none',
        oper_delete: 'none',
        oper_reason: 'none',
        oper_reagree: 'none',
        oper_change_value: 'none'
      });
    }


  }

  /*
   * 设置工作模式 mode:0 --- 制单 1 --- 审批 2 --- 浏览
   */

  // 获取操作路由选择结果
  operAreaControl_getOperResult = () => {

    let data = this.parent.state.oper_clicked;

    if (data == null) {
      return null;
    }
    let ret = {
      "oper": data,
      "desc": this.parent.state.oper_reason_value
    };

    return ret;

  }

}



class SimpleTableOper extends Component {

  // 申请人ID
  getApplyEmployeeCtrlID = () => {
    return this.state.applyemployeectrlid;
  }

  // 申请部门ID
  getApplyDepCtrlID = () => {
    return this.state.applydepctrlid;
  }

  // 单据日期
  getTableDateCtrlID = () => {
    return this.state.tabledatectrlid;
  }

  //历史表单操作记录表,表单操作记录在分页中进行查询，定义list,点击分页时进行查询
  /*TableHisLog = (parentid) => {

    var histableid = null;

    const clearhislogdata = function (parentid, id) {

      var grid = document.getElementById(parentid).getElementById(id);
      grid.jqGrid("clearGridData");

    }

    const setTableid = function (parentid, id, tableid, tabletype) {

      var grid = document.getElementById(parentid).getElementById(id);

      grid.jqGrid('appendPostData', {
        "tableid": tableid,
        "TableType": tabletype
      });
      grid.jqGrid('setGridParam', {
        datatype: 'json'
      }).trigger('reloadGrid');

    }

    const resizeHislogTable = function (parentid, id, width) {
      var grid = document.getElementById(parentid).getElementById(id);
      grid.setGridWidth(width);
    }

    const InitHislogTable = function (parentid, id) {
      histableid = id;

//"/mainFrame/workflow/tablehislog"查询历史操作表单  tableoperList




      $("#" + parentid + " .hislogtable").attr("id", id);
      $("#" + parentid + ' #' + id).jqGrid(
        {
          width: 500,
          url: '/mainFrame/workflow/tablehislog',
          datatype: 'local',
          mtype: 'post',
          postData: {
            "querycolumn": JSON.stringify(['name', 'dealtime',
              'OperName', 'dealresoult', 'Des']),
            "idcolumn": "dealtime"
          },

          colNames: ['' + getLanguage('auto_1205') + '', '' + getLanguage('auto_1206') + '', '' + getLanguage('auto_1207') + '', '' + getLanguage('auto_1208') + '', '' + getLanguage('auto_1209') + ''],
          colModel: [{
            name: 'name',
            index: 'name',
            editable: true,
            sortable: false,
            align: 'center'
          }, {
            name: 'dealtime',
            index: 'dealtime',
            editable: true,
            sortable: true,
            align: 'center'
          }, {
            name: 'OperName',
            index: 'OperName',
            editable: true,
            sortable: false,
            align: 'center'
          }, {
            name: 'dealresoult',
            index: 'beforeKeeperDep',
            editable: true,
            sortable: false,
            align: 'center'
          }, {
            name: 'Des',
            index: 'Des',
            editable: true,
            sortable: false,
            align: 'center'
          }],
          pager: '#' + parentid + ' #' + id + '_nav',
          onSelectAll: function (aRowids, status) {
          },
          loadComplete: function () {
          },
          sortname: "dealtime",
          sortorder: "desc"
        });

    }

  }*/


  // 自定义模版的容器div id
  getcustompartid = () => {
    return this.state.custompartid;
  }

  // 返回自定义模版配置
  getcustompartcfgdata = () => {
    return this.state.custompartcfgdata;
  }

  clearTable = () => {
  }

  resetcustompartvalue = (data) => {
  }
  // 获取自定义模版值
  getcustompartdata = (parentid) => {
  }

  open = (operation) => {

    this.option = operation;
    this.mode = operation["mode"]; // 0表示制定, 1表示审批,
    this.tableid = operation["tableid"]; // 表单编号
    this.tabletype = operation["tabletype"];
    this.content = operation["content"];
    this.actionStartId = operation["actionStartId"];


    this.OkCallbackForOut = operation["callback"]; // 通知外部表单已被正确提交

    this.initdata = operation["initdata"];

    // if (!this.isinitmenu) {
    //   this.isinitmenu = true;

    //   var menuItem = this.getOperMenuItem();

    //   menuItem = menuItem.concat(this.getMenuItem());

    //   if (menuItem != null) {

    //     $("#" + this.ID).before(
    //       "<div   id='" + this.ID + "_menu'></div>");


    //     $("#" + this.ID + "_menu").jqxMenu({
    //       width: "99%",
    //       height: 35,
    //       source: menuItem,
    //       theme: "light"
    //     }).on('itemclick', function (event) {
    //       tableoper.MenuSelect($(event.args).attr("id"));
    //     });
    //   }

    // }

    this.OpenDlg(operation["tableid"]);

  }

  gethislogparentid = () => {
  }

  gethislogtableid = () => {

  }

  initRules = () => {
  };

  init = () => {
    this.initRules();
  }

  getVaildGroupName = () => {
    return "";
  }

  // 设置打印数据
  SetPrintData = () => {
  };

  checkotherdata = () => {
    return true;
  }
  getjqGridBussionId = () => {
    return null;
  };

  dataIsVaild = () => {
    return this.checkotherdata();
  }

  canCloseDlg = () => {
    return false;
  }

  initTableOperBase = (data) => {
    this.iniTableOther(data);
  }

  // 表单生效
  TableIsOK = (tableid) => {
  }

  iniTableOther = (data) => {
  }

  reloadtabledata = (ret) => {

    this.tableid = ret["tableid"];
    this.mode = 1;
    this.OpenDlg(this.tableid);

    if (this.OkCallbackForOut ) {

      Modal.alert('操作成功', "是否退出？",
      [
          {
              text: '取消', onPress: () => {
              }
          },
          {
              text: '确定', onPress: () => {
                this.OkCallbackForOut();
              }
          }
      ]);


      
    }

  }

  opendialog = () => {

  }

  // 返回菜单项
  getMenuItem = () => {
    return [];
  }

  // 设置菜单选中回调
  MenuSelectCallback = (ret) => {
  }

  getOperMenuItem = () => {

  }
  // 校验 
  checkData = (that, oper) => {
    let operresult = null;
    if (typeof (oper) == 'undefined') {
      operresult = this.OperAreaOperArea.operAreaControl_getOperResult();
    } else {
      operresult = oper;
    }
    const arr = ["disagree", "delete", "check"];
    if (arr.indexOf(operresult["oper"]) < 0) {
      if (this.canCloseDlg() || !this.dataIsVaild()) {
        return false;
      }
    }

    return true;

  }

  OkCallback = async (that, oper) => {
    let operresult = null;
    if (typeof (oper) == 'undefined') {
      operresult = this.OperAreaOperArea.operAreaControl_getOperResult();
    } else {
      operresult = oper;
    }
    let tabledata = null;
    let requestParam = null;
    let tableoper = this;
    tabledata = await tableoper.getTabledata();//获取表单待提交的数据,这一过程可能需要提交文件，所以使用await

    if (!IsNull(tabledata) && tabledata === 'CheckFalseTag') {//验证失败标识
      return false;
    }


    let varcustompartdata = tableoper.getcustompartdata(tableoper.getcustompartid());
    if (varcustompartdata != null) {
      tabledata["custompartdata"] = (varcustompartdata["data"]);
      tabledata["custompartrole"] = (varcustompartdata["role"]);
    }

    if (tableoper.mode === 0) {
      requestParam = {
        "version": "-1",
        "actionStartId": this.actionStartId,
        "typeid": "ffff",
        "TableType": tableoper.tabletype,
        "wfid": tableoper.wfid,
        "tableno": this.tableid//$("[role='tableid']", $("#" + tableoper.ID)).val()
      };
      if (operresult != null) {
        requestParam["oper"] = operresult["oper"];
        requestParam["operdesc"] = operresult["desc"];
      }
      if (requestParam["oper"] === "save") {
        requestParam["oper"] = "" + getLanguage("auto_1216") + "";
      }
     
      for (let key in tabledata) {
        requestParam[key] = tabledata[key];
      }

    } else if (tableoper.mode === 1) {

      requestParam = {
        "version": tableoper.version,
        "typeid": tableoper.tableid,
        "TableType": tableoper.tabletype,
        "oper": operresult,
        "wfid": tableoper.wfid
      };

      if (operresult != null) {
        requestParam["oper"] = operresult["oper"];
        requestParam["operdesc"] = operresult["desc"];
        requestParam["employeeidlist"] = operresult["employeeidlist"];
      }
      
      for (let ke in tabledata) {
        requestParam[ke] = tabledata[ke];
      }

    }

    requestParam["ApplyEmployeeID"] = "";
    if (!IsNull(tableoper.getApplyEmployeeCtrlID()) && !IsNull(tableoper.state[tableoper.getApplyEmployeeCtrlID()])) {
      requestParam["ApplyEmployeeID"] =
        tableoper.state[tableoper.getApplyEmployeeCtrlID()].editApplyNameid;

    }

    requestParam["ApplyDepID"] = "";
    if (!IsNull(tableoper.getApplyDepCtrlID()) && !IsNull(tableoper.state[tableoper.getApplyDepCtrlID()])) {
      requestParam["ApplyDepID"] =
        tableoper.state[tableoper.getApplyDepCtrlID()].value;
    }

    requestParam["TableDate"] = "";
    if (!IsNull(tableoper.getTableDateCtrlID()) && !IsNull(tableoper.state[tableoper.getTableDateCtrlID()])) {
      requestParam["TableDate"] =
        tableoper.state[tableoper.getTableDateCtrlID()].value;
    }
    ShowLoading();
    PostRequest("workflow/subtable", function (data) { }, requestParam).then((data) => {
      HidenLoading();
      if (data["result"] === "Failed") {
        if (data["param"] === "neednext") {
          OpenSelectNextEmployeeDlg(function (next) {
            
           
            //打开人员选择对话框
            that.setState({openDraw:false,dialogTyle :'SelectEmployee'});//关闭抽屉，显示人员对话框

            let cloneCallBackFun=cloneDeep(that.state.callBackFun);
            cloneCallBackFun.okfunction=(id,value)=>{
          
              requestParam["nextdeal"] = id;
              ShowLoading();
              PostRequest("workflow/subtable", function (result) {
                HidenLoading();
                that.setState({openDraw:true,dialogTyle :''});//打开抽屉，关闭人员对话框
                if (result["result"] === "Failed") {
                   ToastFunc({content:result["param"]});
                } else {
                  that.reloadtabledata(result);
                  openNextSetDlg(result["pending"]);//列表显示待审批的人员
                }
                
              }, requestParam);

            }
            that.setState({dialogTitle:"选择审批人",callBackFun:cloneCallBackFun});
          })
        } else {
          ToastFunc({content:data["param"]});
        }
      } else {
        // $("#" + that.ID).dialog("close");
        that.reloadtabledata(data);
        if (!IsNull(data["TableIsOk"])) {
          that.TableIsOK(data["tableid"]);
        }
        if (operresult["oper"] === "" + getLanguage("auto_1217") + "") {
          //ToastFunc({content: getLanguage("auto_1218")});

        } else {
          openNextSetDlg(data["pending"]);
        }
      }
    });
  }

  OpenCurWFDlg = () => {
  }

  otherresize = () => {
  }

  getInitTimeID = () => {
    return null;
  }

  resizeDlg = () => {
  }

  // 返回表单中附件对象
  getattachmentobj = (id) => {// 通过附件id,返回附件对象
    return null;
  }

  fieldvaludchange = (id) => {
  }

  // 控件对象值变化回调
  initctrlstate = (mode) => {

    let that = this;

    ShowLoading();

    PostRequest("workflow/queryeditfieldbytableStep", function (data) {


      //表单中的可编辑区域
      data["canedit"] = JSON.parse(data["canedit"]);

      HidenLoading();

      that.caneditforstep = [];

      //表单中默认可编辑区域
      data["field"] = JSON.parse(data["field"]);

      //data["field"]中时设置所有组件的初始化状态，页面中组件的state打开时自动为初始化状态，不必重新初始化

      for (let index in data["field"]) {


        let value = data["field"][index];
        
        let tempKey = value["ctrlid"];

        let ntmp = cloneDeep(that.state[tempKey]);
        //设置不可编辑
        ntmp.editable = false;
        that.setState({ [tempKey]: ntmp });//统一设置state
      
      }


      // for (let index in data["field"]) {
      //   let value = data["field"][index];
      //   let tempKey = value["ctrlid"];

      //   let param = null;
      //   if (value["param"] !== "" && value["param"] != null && typeof (value["param"]) != 'undefined') {

      //     param = value["param"];
      //   }


      //   if (value["role"] === role_datetime) {


      //     //$temp.attr("readOnly", "readOnly").datepicker("destroy");
      //     temp.setAttribute("disabled", "disabled");


      //     if (that.mode === 0) {
      //       temp.value = "";


      //       if (param != null && typeof (param["curdate"]) != "undefined") {


      //         if (param["curdate"]) {
      //           var date = new Date();
      //           temp.value = formatDataEx(date, "yyyy-MM-dd");
      //         }
      //         if (param["bussiondate"]) {

      //           // $temp.val(GetBussionDate());
      //         }
      //       }
      //     }



      //   }
      //   if (value["role"] === role_fulldatetime) {
      //     if (g_runInPhone === g_runmode) {
      //       temp.removeAttribute("data-field");
      //       temp.removeAttribute("data-format");

      //     }
      //     else {

      //       //$temp.attr("readOnly", "readOnly").datetimepicker("destroy");

      //       temp.setAttribute("readOnly", "readOnly");

      //     }
      //     if (that.mode === 0) {
      //       temp.value = "";
      //     }

      //   }


      //   if (value["role"] === role_attachment) {


      //     if (that.getattachmentobj(value["ctrlid"]) != null) {
      //       that.getattachmentobj(value["ctrlid"]).attachmentmode(1);
      //       if (that.mode === 0) {
      //         that.getattachmentobj(value["ctrlid"]).setuplaodctrl([]);
      //       }
      //     }
      //    continue;
      //   }

      //   if (value["role"] === role_checkbox) {
      //     temp.setAttribute("disabled", "disabled");

      //     document.querySelector("#" + value["ctrlid"] ).style.display = 'none';
      //     if (that.mode === 0) {
      //       temp.checked = false;

      //     }

      //     continue;
      //   }

      //   if (value["role"] === role_singleinput || value["role"] === role_mulinput || value["role"] === role_applyLecCourse) {
      //     temp.setAttribute("readOnly", "readOnly");

      //     if (value["role"] === role_applyLecCourse) {
      //       document.querySelector("#" + value["ctrlid"] + "Btn").onClick = function () { };

      //     }

      //     if (that.mode === 0) {
      //       temp.value = "";
      //       if (value["role"] === role_applyLecCourse) {
      //         document.querySelector("#" + value["ctrlid"]).value = "";
      //         document.querySelector("#" + value["ctrlid"] + "id").value = "";
      //       }

      //     }

      //   }
      //   if (value["role"] === role_jqgrid) {
      //     document.querySelector("#" + value["ctrlid"]).setAttribute("canedit", "false");
      //     if (g_runmode === g_runInCs) {
      //       document.querySelector("#add_" + value["ctrlid"]).style.display = 'none';
      //       document.querySelector("#edit_" + value["ctrlid"]).style.display = 'none';
      //       document.querySelector("#del_" + value["ctrlid"]).style.display = 'none';

      //       if (that.mode === 0) {

      //         document.querySelector("#" + value["ctrlid"]).jqGrid("clearGridData");

      //       }
      //     }
      //     else {
      //       document.querySelector("." + value["ctrlid"] + "_add").style.display = 'none';
      //       document.querySelector("." + value["ctrlid"] + "_edit").style.display = 'none';
      //       document.querySelector("." + value["ctrlid"] + "_del").style.display = 'none';
      //       document.querySelector("." + value["ctrlid"]).setAttribute("mode", "readOnly");

      //       if (that.mode === 0) {
      //         document.querySelector("#" + value["ctrlid"] + " ul").innerHTML = "";
      //         document.querySelector("#" + value["ctrlid"] + " ul").listview("refresh");
      //       }

      //     }

      //     continue;

      //   }
      //   if (value["role"] === role_selectjqgrid) {
      //     if (g_runmode === g_runInCs) {
      //       if (that.mode === 0) {

      //         document.querySelector("#" + value["ctrlid"]).jqGrid("clearGridData");
      //       }
      //     }
      //     else {
      //       document.querySelector("." + value["ctrlid"] + "_add").style.display = 'none';
      //       document.querySelector("." + value["ctrlid"] + "_edit").style.display = 'none';
      //       document.querySelector("." + value["ctrlid"] + "_del").style.display = 'none';
      //       document.querySelector("." + value["ctrlid"]).setAttribute("mode", "readOnly");

      //       if (that.mode === 0) {

      //         document.querySelector("#" + value["ctrlid"] + " ul").innerHTML = "";
      //         document.querySelector("#" + value["ctrlid"] + " ul").listview("refresh");
      //       }

      //     }

      //     continue;
      //   }
      //   if (value["role"] === role_listbutton) {


      //     if (g_runmode === g_runInPhone) {
      //       // $temp.selectmenu("disable");

      //       temp.style.pointerEvents = "none";
      //     }
      //     else {
      //       temp.setAttribute("disabled", "disabled");
      //     }



      //     if (that.mode === 0) {

      //       setSelectIndexByIndex(value["ctrlid"], 0);

      //       that.fieldvaludchange(value["ctrlid"]);
      //     }


      //     continue;
      //   }
      //   else if (value["role"] === role_radio) {

      //     document.getElementsByName(value["ctrlid"]).setAttribute("disabled", "disabled");
      //     document.querySelector("#" + value["ctrlid"] ).style.display = "none";

      //     if (that.mode === 0) {

      //       //$temp.prop({ checked: false });

      //     }

      //     continue;

      //   }



      //   if (value["role"] === role_employee) {

      //     temp.onClick = function () { };
      //     if (that.mode === 0) {

      //       let valTarget = value["ctrlid"];
      //       that.state[valTarget].value = '';
      //       that.setState({ valTarget: that.state[value["ctrlid"]]});



      //       // document.querySelector("#" + value["ctrlid"] + "id").value = "";
      //       if (typeof (param["refdepid"]) != 'undefined') {
      //         document.querySelector("#" + param["refdepid"]).value = "";
      //         document.querySelector("#" + param["refdepid"] + "id").value = "";
      //       } if (typeof (param["refquarterid"]) != 'undefined') {
      //         document.querySelector("#" + param["refquarterid"]).value = "";
      //       }

      //       if (typeof (param["refcominid"]) != 'undefined') {
      //         document.querySelector("#" + param["refcominid"]).value = "";
      //       }



      //     }
      //   }

      //   if (value["role"] === role_trainGoal || value["role"] === role_trainClass || value["role"] === role_applyCourse || value["role"] === role_videoStyle || value["role"] === role_videoFile || value["role"] === role_applyTeacher ||
      //     value["role"] === role_applyLecCourseImg || value["role"] === role_applyLecCourseType || value["role"] === role_applyLecCourseWf || value["role"] === role_applyLecCoursePlan) {

      //     if (value["role"] === role_videoFile) {
      //       temp.setAttribute("candelfile", "false");
      //       document.querySelector("#" + value["ctrlid"] + "Btn").onClick = function () { };
      //     }

      //     if (value["role"] === role_applyLecCourseImg) {
      //       document.querySelector("#" + value["ctrlid"]).setAttribute("disabled", "disabled");
      //     }

      //     temp.onClick = function () { };
      //     if (that.mode === 0) {

      //       document.querySelector("#" + value["ctrlid"]).value = "";
      //       // document.querySelector("#" + value["ctrlid"] + "id").value = "";

      //       /*if(value["role"] == role_applyLecCourse ){
      //         $('#' + value["ctrlid"] + "name").val("");
      //       }*/



      //     }
      //   }

      //   if (value["role"] === role_employee_autocomplete) {
      //     document.querySelector("#" + value["ctrlid"]).setAttribute("readOnly", "readOnly");
      //     document.querySelector("#" + value["ctrlid"] + "_b").onClick = function () { };
      //     if (that.mode === 0) {

      //       document.querySelector("#" + value["ctrlid"]).value = "";
      //       document.querySelector("#" + value["ctrlid"] + "id").value = "";
      //       if (typeof (param["refdepid"]) != 'undefined') {
      //         document.querySelector("#" + param["refdepid"]).value = "";
      //         document.querySelector("#" + param["refdepid"] + "id").value = "";
      //       } if (typeof (param["refquarterid"]) != 'undefined') {
      //         document.querySelector("#" + param["refquarterid"]).value = "";
      //       }

      //       if (typeof (param["refcominid"]) != 'undefined') {
      //         document.querySelector("#" + param["refcominid"]).value = "";
      //       }
      //     }
      //   }

      //   if (value["role"] === role_quarters || value["role"] === role_Dep || value["role"] === role_workclass) {
      //     temp.onClick = function () { };
      //     if (that.mode === 0) {
      //       document.querySelector("#" + value["ctrlid"]).value = "";
      //       document.querySelector("#" + value["ctrlid"] + "id").value = "";

      //     }
      //   }

      //   // temp.className=temp.className.replace(new RegExp('(\\s|^)'+that.getVaildGroupName()+'(\\s|$)')," ");
      //   temp.classList.remove(that.getVaildGroupName());

      //   var child = document.querySelector("#" + value["ctrlid"] );
      //   if(child){
      //     child.parentNode.removeChild(child);
      //   }

      // }

      if (mode === 1) {
        data["canedit"] = data["field"];
      }
      else if (mode === 2) {
        that.initctrlstateinner(data);
        return;
      }
      that.caneditforstep = data["canedit"];

      //data["canedit"]中的是页面组件的可编辑状态

      for (let index in data["canedit"]) {


        let value = data["canedit"][index];
        let tempKey = value["ctrlid"];
       

  

        //设置是否必填
        let bmustDo = false;
        if (value["required"] === "0000_required" ||
          value["required"] === "required" ||
          value["required"] === "Required" ||
          value["required"] === "必填") {
          bmustDo = true;
        }


        let ntmp = cloneDeep(that.state[tempKey]);
        ntmp.bmustDo = bmustDo;
         //设置可编辑
        ntmp.editable = true;
        that.setState({ [tempKey]: ntmp });//统一设置state



        let param = null;
        // if (value["param"] !== "" && value["param"] != null && typeof (value["param"]) != 'undefined') {
        //   param = value["param"];
        // }

        // if (value["role"] === role_attachment) {
        //   if (that.getattachmentobj(value["ctrlid"]) != null) {
        //     that.getattachmentobj(value["ctrlid"]).attachmentmode(0);
        //   }
        // }

        // if (value["role"] === role_fulledit) {
        //   that.getattachmentobj(value["ctrlid"]).readOnly(false);
        // }


        // if (value["role"] === role_checkbox) {
        //   temp.removeAttribute("disabled");

        //   if (value["required"] === "0000_required") {
        //     document.querySelector("#" + value["ctrlid"]).style.display = "inline";
        //   }
        //   continue;
        // }
        // else if (value["role"] === role_radio) {

        //   document.querySelector("input[type=radio][name=" + value["ctrlid"] + "]").removeAttribute("disabled");

        //   if (value["required"] === "0000_required") {
        //     document.querySelector("#" + value["ctrlid"] ).style.display = "inline";

        //   }
        //   continue;
        // }


        // if (value["role"] === role_listbutton) {

        //   temp.removeAttribute("disabled");
        //   temp.onChange = function () {
        //     that.fieldvaludchange(value["ctrlid"]);
        //   }
        //   continue;
        // }

        // if (value["role"] === role_datetime) {
        //   temp.removeAttribute("disabled");
        //   temp.removeAttribute("readOnly").datepicker({
        //     changeMonth: true,
        //     changeYear: true,
        //     yearRange: "c-70:c+20", showWeek: true
        //   });
        // }

        // if (value["role"] === role_fulldatetime) {
        //   temp.removeAttribute("readOnly").datetimepicker({
        //     onClose: function () {
        //       that.fieldvaludchange(value["ctrlid"]);
        //     }
        //   });
        // }


        // if (value["role"] === role_jqgrid) {
        //   document.querySelector('#' + value["ctrlid"]).setAttribute("canedit", "true");
        //   document.querySelector("#add_" + value["ctrlid"]).style.display = "inline";
        //   document.querySelector("#edit_" + value["ctrlid"]).style.display = "inline";
        //   document.querySelector("#del_" + value["ctrlid"]).style.display = "inline";
        //   continue;
        // }

        // if (value["role"] === role_attachment) {
        //   continue;
        // }
        // if (value["role"] === role_selectjqgrid) {
        //   continue;
        // }

        // if (value["role"] === role_employee_autocomplete) {


        //   document.querySelector("#" + value["ctrlid"]).removeAttribute("readOnly");
        //   if (param != null && typeof (param["curemployee"]) != 'undefined') {
        //     if (param["curemployee"] && (temp.value === "" || typeof (temp.value) == 'undefined')) {


        //       temp.value = getEmployeeName();
        //       document.querySelector("#" + value["ctrlid"] + "id").value = getEmployeeId();

        //       if (typeof (param["refdepid"]) != 'undefined') {
        //         document.querySelector("#" + param["refdepid"]).value = getdepmarent();
        //         // $("#" + param["refdepid"] + "id").val(getdepmarentid());
        //       }



        //       if (typeof (param["refquarterid"]) != 'undefined') {
        //         // $("#" + param["refquarterid"]).val(getquarters());
        //       }
        //       if (typeof (param["refcominid"]) != 'undefined') {
        //         // $("#" + param["refcominid"]).val(getcomin());
        //       }


        //       that.fieldvaludchange(value["ctrlid"]);

        //     }



        //   }
        //   // autoComplete($("#" + value["ctrlid"]),
        //   //   "/server/AjaxEmployeeServer.aspx?oper=queryEmployeeautocomplete", null,
        //   //   function (rightitem) {

        //   //     if (rightitem == null) {

        //   //       $("#" + value["ctrlid"]).val("");
        //   //       $("#" + value["ctrlid"] + "id").val("");

        //   //       if (typeof (param["refdepid"]) != 'undefined') {
        //   //         $("#" + param["refdepid"]).val("");
        //   //         $("#" + param["refdepid"] + "id").val("");
        //   //       }
        //   //       if (typeof (param["refquarterid"]) != 'undefined') {
        //   //         $("#" + param["refquarterid"]).val("");
        //   //       }
        //   //       if (typeof (param["refcominid"]) != 'undefined') {
        //   //         $("#" + param["refcominid"]).val("");
        //   //       }

        //   //       that.fieldvaludchange(value["ctrlid"]);
        //   //       return;
        //   //     }

        //   //     $("#" + value["ctrlid"]).val(rightitem["name"]);
        //   //     $("#" + value["ctrlid"] + "id").val(rightitem["id"]);

        //   //     if (typeof (param["refdepid"]) != 'undefined') {
        //   //       $("#" + param["refdepid"]).val(rightitem["dep"]);
        //   //       $("#" + param["refdepid"] + "id").val(rightitem["depid"]);
        //   //     }
        //   //     if (typeof (param["refquarterid"]) != 'undefined') {
        //   //       $("#" + param["refquarterid"]).val(rightitem["quarter"]);
        //   //     }
        //   //     if (typeof (param["refcominid"]) != 'undefined') {
        //   //       $("#" + param["refcominid"]).val(rightitem["comin"]);
        //   //     }

        //   //     that.fieldvaludchange(value["ctrlid"]);




        //   //   }

        //   // );



        //   document.querySelector("#" + value["ctrlid"] + "_b").onClick = function () {

        //     if (param != null && !param["multiselect"]) {

        //       OpenselecteEmployee(function (selected) {

        //         if (selected.length > 0) {
        //           selected = selected[0];
        //         }


        //         temp.value = selected["name"];
        //         document.querySelector("#" + value["ctrlid"] + "id").value = selected["id"];

        //         if (typeof (param["refdepid"]) != 'undefined') {
        //           document.querySelector("#" + param["refdepid"]).value = selected["dep"];
        //           document.querySelector("#" + param["refdepid"] + "id").value = selected["depid"];
        //         }
        //         if (typeof (param["refquarterid"]) != 'undefined') {
        //           document.querySelector("#" + param["refquarterid"]).value = selected["quarters"];
        //         }



        //         that.fieldvaludchange(value["ctrlid"]);
        //         // $('#credentailunRegTable_productlisttable').jqGrid("clearGridData");

        //       }, null, false);
        //     }
        //     else {
        //       var tempid = document.querySelector("#" + value["ctrlid"] + "id");
        //       OpenselecteEmployee(function (selected) {

        //         temp.value = selected["name"];



        //         tempid.value = selected["id"];

        //         that.fieldvaludchange(value["ctrlid"]);

        //       }, null, true, tempid.value.split(","), temp.value.split(","));
        //     }







        //   }
        // }
        let ntemp = cloneDeep(that.state[tempKey]);
        if (value["role"] === role_trainGoal) {

          //方法待实现
          ntemp.onClick = () => {
            // OpenselecteTrainGoal((selected)=>{
            //   // temp.value = selected["title"];
            //   // document.querySelector("#" + value["ctrlid"] + "id").value = selected["id"];

            //   // that.fieldvaludchange(value["ctrlid"]);

            // }, null, false);
          }
          that.setState({ [tempKey]: ntemp });

        }

        if (value["role"] === role_videoStyle) {

          ntemp.onClick = function () {
            console.log("click employee");
            that.setState({openDraw:false,dialogTyle :'SelectVideoTree'});
            
            let cloneCallBackFun=cloneDeep(that.state.videoDlgCallBackFun);
            cloneCallBackFun.okfunction=(id,value)=>{

              let vid=tempKey+"id";
              ntemp[vid]=id;
              ntemp.value=value;
              that.setState({ [tempKey]: ntemp },()=>{
                that.setState({openDraw:true,dialogTyle :''});//打开抽屉，关闭对话框
              });
            }
            that.setState({dialogTitle:"选择视频类别",videoDlgCallBackFun:cloneCallBackFun});//关闭抽屉，显示人员对话框
          }
          that.setState({ [tempKey]: ntemp });
        }

        // if (value["role"] === role_videoFile) {
        //   document.querySelector("#p_fileupload").setAttribute("candelfile", "true");
        //   document.querySelector('#' + value["ctrlid"] + "Btn").onClick = uploadVideoFile;
        // }

        if (value["role"] === role_applyTeacher) {//选择讲师

          ntemp.onClick = function () {

            // openMulSelecteTeacher(function (data) { //打开多选讲师选择对话框窗口
            //   document.querySelector("#" + value["ctrlid"] + "id").value = '';
            //   temp.value = '';
            //   // var param = {
            //   //   "data": JSON.stringify(data)
            //   // };
            //   var jsonObj = '';
            //   var teachername = '';
            //   for (let v in data) {
            //     teachername += v.name + ",";
            //     jsonObj += v.id + "##";
            //   }
            //   document.querySelector("#" + value["ctrlid"] + "id").value = jsonObj;
            //   temp.value = teachername;
            //   that.fieldvaludchange(value["ctrlid"]);
            //});
          }
          that.setState({ [tempKey]: ntemp });
        }

        if (value["role"] === role_applyLecCourseImg) {//上传课程图像
          //temp.removeAttribute("disabled");

          ntemp.onClick = function () {
            that.fieldvaludchange(value["ctrlid"]);
          }
          that.setState({ [tempKey]: ntemp });
        }

        if (value["role"] === role_applyLecCourseType) {//课程分类

          ntemp.onClick = function () {

            // OpenselectCommonTree(function (data) {

            //   document.querySelector("#" + value["ctrlid"] + "id").value = data["id"];
            //   temp.value = data["name"];
            //   that.fieldvaludchange(value["ctrlid"]);
            // }, {
            //   "url": "trainWeb/queryTypeTree",
            //   "rootid": 2
            // });
          }
          that.setState({ [tempKey]: ntemp });
        }



        if (value["role"] === role_applyLecCourseWf) {//流程

          ntemp.onClick = function () {
            //   OpenselectWorkFlowDlg(function (data) {
            //     temp.value = data["name"] + " " + getLanguage("auto_1219") + ":" + data["wfVersion"];
            //     document.querySelector("#" + value["ctrlid"] + "id").value = data["id"];
            //     that.fieldvaludchange(value["ctrlid"]);
            //   });
          }
          that.setState({ [tempKey]: ntemp });
        }

        if (value["role"] === role_applyLecCoursePlan) {//培训计划

          ntemp.onClick = function () {

            // OpenselecteTrainPaln(function (data) {
            //   temp.value = data["name"];
            //   document.querySelector("#" + value["ctrlid"] + "id").value = data["id"];
            //   that.fieldvaludchange(value["ctrlid"]);
            // });
          }
          that.setState({ [tempKey]: ntemp });
        }

        if (value["role"] === role_employee) {

          // if (param != null && typeof (param["curemployee"]) != 'undefined') {
          //   if (param["curemployee"] && (temp.value === "" || typeof (temp.value) == 'undefined')) {
          //     temp.value = getEmployeeName();
          //     document.querySelector("#" + value["ctrlid"] + "id").value = getEmployeeId();

          //     if (typeof (param["refdepid"]) != 'undefined') {
          //       document.querySelector("#" + param["refdepid"]).value = getdepmarent();
          //       // $("#" + param["refdepid"] + "id").val(getdepmarentid());
          //     }



          //     if (typeof (param["refquarterid"]) != 'undefined') {
          //       // $("#" + param["refquarterid"]).val(getquarters());
          //     }
          //     if (typeof (param["refcominid"]) != 'undefined') {
          //       // $("#" + param["refcominid"]).val(getcomin());
          //     }


          //     that.fieldvaludchange(value["ctrlid"]);

          //   }



          // }
          
          ntemp.onClick = function () {
               
            console.log("click employee");
            that.setState({openDraw:false,dialogTyle :'SelectEmployee'});
            
            let cloneCallBackFun=cloneDeep(that.state.callBackFun);
            cloneCallBackFun.okfunction=(id,value)=>{

              let vid=tempKey+"id";
              ntemp[vid]=id;
              ntemp.value=value;
              that.setState({ [tempKey]: ntemp },()=>{
                that.setState({openDraw:true,dialogTyle :''});//打开抽屉，关闭人员对话框
              });
            }
            that.setState({dialogTitle:"选择人员",callBackFun:cloneCallBackFun});//关闭抽屉，显示人员对话框

            

  
          }
          that.setState({ [tempKey]: ntemp });
        }

        if (value["role"] === role_applyCourse) {
          
          ntemp.onClick = function () {
            
               
            console.log("click role_applyCourse");
            that.setState({openDraw:false,dialogTyle :'SelectApplyCourse'});
            
            let cloneCourseDlgCallBackFun=cloneDeep(that.state.courseDlgCallBackFun);
            cloneCourseDlgCallBackFun.okfunction=(id,value)=>{
              let vid=tempKey+"id";
              ntemp[vid]=id;
              ntemp.value=value;
              that.setState({ [tempKey]: ntemp },()=>{
                that.setState({openDraw:true,dialogTyle :''});//打开抽屉，关闭话框
              });
            }
            that.setState({dialogTitle:"选择课程",courseDlgCallBackFun:cloneCourseDlgCallBackFun});//关闭抽屉，显示人员对话框
          }
          that.setState({ [tempKey]: ntemp });
        }
        if (value["role"] === role_trainClass) {
          ntemp.onClick = function () {
                     
            console.log("click role_trainClass");
            that.setState({openDraw:false,dialogTyle :'SelectApplyClass'});
            
            let cloneClassDlgCallBackFun=cloneDeep(that.state.classDlgCallBackFun);
            cloneClassDlgCallBackFun.okfunction=(id,value)=>{
              let vid=tempKey+"id";
              ntemp[vid]=id;
              ntemp.value=value;
              that.setState({ [tempKey]: ntemp },()=>{
                that.setState({openDraw:true,dialogTyle :''});//打开抽屉，关闭话框
              });
            }
            that.setState({dialogTitle:"选择班级",classDlgCallBackFun:cloneClassDlgCallBackFun});//关闭抽屉，显示人员对话框
          }
          that.setState({ [tempKey]: ntemp });
        }

        if (value["role"] === role_quarters) {

          // if (param != null && typeof (param["curquarters"]) != 'undefined') {
          //   if (param["curquarters"] && (temp.value === "" || typeof (temp.value) == 'undefined')) {
          //     // $temp.val(getquarters());
          //     // $("#" + value["ctrlid"] + "id").val(getquartersid());
          //     that.fieldvaludchange(value["ctrlid"]);
          //   }
          // }

          ntemp.onClick = function () {

            // if (param != null && param["dependdepctrid"] !== "" && typeof (param["dependdepctrid"]) != 'undefined') {

            //   if (document.querySelector("#" + param["dependdepctrid"]).value === "") {
            //     Toast.info(getLanguage("0000_okdlg") + ", " + getLanguage("auto_1220"));
            //     return;
            //   }
            // }
            // if (param != null && !param["multiselect"]) {

            //   // OpenQuarterBrowser(

            //   //   function (ret) {

            //   //     if (ret == null) {
            //   //       return;
            //   //     }

            //   //     $("#" + value["ctrlid"]).val(ret['QuarterName']);
            //   //     $("#" + value["ctrlid"] + "id").val(ret['QuarterID']);

            //   //   }, $("#" + param["dependdepctrid"]).val()
            //   // );



            // }
            // else {
            //   //var $tempid = $("#" + value["ctrlid"] + "id");
            //   // OpenQuarterBrowser(function (tdata) {


            //   //   if (tdata.length == 0) {
            //   //     return;
            //   //   }

            //   //   $temp.val(tdata["name"]);



            //   //   $tempid.val(tdata["id"]);



            //   //   that.fieldvaludchange(value["ctrlid"]);

            //   // }, null, true, $tempid.val().split(","), $temp.val().split(","));
            // }

          }
          that.setState({ [tempKey]: ntemp });



        }

        if (value["role"] === role_Dep) {
          // var $tempid = $("#" + value["ctrlid"] + "id");

          // if (param != null && typeof (param["curdep"]) != 'undefined') {
          //   if (param["curdep"] && (temp.value === "" || typeof (temp.value) == 'undefined')) {
          //     temp.value = getdepmarent();

          //     // $("#" + value["ctrlid"] + "id").val(getdepmarentid());
          //     that.fieldvaludchange(value["ctrlid"]);
          //   }

          // }

          if (param != null && !param["multiselect"]) {
            ntemp.onClick = function () {
              // OpenSelecteDep(
              //   function (data) {
              //     temp.value = data['Name'];
              //     document.querySelector("#" + value["ctrlid"] + "id").value = data['ID'];
              //     that.fieldvaludchange(value["ctrlid"]);
              //   }
              // );
            }
            that.setState({ [tempKey]: ntemp });
          }
          else {

            // $temp.click(function () {
            //   {
            //     OpenSelecteMutliDep(

            //       function (CurDepInfo) {

            //         $temp.val("");
            //         $tempid.val("");

            //         $.each(CurDepInfo, function (index, value) {
            //           if ($temp.val() == "") {
            //             $temp.val(value["value"]);
            //             $tempid.val(value["id"]);
            //           }
            //           else {
            //             $temp.val($temp.val() + "," + value["value"]);
            //             $tempid.val($tempid.val() + "," + value["id"]);
            //           }

            //         });
            //         that.fieldvaludchange(value["ctrlid"]);

            //       }
            //       , "/server/AjaxDepServer.aspx", { "oper": "queryDepFroMutilSelect" }, true, $tempid.val().split(","),
            //       $temp.val().split(",")
            //     );

            //   }

            // }

            // );
          }

        }

        if (value["role"] === role_singleinput || value["role"] === role_mulinput || value["role"] === role_applyLecCourse) {
          // if (param != null && typeof (param["defalut"]) != 'undefined') {

          //   document.querySelector("#" + value["ctrlid"]).value = JSON.stringify(param["defalut"]);
          // }

          // temp.removeAttribute("readOnly");

          // if (value["role"] === role_applyLecCourse) {
          //   document.querySelector('#' + value["ctrlid"] + "Btn").onClick = openCourse;
          // }

        }


        //针对不同类型的必填项提示
        // if (value["required"] === "0000_required" ||
        //   value["required"] === "required" ||
        //   value["required"] === "Required" ||
        //   value["required"] === "必填"
        // ) {

        //   if (!(value["ctrlid"] === "File_FileType" && g_runmode === g_runInCs)) {
        //    // temp.rules("add", { required: true });
        //   }

        //   temp.classList.add(that.getVaildGroupName());



        //   if (value["role"] === role_singleinput
        //     || value["role"] === role_mulinput
        //     || value["role"] === role_fulldatetime
        //     || value["role"] === role_datetime
        //     || value["role"] === role_applyLecCourse
        //   ) {
        //     temp.setAttribute("placeholder", getLanguage("0000_required"));

        //   }


        //   else if (
        //     value["role"] === role_employee ||


        //     value["role"] === role_trainGoal ||
        //     value["role"] === role_trainClass ||
        //     value["role"] === role_applyCourse ||
        //     value["role"] === role_videoStyle ||
        //     value["role"] === role_applyTeacher ||
        //     value["role"] === role_applyLecCourseType ||
        //     value["role"] === role_applyLecCourseWf ||
        //     value["role"] === role_applyLecCoursePlan ||
        //     value["role"] === role_videoFile

        //     || value["role"] === role_Dep

        //     || value["role"] === role_quarters) {

        //     temp.setAttribute("placeholder", getLanguage("0000_required") + "," + getLanguage("z_0032"));
        //   }
        //   else if (
        //     value["role"] === role_employee_autocomplete
        //   ) {

        //     temp.setAttribute("placeholder", getLanguage("0000_required") + "," + getLanguage("auto_1221"));
        //   }
        //   else {
        //     // $("<span style={{color:'red'}} id=" + value["ctrlid"] + "_required>*</span>").insertAfter($temp.parent());
        //     var content = "<span style={{color:'red'}} id=" + value["ctrlid"] + "_required>*</span>";
        //     temp.parent.insertAdjacentHTML("afterEnd", content);
        //   }


        // }
        // else {

        //   if (value["role"] === role_employee ||

        //     value["role"] === role_trainGoal ||
        //     value["role"] === role_trainClass ||
        //     value["role"] === role_applyCourse ||
        //     value["role"] === role_videoStyle ||
        //     value["role"] === role_applyTeacher ||
        //     value["role"] === role_applyLecCourseType ||
        //     value["role"] === role_applyLecCourseWf ||
        //     value["role"] === role_applyLecCoursePlan ||
        //     value["role"] === role_videoFile

        //     || value["role"] === role_Dep

        //     || value["role"] === role_quarters) {
        //     temp.setAttribute("placeholder", getLanguage("0000_clickselect"));
        //   }
        //   else if (
        //     value["role"] === role_employee_autocomplete
        //   ) {

        //     temp.setAttribute("placeholder", getLanguage("auto_1221"));
        //   }

        //   var cont = document.querySelector("#" + value["ctrlid"] );
        //   if(cont !== null && cont.parentNode != null)
        //   cont.parentNode.removeChild(cont);
        // }


      }


      that.initctrlstateinner(data);
    }, {
      "tabletype": this.tabletype, "wfid": this.wfid, "tableid": this.tableid
    });

  }

  // mode:未设置，按流程配置， 1::不按流程配置，全部可编译，2：不按流程配置，全不可编辑
  InitMenuState = (data) => {
  };

  initctrlstateinner = (data) => {
  }

  DisableMenuId = (menuid, state) => {
    // var $jqxMenu = null;
    // if ($("#" + this.ID + "_menu").length === 1) {
    //   $jqxMenu = $("#" + this.ID + "_menu");
    //   $jqxMenu.jqxMenu('disable', menuid, state);
    // }
  }

  MenuSelectCallback = (selectmenuid) => {

  }

  afteropendlg = () => {
  }


  // 打开表单
  getEmployeeHiddenID = () => {
    return "";
  }
  getDepNameID = () => {
    return "";
  }

  reRloadOperAreaState = (data) => {

    if (data["inpendinglist"] === "false") {

      this.OperAreaOperArea.showOperAreaControl(false);
    } else {

      if (data["pendingopr"] === "true") {
        this.OperAreaOperArea.showOperAreaControl(true, 3);
      } else {

        this.OperAreaOperArea.showOperAreaControl(true, 2, this.tableid);
      }
    }
    //this.initoperbutton(this);
  }
  OpenDlg = (param) => {

    let tableoper = this;

    tableoper.resizeDlg();

    tableoper.OperAreaOperArea.showOperAreaControl(true);
    if (this.mode === 0) {
      tableoper.bedittable = true;
      // $("#" + tableoper.ID + " .hislogarea").addClass("hidectrl");
      // $("#" + tableoper.ID + " .hislogarea").hide();
      // 表单必有项

      // $("#" + this.getCreateEmployeeID()).val(getEmployeeName());
      // $("#" + this.getCreateEmployeeDepID()).val(getdepmarent());
      let data = new Date();
      let inittime = formatDataEx(data, "yyyy-MM-dd HH:mm:ss");

      this.initctrlstate();    

      this.clearTable();


      //申请表单，主要是初始化组件数据（获取=表单创建人的信息:创建人名createemployeename、创建人部门createemployeedepname、表单创建时间tableinittime,
      //表单申请人数据和id清空:applyemployeectrlname、applyemployeectrlnameid，申请人部门名称和id清空：applydepctrlname、applydepctrlnameid,清空表格操作记录列表）

      this.setState({
        createemployeename: getEmployeeName(),
        createemployeedepname: getdepmarent(),
        tableinittime: inittime,
        applyemployeectrlname: '',
        applyemployeectrlnameid: '',
        applydepctrlname: '',
        applydepctrlnameid: ''
      });

      tableoper.OperAreaOperArea.showOperAreaControl(true, 1);

      this.opendialog();

      tableoper.InitMenuState(null);

    } else if (this.mode === 1) {

      tableoper.bedittable = false;
      // tableoper.TableHisLog.clearhislogdata(this.gethislogparentid(),
      //   this.gethislogtableid());
      this.tableid = param;
      // tableoper.TableHisLog.setTableid(this.gethislogparentid(), this
      //   .gethislogtableid(), param, tableoper.tabletype);


   
      let that = this;

      PostRequest("workflow/querydetail", function (data) {



        tableoper.actionid = data["actionid"];

        tableoper.wfid = data["wfid"];
        tableoper.version = data["version"];

        that.setState({
          createemployeename: data["creater"],
          createemployeedepname: data["createdep"],
          tableinittime: data["inittimie"]

        });



        if (!IsNull(tableoper.getApplyEmployeeCtrlID())) {
      
          that.setState({
            applyemployeectrlname: data["ApplyEmployee"],
            applyemployeectrlnameid: data["ApplyEmployeeID"],
          });
        }

        if (!IsNull(tableoper.getApplyDepCtrlID())) {
         
          that.setState({
            applydepctrlname: data["ApplyDep"],
            applydepctrlnameid: data["ApplyDepID"]
          });
        }

        if (!IsNull(tableoper.getTableDateCtrlID())) {

          that.setState({
            tabledatectrlID: data["TableDate"]
          });
        }

        tableoper.initctrlstate(); // 更新表格控件可操作状态

        tableoper.InitTable(data); // 更新基本数据

        tableoper.wfid = data["wfid"];
        tableoper.opendialog();

        tableoper.reRloadOperAreaState(data);

        that.ID = data["ID"];

        tableoper.initTableOperBase(data); // 更新与控件可操作状态相关的控件数据
        tableoper.InitMenuState(data);



      }, {
        "tableid": param,
        "TableType": tableoper.tabletype
      });
    }

    this.afteropendlg();
  }


  operchangevalue = () => {


    // OpenselecteEmployee(
    //   function (
    //     selected) {

    //     $(
    //       parentid
    //       + " .oper_change_value")
    //       .val(
    //         selected["name"]);
    //     $(
    //       parentid
    //       + " .oper_change_valueid")
    //       .val(
    //         selected["id"]);

    //   },
    //   null,
    //   true,
    //   $(
    //     parentid
    //     + " .oper_change_valueid")
    //     .val()
    //     .split(
    //       ","),
    //   $(
    //     parentid
    //     + " .oper_change_value")
    //     .val()
    //     .split(
    //       ","));

  }

  //点击操作按钮的处理方法
  radioClickOper = (value) => {
    this.setState({//这里确定操作
      oper_clicked: value,
      dialogTyle:"OperaResultCom"
    }, () => {
      if (value === 'init') {//提交表单
        console.log("提交表单", this.state);
        //提交数据到后台
        this.tableOkClick();
      } else {//其他操作跳转到审批页面
        this.changeDraw(false);//改变抽屉状态进入进入审批
      }
    });
  }

  //点击确定按钮的处理方法
  okClickOper = (reason) => {
    console.log("reason:" + reason);
    this.setState({
      oper_reason_value: reason
    }, () => {
      //提交数据到后台
      this.tableOkClick();
    });
  }

  //点击确定后调用的函数方法
  tableOkClick = async () => {
    ShowLoading();
    let that = this;
    let isCheck = that.checkData(this);
    if (!isCheck) {
      ToastFunc({type:"info",content: "提交失败"});
      return;
    }

    //todo 提示信息等放在OkCallback中完成，因为OkCallback中可能没有返回值
    let data = await that.OkCallback(this);
    if (data) {
      console.log("执行完毕")
    }
  }

  //获取组件中操作的相关状态
  getOperState = () => {
    return {
        oper_sub: this.state.oper_sub,
        oper_argee: this.state.oper_argee,
        oper_disagree: this.state.oper_disagree,
        oper_check: this.state.oper_check,
        oper_delete: this.state.oper_delete,
        oper_save: this.state.oper_save,
        oper_reagree: this.state.oper_reagree,
    };
}



  constructor(props, tableoperdlgid) {
    super(props);

    this.option = null;
    this.opermode = null;
    this.caneditcfg = null;// 本次审批活动中，可编译字段

    this.tableoperdlgid = tableoperdlgid;
    this.bedittable = true; // 是否可编译表内容

    this.wfid = null;
    this.ID = tableoperdlgid;
    this.mode = null; // 0表示制定, 1表示审批,
    this.tableid = null; // 表单编号
    this.tabletype = null;
    this.actionid = "";
    this.version = "";
    this.content = null; // 表单内容
    // var tableid = this.tableid;
    // var tabletype = this.tabletype;
    // var getTabledata = this.getTabledata;
    this.isinitmenu = false;
    this.isClose = true;
    this.caneditforstep = null; // 保存每一个阶段的可编辑字段为为提交时的验证用

    this.state = {

      applyemployeectrlid: "",
      applydepctrlid: "",
      tabledatectrlid: "",
      custompartid: "",
      custompartcfgdata: "",

      createemployeename: '',//表单创建人名
      createemployeedepname: '',//表单创建人部门名
      tableinittime: '',//表单初始化时间
      applyemployeectrlname: '',//表单申请人名
      applyemployeectrlnameid: '',//表单申请人id
      applydepctrlname: '',//表单申请人部门名
      applydepctrlnameid: '',//表单申请人部门id
      tabledatectrlID: '',//单据日期

      tableoperList: [],//表单操作记录列表
      oper_reason_value: '',//审批理由

      oper_sub: 'block',//提交操作
      oper_argee: 'block',//同意操作
      oper_disagree: 'block',//不同意操作
      oper_check: 'block',//签收操作
      oper_delete: 'block',//作废操作
      oper_save: 'block',//保留操作
      oper_reason: 'block',//原因
      oper_reagree: 'block',//反审核
      oper_change_value: 'block',

      oper_clicked: null,//记录点击的操作
      dialogTyle:"",//记录打开的对话框类型

      callBackFun:{//回调方法的状态
        okfunction:()=>{},//对话框点击确定按钮的回调方法
        cancelfunction:()=>{ this.setState({openDraw:true,dialogTyle :''})}//打开抽屉，关闭人员对话框}//对话框点击返回的回调方法
      },

      courseDlgCallBackFun:{//课程回调方法的状态
        okfunction:()=>{},//对话框点击确定按钮的回调方法
        cancelfunction:()=>{ this.setState({openDraw:true,dialogTyle :''})}//打开抽屉
      },

      classDlgCallBackFun:{//班级回调方法的状态
        okfunction:()=>{},//对话框点击确定按钮的回调方法
        cancelfunction:()=>{ this.setState({openDraw:true,dialogTyle :''})}//打开抽屉
      },

      videoDlgCallBackFun:{//回调方法的状态
        okfunction:()=>{},//对话框点击确定按钮的回调方法
        cancelfunction:()=>{ this.setState({openDraw:true,dialogTyle :''})}//打开抽屉，关闭人员对话框}//对话框点击返回的回调方法
      },

      dialogTitle:"选择人员",
      


    };

    this.bases = [{ title: '流程表单' }, { title: '流转意见' }];

    if (typeof (tableoperdlgid) != 'undefined') {
      //this.TableHisLog = new this.TableHisLog(tableoperdlgid);
      this.OperAreaOperArea = new OpenArea("#" + tableoperdlgid, this);
    }

  }


  render() {
    return ({});
  }

}
export default SimpleTableOper;