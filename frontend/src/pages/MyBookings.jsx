
import { useEffect, useState, useContext, useCallback } from 'react'
import { AuthContext } from '../context/AuthContext'
import api from '../services/api'
import './MyBookings.css'

// Load Razorpay Checkout only when the customer chooses to pay.
const loadRazorpayScript = () => {
  return new Promise((resolve) => {
    if (window.Razorpay) {
      resolve(true)
      return
    }

    const existingScript = document.querySelector(
      'script[src="https://checkout.razorpay.com/v1/checkout.js"]'
    )

    if (existingScript) {
      existingScript.addEventListener('load', () => resolve(true), { once: true })
      existingScript.addEventListener('error', () => resolve(false), { once: true })
      return
    }

    const script = document.createElement('script')
    script.src = 'https://checkout.razorpay.com/v1/checkout.js'
    script.onload = () => resolve(true)
    script.onerror = () => resolve(false)
    document.body.appendChild(script)
  })
}

function MyBookings() {
  const { user } = useContext(AuthContext)

  const [bookings, setBookings] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [cancellingId, setCancellingId] = useState(null)
  const [paymentLoadingId, setPaymentLoadingId] = useState(null)
  const [paymentMessage, setPaymentMessage] = useState('')
  const [paymentError, setPaymentError] = useState('')

  const customerId = user?.customerId

  // Fetch customer bookings
  const fetchBookings = useCallback(async () => {
    if (!customerId) {
      setLoading(false)
      return
    }

    try {
      const response = await api.get(
        `/booking/getBookingsByCustomerId/${customerId}`
      )

      setBookings(Array.isArray(response.data) ? response.data : [])
      setError('')
    } catch (err) {
      console.error('My Bookings API Error:', err)

      setError(
        err.response?.data?.message ||
        'Unable to load your bookings.'
      )
    } finally {
      setLoading(false)
    }
  }, [customerId])

  useEffect(() => {
    const loadBookings = async () => {
      await fetchBookings()
    }

    loadBookings()
  }, [fetchBookings])

  // Check whether the game start time has passed.
  // The backend uses Asia/Kolkata, so use the same timezone here.
  const hasGameStarted = (booking) => {
    if (!booking?.bookingDate || !booking?.startTime) {
      return true
    }

    const gameStart = new Date(
      `${booking.bookingDate}T${booking.startTime}`
    )

    if (Number.isNaN(gameStart.getTime())) {
      return true
    }

    const currentTime = new Date()

    return currentTime >= gameStart
  }

  // Cancel booking
  const cancelBooking = async (bookingId) => {
    const booking = bookings.find(
      item => item.bookingId === bookingId
    )

    if (!booking || hasGameStarted(booking)) {
      window.alert(
        'This booking cannot be cancelled because the game start time has passed.'
      )
      return
    }

    const confirmed = window.confirm(
      'Are you sure you want to cancel this booking?'
    )

    if (!confirmed) return

    try {
      setCancellingId(bookingId)

      await api.patch(`/booking/cancelBooking/${bookingId}`)

      window.alert('Booking cancelled successfully!')

      await fetchBookings()
    } catch (err) {
      console.error('Cancel Booking Error:', err)

      window.alert(
        err.response?.data?.message ||
        'Unable to cancel booking.'
      )
    } finally {
      setCancellingId(null)
    }
  }

  // Pay for an existing booking whose payment is still pending.
  const handlePayNow = async (booking) => {
    if (
      !booking ||
      booking.bookingStatus !== 'BOOKED' ||
      booking.paymentStatus !== 'PENDING'
    ) {
      setPaymentError('This booking is not eligible for payment.')
      setPaymentMessage('')
      return
    }

    if (hasGameStarted(booking)) {
      setPaymentError(
        'Payment deadline has passed. Payment cannot be initiated after the game start time.'
      )
      setPaymentMessage('')
      return
    }

    try {
      setPaymentLoadingId(booking.bookingId)
      setPaymentError('')
      setPaymentMessage('Preparing secure payment...')

      const scriptLoaded = await loadRazorpayScript()

      if (!scriptLoaded || !window.Razorpay) {
        throw new Error('Unable to load Razorpay Checkout. Please try again.')
      }

      const orderResponse = await api.post(
        `/payment/createOrder/${booking.bookingId}`
      )

      const order = orderResponse.data
      const { keyId, razorpayOrderId, amount, currency } = order || {}

      if (!keyId || !razorpayOrderId || amount == null || !currency) {
        throw new Error(
          'The payment order response is incomplete. Please contact support.'
        )
      }

      setPaymentMessage('Complete your payment in the Razorpay window.')

      const options = {
        key: keyId,
        amount,
        currency,
        name: 'TurfX',
        description: `Turf Booking #${booking.bookingId}`,
        order_id: razorpayOrderId,

        handler: async (razorpayResponse) => {
          try {
            setPaymentMessage('Verifying your payment...')

            await api.post('/payment/verifyPayment', {
              razorpayOrderId: razorpayResponse.razorpay_order_id,
              razorpayPaymentId: razorpayResponse.razorpay_payment_id,
              razorpaySignature: razorpayResponse.razorpay_signature
            })

            setPaymentMessage(
              'Payment successful! Your booking payment is confirmed.'
            )
            setPaymentError('')

            await fetchBookings()
          } catch (verificationError) {
            console.error(
              'Payment Verification Error:',
              verificationError
            )

            setPaymentError(
              verificationError.response?.data?.message ||
              'Payment was received by Razorpay, but verification failed. Please contact support before trying again.'
            )

            setPaymentMessage('')
            await fetchBookings()
          } finally {
            setPaymentLoadingId(null)
          }
        },

        modal: {
          ondismiss: () => {
            setPaymentMessage(
              'Payment window closed. Your booking payment is still pending.'
            )
            setPaymentError('')
            setPaymentLoadingId(null)
          }
        },

        theme: {
          color: '#b6f36a'
        }
      }

      const razorpay = new window.Razorpay(options)

      razorpay.on('payment.failed', (response) => {
        console.error('Razorpay Payment Failed:', response.error)

        setPaymentError(
          response.error?.description ||
          'Payment failed. You can try again.'
        )

        setPaymentMessage('')
        setPaymentLoadingId(null)
      })

      razorpay.open()
    } catch (err) {
      console.error('Pay Now Error:', err)

      setPaymentError(
        err.response?.data?.message ||
        err.message ||
        'Unable to start payment. Please try again.'
      )

      setPaymentMessage('')
      setPaymentLoadingId(null)
    }
  }

  // Format date
  const formatDate = (date) => {
    if (!date) return 'N/A'

    const parsedDate = new Date(`${date}T00:00:00`)

    if (Number.isNaN(parsedDate.getTime())) return date

    return parsedDate.toLocaleDateString('en-IN', {
      day: '2-digit',
      month: 'short',
      year: 'numeric'
    })
  }

  // Format time
  const formatTime = (time) => {
    if (!time) return 'N/A'

    const [hours, minutes] = time.split(':')
    const parsedHours = Number(hours)

    if (Number.isNaN(parsedHours)) return time

    const period = parsedHours >= 12 ? 'PM' : 'AM'
    const displayHours = parsedHours % 12 || 12

    return `${displayHours}:${minutes || '00'} ${period}`
  }

  // Format amount
  const formatAmount = (amount) => {
    const value = Number(amount)

    if (Number.isNaN(value)) return '₹0'

    return `₹${value.toLocaleString('en-IN')}`
  }

  // Status styling
  const getBookingStatusClass = (status) => {
    return status === 'BOOKED'
      ? 'tx-status-booked'
      : 'tx-status-cancelled'
  }

  const getPaymentStatusClass = (status) => {
    switch (status) {
      case 'PAID':
        return 'tx-payment-paid'
      case 'PENDING':
        return 'tx-payment-pending'
      case 'FAILED':
        return 'tx-payment-failed'
      case 'REFUNDED':
        return 'tx-payment-refunded'
      default:
        return 'tx-payment-default'
    }
  }

  // Handle missing customer information
  if (!customerId) {
    return (
      <div className="tx-bookings-page">
        <div className="tx-bookings-message">
          <div className="tx-message-icon">!</div>
          <h3>Customer information unavailable</h3>
          <p>Please log in again to view your bookings.</p>
        </div>
      </div>
    )
  }

  const activeBookings = bookings.filter(
    booking => booking.bookingStatus === 'BOOKED'
  ).length

  const cancelledBookings = bookings.filter(
    booking => booking.bookingStatus === 'CANCELLED'
  ).length

  const totalBookings = bookings.length

  const paidBookings = bookings.filter(
    booking => booking.paymentStatus === 'PAID'
  ).length

  const pendingPayments = bookings.filter(
    booking =>
      booking.bookingStatus === 'BOOKED' &&
      booking.paymentStatus === 'PENDING' &&
      !hasGameStarted(booking)
  ).length

  return (
    <div className="tx-bookings-page">

      <div className="tx-bookings-container">

        {/* Page heading */}
        <section className="tx-bookings-header">
          <div>
            <span className="tx-bookings-eyebrow">
              YOUR TURFX ACTIVITY
            </span>

            <h1>
              MY <span>BOOKINGS.</span>
            </h1>

            <p>
              All your games, grounds and booking details in one place.
            </p>
          </div>

          <div className="tx-bookings-header-icon">
            <span>⚽</span>
          </div>
        </section>

        {/* Booking statistics */}
        {!loading && !error && (
          <section className="tx-booking-stats">

            <div className="tx-booking-stat">
              <span className="tx-stat-icon">▣</span>
              <div>
                <span className="tx-stat-label">TOTAL BOOKINGS</span>
                <h3>{totalBookings}</h3>
              </div>
            </div>

            <div className="tx-booking-stat">
              <span className="tx-stat-icon tx-stat-green">✓</span>
              <div>
                <span className="tx-stat-label">ACTIVE BOOKINGS</span>
                <h3>{activeBookings}</h3>
              </div>
            </div>

            <div className="tx-booking-stat">
              <span className="tx-stat-icon tx-stat-muted">↺</span>
              <div>
                <span className="tx-stat-label">CANCELLED</span>
                <h3>{cancelledBookings}</h3>
              </div>
            </div>

            <div className="tx-booking-stat">
              <span className="tx-stat-icon tx-stat-green">₹</span>
              <div>
                <span className="tx-stat-label">PAID BOOKINGS</span>
                <h3>{paidBookings}</h3>
              </div>
            </div>

            <div className="tx-booking-stat">
              <span className="tx-stat-icon tx-stat-pending">◷</span>
              <div>
                <span className="tx-stat-label">PENDING PAYMENTS</span>
                <h3>{pendingPayments}</h3>
              </div>
            </div>

          </section>
        )}

        {/* Section heading */}
        <div className="tx-bookings-section-heading">
          <div>
            <span>BOOKING HISTORY</span>
            <h2>Your reservations</h2>
          </div>

          {!loading && !error && (
            <span className="tx-booking-count">
              {totalBookings} {totalBookings === 1 ? 'BOOKING' : 'BOOKINGS'}
            </span>
          )}
        </div>

        {(paymentMessage || paymentError) && (
          <div
            className={`tx-bookings-payment-feedback ${paymentError ? 'is-error' : 'is-success'}`}
            role="status"
          >
            <span>{paymentError ? '!' : '✓'}</span>
            <p>{paymentError || paymentMessage}</p>
            <button
              type="button"
              onClick={() => {
                setPaymentMessage('')
                setPaymentError('')
              }}
              aria-label="Dismiss payment message"
            >
              ×
            </button>
          </div>
        )}

        {/* Loading */}
        {loading && (
          <div className="tx-bookings-message">
            <div className="tx-loading-spinner"></div>
            <h3>Loading your bookings</h3>
            <p>Getting your game schedule ready...</p>
          </div>
        )}

        {/* Error */}
        {!loading && error && (
          <div className="tx-bookings-message tx-bookings-error">
            <div className="tx-message-icon">!</div>
            <h3>Something went wrong</h3>
            <p>{error}</p>

            <button
              className="tx-retry-button"
              onClick={fetchBookings}
            >
              Try Again
            </button>
          </div>
        )}

        {/* Empty bookings */}
        {!loading && !error && bookings.length === 0 && (
          <div className="tx-bookings-message">
            <div className="tx-empty-icon">⚽</div>
            <h3>No bookings yet</h3>
            <p>
              Your next game is waiting. Explore available turfs and
              book your ground.
            </p>
          </div>
        )}

        {/* Booking cards */}
        {!loading && !error && bookings.length > 0 && (
          <div className="tx-bookings-grid">

            {bookings.map((booking) => {
              const gameStarted = hasGameStarted(booking)

              const canPay =
                booking.bookingStatus === 'BOOKED' &&
                booking.paymentStatus === 'PENDING' &&
                !gameStarted

              const canCancel =
                booking.bookingStatus === 'BOOKED' &&
                !gameStarted

              return (
                <article
                  className="tx-booking-card"
                  key={booking.bookingId}
                >

                  <div className="tx-booking-card-top">
                    <div>
                      <span className="tx-booking-id">
                        BOOKING #{booking.bookingId}
                      </span>

                      <h3>
                        {booking.turf?.turfName || 'Turf'}
                      </h3>

                      <p className="tx-booking-location">
                        <span>⌖</span>
                        {booking.turf?.location || 'Location unavailable'}
                      </p>
                    </div>

                    <span
                      className={`tx-booking-status ${getBookingStatusClass(
                        booking.bookingStatus
                      )}`}
                    >
                      {booking.bookingStatus || 'UNKNOWN'}
                    </span>
                  </div>

                  <div className="tx-booking-divider"></div>

                  <div className="tx-booking-details">

                    <div className="tx-booking-detail">
                      <span className="tx-detail-icon">▦</span>
                      <div>
                        <span>BOOKING DATE</span>
                        <strong>{formatDate(booking.bookingDate)}</strong>
                      </div>
                    </div>

                    <div className="tx-booking-detail">
                      <span className="tx-detail-icon">◷</span>
                      <div>
                        <span>TIME SLOT</span>
                        <strong>
                          {formatTime(booking.startTime)}
                          {' – '}
                          {formatTime(booking.endTime)}
                        </strong>
                      </div>
                    </div>

                    <div className="tx-booking-detail">
                      <span className="tx-detail-icon">₹</span>
                      <div>
                        <span>TOTAL AMOUNT</span>
                        <strong className="tx-booking-amount">
                          {formatAmount(booking.totalAmount)}
                        </strong>
                      </div>
                    </div>

                    <div className="tx-booking-detail">
                      <span className="tx-detail-icon">◉</span>
                      <div>
                        <span>PAYMENT STATUS</span>
                        <strong
                          className={`tx-payment-status ${getPaymentStatusClass(
                            booking.paymentStatus
                          )}`}
                        >
                          {booking.paymentStatus || 'UNKNOWN'}
                        </strong>
                      </div>
                    </div>

                  </div>

                  {booking.bookingStatus === 'BOOKED' && (
                    <div className="tx-booking-card-footer">
                      <span>
                        {gameStarted
                          ? 'Game start time has passed.'
                          : booking.paymentStatus === 'PAID'
                            ? 'Your booking is reserved and paid.'
                            : 'Your ground is reserved.'}
                      </span>

                      <div className="tx-booking-actions">

                        {canPay && (
                          <button
                            type="button"
                            className="tx-booking-pay-button"
                            onClick={() => handlePayNow(booking)}
                            disabled={
                              paymentLoadingId === booking.bookingId ||
                              cancellingId === booking.bookingId
                            }
                          >
                            {paymentLoadingId === booking.bookingId
                              ? 'Processing...'
                              : 'Pay Now'}
                          </button>
                        )}

                        {canCancel && (
                          <button
                            type="button"
                            className="tx-cancel-button"
                            onClick={() => cancelBooking(booking.bookingId)}
                            disabled={
                              cancellingId === booking.bookingId ||
                              paymentLoadingId === booking.bookingId
                            }
                          >
                            {cancellingId === booking.bookingId
                              ? 'Cancelling...'
                              : 'Cancel Booking'}
                          </button>
                        )}

                        {gameStarted && (
                          <span className="tx-booking-deadline-note">
                            Payment and cancellation are closed.
                          </span>
                        )}

                      </div>
                    </div>
                  )}

                  {booking.bookingStatus === 'CANCELLED' && (
                    <div className="tx-booking-cancelled-note">
                      This booking has been cancelled.
                    </div>
                  )}

                </article>
              )
            })}

          </div>
        )}

      </div>
    </div>
  )
}

export default MyBookings
