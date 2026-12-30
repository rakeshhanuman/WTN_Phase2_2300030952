import withLogger from './withLogger.jsx';
import MouseTracker from './MouseTracker.jsx';

function StudentList() { return <ul><li>Asha</li><li>Ravi</li></ul>; }
function CourseList() { return <ul><li>Java</li><li>React</li></ul>; }

const LoggedStudents = withLogger(StudentList);
const LoggedCourses = withLogger(CourseList);

export default function App() {
  return (
    <>
      <h2>Students</h2><LoggedStudents />
      <h2>Courses</h2><LoggedCourses />
      <h2>Render props</h2>
      <MouseTracker render={({ x, y }) => <p>Mouse at {x}, {y}</p>} />
    </>
  );
}
