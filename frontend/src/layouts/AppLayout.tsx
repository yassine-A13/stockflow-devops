import { NavLink, Outlet } from 'react-router-dom'
import { Activity, AlertTriangle, ArrowDownUp, Boxes, ChartNoAxesCombined, CircleHelp, Command, Package, PanelLeftClose } from 'lucide-react'

const links = [
  { to: '/', label: 'Vue d’ensemble', icon: ChartNoAxesCombined, end: true },
  { to: '/products', label: 'Produits', icon: Package },
  { to: '/movements', label: 'Mouvements', icon: ArrowDownUp },
  { to: '/history', label: 'Historique', icon: Activity },
  { to: '/alerts', label: 'Stocks faibles', icon: AlertTriangle },
]

export default function AppLayout() {
  return <div className="min-h-screen bg-canvas text-slate-900 lg:flex">
    <aside className="border-b border-slate-200 bg-white lg:fixed lg:inset-y-0 lg:flex lg:w-64 lg:flex-col lg:border-b-0 lg:border-r">
      <div className="flex h-[72px] items-center gap-3 px-5"><div className="grid h-10 w-10 place-items-center rounded-xl bg-brand-600 text-white shadow-lg shadow-brand-600/20"><Boxes className="h-5 w-5" /></div><div><div className="text-[17px] font-bold tracking-tight">StockFlow</div><div className="text-[11px] font-medium text-slate-400">INVENTORY WORKSPACE</div></div><button className="ml-auto hidden rounded-lg p-2 text-slate-400 hover:bg-slate-100 lg:block" aria-label="Réduire le menu"><PanelLeftClose className="h-4 w-4" /></button></div>
      <div className="hidden px-3 pt-5 lg:block"><div className="px-3 pb-2 text-[10px] font-bold uppercase tracking-[.18em] text-slate-400">Espace de travail</div><nav className="space-y-1">{links.map(({ to, label, icon: Icon, end }) => <NavLink key={to} to={to} end={end} className={({ isActive }) => `group flex items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-medium transition ${isActive ? 'bg-brand-50 text-brand-700' : 'text-slate-500 hover:bg-slate-50 hover:text-slate-900'}`}><Icon className="h-[18px] w-[18px]" />{label}</NavLink>)}</nav></div>
      <nav className="flex gap-1 overflow-x-auto px-3 pb-3 lg:hidden">{links.map(({ to, label, icon: Icon, end }) => <NavLink key={to} to={to} end={end} className={({ isActive }) => `flex shrink-0 items-center gap-2 rounded-lg px-3 py-2 text-xs font-semibold ${isActive ? 'bg-brand-50 text-brand-700' : 'text-slate-500'}`}><Icon className="h-4 w-4" />{label}</NavLink>)}</nav>
      <div className="mt-auto hidden p-4 lg:block"><div className="rounded-2xl bg-slate-50 p-4"><div className="mb-2 flex items-center gap-2 text-xs font-semibold text-slate-700"><CircleHelp className="h-4 w-4 text-brand-600" />Besoin d’aide ?</div><p className="text-xs leading-5 text-slate-500">Consultez la documentation API pour les détails des endpoints.</p><a href="/swagger-ui.html" target="_blank" rel="noreferrer" className="mt-3 inline-flex text-xs font-bold text-brand-700 hover:underline">Ouvrir Swagger <span className="ml-1">↗</span></a></div></div>
    </aside>
    <main className="min-w-0 flex-1 lg:ml-64"><header className="sticky top-0 z-10 flex h-[72px] items-center justify-between border-b border-slate-200/70 bg-canvas/90 px-5 backdrop-blur-md sm:px-8"><div className="flex items-center gap-2 text-sm text-slate-500"><Command className="h-4 w-4" /><span>StockFlow</span><span className="text-slate-300">/</span><span className="font-semibold text-slate-800">Gestion des stocks</span></div><div className="flex items-center gap-3"><span className="hidden text-xs font-medium text-slate-500 sm:block">Espace de gestion</span><div className="grid h-9 w-9 place-items-center rounded-full bg-brand-100 text-xs font-bold text-brand-700">SF</div></div></header><div className="mx-auto max-w-[1440px] px-5 py-7 sm:px-8 sm:py-9"><Outlet /></div></main>
  </div>
}
