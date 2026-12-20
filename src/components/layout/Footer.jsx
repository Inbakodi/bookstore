import { Link } from 'react-router-dom';
import { useAsync } from '../../hooks/useAsync';
import { catalogService } from '../../services';

export default function Footer() {
  const categories = useAsync(() => catalogService.getCategories(), []).data || [];
  return (
    <footer className="bg-brand text-light mt-5 pt-5 pb-3">
      <div className="container">
        <div className="row g-4">
          <div className="col-md-4">
            <h2 className="h5"><i className="bi bi-book-half me-2" />Pageturner</h2>
            <p className="small text-white-50">Thoughtfully curated books for every reader. Free shipping on orders over $35.</p>
          </div>
          <div className="col-6 col-md-4">
            <h3 className="h6">Shop</h3>
            <ul className="list-unstyled small">
              {categories.slice(0, 4).map((c) => (
                <li key={c.id}><Link className="link-light link-opacity-75" to={`/books?category=${c.id}`}>{c.name}</Link></li>
              ))}
            </ul>
          </div>
          <div className="col-6 col-md-4">
            <h3 className="h6">Account</h3>
            <ul className="list-unstyled small">
              <li><Link className="link-light link-opacity-75" to="/orders">Order history</Link></li>
              <li><Link className="link-light link-opacity-75" to="/buy-again">Buy again</Link></li>
              <li><Link className="link-light link-opacity-75" to="/cart">Basket</Link></li>
            </ul>
          </div>
        </div>
        <hr className="border-secondary" />
        <p className="small text-white-50 text-center mb-0">© {new Date().getFullYear()} Pageturner Books · Demo application using mock data</p>
      </div>
    </footer>
  );
}
