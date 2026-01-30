/*
 * @Date: 2023-01-05 10:42:22
 * @LastEditTime: 2024-06-06 10:16:38
 * @FilePath: \OTSPhone\src\page\Center\QuestionsBase\QuestionsBaseDetail\orderPractice\index.js
 * @Description: 
 */
import {useState,useEffect} from "react";
import { allListTypeCount,getOrderExerciseAnwsers,all,post} from "../../../../../util/request.js"
import Practice from "../../QuestionAnswer"
import StatusBox from "./../../../../../components/StatusBox";
import { FormattedMessage } from 'react-intl';

const OrderPractice=(props)=>{

    const id=props.match.params.id;
    const [loading,setLoading]=useState(true);
    const [pagination,setPagination]=useState({id:id,type:"forOrderExam"});
    const [sideSource,setSideSource]=useState([]);
    const [answerData,setAnswerData]=useState([]);
    const [questionInfo,setQuestionInfo]=useState([]);
    const [setting,setSetting]=useState({});
    //!初始化并行请求
    const fetch = (params = {}) => {

        setLoading(true);
        const pre = post('/practice/isPracticeExist', params);//练习信息
        pre.then((res) => {
            if (res.status === 200 && res.data.data === 'success') {
                const v1 = allListTypeCount(params);//练习信息
                const v2 = getOrderExerciseAnwsers(params);//答案

                all([v1, v2]).then((res) => {
                    //res为接收的数组
                    const res1 = res[0].data.data;
                    const res2 = res[1].data;
                    const _questionInfo = res[0].data.questionInfo;
                    setSideSource(res1);
                    setAnswerData(res2);
                    setSetting(res2.setting);
                    setQuestionInfo(_questionInfo);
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
                    <Practice rid={id} stype={"forOrderExam"} sourceAnswer={answerData} sourceSide={sideSource} sourceQuestionInfo={questionInfo} refresh={refresh} title={<FormattedMessage id="practice.order" />} {...props} mock={false}></Practice>
                 }
            </div>
    );
}
export default OrderPractice;