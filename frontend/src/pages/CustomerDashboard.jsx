
import { useContext, useEffect, useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { AuthContext } from '../context/AuthContext'
import api from '../services/api'
import './CustomerDashboard.css'


function loadRazorpayScript() {
  return new Promise((resolve) => {
    if (window.Razorpay) {
      resolve(true)
      return
    }

    const script = document.createElement('script')
    script.src = 'https://checkout.razorpay.com/v1/checkout.js'
    script.async = true

    script.onload = () => resolve(true)
    script.onerror = () => resolve(false)

    document.body.appendChild(script)
  })
}


function CustomerDashboard() {
  const { user, logout } = useContext(AuthContext)
  const navigate = useNavigate()

  // BOOKING STATE
  const [bookings, setBookings] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  // PAYMENT STATE
  const [paymentLoadingId, setPaymentLoadingId] = useState(null)
  const [paymentMessage, setPaymentMessage] = useState('')
  const [paymentError, setPaymentError] = useState('')

  // NOTIFICATION STATE
  const [notifications, setNotifications] = useState([])
  const [unreadCount, setUnreadCount] = useState(0)
  const [notificationsOpen, setNotificationsOpen] = useState(false)
  const [notificationError, setNotificationError] = useState('')

  // CUSTOMER ID
  const customerId = user?.customerId


  // FETCH CUSTOMER BOOKINGS
  useEffect(() => {
    if (!customerId) return

    let cancelled = false

    const fetchBookings = async () => {
      try {
        const response = await api.get(
          `/booking/getBookingsByCustomerId/${customerId}`
        )

        if (!cancelled) {
          setBookings(
            Array.isArray(response.data) ? response.data : []
          )
          setError('')
        }

      } catch (err) {
        console.error('Dashboard Booking Error:', err)

        if (!cancelled) {
          setError('Unable to load your booking information.')
        }

      } finally {
        if (!cancelled) {
          setLoading(false)
        }
      }
    }

    fetchBookings()

    return () => {
      cancelled = true
    }

  }, [customerId])


  // FETCH CUSTOMER NOTIFICATIONS
  useEffect(() => {
    if (!customerId) return

    let cancelled = false

    const fetchNotifications = async () => {
      try {
        const [
          notificationResponse,
          countResponse
        ] = await Promise.all([
          api.get('/notification/myNotifications'),
          api.get('/notification/unreadCount')
        ])

        if (cancelled) return

        setNotifications(
          Array.isArray(notificationResponse.data)
            ? notificationResponse.data
            : []
        )

        setUnreadCount(Number(countResponse.data) || 0)
        setNotificationError('')

      } catch (err) {
        if (cancelled) return

        console.error('Notification API Error:', err)

        setNotificationError(
          err.response?.data?.message ||
          'Unable to load notifications.'
        )
      }
    }

    fetchNotifications()

    return () => {
      cancelled = true
    }

  }, [customerId])


  // HANDLE PAYMENT FOR AN EXISTING PENDING BOOKING
  const handlePayNow = async (booking) => {
    if (!booking?.bookingId) {
      setPaymentError('Invalid booking details.')
      return
    }

    if (
      booking.bookingStatus !== 'BOOKED' ||
      booking.paymentStatus !== 'PENDING'
    ) {
      setPaymentError('This booking is not eligible for payment.')
      return
    }

    setPaymentLoadingId(booking.bookingId)
    setPaymentError('')
    setPaymentMessage('')

    try {
      // STEP 1: CREATE RAZORPAY ORDER
      const orderResponse = await api.post(
        `/payment/createOrder/${booking.bookingId}`
      )

      const { keyId, razorpayOrderId, amount, currency } =
        orderResponse.data

      if (!keyId || !razorpayOrderId || amount == null || !currency) {
        throw new Error('Invalid payment order details received.')
      }

      // STEP 2: LOAD RAZORPAY CHECKOUT
      const isLoaded = await loadRazorpayScript()

      if (!isLoaded) {
        throw new Error('Unable to load Razorpay Checkout.')
      }

      // STEP 3: OPEN RAZORPAY CHECKOUT
      const options = {
        key: keyId,
        amount,
        currency,
        name: 'TurfX',
        description: `Turf Booking #${booking.bookingId}`,
        order_id: razorpayOrderId,

        // STEP 4: VERIFY PAYMENT
        handler: async (razorpayResponse) => {
          try {
            await api.post('/payment/verifyPayment', {
              razorpayOrderId: razorpayResponse.razorpay_order_id,
              razorpayPaymentId: razorpayResponse.razorpay_payment_id,
              razorpaySignature: razorpayResponse.razorpay_signature
            })

            // REFRESH BOOKINGS
            const refreshedResponse = await api.get(
              `/booking/getBookingsByCustomerId/${customerId}`
            )

            setBookings(
              Array.isArray(refreshedResponse.data)
                ? refreshedResponse.data
                : []
            )

            // REFRESH NOTIFICATIONS
            const [notificationResponse, countResponse] =
              await Promise.all([
                api.get('/notification/myNotifications'),
                api.get('/notification/unreadCount')
              ])

            setNotifications(
              Array.isArray(notificationResponse.data)
                ? notificationResponse.data
                : []
            )

            setUnreadCount(Number(countResponse.data) || 0)

            setPaymentMessage(
              'Payment completed and verified successfully!'
            )

          } catch (err) {
            console.error('Payment Verification Error:', err)

            setPaymentError(
              err.response?.data?.message ||
              'Payment verification failed. Please contact support.'
            )

          } finally {
            setPaymentLoadingId(null)
          }
        },

        modal: {
          ondismiss: () => {
            setPaymentMessage(
              'Payment window closed. Your booking is still pending payment.'
            )
            setPaymentLoadingId(null)
          }
        },

        theme: {
          color: '#a8ff3e'
        }
      }

      const razorpay = new window.Razorpay(options)

      razorpay.on('payment.failed', (response) => {
        setPaymentError(
          response.error?.description ||
          'Payment failed. Please try again.'
        )
        setPaymentLoadingId(null)
      })

      razorpay.open()

    } catch (err) {
      console.error('Payment Initiation Error:', err)

      setPaymentError(
        err.response?.data?.message ||
        err.message ||
        'Unable to initiate payment.'
      )

      setPaymentLoadingId(null)
    }
  }


  // TOGGLE NOTIFICATION DROPDOWN
  const handleNotificationToggle = () => {
    setNotificationsOpen(prev => !prev)
  }


  // MARK ONE NOTIFICATION AS READ
  const handleMarkNotificationRead = async (notificationId) => {
    try {
      await api.patch(
        `/notification/markAsRead/${notificationId}`
      )

      setNotifications(prev =>
        prev.map(notification =>
          notification.notificationId === notificationId
            ? { ...notification, isRead: true }
            : notification
        )
      )

      setUnreadCount(prev => Math.max(0, prev - 1))

    } catch (err) {
      console.error('Mark Notification Read Error:', err)

      setNotificationError(
        'Unable to mark notification as read.'
      )
    }
  }


  // MARK ALL NOTIFICATIONS AS READ
  const handleMarkAllNotificationsRead = async () => {
    try {
      await api.patch('/notification/markAllAsRead')

      setNotifications(prev =>
        prev.map(notification => ({
          ...notification,
          isRead: true
        }))
      )

      setUnreadCount(0)
      setNotificationError('')

    } catch (err) {
      console.error('Mark All Notifications Read Error:', err)

      setNotificationError(
        'Unable to mark all notifications as read.'
      )
    }
  }


  // FORMAT DATE
  const formatDate = (date) => {
    if (!date) return 'Date unavailable'

    return new Date(`${date}T00:00:00`).toLocaleDateString('en-IN', {
      day: '2-digit',
      month: 'short',
      year: 'numeric'
    })
  }


  // FORMAT TIME
  const formatTime = (time) => {
    if (!time) return '--'

    const [hours, minutes] = time.split(':')
    const date = new Date()
    date.setHours(Number(hours), Number(minutes), 0, 0)

    return date.toLocaleTimeString('en-IN', {
      hour: '2-digit',
      minute: '2-digit',
      hour12: true
    })
  }


  const getBookingDateTime = (booking) => {
    return new Date(
      `${booking.bookingDate}T${booking.startTime || '00:00:00'}`
    )
  }


  // BOOKING STATISTICS
  const totalBookings = bookings.length

  const activeBookings = bookings.filter(
    booking => booking.bookingStatus === 'BOOKED'
  ).length

  const cancelledBookings = bookings.filter(
    booking => booking.bookingStatus === 'CANCELLED'
  ).length


  // UPCOMING BOOKING
  const upcomingBooking = useMemo(() => {
    return bookings
      .filter(booking => {
        const bookingDateTime = getBookingDateTime(booking)

        return (
          booking.bookingStatus === 'BOOKED' &&
          bookingDateTime >= new Date()
        )
      })
      .sort((a, b) =>
        getBookingDateTime(a) - getBookingDateTime(b)
      )[0] || null
  }, [bookings])


  // RECENT BOOKINGS
  const recentBookings = useMemo(() => {
    return [...bookings]
      .sort((a, b) =>
        getBookingDateTime(b) - getBookingDateTime(a)
      )
      .slice(0, 3)
  }, [bookings])


  const firstName =
    user?.customerName?.trim().split(' ')[0] || 'Player'


  const getSportIcon = (sportType) => {
    const icons = {
      CRICKET: '🏏',
      FOOTBALL: '⚽',
      BADMINTON: '🏸',
      TENNIS: '🎾',
      BASKETBALL: '🏀',
      VOLLEYBALL: '🏐'
    }

    return icons[sportType] || '🏆'
  }


  if (!user) {
    return (
      <div className="tx-dashboard-page">
        <div className="tx-dashboard-empty">
          <h2>Please log in to continue</h2>
          <button onClick={() => navigate('/login')}>
            Go to Login
          </button>
        </div>
      </div>
    )
  }


  const activities = [
    {
      icon: '⚽',
      number: '01',
      title: 'Explore Turfs',
      description: 'Discover your next favourite playing destination.',
      action: 'Find your turf',
      path: '/turfs',
      className: 'explore'
    },
    {
      icon: '▣',
      number: '02',
      title: 'My Bookings',
      description: 'View your reservations and manage your games.',
      action: 'View bookings',
      path: '/my-bookings',
      className: 'bookings'
    },
    {
      icon: '◉',
      number: '03',
      title: 'My Profile',
      description: 'Keep your personal and account details updated.',
      action: 'Manage profile',
      path: '/my-profile',
      className: 'profile'
    }
  ]


  return (
    <div className="tx-dashboard-page">

      {/* NAVBAR */}
      <nav className="tx-dashboard-navbar">

        <button
          className="tx-dashboard-brand"
          onClick={() => navigate('/turfs')}
        >
          Turf<span>X</span>
          <small>PLAY. BOOK. REPEAT.</small>
        </button>

        <div className="tx-dashboard-nav-right">

          {/* NOTIFICATION BELL */}
          <div className="tx-notification-wrapper">

            <button
              type="button"
              className="tx-notification-bell"
              onClick={handleNotificationToggle}
              aria-label={`Notifications: ${unreadCount} unread`}
              aria-expanded={notificationsOpen}
            >
              <span>🔔</span>

              {unreadCount > 0 && (
                <span className="tx-notification-badge">
                  {unreadCount > 99 ? '99+' : unreadCount}
                </span>
              )}
            </button>


            {/* NOTIFICATION DROPDOWN */}
            {notificationsOpen && (
              <div className="tx-notification-dropdown">

                <div className="tx-notification-header">

                  <div>
                    <h3>Notifications</h3>
                    <span>
                      {unreadCount} unread messages
                    </span>
                  </div>

                  {unreadCount > 0 && (
                    <button
                      type="button"
                      onClick={handleMarkAllNotificationsRead}
                    >
                      Mark all read
                    </button>
                  )}

                </div>


                {notificationError && (
                  <p className="tx-notification-error">
                    {notificationError}
                  </p>
                )}


                <div className="tx-notification-list">

                  {notifications.length === 0 ? (
                    <div className="tx-notification-empty">
                      <span>🔕</span>
                      <p>No notifications yet.</p>
                    </div>
                  ) : (

                    notifications.map(notification => (
                      <div
                        key={notification.notificationId}
                        className={`tx-notification-item ${
                          notification.isRead ? 'read' : 'unread'
                        }`}
                      >

                        <div className="tx-notification-content">

                          <strong>{notification.title}</strong>

                          <p>{notification.message}</p>

                          <small>
                            {notification.createdAt
                              ? new Date(
                                  notification.createdAt
                                ).toLocaleString('en-IN')
                              : ''}
                          </small>

                        </div>

                        {!notification.isRead && (
                          <button
                            type="button"
                            className="tx-notification-mark-read"
                            onClick={() =>
                              handleMarkNotificationRead(
                                notification.notificationId
                              )
                            }
                          >
                            Mark read
                          </button>
                        )}

                      </div>
                    ))

                  )}

                </div>

              </div>
            )}

          </div>


          {/* CUSTOMER PROFILE */}
          <div className="tx-dashboard-user">

            <div className="tx-dashboard-user-avatar">
              {user.customerName?.charAt(0).toUpperCase() || 'U'}
            </div>

            <div className="tx-dashboard-user-info">
              <strong>{user.customerName}</strong>
              <span>Customer account</span>
            </div>

          </div>


          {/* LOGOUT */}
          <button
            className="tx-dashboard-logout"
            onClick={logout}
          >
            <span>↗</span> Logout
          </button>

        </div>
      </nav>


      <main className="tx-dashboard-container">

        {/* HERO */}
        <section className="tx-dashboard-hero">

          <div className="tx-dashboard-hero-content">

            <span className="tx-dashboard-eyebrow">
              YOUR TURFX EXPERIENCE
            </span>

            <h1>
              Ready for your next
              <br />
              <span>big game, {firstName}?</span>
            </h1>

            <p>
              Your next game is just a booking away.
              Find the perfect turf, gather your team,
              and get back in the game.
            </p>

            <button
              className="tx-dashboard-primary-btn"
              onClick={() => navigate('/turfs')}
            >
              Explore Turfs <span>→</span>
            </button>

          </div>


          <div className="tx-dashboard-hero-art">

            <div className="tx-dashboard-art-circle">
              <span>⚽</span>
            </div>

            <div className="tx-dashboard-art-tag">
              <span className="tx-dashboard-live-dot"></span>
              YOUR GAME STARTS HERE
            </div>

            <div className="tx-dashboard-art-number">01</div>

          </div>

          <div className="tx-dashboard-hero-decoration"></div>

        </section>


        {/* BOOKING STATISTICS */}
        <section className="tx-dashboard-stats-section">

          <div className="tx-dashboard-section-heading">

            <div>
              <span className="tx-dashboard-section-label">
                YOUR ACTIVITY
              </span>
              <h2>Booking overview</h2>
            </div>

            <button
              className="tx-dashboard-view-all"
              onClick={() => navigate('/my-bookings')}
            >
              View all bookings <span>→</span>
            </button>

          </div>


          {loading ? (

            <div className="tx-dashboard-loading">
              <div className="tx-dashboard-spinner"></div>
              <span>Loading your booking statistics...</span>
            </div>

          ) : error ? (

            <div className="tx-dashboard-error" role="alert">
              <span>!</span>
              {error}
            </div>

          ) : (

            <div className="tx-dashboard-stats-grid">

              <div className="tx-dashboard-stat-card">
                <div className="tx-dashboard-stat-top">
                  <span>Total bookings</span>
                  <div className="tx-dashboard-stat-icon total">▤</div>
                </div>
                <h3>{totalBookings}</h3>
                <p>All your reservations</p>
                <div className="tx-dashboard-stat-line total-line"></div>
              </div>


              <div className="tx-dashboard-stat-card">
                <div className="tx-dashboard-stat-top">
                  <span>Active bookings</span>
                  <div className="tx-dashboard-stat-icon active">✓</div>
                </div>
                <h3>{activeBookings}</h3>
                <p>Currently booked slots</p>
                <div className="tx-dashboard-stat-line active-line"></div>
              </div>


              <div className="tx-dashboard-stat-card">
                <div className="tx-dashboard-stat-top">
                  <span>Cancelled bookings</span>
                  <div className="tx-dashboard-stat-icon cancelled">↶</div>
                </div>
                <h3>{cancelledBookings}</h3>
                <p>Cancelled reservations</p>
                <div className="tx-dashboard-stat-line cancelled-line"></div>
              </div>

            </div>

          )}

        </section>


        {/* PAYMENT FEEDBACK */}
        {!loading && (paymentError || paymentMessage) && (
          <div
            className={paymentError
              ? 'tx-dashboard-payment-feedback error'
              : 'tx-dashboard-payment-feedback success'}
            role="status"
          >
            {paymentError || paymentMessage}
          </div>
        )}


        {/* UPCOMING GAME */}
        {!loading && !error && (
          <section className="tx-dashboard-upcoming-section">

            <div className="tx-dashboard-section-heading">
              <div>
                <span className="tx-dashboard-section-label">
                  WHAT'S NEXT?
                </span>
                <h2>Your upcoming game</h2>
              </div>
            </div>


            {upcomingBooking ? (

              <div className="tx-dashboard-upcoming-card">

                <div className="tx-dashboard-upcoming-sport">
                  <span>
                    {getSportIcon(upcomingBooking.turf?.sportType)}
                  </span>
                  <small>
                    {upcomingBooking.turf?.sportType || 'SPORT'}
                  </small>
                </div>


                <div className="tx-dashboard-upcoming-details">

                  <span className="tx-dashboard-upcoming-label">
                    NEXT MATCH
                  </span>

                  <h3>
                    {upcomingBooking.turf?.turfName || 'Turf booking'}
                  </h3>

                  <p>
                    📍 {upcomingBooking.turf?.location || 'Location unavailable'}
                  </p>

                  <div className="tx-dashboard-upcoming-meta">
                    <span>
                      📅 {formatDate(upcomingBooking.bookingDate)}
                    </span>

                    <span>
                      🕒 {formatTime(upcomingBooking.startTime)}
                      {' - '}
                      {formatTime(upcomingBooking.endTime)}
                    </span>
                  </div>

                </div>


                <div className="tx-dashboard-upcoming-side">

                  <span className="tx-dashboard-upcoming-amount">
                    ₹{Number(upcomingBooking.totalAmount || 0).toLocaleString('en-IN')}
                  </span>

                  <span className={`tx-dashboard-payment-status ${upcomingBooking.paymentStatus?.toLowerCase()}`}>
                    {upcomingBooking.paymentStatus || 'UNKNOWN'}
                  </span>

                  {upcomingBooking.bookingStatus === 'BOOKED' &&
                   upcomingBooking.paymentStatus === 'PENDING' ? (

                    <button
                      className="tx-dashboard-pay-button"
                      onClick={() => handlePayNow(upcomingBooking)}
                      disabled={paymentLoadingId === upcomingBooking.bookingId}
                    >
                      {paymentLoadingId === upcomingBooking.bookingId
                        ? 'PROCESSING...'
                        : 'PAY NOW ↗'}
                    </button>

                  ) : (

                    <button onClick={() => navigate('/my-bookings')}>
                      View booking →
                    </button>

                  )}

                </div>

              </div>

            ) : (

              <div className="tx-dashboard-no-upcoming">
                <span>🏟️</span>
                <h3>No upcoming games yet</h3>
                <p>
                  Your next sporting experience is waiting.
                  Find a turf and book your next game!
                </p>

                <button onClick={() => navigate('/turfs')}>
                  Find a turf →
                </button>
              </div>

            )}

          </section>
        )}


        {/* RECENT BOOKINGS */}
        {!loading && !error && (
          <section className="tx-dashboard-recent-section">

            <div className="tx-dashboard-section-heading">
              <div>
                <span className="tx-dashboard-section-label">
                  YOUR HISTORY
                </span>
                <h2>Recent bookings</h2>
              </div>

              <button
                className="tx-dashboard-view-all"
                onClick={() => navigate('/my-bookings')}
              >
                View all <span>→</span>
              </button>
            </div>


            {recentBookings.length > 0 ? (

              <div className="tx-dashboard-recent-list">

                {recentBookings.map(booking => (

                  <div
                    className="tx-dashboard-recent-card"
                    key={booking.bookingId}
                  >

                    <div className="tx-dashboard-recent-icon">
                      {getSportIcon(booking.turf?.sportType)}
                    </div>


                    <div className="tx-dashboard-recent-info">

                      <h3>
                        {booking.turf?.turfName || 'Turf booking'}
                      </h3>

                      <p>
                        {formatDate(booking.bookingDate)}
                        {' · '}
                        {formatTime(booking.startTime)}
                        {' - '}
                        {formatTime(booking.endTime)}
                      </p>

                      <span>
                        📍 {booking.turf?.location || 'Location unavailable'}
                      </span>

                    </div>


                    <div className="tx-dashboard-recent-status">

                      <span className={`tx-dashboard-booking-status ${booking.bookingStatus?.toLowerCase()}`}>
                        {booking.bookingStatus || 'UNKNOWN'}
                      </span>

                      <span className={`tx-dashboard-payment-status ${booking.paymentStatus?.toLowerCase()}`}>
                        Payment: {booking.paymentStatus || 'UNKNOWN'}
                      </span>

                      {booking.bookingStatus === 'BOOKED' &&
                       booking.paymentStatus === 'PENDING' && (

                        <button
                          className="tx-dashboard-pay-button"
                          onClick={() => handlePayNow(booking)}
                          disabled={paymentLoadingId === booking.bookingId}
                        >
                          {paymentLoadingId === booking.bookingId
                            ? 'PROCESSING...'
                            : 'PAY NOW ↗'}
                        </button>

                      )}

                    </div>


                    <strong className="tx-dashboard-recent-amount">
                      ₹{Number(booking.totalAmount || 0).toLocaleString('en-IN')}
                    </strong>

                  </div>

                ))}

              </div>

            ) : (

              <div className="tx-dashboard-no-upcoming">
                <span>📋</span>
                <h3>No bookings found</h3>
                <p>Your reservations will appear here once you book a turf.</p>
                <button onClick={() => navigate('/turfs')}>
                  Explore turfs →
                </button>
              </div>

            )}

          </section>
        )}


        {/* ACTIVITIES */}
        <section className="tx-dashboard-activities">

          <div className="tx-dashboard-section-heading">
            <div>
              <span className="tx-dashboard-section-label">
                MAKE YOUR MOVE
              </span>
              <h2>Your activities</h2>
              <p>Everything you need for your next sporting experience.</p>
            </div>
          </div>


          <div className="tx-dashboard-activity-grid">

            {activities.map(activity => (

              <button
                key={activity.path}
                className={`tx-dashboard-activity-card ${activity.className}`}
                onClick={() => navigate(activity.path)}
              >

                <div className="tx-dashboard-activity-top">
                  <div className="tx-dashboard-activity-icon">
                    {activity.icon}
                  </div>
                  <span>{activity.number}</span>
                </div>

                <div className="tx-dashboard-activity-content">
                  <h3>{activity.title}</h3>
                  <p>{activity.description}</p>
                </div>

                <div className="tx-dashboard-activity-action">
                  {activity.action} <span>↗</span>
                </div>

              </button>

            ))}

          </div>

        </section>


        {/* BOTTOM BANNER */}
        <section className="tx-dashboard-bottom-banner">

          <div>
            <span>THE GAME IS BETTER TOGETHER</span>
            <h2>Bring your team. We'll find the turf.</h2>
          </div>

          <button onClick={() => navigate('/turfs')}>
            Book your next game <span>→</span>
          </button>

        </section>

      </main>


      {/* FOOTER */}
      <footer className="tx-dashboard-footer">

        <div className="tx-dashboard-footer-brand">
          Turf<span>X</span>
        </div>

        <p>Play more. Book smarter.</p>

        <span>© {new Date().getFullYear()} TurfX</span>

      </footer>

    </div>
  )
}

export default CustomerDashboard
