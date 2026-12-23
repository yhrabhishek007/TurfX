
import { useContext, useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { AuthContext } from '../context/AuthContext'
import api from '../services/api'
import './AdminDashboard.css'

function AdminDashboard() {
  const { user, logout } = useContext(AuthContext)
  const navigate = useNavigate()

  const [customers, setCustomers] = useState([])
  const [turfs, setTurfs] = useState([])
  const [bookings, setBookings] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    const controller = new AbortController()

    const loadDashboardData = async () => {
      try {
        setError('')

        const results = await Promise.allSettled([
          api.get('/customer/getAllCustomers', {
            signal: controller.signal,
          }),
          api.get('/turf/getAllTurfs', {
            signal: controller.signal,
          }),
          api.get('/booking/getAllBookings', {
            signal: controller.signal,
          }),
        ])

        if (controller.signal.aborted) return

        const [customerResult, turfResult, bookingResult] = results
        const errors = []

        if (customerResult.status === 'fulfilled') {
          setCustomers(
            Array.isArray(customerResult.value.data)
              ? customerResult.value.data
              : []
          )
        } else {
          setCustomers([])
          errors.push('customers')
        }

        if (turfResult.status === 'fulfilled') {
          setTurfs(
            Array.isArray(turfResult.value.data)
              ? turfResult.value.data
              : []
          )
        } else {
          setTurfs([])
          errors.push('turfs')
        }

        if (bookingResult.status === 'fulfilled') {
          setBookings(
            Array.isArray(bookingResult.value.data)
              ? bookingResult.value.data
              : []
          )
        } else {
          setBookings([])
          errors.push('bookings')
        }

        if (errors.length > 0) {
          setError(
            `Unable to load ${errors.join(', ')}. Some dashboard figures may be incomplete.`
          )
        }
      } catch (err) {
        if (
          err.name !== 'CanceledError' &&
          err.code !== 'ERR_CANCELED'
        ) {
          setError('Unable to load dashboard data.')
        }
      } finally {
        if (!controller.signal.aborted) {
          setLoading(false)
        }
      }
    }

    loadDashboardData()

    return () => controller.abort()
  }, [])

  const totalBookings = bookings.length

  const bookedBookings = bookings.filter(
    (booking) => booking.bookingStatus === 'BOOKED'
  )

  const cancelledBookings = bookings.filter(
    (booking) => booking.bookingStatus === 'CANCELLED'
  )

  const paidBookings = bookings.filter(
    (booking) =>
      booking.paymentStatus === 'PAID' &&
      booking.bookingStatus === 'BOOKED'
  )

  const totalRevenue = paidBookings.reduce(
    (total, booking) => total + Number(booking.totalAmount || 0),
    0
  )

  const recentBookings = [...bookings]
    .sort(
      (a, b) =>
        new Date(b.createdAt || b.bookingDate) -
        new Date(a.createdAt || a.bookingDate)
    )
    .slice(0, 5)

  const formatCurrency = (amount) =>
    new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR',
      maximumFractionDigits: 0,
    }).format(amount)

  const formatDate = (dateValue) => {
    if (!dateValue) return '—'

    const date = new Date(dateValue)

    if (Number.isNaN(date.getTime())) return '—'

    return date.toLocaleDateString('en-IN', {
      day: '2-digit',
      month: 'short',
      year: 'numeric',
    })
  }

  const handleLogout = () => {
    logout()
    navigate('/login')
  }

  const managementCards = [
    {
      title: 'Turf Management',
      description: 'Add, update and manage your sports venues.',
      icon: '🏟️',
      path: '/admin/turfs',
    },
    {
      title: 'Booking Management',
      description: 'Monitor bookings and manage reservations.',
      icon: '📅',
      path: '/admin/bookings',
    },
    {
      title: 'Customer Management',
      description: 'View registered customers and manage accounts.',
      icon: '👥',
      path: '/admin/customers',
    },
  ]

  return (
    <div className="admin-dashboard-page">
      <nav className="admin-navbar">
        <div
          className="admin-brand"
          onClick={() => navigate('/admin/dashboard')}
          role="button"
          tabIndex={0}
        >
          <span className="admin-brand-icon">X</span>
          <span>Turf<span className="brand-highlight">X</span></span>
        </div>

        <div className="admin-nav-right">
          <span className="admin-user-name">
            Welcome, {user?.customerName || 'Admin'}
          </span>
          <span className="admin-role-label">ADMIN</span>
          <button className="admin-logout-btn" onClick={handleLogout}>
            Logout
          </button>
        </div>
      </nav>

      <main className="admin-dashboard-container">
        <section className="admin-welcome-section">
          <div>
            <p className="admin-eyebrow">ADMIN CONTROL CENTER</p>
            <h1>Dashboard Overview</h1>
            <p>
              Monitor your TurfX platform, bookings and customers from one place.
            </p>
          </div>

          <div className="admin-welcome-icon">⚡</div>
        </section>

        {error && (
          <div className="admin-dashboard-error">
            {error}
          </div>
        )}

        <section className="admin-stats-grid">
          <article className="admin-stat-card">
            <div className="admin-stat-top">
              <span>Total Customers</span>
              <span className="admin-stat-icon">👥</span>
            </div>
            <h2>{loading ? '—' : customers.length}</h2>
            <p>Registered customer accounts</p>
          </article>

          <article className="admin-stat-card">
            <div className="admin-stat-top">
              <span>Total Turfs</span>
              <span className="admin-stat-icon">🏟️</span>
            </div>
            <h2>{loading ? '—' : turfs.length}</h2>
            <p>Sports venues in TurfX</p>
          </article>

          <article className="admin-stat-card">
            <div className="admin-stat-top">
              <span>Total Bookings</span>
              <span className="admin-stat-icon">📅</span>
            </div>
            <h2>{loading ? '—' : totalBookings}</h2>
            <p>All booking records</p>
          </article>

          <article className="admin-stat-card revenue-stat-card">
            <div className="admin-stat-top">
              <span>Paid Revenue</span>
              <span className="admin-stat-icon">₹</span>
            </div>
            <h2>{loading ? '—' : formatCurrency(totalRevenue)}</h2>
            <p>Paid, non-cancelled bookings</p>
          </article>
        </section>

        <section className="admin-overview-grid">
          <article className="admin-overview-card">
            <div className="admin-section-heading">
              <div>
                <h2>Booking Overview</h2>
                <p>Current booking status summary</p>
              </div>
              <span className="admin-overview-symbol">◷</span>
            </div>

            <div className="booking-overview-row">
              <div className="booking-overview-label">
                <span className="booking-dot booked-dot" />
                <span>Booked</span>
              </div>
              <strong>{loading ? '—' : bookedBookings.length}</strong>
            </div>

            <div className="booking-progress-track">
              <div
                className="booking-progress-fill booked-fill"
                style={{
                  width: totalBookings
                    ? `${(bookedBookings.length / totalBookings) * 100}%`
                    : '0%',
                }}
              />
            </div>

            <div className="booking-overview-row">
              <div className="booking-overview-label">
                <span className="booking-dot cancelled-dot" />
                <span>Cancelled</span>
              </div>
              <strong>{loading ? '—' : cancelledBookings.length}</strong>
            </div>

            <div className="booking-progress-track">
              <div
                className="booking-progress-fill cancelled-fill"
                style={{
                  width: totalBookings
                    ? `${(cancelledBookings.length / totalBookings) * 100}%`
                    : '0%',
                }}
              />
            </div>

            <div className="booking-overview-footer">
              <span>Total bookings</span>
              <strong>{loading ? '—' : totalBookings}</strong>
            </div>
          </article>

          <article className="admin-overview-card">
            <div className="admin-section-heading">
              <div>
                <h2>Quick Summary</h2>
                <p>Platform activity at a glance</p>
              </div>
              <span className="admin-overview-symbol">✦</span>
            </div>

            <div className="quick-summary-item">
              <span>Active turfs</span>
              <strong>
                {loading
                  ? '—'
                  : turfs.filter((turf) => turf.isActive === true).length}
              </strong>
            </div>

            <div className="quick-summary-item">
              <span>Paid bookings</span>
              <strong>{loading ? '—' : paidBookings.length}</strong>
            </div>

            <div className="quick-summary-item">
              <span>Pending payments</span>
              <strong>
                {loading
                  ? '—'
                  : bookings.filter(
                      (booking) =>
                        booking.paymentStatus === 'PENDING' &&
                        booking.bookingStatus === 'BOOKED'
                    ).length}
              </strong>
            </div>
          </article>
        </section>

        <section className="admin-recent-section">
          <div className="admin-section-heading">
            <div>
              <h2>Recent Bookings</h2>
              <p>Latest booking activity on your platform</p>
            </div>

            <button
              className="admin-view-all-btn"
              onClick={() => navigate('/admin/bookings')}
            >
              View All →
            </button>
          </div>

          {loading ? (
            <div className="admin-empty-state">Loading recent bookings...</div>
          ) : recentBookings.length === 0 ? (
            <div className="admin-empty-state">
              No bookings available yet.
            </div>
          ) : (
            <div className="admin-recent-table-wrapper">
              <table className="admin-recent-table">
                <thead>
                  <tr>
                    <th>Booking ID</th>
                    <th>Customer</th>
                    <th>Turf</th>
                    <th>Date</th>
                    <th>Amount</th>
                    <th>Status</th>
                  </tr>
                </thead>
                <tbody>
                  {recentBookings.map((booking) => (
                    <tr key={booking.bookingId}>
                      <td>#{booking.bookingId}</td>
                      <td>
                        {booking.customer?.customerName || '—'}
                      </td>
                      <td>
                        {booking.turf?.turfName || '—'}
                      </td>
                      <td>{formatDate(booking.bookingDate)}</td>
                      <td>{formatCurrency(Number(booking.totalAmount || 0))}</td>
                      <td>
                        <span
                          className={`admin-booking-status ${
                            booking.bookingStatus === 'BOOKED'
                              ? 'status-booked'
                              : 'status-cancelled'
                          }`}
                        >
                          {booking.bookingStatus || 'UNKNOWN'}
                        </span>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>

        <section className="admin-management-section">
          <div className="admin-section-heading">
            <div>
              <h2>Management</h2>
              <p>Manage the core areas of your TurfX platform.</p>
            </div>
          </div>

          <div className="admin-management-grid">
            {managementCards.map((card) => (
              <article
                className="admin-management-card"
                key={card.path}
                onClick={() => navigate(card.path)}
                onKeyDown={(event) => {
                  if (event.key === 'Enter' || event.key === ' ') {
                    event.preventDefault()
                    navigate(card.path)
                  }
                }}
                role="link"
                tabIndex={0}
              >
                <span className="management-card-icon">{card.icon}</span>
                <h3>{card.title}</h3>
                <p>{card.description}</p>
                <span className="management-card-link">Open Management →</span>
              </article>
            ))}
          </div>
        </section>
      </main>
    </div>
  )
}

export default AdminDashboard
