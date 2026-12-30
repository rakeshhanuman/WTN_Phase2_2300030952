import { useState } from 'react';
import ControlledForm from './ControlledForm.jsx';
import UncontrolledForm from './UncontrolledForm.jsx';

export default function App() {
  const [student, setStudent] = useState(null);
  return (
    <>
      <ControlledForm onRegister={setStudent} />
      {student && (
        <div className="card">
          <h3>Submitted details</h3>
          {Object.entries(student).map(([k, v]) => <p key={k}>{k}: {v}</p>)}
        </div>
      )}
      <UncontrolledForm />
    </>
  );
}
