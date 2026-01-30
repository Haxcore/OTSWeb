import {useEffect, useState} from "react";
import { NavBar, Icon, Switch,List, Popover, Modal, TextareaItem, Button, InputItem } from "antd-mobile";
import { deleteCourseQuestion, queryTaskQuestions, postCourseQuestionAnswer, postCourseQuestion} from "../../../util/request.js";
import Item from "antd-mobile/lib/popover/Item";
import { useRequestPageData } from "./../../../util/hooks.js";
import "./questions.less"
import { getYearMonthDayFromStr, ToastFunc } from "../../../util/index.js";
import JRoll from "../../../components/Jroll";
import { Prompt } from "react-router-dom";
import { SafeArea } from "antd-mobile-v5";
import { FormattedMessage,useIntl  } from 'react-intl';



//任务的问答列表组件
const QuestionsDetail = (props) => {
    const intl = useIntl();
 
    
    const {callBack,courseId,taskId,setDrawershow,setQuestion,showBar,orientation}=props;
    const [onlyme,setOnlyme]=useState(false);
    
    //const [tdata, setTdata] = useState([]);
    // const [status, setStatus] = useState("loading");

    //初始化状态
    const initialState=()=>{
        setOnlyme(false);
     }
    

    const headerRender = () => {
        return showBar === undefined ? (<NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={() => { initialState();callBack(); }} >
            <FormattedMessage id="course.qa" />
        </NavBar>) : ""
    }

    let params = { taskId: taskId};
    if (onlyme) {
        params = { ...params, readField: 'checked' };
    }

    let [qStatus,tdata,callback,refreshData] = useRequestPageData(queryTaskQuestions, null, null,params);//查询问答数据(需要分页)

    const [height, setHeight] = useState(document.documentElement.clientHeight);

    useEffect(() => {

        let h= document.documentElement.clientHeight;
        let w= document.documentElement.clientWidth;
        let hs=0;

        if( orientation === "L"){//横屏,高度应该是长度短的变量
            hs =h > w ? w :h;
        }else{//竖屏，高度应该是长度长的变量
            hs =h > w ? h : w;
        }

        if(document.querySelector(".mycourseNotelistCont") && document.querySelector(".noteRange")){
            let calHeight= showBar === undefined ?
               document.querySelector(".mycourseNotelistCont").offsetHeight - document.querySelector(".noteRange").offsetHeight :
               orientation === "L" ? hs - 150 : hs* 0.65 - 150;
            setHeight(calHeight);
            console.log("calHeight",calHeight,orientation);

        } 
    
    }, [orientation,setHeight])

    //刷新界面
    const refreshPage=(checked=null)=>{
         
        checked = checked !== null ? checked :onlyme

        let p= { taskId: taskId};
        if (checked) {
            p = { ...params, readField: 'checked' };
        }
        refreshData(p)
     }
   

    const [popovervisiable,setPopovervisiable]=useState({});//任务id和对应的可见性

 
    //处理Popover选择状态
    const handlePopoverSelect = (opt,id,title,content) => {  
        setPopovervisiable({...popovervisiable,id:false})  

        if(opt.props.value === 'delNote'){//删除笔记

            Modal.alert(intl.formatMessage({ id: 'btn.delete' }),intl.formatMessage({ id: 'tip.confirmDel' }),
            [
                {text:intl.formatMessage({ id: 'btn.cancle' }),onPress:()=>{console.log("cancel")}},
                {text:intl.formatMessage({ id: 'btn.ok' }),onPress:()=>{
                    deleteCourseQuestion(id).then((data)=>{
                        if (data.data.result === "success") {
                            refreshPage();
                        }
                    });
                }
                }
            ])
        }

    }



    //处理Popover选择状态
    const handlePopoverChange = (visiable,id) => {     
        setPopovervisiable({...popovervisiable,id:visiable})  
     }

     const [showModel,setShowModel]=useState(false);

     const [ansquestionid,setAnsquestionid]=useState('');//待回答的问题id
     const [answercontent,setAnswercontent]=useState('');//问题的回答内容

    const [showPostQuestionDlg,setShowPostQuestionDlg]=useState(false);//提交问题页面
    const [qtitle, setQtitle] = useState("");
    const [qcontent, setQcontent]=useState("");


     //回答问答
     const addAnswer=(id)=>{
        setShowModel(true);
        setAnsquestionid(id);
     }

     //关闭问答对话框
     const closeModal=()=>{
         
        setShowModel(false);
        setAnsquestionid('');
        setAnswercontent('');
     }

     //关闭提问对话框
     const closePostQuestionModal=()=>{
        setShowPostQuestionDlg(false);
        setQtitle('');
        setQcontent('');
     }

     //提交回答
     const postAnswer=()=>{
         if(answercontent === ''){
             ToastFunc({type:"info",content: intl.formatMessage({ id: 'course.plzCont' })});

             return
         }
         
         let params={
             id: ansquestionid,
             content:answercontent,
             courseid:courseId
         }
        postCourseQuestionAnswer(params).then((response)=>{
            if(response.data.result === 'success'){
                closeModal();
                refreshPage();
            }
         })
     }

     //提交问题
     const postQuestion=()=>{
        if(qcontent !== '' &&  qtitle !== ''){
            console.log(qtitle,qcontent);
            let params = {
                title: qtitle,
                content: qcontent,
                taskid: taskId,
                courseid: courseId
            }
                
            postCourseQuestion(params).then((data)=>{
                if(data.data.result === 'success'){
                    closePostQuestionModal();
                    refreshPage();
                    // ToastFunc({type:"info",content: "提交成功"});

                }
            })
        }
    }

    
   

    const [questionNeedPrompt, setQuestionNeedPrompt] = useState(true);
    
       
    return (props.showable && taskId !== '' ? (<div className="courseQuestionlist" key={`${taskId}_courseQuestionlist`}>
        <div style={{backgroundColor:"#fff"}}>
            <SafeArea position='top' />
        </div>
        <div className="mycourseNotelistHeader" key={`${taskId}_mycourseNotelistHeader`}>{headerRender()} </div>
        {
            showBar === undefined ? <div className="addmycourseNoteDiv" key={`${taskId}_addmycourseNoteDiv`} onClick={() => { setQuestion(); setDrawershow('TaskCourseQuesion'); }}>
                <div className="addmycourseNote"></div>
            </div> : ""
        }
       
        
            <div className="mycourseNotelistCont" key={`${taskId}_mycourseNotelistCont`}>
                 <List className="noteRange" key={`${taskId}_noteRange`} >
                    <List.Item extra={
                    <Switch
                        color="#108ee9"
                        checked={onlyme}
                         onClick={(checked) => {
                            setOnlyme(checked)
                            refreshPage(checked)
                        }}
                    />
                    }><FormattedMessage id="course.onlyMe" />
                    </List.Item>
                </List>
                <div className="rateDetailList" key={`${taskId}_rateDetailList`}>
                    
                <JRoll scrollY={true} status={qStatus}  height={height} callback={() => { callback() }}>
                {
                   tdata ? tdata.map((e, i) => {
                        let [id,title,content,creater,createrId,createtime,skipCount,answerCount,answers,answersLastestIndex,editable]=e.cell

                        return (<List className="dListItem" key={`${taskId}_dListItem_index${id}`} >
                            <List.Item className="item-up">
                                <div className="itemHeader">
                                    <div className="headerEmp">
                                        <div className="headerEmp-img"></div>
                                        <div className="headerEmp-Name">{creater}</div>
                                    </div>
                                    <div className="headerTime">{getYearMonthDayFromStr(createtime)}</div>
                                </div>
                            </List.Item>
                            <List.Item className="item-down">
                                <div className="item-title">{title}</div>
                                <div className="item-content">{content}</div> 
                                {
                                     
                                    answers !== undefined && answers.length > 0 ?
                                        <div className="item-answer">
                                            {
                                                answers.map((ai, i) => {
                                                    return (<div className="item-eano" key={`item-eano-index${i}`}>
                                                        <span className="item-answer-ano">{ai.name}:</span>{ai.content}</div>)
                                                })
                                            }
                                            
                                        </div> : ""
                                }
                                <div className="item-aecv">
                                    <div className="item-question" onClick={()=>{addAnswer(id)}}>
                                        {answerCount > 0 ? <div className="item-quesion-number">{answerCount}</div> : ""}
                                        <div className="item-quesion-icon"></div>
                                    </div>     

                                <div className={`${editable !== 'undifine' && editable === true ? 'item-opr' : 'item-opr-dis'}`}>
                                
                                  
                                
                                    <Popover mask key={`${id}_popo`}
                                        overlayClassName="fortest"
                                        overlayStyle={{ color: 'currentColor' }}
                                        visible={popovervisiable[id] !== 'undefined' && popovervisiable[id] === true ? true : false }
                                        overlay={[   
                                            (<Item key="delNote" value="delNote">{intl.formatMessage({ id: 'btn.delete' })}</Item>),
                                        ]}
                                        align={{
                                            overflow: { adjustY: 0, adjustX: 0 },
                                            offset: [-10, 0],
                                        }}
                                        onVisibleChange={(v)=>{handlePopoverChange(v,id)}}
                                        onSelect={(target)=>{handlePopoverSelect(target,id,title,content)}}
                                    >
                                        <div style={{
                                            height: '100%',
                                            padding: '0 15px',
                                            marginRight: '-15px',
                                            display: 'flex',
                                            alignItems: 'center',
                                        }}
                                        >
                                        </div>
                                    </Popover>
                                </div> 
                                </div>
                            </List.Item>
                          
                           </List>)
                    }) :""
                }</JRoll> 
                </div>
                {
                    showBar !== undefined ? 
                <div className="addmycourseNoteDivInDetail" key={`${taskId}_addmycourseNoteDiv_detail`} onClick={() => { setQuestion(); setDrawershow('TaskCourseQuesion'); }}>
                    <div className="addmycourseNoteInDetal" onClick={()=>{setShowPostQuestionDlg(true)}}><FormattedMessage id="course.toAsk" /></div>
                </div>:""
                }

            <Modal className="modal_coursequestionsAnswer"
                popup
                closable={false}
                onClose={() => {

                    const jrollJS = document.querySelector(".questions-Modal");
                    if (jrollJS) {
                        jrollJS.removeAttribute("style")
                    }

                    setShowModel(false);
                    closeModal();

                }}
                visible={showModel}
                animationType="slide-up"
            >
                <List renderHeader={() =>
 
                    <div>
                        <NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={() => { setShowModel(false) }}

                            rightContent={<span onClick={() => { postAnswer() }}><FormattedMessage id="course.send" /></span>}
                        >
                            <FormattedMessage id="course.qAnswer" />
                        </NavBar>
                    </div>
                } 
                className="popup-list">
                    <List.Item>
                        <TextareaItem key="usr_cpntent" placeholder={intl.formatMessage({ id: 'course.plzCont' })} className="usr_content_questions_detail"
                            rows={6}
                            count={200}
                            maxLength={200}
                            editable={true}
                            onChange={(v) => { setAnswercontent(v) }}
                            value={answercontent}
                            
                        />
                    </List.Item>
                    {/* <List.Item> <Button type="primary" onClick={() => { postAnswer() }}>提交</Button></List.Item> */}
                </List>
            </Modal>



            <Modal className="questions-Modal"
                popup
                onClose={() => { closePostQuestionModal() }}
                visible={showPostQuestionDlg}
                animationType="slide-up"
            >
                <List renderHeader={() => <div style={{ fontSize: '16pt' }}><FormattedMessage id="course.toAsk" /></div>} className="popup-list">
                    <List.Item>
                        <div className="note-title">
                            <InputItem placeholder={intl.formatMessage({ id: 'course.plzTitle' })} onChange={(v) => { setQtitle(v) }} value={qtitle}>
                            </InputItem>
                        </div>

                        <div className="note-content">
                            <TextareaItem placeholder={intl.formatMessage({ id: 'course.plzCont' })}
                                rows={6}
                                count={200}
                                maxLength={200}
                                editable={true}
                                onChange={(v) => { setQcontent(v) }}
                                value={qcontent}
                            />
                        </div>
                    </List.Item>

                    <List.Item> <Button type="primary" onClick={() => { postQuestion() }}><FormattedMessage id="btn.sumbit" /></Button></List.Item>
                </List>
            </Modal>
        </div> 


        <Prompt
            key="questionNeedPrompt"
                when={questionNeedPrompt}
                message={() => {

                    if (showModel) {//对话框在显示，则先关闭对话框
                        setTimeout(() => {
                            closeModal();
                        }, 50);
                        return false;
                    } else {//退出问答页面

                        initialState();
                        callBack();
                        return false;
                    }
                }}
            />

    </div>) : ""
    )

}

export default QuestionsDetail;