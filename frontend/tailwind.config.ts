import type { Config } from "tailwindcss";

const config: Config = {
  content: [
    "./src/pages/**/*.{js,ts,jsx,tsx,mdx}",
    "./src/components/**/*.{js,ts,jsx,tsx,mdx}",
    "./src/app/**/*.{js,ts,jsx,tsx,mdx}",
  ],
  theme: {
    extend: {
      colors: {
        navy: {
          950: "var(--fp-navy-950)",
          900: "var(--fp-navy-900)",
          800: "var(--fp-navy-800)",
          700: "var(--fp-navy-700)",
        },
        slatevault: {
          900: "var(--fp-slate-900)",
          800: "var(--fp-slate-800)",
          700: "var(--fp-slate-700)",
          500: "var(--fp-slate-500)",
          300: "var(--fp-slate-300)",
          100: "var(--fp-slate-100)",
        },
        gold: {
          600: "var(--fp-gold-600)",
          500: "var(--fp-gold-500)",
          400: "var(--fp-gold-400)",
          300: "var(--fp-gold-300)",
        },
        safe: "var(--fp-safe)",
        danger: "var(--fp-danger)",
        warning: "var(--fp-warning)",
      },
      borderRadius: {
        lg: "0.75rem",
        md: "0.5rem",
        sm: "0.375rem",
      },
    },
  },
  plugins: [],
};

export default config;
