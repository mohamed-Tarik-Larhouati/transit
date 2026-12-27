import {useState,type FormEvent} from "react";
import {Link,useNavigate} from "react-router-dom";
import {apiClient,errorText} from "../../../core/api/api-client";
export default function RegisterPage(){
 const [form,setForm]=useState({firstName:"",lastName:"",email:"",password:""}),[error,setError]=useState(""),[busy,setBusy]=useState(false);const nav=useNavigate();
 async function submit(e:FormEvent){e.preventDefault();setBusy(true);setError("");try{await apiClient.post("/api/auth/register",form);nav("/login");}catch(e){setError(errorText(e));}finally{setBusy(false);}}
 return <main className="min-h-screen bg-slate-50 flex items-center justify-center p-6"><form onSubmit={submit} className="bg-white border border-slate-200 rounded-2xl p-8 max-w-md w-full space-y-4">
 <Link to="/" className="text-2xl font-bold text-indigo-600">TransitFlow.</Link><h1 className="text-3xl font-bold">Create an account</h1>
 {(["firstName","lastName","email","password"] as const).map(k=><label className="block" key={k}>{({firstName:"First name",lastName:"Last name",email:"Email",password:"Password"})[k]}<input className="tf-input" required type={k==="password"?"password":k==="email"?"email":"text"} minLength={k==="password"?8:undefined} value={form[k]} onChange={e=>setForm({...form,[k]:e.target.value})}/></label>)}
 {error&&<p className="tf-error" role="alert">{error}</p>}<button className="tf-button w-full" disabled={busy}>Register</button><Link to="/login" className="text-indigo-600 text-sm">Already registered? Sign in</Link>
 </form></main>;
}
