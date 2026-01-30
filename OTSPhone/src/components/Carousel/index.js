import React, { Component } from "react";
import { Carousel, WingBlank } from "antd-mobile";
import { imgList } from "../../page/Center/config.js";
import "./carousel.less";
import imgurl from "../../images/centers1.jpg";
const defalutImgSet=`url(${imgurl})`;

class CarouselCom extends Component {
  state = {
    data: ['1', '2', '3'],
  }
  componentDidMount() {
    setTimeout(() => {
      this.setState({
        data: ['AiyWuByWklrrUDlFignR', 'TekJlZRVCjLFexlOCuWn', 'IJOtIlfsYdTyaDTRVrLI'],
      });
    }, 100);
  }
  render() {
    return (
      <WingBlank>
        <Carousel
          autoplay={false}
          infinite
          beforeChange={(from, to) => console.log(`slide from ${from} to ${to}`)}
          afterChange={index => console.log('slide to', index)}
        >
          {imgList.map((val, i) => (
            <div  className="myLearnCarouselImg" key={`course_${i}`}>
              <div className="bgImage"    style={{backgroundImage: `url(${val.name}),`+defalutImgSet}}>
              </div>
            </div>
          ))}
        </Carousel>
      </WingBlank>
    );
  }
}
export default CarouselCom;