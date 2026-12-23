
import { BrowserRouter, Routes, Route } from 'react-router-dom'

import AuthProvider from './context/AuthContext.jsx'

import Home from './pages/Home'
import Login from './pages/Login'
import Register from './pages/Register'

import AdminDashboard from './pages/AdminDashboard'
import CustomerDashboard from './pages/CustomerDashboard'
import Turfs from './pages/Turfs'
import Booking from './pages/Booking'
import MyBookings from './pages/MyBookings'
import MyProfile from './pages/MyProfile'
import AdminTurfs from './pages/AdminTurfs'
import AdminBookings from './pages/AdminBookings'
import AdminCustomers from './pages/AdminCustomers'

import ProtectedRoute from './components/ProtectedRoute'

function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>

          {/* Public Pages */}
          <Route path="/" element={<Home />} />
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />

          {/* Admin Dashboard */}
          <Route
            path="/admin/dashboard"
            element={
              <ProtectedRoute allowedRole="ADMIN">
                <AdminDashboard />
              </ProtectedRoute>
            }
          />

          {/* Admin Turf Management */}
          <Route
            path="/admin/turfs"
            element={
              <ProtectedRoute allowedRole="ADMIN">
                <AdminTurfs />
              </ProtectedRoute>
            }
          />

          {/* Admin Booking Management */}
          <Route
            path="/admin/bookings"
            element={
              <ProtectedRoute allowedRole="ADMIN">
                <AdminBookings />
              </ProtectedRoute>
            }
          />

          {/* Admin Customer Management */}
          <Route
            path="/admin/customers"
            element={
              <ProtectedRoute allowedRole="ADMIN">
                <AdminCustomers />
              </ProtectedRoute>
            }
          />

          {/* Customer Dashboard */}
          <Route
            path="/customer/dashboard"
            element={
              <ProtectedRoute allowedRole="CUSTOMER">
                <CustomerDashboard />
              </ProtectedRoute>
            }
          />

          {/* Customer Turf Listing */}
          <Route
            path="/turfs"
            element={
              <ProtectedRoute allowedRole="CUSTOMER">
                <Turfs />
              </ProtectedRoute>
            }
          />

          {/* Booking */}
          <Route
            path="/booking/:turfId"
            element={
              <ProtectedRoute allowedRole="CUSTOMER">
                <Booking />
              </ProtectedRoute>
            }
          />

          {/* My Bookings */}
          <Route
            path="/my-bookings"
            element={
              <ProtectedRoute allowedRole="CUSTOMER">
                <MyBookings />
              </ProtectedRoute>
            }
          />

          {/* My Profile */}
          <Route
            path="/my-profile"
            element={
              <ProtectedRoute allowedRole="CUSTOMER">
                <MyProfile />
              </ProtectedRoute>
            }
          />

        </Routes>
      </BrowserRouter>
    </AuthProvider>
  )
}

export default App
