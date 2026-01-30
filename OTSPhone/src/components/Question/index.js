import SingleQuestion from "./singleQuestion.js"
import FillQuestion from "./fillQuestion.js"
import MultiQuestion from "./multiQuestion.js"
import JudgeQuestion from "./judgeQuestion.js"
import EasyQuestion from "./easyQuestion.js"
import QuestionAnswer from "./questionAnswerTemplate"
import { WhiteSpace, WingBlank } from "antd-mobile"
import { FormattedMessage,useIntl  } from 'react-intl';

//高级组件用来渲染上方组件
//mode 0为考试 1为结果查看模式 2为批阅模式
const question=({data,index,currentIndex,autoGroup,mode=0,showComment=true,needShowCondition=true,onlyShowAnswer=false,isReport=false,showTitleIndex,changeCounter})=>{
    
    let dom="";
    if( index!== currentIndex && !autoGroup ){
        // console.log('分组展示');
        //return dom;
    }
    if(!changeCounter){//解决题库练习时changeCounter为空报错的问题
        changeCounter=()=>{};
    }
    switch (data.questiontype) {
        case "selectquestionexam":
            dom =  <SingleQuestion data={data} mode={mode} onlyShowAnswer={onlyShowAnswer} showTitleIndex={showTitleIndex} changeCounter={changeCounter}></SingleQuestion>
            
            break;
        case "mulselectquestionexam":
            
            dom =  <MultiQuestion data={data} mode={mode} onlyShowAnswer={onlyShowAnswer} showTitleIndex={showTitleIndex} changeCounter={changeCounter}></MultiQuestion>
            break;
        case "judgequestionexam":
            
            dom =  <JudgeQuestion data={data} mode={mode} onlyShowAnswer={onlyShowAnswer} showTitleIndex={showTitleIndex} changeCounter={changeCounter}></JudgeQuestion>
            break;
        case "fillquestionexam":

            dom =  <FillQuestion data={data} mode={mode} needShowCondition={needShowCondition} isReport={isReport} showTitleIndex={showTitleIndex} changeCounter={changeCounter}></FillQuestion>
            break;
        case "essayquestionexam":

            dom = <EasyQuestion data={data} mode={mode} showTitleIndex={showTitleIndex} changeCounter={changeCounter}></EasyQuestion>
            break;
        default:
            dom = autoGroup?

                    <div className="groupTitle">
                        {data.title} <FormattedMessage id="mock.total2" />{data.questionnumber}<FormattedMessage id="unit.question" />,<FormattedMessage id="mock.total2" />{data.totalscore ? data.totalscore.toFixed(1): data.totalscore }<FormattedMessage id="unit.score" />
                        <WhiteSpace/>
                    </div>

                :
                <div><FormattedMessage id="train.noMatch" /></div>
            break;
        }
    // 如果为结果查看
    if(mode===1){
            dom=<div className="reportArial">
                    {dom}
                    <QuestionAnswer data={data} showComment={showComment} onlyShowAnswer={onlyShowAnswer}></QuestionAnswer>
                </div>
    }
    //问卷结果查看
    else if(mode===2){
        dom=<div className="reportArial">
                    {dom}
                </div>
    }
    return dom
   
}
export default question;