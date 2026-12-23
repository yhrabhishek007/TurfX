
import { useContext } from 'react'
import { Navigate } from 'react-router-dom'
import { AuthContext } from '../context/AuthContext'

function ProtectedRoute({ children, allowedRole }) {

  const { user } = useContext(AuthContext)

  // User is not logged in
  if (!user?.token) {
    return <Navigate to="/login" replace />
  }

  // User does not have the required role
  if (allowedRole && user.role !== allowedRole) {
    return <Navigate to="/" replace />
  }

  return children
}

export default ProtectedRoute
