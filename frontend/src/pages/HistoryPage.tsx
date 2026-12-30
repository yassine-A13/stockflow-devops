import { useEffect, useState } from 'react'
import { Activity, Filter, RefreshCw } from 'lucide-react'
import { api, errorMessage } from '../api/client'
import type { Product, StockMovement } from '../types'
import { dateTime } from '../utils/format'
import { EmptyState, ErrorState, Loading, PageHeading, Panel, StatusPill, TableCell, TableHead, TableShell } from '../components/ui'

export default function HistoryPage() {
  const [products, setProducts] = useState<Product[]>([])
  const [movements, setMovements] = useState<StockMovement[]>([])
  const [productId, setProductId] = useState('')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  useEffect(() => { api.products.list().then(setProducts).catch(e => setError(errorMessage(e))) }, [])
  const load = async (id = productId) => { setLoading(true); setError(''); try { setMovements(id ? await api.movements.byProduct(Number(id)) : await api.movements.list()) } catch (e) { setError(errorMessage(e)) } finally { setLoading(false) } }
  useEffect(() => { void load(productId) }, [productId])
  return <><PageHeading eyebrow="TRAÇABILITÉ" title="Historique des mouvements" description="Retrouvez les entrées et sorties enregistrées par l’API." action={<button onClick={() => void load()} className="inline-flex items-center gap-2 rounded-xl border border-slate-200 bg-white px-4 py-2.5 text-sm font-semibold text-slate-700 hover:bg-slate-50"><RefreshCw className="h-4 w-4" />Actualiser</button>} />
    {error && <div className="mb-5"><ErrorState message={error} onRetry={() => void load()} /></div>}
    <Panel className="mb-5 flex flex-col gap-3 p-4 sm:flex-row sm:items-center"><div className="flex items-center gap-2 text-sm font-semibold text-slate-700"><Filter className="h-4 w-4 text-slate-400" />Filtrer par produit</div><select value={productId} onChange={e => setProductId(e.target.value)} className="field sm:ml-auto sm:max-w-sm"><option value="">Tous les produits</option>{products.map(p => <option key={p.id} value={p.id}>{p.name} · {p.reference}</option>)}</select></Panel>
    <Panel className="overflow-hidden"><div className="flex items-center justify-between border-b border-slate-100 px-5 py-4"><div><h2 className="font-bold">Journal des opérations</h2><p className="mt-1 text-xs text-slate-500">{loading ? 'Chargement…' : `${movements.length} mouvement${movements.length > 1 ? 's' : ''}`}</p></div><div className="rounded-xl bg-brand-50 p-2 text-brand-700"><Activity className="h-4 w-4" /></div></div>{loading ? <div className="p-5"><Loading /></div> : movements.length ? <TableShell><TableHead><tr><th className="px-5 py-3">Produit</th><th className="px-5 py-3">Type</th><th className="px-5 py-3">Quantité</th><th className="px-5 py-3">Date et heure</th><th className="px-5 py-3">Description</th></tr></TableHead><tbody className="divide-y divide-slate-100">{movements.map(m => <tr key={m.id} className="hover:bg-slate-50/70"><TableCell><div className="font-semibold text-slate-800">{m.productName}</div><div className="text-xs text-slate-400">ID produit {m.productId}</div></TableCell><TableCell><StatusPill tone={m.type === 'ENTRY' ? 'green' : 'amber'}>{m.type === 'ENTRY' ? 'Entrée' : 'Sortie'}</StatusPill></TableCell><TableCell><span className={`font-bold ${m.type === 'ENTRY' ? 'text-emerald-700' : 'text-amber-700'}`}>{m.type === 'ENTRY' ? '+' : '−'}{m.quantity}</span></TableCell><TableCell className="whitespace-nowrap text-slate-500">{dateTime(m.date)}</TableCell><TableCell className="max-w-64 text-slate-500">{m.description || '—'}</TableCell></tr>)}</tbody></TableShell> : <div className="p-5"><EmptyState title="Aucun mouvement trouvé" description="Les opérations correspondant au filtre apparaîtront ici." /></div>}</Panel>
  </>
}
