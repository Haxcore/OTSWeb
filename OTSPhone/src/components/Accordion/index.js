import { Accordion, List } from 'antd-mobile';


const AccordionTemplate =  ({title, url,extra,body,footContent,footExtra}) => {
    const onChange = (key) => {
      console.log(key);
    }
    return (
      <div style={{ marginTop: 10, marginBottom: 10 }}>
        <Accordion defaultActiveKey="0" className="my-accordion" onChange={onChange}>
          <Accordion.Panel header="流程中心">
            {body[0]}
          </Accordion.Panel>
          <Accordion.Panel header="OTS应用" className="pad">
            {body[1]}
          </Accordion.Panel>
        </Accordion>
      </div>
    );
  }
export default AccordionTemplate;