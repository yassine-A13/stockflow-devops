import React from 'react'
import ReactDOM from 'react-dom/client'
import { BrowserRouter, Route, Routes } from 'react-router-dom'
import AppLayout from './layouts/AppLayout'
import DashboardPage from './pages/DashboardPage'
import ProductsPage from './pages/ProductsPage'
import MovementsPage from './pages/MovementsPage'
import HistoryPage from './pages/HistoryPage'
import AlertsPage from './pages/AlertsPage'
import './styles.css'

ReactDOM.createRoot(document.getElementById('root')!).render(<React.StrictMode><BrowserRouter><Routes><Route element={<AppLayout />}><Route index element={<DashboardPage />} /><Route path="products" element={<ProductsPage />} /><Route path="movements" element={<MovementsPage />} /><Route path="history" element={<HistoryPage />} /><Route path="alerts" element={<AlertsPage />} /><Route path="*" element={<DashboardPage />} /></Route></Routes></BrowserRouter></React.StrictMode>)
