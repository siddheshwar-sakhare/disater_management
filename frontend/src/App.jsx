import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import UserLogin from './pages/UserLogin';
import AdminLogin from './pages/AdminLogin';
import UserDash from './pages/UserDash';
import AdminHome from './pages/AdminHome';
import VolunteerDash from './pages/VolunteerDash';

function App() {
  return (
    <Router>
      <Routes>
        <Route path="/" element={<UserLogin />} />
        <Route path="/admin-login" element={<AdminLogin />} />
        <Route path="/user-dash" element={<UserDash />} />
        <Route path="/admin-home" element={<AdminHome />} />
        <Route path="/volunteer-dash" element={<VolunteerDash />} />
      </Routes>
    </Router>
  );
}

export default App;
