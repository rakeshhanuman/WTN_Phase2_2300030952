import { useState } from 'react';
import EventsAndRefs from './EventsAndRefs.jsx';
import ClassTimer from './ClassTimer.jsx';
import HookTimer from './HookTimer.jsx';

export default function App() {
  const [show, setShow] = useState(true);
  return (
    <>
      <EventsAndRefs />
      <button onClick={() => setShow(!show)}>{show ? 'Unmount' : 'Mount'} timers</button>
      {show && (<><ClassTimer /><HookTimer /></>)}
    </>
  );
}
