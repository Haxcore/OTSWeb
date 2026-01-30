/*
 * @Date: 2023-01-05 10:42:21
 * @LastEditTime: 2024-06-12 13:47:09
 * @FilePath: \OTSPhone\src\page\Center\centerTab.js
 * @Description: 
 */
import { Tabs } from 'antd-mobile-v5';
import { useEffect } from 'react';
import { useState } from 'react';
import SelectQuestionBaseType from '../../components/AccordionDialog/SelectQuestionBaseType/index.js';
import { tabs, newList } from "./config.js";
import ListDetail from "./ItemDetail.js";
import { FormattedMessage } from 'react-intl';

export default function CenterListTab(props) {


  const clickQuestionBase = (p = {}) => {
    props.history.push({
      pathname: `/questionsBaseDetail/${p.id}`,
      params: {
        title: p.id || p.name,
        backUrl: `/center`
      }
    })
  }

  const[height,setHeight]=useState(document.documentElement.clientHeight);
  const[tabKey,setTabKey]=useState('classNums');

    useEffect(()=>{
      
        const hgh = document.documentElement.clientHeight
        - document.querySelector(".centerHeader").offsetHeight
        - document.querySelector(".am-tabs-tab-bar-wrap").offsetHeight
        -document.querySelector(".am-tab-bar").offsetHeight-30;
        setHeight(hgh);
    },[])

    const changeTab =(e) => {
      setTabKey(e)
    }

    return (
      <div className="tabsWrap">
         <Tabs activeKey={tabKey} onChange={changeTab}>
           {
             tabs.map((item,index) => {
               return <Tabs.Tab title={item.title} 
               key={newList[index].key}
              //  key={index}
               >
              {
                newList.map((val) => {
                  if(val.key === tabKey) {
                    return tabKey.key !==  "questionsNums" ?
                    // return val.type !==  "questionsbase" ?
                    <div  key={`item_${val.key}`}  style={{ display: 'block', alignItems: 'center', justifyContent: 'left', height: '100%', backgroundColor: '#fff'}}>
                        <ListDetail config={val} history={props.history}/>
                    </div>
                    :<div style={{ height: "100%", overflow: "hidden" }}>
                        <SelectQuestionBaseType {...props} height={height} clickDetail={clickQuestionBase} title={<FormattedMessage id="menu.questions" />} showBar={false} pullRefresh={false} onLeftClick={() => { props.history.push("/center") }} />
                      </div>
                  }
                

                })
              }
             </Tabs.Tab>
             })
           }
         </Tabs>
      </div>
    )


  // return <div className="tabsWrap">
  //   <Tabs tabs={tabs} initialPage={0} animated={false} useOnPan={false} swipeable={false}>
  //     {
  //       newList.map((val) => {
  //        return val.type !==  "questionsbase" ?
  //        <div  key={`item_${val.key}`}  style={{ display: 'block', alignItems: 'center', justifyContent: 'left', height: '100%', backgroundColor: '#fff'}}>
  //           <ListDetail config={val} history={props.history}/>
  //       </div>
  //       :<div style={{ height: "100%", overflow: "hidden" }}>
  //            <SelectQuestionBaseType {...props} height={height} clickDetail={clickQuestionBase} title={<FormattedMessage id="menu.questions" />} showBar={false} pullRefresh={false} onLeftClick={() => { props.history.push("/center") }} />
  //          </div>

  //       })
  //     }
  //   </Tabs>
  // </div>
}