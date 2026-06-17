import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import Signup from "./components/Signup"
import Login from "./components/Login"
import ForgotPassword from "./components/ForgotPassword"
import ResetPassword from "./components/ResetPassword"
import AllToursPage from "./pages/AllToursPage"
import TourDetailPage from "./pages/TourDetailPage"
import Dashboard from "./components/Dashboard"
import MyBookingsPage from "./pages/MyBookingsPage"
import ProfileDocumentsPage from "./pages/ProfileDocumentsPage"
import ReportsPage from "./pages/ReportsPage"
import VerificationCodePage from "./pages/VerificationCodePage"
import RegisterCompletePasswordPage from "./pages/RegisterCompletePasswordPage"
import TourBookingFormPage from "./pages/TourBookingFormPage"
import AdminDashboard from "./pages/AdminDashboard"
import ProfilePage from "./pages/ProfilePage"
import SetPasswordPage from "./pages/SetPasswordPage"
import OAuth2CallbackPage from "./pages/OAuth2CallbackPage"
function RequireAuth({ children }) {
  const token = localStorage.getItem('idToken');
  return token ? children : <Navigate to="/login" replace />;
}
function RequireAdmin({ children }) {
  const token = localStorage.getItem('idToken');
  const role  = (localStorage.getItem('userRole') || '').trim();
  if (!token) return <Navigate to="/login" replace />;
  if (role !== 'ADMIN') return <Navigate to="/tours" replace />;
  return children;
}
function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/tours" element={<AllToursPage />} />
        <Route path="/tours/:tourId" element={<TourDetailPage />} />
        <Route path="/register" element={<Signup/>} />
        <Route path="/auth/verify" element={<VerificationCodePage/>} />
        <Route path="/register/complete" element={<RegisterCompletePasswordPage/>} />
        <Route path="/login" element={<Login/>}/>
        <Route path="/set-password" element={<SetPasswordPage/>} />
        <Route path="/forgot-password" element={<ForgotPassword/>} />
        <Route path="/reset-password" element={<ResetPassword/>} />
        <Route path="/dashboard" element={<RequireAuth><Dashboard/></RequireAuth>} />
        <Route path="/my-tours" element={<RequireAuth><MyBookingsPage/></RequireAuth>} />
        <Route path="/bookings/documents" element={<RequireAuth><ProfileDocumentsPage/></RequireAuth>} />
        <Route path="/profile" element={<RequireAuth><ProfilePage/></RequireAuth>} />
        <Route path="/reports" element={<RequireAuth><ReportsPage/></RequireAuth>} />
        <Route path="/oauth2/callback" element={<OAuth2CallbackPage/>} />
        <Route path="/bookings/new" element={<RequireAuth><TourBookingFormPage/></RequireAuth>} />
        <Route path="/admin" element={<RequireAdmin><AdminDashboard/></RequireAdmin>} />
        <Route path="/" element={<Navigate to="/tours" replace />} />
        <Route path="*" element={<Navigate to="/tours" replace />} />
      </Routes>
    </BrowserRouter>
  )
}
export default App