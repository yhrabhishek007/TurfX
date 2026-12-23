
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

  const login = async (email, password) => {
    const data = await loginCustomer(email, password)

    sessionStorage.setItem('turfxUser', JSON.stringify(data))

    api.defaults.headers.common.Authorization =
  `${data.tokenType || 'Bearer'} ${data.token}`

    setUser(data)

    return data
  }

  const logout = () => {
    sessionStorage.removeItem('turfxUser')
    delete api.defaults.headers.common.Authorization
    setUser(null)
  }

  return (
    <AuthContext.Provider value={{ user, login, logout }}>
      {children}
    </AuthContext.Provider>
  )
}

export default AuthProvider
