import { useState } from 'react';
import Header from './components/Header.jsx';
import Footer from './components/Footer.jsx';
import StudentList from './components/StudentList.jsx';
import StudentDetails from './components/StudentDetails.jsx';
import { students } from './data.js';

export default function App() {
  const [selected, setSelected] = useState(null);
  return (
    <>
      <Header />
      <StudentDetails student={selected} />
      <StudentList students={students} onSelect={setSelected} />
      <Footer />
    </>
  );
}
