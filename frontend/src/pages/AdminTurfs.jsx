
import { useEffect, useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import api from '../services/api'
import './AdminTurfs.css'

const initialForm = {
  turfName: '',
  sportType: 'CRICKET',
  location: '',
  weekdayPrice: '',
  weekendPrice: '',
  openingTime: '06:00',
  closingTime: '23:00',
  isActive: true
}

const sportTypes = [
  'CRICKET',
  'FOOTBALL',
  'BADMINTON',
  'TENNIS',
  'BASKETBALL',
  'VOLLEYBALL'
]

const sportImages = {
  CRICKET:
    'https://res.cloudinary.com/dwzmsvp7f/image/upload/f_auto%2Cw_1280/c_crop%2Cg_custom%2Fv1768479958%2Fpeudqp1r4ve0j4xlezwu.jpg',

  FOOTBALL:
    'https://thegardenctr.com/wp-content/uploads/2023/12/Football-fields.jpg',

  BADMINTON:
    'https://static.wixstatic.com/media/259641_5ced974dfaf8486b949207b8cae22f05~mv2.jpg/v1/fit/w_636%2Ch_425%2Cq_90/259641_5ced974dfaf8486b949207b8cae22f05~mv2.jpg',

  TENNIS:
    'https://cdn.tatilsepeti.com/Files/Images/Tesis/05584/1050X700/tsr05584638246087698977959.jpg',

  BASKETBALL:
    'https://ezaal.mn/uploads/middle/ezaal-img-17612018059.jpg',

  VOLLEYBALL:
    'https://d110rlg49p1qix.cloudfront.net/insecure/dpr%3A1/el%3At/f%3Awebp/h%3A400/rt%3Afill/w%3A600/aHR0cHM6Ly9kMWlmOWFwcHFnMXN0bS5jbG91ZGZyb250Lm5ldC9vY2MvdjIvbWVkaWFzL09CSUVLVFktUkVGRVJFTkNZSk5FLVBGTC0yMDIzLTgwLmpwZz9jb250ZXh0PWJXRnpkR1Z5ZkhKdmIzUjhOamt3TVRNd2ZHbHRZV2RsTDJwd1pXZDhZVWRTYTB3eWFHaE9lVGcxVFhwTk0wNVVhek5OZW1zd1QxUmpNRXd3T1VOVFZWWk1Wa1pzWmxWclZrZFNWa3BHVkd0T1dsTnJOVVpZTVVKSFZFWTRlVTFFU1hwWWVtZDNURzF3ZDFwM2ZEWTBZMkZsTnpJeFptUXhPVFV5WmpjNVltUmhOekkwTldGa1kyWTBZVGsyTWpBMlpUbGhZbUZoTkRKbU9UTmpabVZtT0RJM01ETTJOV1k1WWpVelpUTW1KbVpoYkhObEppWXlObVpoWXpObE5XSXdNemM0TkdObFpERXpNekUzWkRnMVptUmpNRFExTmpCaU5qZ3lNbVppWVRabU4zRTFPRFZoT1daaFl6VmlNVFl3TWpRMVpEUXo'
}

function AdminTurfs() {
  const navigate = useNavigate()

  const [turfs, setTurfs] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [search, setSearch] = useState('')
  const [sportFilter, setSportFilter] = useState('ALL')

  const [showForm, setShowForm] = useState(false)
  const [editingId, setEditingId] = useState(null)
  const [formData, setFormData] = useState(initialForm)
  const [saving, setSaving] = useState(false)
  const [formError, setFormError] = useState('')

  const [deleteTarget, setDeleteTarget] = useState(null)
  const [deleting, setDeleting] = useState(false)

  const [refreshKey, setRefreshKey] = useState(0)

  useEffect(() => {
    const controller = new AbortController()

    const loadTurfs = async () => {
      try {
        const response = await api.get('/turf/getAllTurfs', {
          signal: controller.signal
        })

        setTurfs(Array.isArray(response.data) ? response.data : [])
        setError('')
      } catch (err) {
        if (err.code !== 'ERR_CANCELED') {
          console.error('Fetch Turfs Error:', err)
          setError('Unable to load turfs. Please try again.')
        }
      } finally {
        if (!controller.signal.aborted) {
          setLoading(false)
        }
      }
    }

    loadTurfs()

    return () => controller.abort()
  }, [refreshKey])

  const filteredTurfs = useMemo(() => {
    return turfs.filter((turf) => {
      const searchText = search.toLowerCase()

      const matchesSearch =
        (turf.turfName || '').toLowerCase().includes(searchText) ||
        (turf.location || '').toLowerCase().includes(searchText)

      const matchesSport =
        sportFilter === 'ALL' || turf.sportType === sportFilter

      return matchesSearch && matchesSport
    })
  }, [turfs, search, sportFilter])

  const activeCount = turfs.filter((turf) => turf.isActive).length

  const handleInputChange = (event) => {
    const { name, value, type, checked } = event.target

    setFormData((previous) => ({
      ...previous,
      [name]: type === 'checkbox' ? checked : value
    }))
  }

  const openAddForm = () => {
    setEditingId(null)
    setFormData(initialForm)
    setFormError('')
    setShowForm(true)
  }

  const openEditForm = (turf) => {
    setEditingId(turf.turfId)

    setFormData({
      turfName: turf.turfName || '',
      sportType: turf.sportType || 'CRICKET',
      location: turf.location || '',
      weekdayPrice: turf.weekdayPrice ?? '',
      weekendPrice: turf.weekendPrice ?? '',
      openingTime: turf.openingTime?.slice(0, 5) || '06:00',
      closingTime: turf.closingTime?.slice(0, 5) || '23:00',
      isActive: turf.isActive ?? true
    })

    setFormError('')
    setShowForm(true)
  }

  const closeForm = () => {
    if (saving) return

    setShowForm(false)
    setEditingId(null)
    setFormData(initialForm)
    setFormError('')
  }

  const handleSubmit = async (event) => {
    event.preventDefault()
    setFormError('')

    if (
      Number(formData.weekdayPrice) <= 0 ||
      Number(formData.weekendPrice) <= 0
    ) {
      setFormError('Both weekday and weekend prices must be greater than zero.')
      return
    }

    if (formData.closingTime <= formData.openingTime) {
      setFormError('Closing time must be later than opening time.')
      return
    }

    const payload = {
      ...formData,
      weekdayPrice: Number(formData.weekdayPrice),
      weekendPrice: Number(formData.weekendPrice)
    }

    setSaving(true)

    try {
      if (editingId) {
        await api.put(`/turf/updateTurfById/${editingId}`, payload)
      } else {
        await api.post('/turf/addTurf', payload)
      }

      setShowForm(false)
      setEditingId(null)
      setFormData(initialForm)
      setLoading(true)
      setRefreshKey((previous) => previous + 1)
    } catch (err) {
      console.error('Save Turf Error:', err)

      setFormError(
        err.response?.data?.message ||
        'Unable to save turf. Please check the details and try again.'
      )
    } finally {
      setSaving(false)
    }
  }

  const handleDelete = async () => {
    if (!deleteTarget) return

    setDeleting(true)

    try {
      await api.delete(`/turf/deleteTurfById/${deleteTarget.turfId}`)
      setDeleteTarget(null)
      setLoading(true)
      setRefreshKey((previous) => previous + 1)
    } catch (err) {
      console.error('Delete Turf Error:', err)

      setError(
        err.response?.data?.message ||
        'Unable to delete this turf. Please try again.'
      )

      setDeleteTarget(null)
    } finally {
      setDeleting(false)
    }
  }

  const formatPrice = (price) =>
    Number(price || 0).toLocaleString('en-IN', {
      maximumFractionDigits: 2
    })

  const getSportImage = (sport) =>
    sportImages[sport] || sportImages.CRICKET

  return (
    <div className="admin-turfs-page">

      <header className="at-navbar">
        <button
          className="at-brand"
          onClick={() => navigate('/admin/dashboard')}
        >
          Turf<span>X</span>
          <small>ADMIN PANEL</small>
        </button>

        <div className="at-nav-right">
          <span className="at-nav-label">Turf Management</span>

          <button
            className="at-back-button"
            onClick={() => navigate('/admin/dashboard')}
          >
            ← Dashboard
          </button>
        </div>
      </header>

      <main className="at-main">

        <section className="at-heading">
          <div>
            <span className="at-eyebrow">PLATFORM OPERATIONS</span>
            <h1>Manage your venues</h1>
            <p>All your sports facilities, pricing and availability in one place.</p>
          </div>

          <button className="at-add-button" onClick={openAddForm}>
            <span>＋</span> Add New Turf
          </button>
        </section>

        <section className="at-stats">
          <div className="at-stat-card">
            <span className="at-stat-icon">🏟️</span>
            <div>
              <span>Total Venues</span>
              <strong>{turfs.length}</strong>
            </div>
          </div>

          <div className="at-stat-card">
            <span className="at-stat-icon">✓</span>
            <div>
              <span>Active Venues</span>
              <strong>{activeCount}</strong>
            </div>
          </div>

          <div className="at-stat-card">
            <span className="at-stat-icon">⏸</span>
            <div>
              <span>Inactive Venues</span>
              <strong>{turfs.length - activeCount}</strong>
            </div>
          </div>
        </section>

        <section className="at-list-section">

          <div className="at-list-heading">
            <div>
              <span className="at-eyebrow">VENUE DIRECTORY</span>
              <h2>Your sports venues</h2>
              <p>Manage venue details, hourly rates and operating status.</p>
            </div>

            <span className="at-result-count">
              {filteredTurfs.length} RESULTS
            </span>
          </div>

          <div className="at-filters">
            <div className="at-search">
              <span>⌕</span>

              <input
                type="search"
                placeholder="Search turf name or location..."
                value={search}
                onChange={(event) => setSearch(event.target.value)}
              />
            </div>

            <select
              value={sportFilter}
              onChange={(event) => setSportFilter(event.target.value)}
              aria-label="Filter by sport"
            >
              <option value="ALL">All Sports</option>

              {sportTypes.map((sport) => (
                <option value={sport} key={sport}>
                  {sport}
                </option>
              ))}
            </select>
          </div>

          {error && (
            <div className="at-error">
              {error}

              <button
                onClick={() => {
                  setLoading(true)
                  setRefreshKey((previous) => previous + 1)
                }}
              >
                Retry
              </button>
            </div>
          )}

          {loading ? (
            <div className="at-loading">
              <div className="at-spinner"></div>
              <p>Loading your venues...</p>
            </div>
          ) : filteredTurfs.length === 0 ? (
            <div className="at-empty">
              <div>🏟️</div>
              <h3>No turfs found</h3>

              <p>
                {turfs.length === 0
                  ? 'Add your first sports venue to get started.'
                  : 'Try changing your search or sport filter.'}
              </p>

              {turfs.length === 0 && (
                <button className="at-add-button" onClick={openAddForm}>
                  ＋ Add Your First Turf
                </button>
              )}
            </div>
          ) : (
            <div className="at-table-wrap">
              <table className="at-table">
                <thead>
                  <tr>
                    <th>VENUE</th>
                    <th>SPORT</th>
                    <th>PRICING / HOUR</th>
                    <th>OPERATING HOURS</th>
                    <th>STATUS</th>
                    <th>ACTIONS</th>
                  </tr>
                </thead>

                <tbody>
                  {filteredTurfs.map((turf) => (
                    <tr key={turf.turfId}>
                      <td>
                        <div className="at-turf-name">
                          <img
                            className="at-turf-image"
                            src={getSportImage(turf.sportType)}
                            alt={`${turf.sportType} sports venue`}
                            loading="lazy"
                            onError={(event) => {
                              event.currentTarget.src = sportImages.CRICKET
                            }}
                          />

                          <div className="at-turf-info">
                            <strong>{turf.turfName}</strong>
                            <span>⌖ {turf.location}</span>
                          </div>
                        </div>
                      </td>

                      <td>
                        <span className="at-sport-tag">
                          {turf.sportType}
                        </span>
                      </td>

                      <td>
                        <div className="at-prices">
                          <span>
                            Weekday
                            <strong>₹{formatPrice(turf.weekdayPrice)}</strong>
                          </span>

                          <span>
                            Weekend
                            <strong>₹{formatPrice(turf.weekendPrice)}</strong>
                          </span>
                        </div>
                      </td>

                      <td>
                        <span className="at-hours">
                          {turf.openingTime?.slice(0, 5)} – {turf.closingTime?.slice(0, 5)}
                        </span>
                      </td>

                      <td>
                        <span className={`at-status ${turf.isActive ? 'active' : 'inactive'}`}>
                          <span></span>
                          {turf.isActive ? 'Active' : 'Inactive'}
                        </span>
                      </td>

                      <td>
                        <div className="at-actions">
                          <button
                            className="at-edit-button"
                            onClick={() => openEditForm(turf)}
                          >
                            Edit
                          </button>

                          <button
                            className="at-delete-button"
                            onClick={() => setDeleteTarget(turf)}
                          >
                            Delete
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>
      </main>

      <footer className="at-footer">
        <span>© {new Date().getFullYear()} TurfX</span>
        <span>Play More. Book Smarter.</span>
      </footer>

      {showForm && (
        <div
          className="at-modal-backdrop"
          onMouseDown={(event) => {
            if (event.target === event.currentTarget) closeForm()
          }}
        >
          <section
            className="at-modal"
            role="dialog"
            aria-modal="true"
            aria-labelledby="at-form-title"
          >
            <div className="at-modal-heading">
              <div>
                <span className="at-eyebrow">TURF CONFIGURATION</span>

                <h2 id="at-form-title">
                  {editingId ? 'Update venue' : 'Add a new venue'}
                </h2>

                <p>Enter the facility details below.</p>
              </div>

              <button
                className="at-modal-close"
                onClick={closeForm}
                disabled={saving}
                aria-label="Close"
              >
                ×
              </button>
            </div>

            <div className="at-form-image-wrap">
              <img
                className="at-form-image"
                src={getSportImage(formData.sportType)}
                alt={`${formData.sportType} venue preview`}
                onError={(event) => {
                  event.currentTarget.src = sportImages.CRICKET
                }}
              />

              <div className="at-form-image-label">
                <span>VENUE PREVIEW</span>
                <strong>{formData.sportType}</strong>
              </div>
            </div>

            <form onSubmit={handleSubmit}>
              <div className="at-form-grid">

                <label className="at-field at-field-full">
                  Turf Name

                  <input
                    name="turfName"
                    value={formData.turfName}
                    onChange={handleInputChange}
                    minLength="3"
                    maxLength="100"
                    placeholder="e.g. Elite Cricket Arena"
                    required
                  />
                </label>

                <label className="at-field">
                  Sport Type

                  <select
                    name="sportType"
                    value={formData.sportType}
                    onChange={handleInputChange}
                    required
                  >
                    {sportTypes.map((sport) => (
                      <option key={sport} value={sport}>
                        {sport}
                      </option>
                    ))}
                  </select>
                </label>

                <label className="at-field">
                  Location

                  <input
                    name="location"
                    value={formData.location}
                    onChange={handleInputChange}
                    maxLength="200"
                    placeholder="e.g. Gachibowli, Hyderabad"
                    required
                  />
                </label>

                <label className="at-field">
                  Weekday Price (₹ / hour)

                  <input
                    type="number"
                    name="weekdayPrice"
                    value={formData.weekdayPrice}
                    onChange={handleInputChange}
                    min="0.01"
                    step="0.01"
                    placeholder="1200"
                    required
                  />
                </label>

                <label className="at-field">
                  Weekend Price (₹ / hour)

                  <input
                    type="number"
                    name="weekendPrice"
                    value={formData.weekendPrice}
                    onChange={handleInputChange}
                    min="0.01"
                    step="0.01"
                    placeholder="1800"
                    required
                  />
                </label>

                <label className="at-field">
                  Opening Time

                  <input
                    type="time"
                    name="openingTime"
                    value={formData.openingTime}
                    onChange={handleInputChange}
                    required
                  />
                </label>

                <label className="at-field">
                  Closing Time

                  <input
                    type="time"
                    name="closingTime"
                    value={formData.closingTime}
                    onChange={handleInputChange}
                    required
                  />
                </label>

                <label className="at-active-toggle at-field-full">
                  <input
                    type="checkbox"
                    name="isActive"
                    checked={formData.isActive}
                    onChange={handleInputChange}
                  />

                  <span>
                    <strong>Make this turf active</strong>
                    <small>Customers can see and book active turfs.</small>
                  </span>
                </label>
              </div>

              {formError && (
                <div className="at-error">{formError}</div>
              )}

              <div className="at-modal-actions">
                <button
                  type="button"
                  className="at-cancel-button"
                  onClick={closeForm}
                  disabled={saving}
                >
                  Cancel
                </button>

                <button
                  type="submit"
                  className="at-add-button"
                  disabled={saving}
                >
                  {saving
                    ? 'Saving...'
                    : editingId
                      ? 'Save Changes'
                      : 'Add Turf'}
                </button>
              </div>
            </form>
          </section>
        </div>
      )}

      {deleteTarget && (
        <div className="at-modal-backdrop">
          <section className="at-confirm-modal" role="alertdialog" aria-modal="true">
            <div className="at-delete-icon">!</div>

            <h2>Delete this turf?</h2>

            <p>
              Are you sure you want to delete{' '}
              <strong>{deleteTarget.turfName}</strong>?
              This action cannot be undone.
            </p>

            <div className="at-modal-actions">
              <button
                className="at-cancel-button"
                onClick={() => setDeleteTarget(null)}
                disabled={deleting}
              >
                Cancel
              </button>

              <button
                className="at-confirm-delete"
                onClick={handleDelete}
                disabled={deleting}
              >
                {deleting ? 'Deleting...' : 'Yes, Delete'}
              </button>
            </div>
          </section>
        </div>
      )}

    </div>
  )
}

export default AdminTurfs
