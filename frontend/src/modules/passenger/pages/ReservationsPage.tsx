import {QRCodeSVG} from "qrcode.react";
import {useQuery,useMutation,useQueryClient} from "@tanstack/react-query";
import {Link,useNavigate} from "react-router-dom";
import {apiClient,errorText} from "../../../core/api/api-client";
import {logout} from "../../auth/services/auth.service";
interface Ticket{id:string;tripId:string;origin:string;destination:string;tripDate:string;departureTime:string;seatNumber:number;price:number;status:string;currency:string;checkedInAt:string|null;}
export default function ReservationsPage(){
 const nav=useNavigate(),qc=useQueryClient();const query=useQuery({queryKey:["my-bookings"],queryFn:async()=>(await apiClient.get<Ticket[]>("/api/v1/bookings")).data});
 const cancel=useMutation({mutationFn:(id:string)=>apiClient.patch(`/api/v1/bookings/${id}/cancel`),onSuccess:()=>qc.invalidateQueries({queryKey:["my-bookings"]})});
 return <main className="tf-page"><div className="flex justify-between"><Link to="/">← Find journeys</Link><button className="tf-button" onClick={async()=>{try{await logout()}finally{qc.clear();nav("/")}}}>Sign out</button></div><h1 className="tf-heading">My tickets</h1>
 {query.isLoading&&<p>Loading…</p>}{query.error&&<p className="tf-error">{errorText(query.error)}</p>}{cancel.error&&<p className="tf-error">{errorText(cancel.error)}</p>}
 {!query.isLoading&&!query.error&&!query.data?.length&&<p>No reservations yet.</p>}
 <div className="grid md:grid-cols-2 gap-4">{query.data?.map(t=><article key={t.id} className="tf-panel"><p className="text-xs text-indigo-600 font-bold">TRANSITFLOW / {t.status}</p><h2 className="text-xl font-bold mt-3">{t.origin} → {t.destination}</h2><p>{t.tripDate} · {t.departureTime?.slice(0,5)}</p><p className="mt-3">Seat {t.seatNumber} · {t.price.toFixed(2)} {t.currency}</p><p className="font-mono text-xs break-all mt-3">Ticket: {t.id}</p>{t.status==="CONFIRMED"&&<div className="mt-4"><QRCodeSVG value={t.id} size={112} level="M"/>{t.checkedInAt&&<p className="text-green-700 text-sm">Checked in</p>}</div>}
 {t.status==="CONFIRMED"&&<div className="flex gap-3 mt-4"><button className="tf-button" onClick={()=>window.print()}>Print tickets</button><button className="text-red-700" disabled={cancel.isPending||!!t.checkedInAt} onClick={()=>{if(confirm("Cancel this ticket?"))cancel.mutate(t.id)}}>Cancel</button></div>}</article>)}</div>
 </main>;
}
