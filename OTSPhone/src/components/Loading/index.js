import ReactDOM from 'react-dom';
import "./index.css"

const Loading = ({ props }) => {

  return <div className="loading-container">
    <div className="loading-container-content" ></div>
  </div>
}

// js 中万物皆对象，function 自然也可以作为对象存储 数据
Loading.show = function (props) {
  this.div = document.createElement('div');
  document.body.appendChild(this.div);

  ReactDOM.render(<Loading {...props} />, this.div);
}
Loading.remove = function () {
  this.div && ReactDOM.unmountComponentAtNode(this.div); //从div中移除已挂载的Loading组件
  this.div && this.div.parentNode.removeChild(this.div); //移除挂载的容器
}

export default Loading;