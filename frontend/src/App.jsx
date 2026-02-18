import { NavLink, BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import Home from './pages/Home';
import Profiles from './pages/Profiles';
import Jobs from './pages/Jobs';
import Analysis from './pages/Analysis';
import CreateProfile from './pages/CreateProfile';
import EditProfile from './pages/EditProfile';
import CreateJob from './pages/CreateJob';
import EditJob from './pages/EditJob';

// SVG Icons inline — sem dependência extra
const IconHome = () => (
  <svg className="nav-icon" viewBox="0 0 20 20" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
    <path d="M3 9.5L10 3l7 6.5V17a1 1 0 01-1 1H4a1 1 0 01-1-1V9.5z"/>
    <path d="M7 18V11h6v7"/>
  </svg>
);

const IconPerson = () => (
  <svg className="nav-icon" viewBox="0 0 20 20" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
    <circle cx="10" cy="6" r="3.5"/>
    <path d="M2.5 18.5c0-4.14 3.36-7.5 7.5-7.5s7.5 3.36 7.5 7.5"/>
  </svg>
);

const IconBriefcase = () => (
  <svg className="nav-icon" viewBox="0 0 20 20" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
    <rect x="2" y="7" width="16" height="11" rx="1.5"/>
    <path d="M6.5 7V5.5A1.5 1.5 0 018 4h4a1.5 1.5 0 011.5 1.5V7"/>
    <line x1="2" y1="12" x2="18" y2="12"/>
  </svg>
);

const IconTarget = () => (
  <svg className="nav-icon" viewBox="0 0 20 20" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
    <circle cx="10" cy="10" r="8"/>
    <circle cx="10" cy="10" r="4.5"/>
    <circle cx="10" cy="10" r="1.5" fill="currentColor" stroke="none"/>
  </svg>
);

function Sidebar() {
  return (
    <aside className="sidebar">
      <div className="sidebar-brand">
        <NavLink to="/" className="brand-logo" style={{ textDecoration: 'none' }}>
          <div className="brand-icon">🎯</div>
          <div className="brand-text">
            <span className="brand-name">JobMatch AI</span>
            <span className="brand-tagline">Career Intelligence</span>
          </div>
        </NavLink>
      </div>

      <nav className="sidebar-nav">
        <div className="nav-section-label">Menu</div>

        <NavLink
          to="/"
          end
          className={({ isActive }) => `nav-link${isActive ? ' active' : ''}`}
        >
          <IconHome />
          Início
        </NavLink>

        <NavLink
          to="/profiles"
          className={({ isActive }) => `nav-link${isActive ? ' active' : ''}`}
        >
          <IconPerson />
          Perfis
        </NavLink>

        <NavLink
          to="/jobs"
          className={({ isActive }) => `nav-link${isActive ? ' active' : ''}`}
        >
          <IconBriefcase />
          Vagas
        </NavLink>

        <NavLink
          to="/analysis"
          className={({ isActive }) => `nav-link${isActive ? ' active' : ''}`}
        >
          <IconTarget />
          Análise
        </NavLink>
      </nav>

      <div className="sidebar-footer">
        <div className="sidebar-version">v1.0.0 — JobMatch AI</div>
      </div>
    </aside>
  );
}

function App() {
  return (
    <Router>
      <div className="app-shell">
        <Sidebar />
        <main className="main-content">
          <Routes>
            <Route path="/"                element={<Home />} />
            <Route path="/profiles"           element={<Profiles />} />
            <Route path="/profiles/create"    element={<CreateProfile />} />
            <Route path="/profiles/:id/edit"  element={<EditProfile />} />
            <Route path="/jobs"               element={<Jobs />} />
            <Route path="/jobs/create"        element={<CreateJob />} />
            <Route path="/jobs/:id/edit"      element={<EditJob />} />
            <Route path="/analysis"        element={<Analysis />} />
          </Routes>
        </main>
      </div>
    </Router>
  );
}

export default App;