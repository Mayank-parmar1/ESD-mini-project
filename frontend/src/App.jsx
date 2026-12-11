import React from 'react';
import { Navigate, Route, Routes } from 'react-router-dom';
import ProtectedRoute from './components/ProtectedRoute.jsx';
import LoginPage from './pages/LoginPage.jsx';
import OffersPage from './pages/OffersPage.jsx';
import OfferFormPage from './pages/OfferFormPage.jsx';
export default function App() {
  return <Routes>
    <Route path="/login" element={<LoginPage/>}/>
    <Route path="/" element={<Navigate to="/offers" replace/>}/>
    <Route path="/offers" element={<ProtectedRoute><OffersPage/></ProtectedRoute>}/>
    <Route path="/offers/new" element={<ProtectedRoute adminOnly><OfferFormPage/></ProtectedRoute>}/>
    <Route path="/offers/:id/edit" element={<ProtectedRoute adminOnly><OfferFormPage/></ProtectedRoute>}/>
    <Route path="*" element={<Navigate to="/offers" replace/>}/>
  </Routes>;
}
