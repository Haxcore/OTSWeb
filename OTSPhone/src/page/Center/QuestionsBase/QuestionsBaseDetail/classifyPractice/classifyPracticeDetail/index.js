/*
 * @Date: 2022-10-08 16:48:23
 * @LastEditTime: 2024-06-05 19:48:25
 * @FilePath: \OTSPhone\src\page\Center\QuestionsBase\QuestionsBaseDetail\classifyPractice\classifyPracticeDetail\index.js
 * @Description: 
 */
import {useState,useEffect} from "react";
import {post,all} from "../../../../../../util/request.js"
import Practice from "../../../QuestionAnswer"
import StatusBox from "./../../../../../../components/StatusBox";
import { FormattedMessage } from 'react-intl';


 const typeConfigs = {
    selectquestionexam: <FormattedMessage id="practice.singlePrac" />,
    mulselectquestionexam: <FormattedMessage id="practice.mutiPrac" />,
    fillquestionexam: <FormattedMessage id="practice.fillPrac" />,
    judgequestionexam: <FormattedMessage id="practice.judgePrac" />,
    essayquestionexam: <FormattedMessage id="practice.easyPrac" />,
}

const ClassifyPracticeDetail=(props)=>{
    console.error("ClassifyPracticeDetail");
    const id=props.match.params.id;
    const [loading,setLoading]=useState(true);
    const [pagination,setPagination]=useState({id:id,type: "forClassifyExam"});
    const [sideSource,setSideSource]=useState([]);
    const [answerData,setAnswerData]=useState([]);
    const [questionInfo,setQuestionInfo]=useState([]);
    const [setting,setSetting]=useState({});
    const [examTime,setExamTime]=useState(0);
    const [useTime,setUseTime]=useState(0);
    const [isSubmit,setIsSubmit]=useState(true);
    const [totalScore,setTotalScore]=useState(0);

    const childrenType = props.location && props.location.params  ? props.location.params.childrenType : "";

    //!初始化并行请求
    const fetch = (params = {}) => {

        setLoading(true);

        const v1 = post('/practice/classify', params);//练习信息
        const v2 = post('/practice/records', params);//练习信息
        all([v1, v2]).then((res) => {
            //res为接收的数组
            const res1 = res[0].data.data;
            const res2 = res[1].data;
            const _questionInfo = res[0].data.questionInfo;
            setSideSource(res1);
            setAnswerData(res2);
            setQuestionInfo(_questionInfo);
            setLoading(false);
        });
    }

    //!初始化请求题目集合
    useEffect(() => {
        fetch({...pagination,childrenType:childrenType})
    }, []);
    const refresh=(setting={})=>{
        setSetting(setting);
        fetch({...pagination,childrenType:childrenType});
    }
    return (
            <div className="baseManagePage seq-baseMag" >        
                 {
                    loading?
                    <StatusBox status={"loading"} />
                    :
                    <Practice {...setting} rid={id} sourceAnswer={answerData} sourceSide={sideSource} sourceQuestionInfo={questionInfo} refresh={()=>refresh()} stype={"forClassifyExam"} childrenType={childrenType} title={typeConfigs[childrenType]} {...props}></Practice>
                 }
            </div>
    );
}
export default ClassifyPracticeDetail;