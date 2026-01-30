import { Card, WingBlank, WhiteSpace } from 'antd-mobile';

const CardBox =  ({title, url,extra,body,footContent,footExtra}) => {

  return (<WingBlank size="lg">
  <WhiteSpace size="lg" />
  <Card>
    <Card.Header
      title={title}
      thumb={url}  //图标
      extra={<span>{extra}</span>}
    />
    <Card.Body>
      {body}
    </Card.Body>
    <Card.Footer content={footContent} extra={<div>{footExtra}</div>} />
  </Card>
  <WhiteSpace size="lg" />
</WingBlank>);
}

export default CardBox;