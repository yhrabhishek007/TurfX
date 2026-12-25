
import { useState, useEffect } from 'react'
import { AuthContext } from './AuthContext'
import { loginCustomer } from '../services/authService'
import api from '../services/api'

function AuthProvider({ children }) {

  const [user, setUser] = useState(() => {
    const savedUser = sessionStorage.getItem('turfxUser')
    return savedUser ? JSON.parse(savedUser) : null
  })

  useEffect(() => {
    if (user?.token) {
      api.defaults.headers.common.Authorization =
        `${user.tokenType || 'Bearer'} ${user.token}`
    } else {
      delete api.defaults.headers.common.Authorization
    }
  }, [user])

  // Save authenticated user after successful login
  const completeLogin = (data) => {

    sessionStorage.setItem('turfxUser', JSON.stringify(data))

    setUser(data)

    return data
  }

  // Initial login: email and password
  const login = async (email, password) => {

    const data = await loginCustomer(email, password)

    // ADMIN receives JWT immediately.
    // CUSTOMER receives no JWT until OTP verification.
    if (data.token) {
      completeLogin(data)
    }

    return data
  }

  // Logout
  const logout = () => {
    sessionStorage.removeItem('turfxUser')
    delete api.defaults.headers.common.Authorization
    setUser(null)
  }

  return (
    <AuthContext.Provider
      value={{ user, login, completeLogin, logout }}
    >
      {children}
    </AuthContext.Provider>
  )
}

export default AuthProvider
