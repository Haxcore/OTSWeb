import SingleQuestion from "./SingleQuestion.js"
// import FillQuestion from "./fillQuestion.js"
import MultiQuestion from "./multiQuestion.js"
import JudgeQuestion from "./judgeQuestion.js"
// import EasyQuestion from "./easyQuestion.js"

//高级组件用来渲染上方组件
//mode 0为考试 1为结果查看模式 2为批阅模式
const question=(params)=>{
    let dom="";
    const {data,mode=0}=params
    switch (data.questiontype) {
        case "selectquestionexam":
            dom =  <SingleQuestion {...params} mode={mode}></SingleQuestion>
            
            break;
        case "mulselectquestionexam":
            
            dom =  <MultiQuestion {...params} mode={mode}></MultiQuestion>
            break;
        case "judgequestionexam":
            
            dom =  <JudgeQuestion {...params} mode={mode}></JudgeQuestion>
            break;
        // case "fillquestionexam":

        //     dom =  <FillQuestion {...params} mode={mode}></FillQuestion>
        //     break;
        // case "essayquestionexam":

        //     dom = <EasyQuestion {...params} mode={mode}></EasyQuestion>
        //     break;
        default:
            dom= <div></div>
            break;
        }
    return dom
   
}
export default question;