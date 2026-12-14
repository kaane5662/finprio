import * as React from "react";
import { cn } from "@/lib/utils";

export interface ButtonProps extends React.ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: "default" | "outline" | "ghost" | "danger" | "secondary";
  size?: "sm" | "md" | "lg" | "icon";
}

export const Button = React.forwardRef<HTMLButtonElement, ButtonProps>(
  ({ className, variant = "default", size = "md", ...props }, ref) => {
    const variants: Record<string, string> = {
      default:
        "bg-gold-500 text-navy-950 hover:bg-gold-400 font-semibold shadow-sm shadow-gold-500/20",
      secondary:
        "bg-slatevault-800 text-slatevault-100 hover:bg-slatevault-700 border border-slatevault-700",
      outline:
        "border border-slatevault-700 bg-transparent text-slatevault-100 hover:bg-navy-800 hover:border-gold-500/60",
      ghost:
        "bg-transparent text-slatevault-300 hover:bg-navy-800 hover:text-white",
      danger:
        "bg-red-600/90 text-white hover:bg-red-500",
    };
    const sizes: Record<string, string> = {
      sm: "h-8 px-3 text-xs rounded-md",
      md: "h-10 px-4 text-sm rounded-lg",
      lg: "h-11 px-6 text-base rounded-lg",
      icon: "h-9 w-9 rounded-lg flex items-center justify-center",
    };

    return (
      <button
        ref={ref}
        className={cn(
          "inline-flex items-center justify-center gap-2 transition-colors active:brightness-95 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-gold-500 disabled:pointer-events-none disabled:opacity-50",
          variants[variant],
          sizes[size],
          className
        )}
        {...props}
      />
    );
  }
);
Button.displayName = "Button";
