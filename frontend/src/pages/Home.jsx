
import { useContext, useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { AuthContext } from '../context/AuthContext'
import './Home.css'

function Home() {
  const navigate = useNavigate()
  const { user } = useContext(AuthContext)

  const [currentHeroSlide, setCurrentHeroSlide] = useState(0)

  const handleExplore = () => {
    if (user) {
      navigate(user.role === 'ADMIN' ? '/admin/dashboard' : '/turfs')
    } else {
      navigate('/login')
    }
  }

  const sports = [
    {
      name: 'Cricket',
      type: 'CRICKET',
      description: 'Find the perfect pitch for your next match.',
      image: 'https://images.unsplash.com/photo-1531415074968-036ba1b575da?auto=format&fit=crop&w=900&q=85'
    },
    {
      name: 'Football',
      type: 'FOOTBALL',
      description: 'Bring your squad together on the field.',
      image: 'https://images.unsplash.com/photo-1574629810360-7efbbe195018?auto=format&fit=crop&w=900&q=85'
    },
    {
      name: 'Badminton',
      type: 'BADMINTON',
      description: 'Book a court and make every rally count.',
      image: 'https://images.unsplash.com/photo-1626224583764-f87db24ac4ea?auto=format&fit=crop&w=900&q=85'
    },
    {
      name: 'Tennis',
      type: 'TENNIS',
      description: 'Find a court for your next match.',
      image: 'https://images.unsplash.com/photo-1622279457486-62dcc4a431d6?auto=format&fit=crop&w=900&q=85'
    },
    {
      name: 'Basketball',
      type: 'BASKETBALL',
      description: 'Get on the court and play your game.',
      image: 'https://images.unsplash.com/photo-1546519638-68e109498ffc?auto=format&fit=crop&w=900&q=85'
    },
    {
      name: 'Volleyball',
      type: 'VOLLEYBALL',
      description: 'Find a court and get your team together.',
      image: 'https://images.unsplash.com/photo-1592656094267-764a45160876?auto=format&fit=crop&w=900&q=85'
    }
  ]

  // HERO SLIDES
  const heroSlides = sports.map((sport) => ({
    name: sport.name,
    image: sport.image
  }))

  // AUTOMATIC BACKGROUND SLIDESHOW
  useEffect(() => {
    const interval = window.setInterval(() => {
      setCurrentHeroSlide((current) => (current + 1) % heroSlides.length)
    }, 6000)

    return () => window.clearInterval(interval)
  }, [heroSlides.length])

  const benefits = [
    {
      number: '01',
      title: 'Discover venues',
      description: 'Explore sports grounds and courts in one convenient place.'
    },
    {
      number: '02',
      title: 'Choose your time',
      description: 'Check availability and select a slot that works for your team.'
    },
    {
      number: '03',
      title: 'Book your game',
      description: 'Confirm your booking and get ready to play.'
    }
  ]

  return (
    <main className="turf-home">


{/* NAVBAR */}
<nav className="tx-navbar">
  <button
    className="tx-logo"
    onClick={() => navigate('/')}
    aria-label="TurfX home"
  >
    TURF<span>X</span>
  </button>

  <div className="tx-nav-links">
    <a href="#sports">Sports</a>
    <a href="#how-it-works">How it works</a>
    <a href="#why-us">Why TurfX</a>
  </div>

  <div className="tx-nav-actions">
    {user?.role === 'CUSTOMER' && (
      <button
        className="tx-profile-button"
        onClick={() => navigate('/my-profile')}
      >
        <span className="tx-profile-icon">â™™</span>
        My Profile
      </button>
    )}

    <button
      className="tx-nav-button"
      onClick={handleExplore}
    >
      {user
        ? user.role === 'ADMIN'
          ? 'Admin Dashboard'
          : 'Explore venues'
        : 'Sign in'}
      <span>â†—</span>
    </button>
  </div>
</nav>

      {/* HERO */}
      <section className="tx-hero">

        {/* PREVIOUS BACKGROUND IMAGE */}
        <div
          className="tx-hero-image tx-hero-image-previous"
          style={{
            backgroundImage: `url("${
              heroSlides[
                (currentHeroSlide - 1 + heroSlides.length) % heroSlides.length
              ].image
            }")`
          }}
        />

        {/* CURRENT BACKGROUND IMAGE */}
        <div
          key={currentHeroSlide}
          className="tx-hero-image tx-hero-image-current"
          style={{
            backgroundImage: `url("${heroSlides[currentHeroSlide].image}")`
          }}
        />

        {/* DARK OVERLAY */}
        <div className="tx-hero-shade" />

        {/* HERO CONTENT */}
        <div className="tx-hero-content">
          <div className="tx-eyebrow">
            <span className="tx-live-dot" />
            YOUR GAME. YOUR GROUND.
          </div>

          <h1>
            FIND YOUR
            <br />
            GAME.
            <br />
            <span>BOOK YOUR</span>
            <br />
            GROUND.
          </h1>

          <p>
            From a quick game with friends to your weekend tournament,
            discover sports venues and book a slot that works for you.
          </p>

          <div className="tx-hero-actions">
            <button onClick={handleExplore} className="tx-primary-button">
              EXPLORE TURFS <span>â†—</span>
            </button>

            <a href="#sports" className="tx-secondary-button">
              EXPLORE SPORTS <span>â†“</span>
            </a>
          </div>

          <div className="tx-hero-note">
            <span className="tx-note-icon">âŒ–</span>
            <div>
              <strong>YOUR NEXT GAME STARTS HERE</strong>
              <span>Discover venues for the sport you love.</span>
            </div>
          </div>
        </div>

        {/* SLIDE INDICATORS */}
        <div className="tx-hero-slide-indicator">
          <span>{heroSlides[currentHeroSlide].name.toUpperCase()}</span>

          <div className="tx-hero-slide-dots">
            {heroSlides.map((slide, index) => (
              <button
                key={slide.name}
                type="button"
                className={currentHeroSlide === index ? 'active' : ''}
                onClick={() => setCurrentHeroSlide(index)}
                aria-label={`Show ${slide.name} background`}
                aria-pressed={currentHeroSlide === index}
              />
            ))}
          </div>
        </div>

        <div className="tx-hero-caption">
          <span>MADE FOR THE LOVE OF THE GAME</span>
          <span>SCROLL TO EXPLORE â†“</span>
        </div>
      </section>

      {/* INTRO STRIP */}
      <section className="tx-intro-strip">
        <div>
          <span className="tx-intro-label">ONE PLATFORM</span>
          <strong>Different sports.</strong>
        </div>
        <div>
          <span className="tx-intro-label">YOUR SCHEDULE</span>
          <strong>Flexible bookings.</strong>
        </div>
        <div>
          <span className="tx-intro-label">YOUR PEOPLE</span>
          <strong>Better game days.</strong>
        </div>
      </section>

      {/* SPORTS */}
      <section className="tx-sports section-padding" id="sports">
        <div className="tx-section-heading">
          <div>
            <span className="tx-section-tag">FIND YOUR PLAYING FIELD</span>
            <h2>WHAT DO YOU <span>PLAY?</span></h2>
          </div>

          <p>
            Whether it's cricket, football or a quick court session,
            find a place to play and bring your team together.
          </p>
        </div>

        <div className="tx-sports-grid">
          {sports.map((sport) => (
            <button
              className="tx-sport-card"
              key={sport.name}
              onClick={handleExplore}
              type="button"
              aria-label={`Explore ${sport.name} venues`}
            >
              <img
                src={sport.image}
                alt={`${sport.name} sports venue`}
                loading="lazy"
              />

              <span className="tx-sport-overlay" />

              <span className="tx-sport-content">
                <span className="tx-sport-category">PLAY YOUR WAY</span>
                <strong>{sport.name}</strong>
                <span className="tx-sport-description">
                  {sport.description}
                </span>
                <span className="tx-sport-link">
                  EXPLORE VENUES <span>â†—</span>
                </span>
              </span>
            </button>
          ))}
        </div>

        <div className="tx-sports-footer">
          <span>YOUR SPORT. YOUR PEOPLE. YOUR TURF.</span>
          <button onClick={handleExplore}>
            VIEW ALL TURFS <span>â†—</span>
          </button>
        </div>
      </section>

      {/* HOW IT WORKS */}
      <section
        className="tx-how section-padding"
        id="how-it-works"
      >
        <div className="tx-section-heading">
          <div>
            <span className="tx-section-tag">SIMPLE FROM START TO PLAY</span>
            <h2>THREE STEPS TO <span>GAME ON.</span></h2>
          </div>

          <p>
            Finding and booking your next sports venue should be easy.
            Here's how to get started.
          </p>
        </div>

        <div className="tx-benefits-grid">
          {benefits.map((benefit) => (
            <article className="tx-benefit" key={benefit.number}>
              <span className="tx-benefit-number">{benefit.number}</span>
              <div className="tx-benefit-line" />
              <h3>{benefit.title}</h3>
              <p>{benefit.description}</p>
            </article>
          ))}
        </div>
      </section>

      {/* WHY TURFX */}
      <section className="tx-why section-padding" id="why-us">
        <div className="tx-why-image">
          <img
            src="https://images.unsplash.com/photo-1522778119026-d647f0596c20?auto=format&fit=crop&w=1200&q=85"
            alt="Sports ground ready for a game"
            loading="lazy"
          />
          <div className="tx-image-caption">
            <span>MADE FOR EVERY GAME DAY</span>
            <strong>Get out there. Play more.</strong>
          </div>
        </div>

        <div className="tx-why-content">
          <span className="tx-section-tag">THE TURFX EXPERIENCE</span>
          <h2>
            LESS TIME
            <br />
            PLANNING.
            <br />
            <span>MORE TIME</span>
            <br />
            PLAYING.
          </h2>

          <p>
            Your next game shouldn't take hours to organise.
            Explore venues, check available slots and make your
            booking in one place.
          </p>

          <button onClick={handleExplore} className="tx-primary-button">
            FIND A TURF <span>â†—</span>
          </button>
        </div>
      </section>

      {/* FINAL CTA */}
      <section className="tx-final-cta">
        <span className="tx-section-tag">THE NEXT GAME IS YOURS</span>
        <h2>LET'S GET <span>PLAYING.</span></h2>
        <p>Pick your sport. Bring your squad. Find your ground.</p>

        <button onClick={handleExplore} className="tx-primary-button">
          BOOK YOUR TURF <span>â†—</span>
        </button>
      </section>

      {/* FOOTER */}
      <footer className="tx-footer">
        <div className="tx-footer-top">
          <div>
            <button className="tx-logo" onClick={() => navigate('/')}>
              TURF<span>X</span>
            </button>
            <p>Find your ground. Make your game.</p>
          </div>

          <div className="tx-footer-links">
            <a href="#sports">Sports</a>
            <a href="#how-it-works">How it works</a>
            <a href="#why-us">Why TurfX</a>
            <button onClick={handleExplore}>Explore turfs</button>
          </div>
        </div>

        <div className="tx-footer-bottom">
          <span>Â© 2026 TurfX. All rights reserved.</span>
          <span>BUILT FOR THE LOVE OF THE GAME.</span>
        </div>
      </footer>

    </main>
  )
}

export default Home
