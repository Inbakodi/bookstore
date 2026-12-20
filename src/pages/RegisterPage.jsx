import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function RegisterPage() {
  const { register } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const from = location.state?.from?.pathname || '/';

  const [form, setForm] = useState({ name: '', email: '', password: '', confirm: '' });
  const [errors, setErrors] = useState({});
  const [serverError, setServerError] = useState('');
  const [busy, setBusy] = useState(false);

  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  const validate = () => {
    const errs = {};
    if (!form.name.trim()) errs.name = 'Enter your name.';
    if (!/^\S+@\S+\.\S+$/.test(form.email)) errs.email = 'Enter a valid email address.';
    if (form.password.length < 8) errs.password = 'Password must be at least 8 characters.';
    if (form.confirm !== form.password) errs.confirm = 'Passwords do not match.';
    return errs;
  };

  const submit = async (e) => {
    e.preventDefault();
    setServerError('');
    const errs = validate();
    setErrors(errs);
    if (Object.keys(errs).length) return;
    setBusy(true);
    try {
      await register(form);
      navigate(from, { replace: true });
    } catch (err) {
      setServerError(err.message);
    } finally {
      setBusy(false);
    }
  };

  const input = (k, label, type = 'text', autoComplete) => (
    <div className="mb-3">
      <label htmlFor={`reg-${k}`} className="form-label">{label}</label>
      <input id={`reg-${k}`} type={type} autoComplete={autoComplete} className={`form-control ${errors[k] ? 'is-invalid' : ''}`} value={form[k]} onChange={set(k)} />
      {errors[k] && <div className="invalid-feedback">{errors[k]}</div>}
    </div>
  );

  return (
    <div className="row justify-content-center">
      <div className="col-md-6 col-lg-5">
        <div className="card border-0 shadow-sm">
          <div className="card-body p-4">
            <h1 className="h3 mb-1">Create your account</h1>
            <p className="text-muted">Get 200 welcome gift points when you join.</p>
            {serverError && <div className="alert alert-danger" role="alert">{serverError}</div>}
            <form onSubmit={submit} noValidate>
              {input('name', 'Full name', 'text', 'name')}
              {input('email', 'Email', 'email', 'email')}
              {input('password', 'Password', 'password', 'new-password')}
              {input('confirm', 'Confirm password', 'password', 'new-password')}
              <button className="btn btn-primary w-100" disabled={busy}>
                {busy && <span className="spinner-border spinner-border-sm me-2" />}Register
              </button>
            </form>
            <p className="mt-3 mb-0 text-center">
              Already registered? <Link to="/login" state={location.state}>Sign in</Link>
            </p>
          </div>
        </div>
      </div>
    </div>
  );
}
