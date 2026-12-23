
import { useEffect, useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import api from '../services/api'
import './AdminBookings.css'

function AdminBookings() {
  const navigate = useNavigate()

  const [bookings, setBookings] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [search, setSearch] = useState('')
  const [statusFilter, setStatusFilter] = useState('ALL')
  const [paymentFilter, setPaymentFilter] = useState('ALL')
  const [refreshKey, setRefreshKey] = useState(0)
  const [selectedBooking, setSelectedBooking] = useState(null)
  const [cancellingId, setCancellingId] = useState(null)

  // Load all bookings from the backend
  useEffect(() => {
    const controller = new AbortController()

    const loadBookings = async () => {
      try {
        const response = await api.get('/booking/getAllBookings', {
          signal: controller.signal
        })

        setBookings(Array.isArray(response.data) ? response.data : [])
        setError('')
      } catch (err) {
        if (err.code !== 'ERR_CANCELED') {
          console.error('Fetch Bookings Error:', err)
          setError(
            err.response?.status === 403
              ? 'You are not authorized to view bookings.'
              : 'Unable to load bookings. Please try again.'
          )
        }
      } finally {
        if (!controller.signal.aborted) {
          setLoading(false)
        }
      }
    }

    loadBookings()

    return () => controller.abort()
  }, [refreshKey])

  // Search and filter bookings
  const filteredBookings = useMemo(() => {
    return bookings.filter((booking) => {
      const customerName = booking.customer?.customerName || ''
      const customerEmail = booking.customer?.email || ''
      const turfName = booking.turf?.turfName || ''
      const bookingId = String(booking.bookingId || '')

      const searchValue = search.toLowerCase()

      const matchesSearch =
        bookingId.includes(searchValue) ||
        customerName.toLowerCase().includes(searchValue) ||
        customerEmail.toLowerCase().includes(searchValue) ||
        turfName.toLowerCase().includes(searchValue)

      const matchesStatus =
        statusFilter === 'ALL' ||
        booking.bookingStatus === statusFilter

      const matchesPayment =
        paymentFilter === 'ALL' ||
        booking.paymentStatus === paymentFilter

      return matchesSearch && matchesStatus && matchesPayment
    })
  }, [bookings, search, statusFilter, paymentFilter])

  const totalBookings = bookings.length

  const bookedCount = bookings.filter(
    (booking) => booking.bookingStatus === 'BOOKED'
  ).length

  const cancelledCount = bookings.filter(
    (booking) => booking.bookingStatus === 'CANCELLED'
  ).length

  const totalRevenue = bookings
    .filter((booking) => booking.bookingStatus === 'BOOKED')
    .reduce(
      (total, booking) => total + Number(booking.totalAmount || 0),
      0
    )

  const formatDate = (date) => {
    if (!date) return '—'

    return new Date(`${date}T00:00:00`).toLocaleDateString('en-IN', {
      day: '2-digit',
      month: 'short',
      year: 'numeric'
    })
  }

  const formatTime = (time) => {
    if (!time) return '—'

    const [hours, minutes] = time.split(':')
    const date = new Date()
    date.setHours(Number(hours), Number(minutes), 0, 0)

    return date.toLocaleTimeString('en-IN', {
      hour: '2-digit',
      minute: '2-digit',
      hour12: true
    })
  }

  const formatAmount = (amount) => {
    return Number(amount || 0).toLocaleString('en-IN', {
      maximumFractionDigits: 2
    })
  }

  const handleCancelBooking = async (booking) => {
    const confirmed = window.confirm(
      `Are you sure you want to cancel booking #${booking.bookingId}?`
    )

    if (!confirmed) return

    try {
      setCancellingId(booking.bookingId)

      await api.patch(`/booking/cancelBooking/${booking.bookingId}`)

      setSelectedBooking(null)
      setRefreshKey((previous) => previous + 1)
    } catch (err) {
      console.error('Cancel Booking Error:', err)

      window.alert(
        err.response?.data?.message ||
        'Unable to cancel this booking. Please try again.'
      )
    } finally {
      setCancellingId(null)
    }
  }

  const handleRefresh = () => {
    setLoading(true)
    setRefreshKey((previous) => previous + 1)
  }

  return (
    <div className="admin-bookings">

      {/* Navigation */}
      <nav className="bookings-navbar">
        <div
          className="bookings-brand"
          onClick={() => navigate('/admin/dashboard')}
        >
          Turf<span>X</span>
          <small>ADMIN PANEL</small>
        </div>

        <button
          className="bookings-back-btn"
          onClick={() => navigate('/admin/dashboard')}
        >
          ← Dashboard
        </button>
      </nav>

      <main className="bookings-main">

        {/* Page Heading */}
        <section className="bookings-heading">
          <div>
            <span className="bookings-eyebrow">PLATFORM OPERATIONS</span>
            <h1>Booking Management</h1>
            <p>Monitor and manage all customer turf reservations.</p>
          </div>

          <button
            className="bookings-refresh-btn"
            onClick={handleRefresh}
            disabled={loading}
          >
            ↻ Refresh
          </button>
        </section>

        {/* Statistics */}
        <section className="booking-stats-grid">

          <div className="booking-stat-card">
            <span className="booking-stat-icon">📋</span>
            <div>
              <p>Total Bookings</p>
              <h2>{totalBookings}</h2>
            </div>
          </div>

          <div className="booking-stat-card">
            <span className="booking-stat-icon">✓</span>
            <div>
              <p>Active Bookings</p>
              <h2>{bookedCount}</h2>
            </div>
          </div>

          <div className="booking-stat-card">
            <span className="booking-stat-icon">✕</span>
            <div>
              <p>Cancelled Bookings</p>
              <h2>{cancelledCount}</h2>
            </div>
          </div>

          <div className="booking-stat-card">
            <span className="booking-stat-icon">₹</span>
            <div>
              <p>Booked Amount</p>
              <h2>₹{formatAmount(totalRevenue)}</h2>
            </div>
          </div>

        </section>

        {/* Booking Table */}
        <section className="bookings-content">

          <div className="bookings-content-heading">
            <div>
              <h2>All Reservations</h2>
              <p>Review booking details and reservation status.</p>
            </div>

            <span className="bookings-result-count">
              {filteredBookings.length} RESULTS
            </span>
          </div>

          {/* Search and Filters */}
          <div className="bookings-filters">

            <div className="booking-search">
              <span>⌕</span>
              <input
                type="text"
                placeholder="Search booking, customer or turf..."
                value={search}
                onChange={(event) => setSearch(event.target.value)}
              />
            </div>

            <select
              value={statusFilter}
              onChange={(event) => setStatusFilter(event.target.value)}
            >
              <option value="ALL">All Booking Status</option>
              <option value="BOOKED">Booked</option>
              <option value="CANCELLED">Cancelled</option>
            </select>

            <select
              value={paymentFilter}
              onChange={(event) => setPaymentFilter(event.target.value)}
            >
              <option value="ALL">All Payment Status</option>
              <option value="PENDING">Pending</option>
              <option value="PAID">Paid</option>
              <option value="FAILED">Failed</option>
              <option value="REFUNDED">Refunded</option>
            </select>

          </div>

          {/* Loading */}
          {loading && (
            <div className="bookings-message">
              <div className="booking-spinner"></div>
              <p>Loading bookings...</p>
            </div>
          )}

          {/* Error */}
          {!loading && error && (
            <div className="bookings-message booking-error">
              <h3>Unable to load bookings</h3>
              <p>{error}</p>
              <button onClick={handleRefresh}>Try Again</button>
            </div>
          )}

          {/* Empty State */}
          {!loading && !error && filteredBookings.length === 0 && (
            <div className="bookings-message">
              <span className="booking-empty-icon">📭</span>
              <h3>No bookings found</h3>
              <p>
                {bookings.length === 0
                  ? 'There are no bookings registered yet.'
                  : 'Try changing your search or filters.'}
              </p>
            </div>
          )}

          {/* Table */}
          {!loading && !error && filteredBookings.length > 0 && (
            <div className="bookings-table-wrapper">
              <table className="bookings-table">
                <thead>
                  <tr>
                    <th>BOOKING</th>
                    <th>CUSTOMER</th>
                    <th>TURF</th>
                    <th>DATE & TIME</th>
                    <th>AMOUNT</th>
                    <th>STATUS</th>
                    <th>PAYMENT</th>
                    <th>ACTION</th>
                  </tr>
                </thead>

                <tbody>
                  {filteredBookings.map((booking) => (
                    <tr key={booking.bookingId}>

                      <td>
                        <strong className="booking-id">
                          #{booking.bookingId}
                        </strong>
                      </td>

                      <td>
                        <div className="booking-customer">
                          <strong>
                            {booking.customer?.customerName || 'Unknown'}
                          </strong>
                          <span>
                            {booking.customer?.email || '—'}
                          </span>
                        </div>
                      </td>

                      <td>
                        <div className="booking-turf">
                          <strong>
                            {booking.turf?.turfName || 'Unknown Turf'}
                          </strong>
                          <span>
                            {booking.turf?.sportType || '—'}
                          </span>
                        </div>
                      </td>

                      <td>
                        <div className="booking-date-time">
                          <strong>{formatDate(booking.bookingDate)}</strong>
                          <span>
                            {formatTime(booking.startTime)} –{' '}
                            {formatTime(booking.endTime)}
                          </span>
                        </div>
                      </td>

                      <td>
                        <strong className="booking-amount">
                          ₹{formatAmount(booking.totalAmount)}
                        </strong>
                      </td>

                      <td>
                        <span
                          className={`booking-status ${
                            booking.bookingStatus === 'BOOKED'
                              ? 'status-booked'
                              : 'status-cancelled'
                          }`}
                        >
                          {booking.bookingStatus || 'UNKNOWN'}
                        </span>
                      </td>

                      <td>
                        <span
                          className={`payment-status payment-${(
                            booking.paymentStatus || 'UNKNOWN'
                          ).toLowerCase()}`}
                        >
                          {booking.paymentStatus || 'UNKNOWN'}
                        </span>
                      </td>

                      <td>
                        <button
                          className="booking-view-btn"
                          onClick={() => setSelectedBooking(booking)}
                        >
                          View
                        </button>
                      </td>

                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}

        </section>

      </main>

      {/* Booking Details Modal */}
      {selectedBooking && (
        <div
          className="booking-modal-overlay"
          onClick={() => setSelectedBooking(null)}
        >
          <div
            className="booking-modal"
            onClick={(event) => event.stopPropagation()}
          >
            <div className="booking-modal-header">
              <div>
                <span className="bookings-eyebrow">RESERVATION DETAILS</span>
                <h2>Booking #{selectedBooking.bookingId}</h2>
              </div>

              <button
                className="booking-modal-close"
                onClick={() => setSelectedBooking(null)}
              >
                ×
              </button>
            </div>

            <div className="booking-detail-grid">

              <div className="booking-detail-item">
                <span>Customer Name</span>
                <strong>
                  {selectedBooking.customer?.customerName || '—'}
                </strong>
              </div>

              <div className="booking-detail-item">
                <span>Customer Email</span>
                <strong>
                  {selectedBooking.customer?.email || '—'}
                </strong>
              </div>

              <div className="booking-detail-item">
                <span>Turf Name</span>
                <strong>
                  {selectedBooking.turf?.turfName || '—'}
                </strong>
              </div>

              <div className="booking-detail-item">
                <span>Turf Location</span>
                <strong>
                  {selectedBooking.turf?.location || '—'}
                </strong>
              </div>

              <div className="booking-detail-item">
                <span>Booking Date</span>
                <strong>{formatDate(selectedBooking.bookingDate)}</strong>
              </div>

              <div className="booking-detail-item">
                <span>Booking Time</span>
                <strong>
                  {formatTime(selectedBooking.startTime)} –{' '}
                  {formatTime(selectedBooking.endTime)}
                </strong>
              </div>

              <div className="booking-detail-item">
                <span>Total Amount</span>
                <strong>
                  ₹{formatAmount(selectedBooking.totalAmount)}
                </strong>
              </div>

              <div className="booking-detail-item">
                <span>Booking Status</span>
                <strong>{selectedBooking.bookingStatus || '—'}</strong>
              </div>

              <div className="booking-detail-item">
                <span>Payment Status</span>
                <strong>{selectedBooking.paymentStatus || '—'}</strong>
              </div>

              <div className="booking-detail-item">
                <span>Created At</span>
                <strong>
                  {selectedBooking.createdAt
                    ? new Date(selectedBooking.createdAt).toLocaleString('en-IN')
                    : '—'}
                </strong>
              </div>

            </div>

            <div className="booking-modal-footer">
              <button
                className="booking-close-btn"
                onClick={() => setSelectedBooking(null)}
              >
                Close
              </button>

              {selectedBooking.bookingStatus === 'BOOKED' && (
                <button
                  className="booking-cancel-btn"
                  onClick={() => handleCancelBooking(selectedBooking)}
                  disabled={cancellingId === selectedBooking.bookingId}
                >
                  {cancellingId === selectedBooking.bookingId
                    ? 'Cancelling...'
                    : 'Cancel Booking'}
                </button>
              )}
            </div>

          </div>
        </div>
      )}

    </div>
  )
}

export default AdminBookings
