
import { useState, useContext, useEffect } from 'react'
import { useNavigate, Link } from 'react-router-dom'
import { AuthContext } from '../context/AuthContext'
import {
  verifyLoginOtp,
  resendLoginOtp
} from '../services/authService'
import './Login.css'

function Login() {

  const { login, completeLogin } = useContext(AuthContext)
  const navigate = useNavigate()

  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [showPassword, setShowPassword] = useState(false)

  const [otp, setOtp] = useState('')
  const [challengeToken, setChallengeToken] = useState('')

  const [otpStep, setOtpStep] = useState(false)
  const [resendTimer, setResendTimer] = useState(60)

  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [loading, setLoading] = useState(false)

  // Resend OTP countdown
  useEffect(() => {

    if (!otpStep || resendTimer <= 0) return

    const timer = setTimeout(() => {
      setResendTimer(previous => previous - 1)
    }, 1000)

    return () => clearTimeout(timer)

  }, [otpStep, resendTimer])

  // Initial login
  const handleSubmit = async (e) => {

    e.preventDefault()

    setError('')
    setSuccess('')

    if (!email.trim() || !password) {
      setError('Please enter your email and password.')
      return
    }

    try {

      setLoading(true)

      const data = await login(email.trim(), password)

      if (data.role === 'ADMIN' && data.token) {

        navigate('/admin/dashboard')

      } else if (
        data.role === 'CUSTOMER' &&
        data.otpRequired &&
        data.challengeToken
      ) {

        setChallengeToken(data.challengeToken)
        setOtpStep(true)
        setResendTimer(60)

        setSuccess('A verification OTP has been sent to your email.')

      } else {

        setError('Unexpected login response. Please try again.')

      }

    } catch (err) {

      setError(
        err.response?.data?.message ||
        'Login failed. Please check your email and password.'
      )

    } finally {

      setLoading(false)

    }
  }

  // Verify login OTP
  const handleVerifyOtp = async (e) => {

    e.preventDefault()

    setError('')
    setSuccess('')

    if (!/^[0-9]{6}$/.test(otp)) {
      setError('Please enter a valid 6-digit OTP.')
      return
    }

    try {

      setLoading(true)

      const data = await verifyLoginOtp({
        challengeToken,
        otp
      })

      if (!data.token) {
        setError('Authentication failed. Please log in again.')
        return
      }

      completeLogin(data)

      navigate('/customer/dashboard')

    } catch (err) {

      setError(
        err.response?.data?.message ||
        'OTP verification failed. Please try again.'
      )

    } finally {

      setLoading(false)

    }
  }

  // Resend login OTP
  const handleResendOtp = async () => {

    setError('')
    setSuccess('')

    try {

      setLoading(true)

      const data = await resendLoginOtp({
        challengeToken
      })

      setOtp('')
      setResendTimer(60)

      setSuccess(
        data.message || 'A new OTP has been sent to your email.'
      )

    } catch (err) {

      setError(
        err.response?.data?.message ||
        'Unable to resend OTP. Please try again.'
      )

    } finally {

      setLoading(false)

    }
  }

  // Return to credentials screen
  const handleBackToLogin = () => {

    setOtpStep(false)
    setOtp('')
    setChallengeToken('')
    setError('')
    setSuccess('')
    setResendTimer(60)

  }

  return (
    <div className="tx-auth-page">

      <div className="tx-auth-shell">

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
              EVERY GAME
              <br />
              DESERVES A
              <br />
              <span>GREAT START.</span>
            </h1>

            <p>
              Find your favourite turf, reserve your playing
              time, and get ready to own the field.
            </p>

            <div className="tx-auth-feature">
              <span>01</span>
              <div>
                <strong>DISCOVER TURFS</strong>
                <small>Explore your favourite sports venues.</small>
              </div>
            </div>

            <div className="tx-auth-feature">
              <span>02</span>
              <div>
                <strong>BOOK YOUR SLOT</strong>
                <small>Choose a time that works for you.</small>
              </div>
            </div>

            <div className="tx-auth-feature">
              <span>03</span>
              <div>
                <strong>GET IN THE GAME</strong>
                <small>Show up, play hard, and enjoy.</small>
              </div>
            </div>

          </div>

          <div className="tx-auth-visual-footer">
            BUILT FOR THE LOVE OF THE GAME.
          </div>

          <div className="tx-auth-decoration"></div>

        </section>

        {/* RIGHT LOGIN SECTION */}
        <section className="tx-auth-form-section">

          <div className="tx-auth-mobile-brand">
            <Link to="/" className="tx-auth-brand">
              TURF<span>X</span>
            </Link>
          </div>

          <div className="tx-auth-form-wrapper">

            <div className="tx-auth-heading">

              <span className="tx-auth-eyebrow">
                {otpStep ? 'EMAIL VERIFICATION' : 'WELCOME BACK'}
              </span>

              <h2>
                {otpStep ? (
                  <>
                    VERIFY
                    <br />
                    <span>YOUR LOGIN.</span>
                  </>
                ) : (
                  <>
                    LET'S GET
                    <br />
                    <span>YOU PLAYING.</span>
                  </>
                )}
              </h2>

              <p>
                {otpStep
                  ? `Enter the 6-digit verification code sent to ${email}.`
                  : 'Sign in to your TurfX account and continue your game.'}
              </p>

            </div>

            {error && (
              <div className="tx-auth-error">
                <span>!</span>
                {error}
              </div>
            )}

            {success && (
              <div className="tx-auth-success">
                {success}
              </div>
            )}

            {!otpStep ? (

              <form onSubmit={handleSubmit} className="tx-auth-form">

                <div className="tx-auth-field">

                  <label htmlFor="login-email">
                    EMAIL ADDRESS
                  </label>

                  <div className="tx-auth-input-wrap">
                    <span className="tx-auth-input-icon">@</span>

                    <input
                      id="login-email"
                      type="email"
                      placeholder="you@example.com"
                      value={email}
                      onChange={(e) => setEmail(e.target.value)}
                      autoComplete="email"
                      required
                    />
                  </div>

                </div>

                <div className="tx-auth-field">

                  <label htmlFor="login-password">
                    PASSWORD
                  </label>

                  <div className="tx-auth-input-wrap">

                    <span className="tx-auth-input-icon">◆</span>

                    <input
                      id="login-password"
                      type={showPassword ? 'text' : 'password'}
                      placeholder="Enter your password"
                      value={password}
                      onChange={(e) => setPassword(e.target.value)}
                      autoComplete="current-password"
                      required
                    />

                    <button
                      type="button"
                      className="tx-password-toggle"
                      onClick={() => setShowPassword(!showPassword)}
                      aria-label={showPassword ? 'Hide password' : 'Show password'}
                    >
                      {showPassword ? 'HIDE' : 'SHOW'}
                    </button>

                  </div>

                </div>

                <button
                  type="submit"
                  className="tx-auth-submit"
                  disabled={loading}
                >
                  <span>
                    {loading ? 'SIGNING YOU IN...' : 'SIGN IN TO TURFX'}
                  </span>
                  <span className="tx-auth-arrow">↗</span>
                </button>

              </form>

            ) : (

              <form onSubmit={handleVerifyOtp} className="tx-auth-form">

                <div className="tx-auth-field">

                  <label htmlFor="login-otp">
                    SIX-DIGIT OTP
                  </label>

                  <div className="tx-auth-input-wrap">

                    <span className="tx-auth-input-icon">#</span>

                    <input
                      id="login-otp"
                      type="text"
                      placeholder="Enter your 6-digit OTP"
                      value={otp}
                      onChange={(e) =>
                        setOtp(e.target.value.replace(/\D/g, '').slice(0, 6))
                      }
                      inputMode="numeric"
                      autoComplete="one-time-code"
                      maxLength={6}
                      required
                    />

                  </div>

                </div>

                <button
                  type="submit"
                  className="tx-auth-submit"
                  disabled={loading || otp.length !== 6}
                >
                  <span>
                    {loading ? 'VERIFYING OTP...' : 'VERIFY & SIGN IN'}
                  </span>
                  <span className="tx-auth-arrow">↗</span>
                </button>

                <div className="tx-auth-register">

                  {resendTimer > 0 ? (
                    <span>
                      RESEND OTP IN {resendTimer}s
                    </span>
                  ) : (
                    <button
                      type="button"
                      onClick={handleResendOtp}
                      disabled={loading}
                    >
                      RESEND OTP
                    </button>
                  )}

                </div>

                <div className="tx-auth-register">

                  <button
                    type="button"
                    onClick={handleBackToLogin}
                    disabled={loading}
                  >
                    ← BACK TO LOGIN
                  </button>

                </div>

              </form>

            )}

            {!otpStep && (
              <div className="tx-auth-register">

                <span>NEW TO TURFX?</span>

                <Link to="/register">
                  CREATE YOUR ACCOUNT <span>↗</span>
                </Link>

              </div>
            )}

            <div className="tx-auth-bottom">
              <span>SECURE ACCESS</span>
              <span>·</span>
              <span>BUILT FOR EVERY PLAYER</span>
            </div>

          </div>

        </section>

      </div>

    </div>
  )
}

export default Login
