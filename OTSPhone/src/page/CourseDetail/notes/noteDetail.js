import {useCallback, useEffect, useState} from "react";
import { NavBar, Icon, Switch,List, Popover, Modal, InputItem, TextareaItem, Button } from "antd-mobile";
import {deleteCourseMark, getCourseMemberTaskInfo, postCourseMark, queryTaskMarks} from "../../../util/request.js";
import Item from "antd-mobile/lib/popover/Item";
import { useRequestPageData } from "../../../util/hooks.js";
import JRoll from "../../../components/Jroll";
import "./notes.less"
import { getYearMonthDayFromStr } from "../../../util/index.js";
import { ToastFunc } from "../../../util";
import { SafeArea } from "antd-mobile-v5";
import { FormattedMessage,useIntl  } from 'react-intl';

//任务的笔记列表组件
const NoteDetail = (props) => {
    const intl = useIntl();

 
    
    const {callBack,courseId,taskId,setDrawershow,setMark,showBar,orientation}=props;
    const [onlyme,setOnlyme]=useState(false);
    
    // const [tdata, setTdata] = useState([]);
    const [status, setStatus] = useState("loading");


    const [showPostNoteDlg,setShowPostNoteDlg]=useState(false);//提交笔记页面
    const [notetitle, setNotetitle] = useState("");
    const [notecontent, setNotecontent]=useState("");
    const [markid,setMarkid]=useState("");//记录笔记id

    //初始化状态
    const initialState=()=>{
        setOnlyme(false);
     }
    

    const headerRender = () => {
        return showBar === undefined ?(<NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={() => { initialState();callBack(); }} >
            <FormattedMessage id="course.record" />
        </NavBar>):""
    }

    let params = { taskId: taskId};
    if (onlyme) {
        params = { ...params, readField: 'checked' };
    }
    
    let [qStatus,tdata,callback,refreshData] = useRequestPageData(queryTaskMarks, null, null,params);//查询问答数据(需要分页)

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
        refreshData(p);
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
                    deleteCourseMark(id).then((data)=>{
                        if (data.data.result === "success") {
                            refreshPage();
                        }
                    });
                }
                }
            ])
        }else  if(opt.props.value === 'editNote'){//编辑笔记
            if(showBar === undefined){
                setMark(title,content,id);
                setDrawershow('TaskNote');
            }else{
                 openOrCloseNoteModalDlg({title:title,content:content,markid:id,openstate:true})
            }
           
        }

    }

    //处理Popover选择状态
    const handlePopoverChange = (visiable,id) => {     
        setPopovervisiable({...popovervisiable,id:visiable})  
     }

    //提交笔记
    const submitNote=()=>{
        if(!notetitle || notetitle==''){
            ToastFunc({content:intl.formatMessage({ id: 'course.plzTitle' })});
            return;
        } else if(!notecontent || notecontent==''){
            ToastFunc({content:intl.formatMessage({ id: 'course.plzCont' })});
            return;
        }
        if(notecontent !== '' &&  notetitle !== ''){
            console.log(notetitle,notecontent);
            let params = {
                title: notetitle,
                content: notecontent,
                taskid: taskId,
                courseid: courseId
            }
            if(markid !== ''){
                params={...params,id:markid};
            }
            
            postCourseMark(params).then((data)=>{
                if(data.data.result === 'success'){
                    openOrCloseNoteModalDlg();
                    refreshPage();
                }
            })
        }
    
    }

    //笔记打开或关闭模型框
    const openOrCloseNoteModalDlg = (param={}) => {

        let p={title:"", content:"", markid:"", openstate:false};
        param={...p,...param};

        setShowPostNoteDlg(param.openstate);

        setNotetitle(param.title);

        setNotecontent(param.content);

        setMarkid(param.markid);

    }  
    


    return (<div className="courseNotelist" key={`${taskId}_courseNotelist`}>
        <div style={{backgroundColor:"#fff"}}>
            <SafeArea position='top' />
        </div>
        <div className="mycourseNotelistHeader" key={`${taskId}_mycourseNotelistHeader`}>{headerRender()} </div>
        {
            showBar === undefined ? <div className="addmycourseNoteDiv" key={`${taskId}_addmycourseNoteDiv`} onClick={() => { setMark(); setDrawershow('TaskNote'); }}>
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
                   tdata ? tdata.map((rw, i) => {
                    let [id,title,content,creater,createrId,createtime,editable]=rw.cell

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
                                <div className={`${editable !== 'undifine' && editable === true ? 'item-opr' : 'item-opr-dis'}`}>

                                    <Popover mask key={`${id}_popo`}
                                        overlayClassName="fortest"
                                        overlayStyle={{ color: 'currentColor' }}
                                        visible={popovervisiable[id] !== 'undefined' && popovervisiable[id] === true ? true : false }
                                        overlay={[   
                                            (<Item key="editNote" value="editNote">{intl.formatMessage({ id: 'induct.edit' })}</Item>),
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
                            </List.Item>
                        </List>)
                    }):""
                }
                </JRoll>
                </div>
                {
                    showBar !== undefined ? 
                <div className="addmycourseQuestionDivInDetail" key={`${taskId}_addmycourseQuestionDiv_detail`} onClick={() => {}}>
                    <div className="addmycourseQuestionInDetal" onClick={()=>{openOrCloseNoteModalDlg({openstate:true})}}><FormattedMessage id="course.writeRecord" /></div>
                </div>:""
                }
                 <Modal className="notes-Modal"
                popup
                onClose={() => { openOrCloseNoteModalDlg() }}
                visible={showPostNoteDlg}
                animationType="slide-up"
                >
                <List renderHeader={() => <div style={{ fontSize: '14PX' }}><FormattedMessage id="course.writeRecord" /></div>} className="popup-list">
                    <List.Item>
                    <div className="note-title">
                        <InputItem placeholder={intl.formatMessage({ id: 'course.plzTitle' })} onChange={(v) => { setNotetitle(v) }} value={notetitle}>
                        </InputItem>
                    </div>

                     <div className="note-content">
                        <TextareaItem  placeholder={intl.formatMessage({ id: 'course.plzCont' })}
                                rows={6}
                                count={200}
                                maxLength={200}
                                editable={true}
                                onChange={(v) => { setNotecontent(v) }}
                                value={notecontent}
                        />
                    </div>
                    </List.Item>
                    <List.Item> <Button type="primary"  onClick={() => { submitNote() }}><FormattedMessage id="btn.sumbit" /></Button></List.Item>
                </List>
            </Modal>
            </div> 
    </div>)
}

export default NoteDetail;