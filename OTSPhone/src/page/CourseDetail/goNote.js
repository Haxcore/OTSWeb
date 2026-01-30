import {useEffect, useState} from "react";
import { NavBar, Icon, InputItem, TextareaItem,WhiteSpace} from "antd-mobile";
import { postCourseMark } from "../../util/request";
import { ToastFunc } from "../../util";
import Jroll from "../../components/Jroll";
import { SafeArea } from "antd-mobile-v5";
import { FormattedMessage,useIntl  } from 'react-intl';

//任务的笔记组件
const TaskNote = (props) => {
    const intl = useIntl();

    const [notetitle, setNotetitle] = useState("");
    const [notecontent, setNotecontent]=useState("");
    const [hasSub, setHasSub]=useState(false);
    const [scrollRef, setScrollRef ] = useState("");


    const {callBack,courseId,taskId,showable,marktitle,markcontent,markid}=props;

    const submit=()=>{

        if(hasSub){
            ToastFunc({type:"info",content: intl.formatMessage({ id: 'tip.alreadySub' })});

            return;
        }


    //   let params={
    //     courseid:courseId,
    //     scoreContentRate: contentrate,
    //     scoreEasyRate: difficultyrate,
    //     scoreLogicRate: loigcrate,
    //     content:contentdesc,
    //   }
    //   postCommnent(params).then((data)=>{
    //       if(data.data.result === 'success'){//提交成功后返回
    //         initialState();
    //         callBack();
    //       }
    //   })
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
                    ToastFunc({type:"info",content: intl.formatMessage({ id: 'tip.commitSuc' })});
                    setHasSub(true);
                    callBack();
                }
            })
        }else{
            ToastFunc({type:"info",content: intl.formatMessage({ id: 'tip.titleOrcontCantEmpty' })});

            return;
        }

    }

    useEffect(()=>{
        if(showable === false){
            return 
        }

        setNotetitle(marktitle);
        setNotecontent(markcontent);

 
    }, [showable,marktitle,markcontent,markid]);


    
    const headerRender = () => {
        return (<NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={() => { callBack() }} rightContent={<span  className={hasSub ? "has-submit" : "no-submit"} onClick={() => { submit() }}><FormattedMessage id="btn.sumbit" /></span>}  >
            {
                markid !== "" ? <FormattedMessage id="course.editRecord" /> : <FormattedMessage id="course.writeRecord" />
            }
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
                  <InputItem placeholder={intl.formatMessage({ id: 'course.plzTitle' })}  onChange={(v) => {  setNotetitle(v) }} value={notetitle}>
                  <FormattedMessage id="course.recordTitle" />
                  </InputItem>              
              </div>
              
              <div className="note-content goNote-content">
                  {/* <InputItem value="笔记内容" editable={false} /> */}
                  <TextareaItem placeholder={intl.formatMessage({ id: 'course.plzCont' })}
                  title={intl.formatMessage({ id: 'course.recordCont' })}
                      rows={6}
                      count={200}
                      maxLength={200}
                      editable={true}
                      onChange={(v) => { setNotecontent(v) }}
                      value={notecontent}

                      onFocus={() => {
                           
                          if (scrollRef) {
                              scrollRef.scrollToElement(".goNote-content");
                          }
                      }}
                      onBlur={() => {
                          if (scrollRef) {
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

export default TaskNote;