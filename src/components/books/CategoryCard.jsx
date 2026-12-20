import { Link } from 'react-router-dom';

export default function CategoryCard({ category }) {
  return (
    <Link to={`/books?category=${category.id}`} className="card category-card h-100 text-center text-decoration-none border-0 shadow-sm">
      <div className="card-body">
        <div className="category-icon mx-auto mb-3">
          <i className={`bi ${category.icon}`} />
        </div>
        <h3 className="h6 text-dark mb-1">{category.name}</h3>
        <p className="small text-muted mb-0 d-none d-md-block">{category.description}</p>
      </div>
    </Link>
  );
}
