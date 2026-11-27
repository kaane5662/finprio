"use client";

import { api } from "@/lib/api";
import { useEffect, useState, useRef } from "react";
import { usePlaidLink } from "react-plaid-link";

const API = process.env.NEXT_PUBLIC_API_URL;

export default function ConnectBank() {
  const [token, setToken] = useState<string | null>(null);
  const [redirectUri, setRedirectUri] = useState<string>();
  const initialized = useRef(false);
  const resumed = useRef(false);

  useEffect(() => {
    if (initialized.current) return;
    initialized.current = true;

    // const params = new URLSearchParams(window.location.search);

    // // Resume an existing OAuth session
    // if (params.has("oauth_state_id")) {
    //   setRedirectUri(window.location.href);
    //   setToken(sessionStorage.getItem("plaid_link_token"));
    //   return;
    // }

    // Create a new Link token
    async function createToken() {
      const res = await api.accounts.oauth("chase or some");
      console.log('THis is token creation response',res)
      sessionStorage.setItem("plaid_link_token", res.linkToken);
      setToken(res.linkToken);
    }

    createToken().catch(console.error);
  }, []);

  const { open, ready } = usePlaidLink({
    token,
    

    onSuccess: async (publicToken) => {
      try {
        console.log("Why am I going here")
        if(!publicToken) throw new Error("No token to connect")
        const res = await api.accounts.connectCallback({
            public_token: publicToken,
            state: ""
        })


        sessionStorage.removeItem("plaid_link_token");
        window.location.replace("/dashboard");
      } catch (error) {
        console.error(error);
      }
    },

    onExit: (error) => {
      if (error) console.error(error);
    },
  });

  // Automatically reopen Plaid after an OAuth redirect
  

  return (
    <button
      type="button"
      disabled={!ready}
      onClick={() => open()}
      className="inline-flex h-11 items-center justify-center rounded-lg bg-gold-500 px-5 text-sm font-semibold text-primary-foreground shadow-sm transition-colors hover:bg-primary/90 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 focus-visible:ring-offset-background disabled:pointer-events-none disabled:opacity-50"
    >
      {ready ? "Connect Bank Account" : "Loading..."}
    </button>
  );
}