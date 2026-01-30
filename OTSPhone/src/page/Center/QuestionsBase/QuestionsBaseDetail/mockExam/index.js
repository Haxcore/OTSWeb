
import {useEffect,useState} from "react";
import "./index.less";
import {allListTypeCount, checkMock,enterMockExam,post} from "../../../../../util/request.js"
import { NavBar, Icon,  Button,List, Modal, InputItem, Switch } from "antd-mobile";
import cloneDeep from "lodash/cloneDeep";
import { ToastFunc } from "../../../../../util";
import { hideLoading, showLoading } from "../../../../../util/Axios";
import { Stepper,Space } from "antd-mobile-v5";
import { FormattedMessage,useIntl  } from 'react-intl';

const MockExamSetting=(props)=>{
      const id=props.match.params.id;
      const intl = useIntl();

      //检查当前模拟考试是否需要检查继续上一次
      const needCheckLastMock= props.location && props.location.params  ? props.location.params.needCheckLast : false;
      
      const[examInfo,setExamInfo]=useState({});
      const [jstatus,setJstatus]=useState(null);
      const [mockExamParam,setMockExamParam]=useState({});//模拟考试的数据参数
      const[examSettingInfo,setExamSettingInfo]=useState({
          selectQuestionNum:"",
          selectQuestionPoint:"",
          mulselectQuestionNum:"",
          mulselectQuestionPoint:"",
          judgeQuestionNum:"",
          judgeQuestionPoint:"",
          essayQuestionNum:"",
          essayQuestionPoint:"",
          fillQuestionNum:"",
          fillQuestionPoint:"",
          examTime:45,
          examSettingInfo:false,//模拟考试，答题后自动显示答案
          canStop:false,
      });//模拟考试的设置信息数量、分值、设置考试时间、答题是否显示答案等信息
      //初始化模拟考试配置信息
      const initExamSettingInfo=()=>{
        let infor={
            selectQuestionNum:"",
            selectQuestionPoint:"",
            mulselectQuestionNum:"",
            mulselectQuestionPoint:"",
            judgeQuestionNum:"",
            judgeQuestionPoint:"",
            essayQuestionNum:"",
            essayQuestionPoint:"",
            fillQuestionNum:"",
            fillQuestionPoint:"",
            examTime:45,
            examSettingInfo:false,//模拟考试，答题后自动显示答案
            canStop:false,
        }
        setExamSettingInfo(infor);
    }
    useEffect(() => {
      openExeciceExamSettingDlg();
    }, []);
     //打开模拟考试设置
    const openExeciceExamSettingDlg=()=>{
    
        const pre = post('/practice/isPracticeExist', { id: id, type: "forMockExam" });//练习信息
        pre.then((res) => {
            if (res.status === 200 && res.data.data === 'success') {
                initExamSettingInfo();
                //检查是否有可继续的模拟考试
                checkMock({ id: id }).then((res) => {
                    if (res.data.code === 200) {//存在可继续的模拟考试
                        if (needCheckLastMock === true && res.data.canContinue === true) {
                            Modal.alert(intl.formatMessage({ id: 'label.tip' }), intl.formatMessage({ id: 'tip.ifContLastExam' }),
                                [
                                    {
                                        text: intl.formatMessage({ id: 'btn.cancle' }), onPress: () => {
                                            setJstatus("loading");
                                            showLoading()
                                            allListTypeCount({ id: id }).then((data) => {
                                                setJstatus("success");
                                                hideLoading()
                                                if (data.data.code === 200) {
                                                    let questionInfo = data.data.questionCountInfo;
                                                    if (questionInfo) {
                                                        let info = {
                                                            selectquestionexam: questionInfo.selectquestionexam,
                                                            fillquestionexam: questionInfo.fillquestionexam,
                                                            judgequestionexam: questionInfo.judgequestionexam,
                                                            essayquestionexam: questionInfo.essayquestionexam,
                                                            mulselectquestionexam: questionInfo.mulselectquestionexam
                                                        }
                                                        setExamInfo(info);
                                                    };
                                                }

                                            })

                                        }
                                    },
                                    {
                                        text: intl.formatMessage({ id: 'btn.ok' }), onPress: () => {
                                            //查看模拟考试中的题目
                                            props.history.push(`mock`)
                                        }
                                    }])
                        } else {
                            setJstatus("loading");
                            showLoading()
                            allListTypeCount({ id: id }).then((data) => {
                                setJstatus("success");
                                hideLoading();
                                if (data.data.code === 200) {

                                    let questionInfo = data.data.questionCountInfo;
                                    if (questionInfo) {
                                        let info = {
                                            selectquestionexam: questionInfo.selectquestionexam,
                                            fillquestionexam: questionInfo.fillquestionexam,
                                            judgequestionexam: questionInfo.judgequestionexam,
                                            essayquestionexam: questionInfo.essayquestionexam,
                                            mulselectquestionexam: questionInfo.mulselectquestionexam
                                        }
                                        setExamInfo(info);
                                    };
                                }
                            })
                        }
                    }
                })
            }
        });
  }
    //修改考试设置中的state信息
    const changeInfo=(type,e,maxNumStr=null)=>{

      let val = e.toString().replace(/[^\d^\.?]+/g, "").replace(/^0+(\d)/, "$1").replace(/^\./, "0.").match(/^\d*(\.?\d{0,2})/g)[0] || "";
        
      if (maxNumStr && parseInt(val) > examInfo[maxNumStr]) {
          val = examInfo[maxNumStr];
      }
      let cexamSettinhInfo=cloneDeep(examSettingInfo);
      setExamSettingInfo({...cexamSettinhInfo,[type]:val})
  }
  //获取模拟考试的总题数
  const getTotalNum = () => {
      let part1 = examSettingInfo.selectQuestionNum ? parseInt(examSettingInfo.selectQuestionNum) : 0;
      let part2 = examSettingInfo.mulselectQuestionNum ? parseInt(examSettingInfo.mulselectQuestionNum) : 0;
      let part3 = examSettingInfo.judgeQuestionNum ? parseInt(examSettingInfo.judgeQuestionNum) : 0;
      let part4 = examSettingInfo.fillQuestionNum ? parseInt(examSettingInfo.fillQuestionNum) : 0;
      let part5 = examSettingInfo.essayQuestionNum ? parseInt(examSettingInfo.essayQuestionNum) : 0;
      return part1 + part2 + part3 + part4 + part5;
  }
  //获取模拟考试的总分
  const getTotalPoint = () => {
      let part1 = examSettingInfo.selectQuestionNum !== "" && examSettingInfo.selectQuestionPoint !== "" ? parseInt(examSettingInfo.selectQuestionNum) * parseFloat(examSettingInfo.selectQuestionPoint) : 0;
      let part2 = examSettingInfo.mulselectQuestionNum !== "" && examSettingInfo.mulselectQuestionPoint !== "" ? parseInt(examSettingInfo.mulselectQuestionNum) * parseFloat(examSettingInfo.mulselectQuestionPoint): 0;
      let part3 = examSettingInfo.judgeQuestionNum !== "" && examSettingInfo.judgeQuestionPoint !== "" ? parseInt(examSettingInfo.judgeQuestionNum) * parseFloat(examSettingInfo.judgeQuestionPoint): 0;
      let part4 = examSettingInfo.fillQuestionNum !== "" && examSettingInfo.fillQuestionPoint !== "" ? parseInt(examSettingInfo.fillQuestionNum) * parseFloat(examSettingInfo.fillQuestionPoint): 0;
      let part5 = examSettingInfo.essayQuestionNum !== "" && examSettingInfo.essayQuestionPoint !== "" ? parseInt(examSettingInfo.essayQuestionNum) * parseFloat(examSettingInfo.essayQuestionPoint): 0;
        
      return  (part1 + part2 + part3 + part4 + part5).toFixed(2);
  }
  //开始模拟考试
  const startMockExam = () => {
      const {
          selectQuestionNum,
          selectQuestionPoint,
          mulselectQuestionNum,
          mulselectQuestionPoint,
          judgeQuestionNum,
          judgeQuestionPoint,
          essayQuestionNum,
          essayQuestionPoint,
          fillQuestionNum,
          fillQuestionPoint,
          examTime,
          canStop,
      } = examSettingInfo;

      if(getTotalNum() === 0 ){
          ToastFunc({type:"info",content: intl.formatMessage({ id: 'tip.simExamCant0' })})
          return;
      }

    //   if(getTotalNum() > 200){
    //       ToastFunc({type:"info",content: "当前版本中总题数不能超过200题"})

    //       return;
    //   }


      let param = {
          id: id,
          examTime: examTime,
          canStop: canStop,
          totalScore:getTotalPoint(),
          items: JSON.stringify([
              { "id": "selectquestionexam", "title": "4000_22", "setNumber": selectQuestionNum, "score": selectQuestionPoint },
              { "id": "mulselectquestionexam", "title": "4000_23", "setNumber": mulselectQuestionNum, "score": mulselectQuestionPoint },
              { "id": "judgequestionexam", "title": "4000_judgeQuetion", "setNumber": judgeQuestionNum, "score": judgeQuestionPoint },
              { "id": "fillquestionexam", "title": "4000_35", "setNumber": fillQuestionNum, "score": fillQuestionPoint },
              { "id": "essayquestionexam", "title": "4000_essayquestion", "setNumber": essayQuestionNum, "score": essayQuestionPoint }
          ]),
      };
      setJstatus("loading");
      enterMockExam(param).then((res) => {
        if (res.data.code === 200) {
            props.history.push(`mock`)
        }else{
            setJstatus("error");
        }
    });
  }
  return (
      <div className="mock-set"
      >
          <div className="baseManagePage seq-baseMag examSetting" >

              <div className="myclassHeader">

                  <NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={() => {props.history.goBack()}}
                  >
                      <FormattedMessage id="exam.simSet" />
                  </NavBar>
              </div>

              <div className="header-content-row">
                  <div className="row-item">
                      <div className="row-header"></div>
                      <div className="row-header"><FormattedMessage id="shop.number" /></div>
                      <div className="row-header"><FormattedMessage id="mock.score" /></div>
                  </div>

                  {examInfo.selectquestionexam ?
                      <div className="row-item">
                          <div className="row-header title">
                              <div><FormattedMessage id="practice.single" />(<FormattedMessage id="unit.question" />)</div>({examInfo.selectquestionexam})
                          </div>
                          <div className="row-header"><InputItem type="number" height="20pt" value={examSettingInfo.selectQuestionNum} onChange={(e) => { changeInfo("selectQuestionNum", e, "selectquestionexam") }} ></InputItem></div>
                          <div className="row-header"><InputItem type="text" height="20pt" value={examSettingInfo.selectQuestionPoint} onChange={(e) => { changeInfo("selectQuestionPoint", e) }}></InputItem></div>
                      </div>
                      : ""
                  }
                  {examInfo.mulselectquestionexam ?
                      <div className="row-item">
                          <div className="row-header">
                          <div><FormattedMessage id="practice.multiSelect" />(<FormattedMessage id="unit.question" />)</div>({examInfo.mulselectquestionexam})</div>
                          <div className="row-header"><InputItem type="number" height="20pt" value={examSettingInfo.mulselectQuestionNum} onChange={(e) => { changeInfo("mulselectQuestionNum", e, "mulselectquestionexam") }}></InputItem></div>
                          <div className="row-header"><InputItem type="text" height="20pt" value={examSettingInfo.mulselectQuestionPoint} onChange={(e) => { changeInfo("mulselectQuestionPoint", e) }}></InputItem></div>
                      </div>
                      : ""
                  }
                  {examInfo.judgequestionexam ?
                      <div className="row-item">
                          <div className="row-header"><div><FormattedMessage id="practice.judge" />(<FormattedMessage id="unit.question" />)</div>({examInfo.judgequestionexam})</div>
                          <div className="row-header"><InputItem type="number" height="20pt" value={examSettingInfo.judgeQuestionNum} onChange={(e) => { changeInfo("judgeQuestionNum", e, "judgequestionexam") }}></InputItem></div>
                          <div className="row-header"><InputItem type="text" height="20pt" value={examSettingInfo.judgeQuestionPoint} onChange={(e) => { changeInfo("judgeQuestionPoint", e) }}></InputItem></div>
                      </div>
                      : ""
                  }
                  {examInfo.fillquestionexam ?
                      <div className="row-item">
                          <div className="row-header"><div><FormattedMessage id="practice.fillQue" />(<FormattedMessage id="unit.question" />)</div>({examInfo.fillquestionexam})</div>
                          <div className="row-header"><InputItem type="number" height="20pt" value={examSettingInfo.fillQuestionNum} onChange={(e) => { changeInfo("fillQuestionNum", e, "fillquestionexam") }}></InputItem></div>
                          <div className="row-header"><InputItem type="text" height="20pt" value={examSettingInfo.fillQuestionPoint} onChange={(e) => { changeInfo("fillQuestionPoint", e) }}></InputItem></div>
                      </div>
                      : ""
                  }
                  {examInfo.essayquestionexam ?
                      <div className="row-item">
                          <div className="row-header"><div><FormattedMessage id="practice.easy" />(<FormattedMessage id="unit.question" />)</div>({examInfo.essayquestionexam})</div>
                          <div className="row-header"><InputItem type="number" height="20pt" value={examSettingInfo.essayQuestionNum} onChange={(e) => { changeInfo("essayQuestionNum", e, "essayquestionexam") }}></InputItem></div>
                          <div className="row-header"><InputItem type="text" height="20pt" value={examSettingInfo.essayQuestionPoint} onChange={(e) => { changeInfo("essayQuestionPoint", e) }}></InputItem></div>
                      </div>
                      : ""
                  }
                  <div className="row-item">
                      <div className="row-header"></div>
                      <div className="row-header"><div> <FormattedMessage id="mock.total" />(<FormattedMessage id="unit.question" />)</div><span className="red-words">
                          {getTotalNum()}</span></div>
                      <div className="row-header"><div><FormattedMessage id="label.totalScore" /></div><span className="red-words">
                          {getTotalPoint()}</span></div>
                  </div>


              </div>

              <div className="down-content">

                  <div className="cont-question" >
                      <List className="down">


                          {/* <List.Item extra={
                              <div className="exam-time"><InputItem type="number" maxLength={5} value={examSettingInfo.examTime} onChange={(e) => {
                                  changeInfo("examTime", e)
                              }} ></InputItem>  </div>
                          }  >设置考试时间(分钟)</List.Item> */}

                          <List.Item extra={<Stepper style={{ float: "right",width:"fit-content"}} digits={0} min={0} value={examSettingInfo.examTime} onChange={(e) => {
                              changeInfo("examTime", e)
                          }}></Stepper>}>
                              <Space>
                                  <span> <FormattedMessage id="mock.timesetting" /></span>
                              </Space>
                          </List.Item>

                          {/* 
                          <List.Item extra={
                              <Switch
                                  color="#108ee9"
                                  checked={examSettingInfo.autoShowAnswer}
                                  onClick={(checked) => {
                                      changeInfo("autoShowAnswer", checked)
                                  }}
                              />
                          }>
                              答题后显示答案
                          </List.Item> */}

                          <List.Item extra={
                              <Switch
                                  color="#108ee9"
                                  checked={examSettingInfo.canStop}
                                  onClick={(checked) => {
                                      let cexamSettinhInfo=cloneDeep(examSettingInfo);
                                      setExamSettingInfo({...cexamSettinhInfo,canStop:checked})
                                  }}
                              />
                          }>
                              <FormattedMessage id="mock.break" />
                          </List.Item>


                      </List>
                  </div>
              </div>
              <div className="foot">
                  <Button key="item_last" className="save" onClick={() => { startMockExam() }} ><FormattedMessage id="train.simExam" /></Button>
              </div>

          </div>
      </div>);
}
export default MockExamSetting;