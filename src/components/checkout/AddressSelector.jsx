import { useState } from 'react';

const EMPTY = { label: '', fullName: '', line1: '', city: '', state: '', postalCode: '', country: 'USA', phone: '' };

function AddressForm({ onSave, onCancel }) {
  const [form, setForm] = useState(EMPTY);
  const [errors, setErrors] = useState({});
  const set = (k) => (e) => setForm((f) => ({ ...f, [k]: e.target.value }));

  const submit = (e) => {
    e.preventDefault();
    const errs = {};
    ['fullName', 'line1', 'city', 'state', 'postalCode'].forEach((k) => {
      if (!form[k].trim()) errs[k] = 'Required';
    });
    setErrors(errs);
    if (Object.keys(errs).length) return;
    onSave({ ...form, label: form.label.trim() || 'Address', id: `a${Date.now()}` });
  };

  const field = (k, label, props = {}) => (
    <div className={props.col || 'col-12'}>
      <label className="form-label small mb-1" htmlFor={`addr-${k}`}>{label}</label>
      <input id={`addr-${k}`} className={`form-control form-control-sm ${errors[k] ? 'is-invalid' : ''}`} value={form[k]} onChange={set(k)} {...props.input} />
      {errors[k] && <div className="invalid-feedback">{errors[k]}</div>}
    </div>
  );

  return (
    <form className="border rounded p-3 mt-3 bg-light" onSubmit={submit} noValidate>
      <div className="row g-2">
        {field('label', 'Label (e.g. Home)', { col: 'col-md-6' })}
        {field('fullName', 'Full name', { col: 'col-md-6', input: { autoComplete: 'name' } })}
        {field('line1', 'Street address', { input: { autoComplete: 'address-line1' } })}
        {field('city', 'City', { col: 'col-md-4', input: { autoComplete: 'address-level2' } })}
        {field('state', 'State', { col: 'col-6 col-md-4', input: { autoComplete: 'address-level1' } })}
        {field('postalCode', 'Postal code', { col: 'col-6 col-md-4', input: { autoComplete: 'postal-code' } })}
        {field('phone', 'Phone (optional)', { input: { autoComplete: 'tel' } })}
      </div>
      <div className="mt-3 d-flex gap-2">
        <button className="btn btn-primary btn-sm" type="submit">Save address</button>
        <button className="btn btn-outline-secondary btn-sm" type="button" onClick={onCancel}>Cancel</button>
      </div>
    </form>
  );
}

/** Radio-style delivery address chooser with inline "add new address". */
export default function AddressSelector({ addresses, selectedId, onSelect, onAdd }) {
  const [adding, setAdding] = useState(false);

  return (
    <div>
      {addresses.length === 0 && !adding && <p className="text-muted">You have no saved addresses yet.</p>}
      <div className="row g-3">
        {addresses.map((a) => (
          <div className="col-md-6" key={a.id}>
            <label className={`card address-card h-100 ${selectedId === a.id ? 'selected' : ''}`} htmlFor={`addr-opt-${a.id}`}>
              <div className="card-body">
                <div className="form-check">
                  <input className="form-check-input" type="radio" name="address" id={`addr-opt-${a.id}`} checked={selectedId === a.id} onChange={() => onSelect(a.id)} />
                  <span className="fw-semibold">{a.label}</span>
                </div>
                <address className="small mb-0 mt-1 text-muted">
                  {a.fullName}<br />
                  {a.line1}<br />
                  {a.city}, {a.state} {a.postalCode}<br />
                  {a.country}
                  {a.phone && <><br />{a.phone}</>}
                </address>
              </div>
            </label>
          </div>
        ))}
      </div>
      {adding ? (
        <AddressForm
          onCancel={() => setAdding(false)}
          onSave={async (addr) => {
            await onAdd(addr);
            setAdding(false);
          }}
        />
      ) : (
        <button className="btn btn-outline-primary btn-sm mt-3" type="button" onClick={() => setAdding(true)}>
          <i className="bi bi-plus-lg me-1" />Add new address
        </button>
      )}
    </div>
  );
}
