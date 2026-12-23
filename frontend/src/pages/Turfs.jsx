
import { useEffect, useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import api from '../services/api'
import './Turfs.css'

const fallbackImage =
  'https://images.unsplash.com/photo-1461896836934-ffe607ba8211?auto=format&fit=crop&w=1200&q=85'

const sports = [
  { name: 'ALL', label: 'All sports', icon: '✦' },
  { name: 'CRICKET', label: 'Cricket', icon: '🏏' },
  { name: 'FOOTBALL', label: 'Football', icon: '⚽' },
  { name: 'BADMINTON', label: 'Badminton', icon: '🏸' },
  { name: 'TENNIS', label: 'Tennis', icon: '🎾' },
  { name: 'BASKETBALL', label: 'Basketball', icon: '🏀' },
  { name: 'VOLLEYBALL', label: 'Volleyball', icon: '🏐' }
]

const sportImages = {
  CRICKET:
    'https://images.unsplash.com/photo-1531415074968-036ba1b575da?auto=format&fit=crop&w=1000&q=85',
  FOOTBALL:
    'https://images.unsplash.com/photo-1522778119026-d647f0596c20?auto=format&fit=crop&w=1000&q=85',
  BADMINTON:
    'https://images.unsplash.com/photo-1626224583764-f87db24ac4ea?auto=format&fit=crop&w=1000&q=85',
  TENNIS:
    'https://images.unsplash.com/photo-1554068865-24cecd4e34b8?auto=format&fit=crop&w=1000&q=85',
  BASKETBALL:
    'https://images.unsplash.com/photo-1546519638-68e109498ffc?auto=format&fit=crop&w=1000&q=85',
  VOLLEYBALL:
    'https://images.unsplash.com/photo-1612872087720-bb876e2e67d1?auto=format&fit=crop&w=1000&q=85'
}

function Turfs() {
  const [turfs, setTurfs] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [search, setSearch] = useState('')
  const [selectedSport, setSelectedSport] = useState('ALL')

  const navigate = useNavigate()

  useEffect(() => {
    const fetchTurfs = async () => {
      try {
        const response = await api.get('/turf/getAllTurfs')
        setTurfs(Array.isArray(response.data) ? response.data : [])
      } catch (err) {
        console.error('Turf API Error:', err)
        setError(
          err.response?.data?.message ||
          err.message ||
          'Unable to load turfs.'
        )
      } finally {
        setLoading(false)
      }
    }

    fetchTurfs()
  }, [])

  const filteredTurfs = useMemo(() => {
    const searchValue = search.trim().toLowerCase()

    return turfs.filter((turf) => {
      const matchesSearch =
        (turf.turfName || '').toLowerCase().includes(searchValue) ||
        (turf.location || '').toLowerCase().includes(searchValue)

      const matchesSport =
        selectedSport === 'ALL' || turf.sportType === selectedSport

      return matchesSearch && matchesSport
    })
  }, [turfs, search, selectedSport])

  const activeTurfs = turfs.filter((turf) => turf.isActive).length

  const getSportImage = (sportType) =>
    sportImages[sportType] || fallbackImage

  const getSportLabel = (sportType) =>
    sports.find((sport) => sport.name === sportType)?.label || 'Sports venue'

  const formatPrice = (price) => {
    if (price === null || price === undefined || price === '') return '—'
    return Number(price).toLocaleString('en-IN')
  }

  const handleRetry = async () => {
    setLoading(true)
    setError('')

    try {
      const response = await api.get('/turf/getAllTurfs')
      setTurfs(Array.isArray(response.data) ? response.data : [])
    } catch (err) {
      console.error('Turf API Error:', err)
      setError(
        err.response?.data?.message ||
        err.message ||
        'Unable to load turfs.'
      )
    } finally {
      setLoading(false)
    }
  }

  const clearFilters = () => {
    setSearch('')
    setSelectedSport('ALL')
  }

  return (
    <div className="tx-explore-page">

      {/* NAVIGATION */}
      <nav className="tx-explore-nav">
        <button
          className="tx-explore-logo"
          onClick={() => navigate('/')}
          aria-label="TurfX home"
        >
          TURF<span>X</span>
        </button>

        <div className="tx-explore-nav-right">
          <span className="tx-nav-caption">FIND YOUR NEXT GAME</span>
          <button
            className="tx-home-button"
            onClick={() => navigate('/')}
          >
            <span>←</span> HOME
          </button>
        </div>
      </nav>

      {/* HERO */}
      <section className="tx-explore-hero">
        <div className="tx-hero-image"></div>
        <div className="tx-hero-overlay"></div>

        <div className="tx-explore-hero-content">
          <div className="tx-explore-eyebrow">
            <span className="tx-live-dot"></span>
            YOUR GAME. YOUR GROUND.
          </div>

          <h1>
            FIND YOUR
            <br />
            <span>PLAYING FIELD.</span>
          </h1>

          <p>
            From friendly matches to competitive games,
            discover a place to play, bring your team together
            and make every hour count.
          </p>

          <button
            className="tx-hero-cta"
            onClick={() =>
              document.getElementById('tx-venue-list')?.scrollIntoView({
                behavior: 'smooth'
              })
            }
          >
            EXPLORE VENUES <span>↓</span>
          </button>

          <div className="tx-explore-summary">
            <div>
              <strong>{String(turfs.length).padStart(2, '0')}</strong>
              <span>LISTED VENUES</span>
            </div>

            <div>
              <strong>{String(activeTurfs).padStart(2, '0')}</strong>
              <span>ACTIVE VENUES</span>
            </div>

            <div>
              <strong>06</strong>
              <span>SPORT CATEGORIES</span>
            </div>
          </div>
        </div>

        <div className="tx-hero-side-label">
          PLAY MORE. LIVE MORE.
        </div>

        <div className="tx-hero-bottom-label">
          <span>01 / DISCOVER YOUR NEXT GAME</span>
          <span>SCROLL TO EXPLORE ↓</span>
        </div>
      </section>

      {/* MAIN LISTING */}
      <main className="tx-listing-section" id="tx-venue-list">

        <div className="tx-listing-heading">
          <div>
            <span className="tx-listing-tag">THE TURFX COLLECTION</span>
            <h2>
              FIND YOUR <span>GAME.</span>
            </h2>
          </div>

          <p>
            The right ground makes every game better.
            Explore venues, compare hourly prices and
            choose where your next match happens.
          </p>
        </div>

        {/* SEARCH */}
        <div className="tx-search-panel">
          <div className="tx-search-wrapper">
            <span className="tx-search-icon">⌕</span>

            <input
              type="text"
              aria-label="Search turf by name or location"
              placeholder="Search by venue name or location..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />

            {search && (
              <button
                className="tx-clear-search"
                onClick={() => setSearch('')}
              >
                CLEAR
              </button>
            )}
          </div>

          <div className="tx-search-hint">
            <span className="tx-search-hint-dot"></span>
            FIND A VENUE THAT FITS YOUR GAME
          </div>
        </div>

        {/* SPORT FILTERS */}
        <div className="tx-filter-heading">
          <div>
            <span className="tx-listing-tag">CHOOSE YOUR SPORT</span>
            <h3>WHAT ARE WE PLAYING?</h3>
          </div>

          <span className="tx-filter-count">
            {filteredTurfs.length} RESULTS
          </span>
        </div>

        <div className="tx-sport-filters">
          {sports.map((sport) => (
            <button
              key={sport.name}
              className={selectedSport === sport.name ? 'active' : ''}
              onClick={() => setSelectedSport(sport.name)}
              aria-pressed={selectedSport === sport.name}
            >
              <span className="tx-filter-icon">{sport.icon}</span>
              {sport.label}
            </button>
          ))}
        </div>

        {/* LOADING */}
        {loading && (
          <div className="tx-loading">
            <div className="tx-loader"></div>
            <h3>Finding your playing field</h3>
            <p>Getting the latest venue listings...</p>
          </div>
        )}

        {/* ERROR */}
        {!loading && error && (
          <div className="tx-error">
            <span className="tx-state-icon">!</span>
            <h3>We couldn't load the venues</h3>
            <p>{error}</p>
            <button onClick={handleRetry}>
              TRY AGAIN <span>↗</span>
            </button>
          </div>
        )}

        {/* RESULTS */}
        {!loading && !error && (
          <>
            <div className="tx-results-line">
              <div>
                <span className="tx-results-label">SHOWING</span>
                <strong>{filteredTurfs.length}</strong>
                <span className="tx-results-label">
                  {filteredTurfs.length === 1 ? 'VENUE' : 'VENUES'}
                </span>
              </div>

              <span className="tx-results-note">
                <span></span> TURFX VENUE DIRECTORY
              </span>
            </div>

            {filteredTurfs.length === 0 ? (
              <div className="tx-empty-state">
                <span className="tx-state-icon">⌕</span>
                <h3>No venues found</h3>
                <p>
                  We couldn't find a venue matching your search.
                  Try another name, location or sport.
                </p>
                <button onClick={clearFilters}>
                  CLEAR ALL FILTERS <span>↗</span>
                </button>
              </div>
            ) : (
              <div className="tx-turf-grid">
                {filteredTurfs.map((turf) => (
                  <article className="tx-turf-card" key={turf.turfId}>

                    {/* VENUE IMAGE */}
                    <div className="tx-turf-visual">
                      <img
                        src={getSportImage(turf.sportType)}
                        alt={`${getSportLabel(turf.sportType)} playing facility`}
                        loading="lazy"
                        onError={(e) => {
                          e.currentTarget.onerror = null
                          e.currentTarget.src = fallbackImage
                        }}
                      />

                      <div className="tx-image-shade"></div>

                      <span className="tx-turf-category">
                        {getSportLabel(turf.sportType)}
                      </span>

                      <span
                        className={`tx-turf-status ${
                          turf.isActive ? 'available' : 'inactive'
                        }`}
                      >
                        <span></span>
                        {turf.isActive ? 'ACTIVE' : 'INACTIVE'}
                      </span>

                      <div className="tx-image-bottom">
                        <span>TURFX VENUE</span>
                        <span>#{turf.turfId}</span>
                      </div>
                    </div>

                    {/* VENUE DETAILS */}
                    <div className="tx-turf-details">

                      <div className="tx-turf-title-row">
                        <div>
                          <span className="tx-turf-overline">
                            {getSportLabel(turf.sportType)} FACILITY
                          </span>
                          <h3>{turf.turfName}</h3>
                        </div>
                      </div>

                      <p className="tx-turf-location">
                        <span className="tx-location-icon">⌖</span>
                        {turf.location || 'Location not specified'}
                      </p>

                      <div className="tx-turf-hours">
                        <span>PLAYING HOURS</span>
                        <strong>
                          {turf.openingTime && turf.closingTime
                            ? `${turf.openingTime} – ${turf.closingTime}`
                            : 'Contact for timings'}
                        </strong>
                      </div>

                      <div className="tx-turf-pricing">
                        <div>
                          <span>WEEKDAY</span>
                          <strong>
                            ₹{formatPrice(turf.weekdayPrice)}
                            <small>/hr</small>
                          </strong>
                        </div>

                        <div>
                          <span>WEEKEND</span>
                          <strong>
                            ₹{formatPrice(turf.weekendPrice)}
                            <small>/hr</small>
                          </strong>
                        </div>
                      </div>

                      <button
                        className="tx-book-button"
                        disabled={!turf.isActive}
                        onClick={() =>
                          navigate(`/booking/${turf.turfId}`, {
                            state: { turf }
                          })
                        }
                      >
                        <span>
                          {turf.isActive
                            ? 'VIEW & BOOK VENUE'
                            : 'CURRENTLY INACTIVE'}
                        </span>
                        <span className="tx-book-arrow">↗</span>
                      </button>

                    </div>
                  </article>
                ))}
              </div>
            )}
          </>
        )}
      </main>

      {/* BOTTOM CTA */}
      <section className="tx-listing-cta">
        <div>
          <span>YOUR TEAM IS WAITING</span>
          <h2>MAKE TIME <strong>TO PLAY.</strong></h2>
          <p>Find your ground. Gather your team. Get in the game.</p>
        </div>

        <button
          onClick={() => window.scrollTo({ top: 0, behavior: 'smooth' })}
        >
          BACK TO TOP ↑
        </button>
      </section>

      {/* FOOTER */}
      <footer className="tx-explore-footer">
        <button
          className="tx-explore-logo"
          onClick={() => navigate('/')}
        >
          TURF<span>X</span>
        </button>

        <p>BUILT FOR THE LOVE OF THE GAME.</p>

        <span>© 2026 TURFX. ALL RIGHTS RESERVED.</span>
      </footer>

    </div>
  )
}

export default Turfs
