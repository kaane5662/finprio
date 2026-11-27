"use client";

import React, { useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { ShieldCheck, Lock, ArrowRight } from "lucide-react";
import { api } from "@/lib/api";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Input, Label } from "@/components/ui/input";
import { FINPRIO_THEME } from "@/config/theme";

interface AuthFormProps {
  mode: "login" | "signup";
}

export function AuthForm({ mode }: AuthFormProps) {
  const router = useRouter();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [fullName, setFullName] = useState("");
  const [budget, setBudget] = useState("4000");
  const [error, setError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setSubmitting(true);
    try {
      if (mode === "signup") {
        await api.auth.signup({
          email,
          password,
          fullName,
          budget: Number(budget) || 4000,
        });
      } else {
        await api.auth.login({ email, password });
      }
      router.push("/dashboard");
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : "Authentication failed");
    } finally {
      setSubmitting(false);
    }
  };

  const handleDemoLogin = async () => {
    setError(null);
    setSubmitting(true);
    try {
      await api.auth.login({ email: "demo@finprio.com", password: "Demo1234!" });
      router.push("/dashboard");
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : "Demo login failed");
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="flex min-h-screen flex-col items-center justify-center bg-navy-950 px-4 py-12">
      <Link href="/" className="mb-6 flex items-center gap-2.5">
        <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-gold-500/15 border border-gold-500/40 text-gold-400">
          <ShieldCheck className="h-6 w-6" />
        </div>
        <span className="text-2xl font-bold text-white">{FINPRIO_THEME.brandName}</span>
      </Link>

      <Card className="w-full max-w-md border-slatevault-800 bg-navy-900">
        <CardHeader>
          <CardTitle className="text-xl">
            {mode === "signup"
              ? "Lock in your financial safety perimeter"
              : "Access your protected wealth dashboard"}
          </CardTitle>
          <CardDescription>
            {mode === "signup"
              ? "Most budgets fail silently through unmonitored drift. Start shielding your surplus today."
              : "Review your cash flow, catch category leaks early, and stay ahead on saving goals."}
          </CardDescription>
        </CardHeader>
        <CardContent>
          <form onSubmit={handleSubmit} className="space-y-4 ">
            {mode === "signup" && (
              <div>
                <Label htmlFor="fullName">Full Name</Label>
                <Input
                  id="fullName"
                  placeholder="Jordan Vance"
                  value={fullName}
                  onChange={(e) => setFullName(e.target.value)}
                  className="mt-1"
                  required
                />
              </div>
            )}

            <div>
              <Label htmlFor="email">Email Address</Label>
              <Input
                id="email"
                type="email"
                placeholder="you@domain.com"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                className="mt-1"
                required
              />
            </div>

            <div>
              <Label htmlFor="password">Password</Label>
              <Input
                id="password"
                type="password"
                placeholder="Min. 6 characters"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                className="mt-1"
                required
              />
            </div>

            {mode === "signup" && (
              <div>
                <Label htmlFor="budget">Monthly Guardrail Budget ($)</Label>
                <Input
                  id="budget"
                  type="number"
                  min={0}
                  step="50"
                  value={budget}
                  onChange={(e) => setBudget(e.target.value)}
                  className="mt-1"
                />
              </div>
            )}

            {error && (
              <div className="rounded-lg border border-red-500/40 bg-red-500/10 px-3 py-2 text-xs text-red-300">
                {error}
              </div>
            )}

            <Button type="submit" className="w-full" disabled={submitting}>
              <Lock className="h-4 w-4" />
              {submitting
                ? "Securing session..."
                : mode === "signup"
                ? "Protect My Finances Now"
                : "Enter Vault"}
              <ArrowRight className="h-4 w-4" />
            </Button>
          </form>

          {mode === "login" && (
            <div className="mt-4 pt-4 border-t border-slatevault-800">
              <Button
                type="button"
                variant="outline"
                className="w-full text-xs"
                onClick={handleDemoLogin}
                disabled={submitting}
              >
                Explore Instant Demo Account (demo@finprio.com)
              </Button>
            </div>
          )}

          <p className="mt-5 text-center text-xs text-slatevault-400">
            {mode === "signup" ? (
              <>
                Already protecting your goals?{" "}
                <Link href="/login" className="font-semibold text-gold-400 hover:underline">
                  Sign in
                </Link>
              </>
            ) : (
              <>
                New to FinPrio?{" "}
                <Link href="/signup" className="font-semibold text-gold-400 hover:underline">
                  Create your safety plan
                </Link>
              </>
            )}
          </p>
        </CardContent>
      </Card>
    </div>
  );
}
