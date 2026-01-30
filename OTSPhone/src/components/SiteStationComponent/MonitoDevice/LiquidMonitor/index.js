/* eslint-disable jsx-a11y/anchor-is-valid */
import {useEffect,useState} from "react";
import "./index.less";
import {Table,Input,Button} from "antd";
import {post} from '../../../../util/request'
import { message } from "antd";

//液位计
const LiquidMonitor=(props)=>{
    const {tags, data, opValue, setOpValue, cvValue, setCvValue,isInit,setIsInit} = props
    const init=()=>{
        if(isInit){
           
        }
    }
    init()

    return (
        <div  className="FLMonitor">
           
        </div>
    );
}
export default FLMonitor;