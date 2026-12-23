
import api from './api'

export const loginCustomer = async (email, password) => {
  const response = await api.post('/customer/login', {
    email: email,
    password: password
  })

  return response.data
}

export const registerCustomer = async (customerData) => {
  const response = await api.post(
    '/customer/registerCustomer',
    customerData
  )

  return response.data
}
