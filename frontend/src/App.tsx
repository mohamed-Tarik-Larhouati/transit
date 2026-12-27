import {BrowserRouter,Navigate,Route,Routes} from "react-router-dom";
import HomePage from "./modules/passenger/pages/HomePage";
import LoginPage from "./modules/auth/pages/LoginPage";
import RegisterPage from "./modules/auth/pages/RegisterPage";
import JourneySearchPage from "./modules/passenger/pages/JourneySearchPage";
import SeatSelectionPage from "./modules/passenger/pages/SeatSelectionPage";
import ReservationsPage from "./modules/passenger/pages/ReservationsPage";
import VehicleAssignmentsPage from "./modules/transport/pages/VehicleAssignmentsPage";
import DriverPage from "./modules/transport/pages/DriverPage";
import LinesPage from "./admin/pages/LinesPage";
import ResourcesPage from "./admin/pages/ResourcesPage";
import SchedulesPage from "./admin/pages/SchedulesPage";
import TripsPage from "./admin/pages/TripsPage";
import AdminLogin from "./admin/pages/AdminLogin";
import AdminLayout from "./admin/components/AdminLayout";
import AdminDashboard from "./admin/pages/AdminDashboard";
import RoleGuard from "./core/RoleGuard";
import "./styles/global.css";
export default function App(){return <BrowserRouter><Routes>
 <Route path="/" element={<HomePage/>}/><Route path="/login" element={<LoginPage/>}/><Route path="/register" element={<RegisterPage/>}/>
 <Route path="/journeys" element={<JourneySearchPage/>}/><Route path="/journeys/:journeyId/seats" element={<SeatSelectionPage/>}/>
 <Route path="/reservations" element={<RoleGuard role="PASSENGER"><ReservationsPage/></RoleGuard>}/>
 <Route path="/driver" element={<RoleGuard role="DRIVER"><DriverPage/></RoleGuard>}/>
 <Route path="/admin/login" element={<AdminLogin/>}/>
 <Route path="/admin" element={<RoleGuard role="ADMIN"><AdminLayout/></RoleGuard>}>
 <Route index element={<AdminDashboard/>}/><Route path="stations" element={<ResourcesPage key="stations" resource="stations"/>}/><Route path="drivers" element={<ResourcesPage key="drivers" resource="drivers"/>}/><Route path="vehicles" element={<ResourcesPage key="vehicles" resource="vehicles"/>}/>
 <Route path="lines" element={<LinesPage/>}/><Route path="schedules" element={<SchedulesPage/>}/><Route path="trips" element={<TripsPage/>}/><Route path="assignments" element={<VehicleAssignmentsPage/>}/>
 </Route><Route path="*" element={<Navigate to="/" replace/>}/>
 </Routes></BrowserRouter>}
