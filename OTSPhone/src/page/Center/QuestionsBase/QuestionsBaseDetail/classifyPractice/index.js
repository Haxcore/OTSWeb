
import {useEffect,useState} from "react";
import "./index.less";
import {allListTypeCount, post} from "../../../../../util/request.js"
import { NavBar, Icon, List } from "antd-mobile";
import { hideLoading, showLoading } from "../../../../../util/Axios";
import { FormattedMessage } from 'react-intl';
const ClassifyPracticeDes=(props)=>{
    const id = props.match.params.id;

    const [examInfo, setExamInfo] = useState({});
 
    useEffect(() => {
      openExeciceExamSettingDlg();
    }, []);

    //打开题库信息查询
    const openExeciceExamSettingDlg = () => {
        const pre=post('/practice/isPracticeExist',{id:id,type:"forClassifyExam"});//练习信息
        pre.then((res) => {
            showLoading()
            allListTypeCount({ id: id }).then((data) => {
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
        });

    }


    const  enter=(type)=>{

        if( !examInfo[type] || examInfo[type] === 0){
            return
        }
        props.history.push({
            pathname: `./ClassifyPracticeDetail`,
            params: {
                childrenType:type
            }
        })
    }
   

  return (
      <div className="classify-desc"
      >
          <div className="baseManagePage seq-baseMag examSetting" >

              <div className="myclassHeader">

                  <NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={() => {props.history.goBack()}}
                  >
                      <FormattedMessage id="practice.questionType" />
                  </NavBar>
              </div>

              <div className="header-content-row">   

                  {/* {examInfo?.selectquestionexam ? */}
                      <List className="my-list">
                          <List.Item arrow="horizontal" extra={`${examInfo.selectquestionexam?examInfo.selectquestionexam:'0'}`} onClick={examInfo?.selectquestionexam ?()=>enter("selectquestionexam"):null} >
                          <FormattedMessage id="practice.single" />
                        </List.Item>
                      </List>
                      {/* : ""
                  } */}
                  {/* {examInfo?.mulselectquestionexam ? */}

                      <List className="my-list">
                          <List.Item arrow="horizontal" extra={`${examInfo.mulselectquestionexam?examInfo.mulselectquestionexam:'0'}`} onClick={examInfo?.mulselectquestionexam ?()=>enter("mulselectquestionexam"):null} >
                          <FormattedMessage id="practice.multiSelect" />
                            </List.Item>
                      </List>
                      {/* : ""
                  } */}
                  {/* {examInfo?.judgequestionexam ? */}

                        <List className="my-list">
                            <List.Item arrow="horizontal" extra={`${examInfo.judgequestionexam?examInfo.judgequestionexam:'0'}`}  onClick={examInfo?.judgequestionexam ?()=>enter("judgequestionexam"):null}>
                            <FormattedMessage id="practice.judge" />
                            </List.Item>
                        </List>
                      {/* : ""
                  } */}
                  {/* {examInfo.fillquestionexam ? */}

                      <List className="my-list">
                          <List.Item arrow="horizontal" extra={`${examInfo.fillquestionexam?examInfo.fillquestionexam:'0'}`} onClick={examInfo.fillquestionexam?()=>enter("fillquestionexam"):null}>
                          <FormattedMessage id="practice.fillQue" />
                  </List.Item>
                      </List>

                      {/* : ""
                  } */}
                  {/* {examInfo?.essayquestionexam ? */}

                      <List className="my-list">
                          <List.Item arrow="horizontal" extra={`${examInfo.essayquestionexam?examInfo.essayquestionexam:'0'}`} onClick={examInfo.essayquestionexam?()=>enter("essayquestionexam"):null} >
                          <FormattedMessage id="practice.easy" />
                  </List.Item>
                      </List>

                      {/* : ""
                  } */}

              </div>

          </div>
      </div>);
}
export default ClassifyPracticeDes;