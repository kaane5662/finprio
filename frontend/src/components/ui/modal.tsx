"use client";

import * as React from "react";
import { X } from "lucide-react";
import { cn } from "@/lib/utils";

interface ModalProps {
  open: boolean;
  onClose: () => void;
  title: string;
  description?: string;
  children: React.ReactNode;
  className?: string;
}

export function Modal({ open, onClose, title, description, children, className }: ModalProps) {
  if (!open) return null;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/70 p-4 backdrop-blur-sm">
      <div
        className={cn(
          "relative w-full max-w-lg rounded-2xl border border-slatevault-700 bg-navy-900 p-6 shadow-2xl",
          className
        )}
      >
        <button
          onClick={onClose}
          aria-label="Close modal"
          className="absolute right-4 top-4 rounded-lg p-1.5 text-slatevault-400 hover:bg-navy-800 hover:text-white"
        >
          <X className="h-4 w-4" />
        </button>
        <div className="mb-4 pr-8">
          <h2 className="text-lg font-semibold text-white">{title}</h2>
          {description && <p className="mt-1 text-xs text-slatevault-300">{description}</p>}
        </div>
        {children}
      </div>
    </div>
  );
}
