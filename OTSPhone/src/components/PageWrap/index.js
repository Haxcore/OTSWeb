/*
 * @Date: 2022-10-08 16:48:21
 * @LastEditTime: 2024-05-17 09:58:53
 * @FilePath: \OTSPhone\src\components\PageWrap\index.js
 * @Description: 
 */
import PropTypes from 'prop-types';
import { PullToRefresh } from "antd-mobile-v5";
import { useState } from 'react';
import StatusBox from "./../StatusBox";
import "./index.less";
import { hideLoading, showLoading } from '../../util/Axios';

const PageWrap = (props) => {
    const [refreshing, setRefreshing] = useState(false);
    const [ env ] = useState(process.env.REACT_APP_ENV);
   
    let height = document.documentElement.clientHeight;
    // if(env === "dev"){
    //     height = height - 50
    // }
    return (<div
        id={props.id}
        className= {`${props.className} pageWrap-class`}
    >
        { props.headerRender() }
        {
            <div className="wrap-div">
                <div className="wrap-content">{

                    props.status !== "null" ? props.pullRefresh ? <PullToRefresh
                        damping={60}
                        distanceToRefresh={40}
                        refreshing={refreshing}
                        onRefresh={() => {
                            if (props.onRefresh) {
                                showLoading();        
                                
                                if(props.scrollToTopTarget){//上拉刷新回到顶部
                                    let page = document.querySelector(props.scrollToTopTarget);
                                    if (page) {
                                        page.scrollTop = 0;
                                    }
                                }                             

                                setRefreshing(true);
                                let result=props.onRefresh();
                                 
                                if(result){
                                    result.then(() => {
                                        setRefreshing(false);
                                        hideLoading();
                                    })
                                }else{
                                    setRefreshing(false);
                                    hideLoading();
                                }
                                
                            }
                        }}
                        style={{
                            "height": height,
                            overflow: "auto"
                        }}
                    >
                        {props.children}

                    </PullToRefresh> : <div className="test" style={{height:'100%',overflow:"auto"}}>{props.children} </div> : ""
                }
                </div>

                { props.status !== "success" ? <div className="state-loading wrap-state">
                    <StatusBox status={props.status} />
                </div>:  ""}
  

            </div>
        
    }
        
    </div> );
}

PageWrap.propTypes = {
    id: PropTypes.string,
    className: PropTypes.string,
    headerRender:PropTypes.func,
    onRefresh: PropTypes.func,
    status: PropTypes.string,
    pullRefresh: PropTypes.bool
}
PageWrap.defaultProps = {
    id: "",
    className: "",
    headerRender: ()=>{},
    status: "success",
    pullRefresh: true,
    scrollToTopTarget: "",//刷新回到顶部的标签
}
 
export default PageWrap;
