import {useState} from "react";
import {Link,useNavigate,useLocation,useParams,useSearchParams} from "react-router-dom";
import {useQuery,useMutation} from "@tanstack/react-query";
import {apiClient,errorText,session} from "../../../core/api/api-client";
interface Availability{tripId:string;capacity:number;occupiedSeats:number[];pricePerSeat:number;currency:string;origin:string;destination:string;}
export default function SeatSelectionPage(){
 const {journeyId}=useParams();const [q]=useSearchParams();const originStationId=q.get("originStationId"),destinationStationId=q.get("destinationStationId");
 const [selected,setSelected]=useState<number[]>([]); const nav=useNavigate(),loc=useLocation();
 const availability=useQuery({queryKey:["seats",journeyId,originStationId,destinationStationId],enabled:!!journeyId&&!!originStationId&&!!destinationStationId,queryFn:async()=>(await apiClient.get<Availability>(`/api/v1/public/trips/${journeyId}/seats`,{params:{originStationId,destinationStationId}})).data,refetchInterval:10000,retry:false});
 const booking=useMutation({mutationFn:()=>apiClient.post("/api/v1/bookings",{tripId:journeyId,originStationId,destinationStationId,seats:selected}),onSuccess:()=>nav("/reservations"),onError:()=>{void availability.refetch();}});
 const data=availability.data;
 function reserve(){if(!session()){nav("/login",{state:{from:loc.pathname+loc.search}});return;}if(!session()?.roles.includes("PASSENGER")){nav("/login",{state:{from:loc.pathname+loc.search}});return;}booking.mutate();}
 return <main className="tf-page"><Link to="/">← Search journeys</Link><h1 className="tf-heading">Choose your seats</h1>
 {(!originStationId||!destinationStationId)&&<p className="tf-error">Choose a journey first.</p>}
 {availability.isLoading&&<p>Loading real seat availability…</p>}{availability.error&&<p className="tf-error">{errorText(availability.error)}</p>}
 {data&&<div className="grid lg:grid-cols-[1fr_320px] gap-6"><section className="tf-panel"><h2 className="text-xl font-bold">{data.origin} → {data.destination}</h2><p className="text-slate-500 mb-5">Available · Selected · Occupied</p>
 <div className="grid grid-cols-4 gap-3 max-w-sm mx-auto">{Array.from({length:data.capacity},(_,i)=>i+1).map(n=>{const unavailable=data.occupiedSeats.includes(n),active=selected.includes(n);return <button type="button" key={n} disabled={unavailable||(!active&&selected.length>=8)} aria-pressed={active} className={`rounded-lg border h-12 font-bold ${unavailable?"bg-slate-200 text-slate-400":active?"bg-indigo-600 text-white":"bg-white hover:border-indigo-600"}`} onClick={()=>setSelected(a=>a.includes(n)?a.filter(x=>x!==n):[...a,n])}>{n}</button>})}</div></section>
 <aside className="tf-panel h-fit"><h2 className="text-xl font-bold">Reservation</h2><p className="mt-3">Seats: {selected.join(", ")||"None"}</p><p>Price per seat: {data.pricePerSeat.toFixed(2)} {data.currency}</p><p className="text-2xl font-bold mt-4">{(selected.length*data.pricePerSeat).toFixed(2)} {data.currency}</p><p className="text-sm text-slate-500 my-4">Pay at boarding. No online payment is collected.</p>
 {booking.error&&<p role="alert" className="tf-error">{errorText(booking.error)}</p>}
 <button className="tf-button w-full" disabled={!selected.length||booking.isPending||selected.some(n=>data.occupiedSeats.includes(n))} onClick={reserve}>{booking.isPending?"Reserving…":"Confirm reservation"}</button>
 </aside></div>}
 </main>;
}
