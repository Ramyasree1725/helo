import React from 'react';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import LoginPage from './pages/LoginPage';
import MineOpsWorkspace from './pages/MineOpsWorkspace';

function Protected({ children }) {
  const { user } = useAuth();
  return user ? children : <Navigate to="/login" replace />;
}

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/erp" element={<Protected><MineOpsWorkspace /></Protected>} />
          <Route path="*" element={<Navigate to="/erp" replace />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}
