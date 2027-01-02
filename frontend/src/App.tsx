// WHAT: E-commerce UI — product catalogue, search, create and stock.
// WHY: Shows the full product-service flow end to end for demo/review.
// HOW: Local React state only; every action calls productsApi, then
//      reloads the list so stock/active state matches the backend.
import { FormEvent, useCallback, useEffect, useState } from 'react';
import { Product, productsApi, authApi, AuthUser } from './api';

const emptyForm = {
  sku: '', name: '', category: '', priceAmount: '', currency: 'INR', stockQuantity: 0,
};

export default function App() {
  const [products, setProducts] = useState<Product[]>([]);
  const [keyword, setKeyword] = useState('');
  const [category, setCategory] = useState('');
  const [onlyActive, setOnlyActive] = useState(true);
  const [form, setForm] = useState(emptyForm);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');
  const [loading, setLoading] = useState(false);
  // Login state: restored from localStorage so refresh keeps you logged in.
  const [user, setUser] = useState<AuthUser | null>(() => { try { return JSON.parse(localStorage.getItem('user') || 'null'); } catch { return null; } });
  const [authForm, setAuthForm] = useState({ name: '', email: 'demo@shop.in', password: 'Demo@123' });
  const [isRegister, setIsRegister] = useState(false);
  async function onAuth(event: FormEvent) { event.preventDefault(); setError(''); setNotice('');
    try { const u = isRegister ? await authApi.register(authForm.name, authForm.email, authForm.password)
                               : await authApi.login(authForm.email, authForm.password);
      localStorage.setItem('token', u.token); localStorage.setItem('user', JSON.stringify(u));
      setUser(u); setNotice(`Welcome ${u.name}`); }
    catch (e) { setError(e instanceof Error ? e.message : 'Login failed'); } }
  function logout() { localStorage.removeItem('token'); localStorage.removeItem('user'); setUser(null); setNotice('Logged out.'); }

  const load = useCallback(async () => {
    setLoading(true); setError('');
    try { setProducts(await productsApi.search(keyword, category, onlyActive)); }
    catch (e) { setError(e instanceof Error ? e.message : 'Could not load products'); }
    finally { setLoading(false); }
  }, [keyword, category, onlyActive]);

  useEffect(() => { void load(); }, [load]);

  async function onCreate(event: FormEvent) {
    event.preventDefault(); if (!user) { setError('Please login first'); return; } setError(''); setNotice('');
    try {
      await productsApi.create(form);
      setForm(emptyForm); setNotice('Product created.'); await load();
    } catch (e) { setError(e instanceof Error ? e.message : 'Create failed'); }
  }

  async function act(action: () => Promise<Product>, done: string) {
    setError(''); setNotice('');
    if (!user) { setError('Please login first'); return; } try { await action(); setNotice(done); await load(); }
    catch (e) { setError(e instanceof Error ? e.message : 'Action failed'); }
  }

  return (
    <main className="page">
      <header>
        <h1>E-commerce Store</h1>
        <p>Product catalogue powered by product-service.</p>
      </header>

      {error && <p className="banner error">{error}</p>}
      {notice && <p className="banner ok">{notice}</p>}


      <section className="card">
        {user ? (<div className="row between"><p>👤 Logged in as <b>{user.name}</b> ({user.email})</p>
          <button onClick={logout}>Logout</button></div>)
        : (<><h2>{isRegister ? 'Register' : 'Login'}</h2>
          <p className="muted">Demo login prefilled — just click Login. Or register your own account.</p>
          <form onSubmit={onAuth} className="form">
            {isRegister && <input required placeholder="Name" value={authForm.name} onChange={(e) => setAuthForm({ ...authForm, name: e.target.value })} />}
            <input required type="email" placeholder="Email" value={authForm.email} onChange={(e) => setAuthForm({ ...authForm, email: e.target.value })} />
            <input required type="password" placeholder="Password" value={authForm.password} onChange={(e) => setAuthForm({ ...authForm, password: e.target.value })} />
            <button type="submit">{isRegister ? 'Register' : 'Login'}</button>
          </form>
          <button onClick={() => setIsRegister(!isRegister)}>{isRegister ? 'Already have account? Login' : 'New user? Register'}</button></>)}
      </section>

      <section className="card">
        <h2>Search products</h2>
        <div className="row">
          <input placeholder="Keyword" value={keyword}
            onChange={(e) => setKeyword(e.target.value)} />
          <input placeholder="Category" value={category}
            onChange={(e) => setCategory(e.target.value)} />
          <label className="check">
            <input type="checkbox" checked={onlyActive}
              onChange={(e) => setOnlyActive(e.target.checked)} /> Active only
          </label>
        </div>
      </section>

      <section>
        <h2>{loading ? 'Loading…' : `${products.length} product(s)`}</h2>
        {products.length === 0 && !loading && (
          <p className="muted">No products yet. Create one below, or check product-service is running.</p>
        )}
        <div className="grid">
          {products.map((p) => (
            <article className="card" key={p.id}>
              <div className="row between">
                <h3>{p.name}</h3>
                <span className={p.inStock ? 'badge open' : 'badge closed'}>
                  {p.inStock ? 'In stock' : 'Out of stock'}
                </span>
              </div>
              <p className="muted">{p.sku} · {p.category}{p.active ? '' : ' · inactive'}</p>
              <p className="price">{p.currency} {p.priceAmount}</p>
              <p>Stock: {p.stockQuantity}</p>
              <div className="row">
                <button onClick={() => void act(() => productsApi.adjustStock(p.id, 1), 'Stock +1')}>
                  Stock +1
                </button>
                <button onClick={() => void act(() => productsApi.adjustStock(p.id, -1), 'Stock -1')}>
                  Stock -1
                </button>
                {p.active && (
                  <button onClick={() => void act(() => productsApi.deactivate(p.id), 'Product deactivated')}>
                    Deactivate
                  </button>
                )}
              </div>
            </article>
          ))}
        </div>
      </section>

      <section className="card">
        <h2>Add product</h2>
        <form onSubmit={onCreate} className="form">
          <input required placeholder="SKU (unique)" value={form.sku}
            onChange={(e) => setForm({ ...form, sku: e.target.value })} />
          <input required placeholder="Name" value={form.name}
            onChange={(e) => setForm({ ...form, name: e.target.value })} />
          <input required placeholder="Category" value={form.category}
            onChange={(e) => setForm({ ...form, category: e.target.value })} />
          <input required placeholder="Price e.g. 499.00" value={form.priceAmount}
            onChange={(e) => setForm({ ...form, priceAmount: e.target.value })} />
          <input required placeholder="Currency" value={form.currency}
            onChange={(e) => setForm({ ...form, currency: e.target.value })} />
          <input type="number" min={0} value={form.stockQuantity}
            onChange={(e) => setForm({ ...form, stockQuantity: Number(e.target.value) })} />
          <button type="submit">Create product</button>
        </form>
      </section>
    </main>
  );
}
