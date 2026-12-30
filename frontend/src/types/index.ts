export type Product = {
  id: number
  name: string
  description: string | null
  reference: string
  purchasePrice: number
  sellingPrice: number
  quantity: number
  minimumStock: number
  createdAt: string
  updatedAt: string
}

export type ProductInput = Omit<Product, 'id' | 'createdAt' | 'updatedAt' | 'quantity'> & { quantity?: number }

export type MovementType = 'ENTRY' | 'EXIT'
export type StockMovement = {
  id: number
  productId: number
  productName: string
  type: MovementType
  quantity: number
  date: string
  description: string | null
}

export type MovementInput = { productId: number; quantity: number; description: string }
