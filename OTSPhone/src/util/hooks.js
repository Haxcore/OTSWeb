import { useRef } from "react";
import { useState, useEffect, useCallback } from "react";
import cookie from "react-cookies"

/** 
 * 自定义hooks useRequest 用来做页面的
 * @method useRequest
*/
export function useRequest(method, params = {}) {
    const [data, setData] = useState([]);
    const [status, setStatus] = useState("loading");
    //useMemo和useCallback都会在组件第一次渲染的时候执行，之后会在其依赖的变量发生改变时再次执行；
    //并且这两个hooks都返回缓存的值，useMemo返回缓存的变量，useCallback返回缓存的函数。
    const onRefresh = (p = {}) => {
        return method({...params,...p}).then((responen) => {
            if (responen.status === 200 && responen.data) {
                if (responen.data.data && responen.data.data.length > 0) {//responen.data.data 存在数据
                    setStatus("success");
                    setData(responen.data.data);
                } else if (responen.data) {//responen.data 存在数据
                    setStatus("success");
                    setData(responen.data);
                } else {
                    setStatus("null")
                }
            } else {
                setStatus("error")
            }
            return responen;
        }).catch(() => {
            setStatus("error")
        })
    }

    useEffect(() => {
        const loadData = async () => {
            setStatus("loading");
            try {
                let responen = await method(params);
                if (responen.status === 200 && responen.data) {
                    if (responen.data.data && responen.data.data.length > 0) {//responen.data.data 存在数据
                        setStatus("success");
                        setData(responen.data.data);
                    } else if (responen.data) {//responen.data 存在数据
                        setStatus("success");
                        setData(responen.data);
                    } else {
                        setStatus("null")
                    }
                } else {
                    setStatus("error")
                }
            } catch (e) {
                setStatus("error")
            }
        }
        loadData();
    }, [])
    return [data, status, onRefresh];
}





/** 
 * 自定义hooks useRequestPageData 用来判断页面数据
 * @method useRequestPageData
 * needPage:表示是否需要分页
*/
export function useRequestPageData(method, type = null, dispatch = null,fparams=null,needPage=true) {
    const [status, setStatus] = useState("noAction");
    const [pageno, setPageNo] = useState(1);
    const [lock, setLock] = useState(false);
    const itemPerPage = needPage ? 10 : 1000;//判断是否需要分页
    const [data, setData] = useState([]);
    const special = (type=='class' || type=='exam'|| type=='course') ? true : false

    const pageCallback = () => {

        if (lock) {
            return;
        }

        if (status !== "noData") {//无数据不再执行刷新动作
            setLock(true);
            setStatus('refresh');

            let params = { ...fparams, page: pageno + 1, rows: itemPerPage };

            if (dispatch) {
                return method(type, dispatch, params).then((res) => {
                    console.log('res1',res);
                    setLock(false);
                    if (res.status === 200 && res.data) {//执行成功

                        let _resData = special ? res.data.forStudy : res.data

                        setStatus('loadSuccess');
                        if (_resData.total > 0) {//有数据

                            if(_resData.records !== undefined ){//返回的标识中存在records记录总数
                                
                                if(_resData.data !== undefined){
                                    if(_resData.data.length !== itemPerPage){
                                        setStatus('noData'); 
                                    }else{
                                        setStatus('loadSuccess');
                                    }    
                                }else if(_resData.rows !== undefined){
                                    if(_resData.rows.length !== itemPerPage){
                                        setStatus('noData');
                                    }else{
                                        setStatus('loadSuccess');
                                    } 
                                    
                                }else if(_resData.records !== itemPerPage){
                                    setStatus('noData');
                                }else{
                                    setStatus('loadSuccess');
                                }

                            }else{
                                if(_resData.data && _resData.data.length !== itemPerPage){
                                    setStatus('noData'); 
                                }else if(_resData.rows && _resData.rows.length !== itemPerPage){
                                    setStatus('noData'); 
                                }else{
                                    setStatus('loadSuccess');
                                }
                            }  
                            

                            setPageNo(params.page);//页面编号自加1
                            
                        } else {//页码数大于等于页码总数，认为到了最后一页，显示无剩余数据
                            setStatus('noData');
                        }

                    } else {
                        setStatus('loadFail');
                    }
                    return res;
                }).catch(() => {
                    setStatus("loadFail")
                })
            } else {//dispatch 为空，需要设置data
                return method(params).then((res) => {
                    console.log('res2',res);

                    setLock(false);
                    if (res.status === 200 && res.data) {//执行成功

                        let _resData = special ? res.data.forStudy : res.data

                        setStatus('loadSuccess');
                        if (_resData.total > 0) {//有数据
                           
                            if (_resData.data) {
                                let vdata = [...data, ..._resData.data];
                                setData(vdata);
                                if(_resData.data.length !== itemPerPage){
                                    setStatus('noData');
                                }
                            } else if (_resData.rows) {
                                let vdata = [...data, ..._resData.rows];
                                setData(vdata);
                                if(_resData.rows.length !== itemPerPage){
                                    setStatus('noData');
                                }
                            } else {
                                let vdata = [...data, ..._resData.data];
                                setData(vdata);
                                if(_resData.data.length !== itemPerPage){
                                    setStatus('noData');
                                }
                            }

                            setPageNo(params.page);//页面编号自加1
                        } else {//页码数大于等于页码总数，认为到了最后一页，显示无剩余数据
                            setStatus('noData');
                        }

                    } else {
                        setStatus('loadFail');
                    }
                    return res;
                }).catch(() => {
                    setStatus("loadFail")
                })
            }
        }
    }


    useEffect(() => {
        
        let params={...fparams, page: 1, rows: itemPerPage };
        const loadData = async () => {
            try {
                if (dispatch) {
                    let responen = await method(type, dispatch, {...fparams, page: 1, rows: itemPerPage });
                    console.log('res3',responen);

                    if (responen.status === 200 && responen.data) {//执行成功

                        let _resData = special ? responen.data.forStudy : responen.data

                        if (_resData.total > 0 || (type == 'myTraincenter' && _resData.data.length>0)) {//有数据


                            if(_resData.records !== undefined ){//返回的标识中存在records记录总数
                                
                                if(_resData.data !== undefined){
                                    if(_resData.data.length !== itemPerPage){
                                        setStatus('noData'); 
                                    }else{
                                        setStatus('loadSuccess');
                                    }    
                                }else if(_resData.rows !== undefined){
                                    if(_resData.rows.length !== itemPerPage){
                                        setStatus('noData');
                                    }else{
                                        setStatus('loadSuccess');
                                    } 
                                    
                                }else if(_resData.records !== itemPerPage){
                                    setStatus('noData');
                                }else{
                                    setStatus('loadSuccess');
                                }

                            }else{
                                if(_resData.data && _resData.data.length !== itemPerPage){
                                    setStatus('noData'); 
                                }else if(_resData.rows && _resData.rows.length !== itemPerPage){
                                    setStatus('noData'); 
                                }else{
                                    setStatus('loadSuccess');
                                }
                            }  
                            setPageNo(params.page);//初始化页号
                            
                        } else {//无数据
                            setStatus('noData');
                        }
                    } else {
                        setStatus("loadFail")
                    }
                } else {

                    let responen = await method(params);
                    console.log('res4',responen);

                    if (responen.status === 200 && responen.data) {//执行成功
                        let _resData = special ? responen.data.forStudy : responen.data
                        if (_resData.total > 0) {//有数据
                            setStatus('loadSuccess');
                            
                            if (_resData.data) {
                                setData(_resData.data);
                                if (_resData.data.length !== itemPerPage) {
                                   setStatus('noData');
                                }
                            } else if (_resData.rows) {
                                setData(_resData.rows);
                                if (_resData.rows.length !== itemPerPage) {
                                    setStatus('noData');
                                 }
                            } else {
                                setData(_resData.data);
                                if (_resData.data.length !== itemPerPage) {
                                    setStatus('noData');
                                 }
                            }
                            setPageNo(params.page);//初始化页号
                            
                        } else {//无数据
                            setStatus('noData');
                            setData([]);
                        }
                    } else {
                        setStatus("loadFail")
                    }
                }


            } catch (e) {
                setStatus("loadFail")
            }
        }
        loadData();
    }, [JSON.stringify(fparams)])

    //重新加载数据
    const refreshData=(p={}) => {
        
        let params={...p, page: 1, rows: itemPerPage,...fparams };
        const loadData = async () => {
            try {
                if (dispatch) {
                    let responen = await method(type, dispatch, params);
                    console.log('res5',responen);
                    if (responen.status === 200 && responen.data) {//执行成功

                        let _resData = special ? responen.data.forStudy : responen.data

                        if (_resData.total > 0) {//有数据

                            if(_resData.records !== undefined ){//返回的标识中存在records记录总数
                                
                                if(_resData.data !== undefined){
                                    if(_resData.data.length !== itemPerPage){
                                        setStatus('noData'); 
                                    }else{
                                        setStatus('loadSuccess');
                                    }    
                                }else if(_resData.rows !== undefined){
                                    if(_resData.rows.length !== itemPerPage){
                                        setStatus('noData');
                                    }else{
                                        setStatus('loadSuccess');
                                    } 
                                    
                                }else if(_resData.records !== itemPerPage){
                                    setStatus('noData');
                                }else{
                                    setStatus('loadSuccess');
                                }

                            }else{
                                if(_resData.data && _resData.data.length !== itemPerPage){
                                    setStatus('noData'); 
                                }else if(_resData.rows && _resData.rows.length !== itemPerPage){
                                    setStatus('noData'); 
                                }else{
                                    setStatus('loadSuccess');
                                }
                            } 
                            setPageNo(params.page);//初始化页号

                        } else {//无数据
                            setStatus('noData');
                        }
                    } else {
                        setStatus("loadFail")
                    }
                } else {
                    
                    let responen = await method(params);
                    console.log('res6',responen);

                    if (responen.status === 200 && responen.data) {//执行成功

                        let _resData = special ? responen.data.forStudy : responen.data

                        if (_resData.total > 0) {//有数据
                            setStatus('loadSuccess');
                            if (_resData.data) {
                                setData(_resData.data);
                                if (_resData.data.length !== itemPerPage) {
                                   setStatus('noData');
                                }
                            } else if (_resData.rows) {
                                setData(_resData.rows);
                                if (_resData.rows.length !== itemPerPage) {
                                    setStatus('noData');
                                 }
                            } else {
                                setData(_resData.data);
                                if (_resData.data.length !== itemPerPage) {
                                    setStatus('noData');
                                 }
                            }
                            setPageNo(params.page);//初始化页号
                        } else {//无数据
                            setStatus('noData');
                            setData([]);
                        }
                    } else {
                        setStatus("loadFail")
                    }
                }


            } catch (e) {
                setStatus("loadFail")
            }
        }
        
        loadData();
    }


    if(dispatch){
        return [status, pageCallback,refreshData];
    }else{
        return [status, data,pageCallback,refreshData];
    }
   
}

/** 
 * 自定义hooks useRequestAccordionData 用来查询accordion的数据
 * @method useRequestAccordionData
*/
export function useRequestAccordionData(method, type = null, dispatch = null,fparams={}) {

    const [status, setStatus] = useState("loading");
    const [datakeys,setDatakeys]=useState({});
    const [lock, setLock] = useState(false);
    const [data, setData] = useState([]);


    //更新指定id对应的data
    const updateData = (newdata) => {
        let update=fparams.update;
        if (update !== true) {
            let keys = recurse(newdata);
            setDatakeys({ ...datakeys, ...keys });
        }
       
    }

    /** 
     * 递归将recurse中的所有结点以键值对的形式添加到state中
     *  @param {array} pdata 数据
    */
    const recurse = (pdata) => {
        let keys = {};
        let func = (pdata) => {
            if (pdata.metadata) {

                //将结点下的所有结点添加到state
                keys = { ...keys, [pdata.metadata.id]: pdata };
                if (pdata.children) {
                    //将本身添加到state
                    for (let i = 0; i < pdata.children.length; i++) {
                        func(pdata.children[i]);
                    }
                }
            }
        }
        func(pdata);
        return keys;
    }

    const pageCallback = (depId) => {

        if (depId === undefined || lock) {
            return;
        }

        //查询状态datakeys不包含指定的depId，或指定depId下的孩子节点不存在在进行更新
        if( datakeys.hasOwnProperty(depId) &&  datakeys[depId].children){
            return;
        }

        setLock(true);
        setStatus('loading');

        let params = { ...fparams ,id: depId };


        
        if (dispatch) {
            return method(type, dispatch, params).then((res) => {
                setLock(false);
                if (res.status === 200 && res.data) {//执行成功
                    setStatus('success');
                    console.log("res.data", res.data);//dispatch中要对data进行处理不是直接替换data,要对对应id下添加进的数据
                    
                } else {
                    setStatus('error');
                }
                return res;
            }).catch(() => {
                setStatus("error")
            })
        } else {//dispatch 为空，需要设置data
            return method(params).then((res) => {
                setLock(false);
                if (res.status === 200 && res.data) {//执行成功
                    updateData(res.data);
                    setStatus('success');
                } else {
                    setStatus('error');
                }
                return res;
            }).catch(() => {
                setStatus("error")
            })
        }

    }

    let params={...fparams};

    useEffect(() => {
        const loadData = async () => {
            try {
                if (dispatch) {
                    let responen = await method(type, dispatch, params);
                    if (responen.status === 200 && responen.data) {//执行成功
                        if (responen.data.total > 0) {//有数据
                            setStatus('success');
                        } else {//无数据
                            setStatus('null');
                        }
                    } else {
                        setStatus("error")
                    }
                } else {
                    let responen = await method(params);
                     if (responen.status === 200 && responen.data) {//执行成功
                        setStatus('success');
                        setData(responen.data);
                        setDatakeys({});
                        // setDatakeys({
                        //     ...datakeys,
                        //     [responen.data.metadata.id]:responen.data
                        //    });
                        updateData(responen.data);

                    } else {
                        setStatus("error")
                    }
                }


            } catch (e) {
                setStatus("error")
            }
        }
        loadData();
    }, [method, dispatch, type,JSON.stringify(params)])
    

    const refreshData=(p={}) => {
         let rParames={...fparams,...p };
        const loadData = async () => {
            try {
                if (dispatch) {
                    let responen = await method(type, dispatch, rParames);
                    if (responen.status === 200 && responen.data) {//执行成功
                        if (responen.data.total > 0) {//有数据
                            setStatus('success');
                        } else {//无数据
                            setStatus('null');
                        }
                    } else {
                        setStatus("error")
                    }
                    return responen;
                } else {
                    let responen = await method(rParames);
                     if (responen.status === 200 && responen.data) {//执行成功
                        setStatus('success');
                        setData(responen.data);
                        updateData(responen.data);
                    } else {
                        setStatus("error")
                    }
                    return responen;
                }

            } catch (e) {
                setStatus("error")
            }
        }
        loadData();
    }

    if(dispatch){
        return [status, pageCallback,refreshData];
    }else{
        return [status, data, datakeys,pageCallback,refreshData];
    }
   
}


/** 
 * 自定义hooks 通用界面数据接口调用--状态变更 错误统一处理
 * @method useRequestData
*/
export function useRequestData(method,dispatch = null,fparams={}) {

    const [status, setStatus] = useState("loading");
    const [data, setData] = useState([]);

    //回调函数，例如界面刷新变更再次调用
    const pageCallback = () => {
        //dispatch函数不存在则不存在data数据需要进行查询    
        if (dispatch) {
            return method(dispatch).then((res) => {
            
                if (res.status === 200 && res.data) {//执行成功
                    setStatus('success');
                    console.log("res.data", res.data);//dispatch中要对data进行处理不是直接替换data,要对对应id下添加进的数据
                } else {
                    setStatus('error');
                }
                return res;
            }).catch(() => {
                setStatus("error")
            })
        } else {
            //dispatch 为空，需要设置data
            return method(fparams).then((res) => {

                if (res.status === 200 && res.data) {//执行成功
                    setStatus('success');
                    setData(res.data);
                } else {
                    setStatus('error');
                }
                return res;
            }).catch(() => {
                setStatus("error")
            })
        }

    }

    useEffect(() => {
        const loadData = async () => {
            try {
                if (dispatch) {
                    let responen = await method(dispatch, fparams);
                    if (responen.status === 200 && responen.data) {//执行成功
                        if (responen.data.total > 0) {//有数据
                            setStatus('success');
                        } else {//无数据
                            setStatus('null');
                        }
                    } else {
                        setStatus("error")
                    }
                } else {
                    let responen = await method(fparams);
                    if (responen.status === 200 && responen.data) {//执行成功
                        setStatus('success');
                        setData(responen.data);
                    } else {
                        setStatus("error")
                    }
                }
            } catch (e) {
                setStatus("error")
            }
        }
        loadData();
    }, [method, dispatch])

    if(dispatch){
        return [status,pageCallback];
    }else{
        return [status,data,pageCallback];
    }
   
}


/**
 * 定义一个提供回调函数的计时器hook
 *callback:回调函数，
 *delay:计时周期，单位秒,
 *targetid:表示父组件的id,用于销毁计时器
 */
export function useMyInterval(callback,delay,targetid=null){
    const savedCallback=useRef();
    const [tid,setTid]=useState(null);

    //初始化回调函数
    useEffect(()=>{
        savedCallback.current=callback;
    })

    //设置计时
    useEffect((()=>{
       
        function tick(){
            savedCallback.current();
        }

        if(delay !== null && targetid !== null ){
            let timer=null;
            timer=setInterval(tick,delay);
            if (tid && tid !== targetid) {
                setTid(targetid);
                clearInterval(timer);
                timer=setInterval(tick,delay);
            }

            return ()=>{//卸载组件时，销毁计时器
                clearInterval(timer);
            }
        }

    }),[delay,targetid]);

  

}