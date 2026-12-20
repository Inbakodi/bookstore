import { useAsync } from '../../hooks/useAsync';
import { catalogService } from '../../services';

const toggle = (list, value) => (list.includes(value) ? list.filter((v) => v !== value) : [...list, value]);

/** Controlled filter panel: `filters` + `onChange(nextFilters)` + `onReset()`. */
export default function FilterPanel({ filters, onChange, onReset }) {
  const categories = useAsync(() => catalogService.getCategories(), []).data || [];
  const brands = useAsync(() => catalogService.getBrands(), []).data || [];
  const set = (patch) => onChange({ ...filters, ...patch });

  return (
    <div className="card border-0 shadow-sm">
      <div className="card-body">
        <div className="d-flex justify-content-between align-items-center mb-3">
          <h2 className="h6 mb-0">Filters</h2>
          <button className="btn btn-link btn-sm p-0" onClick={onReset}>Clear all</button>
        </div>

        <fieldset className="mb-3">
          <legend className="h6 small text-uppercase text-muted">Category</legend>
          {categories.map((c) => (
            <div className="form-check" key={c.id}>
              <input className="form-check-input" type="checkbox" id={`cat-${c.id}`} checked={filters.category.includes(c.id)} onChange={() => set({ category: toggle(filters.category, c.id) })} />
              <label className="form-check-label" htmlFor={`cat-${c.id}`}>{c.name}</label>
            </div>
          ))}
        </fieldset>

        <fieldset className="mb-3">
          <legend className="h6 small text-uppercase text-muted">Brand (publisher)</legend>
          {brands.map((b) => (
            <div className="form-check" key={b}>
              <input className="form-check-input" type="checkbox" id={`brand-${b}`} checked={filters.brand.includes(b)} onChange={() => set({ brand: toggle(filters.brand, b) })} />
              <label className="form-check-label" htmlFor={`brand-${b}`}>{b}</label>
            </div>
          ))}
        </fieldset>

        <fieldset className="mb-3">
          <legend className="h6 small text-uppercase text-muted">Price</legend>
          <div className="d-flex gap-2">
            <input type="number" min="0" className="form-control form-control-sm" placeholder="Min" aria-label="Minimum price" value={filters.minPrice} onChange={(e) => set({ minPrice: e.target.value })} />
            <input type="number" min="0" className="form-control form-control-sm" placeholder="Max" aria-label="Maximum price" value={filters.maxPrice} onChange={(e) => set({ maxPrice: e.target.value })} />
          </div>
        </fieldset>

        <fieldset>
          <legend className="h6 small text-uppercase text-muted">Minimum rating</legend>
          <select className="form-select form-select-sm" aria-label="Minimum rating" value={filters.minRating} onChange={(e) => set({ minRating: Number(e.target.value) })}>
            <option value={0}>Any rating</option>
            <option value={4}>4 stars &amp; up</option>
            <option value={4.5}>4.5 stars &amp; up</option>
          </select>
        </fieldset>
      </div>
    </div>
  );
}
