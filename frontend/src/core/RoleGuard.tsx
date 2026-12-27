import {useEffect,useState,type ReactNode} from "react";
import {Navigate,useLocation} from "react-router-dom";
import {apiClient,session} from "./api/api-client";
export default function RoleGuard({role,children}:{role:string;children:ReactNode}){
 const loc=useLocation();const [checked,setChecked]=useState(false),[ok,setOk]=useState(false);
 useEffect(()=>{let mounted=true;const current=session();if(!current||!current.roles.includes(role)){setChecked(true);return;}
 apiClient.get<{roles:string[]}>("/api/auth/validate").then(r=>{if(mounted)setOk(r.data.roles.includes(role));}).catch(()=>{if(mounted)setOk(false)}).finally(()=>{if(mounted)setChecked(true)});return()=>{mounted=false};},[role]);
 if(!checked)return <p className="p-8">Checking session…</p>;
 return ok&&session()?<>{children}</>:<Navigate to={role==="ADMIN"?"/admin/login":"/login"} replace state={{from:loc.pathname+loc.search}}/>;
}
