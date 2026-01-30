/*
 * @Date: 2023-01-05 10:42:27
 * @LastEditTime: 2024-07-17 20:43:00
 * @FilePath: \OTSPhone\src\page\Examination\rank.js
 * @Description: 
 */
import {List} from "antd-mobile";
import "./index.less";
const rank=({_e,history})=>{

    const {canlookscore,theCharts}=_e;
    
    return    <div style={{width:"100%"}}>
                <div className="my-list">
                    {
                        theCharts.map((_e,_index)=>{
                            const {name,departmentName,no,score,}=_e;
                            //判断批阅以及是否及格
                            return  <div className="rank-rows" key={`${_e.id}_rankRows`}>
                                <div className="users">
                                    <span className={no<=3 ?"top3" :'count'}>{no}</span>
                                    <span className="picture"></span> {/* 因为接口没有用户头像，暂时写死了一个默认图片 */}
                                    <span className="username">{name}</span>
                                </div>
                                <div className="score">{`${canlookscore?parseFloat(score):"*"}%`}</div>
                            </div>
                            // <List.Item multipleLine  extra={no}>
                            //             <div style={{display:"flex"}}>
                            //                 <div className="title">
                            //                     {`得分:${canlookscore?parseFloat(score?.toFixed(2)):"*"}`}
                            //                 </div>                              
                            //             </div> 
                            //             <List.Item.Brief>{`${departmentName}:${name}`}</List.Item.Brief>
                            //         </List.Item>
                            //<Steps.Step title="已批阅" status="finish"  description=/>
                        })
                    }
                   
                </div>
              </div>

}
export default rank;