import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { ThemeProvider, createTheme } from '@mui/material/styles';
import CssBaseline from '@mui/material/CssBaseline';
import { AuthProvider } from './contexts/AuthContext';
import ProtectedRoute from './components/ProtectedRoute';

// Components
import Login from './components/Login';
import Dashboard from './components/Dashboard';
import InventoryManagement from './components/InventoryManagement';
import RecoveryManagement from './components/RecoveryManagement';
import Layout from './components/Layout';

const theme = createTheme({
  palette: {
    primary: {
      main: '#1976d2',
    },
    secondary: {
      main: '#dc004e',
    },
  },
});

function App() {
  return (
      <ThemeProvider theme={theme}>
        <CssBaseline />
        <Router>
          <AuthProvider>
            <Routes>
              <Route path="/login" element={<Login />} />
              <Route path="/" element={
                <ProtectedRoute>
                  <Layout>
                    <Dashboard />
                  </Layout>
                </ProtectedRoute>
              } />
              <Route path="/dashboard" element={
                <ProtectedRoute>
                  <Layout>
                    <Dashboard />
                  </Layout>
                </ProtectedRoute>
              } />
              <Route path="/inventory" element={
                <ProtectedRoute requiredRoles={['ROLE_ADMIN', 'ROLE_USER']}>
                  <Layout>
                    <InventoryManagement />
                  </Layout>
                </ProtectedRoute>
              } />
              <Route path="/recovery" element={
                <ProtectedRoute requiredRoles={['ROLE_ADMIN']}>
                  <Layout>
                    <RecoveryManagement />
                  </Layout>
                </ProtectedRoute>
              } />
              <Route path="/recovery/pending" element={
                <ProtectedRoute requiredRoles={['ROLE_ADMIN']}>
                  <Layout>
                    <RecoveryManagement />
                  </Layout>
                </ProtectedRoute>
              } />
              <Route path="*" element={<Navigate to="/dashboard" />} />
            </Routes>
          </AuthProvider>
        </Router>
      </ThemeProvider>
  );
}

export default App;