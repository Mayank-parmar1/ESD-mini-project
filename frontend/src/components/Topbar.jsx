import React from 'react';
import { useAuth } from '../context/AuthContext.jsx';
export default function Topbar() {
  const { user, isAdmin, signOut, demoMode } = useAuth();
  return <header className="topbar">
    <a className="brand" href="/offers"><span className="brand-mark">A</span><span><strong>Academic ERP</strong><small>PLACEMENT PORTAL</small></span></a>
    <div className="user-area">
      {user?.picture && <img className="avatar" src={user.picture} alt="Profile" />}
      <div className="user-copy"><strong>{user?.name || user?.email}</strong><small>{user?.email}</small></div>
      {demoMode && <span className="mode-pill">PREVIEW</span>}
      <span className={`role-pill ${isAdmin ? 'admin' : ''}`}>{isAdmin ? 'OUTREACH EMPLOYEE' : 'NORMAL USER'}</span>
      <button className="button button-quiet" onClick={signOut}>Sign out</button>
    </div>
  </header>;
}
