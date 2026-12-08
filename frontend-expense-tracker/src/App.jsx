import { Route, Routes } from "react-router-dom"
import { ToastContainer } from "react-toastify"
import { Navbar } from "./components/Navbar"
import { HomePage } from "./pages/HomePage"
import LoginPage from "./pages/LoginPage/LoginPage"
import ProfilePage from "./pages/ProfilePage"
import RegisterPage from "./pages/RegisterPage/RegisterPage"
import AdminDashboard from "./pages/AdminDashboard/AdminDashboard"
import CategoryManagementPage from "./pages/CategoryManagementPage/CategoryManagementPage"
import ExpenseManagementPage from "./pages/ExpenseManagementPage"
import BudgetManagementPage from "./pages/BudgetManagementPage"
import Dashboard from "./pages/Dashboard"
function App() {

  return (
    <>
    
      <ToastContainer position="top-center" />
      <Navbar/>
      <Routes>
        <Route path="/" element={<HomePage/>}/>
        <Route path="/register" element={<RegisterPage />} />
        <Route path="/login" element={<LoginPage />} />
        <Route path="/profile" element={<ProfilePage />} />
        <Route path="/admin" element={<AdminDashboard />} />
        <Route path="/categories" element={<CategoryManagementPage/>}/>
        <Route path="/expenses" element={<ExpenseManagementPage/>}/>
        <Route path="/budgets" element={<BudgetManagementPage/>}/>
        <Route path="/dashboard" element={<Dashboard/>}/>
      </Routes>
    </>
  )
}
export default App