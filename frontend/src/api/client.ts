import axios from 'axios'
import type { MovementInput, Product, ProductInput, StockMovement } from '../types'

const client = axios.create({ baseURL: '/api', headers: { 'Content-Type': 'application/json' } })

export function errorMessage(error: unknown): string {
  if (axios.isAxiosError(error)) {
    if (!error.response) return "Impossible de joindre l'API. Vérifiez que le backend est démarré."
    const data = error.response.data as { detail?: string; message?: string; error?: string } | undefined
    return data?.detail || data?.message || data?.error || `Erreur serveur (${error.response.status}).`
  }
  return 'Une erreur inattendue est survenue.'
}

export const api = {
  products: {
    list: async () => (await client.get<Product[]>('/products')).data,
    get: async (id: number) => (await client.get<Product>(`/products/${id}`)).data,
    search: async (name: string) => (await client.get<Product[]>('/products/search', { params: { name } })).data,
    lowStock: async () => (await client.get<Product[]>('/products/low-stock')).data,
    create: async (input: ProductInput) => (await client.post<Product>('/products', input)).data,
    update: async (id: number, input: ProductInput) => (await client.put<Product>(`/products/${id}`, input)).data,
    remove: async (id: number) => client.delete(`/products/${id}`),
  },
  movements: {
    list: async () => (await client.get<StockMovement[]>('/stock-movements')).data,
    byProduct: async (id: number) => (await client.get<StockMovement[]>(`/stock-movements/product/${id}`)).data,
    entry: async (input: MovementInput) => (await client.post<StockMovement>('/stock-movements/entry', input)).data,
    exit: async (input: MovementInput) => (await client.post<StockMovement>('/stock-movements/exit', input)).data,
  },
}
