import React from "react";
import Link from "next/link";
import {
  ShieldCheck,
  TrendingUp,
  AlertTriangle,
  Landmark,
  Target,
  ArrowRight,
  Lock,
  Sparkles,
} from "lucide-react";
import { FINPRIO_THEME } from "@/config/theme";

export default function LandingPage() {
  return (
    <div className="min-h-screen bg-navy-950 text-slatevault-100">
      <header className="border-b border-slatevault-800/80 bg-navy-950/90 backdrop-blur sticky top-0 z-30">
        <div className="mx-auto flex max-w-7xl items-center justify-between px-6 py-4">
          <div className="flex items-center gap-2.5">
            <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-gold-500/15 border border-gold-500/40 text-gold-400">
              <ShieldCheck className="h-5 w-5" />
            </div>
            <span className="text-xl font-bold tracking-tight text-white">
              {FINPRIO_THEME.brandName}
            </span>
          </div>

          <div className="flex items-center gap-3">
            <Link
              href="/login"
              className="rounded-lg px-4 py-2 text-sm font-medium text-slatevault-300 hover:text-white"
            >
              Sign In
            </Link>
            <Link
              href="/signup"
              className="inline-flex items-center gap-1.5 rounded-lg bg-gold-500 px-4 py-2 text-sm font-semibold text-navy-950 hover:bg-gold-400 transition-colors"
            >
              Protect My Surplus
              <ArrowRight className="h-4 w-4" />
            </Link>
          </div>
        </div>
      </header>

      <main>
        {/* Hero Section */}
        <section className="mx-auto max-w-7xl px-6 py-16 md:py-24">
          <div className="grid grid-cols-1 gap-12 lg:grid-cols-12 items-center">
            <div className="lg:col-span-7 space-y-6">
              <div className="inline-flex items-center gap-2 rounded-full border border-gold-500/30 bg-gold-500/10 px-3.5 py-1.5 text-xs font-semibold text-gold-300">
                <Lock className="h-3.5 w-3.5" />
                Behavioral Risk Aversion + Plaid Cash-Flow Intelligence
              </div>

              <h1 className="text-4xl font-extrabold tracking-tight text-white sm:text-5xl lg:text-6xl leading-[1.1]">
                Stop Silent Spending From Stealing{" "}
                <span className="text-gold-400">Your Future Goals.</span>
              </h1>

              <p className="max-w-2xl text-base text-slatevault-300 sm:text-lg leading-relaxed">
                Every unmonitored $150 leak pushes your emergency reserve and home down payment months further away. FinPrio pairs bank-grade Plaid transaction sync with loss-aversion nudges so you spot overruns early and stay ahead of every deadline.
              </p>

              <div className="flex flex-wrap items-center gap-4 pt-2">
                <Link
                  href="/signup"
                  className="inline-flex items-center gap-2 rounded-xl bg-gold-500 px-6 py-3.5 text-sm font-bold text-navy-950 shadow-lg shadow-gold-500/20 hover:bg-gold-400 transition-all"
                >
                  Lock In My Monthly Surplus
                  <ArrowRight className="h-4 w-4" />
                </Link>
                <Link
                  href="/login"
                  className="inline-flex items-center gap-2 rounded-xl border border-slatevault-700 bg-navy-900 px-6 py-3.5 text-sm font-semibold text-white hover:border-gold-500/50 transition-all"
                >
                  Explore Live Demo Vault
                </Link>
              </div>
            </div>

            {/* Interactive Preview Card */}
            <div className="lg:col-span-5">
              <div className="rounded-2xl border border-slatevault-800 bg-navy-900 p-6 shadow-2xl space-y-5">
                <div className="flex items-center justify-between border-b border-slatevault-800 pb-4">
                  <div>
                    <p className="text-xs uppercase tracking-wider text-gold-400 font-semibold">
                      Live Goal Risk Monitor
                    </p>
                    <h2 className="text-lg font-bold text-white mt-0.5">
                      6-Month Emergency Fortress
                    </h2>
                  </div>
                  <span className="rounded-full bg-emerald-500/15 border border-emerald-500/40 px-3 py-1 text-xs font-semibold text-emerald-300">
                    On Track
                  </span>
                </div>

                <div className="grid grid-cols-3 gap-3">
                  <div className="rounded-xl bg-navy-950 border border-slatevault-800 p-3">
                    <p className="text-[11px] text-slatevault-400">Fixed Income</p>
                    <p className="text-base font-bold text-white mt-1">$5,820</p>
                  </div>
                  <div className="rounded-xl bg-navy-950 border border-slatevault-800 p-3">
                    <p className="text-[11px] text-slatevault-400">Category Spend</p>
                    <p className="text-base font-bold text-white mt-1">$1,283</p>
                  </div>
                  <div className="rounded-xl bg-navy-950 border border-slatevault-800 p-3">
                    <p className="text-[11px] text-slatevault-400">Shielded Surplus</p>
                    <p className="text-base font-bold text-emerald-400 mt-1">$2,537</p>
                  </div>
                </div>

                <div className="rounded-xl border border-red-500/30 bg-red-500/10 p-3.5 flex items-start gap-3">
                  <AlertTriangle className="h-4 w-4 text-red-400 shrink-0 mt-0.5" />
                  <p className="text-xs text-red-200 leading-relaxed">
                    <strong>Nudge Alert:</strong> Dining Out exceeded its $320 cap by $45.40. Reclaiming $85/mo accelerates your goal completion by 1 month.
                  </p>
                </div>
              </div>
            </div>
          </div>
        </section>

        {/* Feature Grid */}
        <section className="border-t border-slatevault-800/80 bg-navy-900/40 py-16">
          <div className="mx-auto max-w-7xl px-6">
            <div className="mb-10 max-w-2xl">
              <p className="text-xs font-semibold uppercase tracking-widest text-gold-400">
                Built For Financial Certainty
              </p>
              <h2 className="mt-2 text-2xl font-bold text-white sm:text-3xl">
                Every workflow engineered around protecting your downside
              </h2>
            </div>

            <div className="grid grid-cols-1 gap-6 md:grid-cols-2 lg:grid-cols-4">
              {[
                {
                  icon: Landmark,
                  title: "Plaid OAuth + AI Audit",
                  desc: "Connect bank accounts securely, import 1–2 months of transactions, and auto-detect recurring fixed bills & saving opportunities.",
                },
                {
                  icon: TrendingUp,
                  title: "Guardrail Bar Charts",
                  desc: "Green vs. red horizontal budget bars immediately flag category overspend before it silently compounds.",
                },
                {
                  icon: Target,
                  title: "Goal Trajectory Curves",
                  desc: "Compare your required milestone pace against real cash-flow projections with exact budget-cut levers.",
                },
                {
                  icon: Sparkles,
                  title: "Nudge-Driven Clarity",
                  desc: "Loss-aversion framing turns passive expense tables into concrete surplus-protection actions.",
                },
              ].map((feat) => {
                const Icon = feat.icon;
                return (
                  <div
                    key={feat.title}
                    className="rounded-2xl border border-slatevault-800 bg-navy-900 p-6 space-y-3 hover:border-gold-500/40 transition-colors"
                  >
                    <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-gold-500/15 border border-gold-500/30 text-gold-400">
                      <Icon className="h-5 w-5" />
                    </div>
                    <h3 className="text-base font-semibold text-white">{feat.title}</h3>
                    <p className="text-xs text-slatevault-400 leading-relaxed">{feat.desc}</p>
                  </div>
                );
              })}
            </div>
          </div>
        </section>
      </main>
    </div>
  );
}
