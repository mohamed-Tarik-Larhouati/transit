import {useState,type FormEvent} from "react";
import {Link,useLocation,useNavigate} from "react-router-dom";
import {login,logout} from "../services/auth.service";
import {errorText} from "../../../core/api/api-client";
export default function LoginPage({admin=false}:{admin?:boolean}){
 const [email,setEmail]=useState(""),[password,setPassword]=useState(""),[busy,setBusy]=useState(false),[error,setError]=useState("");
 const navigate=useNavigate(),location=useLocation();
 async function submit(e:FormEvent){e.preventDefault();setBusy(true);setError("");
  try{
   const s=await login(email,password);
   if(admin&&!s.roles.includes("ADMIN")){await logout();throw new Error("Administrator access required");}
   const target=(location.state as {from?:string}|null)?.from;
   const destination=s.roles.includes("ADMIN")?"/admin":s.roles.includes("DRIVER")?"/driver":target?.startsWith("/journeys/")?target:"/reservations";
   navigate(destination,{replace:true});
  }catch(e){setError(errorText(e));}finally{setBusy(false);}
 }
 return <main className="min-h-screen bg-slate-50 flex items-center justify-center p-6"><form onSubmit={submit} className="bg-white rounded-2xl border border-slate-200 shadow-sm p-8 w-full max-w-md space-y-5">
  <Link to="/" className="text-2xl font-bold text-indigo-600">TransitFlow.</Link>
  <h1 className="text-3xl font-bold text-slate-900">{admin?"Admin sign in":"Welcome back"}</h1>
  <label className="block">Email<input required type="email" value={email} onChange={e=>setEmail(e.target.value)} className="tf-input" autoComplete="username"/></label>
  <label className="block">Password<input required type="password" value={password} onChange={e=>setPassword(e.target.value)} className="tf-input" autoComplete="current-password"/></label>
  {error&&<p className="tf-error" role="alert">{error}</p>}
  <button className="tf-button w-full" disabled={busy}>{busy?"Signing in…":"Sign in"}</button>
  {!admin&&<p className="text-sm">New passenger? <Link className="text-indigo-600" to="/register">Create account</Link></p>}
  {!admin&&<Link className="text-sm text-indigo-600" to="/admin/login">Administrator login</Link>}
 </form></main>;
}
