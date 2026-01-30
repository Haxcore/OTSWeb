import "./index.less";
import { useEffect, useState, useCallback } from "react";
import { NavBar, Icon,Button, Modal, List, WhiteSpace} from "antd-mobile";
import PageWrap from "./../../components/PageWrap";
import {useRequestData} from "./../../util/hooks";
import {queryQuestionNaireReport} from "./../../util/request";
import StatusBox from "./../../components/StatusBox";
import QuestionAnswer from "./../../components/Question"
// import {qType} from "./starting"
import { SafeArea} from "antd-mobile-v5";
import { FormattedMessage ,useIntl} from 'react-intl';

// todo 需要做上拉加载更多。确定接口数据之后再新增此功能
const QuestionNaireResult = ({config}) => {
    const intl = useIntl();

    const [curQuestion,SetCurQuestion]=useState();
    const [curIndex,SetCurIndex]=useState(1);
    const [showAnswerCardDlg,setShowAnswerCardDlg]=useState(false);
    const qType = {
        "selectquestionexam": intl.formatMessage({ id: 'practice.single' }),
        "mulselectquestionexam": intl.formatMessage({ id: 'practice.multiSelect' }),
        "judgequestionexam":  intl.formatMessage({ id: 'practice.judge' }),
        "fillquestionexam":  intl.formatMessage({ id: 'practice.fillQue' }),
        "essayquestionexam":  intl.formatMessage({ id: 'practice.easy' }),
    }
    
    useEffect(() => {
        if(curQuestion){
            SetCurIndex(curQuestion.no);
        }
    }, [curQuestion])
 
    const headerRender = useCallback(() => {
        return [
            <NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={() => {config.goBack() }}
            rightContent={
 
                <div>
                <Button className="submit" onClick={() =>{setShowAnswerCardDlg(true)}}><FormattedMessage id="label.answerCard" /></Button>
             </div>

            }
            >
               <FormattedMessage id="train.QAReport" />
            </NavBar>
        ]
    }, [])

    //todo 待封装查询报告详情数据

    let [status,data] =useRequestData(queryQuestionNaireReport,null,config);

    useEffect(()=>{
        if(status==="success"&&data.data){
            SetCurQuestion(data.data[0]);
        }
    },[data, status]);
    

    function changeQuestion(oper,index){
        //true上一题 false 下一题
        let newIndex=index;
        if(oper){
            newIndex=newIndex+1;
        }else{
            newIndex=newIndex-1;
        }
        //如果当前索引不合法则return退出
        if(newIndex<=0||newIndex>data.data.length){
            return;
        }
        //切换题目，遍历集合
        const cur=data.data.find(function(_e) {  //find返回符合筛选挑条件的第一个元素
            return newIndex===_e.no;
        })
        if(cur){ 
            SetCurQuestion(cur);
        }else{
            //递归调用 是否没有上一步题目
            changeQuestion(oper,newIndex);
        }
    }

    const [width, setWidth] = useState(document.documentElement.clientWidth);
    useEffect(() => {
        // ! 正式环境和本地环境不同。本地环境需要减去底部tab的高度
        
        const cwidth = document.documentElement.clientWidth/6 -20;
        setWidth(cwidth)
    }, [setWidth])

    //点击答题卡
    const onClickAnswerCard = (e, i) => {
        //切换当前索引
        let newIndex= i+1;
        SetCurIndex(newIndex);

         //切换题目，遍历集合
         const cur=data.data.find(function(_e) {  //find返回符合筛选挑条件的第一个元素
            return newIndex===_e.no;
        })

        if(cur){ 
            SetCurQuestion(cur);
        }

    }

    return (<>
    <div style={{backgroundColor:"#fff"}}>
        <SafeArea position='top' />
    </div>
    <PageWrap className="NairePage" headerRender={headerRender} status={status} pullRefresh={false}>
        {
                curQuestion?
                <div>
                    <div className="header-content">
                        <div className="type" >{`[${qType[curQuestion.questiontype]}]`}&nbsp;</div>
                        <div >{curQuestion && data && data.data ? `${curQuestion.no}/${data.data.length}` : ""}</div>
                    </div>

                    <div style={{padding:'20px'}}>
                        <QuestionAnswer data={curQuestion} mode={2} showComment={false}></QuestionAnswer>
                    </div>
                    <div className="footer">
                        <Button style={{width:"47%"}} onClick={()=>changeQuestion(false,curIndex)}><FormattedMessage id="btn.prevQue" /></Button>
                        <Button style={{width:"47%",marginLeft:'5px'}} onClick={()=>changeQuestion(true,curIndex)}><FormattedMessage id="btn.nextQue" /></Button>
                    </div>


                    <Modal
                        className="naireModalLess"
                        popup
                        visible={showAnswerCardDlg}
                        closable={true}
                        onClose={() => { setShowAnswerCardDlg(false); console.log("关闭窗口") }}
                        animationType="slide-up"
                        afterClose={() => { }}
                    >
                        <List renderHeader={() => <div><FormattedMessage id="label.answerCard" /></div>} className="popup-list">
                            <ul style={{ textAlign: "left" }}>
                                {data && data.data.length > 0 ? data.data.map((_e, _index) => {

                                    return <div key={_e.id} style={{ display: "inline-block", margin: "0 10px", width: `${width}px` }}>
                                        <li className={`question_index`} onClick={() => onClickAnswerCard(_e, _index)}>{_e.no}</li>
                                        {
                                            curIndex === _index + 1 ? <li key={{ _index }} className="currentQuestion"></li> : ''
                                        }
                                        <WhiteSpace></WhiteSpace>
                                    </div>

                                }) : ""}
                            </ul>
                        </List>

                    </Modal>

                </div>
                :
                <StatusBox status={"null"} size={"sm"} />
                }
    </PageWrap>
    </>);
}

export default QuestionNaireResult;