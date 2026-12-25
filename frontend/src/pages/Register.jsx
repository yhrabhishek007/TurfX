
import { useState, useEffect } from 'react'
import { Link } from 'react-router-dom'
import {
  registerCustomer,
  verifyEmailOtp,
  resendEmailOtp
} from '../services/authService'
import './Login.css'
import './Register.css'

function Register() {

  const [formData, setFormData] = useState({
    customerName: '',
    email: '',
    phone: '',
    passwordHash: ''
  })

  const [confirmPassword, setConfirmPassword] = useState('')
  const [showPassword, setShowPassword] = useState(false)
  const [showConfirmPassword, setShowConfirmPassword] = useState(false)

  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  const [registered, setRegistered] = useState(false)

  const [otp, setOtp] = useState('')
  const [otpLoading, setOtpLoading] = useState(false)
  const [resendLoading, setResendLoading] = useState(false)
  const [otpVerified, setOtpVerified] = useState(false)
  const [resendCooldown, setResendCooldown] = useState(0)

  // OTP resend countdown
  useEffect(() => {
    if (resendCooldown <= 0) return

    const timer = setTimeout(() => {
      setResendCooldown((previous) => Math.max(previous - 1, 0))
    }, 1000)

    return () => clearTimeout(timer)
  }, [resendCooldown])

  const handleChange = (e) => {
    const { name, value } = e.target

    setFormData((previous) => ({
      ...previous,
      [name]: value
    }))

    setError('')
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError('')

    if (formData.passwordHash !== confirmPassword) {
      setError('Passwords do not match.')
      return
    }

    if (!/^[6-9][0-9]{9}$/.test(formData.phone)) {
      setError('Please enter a valid 10-digit mobile number.')
      return
    }

    try {
      setLoading(true)

      await registerCustomer({
        ...formData,
        customerName: formData.customerName.trim(),
        email: formData.email.trim()
      })

setRegistered(true)
setResendCooldown(60)

    } catch (err) {
      setError(
        err.response?.data?.message ||
        err.response?.data?.error ||
        'Registration failed. Please try again.'
      )
    } finally {
      setLoading(false)
    }
  }

  const handleVerifyOtp = async (e) => {
  e.preventDefault()
  setError('')

  if (!/^[0-9]{6}$/.test(otp)) {
    setError('Please enter a valid 6-digit OTP.')
    return
  }

  try {
    setOtpLoading(true)

    await verifyEmailOtp({
      email: formData.email.trim(),
      otp: otp
    })

    setOtpVerified(true)

  } catch (err) {
    setError(
      err.response?.data?.message ||
      err.response?.data?.error ||
      'OTP verification failed. Please try again.'
    )
  } finally {
    setOtpLoading(false)
  }
}


const handleResendOtp = async () => {
  setError('')

  try {
    setResendLoading(true)

    await resendEmailOtp({
      email: formData.email.trim()
    })

    setOtp('')
    setResendCooldown(60)



  } catch (err) {
    setError(
      err.response?.data?.message ||
      err.response?.data?.error ||
      'Unable to resend OTP. Please try again.'
    )
  } finally {
    setResendLoading(false)
  }
}

  return (
    <div className="tx-auth-page">

      <div className="tx-auth-shell tx-register-shell">

        {/* LEFT BRANDING SECTION */}
        <section className="tx-auth-visual">

          <Link to="/" className="tx-auth-brand">
            TURF<span>X</span>
          </Link>

          <div className="tx-auth-visual-content">

            <span className="tx-auth-tag">
              <span className="tx-live-dot"></span>
              YOUR GAME. YOUR GROUND.
            </span>

            <h1>
              DON'T JUST
              <br />
              WATCH THE
              <br />
              <span>GAME. PLAY.</span>
            </h1>

            <p>
              Join TurfX and discover a better way to
              find, book and enjoy your favourite sports venues.
            </p>

            <div className="tx-auth-feature">
              <span>01</span>
              <div>
                <strong>ONE ACCOUNT</strong>
                <small>Everything you need in one place.</small>
              </div>
            </div>

            <div className="tx-auth-feature">
              <span>02</span>
              <div>
                <strong>EFFORTLESS BOOKINGS</strong>
                <small>Find and reserve your playing time.</small>
              </div>
            </div>

            <div className="tx-auth-feature">
              <span>03</span>
              <div>
                <strong>MORE TIME TO PLAY</strong>
                <small>Less planning. More action.</small>
              </div>
            </div>

          </div>

          <div className="tx-auth-visual-footer">
            BUILT FOR THE LOVE OF THE GAME.
          </div>

          <div className="tx-auth-decoration"></div>

        </section>

        {/* RIGHT REGISTRATION SECTION */}
        <section className="tx-auth-form-section">

          <div className="tx-auth-mobile-brand">
            <Link to="/" className="tx-auth-brand">
              TURF<span>X</span>
            </Link>
          </div>

          <div className="tx-auth-form-wrapper tx-register-wrapper">


{otpVerified ? (

  <div className="tx-register-success">

    <div className="tx-register-success-icon">
      ✓
    </div>

    <span className="tx-auth-eyebrow">
      EMAIL VERIFIED
    </span>

    <h2>
      WELCOME TO
      <br />
      <span>TURFX.</span>
    </h2>

    <p>
      Your email has been successfully verified.
      Your TurfX account is ready. You're one step
      closer to your next game!
    </p>

    <Link to="/login" className="tx-auth-submit tx-register-login-link">
      <span>CONTINUE TO LOGIN</span>
      <span className="tx-auth-arrow">↗</span>
    </Link>

  </div>

) : registered ? (

  <div className="tx-register-success">

    <div className="tx-register-success-icon">
      @
    </div>

    <span className="tx-auth-eyebrow">
      ONE LAST STEP
    </span>

    <h2>
      VERIFY YOUR
      <br />
      <span>EMAIL.</span>
    </h2>

    <p>
      We've sent a 6-digit verification code to:
      <br />
      <strong>{formData.email}</strong>
    </p>

    {error && (
      <div className="tx-auth-error" role="alert">
        <span>!</span>
        {error}
      </div>
    )}

    <form onSubmit={handleVerifyOtp} className="tx-auth-form">

      <div className="tx-auth-field">
        <label htmlFor="register-otp">
          ENTER 6-DIGIT OTP
        </label>

        <div className="tx-auth-input-wrap">
          <span className="tx-auth-input-icon">#</span>

          <input
            id="register-otp"
            type="text"
            inputMode="numeric"
            autoComplete="one-time-code"
            placeholder="Enter your OTP"
            value={otp}
            onChange={(e) => {
              setOtp(e.target.value.replace(/\D/g, '').slice(0, 6))
              setError('')
            }}
            maxLength={6}
            required
          />
        </div>
      </div>

      <button
        type="submit"
        className="tx-auth-submit"
        disabled={otpLoading}
      >
        <span>
          {otpLoading ? 'VERIFYING...' : 'VERIFY MY EMAIL'}
        </span>
        <span className="tx-auth-arrow">↗</span>
      </button>

    </form>

    <div className="tx-auth-register">
      <span>HAVEN'T RECEIVED THE CODE?</span>

      <button
        type="button"
        onClick={handleResendOtp}
        disabled={resendLoading || resendCooldown > 0}
      >
        {resendLoading
          ? 'SENDING...'
          : resendCooldown > 0
            ? `RESEND OTP IN ${resendCooldown}s`
            : 'RESEND OTP'}
      </button>
    </div>

    <div className="tx-auth-bottom">
      <span>OTP EXPIRES IN 5 MINUTES</span>
      <span>·</span>
      <span>SECURE VERIFICATION</span>
    </div>

  </div>

) : (


              <>

                <div className="tx-auth-heading">

                  <span className="tx-auth-eyebrow">
                    JOIN THE GAME
                  </span>

                  <h2>
                    CREATE YOUR
                    <br />
                    <span>ACCOUNT.</span>
                  </h2>

                  <p>
                    Sign up with TurfX and get ready to
                    discover your next playing destination.
                  </p>

                </div>

                {error && (
                  <div className="tx-auth-error" role="alert">
                    <span>!</span>
                    {error}
                  </div>
                )}

                <form
                  onSubmit={handleSubmit}
                  className="tx-auth-form tx-register-form"
                >

                  {/* FULL NAME */}
                  <div className="tx-auth-field">

                    <label htmlFor="register-name">
                      FULL NAME
                    </label>

                    <div className="tx-auth-input-wrap">
                      <span className="tx-auth-input-icon">●</span>

                      <input
                        id="register-name"
                        type="text"
                        name="customerName"
                        placeholder="Enter your full name"
                        value={formData.customerName}
                        onChange={handleChange}
                        minLength={3}
                        maxLength={100}
                        autoComplete="name"
                        required
                      />
                    </div>

                  </div>

                  {/* EMAIL */}
                  <div className="tx-auth-field">

                    <label htmlFor="register-email">
                      EMAIL ADDRESS
                    </label>

                    <div className="tx-auth-input-wrap">
                      <span className="tx-auth-input-icon">@</span>

                      <input
                        id="register-email"
                        type="email"
                        name="email"
                        placeholder="you@example.com"
                        value={formData.email}
                        onChange={handleChange}
                        maxLength={100}
                        autoComplete="email"
                        required
                      />
                    </div>

                  </div>

                  {/* PHONE */}
                  <div className="tx-auth-field">

                    <label htmlFor="register-phone">
                      MOBILE NUMBER
                    </label>

                    <div className="tx-auth-input-wrap">
                      <span className="tx-auth-input-icon">+91</span>

                      <input
                        id="register-phone"
                        type="tel"
                        name="phone"
                        placeholder="10-digit mobile number"
                        value={formData.phone}
                        onChange={handleChange}
                        pattern="[6-9][0-9]{9}"
                        maxLength={10}
                        autoComplete="tel-national"
                        required
                      />
                    </div>

                  </div>

                  {/* PASSWORD */}
                  <div className="tx-auth-field">

                    <label htmlFor="register-password">
                      PASSWORD
                    </label>

                    <div className="tx-auth-input-wrap">
                      <span className="tx-auth-input-icon">◆</span>

                      <input
                        id="register-password"
                        type={showPassword ? 'text' : 'password'}
                        name="passwordHash"
                        placeholder="Create a password"
                        value={formData.passwordHash}
                        onChange={handleChange}
                        autoComplete="new-password"
                        required
                      />

                      <button
                        type="button"
                        className="tx-password-toggle"
                        onClick={() => setShowPassword(!showPassword)}
                      >
                        {showPassword ? 'HIDE' : 'SHOW'}
                      </button>
                    </div>

                  </div>

                  {/* CONFIRM PASSWORD */}
                  <div className="tx-auth-field">

                    <label htmlFor="confirm-password">
                      CONFIRM PASSWORD
                    </label>

                    <div className="tx-auth-input-wrap">
                      <span className="tx-auth-input-icon">◆</span>

                      <input
                        id="confirm-password"
                        type={showConfirmPassword ? 'text' : 'password'}
                        placeholder="Re-enter your password"
                        value={confirmPassword}
                        onChange={(e) => {
                          setConfirmPassword(e.target.value)
                          setError('')
                        }}
                        autoComplete="new-password"
                        required
                      />

                      <button
                        type="button"
                        className="tx-password-toggle"
                        onClick={() =>
                          setShowConfirmPassword(!showConfirmPassword)
                        }
                      >
                        {showConfirmPassword ? 'HIDE' : 'SHOW'}
                      </button>
                    </div>

                  </div>

                  <button
                    type="submit"
                    className="tx-auth-submit"
                    disabled={loading}
                  >
                    <span>
                      {loading ? 'CREATING ACCOUNT...' : 'CREATE MY ACCOUNT'}
                    </span>

                    <span className="tx-auth-arrow">↗</span>
                  </button>

                </form>

                <div className="tx-auth-register">

                  <span>ALREADY PART OF TURFX?</span>

                  <Link to="/login">
                    SIGN IN TO YOUR ACCOUNT <span>↗</span>
                  </Link>

                </div>

                <div className="tx-auth-bottom">
                  <span>SECURE REGISTRATION</span>
                  <span>·</span>
                  <span>BUILT FOR EVERY PLAYER</span>
                </div>

              </>

            )}

          </div>

        </section>

      </div>

    </div>
  )
}

export default Register
