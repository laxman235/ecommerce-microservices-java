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
const base = import.meta.env.VITE_API_BASE_URL ?? '';

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const res = await fetch(`${base}${path}`, {
    headers: { 'Content-Type': 'application/json' }, ...init,
  });
  const body = await res.json().catch(() => null);
  if (!res.ok) {
    throw new Error(body?.message || `Request failed (${res.status}). Is product-service running on port 8082?`);
  }
  return body as T;
}

export const productsApi = {
  search: (keyword = '', category = '', onlyActive = true) => {
    const q = new URLSearchParams({ onlyActive: String(onlyActive) });
    if (keyword) q.set('keyword', keyword);
    if (category) q.set('category', category);
    return request<Product[]>(`/api/products?${q}`);
  },
  create: (product: CreateProduct) =>
    request<Product>('/api/products', { method: 'POST', body: JSON.stringify(product) }),
  adjustStock: (id: number, delta: number) =>
    request<Product>(`/api/products/${id}/stock`, {
      method: 'POST', body: JSON.stringify({ delta }),
    }),
  deactivate: (id: number) =>
    request<Product>(`/api/products/${id}/deactivate`, { method: 'POST' }),
};
