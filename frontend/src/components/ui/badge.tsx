import * as React from "react";
import { cn } from "@/lib/utils";

export interface BadgeProps extends React.HTMLAttributes<HTMLSpanElement> {
  variant?: "default" | "gold" | "safe" | "danger" | "warning" | "slate";
}

export function Badge({ className, variant = "default", ...props }: BadgeProps) {
  const variants: Record<string, string> = {
    default: "bg-navy-800 text-slatevault-100 border-slatevault-700",
    gold: "bg-gold-500/15 text-gold-300 border-gold-500/40",
    safe: "bg-emerald-500/15 text-emerald-300 border-emerald-500/40",
    danger: "bg-red-500/15 text-red-300 border-red-500/40",
    warning: "bg-amber-500/15 text-amber-300 border-amber-500/40",
    slate: "bg-slatevault-800 text-slatevault-300 border-slatevault-700",
  };
  return (
    <span
      className={cn(
        "inline-flex items-center gap-1 whitespace-nowrap rounded-full border px-2.5 py-0.5 text-xs font-medium",
        variants[variant],
        className
      )}
      {...props}
    />
  );
}
