import React, { Component } from 'react'
import PropTypes from 'prop-types';
import './Rate.less'
 
class Rate extends Component {
  render() {
    let { total, value, editable, onChange } = this.props;
    return (
      <div className="rate">
        <p className="photo">
          {new Array(total).fill().map((item, index) => (
            <span
              key={index}
              onClick={() => {
                if(editable === false) return;
                let num = index + 1;
                onChange(num);
              }}
            >
              { value > index ? (<i className="high" />) : (<i className="nohigh" />)}
            </span>
          ))}
        </p>
      </div>
    )
  }
}

Rate.propsTypes = {
  total: PropTypes.number,
  value: PropTypes.number,
  editable: PropTypes.bool,
  onChange: PropTypes.func,
}
Rate.defaultProps = {
  total: 5,
  value: 0,
  editable: false,
  onChange: ()=>{}
}
export default  Rate;