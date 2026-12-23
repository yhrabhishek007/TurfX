
import { useContext, useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { AuthContext } from '../context/AuthContext'
import api from '../services/api'
import './MyProfile.css'

function MyProfile() {
  const { user } = useContext(AuthContext)
  const navigate = useNavigate()

  const [customer, setCustomer] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [isEditing, setIsEditing] = useState(false)
  const [saving, setSaving] = useState(false)

  const [formData, setFormData] = useState({
    customerName: '',
    phone: ''
  })

  const customerId = user?.customerId


useEffect(() => {
  if (!customerId) {
    return
  }

  const controller = new AbortController()

  const fetchProfile = async () => {
    try {
      const response = await api.get(
        `/customer/getCustomerById/${customerId}`,
        { signal: controller.signal }
      )

      setCustomer(response.data)

      setFormData({
        customerName: response.data.customerName || '',
        phone: response.data.phone || ''
      })

      setError('')
    } catch (err) {
      if (err.code !== 'ERR_CANCELED') {
        setError(
          err.response?.data?.message ||
          'Unable to load your profile.'
        )
      }
    } finally {
      if (!controller.signal.aborted) {
        setLoading(false)
      }
    }
  }

  fetchProfile()

  return () => controller.abort()
}, [customerId])


  const handleChange = (e) => {
    const { name, value } = e.target

    setFormData(prev => ({
      ...prev,
      [name]: value
    }))
  }

  const handleEdit = () => {
    setFormData({
      customerName: customer.customerName || '',
      phone: customer.phone || ''
    })

    setError('')
    setSuccess('')
    setIsEditing(true)
  }

  const handleCancel = () => {
    setFormData({
      customerName: customer.customerName || '',
      phone: customer.phone || ''
    })

    setError('')
    setIsEditing(false)
  }

  const handleSave = async (e) => {
    e.preventDefault()

    setError('')
    setSuccess('')

    const customerName = formData.customerName.trim()
    const phone = formData.phone.trim()

    if (customerName.length < 3 || customerName.length > 100) {
      setError('Name must contain between 3 and 100 characters.')
      return
    }

    if (!/^[6-9][0-9]{9}$/.test(phone)) {
      setError('Please enter a valid 10-digit Indian mobile number.')
      return
    }

    try {
      setSaving(true)

      const response = await api.put(
        '/customer/updateMyProfile',
        {
          customerName,
          phone
        }
      )

      setCustomer(response.data)

      setFormData({
        customerName: response.data.customerName || '',
        phone: response.data.phone || ''
      })

      setIsEditing(false)
      setSuccess('Your profile has been updated successfully!')
    } catch (err) {
      setError(
        err.response?.data?.message ||
        'Unable to update your profile. Please try again.'
      )
    } finally {
      setSaving(false)
    }
  }

  if (!customerId) {
    return (
      <div className="tx-profile-page">
        <div className="tx-profile-message">
          <h2>Account unavailable</h2>
          <p>Please log in again to access your profile.</p>
          <button onClick={() => navigate('/login')}>
            Go to Login
          </button>
        </div>
      </div>
    )
  }

  return (
    <div className="tx-profile-page">

      <nav className="tx-profile-nav">
        <div className="tx-profile-brand">
          Turf<span>X</span>
        </div>

        <button
          className="tx-profile-back"
          onClick={() => navigate('/customer/dashboard')}
        >
          <span>â†</span> Dashboard
        </button>
      </nav>

      <main className="tx-profile-container">

        <div className="tx-profile-heading">
          <div>
            <span className="tx-profile-eyebrow">
              ACCOUNT MANAGEMENT
            </span>
            <h1>My Profile</h1>
            <p>
              Manage your personal information and account details.
            </p>
          </div>

          <div className="tx-profile-heading-icon">
            <span>âœ¦</span>
          </div>
        </div>

        {error && (
          <div className="tx-profile-alert tx-profile-error" role="alert">
            <span>!</span>
            {error}
          </div>
        )}

        {success && (
          <div className="tx-profile-alert tx-profile-success" role="status">
            <span>âœ“</span>
            {success}
          </div>
        )}

        {loading ? (
          <div className="tx-profile-loading">
            <div className="tx-profile-spinner"></div>
            <p>Loading your profile...</p>
          </div>
        ) : !customer ? (
          <div className="tx-profile-message">
            <h2>Profile could not be loaded</h2>
            <p>Please refresh the page or try again later.</p>
          </div>
        ) : (
          <div className="tx-profile-layout">

            <aside className="tx-profile-sidebar">
              <div className="tx-profile-avatar">
                {customer.customerName?.charAt(0).toUpperCase() || 'U'}
              </div>

              <h2>{customer.customerName}</h2>
              <p className="tx-profile-email">
                {customer.email}
              </p>

              <span className="tx-profile-role">
                {customer.role}
              </span>

              <div className="tx-profile-sidebar-divider"></div>

              <div className="tx-profile-sidebar-detail">
                <span>ACCOUNT ID</span>
                <strong>#{customer.customerId}</strong>
              </div>

              <div className="tx-profile-sidebar-detail">
                <span>MEMBER SINCE</span>
                <strong>
                  {customer.createdAt
                    ? new Date(customer.createdAt).toLocaleDateString('en-IN', {
                        day: '2-digit',
                        month: 'short',
                        year: 'numeric'
                      })
                    : 'N/A'}
                </strong>
              </div>

              <div className="tx-profile-sidebar-note">
                <span>âœ¦</span>
                <p>Your TurfX account is your gateway to booking great games.</p>
              </div>
            </aside>

            <section className="tx-profile-content">

              <div className="tx-profile-content-heading">
                <div>
                  <span>PERSONAL INFORMATION</span>
                  <h2>{isEditing ? 'Edit your details' : 'Account details'}</h2>
                  <p>
                    {isEditing
                      ? 'Update your name and mobile number.'
                      : 'Your registered account information.'}
                  </p>
                </div>

                {!isEditing && (
                  <button
                    className="tx-profile-edit-btn"
                    onClick={handleEdit}
                  >
                    <span>âœŽ</span> Edit Profile
                  </button>
                )}
              </div>

              {!isEditing ? (
                <div className="tx-profile-details">

                  <div className="tx-profile-field">
                    <span>FULL NAME</span>
                    <strong>{customer.customerName}</strong>
                  </div>

                  <div className="tx-profile-field">
                    <span>EMAIL ADDRESS</span>
                    <strong>{customer.email}</strong>
                    <small>Registered email address</small>
                  </div>

                  <div className="tx-profile-field">
                    <span>MOBILE NUMBER</span>
                    <strong>{customer.phone}</strong>
                  </div>

                  <div className="tx-profile-field">
                    <span>ACCOUNT ROLE</span>
                    <strong>{customer.role}</strong>
                  </div>

                </div>
              ) : (
                <form
                  className="tx-profile-form"
                  onSubmit={handleSave}
                >
                  <div className="tx-profile-input-group">
                    <label htmlFor="customerName">Full Name</label>
                    <input
                      id="customerName"
                      type="text"
                      name="customerName"
                      value={formData.customerName}
                      onChange={handleChange}
                      minLength="3"
                      maxLength="100"
                      placeholder="Enter your full name"
                      required
                    />
                  </div>

                  <div className="tx-profile-input-group">
                    <label htmlFor="phone">Mobile Number</label>
                    <input
                      id="phone"
                      type="tel"
                      name="phone"
                      value={formData.phone}
                      onChange={handleChange}
                      maxLength="10"
                      placeholder="10-digit mobile number"
                      required
                    />
                    <small>Enter a valid 10-digit Indian mobile number.</small>
                  </div>

                  <div className="tx-profile-input-group">
                    <label htmlFor="email">Email Address</label>
                    <input
                      id="email"
                      type="email"
                      value={customer.email || ''}
                      disabled
                    />
                    <small>Email cannot be changed here.</small>
                  </div>

                  <div className="tx-profile-form-actions">
                    <button
                      type="submit"
                      className="tx-profile-save-btn"
                      disabled={saving}
                    >
                      {saving ? 'Saving Changes...' : 'Save Changes'}
                    </button>

                    <button
                      type="button"
                      className="tx-profile-cancel-btn"
                      onClick={handleCancel}
                      disabled={saving}
                    >
                      Cancel
                    </button>
                  </div>
                </form>
              )}

              <div className="tx-profile-security-note">
                <span>ðŸ”’</span>
                <div>
                  <strong>Your information is protected</strong>
                  <p>
                    Your account details are securely managed by TurfX.
                  </p>
                </div>
              </div>

            </section>
          </div>
        )}

      </main>

      <footer className="tx-profile-footer">
        <span>TurfX</span> Â· Play more. Book smarter.
      </footer>

    </div>
  )
}

export default MyProfile
