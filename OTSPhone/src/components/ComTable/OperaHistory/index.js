/*
 * @Date: 2022-10-08 16:48:21
 * @LastEditTime: 2024-06-07 13:54:07
 * @FilePath: \OTSPhone\src\components\ComTable\OperaHistory\index.js
 * @Description: 
 */
import { List } from "antd-mobile";
import {Steps } from "antd-mobile-v5";
import { useRequestPageData } from "../../../util/hooks";
import { queryTableHistoryOpera } from "../../../util/request";
import "./history.less"
import JRoll from "../../Jroll";
import { FormattedMessage,useIntl  } from 'react-intl';

const Step =Steps.Step;

const TableHistory = (props) => {
    const intl = useIntl();
    
    const {tableid,tableType,height}=props;
    let params={
        tableid : tableid,
        TableType : tableType
    };

    let [qStatus,tdata,callback] = useRequestPageData(queryTableHistoryOpera, null, null,params,false);//查询问答数据(需要分页)

    const getStatus = (obj) => {
        switch (obj) {
            case intl.formatMessage({ id: 'todo.approval' }): return "wait";
            case intl.formatMessage({ id: 'btn.disagree' }): return "error";
            default: return "process";
        }
    }


    return (<div className="historyPage" >
        <JRoll scrollY={true} status={qStatus} height={height} callback={() => { callback() }}>
            <Steps size={tdata ? tdata.length : "-"}  current={tdata ? tdata.length : "-"}  direction="vertical" >
         
            {
                tdata ? tdata.map((rw, i) => {
                    let [name, dealtime, OperName, dealresoult, Des,depart] = rw.cell

                    return (<Step className="dListItem" status={getStatus(dealresoult)} key={`${dealtime}_dListItem_index${i}`} title={
                        <List className="item-down">
                            <div className={`item-content status_${getStatus(dealresoult)}`}>{dealresoult}</div>
                            <div className="item-right">
                                <div className="item-emp">
                                    <div className="item-icon"></div>
                                    <div className="item-name">{name}</div>
                                    <div className="item-dep">{depart}</div>
                                </div>
                                <div className="item-dec c-omit3">{Des}</div>
                            </div>
                        </List>
                    } />)
                }) : ""
            }
               </Steps>
        </JRoll>
    </div>
  
    
    );
}
export default TableHistory;