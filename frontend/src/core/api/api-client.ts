import axios from "axios";
export const SESSION_KEY="transitflow.session";
export interface Session { accessToken:string; userId:string; email:string; roles:string[]; expiresAt:number; }
export function session():Session|null {
 try { const s=JSON.parse(sessionStorage.getItem(SESSION_KEY)||"null") as Session|null; return s && s.expiresAt>Date.now()?s:null; } catch {return null;}
}
export function clearSession(){sessionStorage.removeItem(SESSION_KEY);}
export const apiClient=axios.create({baseURL:import.meta.env.VITE_API_BASE_URL || "http://localhost:8080",timeout:10000});
apiClient.interceptors.request.use(config=>{const s=session();if(s) config.headers.Authorization="Bearer "+s.accessToken;return config;});
apiClient.interceptors.response.use(r=>r,e=>{if(e.response?.status===401) clearSession();return Promise.reject(e);});
export const errorText=(e:unknown)=>axios.isAxiosError(e)?e.response?.data?.message||e.response?.data?.detail||e.response?.data?.error||e.message:e instanceof Error?e.message:"Request failed";
