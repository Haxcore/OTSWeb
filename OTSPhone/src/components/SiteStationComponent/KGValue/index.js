/* eslint-disable jsx-a11y/anchor-is-valid */
import {useEffect,useState} from "react";
import "./index.less";
import {Button, Table,Input, message} from "antd";
import defaultSource from "./KGValue.json"
import { postJSON, postUploadFile } from "../../../util/request";
import { FormattedMessage,useIntl  } from 'react-intl';

const KGValue=(props)=>{
    const intl = useIntl();

    const {tags, data, cvValue, setCvValue,isInit,setIsInit, valueName, updateStepTable} = props
    const init=()=>{
        if(isInit){
            let name = 'VX30303' || data.device
            let cvData = tags.findIndex(v=>{return v.name == name+'.cv'})
            setCvValue(tags[cvData]?.value)
            setIsInit(false)
        }
    }
    init()
    let tableSource=defaultSource;
    let columns = [
        {
            title: intl.formatMessage({ id: 'teacher.baseInfo' }),
            width: 180,
            dataIndex: 'baseinfo',
        },
        {
            title: intl.formatMessage({ id: 'teacher.numValue' }),
            width: 80,
            dataIndex: 'data',
        },
        {
            title: intl.formatMessage({ id: 'teacher.unit' }),
            dataIndex: "dw",
            width: 80,
        },
        {
            title: intl.formatMessage({ id: 'teacher.desc' }),
            dataIndex: "desc",
        }
    ];
    const saveValveContent=(valveSwitch)=>{
        let fromdata = new FormData()
        fromdata.append('id', data.id)
        fromdata.append("videoBrowseTime", 0)
        fromdata.append('imgArray', '')
        fromdata.append("deleteImgArray", '')
        fromdata.append("imgBrowseTime", 0)
        fromdata.append("examination", '[]')
        fromdata.append("passRate", 0)
        fromdata.append('fromFile', null)
        fromdata.append("retakeExam", false)
        fromdata.append("examNum", 0)
        fromdata.append("device", valueName);
        fromdata.append("title", valueName);
        fromdata.append('valveState', valveSwitch)
        postUploadFile('/trainPano/panoSiteStation/updateValue', fromdata).then(res=>{

        })
    }
    const OpenState=(state)=>{
        if(state == 1){
            saveValveContent(true)
        }
        if(state == 2){
            saveValveContent(!data.valveState)
        }
        if(state == 3){
            saveValveContent(false)
        }
        updateStepTable('updateValve', data.id)
        // window.location.reload()
        let param = {
            "tagList":JSON.stringify([
                {
                    "name":data.device+(state!=3?".STATUS":".POWEROFF"),
                    "value":state!=3,
                    "type":0
                },
            ])
        }
        postJSON('trainPano/panoSiteStation/setTags', param).then(res=>{
            message.success(intl.formatMessage({ id: 'teacher.writeSuc' }))
        }).catch(err=>{
            message.error(intl.formatMessage({ id: 'teacher.writeFail' }))
        })
    }
    const setTag=()=>{
        let param = {
            "tagList":JSON.stringify([
                {
                    "name":data.device+".cv",
                    "value":Number(cvValue)
                },
            ])
        }
        postJSON('trainPano/panoSiteStation/setTags', param).then(res=>{
            message.success(intl.formatMessage({ id: 'teacher.writeSuc' }))
        }).catch(err=>{
            message.error(intl.formatMessage({ id: 'teacher.writeFail' }))
        })
    }
    return (
        <div  className="KGValue">
            <Table
                columns={columns}
                dataSource={tableSource}
                pagination={false}
                scroll={{
                    y: 300
                }}
            ></Table>

            <div style={{ marginTop: '10px'}}>
                <div className="changeStateBtn">
                    <Button onClick={()=>{OpenState(1)}}>{intl.formatMessage({ id: 'teacher.openOrder' })}</Button>
                    <Button onClick={()=>{OpenState(2)}}>{intl.formatMessage({ id: 'teacher.openCloseOrder' })}</Button>
                    <Button onClick={()=>{OpenState(3)}}>{intl.formatMessage({ id: 'teacher.closeOrder' })}</Button>
                </div>
                <div style={{marginTop: "10px"}}>
                {intl.formatMessage({ id: 'teacher.cv' })}:&nbsp;&nbsp;
                    <Input value={cvValue} onChange={(e)=>{setCvValue(e.target.value)}} style={{width: '160px', marginRight: "5px",marginBottom:"5px"}} placeholder="0" />
                    <Button onClick={()=>{setTag('cv')}} type="primary">{intl.formatMessage({ id: 'teacher.writeIn' })}</Button>
                </div>
               
            </div>
        </div>
    );
}
export default KGValue;