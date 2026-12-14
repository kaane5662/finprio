import * as React from "react";
import { cn } from "@/lib/utils";

interface ProgressProps {
  value: number;
  barClassName?: string;
  className?: string;
}

export function Progress({ value, barClassName, className }: ProgressProps) {
  const clamped = Math.max(0, Math.min(100, value));
  return (
    <div className={cn("h-2.5 w-full overflow-hidden rounded-full bg-navy-950 border border-slatevault-800", className)}>
      <div
        className={cn("h-full rounded-full transition-all duration-700 ease-out bg-gold-500", barClassName)}
        style={{ width: `${clamped}%` }}
      />
    </div>
  );
}
