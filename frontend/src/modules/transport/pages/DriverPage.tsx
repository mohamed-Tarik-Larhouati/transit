import {useState,type FormEvent} from "react";
import {useQuery,useMutation,useQueryClient} from "@tanstack/react-query";
import {Link,useNavigate} from "react-router-dom";
import {apiClient,errorText} from "../../../core/api/api-client";
import {logout} from "../../auth/services/auth.service";
import type {VehicleAssignmentResponse} from "../types/vehicle-assignment.types";
export default function DriverPage(){
 const qc=useQueryClient(),nav=useNavigate();
 const [ticket,setTicket]=useState("");
 const check=useMutation({mutationFn:()=>apiClient.post<{ticketId:string;seat:number;origin:string;destination:string}>(`/api/v1/driver/tickets/${encodeURIComponent(ticket.trim())}/check-in`)});
 function checkIn(e:FormEvent){e.preventDefault();check.mutate();}
 const q=useQuery({queryKey:["driver-assignments"],queryFn:async()=>(await apiClient.get<VehicleAssignmentResponse[]>("/api/v1/driver/assignments")).data});
 const m=useMutation({mutationFn:({id,status}:{id:string;status:string})=>apiClient.patch(`/api/v1/driver/trips/${id}/status`,{status}),onSuccess:()=>qc.invalidateQueries({queryKey:["driver-assignments"]})});
 return <main className="tf-page"><div className="flex justify-between"><Link to="/">TransitFlow.</Link><button className="tf-button" onClick={async()=>{try{await logout()}finally{qc.clear();nav("/")}}}>Sign out</button></div><h1 className="tf-heading">Assigned trips</h1><form onSubmit={checkIn} className="tf-panel mb-5"><h2 className="text-xl font-bold">Ticket check-in</h2><p className="text-sm text-slate-500">Enter or scan the ticket reference for a trip you have started.</p><label>Ticket reference<input className="tf-input" required value={ticket} onChange={e=>{setTicket(e.target.value);check.reset()}}/></label><button className="tf-button mt-3" disabled={check.isPending}>Validate &amp; check in</button>{check.error&&<p className="tf-error">{errorText(check.error)}</p>}{check.data&&<p className="text-green-700 mt-3 font-semibold">Boarding confirmed · Seat {check.data.data.seat} · {check.data.data.origin} → {check.data.data.destination}</p>}</form>{q.isLoading&&<p>Loading…</p>}{q.error&&<p className="tf-error">{errorText(q.error)}</p>}{m.error&&<p className="tf-error">{errorText(m.error)}</p>}{!q.data?.length&&!q.isLoading&&<p>No assignments.</p>}<div className="grid md:grid-cols-2 gap-4">{q.data?.map(a=><article className="tf-panel" key={a.id}><h2 className="text-xl font-bold">{a.vehicleRegistrationNumber}</h2><p>{a.scheduledStartAt.replace("T"," ")} → {a.scheduledEndAt.replace("T"," ")}</p><p>{a.tripStatus} / {a.status}</p>{a.status==="ACTIVE"&&<div className="flex gap-2 mt-4">{(a.tripStatus==="IN_PROGRESS"?["COMPLETED"]:a.tripStatus==="SCHEDULED"?["IN_PROGRESS","DELAYED"]:a.tripStatus==="DELAYED"?["IN_PROGRESS"]:[]).map(status=><button key={status} className="tf-button" disabled={m.isPending} onClick={()=>m.mutate({id:a.tripId,status})}>{status.replace("_"," ")}</button>)}</div>}</article>)}</div></main>;
}
