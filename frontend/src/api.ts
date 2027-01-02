// WHAT: Typed client for product-service (/api/products).
// WHY: One place owns URLs and error handling; price stays amount+currency
//      strings, matching the backend DTO so decimals are never lost.
// HOW: fetch + VITE_API_BASE_URL (empty = Vite dev proxy to localhost:8082).
export interface Product {
  id: number; sku: string; name: string; category: string;
  priceAmount: string; currency: string; stockQuantity: number;
  active: boolean; inStock: boolean; createdAt: string;
}
export interface CreateProduct {
  sku: string; name: string; category: string;
  priceAmount: string; currency: string; stockQuantity: number;
}
// Live backend on Render; override with VITE_API_BASE_URL for local dev (empty uses Vite proxy).
const base = import.meta.env.VITE_API_BASE_URL ?? 'https://ecommerce-product-service-8w4t.onrender.com';

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const res = await fetch(`${base}${path}`, {
    headers: { 'Content-Type': 'application/json', ...(localStorage.getItem('token') ? { Authorization: `Bearer ${localStorage.getItem('token')}` } : {}) }, ...init,
  });
  const body = await res.json().catch(() => null);
  if (!res.ok) {
    throw new Error(body?.message || `Request failed (${res.status}). Is product-service running on port 8082?`);
  }
  return body as T;
}


// DEMO FALLBACK (GitHub Pages): the live UI has no backend, so when the API
// is unreachable we serve sample products instead of an error screen. Running
// product-service locally (or setting VITE_API_BASE_URL) uses real data.
let demoProducts: Product[] = [
  { id: 1, sku: 'DEMO-001', name: 'Wireless Headphones', category: 'Electronics', priceAmount: '2999.00', currency: 'INR', stockQuantity: 25, active: true, inStock: true, createdAt: new Date().toISOString() },
  { id: 2, sku: 'DEMO-002', name: 'Mechanical Keyboard', category: 'Electronics', priceAmount: '4499.00', currency: 'INR', stockQuantity: 12, active: true, inStock: true, createdAt: new Date().toISOString() },
  { id: 3, sku: 'DEMO-003', name: 'Coffee Mug', category: 'Home', priceAmount: '499.00', currency: 'INR', stockQuantity: 100, active: true, inStock: true, createdAt: new Date().toISOString() },
];

export const productsApi = {
  search: (keyword = '', category = '', onlyActive = true) => {
    const q = new URLSearchParams({ onlyActive: String(onlyActive) });
    if (keyword) q.set('keyword', keyword);
    if (category) q.set('category', category);
    return request<Product[]>(`/api/products?${q}`).catch(() =>
      demoProducts.filter(p =>
        (!onlyActive || p.active) &&
        (!keyword || p.name.toLowerCase().includes(keyword.toLowerCase())) &&
        (!category || p.category.toLowerCase().includes(category.toLowerCase()))));
  },
  create: (product: CreateProduct) =>
    request<Product>('/api/products', { method: 'POST', body: JSON.stringify(product) }).catch((e) => { if (e instanceof Error && /Login required|Invalid|already registered/.test(e.message)) throw e;
      const created: Product = { ...product, id: Date.now(), active: true, inStock: product.stockQuantity > 0, createdAt: new Date().toISOString() };
      demoProducts = [created, ...demoProducts]; return created;
    }),
  adjustStock: (id: number, delta: number) =>
    request<Product>(`/api/products/${id}/stock`, {
      method: 'POST', body: JSON.stringify({ delta }),
    }).catch((e) => { if (e instanceof Error && /Login required|Invalid|already registered/.test(e.message)) throw e;
      demoProducts = demoProducts.map(p => p.id === id
        ? { ...p, stockQuantity: Math.max(0, p.stockQuantity + delta), inStock: p.stockQuantity + delta > 0 } : p);
      return demoProducts.find(p => p.id === id)!;
    }),
  deactivate: (id: number) =>
    request<Product>(`/api/products/${id}/deactivate`, { method: 'POST' }).catch((e) => { if (e instanceof Error && /Login required|Invalid|already registered/.test(e.message)) throw e;
      demoProducts = demoProducts.map(p => p.id === id ? { ...p, active: false } : p);
      return demoProducts.find(p => p.id === id)!;
    }),
};

// WHAT: Login/register client. WHY: Write APIs need JWT. HOW: token+user in
// localStorage, request() sends Authorization header automatically.
export interface AuthUser { token: string; name: string; email: string; }
export const authApi = {
  login: (email: string, password: string) => request<AuthUser>('/api/auth/login', { method: 'POST', body: JSON.stringify({ email, password }) }),
  register: (name: string, email: string, password: string) => request<AuthUser>('/api/auth/register', { method: 'POST', body: JSON.stringify({ name, email, password }) }),
};
