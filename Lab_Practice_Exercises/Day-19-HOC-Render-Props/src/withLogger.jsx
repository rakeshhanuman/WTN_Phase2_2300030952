import { useEffect } from 'react';

export default function withLogger(Wrapped) {
  return function WithLogger(props) {
    useEffect(() => {
      console.log(`${Wrapped.name} mounted`, props);
    }, []);
    return <Wrapped {...props} />;
  };
}
