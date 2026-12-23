
import { useState, useContext } from 'react'
import { useNavigate, Link } from 'react-router-dom'
import { AuthContext } from '../context/AuthContext'
import './Login.css'

function Login() {

  const { login } = useContext(AuthContext)
  const navigate = useNavigate()

  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [showPassword, setShowPassword] = useState(false)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError('')

    if (!email.trim() || !password) {
      setError('Please enter your email and password.')
      return
    }

    try {
      setLoading(true)

      const data = await login(email.trim(), password)

      if (data.role === 'ADMIN') {
        navigate('/admin/dashboard')
      } else if (data.role === 'CUSTOMER') {
        navigate('/customer/dashboard')
      } else {
        setError('Your account role is not recognized.')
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
                WELCOME BACK
              </span>

              <h2>
                LET'S GET
                <br />
                <span>YOU PLAYING.</span>
              </h2>

              <p>
                Sign in to your TurfX account and continue
                your game.
              </p>

            </div>

            {error && (
              <div className="tx-auth-error">
                <span>!</span>
                {error}
              </div>
            )}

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

            <div className="tx-auth-register">

              <span>NEW TO TURFX?</span>

              <Link to="/register">
                CREATE YOUR ACCOUNT <span>↗</span>
              </Link>

            </div>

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
