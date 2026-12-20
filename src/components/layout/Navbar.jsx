import { useEffect, useState } from 'react';
import { Link, NavLink, useLocation, useNavigate, useSearchParams } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { useCart } from '../../context/CartContext';

export default function Navbar() {
  const { user, isAuthenticated, logout } = useAuth();
  const { itemCount } = useCart();
  const navigate = useNavigate();
  const location = useLocation();
  const [params] = useSearchParams();
  const [open, setOpen] = useState(false);
  const [query, setQuery] = useState(params.get('q') || '');

  // close mobile menu on navigation
  useEffect(() => setOpen(false), [location.pathname, location.search]);

  const submit = (e) => {
    e.preventDefault();
    navigate(`/books${query.trim() ? `?q=${encodeURIComponent(query.trim())}` : ''}`);
  };

  const handleLogout = () => {
    logout();
    navigate('/');
  };

  return (
    <header className="sticky-top shadow-sm">
      <nav className="navbar navbar-expand-lg navbar-dark bg-brand">
        <div className="container">
          <Link className="navbar-brand fw-bold" to="/">
            <i className="bi bi-book-half me-2" />Pageturner
          </Link>

          <div className="d-flex align-items-center gap-2 order-lg-last">
            <Link to="/cart" className="btn btn-outline-light position-relative" aria-label={`Basket, ${itemCount} items`}>
              <i className="bi bi-basket" />
              {itemCount > 0 && (
                <span className="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger">{itemCount}</span>
              )}
            </Link>
            <button
              className="navbar-toggler"
              type="button"
              aria-controls="main-nav"
              aria-expanded={open}
              aria-label="Toggle navigation"
              onClick={() => setOpen((o) => !o)}
            >
              <span className="navbar-toggler-icon" />
            </button>
          </div>

          <div className={`collapse navbar-collapse ${open ? 'show' : ''}`} id="main-nav">
            <ul className="navbar-nav me-auto mb-2 mb-lg-0 ms-lg-3">
              <li className="nav-item"><NavLink className="nav-link" to="/" end>Home</NavLink></li>
              <li className="nav-item"><NavLink className="nav-link" to="/books">Browse</NavLink></li>
              {isAuthenticated && (
                <>
                  <li className="nav-item"><NavLink className="nav-link" to="/orders">My Orders</NavLink></li>
                  <li className="nav-item"><NavLink className="nav-link" to="/buy-again">Buy Again</NavLink></li>
                </>
              )}
            </ul>

            <form className="d-flex me-lg-3 my-2 my-lg-0 flex-grow-1 flex-lg-grow-0" role="search" onSubmit={submit}>
              <input
                className="form-control me-2"
                type="search"
                placeholder="Search title, author…"
                aria-label="Search books"
                value={query}
                onChange={(e) => setQuery(e.target.value)}
              />
              <button className="btn btn-accent" type="submit" aria-label="Search"><i className="bi bi-search" /></button>
            </form>

            <ul className="navbar-nav mb-2 mb-lg-0">
              {isAuthenticated ? (
                <li className="nav-item d-flex align-items-center gap-2 text-light">
                  <span className="badge bg-warning text-dark" title="Gift points balance">
                    <i className="bi bi-gift me-1" />{user.giftPoints.toLocaleString()} pts
                  </span>
                  <span className="small d-none d-xl-inline">Hi, {user.name.split(' ')[0]}</span>
                  <button className="btn btn-sm btn-outline-light" onClick={handleLogout}>Sign out</button>
                </li>
              ) : (
                <>
                  <li className="nav-item"><NavLink className="nav-link" to="/login">Sign in</NavLink></li>
                  <li className="nav-item"><Link className="btn btn-accent btn-sm ms-lg-2" to="/register">Register</Link></li>
                </>
              )}
            </ul>
          </div>
        </div>
      </nav>
    </header>
  );
}
