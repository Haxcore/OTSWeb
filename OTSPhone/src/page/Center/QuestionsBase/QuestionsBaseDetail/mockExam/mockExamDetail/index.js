/*
 * @Date: 2022-10-08 16:48:23
 * @LastEditTime: 2024-06-06 09:55:59
 * @FilePath: \OTSPhone\src\page\Center\QuestionsBase\QuestionsBaseDetail\mockExam\mockExamDetail\index.js
 * @Description: 
 */
import {useState,useEffect} from "react";
import {all,queryMockExam,post} from "../../../../../../util/request.js"
import Practice from "../../../QuestionAnswer"
import StatusBox from "./../../../../../../components/StatusBox";
import { FormattedMessage } from 'react-intl';

const MockExamDetail=(props)=>{

    const id=props.match.params.id;
    const [loading,setLoading]=useState(true);
    const [pagination,setPagination]=useState({id:id,type: "forMockExam"});
    const [sideSource,setSideSource]=useState([]);
    const [answerData,setAnswerData]=useState([]);
    const [questionInfo,setQuestionInfo]=useState([]);
    const [setting,setSetting]=useState({});
    const [examTime,setExamTime]=useState(0);
    const [useTime,setUseTime]=useState(0);
    const [isSubmit,setIsSubmit]=useState(true);
    const [totalScore,setTotalScore]=useState(0);
    //!初始化并行请求
    const fetch = (params = {}) => {

        setLoading(true);
        const pre=post('/practice/isPracticeExist',params);//练习信息
        pre.then((res) => {
            if (res.status === 200 && res.data.data === 'success') {
                const v1 = queryMockExam(params)

                all([v1]).then((res) => {
                    //res为接收的数组
                    const res1 = res[0].data.info.data;
                    const _questionInfo = res[0].data.info.questionInfo;
                    setSideSource(res1);
                    setAnswerData(res[0].data.answers);
                    setQuestionInfo(_questionInfo);
                    setExamTime(res[0].data.examinationTime);
                    setIsSubmit(res[0].data.isSubmit);
                    setUseTime(res[0].data.usetime);
                    setTotalScore(res[0].data.totalScore);
                    setLoading(false);
                });
            }
        });
    };
    //!初始化请求题目集合
    useEffect(() => {
        fetch({...pagination})
    }, []);
    const refresh=(setting={})=>{
        setSetting(setting);
        fetch({...pagination});
    }
    return (
            <div className="baseManagePage seq-baseMag" >        
                 {
                    loading?
                    <StatusBox status={"loading"} />
                    :
                    <Practice totalScore={totalScore} isSubmit={isSubmit} useTime={useTime} rid={id} stype={"forMockExam"} sourceAnswer={answerData} sourceSide={sideSource} sourceQuestionInfo={questionInfo} setting={setting} refresh={refresh} title={<FormattedMessage id="train.simExam" />} {...props} mock={true} examinationTime={examTime}></Practice>
                 }
            </div>
    );
}
export default MockExamDetail;