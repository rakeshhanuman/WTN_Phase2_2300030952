import { useEffect, useState } from 'react';

export default function HookTimer() {
  const [seconds, setSeconds] = useState(0);

  useEffect(() => {
    console.log('hook: mounted');
    const timer = setInterval(() => setSeconds((s) => s + 1), 1000);
    return () => { console.log('hook: unmounting'); clearInterval(timer); };
  }, []);

  useEffect(() => { console.log(`hook: seconds is ${seconds}`); }, [seconds]);

  return <p>Hook timer: {seconds}s</p>;
}
