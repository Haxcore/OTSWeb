
import './index.less'
import {Input} from 'antd-mobile-v5'
import {ReactComponent as LeftNextPage} from './icon/shangyibu.svg'
import {ReactComponent as RightNextPage} from './icon/xiayibu.svg'
import {ReactComponent as NextMorePage} from './icon/icon-shangyibu.svg'
import {ReactComponent as NextMoreDisabled} from './icon/disabledShangyibu.svg'
import {ReactComponent as NextDisabled} from './icon/nextDisabled.svg'
import { useEffect, useState } from 'react'

const TablePagination = (props)=>{
    const {total, pagination, changePagination} = props;
    const [pageSize, setpageSize] = useState(10)//每页数量
    const [current, setcurrent] = useState(1)//页码
    const sizeList = [10, 20, 30, 50, 100]
    const [startEnd, setStartEnd] = useState({start: 0, end: 0})
    useEffect(()=>{
        changePagination({
            current: 1,
            pageSize: 10
        })
    },[])
    useEffect(()=>{
        
        setcurrent(pagination.current)
        setpageSize(pagination.pageSize)
        let start = (pagination.current-1) * pagination.pageSize
        let end = pagination.current * pagination.pageSize-1
        setStartEnd({
            start:total>0?start+1:0, 
            end:end+1>total?total:end+1
        })
    }, [pagination, total])
    const pageSizeChange=(data)=>{
        let obj = JSON.parse(JSON.stringify(pagination))
        setpageSize(data)
        setcurrent(1)
        obj.pageSize = data
        obj.current = 1
        changePagination(obj)
    }
    const currentChange=(data)=>{
        let value = data.target.value
        if(value == 0 || value>Math.ceil(total/pageSize)){
            value = value.split('')
            value.pop()
            value = value.join('')
        }
        let list = value.split('')
        for(let i=list.length-1;i>=0;i--){
            if(Number(list[i]).toString() == 'NaN'){
                list.splice(i, 1)
            }
        }
        value = list.join('')
        if(!value){
            value = 1
        }
        let obj = JSON.parse(JSON.stringify(pagination))
        setcurrent(value)
        obj.current = Number(value)
        changePagination(obj)
    }
    const PageNext=(data)=>{
        let obj = JSON.parse(JSON.stringify(pagination))
        if(data>0){
            setcurrent(item=>{
                return item+1
            })
            obj.current = obj.current+1
        }else{
            setcurrent(item=>{
                return item-1
            })
            obj.current = obj.current-1
        }
        changePagination(obj)
    }
    const pageToTop=(data)=>{
        let obj = JSON.parse(JSON.stringify(pagination))
        if(data>0){
            setcurrent(Math.ceil(total/pageSize))
            obj.current = Math.ceil(total/pageSize)
        }else{
            setcurrent(1)
            obj.current = 1
        }
        changePagination(obj)
    }
    return(
        <div className="tablePagination">
            <div className="changeSize nextPage">
                {
                    current == 1?
                    <NextMoreDisabled style={{width: '14px', height: '14px', cursor: 'not-allowed'}}/>:
                    <NextMorePage style={{width: '14px', height: '14px'}} onClick={()=>{pageToTop(0)}}/>
                }
            </div>
            <div className="changeSize nextPage">
                {
                    current == 1?
                        <NextDisabled style={{width: '14px', height: '14px', cursor: 'not-allowed'}}/>:
                        <LeftNextPage style={{width: '20px', height: '20px'}} onClick={()=>{PageNext(0)}}/>
                }
            </div>
            <div className="allPage">
                <Input value={current} onChange={currentChange}/>
                <span style={{whiteSpace: 'nowrap'}}>共{Math.ceil(total/pageSize)}页</span>
            </div>
            <div className="changeSize nextPage rightNextPage">
                {
                    current >= Math.ceil(total/pageSize)?
                        <NextDisabled style={{width: '14px', height: '14px', transform:'rotate(180deg)', cursor: 'not-allowed'}}/>:
                        <RightNextPage style={{width: '20px', height: '20px'}} onClick={()=>{PageNext(1)}}/>
                }
            </div>
            <div className="changeSize nextPage">
            {
                    current >= Math.ceil(total/pageSize)?
                    <NextMoreDisabled style={{width: '14px', height: '14px', cursor: 'not-allowed', transform:'rotate(180deg)'}}/>:
                    <NextMorePage style={{width: '14px', height: '14px', transform:'rotate(180deg)'}} onClick={()=>{pageToTop(1)}}/>
                }
            </div>
            {/* <div className='pageSelect'>
                <Select
                    className="panelDetailView"
                    onChange={pageSizeChange}
                    value={pageSize}
                    options={sizeList.map(d=>({
                        value: d,
                        label: d,
                        key: d
                    }))}
                ></Select>
            </div> */}
            <div className='allTotal'>
                {startEnd?.start+'-'+startEnd?.end}&nbsp;&nbsp;共{total}条
            </div>
        </div>
    )
}
export default TablePagination