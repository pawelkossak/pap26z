import { NavLink } from 'react-router-dom'

export default function Sidebar() {
  return (
    <aside className="sidebar">
      <div className="sidebar-brand">Smart Meal Planner</div>
      <nav className="sidebar-nav">
        <NavLink to="/" end className={({ isActive }) => isActive ? 'nav-link active' : 'nav-link'}>
          Today
        </NavLink>
        <NavLink to="/calendar" className={({ isActive }) => isActive ? 'nav-link active' : 'nav-link'}>
          Calendar
        </NavLink>
        <NavLink to="/recipes" className={({ isActive }) => isActive ? 'nav-link active' : 'nav-link'}>
          Recipes
        </NavLink>
        <NavLink to="/shopping-list" className={({ isActive }) => isActive ? 'nav-link active' : 'nav-link'}>
          Shopping List
        </NavLink>
      </nav>
      <div className="sidebar-footer">
        <NavLink to="/profile" className={({ isActive }) => isActive ? 'nav-link active' : 'nav-link'}>
          Profile
        </NavLink>
        <NavLink to="/login" className="nav-link">
          Log out
        </NavLink>
      </div>
    </aside>
  )
}