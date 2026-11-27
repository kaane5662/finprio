/**
 * FinPrio Global Color Theme & Behavioral UX Settings
 * ---------------------------------------------------
 * Edit these tokens to restyle the entire FinPrio application.
 * Palette rationale:
 *   - Deep Navy: institutional trust, stability, and downside protection
 *   - Slate: structured clarity and calm analytical contrast
 *   - Gold: preserved wealth, priority milestones, and high-value nudges
 */
export const FINPRIO_THEME = {
  brandName: "FinPrio",
  tagline: "Protect Your Surplus Before Impulse Spend Erodes It",
  colors: {
    navy: {
      950: "#06101F",
      900: "#0B192C",
      800: "#112440",
      700: "#1B355C",
    },
    slate: {
      900: "#0F172A",
      800: "#1E293B",
      700: "#334155",
      500: "#64748B",
      300: "#CBD5E1",
      100: "#F1F5F9",
    },
    gold: {
      600: "#B8860B",
      500: "#D4AF37",
      400: "#E5C158",
      300: "#F3DC8C",
    },
    status: {
      safe: "#10B981",
      danger: "#EF4444",
      warning: "#F59E0B",
    },
    chartPalette: [
      "#D4AF37",
      "#38BDF8",
      "#10B981",
      "#818CF8",
      "#F59E0B",
      "#EC4899",
      "#14B8A6",
      "#94A3B8",
    ],
  },
  nudgeCopy: {
    lossAversionHeadline: "Every unbudgeted dollar leaks future security.",
    shieldSurplusCta: "Lock In My Monthly Surplus",
    riskAlertPrefix: "Surplus Erosion Alert",
    earlyGoalReward: "Ahead of schedule — protect this momentum.",
  },
} as const;

export type FinPrioTheme = typeof FINPRIO_THEME;
