/*
 * @Date: 2024-06-11 10:01:19
 * @LastEditTime: 2024-06-11 16:56:21
 * @FilePath: \OTSPhone\src\components\SiteStationComponent\TJValue\index.js
 * @Description: 
 */
/* eslint-disable jsx-a11y/anchor-is-valid */
import {useEffect,useState} from "react";
import "./index.less";
import {Table,Input,Button} from "antd";
import defaultSource from "./TJValue.json"
import {post} from '../../../util/request'
import { message } from "antd";
import { FormattedMessage,useIntl  } from 'react-intl';

const TJValue=(props)=>{
    const intl = useIntl();

    const {tags, data, opValue, setOpValue, cvValue, setCvValue,isInit,setIsInit} = props
    const init=()=>{
        if(isInit){
            let name = 'VX30303' || data.device
            let opData = tags.findIndex(v=>{return v.name == name+'.OP'})
            setOpValue(tags[opData]?.value)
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
        },
        {
            title: intl.formatMessage({ id: 'teacher.desc' }),
            dataIndex: "desc",
        }
    ];
    const setTag=(type)=>{
        let param = {
            tagList:JSON.stringify([
                {
                    "name":data.device+'.'+type,
                    "value":Number(type == 'OP'?opValue:cvValue)
                }
            ])
        }
        post('trainPano/panoSiteStation/setTags', param).then(res=>{
            message.success('写入成功')
        }).catch(err=>{
            message.error('写入失败')
        })
    }
    return (
        <div  className="TJValue">
            <Table
                columns={columns}
                dataSource={tableSource}
                pagination={false}
                scroll={{
                    y: 300
                }}
            ></Table>
             <div style={{display: 'block', marginTop: '10px'}}>
                <div style={{display: 'flex'}}>
                    <div style={{width: '120px', textAlign: 'right'}}>给定开度（OP）:&nbsp;&nbsp;</div>
                    <Input style={{width: '160px', marginRight: "5px",marginBottom:"5px"}} placeholder="0" value={opValue} onChange={(e)=>{setOpValue(e.target.value)}}/>
                    <Button onClick={()=>{setTag('OP')}} type="primary">写入</Button>
                </div>
                <div style={{display: 'flex'}}>
                    <div style={{width: '120px', textAlign: 'right'}}>阀门cv:&nbsp;&nbsp;</div>
                    <Input style={{width: '160px', marginRight: "5px",marginBottom:"5px"}} placeholder="0"  value={cvValue} onChange={(e)=>{setCvValue(e.target.value)}}/>
                    <Button onClick={()=>{setTag('cv')}} type="primary">写入</Button>
                </div>
                
            </div>
        </div>
    );
}
export default TJValue;