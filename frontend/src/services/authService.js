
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

// Verify email OTP
export const verifyEmailOtp = async (otpData) => {
  const response = await api.post(
    '/customer/verifyEmailOtp',
    otpData
  )

  return response.data
}

// Resend email OTP
export const resendEmailOtp = async (emailData) => {
  const response = await api.post(
    '/customer/resendEmailOtp',
    emailData
  )

  return response.data
}


// Verify login OTP
export const verifyLoginOtp = async (otpData) => {
  const response = await api.post(
    '/customer/verifyLoginOtp',
    otpData
  )

  return response.data
}

// Resend login OTP
export const resendLoginOtp = async (otpData) => {
  const response = await api.post(
    '/customer/resendLoginOtp',
    otpData
  )

  return response.data
}

