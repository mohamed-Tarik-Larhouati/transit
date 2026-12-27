import {session} from "../../core/api/api-client";
import {logout} from "../../modules/auth/services/auth.service";
export function isAdminAuthenticated(){return session()?.roles.includes("ADMIN")??false;}
export const logoutAdmin=logout;
