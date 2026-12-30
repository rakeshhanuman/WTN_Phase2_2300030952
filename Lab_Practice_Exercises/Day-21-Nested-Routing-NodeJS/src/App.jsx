import { BrowserRouter, Routes, Route, NavLink, Navigate, Outlet, Link, useParams, useNavigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './AuthContext.jsx';

const students = [{ id: 1, name: 'Asha', department: 'CSE' }, { id: 2, name: 'Ravi', department: 'ECE' }];

function Login() {
  const { login } = useAuth();
  const navigate = useNavigate();
  return (
    <form onSubmit={(e) => { e.preventDefault(); login(new FormData(e.target).get('name')); navigate('/student'); }}>
      <input name="name" placeholder="Your name" required />
      <button>Login (demo)</button>
    </form>
  );
}
function Protected({ children }) {
  const { user } = useAuth();
  return user ? children : <Navigate to="/login" replace />;
}
function Dashboard() {
  const { user, logout } = useAuth();
  return (
    <>
      <h2>Student Dashboard - {user}</h2>
      <button onClick={logout}>Logout</button>
      <ul>{students.map((s) => <li key={s.id}><Link to={`${s.id}`}>{s.name}</Link></li>)}</ul>
      <Outlet />
    </>
  );
}
function Details() {
  const { id } = useParams();
  const navigate = useNavigate();
  const s = students.find((x) => x.id === Number(id));
  if (!s) return <p>Student not found</p>;
  return (
    <div className="card">
      <p>{s.name} - {s.department}</p>
      <button onClick={() => navigate('/student')}>Back</button>
    </div>
  );
}
function Nav() {
  return (
    <nav>
      {[['/', 'Home'], ['/student', 'Student'], ['/courses', 'Courses'], ['/about', 'About']].map(([to, label]) => (
        <NavLink key={to} to={to} style={{ marginRight: 12 }}>{label}</NavLink>
      ))}
    </nav>
  );
}

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Nav />
        <Routes>
          <Route path="/" element={<h2>Home</h2>} />
          <Route path="/courses" element={<h2>Courses: Java, React</h2>} />
          <Route path="/about" element={<h2>About this app</h2>} />
          <Route path="/login" element={<Login />} />
          <Route path="/student" element={<Protected><Dashboard /></Protected>}>
            <Route path=":id" element={<Details />} />
          </Route>
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}
