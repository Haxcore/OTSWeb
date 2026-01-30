import {useEffect, useState} from "react";
import { NavBar, Icon, InputItem, TextareaItem } from "antd-mobile";
import { postCourseQuestion } from "../../util/request";
import { ToastFunc } from "../../util";
import Jroll from "../../components/Jroll";
import { SafeArea } from "antd-mobile-v5";
import { FormattedMessage,useIntl  } from 'react-intl';


//任务的问答组件
const TaskCourseQuesion = (props) => {

    const [qtitle, setQtitle] = useState("");
    const [qcontent, setQcontent]=useState("");
    const [hasSub, setHasSub]=useState(false);
    const [ scrollRef, setScrollRef ] = useState("");
    const intl = useIntl();

    const {callBack,courseId,taskId,showable,questiontitle,questioncontent,questionid}=props;

    const submit=()=>{

        if(hasSub){
            ToastFunc({type:"info",content: intl.formatMessage({ id: 'tip.alreadySub' })});

            return;
        }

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
                    ToastFunc({type:"info",content: intl.formatMessage({ id: 'tip.commitSuc' })});
                    setHasSub(true);
                    callBack();
                }
            })
        }else{
            ToastFunc({type:"info",content:intl.formatMessage({ id: 'tip.titleOrcontCantEmpty' })});

            return;
        }

    }


    useEffect(()=>{
        if(showable === false){
            return 
        }
        setQtitle(questiontitle);
        setQcontent(questioncontent);

 
    }, [showable,questiontitle,questioncontent,questionid]);


    const headerRender = () => {
        return (<NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={() => {callBack()}} rightContent={<span  className={hasSub ? "has-submit" : "no-submit"} onClick={()=>{submit()}}><FormattedMessage id="btn.sumbit" /></span>}  >
            <FormattedMessage id="course.toAsk" />
        </NavBar>)
    }


    const[height,setHeight]=useState(document.documentElement.clientHeight);
    useEffect(()=>{
        const header =document.querySelector(".mycourseNoteHeader");
        if(header){
            let ght= height - header.scrollHeight;
            setHeight(ght)
        }
    },[setHeight])


    const getContent=()=>{
      return (
          <Jroll className="coursNoteDetail" scrollY={true} height={`${height}px`} onRef={setScrollRef}>
              <div className="note-title">
                  <InputItem placeholder={intl.formatMessage({ id: 'course.plzTitle' })}  onChange={(v) => {  setQtitle(v) }} value={qtitle}>
                  <FormattedMessage id="course.quesTitle" />
                  </InputItem>              
              </div>
             <div className="note-content">
                  {/* <InputItem value="提问内容" editable={false} /> */}
                  <TextareaItem  placeholder={intl.formatMessage({ id: 'course.plzCont' })}
                  title={intl.formatMessage({ id: 'course.quesCont' })}
                  rows={6}
                  count={200}
                  maxLength={200}
                  editable={true}
                  onChange={(v) => {setQcontent(v)}}
                  value={qcontent}
                  className="course-content"
                  onFocus={()=>{
                       if(scrollRef){
                           scrollRef.scrollToElement(".note-content");
                       }
                  }}
                  onBlur={()=>{
                     if(scrollRef){
                        scrollRef.scrollTo(0, 0);
                    }
                  }}
              />           
              </div>
                <div style={{"height": "1000px"}}></div>
              
          </Jroll>
      )
    }
    return showable ? (<div className="courseNote" key={`${taskId}_courseNote`} >
        <div style={{backgroundColor:"#fff"}}>
            <SafeArea position='top' />
        </div>
        <div className="mycourseNoteHeader">{headerRender()} </div>
        <div className="mycourseNoteCont">
            {getContent()}
        </div>
    </div>
    ): ""

     

}

export default TaskCourseQuesion;