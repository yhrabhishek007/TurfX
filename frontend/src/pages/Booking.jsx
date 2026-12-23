
import { useLocation, useParams, useNavigate } from 'react-router-dom'
import { useState } from 'react'
import api from '../services/api'
import './Booking.css'

function getTodayDate() {
  const today = new Date()
  const year = today.getFullYear()
  const month = String(today.getMonth() + 1).padStart(2, '0')
  const day = String(today.getDate()).padStart(2, '0')

  return `${year}-${month}-${day}`
}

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

function Booking() {
  const { turfId } = useParams()
  const location = useLocation()
  const navigate = useNavigate()

  const turf = location.state?.turf

  const [bookingDate, setBookingDate] = useState('')
  const [startTime, setStartTime] = useState('')
  const [endTime, setEndTime] = useState('')

  const [isAvailable, setIsAvailable] = useState(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [bookingResult, setBookingResult] = useState(null)

  const handleFieldChange = (setter) => (event) => {
    setter(event.target.value)
    setIsAvailable(null)
    setError('')
    setSuccess('')
  }

  const getDuration = () => {
    if (!startTime || !endTime) return 0

    const [startHour, startMinute] = startTime.split(':').map(Number)
    const [endHour, endMinute] = endTime.split(':').map(Number)

    return (endHour * 60 + endMinute) -
      (startHour * 60 + startMinute)
  }

  const duration = getDuration()

  const isWeekend = bookingDate
    ? [0, 6].includes(new Date(`${bookingDate}T00:00:00`).getDay())
    : false

  const hourlyPrice = turf
    ? Number(isWeekend ? turf.weekendPrice : turf.weekdayPrice)
    : 0

  const totalAmount = duration > 0
    ? Math.round((hourlyPrice * duration / 60) * 100) / 100
    : 0

  const formatDuration = () => {
    if (duration <= 0) return 'Not selected'

    const hours = Math.floor(duration / 60)
    const minutes = duration % 60

    return `${hours} hr ${minutes} min`
  }

  // CHECK SLOT AVAILABILITY
  const checkAvailability = async () => {
    setError('')
    setSuccess('')
    setIsAvailable(null)

    if (!bookingDate || !startTime || !endTime) {
      setError('Please select your date, start time and end time.')
      return
    }

    if (bookingDate < getTodayDate()) {
      setError('Please select today or a future date.')
      return
    }

    if (duration <= 0) {
      setError('End time must be later than start time.')
      return
    }

    if (duration < 60) {
      setError('Minimum booking duration is 60 minutes.')
      return
    }

    try {
      setLoading(true)

      const response = await api.get('/booking/checkAvailability', {
        params: {
          turfId,
          bookingDate,
          requestedStart: startTime,
          requestedEnd: endTime
        }
      })

      setIsAvailable(response.data)

      if (response.data) {
        setSuccess('Great! Your selected time slot is available.')
      } else {
        setError('This time slot is already booked. Please choose another.')
      }

    } catch (err) {
      setError(
        err.response?.data?.message ||
        'Unable to check availability.'
      )
    } finally {
      setLoading(false)
    }
  }

  // CREATE BOOKING
  const handleBooking = async (event) => {
    event.preventDefault()

    setError('')
    setSuccess('')

    if (isAvailable !== true) {
      setError('Please check availability before confirming your booking.')
      return
    }

    try {
      setLoading(true)

      const response = await api.post('/booking/createBooking', {
        turfId: Number(turfId),
        bookingDate,
        startTime,
        endTime
      })

      setBookingResult(response.data)
      setSuccess('Your booking has been created successfully!')
      setIsAvailable(null)

    } catch (err) {
      setError(
        err.response?.data?.message ||
        'Unable to create booking.'
      )
    } finally {
      setLoading(false)
    }
  }

  // HANDLE RAZORPAY PAYMENT
  const handlePayment = async () => {
    if (!bookingResult?.bookingId) {
      setError('Please create a booking before making payment.')
      return
    }

    if (bookingResult.paymentStatus === 'PAID') {
      setError('This booking has already been paid.')
      return
    }

    setError('')
    setSuccess('')

    try {
      setLoading(true)

      // STEP 1: CREATE RAZORPAY ORDER
      const orderResponse = await api.post(
        `/payment/createOrder/${bookingResult.bookingId}`
      )

      const {
        keyId,
        razorpayOrderId,
        amount,
        currency
      } = orderResponse.data

      if (!keyId || !razorpayOrderId || !amount || !currency) {
        throw new Error('Invalid payment order details received.')
      }

      // STEP 2: LOAD RAZORPAY CHECKOUT
      const isLoaded = await loadRazorpayScript()

      if (!isLoaded) {
        throw new Error('Unable to load Razorpay Checkout.')
      }

      // STEP 3: CONFIGURE CHECKOUT
      const options = {
        key: keyId,
        amount,
        currency,
        name: 'TurfX',
        description: `Turf Booking #${bookingResult.bookingId}`,
        order_id: razorpayOrderId,

        handler: async (response) => {
          try {
            setLoading(true)
            setError('')

            // STEP 4: VERIFY PAYMENT WITH BACKEND
            await api.post('/payment/verifyPayment', {
              razorpayOrderId: response.razorpay_order_id,
              razorpayPaymentId: response.razorpay_payment_id,
              razorpaySignature: response.razorpay_signature
            })

            // STEP 5: UPDATE PAYMENT STATUS
            setBookingResult((previous) => ({
              ...previous,
              paymentStatus: 'PAID'
            }))

            setSuccess('Payment completed and verified successfully!')

          } catch (err) {
            setError(
              err.response?.data?.message ||
              'Payment verification failed. Please contact support.'
            )
          } finally {
            setLoading(false)
          }
        },

        modal: {
          ondismiss: () => {
            setSuccess('Payment window closed. Your booking is still pending payment.')
          }
        },

        theme: {
          color: '#a8ff3e'
        }
      }

      // STEP 6: OPEN CHECKOUT
      const razorpay = new window.Razorpay(options)

      razorpay.on('payment.failed', (response) => {
        setError(
          response.error?.description ||
          'Payment failed. Please try again.'
        )
      })

      razorpay.open()

    } catch (err) {
      setError(
        err.response?.data?.message ||
        err.message ||
        'Unable to initiate payment.'
      )
    } finally {
      setLoading(false)
    }
  }

  // TURF DETAILS FALLBACK
  if (!turf) {
    return (
      <div className="tx-booking-page">
        <div className="tx-booking-missing">
          <span>🏟️</span>
          <h2>Turf details unavailable</h2>
          <p>Please return to Explore Turfs and select your venue again.</p>
          <button onClick={() => navigate('/turfs')}>
            EXPLORE TURFS ↗
          </button>
        </div>
      </div>
    )
  }

  return (
    <div className="tx-booking-page">

      {/* NAVBAR */}
      <nav className="tx-booking-nav">
        <div className="tx-booking-logo" onClick={() => navigate('/')}>
          TURF<span>X</span>
        </div>

        <button onClick={() => navigate('/turfs')}>
          ← EXPLORE TURFS
        </button>
      </nav>

      {/* HERO */}
      <section className="tx-booking-hero">
        <span className="tx-booking-eyebrow">
          YOUR NEXT GAME STARTS HERE
        </span>

        <h1>
          RESERVE YOUR
          <br />
          <span>PLAYING TIME.</span>
        </h1>

        <p>Choose your preferred slot. We'll take care of the rest.</p>
      </section>

      <main className="tx-booking-container">

        {bookingResult ? (

          /* BOOKING SUCCESS SCREEN */
          <div className="tx-booking-success">

            <div className="tx-success-icon">✓</div>

            <span className="tx-booking-eyebrow">BOOKING COMPLETE</span>

            <h2>YOU'RE <span>IN!</span></h2>

            <p>Your booking has been created successfully.</p>

            <div className="tx-confirmation-card">

              <div className="tx-confirmation-top">
                <span>BOOKING CONFIRMATION</span>

                <span className="tx-confirmed-badge">
                  {bookingResult.bookingStatus}
                </span>
              </div>

              <h3>{turf.turfName}</h3>

              <p>{turf.location}</p>

              <div className="tx-confirmation-grid">

                <div>
                  <span>BOOKING ID</span>
                  <strong>{bookingResult.bookingId}</strong>
                </div>

                <div>
                  <span>DATE</span>
                  <strong>{bookingDate}</strong>
                </div>

                <div>
                  <span>TIME</span>
                  <strong>{startTime} – {endTime}</strong>
                </div>

                <div>
                  <span>DURATION</span>
                  <strong>{formatDuration()}</strong>
                </div>

              </div>

              <div className="tx-confirmation-total">
                <span>BOOKING AMOUNT</span>
                <strong>
                  ₹{Number(bookingResult.totalAmount ?? 0).toFixed(2)}
                </strong>
              </div>

              <p className="tx-payment-note">
                Payment status: {bookingResult.paymentStatus || 'PENDING'}
              </p>

            </div>

            {error && (
              <div className="tx-booking-message tx-message-error">
                {error}
              </div>
            )}

            {success && (
              <div className="tx-booking-message tx-message-success">
                {success}
              </div>
            )}

            <div className="tx-success-actions">

              {bookingResult.paymentStatus !== 'PAID' && (
                <button
                  onClick={handlePayment}
                  disabled={loading}
                >
                  {loading ? 'PROCESSING...' : 'PAY NOW ↗'}
                </button>
              )}

              {bookingResult.paymentStatus === 'PAID' && (
                <button disabled>
                  PAYMENT SUCCESSFUL ✓
                </button>
              )}

              <button
                className="tx-success-secondary"
                onClick={() => navigate('/my-bookings')}
              >
                VIEW MY BOOKINGS
              </button>

              <button
                className="tx-success-secondary"
                onClick={() => navigate('/turfs')}
              >
                EXPLORE MORE TURFS
              </button>

            </div>

          </div>

        ) : (

          <>
            <div className="tx-booking-heading">
              <div>
                <span className="tx-booking-eyebrow">BOOKING EXPERIENCE</span>
                <h2>MAKE IT <span>HAPPEN.</span></h2>
              </div>

              <span className="tx-booking-step">01 — 02</span>
            </div>

            <div className="tx-booking-layout">

              {/* TURF INFORMATION */}
              <aside className="tx-booking-venue">

                <div className="tx-venue-visual">
                  <span>🏟️</span>
                  <div>
                    <span>YOUR SELECTED VENUE</span>
                    <strong>{turf.sportType}</strong>
                  </div>
                </div>

                <div className="tx-venue-details">
                  <span className="tx-booking-eyebrow">THE VENUE</span>

                  <h3>{turf.turfName}</h3>

                  <p className="tx-venue-location">
                    <span>⌖</span> {turf.location}
                  </p>

                  <div className="tx-venue-divider"></div>

                  <h4>Hourly Pricing</h4>

                  <div className="tx-price-row">
                    <span>Weekday</span>
                    <strong>₹{turf.weekdayPrice}<small>/hr</small></strong>
                  </div>

                  <div className="tx-price-row">
                    <span>Weekend</span>
                    <strong>₹{turf.weekendPrice}<small>/hr</small></strong>
                  </div>

                  <div className="tx-venue-note">
                    <span>✦</span>
                    Minimum booking duration is 1 hour.
                  </div>
                </div>

              </aside>

              {/* BOOKING FORM */}
              <section className="tx-booking-form-card">

                <div className="tx-form-heading">
                  <div>
                    <span className="tx-booking-eyebrow">STEP 01</span>
                    <h3>Choose Your Slot</h3>
                  </div>

                  <span>BOOK YOUR GAME</span>
                </div>

                <form onSubmit={handleBooking}>

                  <div className="tx-form-group">
                    <label>BOOKING DATE</label>

                    <input
                      type="date"
                      min={getTodayDate()}
                      value={bookingDate}
                      onChange={handleFieldChange(setBookingDate)}
                      required
                    />
                  </div>

                  <div className="tx-time-fields">

                    <div className="tx-form-group">
                      <label>START TIME</label>

                      <input
                        type="time"
                        value={startTime}
                        onChange={handleFieldChange(setStartTime)}
                        required
                      />
                    </div>

                    <div className="tx-form-group">
                      <label>END TIME</label>

                      <input
                        type="time"
                        value={endTime}
                        onChange={handleFieldChange(setEndTime)}
                        required
                      />
                    </div>

                  </div>

                  <div className="tx-booking-summary">

                    <span className="tx-booking-eyebrow">
                      YOUR BOOKING SUMMARY
                    </span>

                    <div className="tx-summary-row">
                      <span>Selected Date</span>
                      <strong>{bookingDate || 'Not selected'}</strong>
                    </div>

                    <div className="tx-summary-row">
                      <span>Duration</span>
                      <strong>{formatDuration()}</strong>
                    </div>

                    <div className="tx-summary-row">
                      <span>Hourly Rate</span>
                      <strong>₹{hourlyPrice}</strong>
                    </div>

                    <div className="tx-summary-total">
                      <span>ESTIMATED TOTAL</span>
                      <strong>₹{totalAmount.toFixed(2)}</strong>
                    </div>

                  </div>

                  {error && (
                    <div className="tx-booking-message tx-message-error">
                      <span>!</span> {error}
                    </div>
                  )}

                  {success && (
                    <div className="tx-booking-message tx-message-success">
                      <span>✓</span> {success}
                    </div>
                  )}

                  <button
                    type="button"
                    className="tx-check-button"
                    onClick={checkAvailability}
                    disabled={loading}
                  >
                    {loading ? 'PLEASE WAIT...' : 'CHECK SLOT AVAILABILITY'}
                    <span>⌕</span>
                  </button>

                  <button
                    type="submit"
                    className="tx-confirm-button"
                    disabled={loading || isAvailable !== true}
                  >
                    CONFIRM MY BOOKING
                    <span>↗</span>
                  </button>

                  <p className="tx-booking-disclaimer">
                    Your slot must be available before you can confirm.
                  </p>

                </form>

              </section>

            </div>
          </>

        )}

      </main>

      <footer className="tx-booking-footer">
        <div className="tx-booking-logo">
          TURF<span>X</span>
        </div>
        <span>BUILT FOR THE LOVE OF THE GAME.</span>
      </footer>

    </div>
  )
}

export default Booking
