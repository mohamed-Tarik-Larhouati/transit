import {apiClient, SESSION_KEY, clearSession, type Session} from "../../../core/api/api-client";
export async function login(email:string,password:string):Promise<Session>{
 clearSession();
 const {data:token}=await apiClient.post<{accessToken:string;expiresIn:number}>("/api/auth/login",{email,password});
 const {data}=await apiClient.get<{userId:string;email:string;roles:string[]}>("/api/auth/validate",{headers:{Authorization:"Bearer "+token.accessToken}});
 const s={...data,accessToken:token.accessToken,expiresAt:Date.now()+token.expiresIn*1000};
 sessionStorage.setItem(SESSION_KEY,JSON.stringify(s));return s;
}
export async function logout(){try{await apiClient.post("/api/auth/logout");}finally{clearSession();}}
export const authService={login,logout};
