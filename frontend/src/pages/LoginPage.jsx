import React from 'react';
import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';

export default function LoginPage() {
  const location = useLocation();
  const { authError, user, loading, demoMode, previewSignIn } = useAuth();
  const query = new URLSearchParams(location.search);
  const loginError = query.get('error');
  const loginErrorMessage = loginError === 'unauthorized_employee'
    ? 'This Google account is not registered as an employee. Contact the Outreach department to have it added.'
    : loginError === 'unverified_email'
      ? 'Google did not confirm this e-mail address. Use a Google account with a verified e-mail.'
      : loginError
        ? 'Google sign-in could not be completed. Please try again or contact the portal administrator.'
        : '';
  if (!loading && user) return <Navigate to="/offers" replace />;
  return <main className="login-shell">
    <section className="login-card">
      <div className="login-symbol">A</div>
      <p className="eyebrow">ACADEMIC ERP</p>
      <h1>Placement Portal</h1>
      <p className="muted login-description">A single place to publish and view placement opportunities for the academic community.</p>
      {loginErrorMessage && <div className="alert error">{loginErrorMessage}</div>}
      {authError && <div className="alert error">{authError}</div>}
      {demoMode ? <>
        <div className="alert warning preview-notice"><strong>Preview mode</strong><br/>Sample data is stored in this browser only. Google sign-in and database services are not connected.</div>
        <button className="google-button preview-button preview-outreach" onClick={() => previewSignIn('ADMIN')}>Enter preview as Outreach Employee</button>
        <button className="google-button preview-button preview-user" onClick={() => previewSignIn('USER')}>Enter preview as Normal User</button>
      </> : <>
        <a className="google-button" href="/oauth2/authorization/google"><span className="google-g">G</span> Continue with Google</a>
        <p className="login-footnote">Outreach employees can publish offers. Other registered employees have read-only access.</p>
      </>}
    </section>
    <div className="login-footer">Academic ERP · Placement Add Offer</div>
  </main>;
}
