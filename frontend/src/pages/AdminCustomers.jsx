
import { useEffect, useMemo, useState } from 'react'
import api from '../services/api'
import './AdminCustomers.css'

function AdminCustomers() {
  const [customers, setCustomers] = useState([])
  const [searchTerm, setSearchTerm] = useState('')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [refreshKey, setRefreshKey] = useState(0)

  const [selectedCustomer, setSelectedCustomer] = useState(null)
  const [detailLoading, setDetailLoading] = useState(false)
  const [deletingId, setDeletingId] = useState(null)

  useEffect(() => {
    const controller = new AbortController()

    const loadCustomers = async () => {
      try {
        setError('')
        const response = await api.get('/customer/getAllCustomers', {
          signal: controller.signal,
        })

        setCustomers(Array.isArray(response.data) ? response.data : [])
      } catch (err) {
        if (err.name !== 'CanceledError' && err.code !== 'ERR_CANCELED') {
          setError(
            err.response?.data?.message ||
            'Unable to load customers. Please try again.'
          )
        }
      } finally {
        if (!controller.signal.aborted) {
          setLoading(false)
        }
      }
    }

    loadCustomers()

    return () => controller.abort()
  }, [refreshKey])

  const filteredCustomers = useMemo(() => {
    const term = searchTerm.trim().toLowerCase()

    if (!term) return customers

    return customers.filter((customer) =>
      [
        customer.customerId,
        customer.customerName,
        customer.email,
        customer.phone,
        customer.role,
      ].some((value) => String(value ?? '').toLowerCase().includes(term))
    )
  }, [customers, searchTerm])

  const handleViewCustomer = async (customerId) => {
    setSelectedCustomer(null)
    setDetailLoading(true)

    try {
      const response = await api.get(`/customer/getCustomerById/${customerId}`)
      setSelectedCustomer(response.data)
    } catch (err) {
      alert(
        err.response?.data?.message ||
        'Unable to load customer details.'
      )
    } finally {
      setDetailLoading(false)
    }
  }

  const handleDeleteCustomer = async (customer) => {
    const confirmed = window.confirm(
      `Are you sure you want to delete ${customer.customerName}? This action cannot be undone.`
    )

    if (!confirmed) return

    setDeletingId(customer.customerId)

    try {
      await api.delete(
        `/customer/deleteCustomerById/${customer.customerId}`
      )

      setCustomers((previous) =>
        previous.filter(
          (item) => item.customerId !== customer.customerId
        )
      )

      if (selectedCustomer?.customerId === customer.customerId) {
        setSelectedCustomer(null)
      }
    } catch (err) {
      alert(
        err.response?.data?.message ||
        'Unable to delete this customer.'
      )
    } finally {
      setDeletingId(null)
    }
  }

  const formatDate = (dateValue) => {
    if (!dateValue) return '—'

    const date = new Date(dateValue)

    if (Number.isNaN(date.getTime())) return '—'

    return date.toLocaleString('en-IN', {
      day: '2-digit',
      month: 'short',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    })
  }

  return (
    <main className="admin-customers-page">
      <div className="customers-container">
        <header className="customers-header">
          <div>
            <p className="customers-eyebrow">TURFX ADMINISTRATION</p>
            <h1>Customer Management</h1>
            <p className="customers-subtitle">
              View and manage registered TurfX customers.
            </p>
          </div>

          <button
            className="customers-refresh-btn"
            onClick={() => {
              setLoading(true)
              setRefreshKey((value) => value + 1)
            }}
            disabled={loading}
          >
            <span aria-hidden="true">↻</span>
            Refresh
          </button>
        </header>

        <section className="customers-stats">
          <article className="customer-stat-card">
            <span className="customer-stat-icon">♙</span>
            <div>
              <p>Total Customers</p>
              <h2>{customers.length}</h2>
            </div>
          </article>

          <article className="customer-stat-card">
            <span className="customer-stat-icon">✓</span>
            <div>
              <p>Customer Accounts</p>
              <h2>
                {customers.filter(
                  (customer) => customer.role === 'CUSTOMER'
                ).length}
              </h2>
            </div>
          </article>

          <article className="customer-stat-card">
            <span className="customer-stat-icon">⌕</span>
            <div>
              <p>Search Results</p>
              <h2>{filteredCustomers.length}</h2>
            </div>
          </article>
        </section>

        <section className="customers-table-section">
          <div className="customers-table-heading">
            <div>
              <h2>Registered Customers</h2>
              <p>Customer accounts stored in your TurfX system.</p>
            </div>

            <div className="customers-search">
              <span aria-hidden="true">⌕</span>
              <input
                type="search"
                placeholder="Search name, email, phone or ID..."
                value={searchTerm}
                onChange={(event) => setSearchTerm(event.target.value)}
              />
            </div>
          </div>

          {error && (
            <div className="customers-error">
              <p>{error}</p>
              <button
                onClick={() => {
                  setLoading(true)
                  setRefreshKey((value) => value + 1)
                }}
              >
                Try again
              </button>
            </div>
          )}

          {loading ? (
            <div className="customers-state">
              <div className="customers-spinner" />
              <p>Loading customers...</p>
            </div>
          ) : !error && filteredCustomers.length === 0 ? (
            <div className="customers-state">
              <span className="customers-empty-icon">♙</span>
              <h3>No customers found</h3>
              <p>
                {searchTerm
                  ? 'Try changing your search term.'
                  : 'Registered customers will appear here.'}
              </p>
            </div>
          ) : !error ? (
            <div className="customers-table-wrapper">
              <table className="customers-table">
                <thead>
                  <tr>
                    <th>Customer</th>
                    <th>Contact</th>
                    <th>Role</th>
                    <th>Registered</th>
                    <th>Actions</th>
                  </tr>
                </thead>

                <tbody>
                  {filteredCustomers.map((customer) => (
                    <tr key={customer.customerId}>
                      <td>
                        <div className="customer-identity">
                          <div className="customer-avatar">
                            {customer.customerName
                              ?.charAt(0)
                              ?.toUpperCase() || 'C'}
                          </div>
                          <div>
                            <strong>{customer.customerName}</strong>
                            <span>Customer #{customer.customerId}</span>
                          </div>
                        </div>
                      </td>

                      <td>
                        <div className="customer-contact">
                          <span>{customer.email}</span>
                          <span>{customer.phone}</span>
                        </div>
                      </td>

                      <td>
                        <span className="customer-role">
                          {customer.role || 'CUSTOMER'}
                        </span>
                      </td>

                      <td className="customer-date">
                        {formatDate(customer.createdAt)}
                      </td>

                      <td>
                        <div className="customer-actions">
                          <button
                            className="customer-view-btn"
                            onClick={() =>
                              handleViewCustomer(customer.customerId)
                            }
                          >
                            View
                          </button>

                          <button
                            className="customer-delete-btn"
                            onClick={() =>
                              handleDeleteCustomer(customer)
                            }
                            disabled={deletingId === customer.customerId}
                          >
                            {deletingId === customer.customerId
                              ? 'Deleting...'
                              : 'Delete'}
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          ) : null}

          {!loading && !error && customers.length > 0 && (
            <div className="customers-table-footer">
              Showing {filteredCustomers.length} of {customers.length} customers
            </div>
          )}
        </section>
      </div>

      {(selectedCustomer || detailLoading) && (
        <div
          className="customer-modal-overlay"
          onClick={() => {
            if (!detailLoading) setSelectedCustomer(null)
          }}
        >
          <section
            className="customer-modal"
            role="dialog"
            aria-modal="true"
            aria-labelledby="customer-modal-title"
            onClick={(event) => event.stopPropagation()}
          >
            <div className="customer-modal-header">
              <div>
                <p className="customers-eyebrow">CUSTOMER PROFILE</p>
                <h2 id="customer-modal-title">Customer Details</h2>
              </div>

              <button
                className="customer-modal-close"
                onClick={() => setSelectedCustomer(null)}
                aria-label="Close customer details"
              >
                ×
              </button>
            </div>

            {detailLoading ? (
              <div className="customers-state">
                <div className="customers-spinner" />
                <p>Loading customer details...</p>
              </div>
            ) : selectedCustomer ? (
              <>
                <div className="customer-modal-profile">
                  <div className="customer-modal-avatar">
                    {selectedCustomer.customerName
                      ?.charAt(0)
                      ?.toUpperCase() || 'C'}
                  </div>
                  <h3>{selectedCustomer.customerName}</h3>
                  <span className="customer-role">
                    {selectedCustomer.role || 'CUSTOMER'}
                  </span>
                </div>

                <div className="customer-detail-list">
                  <div>
                    <span>Customer ID</span>
                    <strong>{selectedCustomer.customerId}</strong>
                  </div>
                  <div>
                    <span>Email Address</span>
                    <strong>{selectedCustomer.email}</strong>
                  </div>
                  <div>
                    <span>Phone Number</span>
                    <strong>{selectedCustomer.phone}</strong>
                  </div>
                  <div>
                    <span>Registration Date</span>
                    <strong>{formatDate(selectedCustomer.createdAt)}</strong>
                  </div>
                </div>

                <button
                  className="customer-modal-done"
                  onClick={() => setSelectedCustomer(null)}
                >
                  Close
                </button>
              </>
            ) : null}
          </section>
        </div>
      )}
    </main>
  )
}

export default AdminCustomers
