
import { useState, type FormEvent } from "react";
import { Link, useNavigate } from "react-router-dom";
import {
  ArrowRight,
  ArrowLeftRight,
  BusFront,
  CalendarDays,
  CheckCircle2,
  MapPin,
  Search,
  ShieldCheck,
  Ticket,
  Menu,
  X,
} from "lucide-react";

import {useQuery} from "@tanstack/react-query";
import {apiClient,session} from "../../../core/api/api-client";
import type {StationResponse} from "../../../types/transport.types";

function getToday() {
  const date = new Date();
  date.setMinutes(date.getMinutes() - date.getTimezoneOffset());
  return date.toISOString().split("T")[0];
}

// Promotional destinations — kept separate from database stations.
const destinations = [
  {
    name: "Marrakech",
    region: "Marrakech-Safi",
    description: "Discover the red city.",
    initials: "MK",
    style: "from-orange-100 to-rose-200",
  },
  {
    name: "Casablanca",
    region: "Casablanca-Settat",
    description: "Explore Morocco's largest city.",
    initials: "CA",
    style: "from-sky-100 to-blue-200",
  },
  {
    name: "Agadir",
    region: "Souss-Massa",
    description: "Enjoy the Atlantic coast.",
    initials: "AG",
    style: "from-emerald-100 to-teal-200",
  },
  {
    name: "Tangier",
    region: "Tanger-Tétouan-Al Hoceïma",
    description: "Where two seas meet.",
    initials: "TA",
    style: "from-violet-100 to-indigo-200",
  },
];

function Navbar() {
  const [menuOpen, setMenuOpen] = useState(false);

  return (
    <header className="sticky top-0 z-50 border-b border-slate-200/70 bg-white/90 backdrop-blur-xl">
      <div className="container flex h-20 items-center justify-between">
        <Link to="/" className="text-2xl font-bold tracking-tight text-slate-950">
          Transit<span className="text-indigo-600">Flow.</span>
        </Link>

        <nav className="hidden items-center gap-8 md:flex">
          <a href="#home" className="text-sm font-medium text-indigo-600">
            Accueil
          </a>
          <a href="#destinations" className="text-sm font-medium text-slate-600 hover:text-slate-950">
            Destinations
          </a>
          <a href="#features" className="text-sm font-medium text-slate-600 hover:text-slate-950">
            Pourquoi TransitFlow
          </a>
        </nav>

        <div className="hidden items-center gap-3 md:flex">
          {session()&&<Link className="text-sm text-indigo-600" to={session()?.roles.includes("ADMIN")?"/admin":session()?.roles.includes("DRIVER")?"/driver":"/reservations"}>My account</Link>}
          <Link
            to="/login"
            className="rounded-lg px-4 py-2.5 text-sm font-semibold text-slate-700 hover:bg-slate-100"
          >
            Connexion
          </Link>

          <Link
            to="/register"
            className="rounded-lg bg-indigo-600 px-5 py-2.5 text-sm font-semibold text-white transition hover:bg-indigo-700"
          >
            Créer un compte
          </Link>
        </div>

        <button
          type="button"
          aria-label={menuOpen ? "Fermer le menu" : "Ouvrir le menu"}
          aria-expanded={menuOpen}
          onClick={() => setMenuOpen(!menuOpen)}
          className="rounded-lg p-2 text-slate-700 hover:bg-slate-100 md:hidden"
        >
          {menuOpen ? <X size={23} /> : <Menu size={23} />}
        </button>
      </div>

      {menuOpen && (
        <nav className="border-t border-slate-200 bg-white p-5 md:hidden">
          <div className="container flex flex-col gap-4">
            <a onClick={() => setMenuOpen(false)} href="#home">Accueil</a>
            {session()&&<Link to={session()?.roles.includes("ADMIN")?"/admin":session()?.roles.includes("DRIVER")?"/driver":"/reservations"}>My account</Link>}
            <a onClick={() => setMenuOpen(false)} href="#destinations">Destinations</a>
            <a onClick={() => setMenuOpen(false)} href="#features">Pourquoi TransitFlow</a>
            <Link to="/login" className="font-semibold text-indigo-600">
              Connexion
            </Link>
            <Link to="/register" className="font-semibold text-indigo-600">
              Créer un compte
            </Link>
          </div>
        </nav>
      )}
    </header>
  );
}

// Retrieves real stations from PostgreSQL through the existing API.
function JourneySearch() {
  const navigate = useNavigate();
  const stations=useQuery({queryKey:["public","stations"],queryFn:async()=>(await apiClient.get<StationResponse[]>("/api/v1/public/stations")).data});

  const stationData = stations.data ?? [];

  const activeStations = stationData.filter(
    (station) => station.status === "ACTIVE"
  );

  const [origin, setOrigin] = useState("");
  const [destination, setDestination] = useState("");
  const [travelDate, setTravelDate] = useState(getToday());

  const originId = origin || activeStations[0]?.id || "";

  const destinationId =
    destination ||
    activeStations[1]?.id ||
    activeStations[0]?.id ||
    "";

  const swapCities = () => {
    setOrigin(destinationId);
    setDestination(originId);
  };

  const handleSearch = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();

    if (!originId || !destinationId || originId === destinationId) {
      return;
    }

    // These parameter names match the existing Spring Boot
    // itinerary search endpoint.
    const params = new URLSearchParams({
      originStationId: originId,
      destinationStationId: destinationId,
      travelDate,
    });

    navigate(`/journeys?${params.toString()}`);
  };

  return (
    <form
      onSubmit={handleSearch}
      className="rounded-2xl border border-slate-200 bg-white p-4 shadow-xl shadow-slate-900/5 md:p-6"
    >
      <div className="mb-5 flex items-center justify-between">
        <div>
          <h2 className="text-lg font-bold text-slate-950">
            Trouvez votre prochain trajet
          </h2>
          <p className="mt-1 text-sm text-slate-500">
            Comparez les trajets et choisissez votre voyage.
          </p>
        </div>

        <BusFront className="hidden text-indigo-600 sm:block" size={25} />
      </div>

      {stations.isLoading && (
        <p className="mb-4 text-sm text-slate-500">
          Chargement des stations...
        </p>
      )}

      {stations.isError && (
        <p className="mb-4 text-sm text-red-600" role="alert">
          Impossible de récupérer les stations. Vérifiez la connexion au serveur.
        </p>
      )}

      {!stations.isLoading &&
        !stations.isError &&
        activeStations.length === 0 && (
          <p className="mb-4 text-sm text-amber-600">
            Aucune station active disponible.
          </p>
        )}

      <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-[1fr_auto_1fr_1fr_auto] lg:items-end">
        <div>
          <label htmlFor="origin" className="mb-2 block text-sm font-semibold text-slate-700">
            Départ
          </label>

          <div className="relative">
            <MapPin
              className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400"
              size={18}
            />

            <select
              id="origin"
              value={originId}
              onChange={(e) => setOrigin(e.target.value)}
              disabled={stations.isLoading || stations.isError || activeStations.length === 0}
              className="h-12 w-full appearance-none rounded-lg border border-slate-200 bg-white pl-10 pr-3 text-sm font-medium outline-none focus:border-indigo-500 focus:ring-2 focus:ring-indigo-100 disabled:cursor-not-allowed disabled:bg-slate-100"
              required
            >
              {activeStations.map((station) => (
                <option key={station.id} value={station.id}>
                  {station.name} ({station.code})
                </option>
              ))}
            </select>
          </div>
        </div>

        <button
          type="button"
          onClick={swapCities}
          disabled={!originId || !destinationId}
          aria-label="Inverser les villes"
          className="hidden h-12 w-12 items-center justify-center rounded-full border border-slate-200 text-indigo-600 transition hover:bg-indigo-50 disabled:opacity-50 lg:flex"
        >
          <ArrowLeftRight size={18} />
        </button>

        <div>
          <label htmlFor="destination" className="mb-2 block text-sm font-semibold text-slate-700">
            Destination
          </label>

          <div className="relative">
            <MapPin
              className="absolute left-3 top-1/2 -translate-y-1/2 text-indigo-600"
              size={18}
            />

            <select
              id="destination"
              value={destinationId}
              onChange={(e) => setDestination(e.target.value)}
              disabled={stations.isLoading || stations.isError || activeStations.length === 0}
              className="h-12 w-full appearance-none rounded-lg border border-slate-200 bg-white pl-10 pr-3 text-sm font-medium outline-none focus:border-indigo-500 focus:ring-2 focus:ring-indigo-100 disabled:cursor-not-allowed disabled:bg-slate-100"
              required
            >
              {activeStations.map((station) => (
                <option key={station.id} value={station.id}>
                  {station.name} ({station.code})
                </option>
              ))}
            </select>
          </div>
        </div>

        <div>
          <label htmlFor="travelDate" className="mb-2 block text-sm font-semibold text-slate-700">
            Date de départ
          </label>

          <div className="relative">
            <CalendarDays
              className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400"
              size={18}
            />

            <input
              id="travelDate"
              type="date"
              value={travelDate}
              min={getToday()}
              onChange={(e) => setTravelDate(e.target.value)}
              className="h-12 w-full rounded-lg border border-slate-200 bg-white pl-10 pr-3 text-sm outline-none focus:border-indigo-500 focus:ring-2 focus:ring-indigo-100"
              required
            />
          </div>
        </div>

        <button
          type="submit"
          disabled={
            stations.isLoading ||
            stations.isError ||
            !originId ||
            !destinationId ||
            originId === destinationId
          }
          className="flex h-12 items-center justify-center gap-2 rounded-lg bg-indigo-600 px-6 font-semibold text-white transition hover:bg-indigo-700 disabled:cursor-not-allowed disabled:opacity-50"
        >
          <Search size={18} />
          Rechercher
        </button>
      </div>

      {originId && originId === destinationId && (
        <p className="mt-3 text-sm text-red-600" role="alert">
          Le départ et la destination doivent être différents.
        </p>
      )}
    </form>
  );
}

function Hero() {
  return (
    <section id="home" className="relative overflow-hidden bg-slate-950">
      <div className="pointer-events-none absolute -right-40 -top-40 h-96 w-96 rounded-full bg-indigo-600/20 blur-3xl" />
      <div className="pointer-events-none absolute -bottom-40 -left-20 h-96 w-96 rounded-full bg-blue-500/10 blur-3xl" />

      <div className="container relative py-20 md:py-28">
        <div className="mx-auto max-w-4xl text-center">
          <div className="inline-flex items-center gap-2 rounded-full border border-white/10 bg-white/5 px-4 py-2 text-sm text-indigo-200">
            <span className="h-2 w-2 rounded-full bg-emerald-400" />
            Découvrez une nouvelle façon de voyager
          </div>

          <h1 className="mt-8 text-4xl font-bold leading-tight tracking-tight text-white sm:text-5xl lg:text-6xl">
            Chaque voyage commence
            <span className="block text-indigo-400">par une destination.</span>
          </h1>

          <p className="mx-auto mt-6 max-w-2xl text-base leading-7 text-slate-400 md:text-lg">
            Explorez le Maroc, comparez les trajets et réservez
            votre place auprès de différents opérateurs.
            Tout votre voyage, au même endroit.
          </p>
        </div>

        <div className="relative mx-auto mt-14 max-w-6xl">
          <JourneySearch />
        </div>

        <div className="mt-8 flex flex-wrap items-center justify-center gap-x-8 gap-y-3 text-sm text-slate-400">
          <span className="flex items-center gap-2">
            <CheckCircle2 size={16} className="text-emerald-400" />
            Comparaison des trajets
          </span>
          <span className="flex items-center gap-2">
            <CheckCircle2 size={16} className="text-emerald-400" />
            Choix de votre siège
          </span>
          <span className="flex items-center gap-2">
            <CheckCircle2 size={16} className="text-emerald-400" />
            Réservations centralisées
          </span>
        </div>
      </div>
    </section>
  );
}

function Destinations() {
  return (
    <section id="destinations" className="bg-white py-20">
      <div className="container">
        <div className="flex flex-col justify-between gap-5 sm:flex-row sm:items-end">
          <div>
            <p className="text-sm font-bold uppercase tracking-widest text-indigo-600">
              À découvrir
            </p>
            <h2 className="mt-3 text-3xl font-bold tracking-tight text-slate-950">
              Explorez le Maroc
            </h2>
            <p className="mt-3 max-w-xl text-slate-500">
              Des villes impériales aux plages de l'Atlantique,
              votre prochaine destination vous attend.
            </p>
          </div>

          <Link
            to="/discover"
            className="inline-flex items-center gap-2 text-sm font-semibold text-indigo-600 hover:text-indigo-700"
          >
            Toutes les destinations
            <ArrowRight size={17} />
          </Link>
        </div>

        <div className="mt-10 grid gap-5 sm:grid-cols-2 lg:grid-cols-4">
          {destinations.map((city) => (
            <article
              key={city.name}
              className="group overflow-hidden rounded-2xl border border-slate-200 bg-white transition duration-300 hover:-translate-y-1 hover:shadow-lg"
            >
              <div className={`relative flex h-44 items-center justify-center overflow-hidden bg-gradient-to-br ${city.style}`}>
                <span className="text-7xl font-black tracking-tighter text-slate-900/10 transition duration-500 group-hover:scale-110">
                  {city.initials}
                </span>
                <div className="absolute bottom-4 left-4 rounded-full bg-white/80 px-3 py-1 text-xs font-semibold text-slate-700 backdrop-blur">
                  Maroc
                </div>
              </div>

              <div className="p-5">
                <p className="text-xs font-medium text-slate-400">{city.region}</p>
                <h3 className="mt-1 text-lg font-bold text-slate-950">{city.name}</h3>
                <p className="mt-2 text-sm text-slate-500">{city.description}</p>
              </div>
            </article>
          ))}
        </div>
      </div>
    </section>
  );
}

function Features() {
  const features = [
    {
      icon: Search,
      title: "Comparez les trajets",
      description: "Consultez plusieurs options de voyage et comparez les horaires, durées et opérateurs.",
    },
    {
      icon: Ticket,
      title: "Choisissez votre place",
      description: "Visualisez les places disponibles et sélectionnez votre siège avant de réserver.",
    },
    {
      icon: ShieldCheck,
      title: "Gérez vos réservations",
      description: "Retrouvez vos réservations et les informations de vos voyages dans un seul espace.",
    },
  ];

  return (
    <section id="features" className="bg-slate-50 py-20">
      <div className="container">
        <div className="mx-auto max-w-2xl text-center">
          <p className="text-sm font-bold uppercase tracking-widest text-indigo-600">
            Voyager autrement
          </p>
          <h2 className="mt-3 text-3xl font-bold tracking-tight text-slate-950">
            Un voyage plus simple, du début à la fin.
          </h2>
          <p className="mt-4 text-slate-500">
            Les outils essentiels pour organiser votre prochain déplacement.
          </p>
        </div>

        <div className="mt-12 grid gap-6 md:grid-cols-3">
          {features.map((feature) => {
            const Icon = feature.icon;

            return (
              <article
                key={feature.title}
                className="rounded-2xl border border-slate-200 bg-white p-7 transition hover:border-indigo-200 hover:shadow-md"
              >
                <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-indigo-50 text-indigo-600">
                  <Icon size={23} />
                </div>

                <h3 className="mt-6 text-lg font-bold text-slate-950">
                  {feature.title}
                </h3>

                <p className="mt-3 text-sm leading-7 text-slate-500">
                  {feature.description}
                </p>
              </article>
            );
          })}
        </div>
      </div>
    </section>
  );
}

function Footer() {
  return (
    <footer className="bg-slate-950 py-12 text-white">
      <div className="container">
        <div className="flex flex-col justify-between gap-8 border-b border-white/10 pb-10 md:flex-row">
          <div>
            <Link to="/" className="text-2xl font-bold tracking-tight">
              Transit<span className="text-indigo-400">Flow.</span>
            </Link>
            <p className="mt-3 max-w-sm text-sm leading-6 text-slate-400">
              Découvrez de nouvelles destinations et
              simplifiez vos déplacements à travers le Maroc.
            </p>
          </div>

          <div className="flex flex-wrap gap-8 text-sm text-slate-400">
            <a href="#home" className="hover:text-white">Accueil</a>
            <a href="#destinations" className="hover:text-white">Destinations</a>
            <a href="#features" className="hover:text-white">À propos</a>
            <Link to="/login" className="hover:text-white">Connexion</Link>
          </div>
        </div>

        <div className="flex flex-col justify-between gap-3 pt-6 text-xs text-slate-500 sm:flex-row">
          <p>© {new Date().getFullYear()} TransitFlow. Tous droits réservés.</p>
          <p>Discover more. Move freely.</p>
        </div>
      </div>
    </footer>
  );
}

export default function HomePage() {
  return (
    <div className="min-h-screen bg-white">
      <Navbar />
      <main>
        <Hero />
        <Destinations />
        <Features />
      </main>
      <Footer />
    </div>
  );
}
