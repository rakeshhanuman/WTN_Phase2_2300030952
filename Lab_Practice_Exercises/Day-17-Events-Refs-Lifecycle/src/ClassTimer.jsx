import { Component } from 'react';

export default class ClassTimer extends Component {
  state = { seconds: 0 };

  componentDidMount() {
    console.log('class: mounted');
    this.timer = setInterval(() => this.setState((s) => ({ seconds: s.seconds + 1 })), 1000);
  }
  componentDidUpdate(prevProps, prevState) {
    console.log(`class: updated ${prevState.seconds} -> ${this.state.seconds}`);
  }
  componentWillUnmount() {
    console.log('class: unmounting');
    clearInterval(this.timer);
  }
  render() { return <p>Class timer: {this.state.seconds}s</p>; }
}
