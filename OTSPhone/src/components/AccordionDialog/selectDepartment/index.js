
import { Accordion,Button} from "antd-mobile";
import { Radio, } from "antd-mobile-v5";
import { AddOutline } from 'antd-mobile-icons'
import { useEffect, useState } from "react";
import { selectDepartMents } from "../../../util/request";
import { useRequestAccordionData, useRequestPageData } from "../../../util/hooks";
import { FormattedMessage,useIntl  } from 'react-intl';

import "./index.less";


const SelectDepartMent = (props) => {
    const intl = useIntl();

    const {type,dialogBack,dialogCallback} = props
    let param={
        filter: 'all',
        needcode: 'true',
        fromVisitor : type
    }
    let [dep_status, dep_data, dep_datasource, dep_pageCallback] = useRequestAccordionData(selectDepartMents, null, null,param);
    let [depart, setDepart] = useState([])
    let [result, setResult] = useState({})
    let [dep_obj, setDep_obj] = useState({})
    const [radiokey, setRadiokey] = useState("");

    const radioOnChange=(key,value)=>{
        if(radiokey && radiokey.id === key){
            setRadiokey({});
        }else{
            setRadiokey({id:key,value:value});
        }
    }

    useEffect(() => {
        let arr = []
        arr.push(dep_data)
        setDepart(arr)
    }, [dep_data])

    useEffect(()=>{
        let obj={...result}
        setDep_obj(obj)
    },[result])


    const callbackOK=()=>{
        let dep_type = type ? type : 'department'
        if(radiokey.id ){
            dialogCallback(radiokey.id,radiokey.value,dep_type);
            setRadiokey({});
        }
    }


    const headerAC=(_e,index)=>{
        return (<div className='level_row' style={{paddingLeft:`${index*15}px`}} key={`first-level_${_e.metadata?.id}`}>
                {
                    _e.children?.length ?<span className="openstate"></span>: <span style={{width:'37px'}}></span>
                }
                <Radio value={_e.metadata?.id} onChange={()=>{radioOnChange(_e.metadata?.id,_e.data?.title)}}>{_e.data?.title }</Radio>
            </div>)
    }


    const DG = (list, index) => {
        let num = index + 1
        return (
            <div>
                { list && list.length > 0 ?
                    list.map((_e, _i) => {
                        return (<div className="select-container" key={`key_dep_${_e.metadata?.id}`} >
                            <Accordion accordion openAnimation={{}} key={`ac_${_e.metadata?.id}`}>
                                <Accordion.Panel header={headerAC(_e,index)} key={_e.metadata?.id} code={_e.metadata?.id}>
                                    
                                    {_e.children && _e.children.length>0?
                                        DG(_e.children,num)
                                    :''}

                                </Accordion.Panel>
                            </Accordion>
                   
                        </div>

                        )
                    }) : ''}
            </div>
        )


    }


    return props.showable ? (
        <div className="selectDepartmentPage" >
             <Radio.Group >
                {depart && depart.length > 0 ? DG(depart, 0) : ''}
             </Radio.Group>
             <div className="footer-bar">
                <Button className="btn-cancle"   onClick={() => {dialogBack() }} >{intl.formatMessage({ id: 'btn.cancle' })}</Button> 
                <Button className="btn-ok"   onClick={() => {callbackOK()}} >{intl.formatMessage({ id: 'btn.ok' })}</Button>
             </div>
    
        </div>) : null;
}

export default SelectDepartMent;